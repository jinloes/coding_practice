package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void interleavedLists() {
        int[][] result = Solution.intersect(
                new int[][] {{1, 4}, {6, 9}, {12, 15}},
                new int[][] {{2, 3}, {4, 7}, {8, 13}});
        assertThat(result).as("intersect([[1,4],[6,9],[12,15]], [[2,3],[4,7],[8,13]])")
                .isDeepEqualTo(new int[][] {{2, 3}, {4, 4}, {6, 7}, {8, 9}, {12, 13}});
    }

    @Test
    void emptyFirstList() {
        assertThat(Solution.intersect(new int[][] {}, new int[][] {{1, 2}}))
                .as("intersect([], [[1,2]])").isDeepEqualTo(new int[][] {});
    }

    @Test
    void oneIntervalCoversSeveral() {
        int[][] result = Solution.intersect(
                new int[][] {{1, 10}},
                new int[][] {{2, 3}, {5, 6}, {9, 12}});
        assertThat(result).as("intersect([[1,10]], [[2,3],[5,6],[9,12]])")
                .isDeepEqualTo(new int[][] {{2, 3}, {5, 6}, {9, 10}});
    }
}
