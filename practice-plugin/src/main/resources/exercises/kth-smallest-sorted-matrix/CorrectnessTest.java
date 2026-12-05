package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    private static int oracle(int[][] matrix, int k) {
        return Arrays.stream(matrix).flatMapToInt(Arrays::stream).sorted().toArray()[k - 1];
    }

    @Test
    void rowMajorIndexingIsNotEnough() {
        int[][] matrix = {{1, 3}, {2, 4}};
        assertThat(new Solution().kthSmallest(matrix, 3)).isEqualTo(3);
        assertThat(new Solution().kthSmallest(matrix, 2)).isEqualTo(2);
    }

    @Test
    void firstAndLastRank() {
        int[][] matrix = {{1, 5, 9}, {10, 11, 13}, {12, 13, 15}};
        assertThat(new Solution().kthSmallest(matrix, 1)).isEqualTo(1);
        assertThat(new Solution().kthSmallest(matrix, 9)).isEqualTo(15);
    }

    @Test
    void duplicatesAcrossRowsAndColumns() {
        int[][] matrix = {{2, 2, 2}, {2, 2, 2}, {2, 2, 3}};
        assertThat(new Solution().kthSmallest(matrix, 8)).isEqualTo(2);
        assertThat(new Solution().kthSmallest(matrix, 9)).isEqualTo(3);
    }

    @Test
    void negativeValues() {
        int[][] matrix = {{-9, -7}, {-8, -1}};
        assertThat(new Solution().kthSmallest(matrix, 3)).isEqualTo(-7);
    }

    @Test
    void handlesIntegerExtremes() {
        int[][] matrix = {{Integer.MIN_VALUE, 0}, {1, Integer.MAX_VALUE}};
        assertThat(new Solution().kthSmallest(matrix, 1)).isEqualTo(Integer.MIN_VALUE);
        assertThat(new Solution().kthSmallest(matrix, 2)).isEqualTo(0);
        assertThat(new Solution().kthSmallest(matrix, 4)).isEqualTo(Integer.MAX_VALUE);
    }

    @Test
    void allExtremesEqual() {
        int[][] matrix = {{Integer.MAX_VALUE, Integer.MAX_VALUE}, {Integer.MAX_VALUE, Integer.MAX_VALUE}};
        assertThat(new Solution().kthSmallest(matrix, 3)).isEqualTo(Integer.MAX_VALUE);
    }

    @Test
    void rejectsInvalidRank() {
        int[][] matrix = {{1, 2}, {3, 4}};
        assertThatThrownBy(() -> new Solution().kthSmallest(matrix, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Solution().kthSmallest(matrix, -1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Solution().kthSmallest(matrix, 5)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void matchesSortedListOnRandomMatrices() {
        Random random = new Random(7);
        for (int trial = 0; trial < 60; trial++) {
            int n = 1 + random.nextInt(8);
            int[][] matrix = new int[n][n];
            for (int r = 0; r < n; r++) {
                for (int c = 0; c < n; c++) {
                    int up = r > 0 ? matrix[r - 1][c] : -20;
                    int left = c > 0 ? matrix[r][c - 1] : -20;
                    matrix[r][c] = Math.max(up, left) + random.nextInt(4);
                }
            }
            for (int k = 1; k <= n * n; k++) {
                assertThat(new Solution().kthSmallest(matrix, k)).isEqualTo(oracle(matrix, k));
            }
        }
    }

    @Test
    void largeMatrix() {
        int n = 300;
        int[][] matrix = new int[n][n];
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                matrix[r][c] = r * 7 + c * 11;
            }
        }
        for (int k : new int[]{1, 12345, 45000, n * n}) {
            assertThat(new Solution().kthSmallest(matrix, k)).isEqualTo(oracle(matrix, k));
        }
    }
}
