package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void twoLetterWords() {
        assertThat(new Solution().wordSquares(new String[]{"ab", "ba"}))
                .containsExactlyInAnyOrder(List.of("ab", "ba"), List.of("ba", "ab"));
    }

    @Test
    void threeLetterWords() {
        assertThat(new Solution().wordSquares(new String[]{"tap", "ape", "pea", "eat", "tea"}))
                .containsExactlyInAnyOrder(
                        List.of("tap", "ape", "pea"),
                        List.of("ape", "pea", "eat"),
                        List.of("eat", "ape", "tea"));
    }

    @Test
    void singleWordReusedInEveryRow() {
        assertThat(new Solution().wordSquares(new String[]{"aa"}))
                .containsExactly(List.of("aa", "aa"));
    }
}
