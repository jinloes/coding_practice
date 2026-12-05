package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    private static final String[] WORDS = {"apple", "apply", "ample"};

    @Test
    void largestIndexWinsAmongMatches() {
        assertThat(new Solution(WORDS).find("a", "e")).isEqualTo(2);
    }

    @Test
    void prefixAndSuffixSelectMiddleWord() {
        assertThat(new Solution(WORDS).find("ap", "ly")).isEqualTo(1);
    }

    @Test
    void noMatchReturnsMinusOne() {
        assertThat(new Solution(WORDS).find("b", "e")).isEqualTo(-1);
    }
}
