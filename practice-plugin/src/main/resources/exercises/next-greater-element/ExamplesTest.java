package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void mixedValuesResolveToNextStrictlyGreater() {
        assertThat(new Solution().nextGreater(new int[]{4, 5, 2, 10, 8}))
                .containsExactly(5, 10, 10, -1, -1);
    }

    @Test
    void nonIncreasingSequenceHasNoNextGreater() {
        assertThat(new Solution().nextGreater(new int[]{3, 3, 2, 1}))
                .containsExactly(-1, -1, -1, -1);
    }

    @Test
    void negativeValuesCompareCorrectly() {
        assertThat(new Solution().nextGreater(new int[]{-5, -2, -3, 0}))
                .containsExactly(-2, 0, 0, -1);
    }
}
