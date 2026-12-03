package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void emptyStringReturnsZero() {
        assertThat(Solution.longestPalindrome("")).isEqualTo(0);
    }

    @Test
    void allEvenCountsUseEveryCharacter() {
        assertThat(Solution.longestPalindrome("aabbcc")).isEqualTo(6);
    }

    @Test
    void multipleOddCountsContributeEvenPartsPlusOneCenter() {
        assertThat(Solution.longestPalindrome("aaabbbccc")).isEqualTo(7);
    }
}
