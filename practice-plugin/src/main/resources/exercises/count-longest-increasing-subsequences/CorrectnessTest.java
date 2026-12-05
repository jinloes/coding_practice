package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void singleElement() {
        assertThat(Solution.countLongest(new int[] {9})).isEqualTo(1L);
    }

    @Test
    void strictlyIncreasingHasOneChain() {
        assertThat(Solution.countLongest(new int[] {1, 2, 3, 4, 5})).isEqualTo(1L);
    }

    @Test
    void strictlyDecreasingEveryElementIsAChain() {
        assertThat(Solution.countLongest(new int[] {5, 4, 3, 2, 1})).isEqualTo(5L);
    }

    @Test
    void equalValuesAreNotIncreasing() {
        assertThat(Solution.countLongest(new int[] {1, 1, 2, 2})).isEqualTo(4L);
    }

    @Test
    void negativeAndExtremeValues() {
        assertThat(Solution.countLongest(new int[] {Integer.MIN_VALUE, -1, Integer.MAX_VALUE, 0})).isEqualTo(2L);
    }

    @Test
    void countsMultiplyAcrossStages() {
        assertThat(Solution.countLongest(new int[] {1, 3, 2, 5, 4, 6})).isEqualTo(4L);
    }

    @Test
    void shorterChainsAreIgnored() {
        assertThat(Solution.countLongest(new int[] {10, 1, 2, 3, 4, 20, 30})).isEqualTo(1L);
    }

    @Test
    void resultsBeyondIntRange() {
        int pairs = 40;
        int[] numbers = new int[pairs * 2];
        for (int i = 0; i < pairs; i++) {
            numbers[2 * i] = 2 * i + 2;
            numbers[2 * i + 1] = 2 * i + 1;
        }
        assertThat(Solution.countLongest(numbers)).isEqualTo(1L << pairs);
    }

    @Test
    void inputIsNotModified() {
        int[] numbers = {3, 1, 2};
        Solution.countLongest(numbers);
        assertThat(numbers).containsExactly(3, 1, 2);
    }

    @Test
    void invalidInputThrows() {
        assertThatThrownBy(() -> Solution.countLongest(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.countLongest(new int[0])).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.countLongest(new int[5001])).isInstanceOf(IllegalArgumentException.class);
    }
}
