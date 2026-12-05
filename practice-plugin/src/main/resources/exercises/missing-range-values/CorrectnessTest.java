package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void emptyArrayMissesNothing() {
        check(new int[]{}, List.of());
    }

    @Test
    void singleElementMissesNothing() {
        check(new int[]{1}, List.of());
    }

    @Test
    void shuffledPermutationMissesNothing() {
        check(new int[]{3, 1, 4, 2}, List.of());
    }

    @Test
    void reportsFirstAndLastNumbersWhenAbsent() {
        check(new int[]{2, 2, 2}, List.of(1, 3));
        check(new int[]{3, 3, 3}, List.of(1, 2));
        check(new int[]{1, 1, 1}, List.of(2, 3));
    }

    @Test
    void resultIsAscending() {
        check(new int[]{5, 5, 5, 5, 5}, List.of(1, 2, 3, 4));
        check(new int[]{2, 4, 4, 2, 6, 6}, List.of(1, 3, 5));
    }

    @Test
    void allValuesEqualToLastMissesEverythingElse() {
        check(new int[]{4, 4, 4, 4}, List.of(1, 2, 3));
    }

    @Test
    void rejectsNull() {
        assertThatThrownBy(() -> Solution.findMissing(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static void check(int[] numbers, List<Integer> expected) {
        String call = "findMissing(" + Arrays.toString(numbers) + ")";
        assertThat(Solution.findMissing(numbers.clone())).as(call).isEqualTo(expected);
    }
}
