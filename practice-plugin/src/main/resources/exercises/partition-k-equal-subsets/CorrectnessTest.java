package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void oneGroupAlwaysWorks() {
        assertThat(Solution.canPartition(new int[] {3, 9, 4}, 1)).isTrue();
    }

    @Test
    void totalNotDivisible() {
        assertThat(Solution.canPartition(new int[] {1, 1, 1, 1, 1}, 2)).isFalse();
    }

    @Test
    void largestNumberExceedsTarget() {
        assertThat(Solution.canPartition(new int[] {10, 1, 1, 1, 1, 1, 1}, 3)).isFalse();
    }

    @Test
    void moreGroupsThanNumbers() {
        assertThat(Solution.canPartition(new int[] {2, 2}, 3)).isFalse();
    }

    @Test
    void everyNumberItsOwnGroup() {
        assertThat(Solution.canPartition(new int[] {5, 5, 5, 5}, 4)).isTrue();
    }

    @Test
    void divisibleButNotPartitionable() {
        assertThat(Solution.canPartition(new int[] {2, 2, 2, 2, 3, 4, 5}, 4)).isFalse();
    }

    @Test
    void greedyFirstFitWouldFail() {
        assertThat(Solution.canPartition(new int[] {7, 6, 5, 4, 3, 3}, 2)).isTrue();
    }

    @Test
    void inputIsNotModified() {
        int[] numbers = {4, 3, 2, 3, 5, 2, 1};
        Solution.canPartition(numbers, 4);
        assertThat(numbers).containsExactly(4, 3, 2, 3, 5, 2, 1);
    }

    @Test
    void maximumSize() {
        int[] numbers = new int[16];
        java.util.Arrays.fill(numbers, 10000);
        assertThat(Solution.canPartition(numbers, 8)).isTrue();
        assertThat(Solution.canPartition(numbers, 16)).isTrue();
        assertThat(Solution.canPartition(numbers, 3)).isFalse();
    }

    @Test
    void invalidInputThrows() {
        assertThatThrownBy(() -> Solution.canPartition(null, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.canPartition(new int[0], 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.canPartition(new int[17], 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.canPartition(new int[] {1, 0}, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.canPartition(new int[] {10001}, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.canPartition(new int[] {1, 2}, 0)).isInstanceOf(IllegalArgumentException.class);
    }
}
