package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void example1() {
        assertThat(Solution.longestPalindrome("abccccdd")).isEqualTo(7);
    }

    @Test
    void example2() {
        assertThat(Solution.longestPalindrome("a")).isEqualTo(1);
    }

    @Test
    void example3() {
        assertThat(Solution.longestPalindrome("Aa")).isEqualTo(1);
    }
}
