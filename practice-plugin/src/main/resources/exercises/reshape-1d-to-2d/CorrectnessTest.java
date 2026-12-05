package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void singleColumn() {
        check(new int[]{4, 5, 6}, 3, 1, new int[][]{{4}, {5}, {6}});
    }

    @Test
    void singleCell() {
        check(new int[]{7}, 1, 1, new int[][]{{7}});
    }

    @Test
    void fillsRowByRowNotColumnByColumn() {
        check(new int[]{1, 2, 3, 4, 5, 6}, 3, 2, new int[][]{{1, 2}, {3, 4}, {5, 6}});
    }

    @Test
    void keepsNegativeAndDuplicateValues() {
        check(new int[]{-1, -1, 0, 0}, 2, 2, new int[][]{{-1, -1}, {0, 0}});
    }

    @Test
    void tooFewValuesReturnsEmpty() {
        check(new int[]{1, 2, 3}, 2, 2, new int[0][0]);
    }

    @Test
    void tooManyValuesReturnsEmpty() {
        check(new int[]{1, 2, 3, 4, 5}, 2, 2, new int[0][0]);
    }

    @Test
    void emptyValuesNeverMatchPositiveShape() {
        check(new int[]{}, 1, 1, new int[0][0]);
    }

    @Test
    void hugeShapeDoesNotOverflowOrAllocate() {
        // 65536 * 65536 overflows int to 0, which would wrongly match an empty array.
        assertThat(Solution.reshape(new int[]{}, 65536, 65536)).isDeepEqualTo(new int[0][0]);
        assertThat(Solution.reshape(new int[]{1, 2}, Integer.MAX_VALUE, Integer.MAX_VALUE))
                .isDeepEqualTo(new int[0][0]);
    }

    @Test
    void resultDoesNotAliasOrMutateInput() {
        int[] values = {1, 2, 3, 4};
        int[][] grid = Solution.reshape(values, 2, 2);
        grid[0][0] = 99;
        assertThat(values).isEqualTo(new int[]{1, 2, 3, 4});
    }

    @Test
    void rejectsNullAndNonPositiveDimensions() {
        assertThatThrownBy(() -> Solution.reshape(null, 1, 1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.reshape(new int[]{1}, 0, 1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.reshape(new int[]{1}, 1, -1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static void check(int[] values, int rows, int cols, int[][] expected) {
        String call = "reshape(" + Arrays.toString(values) + ", " + rows + ", " + cols + ")";
        assertThat(Solution.reshape(values.clone(), rows, cols)).as(call).isDeepEqualTo(expected);
    }
}
