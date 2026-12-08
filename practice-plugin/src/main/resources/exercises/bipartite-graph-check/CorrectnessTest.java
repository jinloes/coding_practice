package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void emptyEdgesAndIsolatedVerticesAreBipartite() {
        Solution solution = new Solution();
        assertThat(solution.isBipartite(1, new int[0][])).isTrue();
        assertThat(solution.isBipartite(5, new int[0][])).isTrue();
    }

    @Test
    void selfLoopIsNeverBipartite() {
        assertThat(new Solution().isBipartite(3, new int[][]{{0, 1}, {2, 2}})).isFalse();
    }

    @Test
    void duplicateEdgesAndMultipleBipartiteComponentsPass() {
        int[][] edges = {{0, 1}, {1, 0}, {0, 1}, {2, 3}, {3, 4}, {4, 5}, {5, 2}};
        assertThat(new Solution().isBipartite(7, edges)).isTrue();
    }

    @Test
    void oddCycleOfLengthFiveFails() {
        int[][] edges = {{0, 1}, {1, 2}, {2, 3}, {3, 4}, {4, 0}};
        assertThat(new Solution().isBipartite(5, edges)).isFalse();
    }

    @Test
    void doesNotMutateInputEdges() {
        int[][] edges = {{0, 1}, {1, 2}};
        assertThat(new Solution().isBipartite(3, edges)).isTrue();
        assertThat(edges).isDeepEqualTo(new int[][]{{0, 1}, {1, 2}});
    }

    @Test
    void rejectsInvalidGraphArguments() {
        Solution solution = new Solution();
        assertThatThrownBy(() -> solution.isBipartite(0, new int[0][]))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.isBipartite(-1, new int[0][]))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.isBipartite(3, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.isBipartite(3, new int[][]{null}))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.isBipartite(3, new int[][]{{0}}))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.isBipartite(3, new int[][]{{-1, 1}}))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.isBipartite(3, new int[][]{{0, 3}}))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
