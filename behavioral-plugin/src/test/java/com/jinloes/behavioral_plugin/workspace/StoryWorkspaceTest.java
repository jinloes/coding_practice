package com.jinloes.behavioral_plugin.workspace;

import com.jinloes.behavioral_plugin.catalog.QuestionCatalog;
import com.jinloes.behavioral_plugin.interview.InterviewFeedback;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StoryWorkspaceTest {
    @Test
    void createsReadsFingerprintsStoresFeedbackAndDeletesAttempts(@TempDir Path tempDir) throws IOException {
        StoryWorkspace workspace = new StoryWorkspace(tempDir);
        String qId = QuestionCatalog.all().get(0).id();

        assertThat(workspace.attempts(qId)).isEmpty();
        StoryWorkspace.Attempt attempt = workspace.createAttempt(qId);
        assertThat(attempt.storyFile()).isRegularFile();
        assertThat(workspace.readStory(qId, attempt.id())).contains("## Situation");
        assertThat(workspace.attempts(qId)).hasSize(1);

        String fp1 = workspace.fingerprint(qId, attempt.id());
        Files.writeString(attempt.storyFile(), "Updated STAR story", StandardCharsets.UTF_8);
        String fp2 = workspace.fingerprint(qId, attempt.id());
        assertThat(fp2).isNotEqualTo(fp1);

        assertThat(workspace.feedbackHistory(qId, attempt.id())).isEmpty();
        InterviewFeedback fb = new InterviewFeedback(true, "Hire", "Strong scope.",
                List.of(new InterviewFeedback.Dimension("STAR structure & clarity", 4, List.of("Clear"), List.of())),
                List.of("What would you change?"), List.of(), "{}");
        workspace.saveFeedback(qId, attempt.id(),
                new InterviewFeedback.Stored(fb, fp2, "gpt-test", "2026-12-11T00:00:00Z", "Principal / Staff+", "initial", ""));
        assertThat(workspace.feedbackHistory(qId, attempt.id())).hasSize(1);

        // Corrupt feedback JSON should be skipped without breaking history loading.
        Files.writeString(attempt.directory().resolve(StoryWorkspace.FEEDBACK_DIR).resolve("99999999-corrupt.json"),
                "{not valid json", StandardCharsets.UTF_8);
        assertThat(workspace.feedbackHistory(qId, attempt.id())).hasSize(1);

        // Saving feedback must not alter attempt creation timestamp or ordering.
        java.time.Instant originalCreatedAt = workspace.attempts(qId).get(0).createdAt();
        Files.setLastModifiedTime(attempt.directory(),
                java.nio.file.attribute.FileTime.from(originalCreatedAt.plusSeconds(3600)));
        assertThat(workspace.attempts(qId).get(0).createdAt()).isEqualTo(originalCreatedAt);

        workspace.deleteAttempt(qId, attempt.id());
        assertThat(workspace.attempts(qId)).isEmpty();
    }

    @Test
    void rejectsPathTraversalIds(@TempDir Path tempDir) {
        StoryWorkspace workspace = new StoryWorkspace(tempDir);
        assertThatThrownBy(() -> workspace.attempts("../etc")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> workspace.attemptDir("a/b", "c")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> workspace.attemptDir("a", " ")).isInstanceOf(IllegalArgumentException.class);
    }
}
