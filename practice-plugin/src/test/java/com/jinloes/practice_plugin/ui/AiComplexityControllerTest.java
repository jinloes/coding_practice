package com.jinloes.practice_plugin.ui;

import com.jinloes.practice_plugin.catalog.ExerciseCatalog;
import com.jinloes.practice_plugin.catalog.ExerciseCatalog.Exercise;
import com.jinloes.practice_plugin.coach.CopilotCoach;
import com.jinloes.practice_plugin.run.CheckResult;
import com.jinloes.practice_plugin.state.ManagedPracticeProgress;
import com.jinloes.practice_plugin.workspace.ManagedPracticeWorkspace;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.JComponent;
import javax.swing.JPanel;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class AiComplexityControllerTest {
    @TempDir Path temporary;

    @Test
    void skipsWhenOptInDisabledOrAttemptDidNotPass() {
        ManagedPracticeProgress progress = new ManagedPracticeProgress();
        Exercise exercise = ExerciseCatalog.find("longest-unique-substring");
        ManagedPracticeWorkspace.Attempt attempt = new ManagedPracticeWorkspace.Attempt(
                "longest-unique-substring-1", exercise.id(), "1", temporary.resolve("Solution.java"));
        progress.record(attempt.id(), exercise.id(), "fp-1",
                new CheckResult(CheckResult.Status.PASSED, 5, 0, "passed"));

        RecordingView view = new RecordingView();
        ResultsView results = new ResultsView(view);
        AtomicInteger calls = new AtomicInteger();
        AiComplexityController controller = new AiComplexityController(
                null, progress, results, () -> attempt, () -> true,
                (prompt, settings, canceled) -> {
                    calls.incrementAndGet();
                    return "{}";
                },
                ignored -> "class Solution {}",
                Runnable::run,
                Runnable::run);

        controller.onCheckFinished(attempt.id(), exercise.id());
        assertThat(calls.get()).isZero();
        assertThat(results.aiComplexity()).isNull();

        progress.getState().coachAutoAnalyzeComplexity = true;
        progress.record(attempt.id(), exercise.id(), "fp-2",
                new CheckResult(CheckResult.Status.ASSERTION_FAILED, 5, 1, "failed"));
        controller.onCheckFinished(attempt.id(), exercise.id());
        assertThat(calls.get()).isZero();
    }

    @Test
    void runsOnPassPersistsResultAndServesFingerprintCache() {
        ManagedPracticeProgress progress = new ManagedPracticeProgress();
        progress.getState().coachAutoAnalyzeComplexity = true;
        progress.getState().coachModel = "gpt-5";
        Exercise exercise = ExerciseCatalog.find("longest-unique-substring");
        ManagedPracticeWorkspace.Attempt attempt = new ManagedPracticeWorkspace.Attempt(
                "longest-unique-substring-1", exercise.id(), "1", temporary.resolve("Solution.java"));
        progress.record(attempt.id(), exercise.id(), "fp-1",
                new CheckResult(CheckResult.Status.PASSED, 5, 0, "passed"));

        RecordingView view = new RecordingView();
        ResultsView results = new ResultsView(view);
        AtomicInteger calls = new AtomicInteger();
        AiComplexityController controller = new AiComplexityController(
                null, progress, results, () -> attempt, () -> true,
                (prompt, settings, canceled) -> {
                    calls.incrementAndGet();
                    return "{\"time\":\"O(n)\",\"space\":\"O(1)\",\"timeMatchesTarget\":true,"
                            + "\"spaceMatchesTarget\":true,\"summary\":\"Bounded HashSet.\"}";
                },
                ignored -> "class Solution {}",
                Runnable::run,
                Runnable::run);

        controller.onCheckFinished(attempt.id(), exercise.id());
        assertThat(calls.get()).isEqualTo(1);
        assertThat(results.aiComplexity()).isNotNull();
        assertThat(results.aiComplexity().status()).isEqualTo("ready");
        assertThat(results.aiComplexity().time()).isEqualTo("O(n)");
        assertThat(results.aiComplexity().space()).isEqualTo("O(1)");
        assertThat(results.aiComplexity().model()).isEqualTo("gpt-5");

        // Second check with same fingerprint hits cache with 0 executor calls.
        results.clear();
        controller.onCheckFinished(attempt.id(), exercise.id());
        assertThat(calls.get()).isEqualTo(1);
        assertThat(results.aiComplexity()).isNotNull();
        assertThat(results.aiComplexity().status()).isEqualTo("ready");
    }

    @Test
    void surfacesErrorsAndCancelsOnEditOrDispose() {
        ManagedPracticeProgress progress = new ManagedPracticeProgress();
        progress.getState().coachAutoAnalyzeComplexity = true;
        Exercise exercise = ExerciseCatalog.find("longest-unique-substring");
        ManagedPracticeWorkspace.Attempt attempt = new ManagedPracticeWorkspace.Attempt(
                "longest-unique-substring-1", exercise.id(), "1", temporary.resolve("Solution.java"));
        progress.record(attempt.id(), exercise.id(), "fp-1",
                new CheckResult(CheckResult.Status.PASSED, 5, 0, "passed"));

        RecordingView view = new RecordingView();
        ResultsView results = new ResultsView(view);
        List<Runnable> pending = new ArrayList<>();
        AtomicReference<ManagedPracticeWorkspace.Attempt> current = new AtomicReference<>(attempt);

        AiComplexityController controller = new AiComplexityController(
                null, progress, results, current::get, () -> true,
                (prompt, settings, canceled) -> {
                    throw new CopilotCoach.CoachException("CLI missing");
                },
                ignored -> "class Solution {}",
                pending::add,
                Runnable::run);

        controller.onSettingsUpdated(attempt, exercise);
        assertThat(results.aiComplexity().status()).isEqualTo("loading");
        controller.onAttemptShown(attempt);
        assertThat(results.aiComplexity().status()).isEqualTo("loading");

        // Editing cancels the in-flight request so its deferred callback does nothing.
        controller.onAttemptEdited(attempt);
        assertThat(results.aiComplexity()).isNull();
        pending.forEach(Runnable::run);
        assertThat(results.aiComplexity()).isNull();

        // Next run surfaces the error cleanly.
        pending.clear();
        controller.onCheckFinished(attempt.id(), exercise.id());
        pending.forEach(Runnable::run);
        assertThat(results.aiComplexity().status()).isEqualTo("error");
        assertThat(results.aiComplexity().error()).contains("CLI missing");

        // Source read failure surfaces error without invoking executor.
        AiComplexityController unreadable = new AiComplexityController(
                null, progress, results, current::get, () -> true,
                (p, s, c) -> "{}",
                ignored -> {
                    throw new IOException("disk error");
                },
                Runnable::run,
                Runnable::run);
        unreadable.onCheckFinished(attempt.id(), exercise.id());
        assertThat(results.aiComplexity().status()).isEqualTo("error");
        assertThat(results.aiComplexity().error()).contains("disk error");
        controller.dispose();
    }

    private static final class RecordingView implements PageView {
        private final JPanel panel = new JPanel();
        PracticePage last;

        @Override
        public JComponent component() {
            return panel;
        }

        @Override
        public void show(PracticePage page) {
            last = page;
        }
    }
}
