package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void countsWindowsUnderTheLimit() {
        assertThat(Solution.countUnder(new int[]{10, 5, 2, 6}, 100))
                .as("countUnder([10, 5, 2, 6], 100)")
                .isEqualTo(8L);
    }

    @Test
    void returnsZeroForALimitOfZero() {
        assertThat(Solution.countUnder(new int[]{1, 2, 3}, 0))
                .as("countUnder([1, 2, 3], 0)")
                .isEqualTo(0L);
    }

    @Test
    void countsEveryOneValuedSubarray() {
        assertThat(Solution.countUnder(new int[]{1, 1, 1}, 2))
                .as("countUnder([1, 1, 1], 2)")
                .isEqualTo(6L);
    }
}
