package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void middlePivotBalancesBothSides() {
        assertThat(new Solution().pivotIndex(new int[]{1, 7, 3, 6, 5, 6})).isEqualTo(3);
    }

    @Test
    void indexZeroPivotWhenRemainingElementsSumToZero() {
        assertThat(new Solution().pivotIndex(new int[]{2, 1, -1})).isEqualTo(0);
    }

    @Test
    void returnsMinusOneWhenNoPivotExists() {
        assertThat(new Solution().pivotIndex(new int[]{1, 2, 3})).isEqualTo(-1);
    }
}
