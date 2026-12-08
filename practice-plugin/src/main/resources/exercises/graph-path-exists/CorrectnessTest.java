package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void traversesUndirectedEdgesInBothDirections() {
        int[][] edges = {{4, 3}, {3, 2}, {2, 1}, {1, 0}};
        assertThat(new Solution().hasPath(5, edges, 0, 4)).isTrue();
    }

    @Test
    void handlesCyclesSelfLoopsAndDuplicateEdgesWithoutLooping() {
        int[][] edges = {{0, 0}, {0, 1}, {1, 0}, {1, 2}, {2, 0}, {3, 4}};
        assertThat(new Solution().hasPath(5, edges, 0, 2)).isTrue();
        assertThat(new Solution().hasPath(5, edges, 0, 4)).isFalse();
    }

    @Test
    void singleVertexGraphReachesItself() {
        assertThat(new Solution().hasPath(1, new int[0][], 0, 0)).isTrue();
    }

    @Test
    void longChainAvoidsRecursionOverflow() {
        int n = 15_000;
        int[][] edges = new int[n - 1][2];
        for (int i = 0; i < n - 1; i++) {
            edges[i][0] = i;
            edges[i][1] = i + 1;
        }
        assertThat(new Solution().hasPath(n, edges, 0, n - 1)).isTrue();
    }

    @Test
    void doesNotMutateInputEdges() {
        int[][] edges = {{0, 1}, {1, 2}};
        assertThat(new Solution().hasPath(3, edges, 0, 2)).isTrue();
        assertThat(edges).isDeepEqualTo(new int[][]{{0, 1}, {1, 2}});
    }

    @Test
    void rejectsInvalidGraphArguments() {
        Solution solution = new Solution();
        assertThatThrownBy(() -> solution.hasPath(0, new int[0][], 0, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.hasPath(-2, new int[0][], 0, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.hasPath(3, null, 0, 1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.hasPath(3, new int[][]{null}, 0, 1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.hasPath(3, new int[][]{{0}}, 0, 1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.hasPath(3, new int[][]{{0, 1, 2}}, 0, 1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.hasPath(3, new int[][]{{-1, 1}}, 0, 1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.hasPath(3, new int[][]{{0, 3}}, 0, 1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.hasPath(3, new int[0][], -1, 1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.hasPath(3, new int[0][], 0, 3))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
