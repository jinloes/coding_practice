package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void bothEmpty() {
        assertThat(Solution.equalAfterBackspaces("", "")).isTrue();
    }

    @Test
    void lonelyBackspaceEqualsEmpty() {
        assertThat(Solution.equalAfterBackspaces("#", "")).isTrue();
        assertThat(Solution.equalAfterBackspaces("", "###")).isTrue();
    }

    @Test
    void letterThenBackspaceEqualsEmpty() {
        assertThat(Solution.equalAfterBackspaces("a#", "")).isTrue();
        assertThat(Solution.equalAfterBackspaces("ab##", "#")).isTrue();
    }

    @Test
    void leadingBackspacesDoNotEraseLaterLetters() {
        assertThat(Solution.equalAfterBackspaces("##ab", "ab")).isTrue();
        assertThat(Solution.equalAfterBackspaces("#a", "")).isFalse();
    }

    @Test
    void consecutiveBackspacesEraseMultipleLetters() {
        assertThat(Solution.equalAfterBackspaces("pq##rs#t", "r#rt")).isTrue();
        assertThat(Solution.equalAfterBackspaces("abc###d", "d")).isTrue();
    }

    @Test
    void extraBackspacesBeyondTheStartAreIgnored() {
        assertThat(Solution.equalAfterBackspaces("a####b", "b")).isTrue();
    }

    @Test
    void oneStringIsAPrefixOfTheOther() {
        assertThat(Solution.equalAfterBackspaces("abc", "ab")).isFalse();
        assertThat(Solution.equalAfterBackspaces("ab", "abc")).isFalse();
    }

    @Test
    void sameLettersDifferentOrder() {
        assertThat(Solution.equalAfterBackspaces("ab", "ba")).isFalse();
    }

    @Test
    void backspaceErasesOnlyTheMostRecentLetter() {
        assertThat(Solution.equalAfterBackspaces("abc#", "ab")).isTrue();
        assertThat(Solution.equalAfterBackspaces("abc#", "ac")).isFalse();
    }

    @Test
    void identicalStringsWithBackspaces() {
        assertThat(Solution.equalAfterBackspaces("a#b#c#", "a#b#c#")).isTrue();
    }

    @Test
    void longInputsStayLinear() {
        String first = "ab".repeat(50_000);
        String second = "x#".repeat(30_000) + first;
        assertThat(Solution.equalAfterBackspaces(first, second)).isTrue();
        assertThat(Solution.equalAfterBackspaces(first, second + "a")).isFalse();
    }
}
