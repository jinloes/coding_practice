package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void mixedSigns() {
        assertThat(Solution.countRangeSums(new int[] {-2, 5, -1}, -2, 2))
                .as("countRangeSums([-2, 5, -1], -2, 2)").isEqualTo(3L);
    }

    @Test
    void singleZero() {
        assertThat(Solution.countRangeSums(new int[] {0}, 0, 0)).as("countRangeSums([0], 0, 0)").isEqualTo(1L);
    }

    @Test
    void positiveRun() {
        assertThat(Solution.countRangeSums(new int[] {1, 2, 3}, 3, 5))
                .as("countRangeSums([1, 2, 3], 3, 5)").isEqualTo(3L);
    }
}
