package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void findsTwoElementWindow() {
        assertThat(Solution.minSubArrayLen(7, new int[]{2, 3, 1, 2, 4, 3})).isEqualTo(2);
    }

    @Test
    void singleElementReachesTarget() {
        assertThat(Solution.minSubArrayLen(4, new int[]{1, 4, 4})).isEqualTo(1);
    }

    @Test
    void unreachableTargetReturnsZero() {
        assertThat(Solution.minSubArrayLen(11, new int[]{1, 1, 1, 1})).isEqualTo(0);
    }
}
