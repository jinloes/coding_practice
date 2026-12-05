package com.jinloes.practice;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void singleLetter() {
        assertThat(Solution.abbreviations("a")).containsExactly("1", "a");
    }

    @Test
    void fourLetters() {
        assertThat(Solution.abbreviations("word")).containsExactly(
                "1o1d", "1o2", "1or1", "1ord", "2r1", "2rd", "3d", "4",
                "w1r1", "w1rd", "w2d", "w3", "wo1d", "wo2", "wor1", "word");
    }

    @Test
    void countIsTwoToTheLength() {
        assertThat(Solution.abbreviations("abcd")).hasSize(16).doesNotHaveDuplicates();
        assertThat(Solution.abbreviations("abcdefghijkl")).hasSize(4096).doesNotHaveDuplicates();
    }

    @Test
    void resultIsSorted() {
        List<String> result = Solution.abbreviations("sorted");
        assertThat(result).isSorted();
    }

    @Test
    void containsWordAndLengthButNoAdjacentNumbers() {
        List<String> result = Solution.abbreviations("coding");
        assertThat(result).contains("coding", "6", "c4g", "2d3");
        for (String s : result) {
            int total = 0;
            int digits = 0;
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                if (Character.isDigit(c)) {
                    digits = digits * 10 + (c - '0');
                } else {
                    total += digits + 1;
                    digits = 0;
                }
            }
            assertThat(total + digits).isEqualTo(6);
        }
    }

    @Test
    void repeatedLettersStillProduceDistinctEntries() {
        assertThat(Solution.abbreviations("aa")).containsExactly("1a", "2", "a1", "aa");
    }

    @Test
    void invalidInputThrows() {
        assertThatThrownBy(() -> Solution.abbreviations(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.abbreviations("Ab")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.abbreviations("a1")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.abbreviations("abcdefghijklm")).isInstanceOf(IllegalArgumentException.class);
    }
}
