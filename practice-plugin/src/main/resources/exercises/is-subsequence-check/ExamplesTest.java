package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void lettersAppearInOrder() {
        assertThat(Solution.isSubsequence("ace", "abcde"))
                .as("isSubsequence(\"ace\", \"abcde\")").isTrue();
    }

    @Test
    void outOfOrderLettersFail() {
        assertThat(Solution.isSubsequence("aec", "abcde"))
                .as("isSubsequence(\"aec\", \"abcde\")").isFalse();
    }

    @Test
    void emptyNeedleAlwaysMatches() {
        assertThat(Solution.isSubsequence("", "xyz"))
                .as("isSubsequence(\"\", \"xyz\")").isTrue();
    }
}
