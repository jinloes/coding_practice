package com.jinloes.practice_plugin.catalog;

import com.jinloes.practice_plugin.catalog.ExerciseCatalog.Exercise;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SimilarExercisesTest {
    @Test
    void recommendsSimilarProblemsForAnyExerciseIncludingSymmetricExplicitPins() {
        Exercise rateLimiter = ExerciseCatalog.find("sliding-window-rate-limiter");
        List<Exercise> similar = SimilarExercises.forExercise(rateLimiter);
        assertThat(similar)
                .hasSize(SimilarExercises.DEFAULT_LIMIT)
                .doesNotContain(rateLimiter);
        assertThat(similar.getFirst().id()).isEqualTo("credit-window-rate-limiter");

        // Symmetric: credit-window-rate-limiter also surfaces sliding-window-rate-limiter first.
        Exercise creditLimiter = ExerciseCatalog.find("credit-window-rate-limiter");
        assertThat(SimilarExercises.forExercise(creditLimiter))
                .extracting(Exercise::id)
                .contains("sliding-window-rate-limiter");
    }

    @Test
    void respectsLimitsAndHandlesMissingOrZeroScoreCandidates() {
        Exercise pairSum = ExerciseCatalog.find("pair-sum");
        assertThat(SimilarExercises.forExercise(pairSum, 0)).isEmpty();
        assertThat(SimilarExercises.forExercise(pairSum, 2)).hasSize(2);

        Exercise isolated = new Exercise(
                "unique-xyz-problem", "Unique", List.of("UniqueTopic"), "Hard", "Statement",
                List.of(), List.of(), "x", "1", "O(1)", "O(1)", 0, 0);
        List<Exercise> ranked = SimilarExercises.rank(
                isolated,
                List.of(isolated, pairSum),
                Map.of(isolated.id(), List.of("non-existent-id", isolated.id(), pairSum.id(), pairSum.id())),
                1);
        assertThat(ranked).containsExactly(pairSum);

        List<Exercise> deduped = SimilarExercises.rank(
                isolated,
                List.of(isolated, pairSum),
                Map.of(isolated.id(), List.of(pairSum.id(), pairSum.id())),
                2);
        assertThat(deduped).containsExactly(pairSum);

        List<Exercise> noMatches = SimilarExercises.rank(isolated, List.of(isolated, pairSum), Map.of(), 5);
        assertThat(noMatches).isEmpty();
    }

    @Test
    void validatesExplicitSimilarFieldParsing() {
        assertThat(SimilarExercises.parseSimilar("a", "{}")).isEmpty();
        assertThat(SimilarExercises.parseSimilar("a", "{\"similar\": [\"b\", \"c\"]}")).containsExactly("b", "c");

        assertThatThrownBy(() -> SimilarExercises.parseSimilar("a", "not-json"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Malformed");
        assertThatThrownBy(() -> SimilarExercises.parseSimilar("a", "[]"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Malformed");
        assertThatThrownBy(() -> SimilarExercises.parseSimilar("a", "{\"similar\": \"b\"}"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("must be an array");
        assertThatThrownBy(() -> SimilarExercises.parseSimilar("a", "{\"similar\": [123]}"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("invalid similar ID");
        assertThatThrownBy(() -> SimilarExercises.parseSimilar("a", "{\"similar\": [{}]}"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("invalid similar ID");
        assertThatThrownBy(() -> SimilarExercises.parseSimilar("a", "{\"similar\": [\"  \"]}"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("invalid similar ID");
        assertThatThrownBy(() -> SimilarExercises.parseSimilar("a", "{\"similar\": [\"a\"]}"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("self or duplicate");
        assertThatThrownBy(() -> SimilarExercises.parseSimilar("a", "{\"similar\": [\"b\", \"b\"]}"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("self or duplicate");
    }
}
