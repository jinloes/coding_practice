package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void allDistinct() {
        assertThat(Solution.uniqueCharSum("ABC")).as("uniqueCharSum(\"ABC\")").isEqualTo(10L);
    }

    @Test
    void repeatedLetter() {
        assertThat(Solution.uniqueCharSum("ABA")).as("uniqueCharSum(\"ABA\")").isEqualTo(8L);
    }

    @Test
    void doubledLetterInWord() {
        assertThat(Solution.uniqueCharSum("LEET")).as("uniqueCharSum(\"LEET\")").isEqualTo(12L);
    }
}
