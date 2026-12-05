package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void findsClosestSumBelowAndAboveTarget() {
        check(new int[]{-1, 2, 1, -4}, 1, 2);
    }

    @Test
    void usesTheOnlyTriple() {
        check(new int[]{0, 0, 0}, 1, 0);
    }

    @Test
    void prefersSmallerSumOnTies() {
        check(new int[]{1, 1, 3, 3}, 6, 5);
    }

    private static void check(int[] numbers, int target, long expected) {
        String call = "closestTripletSum(%s, %d)".formatted(Arrays.toString(numbers), target);
        assertThat(Solution.closestTripletSum(numbers.clone(), target)).as(call).isEqualTo(expected);
    }
}
