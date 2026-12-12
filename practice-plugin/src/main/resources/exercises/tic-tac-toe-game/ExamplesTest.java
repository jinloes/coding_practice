package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void example1() {
        Solution game = new Solution(3);
        assertThat(game.move(0, 0, 1)).isEqualTo(0);
        assertThat(game.move(0, 2, 2)).isEqualTo(0);
        assertThat(game.move(2, 2, 1)).isEqualTo(0);
        assertThat(game.move(1, 1, 2)).isEqualTo(0);
        assertThat(game.move(2, 0, 1)).isEqualTo(0);
        assertThat(game.move(1, 0, 2)).isEqualTo(0);
        assertThat(game.move(2, 1, 1)).isEqualTo(1);
    }

    @Test
    void example2() {
        Solution game = new Solution(2);
        assertThat(game.move(0, 1, 2)).isEqualTo(0);
        assertThat(game.move(0, 0, 1)).isEqualTo(0);
        assertThat(game.move(1, 0, 2)).isEqualTo(2);
    }

    @Test
    void example3() {
        Solution game = new Solution(1);
        assertThat(game.move(0, 0, 1)).isEqualTo(1);
    }
}
