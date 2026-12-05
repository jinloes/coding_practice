package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void emptyText() {
        assertThat(Solution.casePermutations("")).containsExactly("");
    }

    @Test
    void digitsOnlyHaveOneResult() {
        assertThat(Solution.casePermutations("2024")).containsExactly("2024");
    }

    @Test
    void uppercaseInputIsAlsoToggled() {
        assertThat(Solution.casePermutations("Q")).containsExactly("Q", "q");
    }

    @Test
    void mixedText() {
        assertThat(Solution.casePermutations("a1b2")).containsExactly("A1B2", "A1b2", "a1B2", "a1b2");
    }

    @Test
    void countIsTwoToTheLetterCount() {
        assertThat(Solution.casePermutations("abcdefghijkl")).hasSize(4096).doesNotHaveDuplicates();
        assertThat(Solution.casePermutations("a1b2c3d4e5f6")).hasSize(64).doesNotHaveDuplicates();
    }

    @Test
    void resultIsSorted() {
        assertThat(Solution.casePermutations("xY7z")).isSorted();
    }

    @Test
    void sameAnswerRegardlessOfOriginalCase() {
        assertThat(Solution.casePermutations("AbC")).isEqualTo(Solution.casePermutations("aBc"));
        assertThat(Solution.casePermutations("AbC")).hasSize(8);
    }

    @Test
    void invalidInputThrows() {
        assertThatThrownBy(() -> Solution.casePermutations(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.casePermutations("a-b")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.casePermutations("abcdefghijklm")).isInstanceOf(IllegalArgumentException.class);
    }
}
