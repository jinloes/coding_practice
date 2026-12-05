package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void emptyStringIsZero() {
        assertThat(Solution.uniqueCharSum("")).isZero();
    }

    @Test
    void singleCharacter() {
        assertThat(Solution.uniqueCharSum("Z")).isEqualTo(1L);
    }

    @Test
    void sameLetterTwice() {
        assertThat(Solution.uniqueCharSum("AA")).isEqualTo(2L);
    }

    @Test
    void sameLetterThreeTimes() {
        assertThat(Solution.uniqueCharSum("AAA")).isEqualTo(3L);
    }

    @Test
    void letterRepeatedWithGaps() {
        assertThat(Solution.uniqueCharSum("ABAB")).isEqualTo(12L);
    }

    @Test
    void thirdOccurrenceLimitsContribution() {
        assertThat(Solution.uniqueCharSum("ABACA")).isEqualTo(24L);
    }

    @Test
    void totalBeyondIntRange() {
        String text = "B".repeat(49_999) + "A" + "B".repeat(50_000);
        assertThat(Solution.uniqueCharSum(text)).isEqualTo(2_500_150_001L);
    }

    @Test
    void invalidInputThrows() {
        assertThatThrownBy(() -> Solution.uniqueCharSum(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.uniqueCharSum("aB")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.uniqueCharSum("A1")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.uniqueCharSum("A".repeat(1_000_001)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
