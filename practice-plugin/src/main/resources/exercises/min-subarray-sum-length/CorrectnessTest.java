package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void emptyArrayReturnsZero() {
        assertThat(Solution.minSubArrayLen(1, new int[]{})).isEqualTo(0);
    }

    @Test
    void wholeArrayExactlyReachesTarget() {
        assertThat(Solution.minSubArrayLen(10, new int[]{1, 2, 3, 4})).isEqualTo(4);
    }

    @Test
    void wholeArrayFallsShort() {
        assertThat(Solution.minSubArrayLen(11, new int[]{1, 2, 3, 4})).isEqualTo(0);
    }

    @Test
    void windowAtStart() {
        assertThat(Solution.minSubArrayLen(5, new int[]{2, 3, 1, 1, 1})).isEqualTo(2);
    }

    @Test
    void windowAtEnd() {
        assertThat(Solution.minSubArrayLen(9, new int[]{1, 1, 1, 1, 4, 5})).isEqualTo(2);
    }

    @Test
    void sumMustReachTargetNotJustEqualIt() {
        assertThat(Solution.minSubArrayLen(6, new int[]{1, 5, 1, 1})).isEqualTo(2);
    }

    @Test
    void shrinksWindowMoreThanOnce() {
        assertThat(Solution.minSubArrayLen(8, new int[]{1, 1, 1, 1, 8})).isEqualTo(1);
    }

    @Test
    void targetOneNeedsOneElement() {
        assertThat(Solution.minSubArrayLen(1, new int[]{3, 3, 3})).isEqualTo(1);
    }

    @Test
    void sumsBeyondIntRangeDoNotOverflow() {
        assertThat(Solution.minSubArrayLen(2_100_000_000, new int[]{2_000_000_000, 2_000_000_000})).isEqualTo(2);
        assertThat(Solution.minSubArrayLen(Integer.MAX_VALUE,
                new int[]{Integer.MAX_VALUE, 1, Integer.MAX_VALUE})).isEqualTo(1);
    }

    @Test
    void doesNotModifyInput() {
        int[] numbers = {2, 3, 1, 2, 4, 3};
        Solution.minSubArrayLen(7, numbers);
        assertThat(numbers).isEqualTo(new int[]{2, 3, 1, 2, 4, 3});
    }

    @Test
    void rejectsInvalidArguments() {
        assertThatThrownBy(() -> Solution.minSubArrayLen(3, null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.minSubArrayLen(0, new int[]{1})).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.minSubArrayLen(-5, new int[]{1})).isInstanceOf(IllegalArgumentException.class);
    }
}
