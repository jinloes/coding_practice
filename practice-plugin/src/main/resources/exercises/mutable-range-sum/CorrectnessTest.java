package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void handles64BitSumsAndFullIntRangeDeltaWithoutOverflow() {
        Solution bit = new Solution(new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE});
        assertThat(bit.sumRange(0, 1)).isEqualTo(2L * Integer.MAX_VALUE);
        bit.update(2, Integer.MAX_VALUE);
        assertThat(bit.sumRange(0, 2)).isEqualTo(3L * Integer.MAX_VALUE);
        bit.update(0, Integer.MIN_VALUE);
        assertThat(bit.sumRange(0, 2)).isEqualTo(2L * Integer.MAX_VALUE + Integer.MIN_VALUE);
    }

    @Test
    void matchesNaiveArrayAcrossRepeatedUpdatesAndQueries() {
        int[] expected = {5, -3, 8, 2, 0, -7, 4, 9, 1};
        Solution bit = new Solution(expected.clone());
        int[][] updates = {{0, 10}, {4, -6}, {8, -2}, {4, 15}, {2, 0}};
        for (int[] u : updates) {
            expected[u[0]] = u[1];
            bit.update(u[0], u[1]);
            for (int l = 0; l < expected.length; l++) {
                long sum = 0;
                for (int r = l; r < expected.length; r++) {
                    sum += expected[r];
                    assertThat(bit.sumRange(l, r))
                            .as("sumRange(%d, %d)", l, r)
                            .isEqualTo(sum);
                }
            }
        }
    }

    @Test
    void copiesInputDefensivelyAndDoesNotMutateCallerArray() {
        int[] original = {2, 4, 6};
        Solution bit = new Solution(original);
        original[1] = 999;
        assertThat(bit.sumRange(0, 2)).isEqualTo(12L);
        bit.update(0, 100);
        assertThat(original).containsExactly(2, 999, 6);
    }

    @Test
    void emptyArrayAllowsConstructionAndRejectsQueriesOrUpdates() {
        Solution empty = new Solution(new int[0]);
        assertThatThrownBy(() -> empty.update(0, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> empty.sumRange(0, 0)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNullArrayAndOutOfBoundsArguments() {
        assertThatThrownBy(() -> new Solution(null)).isInstanceOf(IllegalArgumentException.class);
        Solution bit = new Solution(new int[]{1, 2, 3});
        assertThatThrownBy(() -> bit.update(-1, 5)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> bit.update(3, 5)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> bit.sumRange(-1, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> bit.sumRange(2, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> bit.sumRange(0, 3)).isInstanceOf(IllegalArgumentException.class);
    }
}
