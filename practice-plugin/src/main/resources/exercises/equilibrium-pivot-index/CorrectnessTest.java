package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void returnsMinusOneForEmptyArrayAndZeroForSingleElement() {
        Solution solution = new Solution();
        assertThat(solution.pivotIndex(new int[0])).isEqualTo(-1);
        assertThat(solution.pivotIndex(new int[]{42})).isEqualTo(0);
    }

    @Test
    void findsLastIndexPivot() {
        assertThat(new Solution().pivotIndex(new int[]{5, -5, 9})).isEqualTo(2);
    }

    @Test
    void returnsLeftmostWhenMultiplePivotsExist() {
        assertThat(new Solution().pivotIndex(new int[]{0, 0, 0, 0})).isEqualTo(0);
        assertThat(new Solution().pivotIndex(new int[]{0, 1, -1, 0})).isEqualTo(0);
        assertThat(new Solution().pivotIndex(new int[]{1, -1, 0, 0})).isEqualTo(2);
    }

    @Test
    void uses64BitSumsWithoutIntOverflow() {
        int big = 2_000_000_000;
        int[] values = {big, big, 7, big, big};
        assertThat(new Solution().pivotIndex(values)).isEqualTo(2);
        // Overflowing 32-bit int sums would falsely match if wrapped; verify no false match.
        int[] overflowTrap = {Integer.MAX_VALUE, Integer.MAX_VALUE, 0, -2};
        assertThat(new Solution().pivotIndex(overflowTrap)).isEqualTo(-1);
    }

    @Test
    void doesNotModifyInputArray() {
        int[] input = {1, 7, 3, 6, 5, 6};
        assertThat(new Solution().pivotIndex(input)).isEqualTo(3);
        assertThat(input).containsExactly(1, 7, 3, 6, 5, 6);
    }

    @Test
    void rejectsNullArray() {
        assertThatThrownBy(() -> new Solution().pivotIndex(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
