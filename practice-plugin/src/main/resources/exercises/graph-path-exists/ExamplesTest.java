package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void connectedChainHasPath() {
        int[][] edges = {{0, 1}, {1, 2}, {2, 3}, {3, 4}};
        assertThat(new Solution().hasPath(5, edges, 0, 4)).isTrue();
    }

    @Test
    void disconnectedComponentsHaveNoPath() {
        int[][] edges = {{0, 1}, {1, 2}, {3, 4}};
        assertThat(new Solution().hasPath(5, edges, 0, 4)).isFalse();
    }

    @Test
    void sameSourceAndTargetNeedsNoEdges() {
        assertThat(new Solution().hasPath(3, new int[0][], 1, 1)).isTrue();
    }
}
