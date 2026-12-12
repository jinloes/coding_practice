package com.jinloes.behavioral_plugin.ui;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import com.jinloes.behavioral_plugin.catalog.QuestionCatalog;
import com.jinloes.behavioral_plugin.catalog.QuestionCatalog.Question;
import com.jinloes.behavioral_plugin.interview.CopilotInterviewer;
import com.jinloes.behavioral_plugin.interview.InterviewFeedback;
import com.jinloes.behavioral_plugin.interview.InterviewPrompt;
import com.jinloes.behavioral_plugin.state.BehavioralProgress;
import com.jinloes.behavioral_plugin.web.PageEvent;
import com.jinloes.behavioral_plugin.web.PageState;
import com.jinloes.behavioral_plugin.workspace.StoryWorkspace;

import javax.swing.JComponent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

final class BehavioralController implements Disposable {
    private static final DateTimeFormatter ATTEMPT_DATE =
            DateTimeFormatter.ofPattern("MMM d, HH:mm").withZone(ZoneId.systemDefault());

    private final Project project;
    private final BehavioralProgress progress;
    private final StoryWorkspace workspace;
    private final CopilotInterviewer interviewer;
    private final BrowserPage page;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicBoolean cancelRequested = new AtomicBoolean(false);
    private volatile boolean disposed;
    private volatile String activeReviewAttemptId;
    private String lastError = "";

    BehavioralController(Project project) {
        this.project = project;
        this.progress = BehavioralProgress.of(project);
        String basePath = project.getBasePath();
        this.workspace = new StoryWorkspace(Path.of(basePath == null ? System.getProperty("user.home") : basePath));
        this.interviewer = new CopilotInterviewer();
        this.page = new BrowserPage(this::handleRawEvent);
        Disposer.register(this, page);
        refresh();
    }

    JComponent component() {
        return page.component();
    }

    private void handleRawEvent(String rawJson) {
        PageEvent.parse(rawJson).ifPresent(this::handleEvent);
    }

    private void handleEvent(PageEvent event) {
        lastError = "";
        switch (event) {
            case PageEvent.SelectQuestion e -> {
                if (QuestionCatalog.exists(e.id())) {
                    progress.selectQuestion(e.id());
                }
                refresh();
            }
            case PageEvent.NewAttempt e -> createAndOpenAttempt(e.questionId());
            case PageEvent.SelectAttempt e -> {
                String qId = progress.selectedQuestion();
                if (!qId.isEmpty()) {
                    progress.selectAttempt(qId, e.attemptId());
                }
                refresh();
            }
            case PageEvent.OpenAttempt e -> openAttemptInEditor(progress.selectedQuestion(), e.attemptId());
            case PageEvent.DeleteAttempt e -> deleteAttempt(progress.selectedQuestion(), e.attemptId());
            case PageEvent.RenameAttempt e -> {
                progress.renameAttempt(e.attemptId(), e.label());
                refresh();
            }
            case PageEvent.RevealHint e -> {
                progress.revealNextHint(e.attemptId());
                refresh();
            }
            case PageEvent.SelectLevel e -> {
                progress.setTargetLevel(e.level());
                refresh();
            }
            case PageEvent.RequestFeedback e -> runReview(progress.selectedQuestion(), e.attemptId(), null);
            case PageEvent.SubmitFollowUp e -> runReview(progress.selectedQuestion(), e.attemptId(), e.answers());
            case PageEvent.CancelFeedback ignored -> cancelRequested.set(true);
            case PageEvent.OpenSettings ignored -> {
                new InterviewerSettingsDialog(project, progress).show();
                refresh();
            }
        }
    }

    private void createAndOpenAttempt(String questionId) {
        if (!QuestionCatalog.exists(questionId)) {
            return;
        }
        try {
            StoryWorkspace.Attempt created = workspace.createAttempt(questionId);
            progress.selectQuestion(questionId);
            progress.selectAttempt(questionId, created.id());
            openFile(created.storyFile());
        } catch (IOException exception) {
            lastError = "Could not create story draft: " + exception.getMessage();
        }
        refresh();
    }

    private void openAttemptInEditor(String questionId, String attemptId) {
        if (questionId.isEmpty()) {
            return;
        }
        openFile(workspace.attemptDir(questionId, attemptId).resolve(StoryWorkspace.STORY_FILE));
    }

    private void deleteAttempt(String questionId, String attemptId) {
        if (questionId.isEmpty()) {
            return;
        }
        if (running.get() && attemptId.equals(activeReviewAttemptId)) {
            lastError = "Cancel or wait for the active review before deleting this story.";
            refresh();
            return;
        }
        try {
            workspace.deleteAttempt(questionId, attemptId);
            progress.clearAttempt(attemptId);
            if (attemptId.equals(progress.selectedAttempt(questionId))) {
                progress.selectAttempt(questionId, "");
            }
        } catch (IOException exception) {
            lastError = "Could not delete story: " + exception.getMessage();
        }
        refresh();
    }

