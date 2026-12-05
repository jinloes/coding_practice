package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void emptyText() {
        assertThat(Solution.sortByFrequency("")).isEmpty();
    }

    @Test
    void singleCharacter() {
        assertThat(Solution.sortByFrequency("z")).isEqualTo("z");
    }

    @Test
    void allSameCharacter() {
        assertThat(Solution.sortByFrequency("qqqq")).isEqualTo("qqqq");
    }

    @Test
    void tieBreakIsAscendingCharacterNotFirstSeen() {
        assertThat(Solution.sortByFrequency("cbaa")).isEqualTo("aabc");
        assertThat(Solution.sortByFrequency("zzyyxx")).isEqualTo("xxyyzz");
    }

    @Test
    void frequencyBeatsCharacterOrder() {
        assertThat(Solution.sortByFrequency("zzzaab")).isEqualTo("zzzaab");
        assertThat(Solution.sortByFrequency("abbccc")).isEqualTo("cccbba");
    }

    @Test
    void largerCodePointsSortAfterAscii() {
        assertThat(Solution.sortByFrequency("\u00e9z")).isEqualTo("z\u00e9");
    }

    @Test
    void digitsAndSymbolsAreCharacters() {
        assertThat(Solution.sortByFrequency("1!1!a")).isEqualTo("!!11a");
    }

    @Test
    void resultIsPermutationOfInput() {
        String text = "mississippi river";
        String result = Solution.sortByFrequency(text);
        assertThat(result).hasSize(text.length());
        char[] expected = text.toCharArray();
        char[] actual = result.toCharArray();
        java.util.Arrays.sort(expected);
        java.util.Arrays.sort(actual);
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    void mississippi() {
        assertThat(Solution.sortByFrequency("mississippi")).isEqualTo("iiiissssppm");
    }

    @Test
    void manyDistinctCharactersWithTies() {
        StringBuilder text = new StringBuilder();
        StringBuilder expected = new StringBuilder();
        for (char c = 'z'; c >= 'a'; c--) {
            text.append(c).append(c);
        }
        for (char c = 'a'; c <= 'z'; c++) {
            expected.append(c).append(c);
        }
        assertThat(Solution.sortByFrequency(text.toString())).isEqualTo(expected.toString());
    }
}
