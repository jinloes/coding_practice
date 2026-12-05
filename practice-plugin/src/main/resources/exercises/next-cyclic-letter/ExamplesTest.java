package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void targetBelowAllLetters() {
        assertThat(Solution.nextLetter(new char[] {'c', 'f', 'j'}, 'a'))
                .as("nextLetter([c, f, j], a)").isEqualTo('c');
    }

    @Test
    void targetEqualToALetterMovesToNext() {
        assertThat(Solution.nextLetter(new char[] {'c', 'f', 'j'}, 'c'))
                .as("nextLetter([c, f, j], c)").isEqualTo('f');
    }

    @Test
    void targetEqualToLastWraps() {
        assertThat(Solution.nextLetter(new char[] {'c', 'f', 'j'}, 'j'))
                .as("nextLetter([c, f, j], j)").isEqualTo('c');
    }
}
