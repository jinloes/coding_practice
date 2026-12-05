package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void peakInTheMiddle() {
        assertThat(Solution.peakIndex(new int[] {1, 3, 5, 4, 2}))
                .as("peakIndex([1, 3, 5, 4, 2])").isEqualTo(2);
    }

    @Test
    void peakNearTheStart() {
        assertThat(Solution.peakIndex(new int[] {0, 10, 5, 2}))
                .as("peakIndex([0, 10, 5, 2])").isEqualTo(1);
    }

    @Test
    void peakNearTheEnd() {
        assertThat(Solution.peakIndex(new int[] {3, 4, 5, 1}))
                .as("peakIndex([3, 4, 5, 1])").isEqualTo(2);
    }
}
