package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void picksSingleHighValueItemOverTwoLighterItems() {
        assertThat(new Solution().maxValue(new int[]{2, 3, 4, 5}, new int[]{3, 4, 5, 8}, 5))
                .isEqualTo(8L);
    }

    @Test
    void combinesOptimalPairWithinCapacity() {
        assertThat(new Solution().maxValue(new int[]{1, 3, 4, 5}, new int[]{1, 4, 5, 7}, 7))
                .isEqualTo(9L);
    }

    @Test
    void returnsZeroWhenNoItemFits() {
        assertThat(new Solution().maxValue(new int[]{4, 5}, new int[]{10, 20}, 3))
                .isEqualTo(0L);
    }
}
