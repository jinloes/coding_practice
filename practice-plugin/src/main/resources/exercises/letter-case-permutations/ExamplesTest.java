package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void letterThenDigit() {
        assertThat(Solution.casePermutations("a1")).as("casePermutations(\"a1\")")
                .containsExactly("A1", "a1");
    }

    @Test
    void digitsAroundLetter() {
        assertThat(Solution.casePermutations("3z4")).as("casePermutations(\"3z4\")")
                .containsExactly("3Z4", "3z4");
    }

    @Test
    void twoLetters() {
        assertThat(Solution.casePermutations("ab")).as("casePermutations(\"ab\")")
                .containsExactly("AB", "Ab", "aB", "ab");
    }
}
