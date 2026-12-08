package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void mergesAndTracksConnectivityAndSizes() {
        Solution dsu = new Solution(5);
        assertThat(dsu.union(0, 1)).isTrue();
        assertThat(dsu.union(1, 2)).isTrue();
        assertThat(dsu.connected(0, 2)).isTrue();
        assertThat(dsu.componentSize(2)).isEqualTo(3);
        assertThat(dsu.componentCount()).isEqualTo(3);
    }

    @Test
    void redundantUnionReturnsFalseWithoutChangingCount() {
        Solution dsu = new Solution(5);
        dsu.union(0, 1);
        dsu.union(1, 2);
        assertThat(dsu.union(0, 2)).isFalse();
        assertThat(dsu.componentCount()).isEqualTo(3);
        assertThat(dsu.connected(0, 4)).isFalse();
    }

    @Test
    void mergesTwoComponentsIntoOne() {
        Solution dsu = new Solution(4);
        assertThat(dsu.union(0, 1)).isTrue();
        assertThat(dsu.union(2, 3)).isTrue();
        assertThat(dsu.union(1, 3)).isTrue();
        assertThat(dsu.componentSize(0)).isEqualTo(4);
        assertThat(dsu.componentCount()).isEqualTo(1);
    }
}
