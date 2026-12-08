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
    void recommendsStrictlyEasierWarmupsOverallAndByTopic() {
        Exercise pairSum = ExerciseCatalog.find("pair-sum");
        assertThat(SimilarExercises.easierFor(pairSum)).isEmpty();
        assertThat(SimilarExercises.easierForTopic(pairSum, "Arrays")).isEmpty();

        Exercise rainwater = ExerciseCatalog.find("trapped-rainwater");
        List<Exercise> warmups = SimilarExercises.easierFor(rainwater);
        assertThat(warmups)
                .hasSize(SimilarExercises.DEFAULT_LIMIT)
                .allSatisfy(exercise -> assertThat(exercise.difficulty()).isIn("Easy", "Medium"));
        assertThat(SimilarExercises.easierFor(rainwater, 0)).isEmpty();
        assertThat(SimilarExercises.easierFor(rainwater, 2)).hasSize(2);

        List<Exercise> twoPointerWarmups = SimilarExercises.easierForTopic(rainwater, "Two Pointers");
        assertThat(twoPointerWarmups)
                .isNotEmpty()
                .allSatisfy(exercise -> {
                    assertThat(exercise.difficulty()).isIn("Easy", "Medium");
                    assertThat(exercise.topics()).contains("Two Pointers");
                });
        assertThat(SimilarExercises.easierForTopic(rainwater, "Two Pointers", 2)).hasSize(2);

        Exercise slidingWindowMax = ExerciseCatalog.find("sliding-window-maximum");
        List<Exercise> queueWarmups = SimilarExercises.easierForTopic(slidingWindowMax, "Queues");
        assertThat(queueWarmups)
                .isNotEmpty()
                .allSatisfy(exercise -> {
                    assertThat(exercise.difficulty()).isIn("Easy", "Medium");
                    assertThat(exercise.topics()).contains("Queues");
                });

        // Exercise synthetic ranking branches: pins (missing, self, same/harder, wrong topic, duplicate, limit hit),
        // zero-score exclusion, and loop termination with fewer results than limit.
        Exercise hardTarget = new Exercise(
                "hard-graph-tree", "Hard Target", List.of("TopicA", "TopicB"), "Hard", "Statement",
                List.of(), List.of(), "x", "1", "O(n)", "O(n)", 0, 0);
        Exercise mediumMatchA = new Exercise(
                "med-a", "Med A", List.of("TopicA"), "Medium", "Statement",
                List.of(), List.of(), "x", "1", "O(n)", "O(n)", 0, 0);
        Exercise easyMatchA = new Exercise(
                "easy-a", "Easy A", List.of("TopicA"), "Easy", "Statement",
                List.of(), List.of(), "x", "1", "O(n)", "O(n)", 0, 0);
        Exercise easyMatchB = new Exercise(
                "easy-b", "Easy B", List.of("TopicB"), "Easy", "Statement",
                List.of(), List.of(), "x", "1", "O(n)", "O(n)", 0, 0);
        Exercise easyUnrelated = new Exercise(
                "easy-unrelated", "Easy Unrelated", List.of("OtherTopic"), "Easy", "Statement",
                List.of(), List.of(), "x", "1", "O(n)", "O(n)", 0, 0);
        Exercise hardSibling = new Exercise(
                "hard-sibling", "Hard Sibling", List.of("TopicA"), "Hard", "Statement",
                List.of(), List.of(), "x", "1", "O(n)", "O(n)", 0, 0);

        List<Exercise> catalog = List.of(
                hardTarget, mediumMatchA, easyMatchA, easyMatchB, easyUnrelated, hardSibling);
        Map<String, List<String>> pins = Map.of(
                hardTarget.id(), List.of("missing-id", hardTarget.id(), hardSibling.id(),
                        easyMatchB.id(), easyMatchB.id(), mediumMatchA.id()));

        assertThat(SimilarExercises.rankEasier(hardTarget, null, catalog, pins, 1))
                .containsExactly(easyMatchB);
        assertThat(SimilarExercises.rankEasier(hardTarget, null, catalog, pins, 5))
                .containsExactly(easyMatchB, mediumMatchA, easyMatchA);
        assertThat(SimilarExercises.rankEasier(hardTarget, "TopicA", catalog, pins, 5))
                .containsExactly(mediumMatchA, easyMatchA);
        assertThat(SimilarExercises.rankEasier(hardTarget, null, catalog, Map.of(), 5))
                .containsExactly(easyMatchA, mediumMatchA, easyMatchB);
        assertThat(SimilarExercises.rankEasier(hardTarget, null, catalog, Map.of(), 2))
                .containsExactly(easyMatchA, mediumMatchA);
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