    private void runReview(String questionId, String attemptId, String followUpAnswers) {
        if (!QuestionCatalog.exists(questionId) || running.get() || disposed || project.isDisposed()) {
            return;
        }
        FileDocumentManager.getInstance().saveAllDocuments();
        Question question = QuestionCatalog.find(questionId);
        String targetLevel = progress.targetLevel();
        CopilotInterviewer.Settings settings = new CopilotInterviewer.Settings(
                progress.cliPath(), progress.model(), progress.timeoutSeconds());
        running.set(true);
        activeReviewAttemptId = attemptId;
        cancelRequested.set(false);
        refresh();

        ApplicationManager.getApplication().executeOnPooledThread(() -> {
            try {
                String story = workspace.readStory(questionId, attemptId);
                String fingerprint = workspace.fingerprint(questionId, attemptId);
                List<String> priorFollowUps = List.of();
                String round = "initial";
                if (followUpAnswers != null && !followUpAnswers.isBlank()) {
                    List<InterviewFeedback.Stored> history = workspace.feedbackHistory(questionId, attemptId);
                    if (!history.isEmpty()) {
                        priorFollowUps = history.get(0).feedback().followUpQuestions();
                    }
                    round = "follow-up";
                }
                String prompt = InterviewPrompt.build(question, targetLevel, story, priorFollowUps, followUpAnswers);
                String raw = interviewer.review(prompt, settings, () -> cancelRequested.get() || disposed || project.isDisposed());
                InterviewFeedback parsed = InterviewFeedback.parse(raw);
                InterviewFeedback.Stored stored = new InterviewFeedback.Stored(
                        parsed, fingerprint, settings.model().isBlank() ? "default" : settings.model(),
                        Instant.now().toString(), targetLevel, round, followUpAnswers == null ? "" : followUpAnswers);
                boolean saved = false;
                if (!disposed && !project.isDisposed() && !cancelRequested.get()
                        && Files.isDirectory(workspace.attemptDir(questionId, attemptId))) {
                    workspace.saveFeedback(questionId, attemptId, stored);
                    saved = true;
                }
                boolean finalSaved = saved;
                ApplicationManager.getApplication().invokeLater(() -> {
                    activeReviewAttemptId = null;
                    running.set(false);
                    if (disposed || project.isDisposed()) {
                        return;
                    }
                    if (finalSaved && parsed.parsed()) {
                        progress.recordVerdict(questionId, parsed.verdict());
                    }
                    refresh();
                }, project.getDisposed());
            } catch (Exception exception) {
                ApplicationManager.getApplication().invokeLater(() -> {
                    activeReviewAttemptId = null;
                    running.set(false);
                    if (disposed || project.isDisposed()) {
                        return;
                    }
                    lastError = exception.getMessage() == null ? "Review failed." : exception.getMessage();
                    refresh();
                }, project.getDisposed());
            }
        });
    }

    private void openFile(Path path) {
        ApplicationManager.getApplication().executeOnPooledThread(() -> {
            VirtualFile vf = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(path);
            ApplicationManager.getApplication().invokeLater(() -> {
                if (disposed || project.isDisposed()) {
                    return;
                }
                if (vf == null || !vf.isValid()) {
                    lastError = "Could not open " + path.getFileName() + ".";
                    refresh();
                    return;
                }
                FileEditorManager.getInstance(project).openFile(vf, true);
            }, project.getDisposed());
        });
    }

    private void refresh() {
        if (disposed || project.isDisposed()) {
            return;
        }
        String qId = progress.selectedQuestion();
        Question selected = QuestionCatalog.exists(qId) ? QuestionCatalog.find(qId) : null;
        List<PageState.AttemptInfo> attemptInfos = new ArrayList<>();
        String selectedAttemptId = "";
        int hints = 0;
        List<PageState.Review> reviews = new ArrayList<>();
        if (selected != null) {
            try {
                List<StoryWorkspace.Attempt> attempts = workspace.attempts(selected.id());
                for (int i = 0; i < attempts.size(); i++) {
                    StoryWorkspace.Attempt a = attempts.get(i);
                    String custom = progress.attemptLabel(a.id());
                    String base = custom.isEmpty() ? "Story " + (i + 1) : custom;
                    attemptInfos.add(new PageState.AttemptInfo(a.id(), base + " (" + ATTEMPT_DATE.format(a.createdAt()) + ")", custom));
                }
                String saved = progress.selectedAttempt(selected.id());
                boolean found = attempts.stream().anyMatch(a -> a.id().equals(saved));
                if (found) {
                    selectedAttemptId = saved;
                } else if (!attempts.isEmpty()) {
                    selectedAttemptId = attempts.get(attempts.size() - 1).id();
                }
                if (!selectedAttemptId.isEmpty()) {
                    hints = progress.hintsRevealed(selectedAttemptId);
                    String currentFp = workspace.fingerprint(selected.id(), selectedAttemptId);
                    for (InterviewFeedback.Stored stored : workspace.feedbackHistory(selected.id(), selectedAttemptId)) {
                        reviews.add(new PageState.Review(stored, !currentFp.equals(stored.fingerprint())));
                    }
                }
            } catch (IOException | IllegalStateException exception) {
                lastError = "Could not load stories: " + exception.getMessage();
            }
        }
        PageState.View view = new PageState.View(
                progress.bestVerdicts(), selected, attemptInfos, selectedAttemptId, hints,
                progress.targetLevel(), running.get(), reviews, lastError);
        page.render(PageState.toJson(view, IdeTheme.current()));
    }

    @Override
    public void dispose() {
        disposed = true;
        cancelRequested.set(true);
    }
}
