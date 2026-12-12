package com.jinloes.behavioral_plugin.interview;

import com.jinloes.behavioral_plugin.catalog.QuestionCatalog;
import com.jinloes.behavioral_plugin.catalog.QuestionCatalog.Question;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InterviewTest {
    @Test
    void copilotArgumentsKeepAllToolsDisabled() {
        List<String> base = CopilotInterviewer.arguments("/bin/copilot", "");
        assertThat(base).containsExactly(
                "/bin/copilot", "-s", "--no-custom-instructions",
                "--disable-builtin-mcps", "--available-tools=" + CopilotInterviewer.NO_TOOLS, "--no-ask-user");
        assertThat(base).noneMatch(arg -> arg.startsWith("--allow-"));

        List<String> withModel = CopilotInterviewer.arguments("/bin/copilot", " gpt-5 ");
        assertThat(withModel).contains("--model=gpt-5");
        assertThat(withModel).noneMatch(arg -> arg.startsWith("--allow-"));
    }

    @Test
    void runsFakeCliProcessAndHandlesErrors(@TempDir Path tempDir) throws Exception {
        Path okScript = tempDir.resolve("fake-copilot-ok.sh");
        Files.writeString(okScript, "#!/bin/sh\ncat >/dev/null\necho '{\"verdict\":\"Hire\",\"summary\":\"Good\"}'\n",
                StandardCharsets.UTF_8);
        assertThat(okScript.toFile().setExecutable(true)).isTrue();

        CopilotInterviewer interviewer = new CopilotInterviewer(
                tempDir.resolve("runs"), List.of("/bin/sh"), "nonexistent-copilot-binary", 10);
        String output = interviewer.review("prompt",
                new CopilotInterviewer.Settings(okScript.toString(), "", 30), () -> false);
        assertThat(output).contains("\"verdict\":\"Hire\"");

        Path failScript = tempDir.resolve("fake-copilot-fail.sh");
        Files.writeString(failScript, "#!/bin/sh\necho 'auth error' >&2\nexit 2\n", StandardCharsets.UTF_8);
        assertThat(failScript.toFile().setExecutable(true)).isTrue();
        assertThatThrownBy(() -> interviewer.review("x".repeat(128 * 1024),
                new CopilotInterviewer.Settings(failScript.toString(), "gpt-5", 30), () -> false))
                .isInstanceOf(CopilotInterviewer.InterviewException.class)
                .hasMessageContaining("exit 2")
                .hasMessageContaining("auth error");

        Path pidFile = tempDir.resolve("slow.pid");
        Path slowScript = tempDir.resolve("fake-copilot-slow.sh");
        Files.writeString(slowScript,
                "#!/bin/sh\necho $$ > '" + pidFile + ".tmp' && mv '" + pidFile + ".tmp' '" + pidFile + "'\nsleep 10\n",
                StandardCharsets.UTF_8);
        assertThat(slowScript.toFile().setExecutable(true)).isTrue();
        assertThatThrownBy(() -> interviewer.review("prompt",
                new CopilotInterviewer.Settings(slowScript.toString(), "", 30), () -> true))
                .isInstanceOf(CopilotInterviewer.InterviewException.class)
                .hasMessageContaining("cancelled");

        Files.deleteIfExists(pidFile);
        Thread caller = Thread.currentThread();
        Thread interrupter = new Thread(() -> {
            long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(5);
            while (!Files.isRegularFile(pidFile) && System.nanoTime() < deadline) {
                Thread.onSpinWait();
            }
            caller.interrupt();
        });
        interrupter.start();
        try {
            assertThatThrownBy(() -> interviewer.review("prompt",
                    new CopilotInterviewer.Settings(slowScript.toString(), "", 30), () -> false))
                    .isInstanceOf(CopilotInterviewer.InterviewException.class)
                    .hasMessageContaining("interrupted");
            assertThat(Thread.currentThread().isInterrupted()).isTrue();
        } finally {
            Thread.interrupted();
            interrupter.join(2_000);
        }
        assertThat(pidFile).isRegularFile();
        long pid = Long.parseLong(Files.readString(pidFile, StandardCharsets.UTF_8).trim());
        assertThat(ProcessHandle.of(pid).map(ProcessHandle::isAlive).orElse(false)).isFalse();

        assertThatThrownBy(() -> interviewer.resolveExecutable(tempDir.resolve("missing").toString()))
                .isInstanceOf(CopilotInterviewer.InterviewException.class)
                .hasMessageContaining("was not found");
        assertThatThrownBy(() -> interviewer.resolveExecutable(""))
                .isInstanceOf(CopilotInterviewer.InterviewException.class)
                .hasMessageContaining("PATH");
    }

    @Test
    void buildsFencedPromptWithSignalsAndOptionalFollowUp() {
        Question q = QuestionCatalog.find("course-correct-off-track-project");
        String initial = InterviewPrompt.build(q, "Principal / Staff+", "My STAR story", List.of(), null);
        assertThat(initial).contains("<candidate_story>").contains("My STAR story").contains(q.signals().get(0));
        assertThat(initial).doesNotContain("Prior follow-up questions asked:");

        String followUp = InterviewPrompt.build(q, "Mid-Level", "My STAR story",
                List.of("What would you do differently?"), "I would add weekly milestones.");
        assertThat(followUp).contains("<candidate_followup>").contains("I would add weekly milestones.");
        assertThat(InterviewPrompt.build(q, "Senior", "", List.of(), "")).contains("Senior");
    }

    @Test
    void parsesValidAndInvalidFeedbackAndRoundTripsStoredJson() {
        String valid = """
                Here is your feedback:
                {
                  "verdict": "Strong hire",
                  "summary": "Clear Principal-level leadership.",
                  "dimensions": [
                    {"name": "STAR structure & clarity", "score": 4, "strengths": ["Crisp"], "gaps": []}
                  ],
                  "followUpQuestions": ["How did you align executives?"],
                  "missedSignals": []
                }
                """;
        InterviewFeedback parsed = InterviewFeedback.parse(valid);
        assertThat(parsed.parsed()).isTrue();
        assertThat(parsed.verdict()).isEqualTo("Strong hire");
        assertThat(parsed.dimensions()).hasSize(1);
        assertThat(parsed.followUpQuestions()).containsExactly("How did you align executives?");

        InterviewFeedback.Stored stored = new InterviewFeedback.Stored(
                parsed, "fp1", "gpt-5", "2026-12-11T00:00:00Z", "Principal / Staff+", "initial", "");
        InterviewFeedback.Stored restored = InterviewFeedback.Stored.fromJson(stored.toJson());
        assertThat(restored.feedback().verdict()).isEqualTo("Strong hire");

        assertThat(InterviewFeedback.parse(null).parsed()).isFalse();
        assertThat(InterviewFeedback.parse("plain text").parsed()).isFalse();
        assertThat(InterviewFeedback.parse("{\"verdict\":\"Unknown\"}").parsed()).isFalse();
        assertThat(InterviewFeedback.parse("{broken}").parsed()).isFalse();
        assertThat(InterviewFeedback.parse(
                "{\"verdict\":\"Hire\",\"dimensions\":\"bad\",\"followUpQuestions\":[{}]}").parsed()).isTrue();
        assertThat(InterviewFeedback.parse(
                "{\"verdict\":\"Hire\",\"summary\":\"ok\",\"dimensions\":[{\"name\":\"STAR\",\"score\":\"3/4\"}]}").parsed()).isFalse();
        assertThat(InterviewFeedback.parse(
                "{\"verdict\":\"Hire\",\"summary\":\"ok\",\"dimensions\":[{\"name\":\"STAR\",\"score\":true}]}").parsed()).isFalse();
        assertThat(InterviewFeedback.parse(
                "{\"verdict\":\"Hire\",\"summary\":\"ok\",\"dimensions\":[{\"name\":\"STAR\",\"score\":NaN}]}").parsed()).isFalse();
        assertThatThrownBy(() -> InterviewFeedback.Stored.fromJson("{}"))
                .isInstanceOf(IllegalStateException.class);
    }
}
