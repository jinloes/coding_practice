package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void targetPresentAfterPivot() {
        assertThat(Solution.contains(new int[] {2, 5, 6, 0, 0, 1, 2}, 0))
                .as("contains([2, 5, 6, 0, 0, 1, 2], 0)").isTrue();
    }

    @Test
    void targetAbsent() {
        assertThat(Solution.contains(new int[] {2, 5, 6, 0, 0, 1, 2}, 3))
                .as("contains([2, 5, 6, 0, 0, 1, 2], 3)").isFalse();
    }

    @Test
    void duplicatesHideThePivot() {
        assertThat(Solution.contains(new int[] {1, 0, 1, 1, 1}, 0))
                .as("contains([1, 0, 1, 1, 1], 0)").isTrue();
    }
}
