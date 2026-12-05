package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void findsEighthSmallestInThreeByThree() {
        int[][] matrix = {{1, 5, 9}, {10, 11, 13}, {12, 13, 15}};
        assertThat(new Solution().kthSmallest(matrix, 8)).isEqualTo(13);
    }

    @Test
    void singleCellMatrix() {
        assertThat(new Solution().kthSmallest(new int[][]{{-5}}, 1)).isEqualTo(-5);
    }

    @Test
    void duplicatesCountSeparately() {
        assertThat(new Solution().kthSmallest(new int[][]{{1, 2}, {1, 3}}, 2)).isEqualTo(1);
    }
}
