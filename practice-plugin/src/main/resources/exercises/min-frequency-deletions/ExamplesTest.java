package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void example1() {
        assertThat(Solution.minDeletions("aab")).isEqualTo(0);
    }

    @Test
    void example2() {
        assertThat(Solution.minDeletions("aaabbbcc")).isEqualTo(2);
    }

    @Test
    void example3() {
        assertThat(Solution.minDeletions("ceabaacb")).isEqualTo(2);
    }
}
