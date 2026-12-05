package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    private final Solution solution = new Solution();

    @Test
    void wordsInsideAndBesideEachOther() {
        assertThat(solution.indexPairs("sunsetbeachsand", new String[]{"set", "beach", "sunset", "and"}))
                .isDeepEqualTo(new int[][]{{0, 5}, {3, 5}, {6, 10}, {12, 14}});
    }

    @Test
    void overlappingMatchesAreSortedByStartThenEnd() {
        assertThat(solution.indexPairs("ababa", new String[]{"aba", "ab"}))
                .isDeepEqualTo(new int[][]{{0, 1}, {0, 2}, {2, 3}, {2, 4}});
    }

    @Test
    void noMatchReturnsEmpty() {
        assertThat(solution.indexPairs("abc", new String[]{"x"})).isEmpty();
    }
}
