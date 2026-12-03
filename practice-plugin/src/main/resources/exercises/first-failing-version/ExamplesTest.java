package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void example1() {
        assertThat(Solution.firstFailing(5, v -> v >= 4)).isEqualTo(4);
    }

    @Test
    void example2() {
        assertThat(Solution.firstFailing(1, v -> v >= 1)).isEqualTo(1);
    }

    @Test
    void example3() {
        assertThat(Solution.firstFailing(5, v -> false)).isEqualTo(-1);
    }
}
