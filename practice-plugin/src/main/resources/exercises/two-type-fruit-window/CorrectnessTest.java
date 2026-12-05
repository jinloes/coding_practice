package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void emptyRowIsZero() {
        assertThat(Solution.longestTwoTypes(new int[0])).isEqualTo(0);
    }

    @Test
    void singleTreeIsOne() {
        assertThat(Solution.longestTwoTypes(new int[]{9})).isEqualTo(1);
    }

    @Test
    void allSameTypeTakesEverything() {
        assertThat(Solution.longestTwoTypes(new int[]{4, 4, 4, 4})).isEqualTo(4);
    }

    @Test
    void exactlyTwoTypesTakesEverything() {
        assertThat(Solution.longestTwoTypes(new int[]{3, 5, 5, 3, 3, 5})).isEqualTo(6);
    }

    @Test
    void threeDistinctTypesCannotAllBePicked() {
        assertThat(Solution.longestTwoTypes(new int[]{1, 2, 3})).isEqualTo(2);
    }

    @Test
    void negativeAndZeroTypesAreSupported() {
        assertThat(Solution.longestTwoTypes(new int[]{-1, 0, -1, 0, 5, 5, 5})).isEqualTo(4);
    }

    @Test
    void windowMustShrinkFromTheLeftCorrectly() {
        assertThat(Solution.longestTwoTypes(new int[]{1, 2, 1, 2, 3, 3, 3, 2})).isEqualTo(5);
    }

    @Test
    void typeThatLeftTheWindowCanReturnLater() {
        assertThat(Solution.longestTwoTypes(new int[]{1, 1, 2, 3, 3, 1, 1})).isEqualTo(4);
    }

    @Test
    void extremeValuesAreDistinctTypes() {
        assertThat(Solution.longestTwoTypes(new int[]{Integer.MIN_VALUE, Integer.MAX_VALUE, 0, 0}))
                .isEqualTo(3);
    }

    @Test
    void matchesBruteForceOnSmallRows() {
        int[] row = {2, 1, 2, 3, 3, 1, 3, 3, 2, 2, 1, 1, 2};
        for (int length = 0; length <= row.length; length++) {
            int[] prefix = java.util.Arrays.copyOf(row, length);
            assertThat(Solution.longestTwoTypes(prefix)).as("length %d", length).isEqualTo(brute(prefix));
        }
    }

    @Test
    void doesNotMutateTheInput() {
        int[] trees = {1, 2, 3, 2, 2};
        Solution.longestTwoTypes(trees);
        assertThat(trees).containsExactly(1, 2, 3, 2, 2);
    }

    private static int brute(int[] trees) {
        int best = 0;
        for (int i = 0; i < trees.length; i++) {
            Set<Integer> seen = new HashSet<>();
            for (int j = i; j < trees.length; j++) {
                seen.add(trees[j]);
                if (seen.size() > 2) {
                    break;
                }
                best = Math.max(best, j - i + 1);
            }
        }
        return best;
    }
}
