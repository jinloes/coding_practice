package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void evenCycleIsBipartite() {
        int[][] edges = {{0, 1}, {1, 2}, {2, 3}, {3, 0}};
        assertThat(new Solution().isBipartite(4, edges)).isTrue();
    }

    @Test
    void oddCycleIsNotBipartite() {
        int[][] edges = {{0, 1}, {1, 2}, {2, 0}};
        assertThat(new Solution().isBipartite(3, edges)).isFalse();
    }

    @Test
    void disconnectedOddCycleMakesWholeGraphNonBipartite() {
        int[][] edges = {{0, 1}, {2, 3}, {3, 4}, {4, 2}};
        assertThat(new Solution().isBipartite(5, edges)).isFalse();
    }
}
