package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void example1() {
        assertThat(Solution.findMinHeightRoots(4, new int[][]{{1, 0}, {1, 2}, {1, 3}}))
                .containsExactly(1);
    }

    @Test
    void example2() {
        assertThat(Solution.findMinHeightRoots(6, new int[][]{{3, 0}, {3, 1}, {3, 2}, {3, 4}, {5, 4}}))
                .containsExactly(3, 4);
    }

    @Test
    void example3() {
        assertThat(Solution.findMinHeightRoots(1, new int[0][]))
                .containsExactly(0);
    }
}
