package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

class CorrectnessTest {
    @Test
    void windowEqualToWholeArray() {
        assertThat(Solution.maxAverage(new int[]{1, 2, 3, 4}, 4)).isCloseTo(2.5, within(1e-9));
    }

    @Test
    void windowOfOneIsMaximumElement() {
        assertThat(Solution.maxAverage(new int[]{3, -1, 9, 4}, 1)).isCloseTo(9.0, within(1e-9));
    }

    @Test
    void bestWindowAtStart() {
        assertThat(Solution.maxAverage(new int[]{9, 8, 1, 1, 1}, 2)).isCloseTo(8.5, within(1e-9));
    }

    @Test
    void bestWindowAtEnd() {
        assertThat(Solution.maxAverage(new int[]{1, 1, 1, 8, 9}, 2)).isCloseTo(8.5, within(1e-9));
    }

    @Test
    void allNegativeAnswerStaysNegative() {
        assertThat(Solution.maxAverage(new int[]{-5, -9, -2, -8}, 2)).isCloseTo(-5.0, within(1e-9));
    }

    @Test
    void zerosAreNotBetterThanAllNegativeWindows() {
        assertThat(Solution.maxAverage(new int[]{-4, -4, -4}, 3)).isCloseTo(-4.0, within(1e-9));
    }

    @Test
    void fractionalAverage() {
        assertThat(Solution.maxAverage(new int[]{1, 2, 2}, 3)).isCloseTo(5.0 / 3.0, within(1e-9));
    }

    @Test
    void windowSumBeyondIntRangeDoesNotOverflow() {
        assertThat(Solution.maxAverage(new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE}, 3))
                .isCloseTo((double) Integer.MAX_VALUE, within(1e-6));
        assertThat(Solution.maxAverage(new int[]{Integer.MIN_VALUE, Integer.MIN_VALUE}, 2))
                .isCloseTo((double) Integer.MIN_VALUE, within(1e-6));
    }

    @Test
    void doesNotModifyInput() {
        int[] numbers = {1, 12, -5, -6, 50, 3};
        Solution.maxAverage(numbers, 4);
        assertThat(numbers).isEqualTo(new int[]{1, 12, -5, -6, 50, 3});
    }

    @Test
    void rejectsInvalidArguments() {
        assertThatThrownBy(() -> Solution.maxAverage(null, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.maxAverage(new int[]{1, 2}, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.maxAverage(new int[]{1, 2}, 3)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.maxAverage(new int[]{}, 1)).isInstanceOf(IllegalArgumentException.class);
    }
}
