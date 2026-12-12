package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void invalidBoardSizeThrows() {
        assertThatThrownBy(() -> new Solution(0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Solution(-3)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void outOfBoundsMoveThrows() {
        Solution game = new Solution(3);
        assertThatThrownBy(() -> game.move(-1, 0, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> game.move(0, -1, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> game.move(3, 0, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> game.move(0, 3, 2)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void invalidPlayerThrows() {
        Solution game = new Solution(3);
        assertThatThrownBy(() -> game.move(0, 0, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> game.move(0, 0, 3)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> game.move(0, 0, -1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void occupiedCellThrows() {
        Solution game = new Solution(3);
        assertThat(game.move(1, 1, 1)).isEqualTo(0);
        assertThatThrownBy(() -> game.move(1, 1, 2)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> game.move(1, 1, 1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void moveAfterWinThrowsIllegalState() {
        Solution game = new Solution(2);
        assertThat(game.move(0, 0, 1)).isEqualTo(0);
        assertThat(game.move(0, 1, 1)).isEqualTo(1);
        assertThatThrownBy(() -> game.move(1, 0, 2)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void columnWinForPlayerTwo() {
        Solution game = new Solution(3);
        assertThat(game.move(0, 1, 2)).isEqualTo(0);
        assertThat(game.move(0, 0, 1)).isEqualTo(0);
        assertThat(game.move(1, 1, 2)).isEqualTo(0);
        assertThat(game.move(1, 0, 1)).isEqualTo(0);
        assertThat(game.move(2, 1, 2)).isEqualTo(2);
    }

    @Test
    void mainDiagonalWinIncludingCenterCell() {
        Solution game = new Solution(3);
        assertThat(game.move(0, 0, 1)).isEqualTo(0);
        assertThat(game.move(0, 1, 2)).isEqualTo(0);
        assertThat(game.move(1, 1, 1)).isEqualTo(0);
        assertThat(game.move(1, 2, 2)).isEqualTo(0);
        assertThat(game.move(2, 2, 1)).isEqualTo(1);
    }

    @Test
    void antiDiagonalWinOnOddBoard() {
        Solution game = new Solution(3);
        assertThat(game.move(0, 2, 2)).isEqualTo(0);
        assertThat(game.move(0, 0, 1)).isEqualTo(0);
        assertThat(game.move(1, 1, 2)).isEqualTo(0);
        assertThat(game.move(2, 2, 1)).isEqualTo(0);
        assertThat(game.move(2, 0, 2)).isEqualTo(2);
    }

    @Test
    void fullBoardDrawReturnsZeroForAllMoves() {
        // 3x3 draw:
        // 1 2 1
        // 1 1 2
        // 2 1 2
        Solution game = new Solution(3);
        assertThat(game.move(0, 0, 1)).isEqualTo(0);
        assertThat(game.move(0, 1, 2)).isEqualTo(0);
        assertThat(game.move(0, 2, 1)).isEqualTo(0);
        assertThat(game.move(1, 2, 2)).isEqualTo(0);
        assertThat(game.move(1, 0, 1)).isEqualTo(0);
        assertThat(game.move(2, 0, 2)).isEqualTo(0);
        assertThat(game.move(1, 1, 1)).isEqualTo(0);
        assertThat(game.move(2, 2, 2)).isEqualTo(0);
        assertThat(game.move(2, 1, 1)).isEqualTo(0);
    }
}
