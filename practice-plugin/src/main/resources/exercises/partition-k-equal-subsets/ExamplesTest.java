package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void fourGroupsPossible() {
        assertThat(Solution.canPartition(new int[] {4, 3, 2, 3, 5, 2, 1}, 4))
                .as("canPartition([4, 3, 2, 3, 5, 2, 1], 4)").isTrue();
    }

    @Test
    void threeGroupsImpossible() {
        assertThat(Solution.canPartition(new int[] {1, 2, 3, 4}, 3))
                .as("canPartition([1, 2, 3, 4], 3)").isFalse();
    }

    @Test
    void singleNumberSingleGroup() {
        assertThat(Solution.canPartition(new int[] {7}, 1)).as("canPartition([7], 1)").isTrue();
    }
}
