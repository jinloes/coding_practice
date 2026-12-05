package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void emptyArrayHasNoSubarrays() {
        assertThat(Solution.countUnder(new int[0], 50)).isEqualTo(0L);
    }

    @Test
    void limitOfOneOrLessCountsNothing() {
        assertThat(Solution.countUnder(new int[]{1, 1, 1}, 1)).isEqualTo(0L);
        assertThat(Solution.countUnder(new int[]{1, 1}, -5)).isEqualTo(0L);
        assertThat(Solution.countUnder(new int[]{1}, Integer.MIN_VALUE)).isEqualTo(0L);
    }

    @Test
    void productEqualToTheLimitIsExcluded() {
        // [2], [3] qualify; [2, 3] has product 6 which is not strictly less than 6.
        assertThat(Solution.countUnder(new int[]{2, 3}, 6)).isEqualTo(2L);
        assertThat(Solution.countUnder(new int[]{2, 3}, 7)).isEqualTo(3L);
    }

    @Test
    void singleElementDependsOnTheLimit() {
        assertThat(Solution.countUnder(new int[]{5}, 5)).isEqualTo(0L);
        assertThat(Solution.countUnder(new int[]{5}, 6)).isEqualTo(1L);
    }

    @Test
    void equalValuesAtDifferentPositionsCountSeparately() {
        assertThat(Solution.countUnder(new int[]{2, 2, 2}, 5)).isEqualTo(5L);
    }

    @Test
    void shrinksTheWindowPastLargeValues() {
        // Valid: [1] x3, [2], [1,2] etc. Brute force verified below as well.
        int[] numbers = {1, 50, 1, 2, 30, 1};
        assertThat(Solution.countUnder(numbers, 40)).isEqualTo(brute(numbers, 40));
    }

    @Test
    void countExceedsTheIntRange() {
        int[] ones = new int[100_000];
        Arrays.fill(ones, 1);
        assertThat(Solution.countUnder(ones, 2)).isEqualTo(5_000_050_000L);
    }

    @Test
    void runningProductExceedsTheIntRange() {
        int[] numbers = {65_536, 65_536, 3, 65_536, 2};
        assertThat(Solution.countUnder(numbers, Integer.MAX_VALUE)).isEqualTo(brute(numbers, Integer.MAX_VALUE));
        assertThat(Solution.countUnder(new int[]{Integer.MAX_VALUE - 1, 2, 2}, Integer.MAX_VALUE))
                .isEqualTo(brute(new int[]{Integer.MAX_VALUE - 1, 2, 2}, Integer.MAX_VALUE));
    }

    @Test
    void matchesBruteForceOnSmallArrays() {
        int[] numbers = {3, 1, 4, 1, 5, 9, 2, 6, 5, 3, 5};
        for (int limit = -1; limit <= 400; limit += 7) {
            assertThat(Solution.countUnder(numbers, limit)).as("limit %d", limit).isEqualTo(brute(numbers, limit));
        }
    }

    @Test
    void doesNotMutateTheInput() {
        int[] numbers = {10, 5, 2, 6};
        Solution.countUnder(numbers, 100);
        assertThat(numbers).containsExactly(10, 5, 2, 6);
    }

    private static long brute(int[] numbers, int limit) {
        long count = 0;
        for (int i = 0; i < numbers.length; i++) {
            java.math.BigInteger product = java.math.BigInteger.ONE;
            for (int j = i; j < numbers.length; j++) {
                product = product.multiply(java.math.BigInteger.valueOf(numbers[j]));
                if (product.compareTo(java.math.BigInteger.valueOf(limit)) < 0) {
                    count++;
                }
            }
        }
        return count;
    }
}
