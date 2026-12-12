package com.jinloes.behavioral_plugin.state;

import com.jinloes.behavioral_plugin.catalog.QuestionCatalog;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BehavioralProgressTest {
    @Test
    void tracksSelectionsHintsMonotonicVerdictsAndSettings() {
        BehavioralProgress progress = new BehavioralProgress();
        assertThat(progress.selectedQuestion()).isEmpty();
        assertThat(progress.targetLevel()).isEqualTo(QuestionCatalog.DEFAULT_LEVEL);

        progress.selectQuestion("course-correct-off-track-project");
        assertThat(progress.selectedQuestion()).isEqualTo("course-correct-off-track-project");

        progress.setTargetLevel("Senior");
        assertThat(progress.targetLevel()).isEqualTo("Senior");

        progress.selectAttempt("course-correct-off-track-project", "a1");
        assertThat(progress.selectedAttempt("course-correct-off-track-project")).isEqualTo("a1");
        progress.renameAttempt("a1", "  Migration Reset  ");
        assertThat(progress.attemptLabel("a1")).isEqualTo("Migration Reset");
        progress.renameAttempt("a1", "   ");
        assertThat(progress.attemptLabel("a1")).isEmpty();

        assertThat(progress.revealNextHint("a1")).isEqualTo(1);
        assertThat(progress.revealNextHint("a1")).isEqualTo(2);
        assertThat(progress.revealNextHint("a1")).isEqualTo(3);
        assertThat(progress.revealNextHint("a1")).isEqualTo(3);

        progress.recordVerdict("q1", "Lean hire");
        progress.recordVerdict("q1", "Strong hire");
        progress.recordVerdict("q1", "No hire");
        assertThat(progress.bestVerdicts().get("q1")).isEqualTo("Strong hire");

        progress.clearAttempt("a1");
        assertThat(progress.hintsRevealed("a1")).isZero();
        progress.selectAttempt("course-correct-off-track-project", "");
        assertThat(progress.selectedAttempt("course-correct-off-track-project")).isEmpty();

        progress.updateInterviewerSettings(" /usr/local/bin/copilot ", " gpt-5 ", 90);
        assertThat(progress.cliPath()).isEqualTo("/usr/local/bin/copilot");
        assertThat(progress.model()).isEqualTo("gpt-5");
        assertThat(progress.timeoutSeconds()).isEqualTo(90);

        progress.updateInterviewerSettings(null, null, 0);
        assertThat(progress.timeoutSeconds()).isEqualTo(BehavioralProgress.DEFAULT_TIMEOUT_SECONDS);
        progress.updateInterviewerSettings("", "", 10);
        assertThat(progress.timeoutSeconds()).isEqualTo(BehavioralProgress.DEFAULT_TIMEOUT_SECONDS);
        progress.updateInterviewerSettings("", "", 900);
        assertThat(progress.timeoutSeconds()).isEqualTo(BehavioralProgress.DEFAULT_TIMEOUT_SECONDS);
        progress.selectQuestion(null);
        assertThat(progress.selectedQuestion()).isEmpty();
        progress.recordVerdict(null, "Hire");
        progress.recordVerdict(" ", "Hire");
        progress.recordVerdict("q2", null);
        progress.recordVerdict("q2", "");
        progress.recordVerdict("q2", "Unknown");
        assertThat(progress.bestVerdicts()).doesNotContainKey("q2");

        BehavioralProgress.Data nullMap = new BehavioralProgress.Data();
        nullMap.bestVerdicts = null;
        progress.loadState(nullMap);
        assertThat(progress.bestVerdicts()).isEmpty();

        BehavioralProgress.Data dirty = new BehavioralProgress.Data();
        dirty.timeoutSeconds = 5;
        dirty.bestVerdicts.put("q-bad", "");
        dirty.bestVerdicts.put("q-good", "Hire");
        progress.loadState(dirty);
        assertThat(progress.timeoutSeconds()).isEqualTo(BehavioralProgress.DEFAULT_TIMEOUT_SECONDS);
        assertThat(progress.bestVerdicts()).containsOnlyKeys("q-good");
        assertThat(progress.getState()).isSameAs(dirty);
    }
}
