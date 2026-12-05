package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void emptyArrayMissesOne() {
        check(new int[]{}, 1);
    }

    @Test
    void fullRunReturnsLengthPlusOne() {
        check(new int[]{1}, 2);
        check(new int[]{2, 1, 4, 3}, 5);
        check(new int[]{5, 3, 1, 2, 4}, 6);
    }

    @Test
    void duplicatesDoNotShiftTheAnswer() {
        check(new int[]{1, 1, 1, 1}, 2);
        check(new int[]{2, 2, 1, 1, 4, 4}, 3);
        check(new int[]{1, 2, 2, 4}, 3);
    }

    @Test
    void nonPositiveAndHugeValuesAreIgnored() {
        check(new int[]{Integer.MIN_VALUE, 0, -5}, 1);
        check(new int[]{Integer.MAX_VALUE, 1, 2}, 3);
        check(new int[]{Integer.MAX_VALUE, Integer.MIN_VALUE}, 1);
    }

    @Test
    void valuesJustOutsideTheWindowAreIgnored() {
        check(new int[]{1, 2, 3, 5, 6, 7}, 4);
        check(new int[]{4, 1, 2, 3, 100}, 5);
        check(new int[]{2}, 1);
    }

    @Test
    void rejectsNull() {
        assertThatThrownBy(() -> Solution.firstMissingPositive(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static void check(int[] numbers, int expected) {
        String call = "firstMissingPositive(" + Arrays.toString(numbers) + ")";
        assertThat(Solution.firstMissingPositive(numbers.clone())).as(call).isEqualTo(expected);
    }
}
