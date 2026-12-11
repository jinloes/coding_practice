package com.jinloes.practice_plugin.ui;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;
import com.jinloes.practice_plugin.catalog.ExerciseCatalog;
import com.jinloes.practice_plugin.catalog.ExerciseCatalog.Exercise;
import com.jinloes.practice_plugin.coach.ComplexityAiAnalyzer;
import com.jinloes.practice_plugin.coach.CopilotCoach;
import com.jinloes.practice_plugin.state.ManagedPracticeProgress;
import com.jinloes.practice_plugin.workspace.ManagedPracticeWorkspace;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Runs opt-in, tool-free AI Big-O time/space complexity analysis after a passing check, caches
 * results by solution fingerprint, and keeps the Results tab updated without blocking checks or
 * colliding with interactive AI Coach turns.
 */
final class AiComplexityController {
    @FunctionalInterface
    interface ComplexityExecutor {
        String run(String prompt, CopilotCoach.Settings settings, BooleanSupplier canceled)
                throws CopilotCoach.CoachException;
    }

    @FunctionalInterface
    interface SourceReader {
        String read(ManagedPracticeWorkspace.Attempt attempt) throws IOException;
    }

    private final Project project;
    private final ManagedPracticeProgress progress;
    private final ResultsView results;
    private final Supplier<ManagedPracticeWorkspace.Attempt> selectedAttempt;
    private final BooleanSupplier alive;
    private final ComplexityExecutor executor;
    private final SourceReader sourceReader;
    private final Consumer<Runnable> background;
    private final Consumer<Runnable> uiThread;

    private final AtomicInteger generation = new AtomicInteger();
    private String activeAttemptId;
    private String activeModelLabel = "";
    private AtomicBoolean activeCancel;

    AiComplexityController(
            Project project,
            ManagedPracticeProgress progress,
            ResultsView results,
            Supplier<ManagedPracticeWorkspace.Attempt> selectedAttempt,
            BooleanSupplier alive) {
        this(project, progress, results, selectedAttempt, alive,
                new CopilotCoach()::runAutoComplexity,
                AttemptFiles::readCurrentSource,
                task -> ApplicationManager.getApplication().executeOnPooledThread(task),
                action -> {
                    var app = ApplicationManager.getApplication();
                    if (app == null) {
                        action.run();
                    } else {
                        app.invokeLater(action);
                    }
                });
    }

    AiComplexityController(
            Project project,
            ManagedPracticeProgress progress,
            ResultsView results,
            Supplier<ManagedPracticeWorkspace.Attempt> selectedAttempt,
            BooleanSupplier alive,
            ComplexityExecutor executor,
            SourceReader sourceReader,
            Consumer<Runnable> background,
            Consumer<Runnable> uiThread) {
        this.project = project;
        this.progress = progress;
        this.results = results;
        this.selectedAttempt = selectedAttempt;
        this.alive = alive;
        this.executor = executor;
        this.sourceReader = sourceReader;
        this.background = background;
        this.uiThread = uiThread;
    }

    void onCheckFinished(String attemptId, String exerciseId) {
        ManagedPracticeWorkspace.Attempt current = selectedAttempt.get();
        if (current == null || !current.id().equals(attemptId)) {
            return;
        }
        analyzeIfEligible(current, ExerciseCatalog.find(exerciseId));
    }

    void onSettingsUpdated(ManagedPracticeWorkspace.Attempt attempt, Exercise exercise) {
        if (attempt == null || exercise == null) {
            return;
        }
        if (progress.getState().coachAutoAnalyzeComplexity) {
            analyzeIfEligible(attempt, exercise);
        }
    }

    void onAttemptShown(ManagedPracticeWorkspace.Attempt attempt) {
        if (attempt != null && attempt.id().equals(activeAttemptId)) {
            results.setAiComplexity(PracticePage.AiComplexity.loading(activeModelLabel));
        }
    }

    void onAttemptEdited(ManagedPracticeWorkspace.Attempt attempt) {
        if (attempt != null && attempt.id().equals(activeAttemptId)) {
            cancelActive();
            results.setAiComplexity(null);
        }
    }

    void dispose() {
        cancelActive();
    }

