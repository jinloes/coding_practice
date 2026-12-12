package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void nullStringThrows() {
        assertThatThrownBy(() -> Solution.minDeletions(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void nonLowercaseAsciiThrows() {
        assertThatThrownBy(() -> Solution.minDeletions("abC"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.minDeletions("ab1"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.minDeletions("a b"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void emptyAndSingleCharacterNeedNoDeletions() {
        assertThat(Solution.minDeletions("")).isEqualTo(0);
        assertThat(Solution.minDeletions("z")).isEqualTo(0);
        assertThat(Solution.minDeletions("aaaa")).isEqualTo(0);
    }

    @Test
    void multipleCharactersReducedToZeroDoNotCollide() {
        // 5 distinct characters each with count 1: keep 1, delete the other 4 to 0.
        assertThat(Solution.minDeletions("abcde")).isEqualTo(4);
    }

    @Test
    void cascadingCollisionsAcrossMultipleCounts() {
        // Counts: a:4, b:4, c:4, d:4 -> kept: 4, 3, 2, 1 -> deletions = 0 + 1 + 2 + 3 = 6.
        assertThat(Solution.minDeletions("aaaabbbbccccdddd")).isEqualTo(6);
    }

    @Test
    void cascadingDropsMultipleCharactersToZero() {
        // Counts: a:2, b:2, c:2, d:2 -> kept: 2, 1, 0, 0 -> deletions = 0 + 1 + 2 + 2 = 5.
        assertThat(Solution.minDeletions("aabbccdd")).isEqualTo(5);
    }

    @Test
    void alreadyUniqueFrequenciesReturnZero() {
        assertThat(Solution.minDeletions("abbcccdddd")).isEqualTo(0);
    }

    @Test
    void gapsInFrequenciesAreReusedWithoutOverDeleting() {
        // Counts: a:5, b:5, c:2 -> kept: 5, 4, 2 -> only 1 deletion needed.
        assertThat(Solution.minDeletions("aaaaabbbbbcc")).isEqualTo(1);
    }
}
