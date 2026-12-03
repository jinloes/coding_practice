package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void example1() {
        assertThat(Solution.addBinary("11", "1")).isEqualTo("100");
    }

    @Test
    void example2() {
        assertThat(Solution.addBinary("1010", "1011")).isEqualTo("10101");
    }

    @Test
    void example3() {
        assertThat(Solution.addBinary("0", "0")).isEqualTo("0");
    }
}
