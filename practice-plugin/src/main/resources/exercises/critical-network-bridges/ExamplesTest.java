package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void triangleWithPendantEdgeHasSingleBridge() {
        int[][] edges = {{0, 1}, {1, 2}, {2, 0}, {1, 3}};
        assertThat(new Solution().findBridges(4, edges))
                .containsExactly(List.of(1, 3));
    }

    @Test
    void tailAttachedToTriangleHasTwoBridges() {
        int[][] edges = {{0, 1}, {1, 2}, {2, 3}, {3, 4}, {4, 2}};
        assertThat(new Solution().findBridges(5, edges))
                .containsExactly(List.of(0, 1), List.of(1, 2));
    }

    @Test
    void singleCycleHasNoBridges() {
        int[][] edges = {{0, 1}, {1, 2}, {2, 3}, {3, 0}};
        assertThat(new Solution().findBridges(4, edges)).isEmpty();
    }
}
