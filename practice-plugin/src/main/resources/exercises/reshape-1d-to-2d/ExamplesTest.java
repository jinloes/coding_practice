package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void reshapesSixValuesIntoTwoByThree() {
        assertThat(Solution.reshape(new int[]{1, 2, 3, 4, 5, 6}, 2, 3))
                .isDeepEqualTo(new int[][]{{1, 2, 3}, {4, 5, 6}});
    }

    @Test
    void reshapesIntoSingleRow() {
        assertThat(Solution.reshape(new int[]{1, 2, 3}, 1, 3))
                .isDeepEqualTo(new int[][]{{1, 2, 3}});
    }

    @Test
    void mismatchedShapeReturnsEmpty() {
        assertThat(Solution.reshape(new int[]{1, 2, 3, 4}, 3, 2)).isDeepEqualTo(new int[0][0]);
    }
}
