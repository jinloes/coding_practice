package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void selfUnionAndSingletonQueriesWork() {
        Solution dsu = new Solution(3);
        assertThat(dsu.componentCount()).isEqualTo(3);
        assertThat(dsu.connected(1, 1)).isTrue();
        assertThat(dsu.union(1, 1)).isFalse();
        assertThat(dsu.componentSize(1)).isEqualTo(1);
        assertThat(dsu.componentCount()).isEqualTo(3);
    }

    @Test
    void deepChainRemainsFastAndAccurate() {
        int n = 20_000;
        Solution dsu = new Solution(n);
        for (int i = 0; i < n - 1; i++) {
            assertThat(dsu.union(i, i + 1)).isTrue();
        }
        assertThat(dsu.componentCount()).isEqualTo(1);
        assertThat(dsu.componentSize(0)).isEqualTo(n);
        assertThat(dsu.componentSize(n - 1)).isEqualTo(n);
        assertThat(dsu.connected(0, n - 1)).isTrue();
        assertThat(dsu.union(0, n - 1)).isFalse();
    }

    @Test
    void independentComponentsKeepDistinctSizes() {
        Solution dsu = new Solution(6);
        dsu.union(0, 2);
        dsu.union(2, 4);
        dsu.union(1, 3);
        assertThat(dsu.componentCount()).isEqualTo(3);
        assertThat(dsu.componentSize(4)).isEqualTo(3);
        assertThat(dsu.componentSize(3)).isEqualTo(2);
        assertThat(dsu.componentSize(5)).isEqualTo(1);
        assertThat(dsu.connected(0, 1)).isFalse();
        assertThat(dsu.connected(4, 0)).isTrue();
    }

    @Test
    void rejectsInvalidCountsAndIndices() {
        assertThatThrownBy(() -> new Solution(0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Solution(-4)).isInstanceOf(IllegalArgumentException.class);

        Solution dsu = new Solution(3);
        assertThatThrownBy(() -> dsu.union(-1, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> dsu.union(0, 3)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> dsu.connected(-1, 2)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> dsu.connected(1, 3)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> dsu.componentSize(-1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> dsu.componentSize(3)).isInstanceOf(IllegalArgumentException.class);
    }
}
