package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void slidesAWindowOfThree() {
        double[] result = new Solution().medianSlidingWindow(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, 3);
        assertThat(result).containsExactly(1.0, -1.0, -1.0, 3.0, 5.0, 6.0);
    }

    @Test
    void evenWindowAveragesMiddleValues() {
        assertThat(new Solution().medianSlidingWindow(new int[]{1, 2}, 2)).containsExactly(1.5);
    }

    @Test
    void windowOfOneReturnsEachValue() {
        assertThat(new Solution().medianSlidingWindow(new int[]{4, 4, 4}, 1)).containsExactly(4.0, 4.0, 4.0);
    }
}
