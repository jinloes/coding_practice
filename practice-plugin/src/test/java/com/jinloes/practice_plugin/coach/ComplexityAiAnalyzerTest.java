package com.jinloes.practice_plugin.coach;

import com.jinloes.practice_plugin.catalog.ExerciseCatalog;
import com.jinloes.practice_plugin.catalog.ExerciseCatalog.Exercise;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ComplexityAiAnalyzerTest {
    @Test
    void buildsPromptWithExerciseTargetsAndDelimitedSource() {
        Exercise exercise = ExerciseCatalog.find("longest-unique-substring");
        String prompt = ComplexityAiAnalyzer.buildPrompt(exercise, "class Solution { int f() { return 1; } }");

        assertThat(prompt)
                .contains("Title: " + exercise.title())
                .contains("Target time: " + exercise.intendedTime())
                .contains("Target space: " + exercise.intendedSpace())
                .contains("<learner_code>\nclass Solution { int f() { return 1; } }\n</learner_code>")
                .contains("NOT cumulative GC allocation churn");
    }

    @Test
    void truncatesOversizedStatementAndSourceAndHandlesNullSource() {
        Exercise exercise = new Exercise(
                "big-id",
                "Big",
                List.of("Arrays"),
                "Easy",
                "S".repeat(ComplexityAiAnalyzer.MAX_STATEMENT_CHARS + 50),
                List.of(new ExerciseCatalog.Example("1", "1")),
                List.of("h1", "h2", "h3"),
                "int",
                "1",
                "O(n)",
                "O(1)",
                1,
                1);

        String prompt = ComplexityAiAnalyzer.buildPrompt(exercise, "C".repeat(ComplexityAiAnalyzer.MAX_SOURCE_CHARS + 50));
        assertThat(prompt).contains("... [truncated]");

        String nullSourcePrompt = ComplexityAiAnalyzer.buildPrompt(exercise, null);
        assertThat(nullSourcePrompt).contains("<learner_code>\n\n</learner_code>");
    }

    @Test
    void parsesValidAndFencedJsonResponses() throws Exception {
        ComplexityAiAnalyzer.Result direct = ComplexityAiAnalyzer.parse(
                "{\"time\":\"O(n)\",\"space\":\"O(1)\",\"timeMatchesTarget\":true,"
                        + "\"spaceMatchesTarget\":true,\"summary\":\"Sliding window with bounded set.\"}");
        assertThat(direct.time()).isEqualTo("O(n)");
        assertThat(direct.space()).isEqualTo("O(1)");
        assertThat(direct.timeMatchesTarget()).isTrue();
        assertThat(direct.spaceMatchesTarget()).isTrue();
        assertThat(direct.summary()).isEqualTo("Sliding window with bounded set.");

        ComplexityAiAnalyzer.Result fenced = ComplexityAiAnalyzer.parse(
                "```json\n{\"time\":\" O(n^2) \",\"space\":\" O(n) \","
                        + "\"timeMatchesTarget\":false,\"spaceMatchesTarget\":\"yes\",\"summary\":123}\n```");
        assertThat(fenced.time()).isEqualTo("O(n^2)");
        assertThat(fenced.space()).isEqualTo("O(n)");
        assertThat(fenced.timeMatchesTarget()).isFalse();
        assertThat(fenced.spaceMatchesTarget()).isFalse();
        assertThat(fenced.summary()).isEmpty();

        ComplexityAiAnalyzer.Result missingBooleans = ComplexityAiAnalyzer.parse(
                "{\"time\":\"O(n)\",\"space\":\"O(1)\",\"spaceMatchesTarget\":[]}");
        assertThat(missingBooleans.timeMatchesTarget()).isFalse();
        assertThat(missingBooleans.spaceMatchesTarget()).isFalse();
    }

    @Test
    void rejectsEmptyMissingInvalidOrIncompleteJsonResponses() {
        assertThatThrownBy(() -> ComplexityAiAnalyzer.parse(null))
                .isInstanceOf(CopilotCoach.CoachException.class)
                .hasMessageContaining("empty response");
        assertThatThrownBy(() -> ComplexityAiAnalyzer.parse("   "))
                .isInstanceOf(CopilotCoach.CoachException.class)
                .hasMessageContaining("empty response");
        assertThatThrownBy(() -> ComplexityAiAnalyzer.parse("no braces here"))
                .isInstanceOf(CopilotCoach.CoachException.class)
                .hasMessageContaining("did not contain a JSON object");
        assertThatThrownBy(() -> ComplexityAiAnalyzer.parse("} before {"))
                .isInstanceOf(CopilotCoach.CoachException.class)
                .hasMessageContaining("did not contain a JSON object");
        assertThatThrownBy(() -> ComplexityAiAnalyzer.parse("{not valid json}"))
                .isInstanceOf(CopilotCoach.CoachException.class)
                .hasMessageContaining("invalid JSON");
        assertThatThrownBy(() -> ComplexityAiAnalyzer.parse("{\"time\":\"O(n)\"}"))
                .isInstanceOf(CopilotCoach.CoachException.class)
                .hasMessageContaining("omitted time or space");
        assertThatThrownBy(() -> ComplexityAiAnalyzer.parse("{\"time\":123,\"space\":\"O(1)\"}"))
                .isInstanceOf(CopilotCoach.CoachException.class)
                .hasMessageContaining("omitted time or space");
        assertThatThrownBy(() -> ComplexityAiAnalyzer.parse("{\"time\":[],\"space\":\"O(1)\",\"timeMatchesTarget\":{}}"))
                .isInstanceOf(CopilotCoach.CoachException.class)
                .hasMessageContaining("omitted time or space");
    }

    @Test
    void normalizesNullRecordFields() {
        ComplexityAiAnalyzer.Result result = new ComplexityAiAnalyzer.Result(null, null, false, false, null);
        assertThat(result.time()).isEmpty();
        assertThat(result.space()).isEmpty();
        assertThat(result.summary()).isEmpty();
    }
}