    void analyzeIfEligible(ManagedPracticeWorkspace.Attempt attempt, Exercise exercise) {
        ManagedPracticeProgress.Data data = progress.getState();
        if (!data.coachAutoAnalyzeComplexity || attempt == null || exercise == null) {
            return;
        }
        ManagedPracticeProgress.Entry entry = progress.entry(attempt.id(), exercise.id());
        if (!"PASSED".equals(entry.status) || entry.checkedFingerprint.isEmpty()) {
            return;
        }
        PracticePage.AiComplexity cached = ResultsView.cachedAiComplexity(entry);
        if (cached != null) {
            if (isSelected(attempt.id())) {
                results.setAiComplexity(cached);
            }
            return;
        }

        String sourceCode;
        try {
            sourceCode = sourceReader.read(attempt);
        } catch (IOException exception) {
            if (isSelected(attempt.id())) {
                results.setAiComplexity(PracticePage.AiComplexity.error(
                        "Could not read solution file: " + exception.getMessage()));
            }
            return;
        }

        cancelActive();
        int timeout = ManagedPracticeProgress.validCoachTimeout(data.coachTimeoutSeconds)
                ? data.coachTimeoutSeconds : ManagedPracticeProgress.DEFAULT_COACH_TIMEOUT_SECONDS;
        String model = data.coachModel == null ? "" : data.coachModel.strip();
        String modelLabel = model.isEmpty() ? "CLI default" : model;
        CopilotCoach.Settings settings = new CopilotCoach.Settings(data.coachCliPath, model, timeout);
        String prompt = ComplexityAiAnalyzer.buildPrompt(exercise, sourceCode);

        String attemptId = attempt.id();
        String exerciseId = exercise.id();
        String fingerprint = entry.checkedFingerprint;
        int requestGen = generation.incrementAndGet();
        AtomicBoolean cancelFlag = new AtomicBoolean();
        activeAttemptId = attemptId;
        activeModelLabel = modelLabel;
        activeCancel = cancelFlag;

        if (isSelected(attemptId)) {
            results.setAiComplexity(PracticePage.AiComplexity.loading(modelLabel));
        }

        background.accept(() -> {
            ComplexityAiAnalyzer.Result parsed = null;
            String failure = null;
            try {
                String raw = executor.run(prompt, settings, cancelFlag::get);
                parsed = ComplexityAiAnalyzer.parse(raw);
            } catch (CopilotCoach.CoachException exception) {
                failure = exception.getMessage();
            } catch (RuntimeException exception) {
                failure = exception.getMessage() == null || exception.getMessage().isBlank()
                        ? exception.getClass().getSimpleName() : exception.getMessage();
            }
            ComplexityAiAnalyzer.Result finalParsed = parsed;
            String finalFailure = failure;
            uiThread.accept(() -> finish(attemptId, exerciseId, fingerprint, modelLabel, requestGen,
                    cancelFlag, finalParsed, finalFailure));
        });
    }

    private void finish(
            String attemptId,
            String exerciseId,
            String fingerprint,
            String modelLabel,
            int requestGen,
            AtomicBoolean cancelFlag,
            ComplexityAiAnalyzer.Result parsed,
            String failure) {
        if (!alive.getAsBoolean() || (project != null && project.isDisposed())) {
            return;
        }
        if (requestGen != generation.get() || cancelFlag.get()) {
            return;
        }
        activeAttemptId = null;
        activeModelLabel = "";
        activeCancel = null;

        ManagedPracticeProgress.Entry entry = progress.entry(attemptId, exerciseId);
        if (!fingerprint.equals(entry.checkedFingerprint) || !"PASSED".equals(entry.status)) {
            return;
        }
        if (parsed != null) {
            progress.recordAiComplexity(
                    attemptId, exerciseId, fingerprint,
                    parsed.time(), parsed.space(),
                    parsed.timeMatchesTarget(), parsed.spaceMatchesTarget(),
                    parsed.summary(), modelLabel);
            if (isSelected(attemptId)) {
                results.setAiComplexity(PracticePage.AiComplexity.ready(
                        parsed.time(), parsed.space(),
                        parsed.timeMatchesTarget(), parsed.spaceMatchesTarget(),
                        parsed.summary(), modelLabel));
            }
        } else if (isSelected(attemptId)) {
            results.setAiComplexity(PracticePage.AiComplexity.error(
                    failure == null ? "AI complexity analysis failed." : failure));
        }
    }

    private void cancelActive() {
        if (activeCancel != null) {
            activeCancel.set(true);
        }
        generation.incrementAndGet();
        activeAttemptId = null;
        activeModelLabel = "";
        activeCancel = null;
    }

    private boolean isSelected(String attemptId) {
        ManagedPracticeWorkspace.Attempt current = selectedAttempt.get();
        return current != null && current.id().equals(attemptId);
    }
}
