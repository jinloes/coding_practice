package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void bothEmpty() {
        assertThat(Solution.isSubsequence("", "")).isTrue();
    }

    @Test
    void nonEmptyNeedleInEmptyHaystack() {
        assertThat(Solution.isSubsequence("a", "")).isFalse();
    }

    @Test
    void identicalStrings() {
        assertThat(Solution.isSubsequence("abc", "abc")).isTrue();
    }

    @Test
    void needleLongerThanHaystack() {
        assertThat(Solution.isSubsequence("abcd", "abc")).isFalse();
    }

    @Test
    void repeatedLetterNeedsRepeatedOccurrences() {
        assertThat(Solution.isSubsequence("aa", "a")).isFalse();
        assertThat(Solution.isSubsequence("aa", "aba")).isTrue();
    }

    @Test
    void orderMatters() {
        assertThat(Solution.isSubsequence("ba", "ab")).isFalse();
        assertThat(Solution.isSubsequence("cab", "abc")).isFalse();
    }

    @Test
    void firstAndLastCharacters() {
        assertThat(Solution.isSubsequence("ae", "abcde")).isTrue();
        assertThat(Solution.isSubsequence("e", "abcde")).isTrue();
    }

    @Test
    void matchingIsCaseSensitive() {
        assertThat(Solution.isSubsequence("A", "a")).isFalse();
        assertThat(Solution.isSubsequence("aB", "xaYB")).isTrue();
    }

    @Test
    void lastNeedleCharacterMissing() {
        assertThat(Solution.isSubsequence("abz", "aabbcc")).isFalse();
    }

    @Test
    void longHaystackWithSparseMatch() {
        String haystack = "x".repeat(50_000) + "a" + "y".repeat(50_000) + "b";
        assertThat(Solution.isSubsequence("ab", haystack)).isTrue();
        assertThat(Solution.isSubsequence("ba", haystack)).isFalse();
    }
}
