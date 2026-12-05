package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void twoLetters() {
        assertThat(Solution.abbreviations("ab")).as("abbreviations(\"ab\")")
                .containsExactly("1b", "2", "a1", "ab");
    }

    @Test
    void threeLetters() {
        assertThat(Solution.abbreviations("abc")).as("abbreviations(\"abc\")")
                .containsExactly("1b1", "1bc", "2c", "3", "a1c", "a2", "ab1", "abc");
    }

    @Test
    void emptyWord() {
        assertThat(Solution.abbreviations("")).as("abbreviations(\"\")").containsExactly("");
    }
}
