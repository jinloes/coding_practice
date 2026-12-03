package com.jinloes.practice_plugin.catalog;

import com.jinloes.practice_plugin.catalog.ExerciseApproaches.Approach;
import com.jinloes.practice_plugin.catalog.ExerciseApproaches.Tier;
import com.jinloes.practice_plugin.catalog.ExerciseCatalog.Exercise;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExerciseApproachesTest {
    @Test
    void loadsInterviewAcceptedAndOptimalApproachesForMultiApproachExercises() {
        Exercise lis = ExerciseCatalog.find("longest-increasing-subsequence");
        List<Approach> approaches = ExerciseApproaches.forExercise(lis);
        assertThat(approaches).hasSize(2);
        assertThat(ExerciseApproaches.interviewAccepted(lis)).isPresent();
        assertThat(ExerciseApproaches.interviewAccepted(lis).orElseThrow().time()).isEqualTo("O(n^2)");

        Exercise pairSum = ExerciseCatalog.find("pair-sum");
        assertThat(ExerciseApproaches.forExercise(pairSum)).isEmpty();
        assertThat(ExerciseApproaches.interviewAccepted(pairSum)).isEmpty();
        assertThat(ExerciseApproaches.interviewAccepted(List.of(
                new Approach("Hash Map", Tier.OPTIMAL, "O(n)", "O(n)", "Single pass")))).isEmpty();
    }

    @Test
    void validatesTierAndManifestParsing() {
        assertThat(Tier.INTERVIEW_ACCEPTED.key()).isEqualTo("interview-accepted");
        assertThat(Tier.INTERVIEW_ACCEPTED.label()).isEqualTo("Interview-accepted");
        assertThat(Tier.OPTIMAL.key()).isEqualTo("optimal");
        assertThat(Tier.OPTIMAL.label()).isEqualTo("Optimal");
        assertThat(Tier.parse(" INTERVIEW-ACCEPTED ")).isEqualTo(Tier.INTERVIEW_ACCEPTED);
        assertThat(Tier.parse("optimal")).isEqualTo(Tier.OPTIMAL);

        assertThatThrownBy(() -> Tier.parse(null)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> Tier.parse("  ")).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> Tier.parse("brute")).isInstanceOf(IllegalStateException.class);

        assertThat(ExerciseApproaches.parse("a", "{}")).isEmpty();
        assertThatThrownBy(() -> ExerciseApproaches.parse("a", "not-json"))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> ExerciseApproaches.parse("a", "[]"))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> ExerciseApproaches.parse("a", "{\"approaches\": []}"))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> ExerciseApproaches.parse("a", "{\"approaches\": \"bad\"}"))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> ExerciseApproaches.parse("a", "{\"approaches\": [123]}"))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> ExerciseApproaches.parse("a",
                "{\"approaches\": [{\"name\": \"\", \"tier\": \"optimal\", \"time\": \"O(n)\", \"space\": \"O(1)\", \"summary\": \"s\"}]}"))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> ExerciseApproaches.parse("a",
                "{\"approaches\": [{\"name\": 1, \"tier\": \"optimal\", \"time\": \"O(n)\", \"space\": \"O(1)\", \"summary\": \"s\"}]}"))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> ExerciseApproaches.parse("a",
                "{\"approaches\": [{\"tier\": \"optimal\", \"time\": \"O(n)\", \"space\": \"O(1)\", \"summary\": \"s\"}]}"))
                .isInstanceOf(IllegalStateException.class);
    }
}
