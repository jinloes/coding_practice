package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void emptyEdgesAndSingleVertexHaveNoBridges() {
        Solution solution = new Solution();
        assertThat(solution.findBridges(1, new int[0][])).isEmpty();
        assertThat(solution.findBridges(4, new int[0][])).isEmpty();
    }

    @Test
    void parallelEdgesAndSelfLoopsAreNotBridges() {
        int[][] edges = {{0, 0}, {0, 1}, {1, 0}, {1, 2}, {2, 3}, {2, 3}};
        assertThat(new Solution().findBridges(4, edges))
                .containsExactly(List.of(1, 2));
    }

    @Test
    void normalizesEndpointsAndSortsLexicographicallyAcrossDisconnectedComponents() {
        // Anti-correlated insertion order: higher u inserted first, higher v before lower v for same u, reversed pairs.
        int[][] edges = {{5, 4}, {2, 0}, {1, 0}, {3, 1}};
        assertThat(new Solution().findBridges(6, edges))
                .containsExactly(List.of(0, 1), List.of(0, 2), List.of(1, 3), List.of(4, 5));
    }

    @Test
    void bridgeConnectingTwoCyclesIsDetected() {
        int[][] edges = {
                {0, 1}, {1, 2}, {2, 0},
                {3, 4}, {4, 5}, {5, 3},
                {5, 2}
        };
        assertThat(new Solution().findBridges(6, edges))
                .containsExactly(List.of(2, 5));
    }

    @Test
    void longChainHandlesDeepDfsWithoutStackOverflow() {
        int n = 15_000;
        int[][] edges = new int[n - 1][2];
        for (int i = 0; i < n - 1; i++) {
            edges[i][0] = i;
            edges[i][1] = i + 1;
        }
        List<List<Integer>> bridges = new Solution().findBridges(n, edges);
        assertThat(bridges).hasSize(n - 1);
        assertThat(bridges.get(0)).containsExactly(0, 1);
        assertThat(bridges.get(n - 2)).containsExactly(n - 2, n - 1);
    }

    @Test
    void doesNotMutateInputEdges() {
        int[][] edges = {{3, 1}, {1, 0}};
        assertThat(new Solution().findBridges(4, edges))
                .containsExactly(List.of(0, 1), List.of(1, 3));
        assertThat(edges).isDeepEqualTo(new int[][]{{3, 1}, {1, 0}});
    }

    @Test
    void rejectsInvalidGraphArguments() {
        Solution solution = new Solution();
        assertThatThrownBy(() -> solution.findBridges(0, new int[0][]))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.findBridges(-3, new int[0][]))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.findBridges(3, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.findBridges(3, new int[][]{null}))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.findBridges(3, new int[][]{{0}}))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.findBridges(3, new int[][]{{-1, 2}}))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.findBridges(3, new int[][]{{0, 3}}))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
