package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void twoPeaksEitherAccepted() {
        assertThat(Solution.findPeak(new int[] {1, 2, 1, 3, 5, 6, 4}))
                .as("findPeak([1, 2, 1, 3, 5, 6, 4])").isIn(1, 5);
    }

    @Test
    void descendingArrayPeaksAtStart() {
        assertThat(Solution.findPeak(new int[] {7, 3, 1}))
                .as("findPeak([7, 3, 1])").isEqualTo(0);
    }

    @Test
    void ascendingPairPeaksAtEnd() {
        assertThat(Solution.findPeak(new int[] {2, 9}))
                .as("findPeak([2, 9])").isEqualTo(1);
    }
}
