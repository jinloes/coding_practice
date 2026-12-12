package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void example1() {
        char[][] grid = {
                "10100".toCharArray(),
                "10111".toCharArray(),
                "11111".toCharArray(),
                "10010".toCharArray()
        };
        assertThat(Solution.largestSquareArea(grid)).isEqualTo(4);
    }

    @Test
    void example2() {
        char[][] grid = {
                "01".toCharArray(),
                "10".toCharArray()
        };
        assertThat(Solution.largestSquareArea(grid)).isEqualTo(1);
    }

    @Test
    void example3() {
        char[][] grid = {
                "00".toCharArray(),
                "00".toCharArray()
        };
        assertThat(Solution.largestSquareArea(grid)).isEqualTo(0);
    }
}
