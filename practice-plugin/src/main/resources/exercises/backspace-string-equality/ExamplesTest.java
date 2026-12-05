package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void backspaceRemovesDifferentLetters() {
        assertThat(Solution.equalAfterBackspaces("ab#c", "ad#c"))
                .as("equalAfterBackspaces(\"ab#c\", \"ad#c\")").isTrue();
    }

    @Test
    void backspacesOnEmptyTextDoNothing() {
        assertThat(Solution.equalAfterBackspaces("a##c", "#a#c"))
                .as("equalAfterBackspaces(\"a##c\", \"#a#c\")").isTrue();
    }

    @Test
    void differentResults() {
        assertThat(Solution.equalAfterBackspaces("a#c", "b"))
                .as("equalAfterBackspaces(\"a#c\", \"b\")").isFalse();
    }
}
