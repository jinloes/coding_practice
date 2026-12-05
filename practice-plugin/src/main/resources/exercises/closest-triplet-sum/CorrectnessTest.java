package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void returnsExactMatchWhenOneExists() {
        check(new int[]{-5, 0, 5, 10}, 0, 0);
    }

    @Test
    void usesDistinctIndicesForRepeatedValues() {
        check(new int[]{-1, -1, -1, 5}, -3, -3);
        check(new int[]{4, 4, 4, 100}, 8, 12);
    }

    @Test
    void breaksTiesTowardTheSmallerSum() {
        check(new int[]{1, 2, 4, 8}, 9, 7);
        check(new int[]{0, 0, 4, 6}, 5, 4);
    }

    @Test
    void handlesTargetBeyondEitherExtreme() {
        check(new int[]{1, 2, 3, 4}, 100, 9);
        check(new int[]{1, 2, 3, 4}, -100, 6);
    }

    @Test
    void handlesNegativeValuesAndUnorderedInput() {
        check(new int[]{10, -7, 3, -2, 8, -15}, 0, -1);
    }

    @Test
    void addsAsLongToAvoidOverflow() {
        check(new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE, -5, Integer.MAX_VALUE - 1}, Integer.MAX_VALUE,
                2L * Integer.MAX_VALUE - 6);
        check(new int[]{Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE}, 0, 3L * Integer.MIN_VALUE);
    }

    @Test
    void rejectsNullAndTooShortInput() {
        assertThatThrownBy(() -> Solution.closestTripletSum(null, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.closestTripletSum(new int[]{1, 2}, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static void check(int[] numbers, int target, long expected) {
        String call = "closestTripletSum(%s, %d)".formatted(Arrays.toString(numbers), target);
        assertThat(Solution.closestTripletSum(numbers.clone(), target)).as(call).isEqualTo(expected);
    }
}
