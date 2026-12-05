package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void threeStepSizes() {
        assertThat(Solution.countOrdered(new int[] {1, 2, 3}, 4)).as("countOrdered([1, 2, 3], 4)").isEqualTo(7L);
    }

    @Test
    void unreachableTarget() {
        assertThat(Solution.countOrdered(new int[] {2}, 3)).as("countOrdered([2], 3)").isEqualTo(0L);
    }

    @Test
    void zeroTarget() {
        assertThat(Solution.countOrdered(new int[] {5}, 0)).as("countOrdered([5], 0)").isEqualTo(1L);
    }
}
