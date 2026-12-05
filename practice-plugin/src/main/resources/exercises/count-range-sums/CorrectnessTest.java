package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void boundsAreInclusive() {
        assertThat(Solution.countRangeSums(new int[] {5}, 5, 5)).isEqualTo(1L);
    }

    @Test
    void sumOutsideRangeIsNotCounted() {
        assertThat(Solution.countRangeSums(new int[] {5}, 6, 9)).isZero();
        assertThat(Solution.countRangeSums(new int[] {5}, 1, 4)).isZero();
    }

    @Test
    void allSubarraysQualify() {
        assertThat(Solution.countRangeSums(new int[] {1, 1, 1, 1}, 1, 4)).isEqualTo(10L);
    }

    @Test
    void equalContentsCountedByPosition() {
        assertThat(Solution.countRangeSums(new int[] {2, 2, 2}, 2, 2)).isEqualTo(3L);
    }

    @Test
    void negativeNumbersAndBounds() {
        assertThat(Solution.countRangeSums(new int[] {-3, -1, -2}, -4, -3)).isEqualTo(3L);
    }

    @Test
    void zerosCountEverySubarray() {
        assertThat(Solution.countRangeSums(new int[] {0, 0, 0, 0}, 0, 0)).isEqualTo(10L);
    }

    @Test
    void prefixSumsBeyondIntRange() {
        int[] numbers = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE};
        long both = 2L * Integer.MAX_VALUE;
        assertThat(Solution.countRangeSums(numbers, both, both)).isEqualTo(1L);
    }

    @Test
    void wideBoundsDoNotOverflow() {
        assertThat(Solution.countRangeSums(new int[] {1, -1, 1}, Long.MIN_VALUE, Long.MAX_VALUE)).isEqualTo(6L);
    }

    @Test
    void inputIsNotModified() {
        int[] numbers = {3, -1, 2};
        Solution.countRangeSums(numbers, 0, 10);
        assertThat(numbers).containsExactly(3, -1, 2);
    }

    @Test
    void invalidInputThrows() {
        assertThatThrownBy(() -> Solution.countRangeSums(null, 0, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.countRangeSums(new int[0], 0, 1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.countRangeSums(new int[100_001], 0, 1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.countRangeSums(new int[] {1}, 2, 1))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
