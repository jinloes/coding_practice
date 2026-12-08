package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void updatesMiddleElementAndRecomputesTotal() {
        Solution bit = new Solution(new int[]{1, 3, 5});
        assertThat(bit.sumRange(0, 2)).isEqualTo(9L);
        bit.update(1, 2);
        assertThat(bit.sumRange(0, 2)).isEqualTo(8L);
    }

    @Test
    void supportsNegativeValuesAndPartialRanges() {
        Solution bit = new Solution(new int[]{-2, 4, -1, 7});
        assertThat(bit.sumRange(1, 3)).isEqualTo(10L);
        bit.update(2, 5);
        assertThat(bit.sumRange(0, 2)).isEqualTo(7L);
    }

    @Test
    void updatesSingleElementArray() {
        Solution bit = new Solution(new int[]{10});
        bit.update(0, -4);
        assertThat(bit.sumRange(0, 0)).isEqualTo(-4L);
    }
}
