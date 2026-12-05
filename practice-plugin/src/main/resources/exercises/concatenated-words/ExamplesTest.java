package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void catAndDogCombinations() {
        String[] words = {"cat", "dog", "catdog", "dogcat", "catdogcat", "bird"};
        assertThat(new Solution().findConcatenated(words))
                .containsExactly("catdog", "catdogcat", "dogcat");
    }

    @Test
    void noWordIsBuiltFromOthers() {
        assertThat(new Solution().findConcatenated(new String[]{"a", "b", "c"})).isEmpty();
    }

    @Test
    void repeatedLetterChain() {
        assertThat(new Solution().findConcatenated(new String[]{"x", "xx", "xxx", "xxxx"}))
                .containsExactly("xx", "xxx", "xxxx");
    }
}
