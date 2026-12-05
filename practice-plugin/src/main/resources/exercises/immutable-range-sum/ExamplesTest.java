package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    private static final int[] NUMBERS = {-2, 0, 3, -5, 2, -1};

    @Test
    void sumsPrefixRange() {
        assertThat(new Solution(NUMBERS.clone()).sumRange(0, 2)).isEqualTo(1L);
    }

    @Test
    void sumsSuffixRange() {
        assertThat(new Solution(NUMBERS.clone()).sumRange(2, 5)).isEqualTo(-1L);
    }

    @Test
    void sumsWholeArray() {
        assertThat(new Solution(NUMBERS.clone()).sumRange(0, 5)).isEqualTo(-3L);
    }
}
