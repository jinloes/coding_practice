package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void twoNodeTreeHasBothNodesAsRoots() {
        assertThat(Solution.findMinHeightRoots(2, new int[][]{{0, 1}}))
                .containsExactly(0, 1);
    }

    @Test
    void pathGraphHasOneOrTwoCenterNodes() {
        assertThat(Solution.findMinHeightRoots(5, new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 4}}))
                .containsExactly(2);
        assertThat(Solution.findMinHeightRoots(4, new int[][]{{0, 1}, {1, 2}, {2, 3}}))
                .containsExactly(1, 2);
    }
}
