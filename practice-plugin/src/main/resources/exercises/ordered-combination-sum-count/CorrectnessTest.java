package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void orderMatters() {
        assertThat(Solution.countOrdered(new int[] {1, 2}, 3)).isEqualTo(3L);
    }

    @Test
    void zeroTargetIsOneWayEvenWithManyNumbers() {
        assertThat(Solution.countOrdered(new int[] {3, 4, 9}, 0)).isEqualTo(1L);
    }

    @Test
    void allNumbersLargerThanTarget() {
        assertThat(Solution.countOrdered(new int[] {6, 7}, 5)).isEqualTo(0L);
    }

    @Test
    void numberEqualToTarget() {
        assertThat(Solution.countOrdered(new int[] {4, 9}, 4)).isEqualTo(1L);
    }

    @Test
    void singleStepSize() {
        assertThat(Solution.countOrdered(new int[] {1}, 50)).isEqualTo(1L);
        assertThat(Solution.countOrdered(new int[] {5}, 50)).isEqualTo(1L);
    }

    @Test
    void unorderedCountWouldDiffer() {
        assertThat(Solution.countOrdered(new int[] {1, 2, 5}, 5)).isEqualTo(9L);
    }

    @Test
    void resultsBeyondIntRange() {
        assertThat(Solution.countOrdered(new int[] {1, 2}, 80)).isEqualTo(37889062373143906L);
    }

    @Test
    void largeTargetSingleStep() {
        assertThat(Solution.countOrdered(new int[] {1}, 100000)).isEqualTo(1L);
    }

    @Test
    void inputIsNotModified() {
        int[] numbers = {3, 1, 2};
        Solution.countOrdered(numbers, 4);
        assertThat(numbers).containsExactly(3, 1, 2);
    }

    @Test
    void invalidInputThrows() {
        assertThatThrownBy(() -> Solution.countOrdered(null, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.countOrdered(new int[0], 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.countOrdered(new int[51], 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.countOrdered(new int[] {0, 1}, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.countOrdered(new int[] {2, 2}, 4)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.countOrdered(new int[] {1}, -1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.countOrdered(new int[] {1}, 100001)).isInstanceOf(IllegalArgumentException.class);
    }
}
