package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void squaresMixedSignValues() {
        assertThat(Solution.sortedSquares(new int[]{-4, -1, 0, 3, 10})).isEqualTo(new int[]{0, 1, 9, 16, 100});
    }

    @Test
    void keepsDuplicateSquares() {
        assertThat(Solution.sortedSquares(new int[]{-7, -3, 2, 3, 11})).isEqualTo(new int[]{4, 9, 9, 49, 121});
    }

    @Test
    void squaresSingleElement() {
        assertThat(Solution.sortedSquares(new int[]{5})).isEqualTo(new int[]{25});
    }
}
