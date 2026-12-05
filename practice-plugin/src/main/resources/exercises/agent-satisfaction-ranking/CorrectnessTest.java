package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void emptyTrackerReturnsNoQualifiedAgents() {
        assertThat(new Solution().qualifiedAgents(1)).isEmpty();
    }

    @Test
    void breaksAverageTiesByHigherCountBeforeAlphabeticalOrder() {
        Solution tracker = new Solution();
        // Insert lower-count and alphabetically-earlier agents first so neither
        // insertion order nor alphabetical order alone can pass.
        tracker.recordScore("ava", 4);

        tracker.recordScore("zoe", 4);
        tracker.recordScore("zoe", 4);
        tracker.recordScore("zoe", 4);

        tracker.recordScore("ben", 5);
        tracker.recordScore("ben", 4);
        tracker.recordScore("ben", 3);

        tracker.recordScore("mia", 5);
        tracker.recordScore("mia", 3);

        assertThat(tracker.qualifiedAgents(1))
                .containsExactly("ben", "zoe", "mia", "ava");
    }

    @Test
    void distinguishesCloseFractionalAveragesWithoutTruncation() {
        Solution tracker = new Solution();
        // 19 / 4 = 4.75 vs 14 / 3 = 4.666... vs 9 / 2 = 4.5
        tracker.recordScore("rio", 5);
        tracker.recordScore("rio", 5);
        tracker.recordScore("rio", 5);
        tracker.recordScore("rio", 4);

        tracker.recordScore("nia", 5);
        tracker.recordScore("nia", 5);
        tracker.recordScore("nia", 4);

        tracker.recordScore("leo", 5);
        tracker.recordScore("leo", 4);

        assertThat(tracker.qualifiedAgents(2)).containsExactly("rio", "nia", "leo");
    }

    @Test
    void updatesRankingsAcrossRepeatedQueriesAsNewScoresArrive() {
        Solution tracker = new Solution();
        tracker.recordScore("dev", 3);
        tracker.recordScore("sam", 5);
        List<String> firstSnapshot = tracker.qualifiedAgents(1);
        assertThat(firstSnapshot).containsExactly("sam", "dev");

        tracker.recordScore("sam", 1);
        tracker.recordScore("dev", 5);
        // dev: 8/2 = 4.0, sam: 6/2 = 3.0
        assertThat(tracker.qualifiedAgents(2)).containsExactly("dev", "sam");
        assertThat(firstSnapshot).containsExactly("sam", "dev");
    }

    @Test
    void rejectsOutOfRangeScoresBlankAgentsAndInvalidThresholds() {
        Solution tracker = new Solution();
        assertThatThrownBy(() -> tracker.recordScore("", 5))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> tracker.recordScore("   ", 5))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> tracker.recordScore(null, 5))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> tracker.recordScore("mia", 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> tracker.recordScore("mia", 6))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> tracker.qualifiedAgents(0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> tracker.qualifiedAgents(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void handlesLargeScoreCountsWithoutIntegerOverflow() {
        Solution tracker = new Solution();
        // 30_000 ratings => sum * count exceeds 32-bit int range (4.5e9 > Integer.MAX_VALUE).
        // Winner ("zoe") is also alphabetically after "alpha".
        for (int i = 0; i < 30_000; i++) {
            tracker.recordScore("alpha", i == 29_999 ? 4 : 5);
            tracker.recordScore("zoe", 5);
        }
        assertThat(tracker.qualifiedAgents(30_000)).containsExactly("zoe", "alpha");
    }
}
