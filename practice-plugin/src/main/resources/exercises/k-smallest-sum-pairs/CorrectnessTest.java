package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void zeroKAndEmptyArraysReturnNothing() {
        assertThat(new Solution().smallestPairs(new int[]{1, 2}, new int[]{3}, 0)).isEmpty();
        assertThat(new Solution().smallestPairs(new int[]{}, new int[]{3}, 4)).isEmpty();
        assertThat(new Solution().smallestPairs(new int[]{3}, new int[]{}, 4)).isEmpty();
    }

    @Test
    void rejectsInvalidArguments() {
        assertThatThrownBy(() -> new Solution().smallestPairs(new int[]{1}, new int[]{1}, -1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Solution().smallestPairs(null, new int[]{1}, 1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Solution().smallestPairs(new int[]{1}, null, 1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void secondArrayCanAdvanceBeforeFirstArrayMoves() {
        int[] first = {1, 2, 3};
        int[] second = {1, 2, 3, 4};
        assertMatchesOracle(first, second, 6);
        List<int[]> result = new Solution().smallestPairs(first, second, 3);
        assertThat(sums(result)).containsExactly(2L, 3L, 3L);
    }

    @Test
    void firstArrayCanAdvanceBeforeSecondArrayMoves() {
        assertMatchesOracle(new int[]{1, 2, 3, 4}, new int[]{1, 10}, 5);
    }

    @Test
    void duplicatesAreCountedByPosition() {
        List<int[]> result = new Solution().smallestPairs(new int[]{2, 2, 2}, new int[]{2, 2}, 6);
        assertThat(result).hasSize(6);
        assertThat(result).allSatisfy(pair -> assertThat(pair).containsExactly(2, 2));
        assertThat(new Solution().smallestPairs(new int[]{2, 2, 2}, new int[]{2, 2}, 100)).hasSize(6);
    }

    @Test
    void handlesNegativeValues() {
        assertMatchesOracle(new int[]{-9, -4, 0, 5}, new int[]{-8, -8, 1, 6}, 7);
    }

    @Test
    void sumsAreComparedAsLongs() {
        int max = Integer.MAX_VALUE;
        int min = Integer.MIN_VALUE;
        assertMatchesOracle(new int[]{min, 0, max}, new int[]{min, 0, max}, 9);
        assertMatchesOracle(new int[]{max - 1, max}, new int[]{max - 1, max}, 4);
        List<int[]> result = new Solution().smallestPairs(new int[]{max, max}, new int[]{max - 5, max}, 2);
        assertThat(result).containsExactly(new int[]{max, max - 5}, new int[]{max, max - 5});
    }

    @Test
    void matchesBruteForceOnRandomInputs() {
        Random random = new Random(11);
        for (int round = 0; round < 200; round++) {
            int[] first = sortedRandom(random, random.nextInt(7));
            int[] second = sortedRandom(random, random.nextInt(7));
            assertMatchesOracle(first, second, random.nextInt(40));
        }
    }

    @Test
    void handlesLargeInputWithSmallK() {
        int n = 100_000;
        int[] first = new int[n];
        int[] second = new int[n];
        for (int i = 0; i < n; i++) {
            first[i] = i;
            second[i] = i * 2;
        }
        assertMatchesOracle(first, second, 50);
    }

    private static int[] sortedRandom(Random random, int length) {
        int[] values = new int[length];
        for (int i = 0; i < length; i++) {
            values[i] = random.nextInt(11) - 5;
        }
        Arrays.sort(values);
        return values;
    }

    private static List<Long> sums(List<int[]> pairs) {
        List<Long> sums = new ArrayList<>();
        for (int[] pair : pairs) {
            sums.add((long) pair[0] + pair[1]);
        }
        return sums;
    }

    private static void assertMatchesOracle(int[] first, int[] second, int k) {
        List<Long> expected = new ArrayList<>();
        if (first.length * (long) second.length <= 1_000_000L) {
            for (int a : first) {
                for (int b : second) {
                    expected.add((long) a + b);
                }
            }
        } else {
            for (int i = 0; i < Math.min(first.length, k); i++) {
                for (int j = 0; j < Math.min(second.length, k); j++) {
                    expected.add((long) first[i] + second[j]);
                }
            }
        }
        expected.sort(null);
        List<Long> expectedPrefix = expected.subList(0, (int) Math.min(k, expected.size()));

        List<int[]> actual = new Solution().smallestPairs(first, second, k);
        assertThat(sums(actual)).isEqualTo(expectedPrefix);
        List<String> available = new ArrayList<>();
        for (int a : first) {
            for (int b : second) {
                if (first.length * (long) second.length <= 1_000_000L) {
                    available.add(a + ":" + b);
                }
            }
        }
        if (!available.isEmpty()) {
            for (int[] pair : actual) {
                assertThat(available.remove(pair[0] + ":" + pair[1]))
                        .as("pair %s must come from the arrays, at most once per position pair", Arrays.toString(pair))
                        .isTrue();
            }
        }
    }
}
