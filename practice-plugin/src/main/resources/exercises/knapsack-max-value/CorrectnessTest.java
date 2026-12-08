package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void emptyItemsAndZeroCapacityWithZeroWeightItems() {
        Solution solution = new Solution();
        assertThat(solution.maxValue(new int[0], new int[0], 10)).isEqualTo(0L);
        assertThat(solution.maxValue(new int[]{2, 3}, new int[]{10, 20}, 0)).isEqualTo(0L);
        assertThat(solution.maxValue(new int[]{0, 2, 0}, new int[]{5, 10, 7}, 0)).isEqualTo(12L);
        assertThat(solution.maxValue(new int[]{0, 2, 0}, new int[]{5, 10, 7}, 2)).isEqualTo(22L);
    }

    @Test
    void usesEachItemAtMostOnceAndBeatsValueDensityGreedy() {
        // Density greedy picks weight 6 (ratio 1.67) and stops at 10; optimal picks weights 5 + 5 = 10 for 12.
        assertThat(new Solution().maxValue(new int[]{6, 5, 5}, new int[]{10, 6, 6}, 10))
                .isEqualTo(12L);
        // Unbounded DP bug would pick weight 2 three times for 15 instead of once for 5.
        assertThat(new Solution().maxValue(new int[]{2}, new int[]{5}, 6))
                .isEqualTo(5L);
    }

    @Test
    void accumulatesIn64BitLongWithoutIntOverflow() {
        int[] weights = {1, 1, 1};
        int[] values = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE};
        assertThat(new Solution().maxValue(weights, values, 3))
                .isEqualTo(3L * Integer.MAX_VALUE);
    }

    @Test
    void doesNotMutateInputArrays() {
        int[] weights = {1, 3, 4, 5};
        int[] values = {1, 4, 5, 7};
        assertThat(new Solution().maxValue(weights, values, 7)).isEqualTo(9L);
        assertThat(weights).containsExactly(1, 3, 4, 5);
        assertThat(values).containsExactly(1, 4, 5, 7);
    }

    @Test
    void rejectsInvalidArguments() {
        Solution solution = new Solution();
        assertThatThrownBy(() -> solution.maxValue(null, new int[]{1}, 1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.maxValue(new int[]{1}, null, 1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.maxValue(new int[]{1, 2}, new int[]{1}, 5))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.maxValue(new int[]{1}, new int[]{1}, -1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.maxValue(new int[]{-1}, new int[]{5}, 5))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.maxValue(new int[]{1}, new int[]{-5}, 5))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
