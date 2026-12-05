package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void emptyArrayReturnsEmptyArray() {
        check(new int[]{}, new int[]{});
    }

    @Test
    void allNegativeValuesReverseOrder() {
        check(new int[]{-5, -3, -2, -1}, new int[]{1, 4, 9, 25});
    }

    @Test
    void allNonNegativeValuesKeepOrder() {
        check(new int[]{0, 0, 2, 6}, new int[]{0, 0, 4, 36});
    }

    @Test
    void negativeAndPositiveOfSameMagnitude() {
        check(new int[]{-3, 3}, new int[]{9, 9});
        check(new int[]{-2, -2, 2, 2}, new int[]{4, 4, 4, 4});
    }

    @Test
    void largestNegativeBeatsSmallPositives() {
        check(new int[]{-9, 1, 2}, new int[]{1, 4, 81});
    }

    @Test
    void handlesLargestAllowedMagnitudeWithoutOverflow() {
        check(new int[]{-46340, 46340}, new int[]{2147395600, 2147395600});
    }

    @Test
    void doesNotModifyInput() {
        int[] numbers = {-6, -1, 4};
        Solution.sortedSquares(numbers);
        assertThat(numbers).isEqualTo(new int[]{-6, -1, 4});
    }

    @Test
    void returnsNewArray() {
        int[] numbers = {0, 1, 2};
        assertThat(Solution.sortedSquares(numbers)).isNotSameAs(numbers);
    }

    @Test
    void rejectsNull() {
        assertThatThrownBy(() -> Solution.sortedSquares(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static void check(int[] numbers, int[] expected) {
        String call = "sortedSquares(" + Arrays.toString(numbers) + ")";
        assertThat(Solution.sortedSquares(numbers.clone())).as(call).isEqualTo(expected);
    }
}
