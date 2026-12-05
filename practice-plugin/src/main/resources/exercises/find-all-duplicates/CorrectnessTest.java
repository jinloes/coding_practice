package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void emptyArrayHasNoDuplicates() {
        check(new int[]{}, List.of());
    }

    @Test
    void permutationHasNoDuplicates() {
        check(new int[]{2, 1, 3}, List.of());
        check(new int[]{5, 4, 3, 2, 1}, List.of());
    }

    @Test
    void resultIsAscendingRegardlessOfDiscoveryOrder() {
        check(new int[]{3, 3, 2, 2}, List.of(2, 3));
        check(new int[]{6, 6, 5, 5, 1, 2, 3, 4}, List.of(5, 6));
        check(new int[]{4, 4, 3, 3, 2, 2, 1, 1}, List.of(1, 2, 3, 4));
    }

    @Test
    void findsDuplicateOfLargestValue() {
        check(new int[]{1, 3, 3}, List.of(3));
        check(new int[]{2, 2}, List.of(2));
    }

    @Test
    void findsDuplicateAtAdjacentPositions() {
        check(new int[]{1, 1}, List.of(1));
        check(new int[]{2, 3, 3, 1, 5, 6, 6}, List.of(3, 6));
    }

    @Test
    void doesNotReportValuesSeenOnce() {
        check(new int[]{2, 2, 3, 4, 5, 6, 7, 8}, List.of(2));
    }

    @Test
    void rejectsNull() {
        assertThatThrownBy(() -> Solution.findDuplicates(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static void check(int[] numbers, List<Integer> expected) {
        String call = "findDuplicates(" + Arrays.toString(numbers) + ")";
        assertThat(Solution.findDuplicates(numbers.clone())).as(call).isEqualTo(expected);
    }
}
