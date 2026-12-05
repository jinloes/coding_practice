package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void emptyArrayStaysEmpty() {
        check(new int[]{}, 4, new int[]{});
    }

    @Test
    void singleElementStaysPut() {
        check(new int[]{9}, 3, new int[]{9});
    }

    @Test
    void zeroStepsLeavesArrayUnchanged() {
        check(new int[]{1, 2, 3}, 0, new int[]{1, 2, 3});
    }

    @Test
    void multipleOfLengthLeavesArrayUnchanged() {
        check(new int[]{1, 2, 3}, 3, new int[]{1, 2, 3});
        check(new int[]{1, 2, 3}, 9, new int[]{1, 2, 3});
    }

    @Test
    void rotatesByOneToTheRight() {
        check(new int[]{1, 2, 3, 4}, 1, new int[]{4, 1, 2, 3});
    }

    @Test
    void rotatesByLengthMinusOne() {
        check(new int[]{1, 2, 3, 4}, 3, new int[]{2, 3, 4, 1});
    }

    @Test
    void stepsLargerThanLengthWrap() {
        check(new int[]{1, 2, 3, 4, 5}, 12, new int[]{4, 5, 1, 2, 3});
    }

    @Test
    void handlesMaxIntSteps() {
        // Integer.MAX_VALUE % 5 == 2
        check(new int[]{1, 2, 3, 4, 5}, Integer.MAX_VALUE, new int[]{4, 5, 1, 2, 3});
    }

    @Test
    void keepsDuplicatesInPlace() {
        check(new int[]{7, 7, 1, 7}, 2, new int[]{1, 7, 7, 7});
    }

    @Test
    void rejectsNullAndNegativeSteps() {
        assertThatThrownBy(() -> Solution.rotate(null, 1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.rotate(new int[]{1, 2}, -1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static void check(int[] numbers, int steps, int[] expected) {
        String call = "rotate(" + Arrays.toString(numbers) + ", " + steps + ")";
        int[] copy = numbers.clone();
        Solution.rotate(copy, steps);
        assertThat(copy).as(call).isEqualTo(expected);
    }
}
