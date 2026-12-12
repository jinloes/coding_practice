package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void nullAndEmptyGridsReturnZero() {
        assertThat(Solution.largestSquareArea(null)).isEqualTo(0);
        assertThat(Solution.largestSquareArea(new char[0][])).isEqualTo(0);
        assertThat(Solution.largestSquareArea(new char[][] {new char[0]})).isEqualTo(0);
    }

    @Test
    void nullRowThrows() {
        char[][] grid = {"10".toCharArray(), null};
        assertThatThrownBy(() -> Solution.largestSquareArea(grid))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.largestSquareArea(new char[][] {null}))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void raggedGridThrows() {
        char[][] grid = {"101".toCharArray(), "10".toCharArray()};
        assertThatThrownBy(() -> Solution.largestSquareArea(grid))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void invalidCharacterThrows() {
        char[][] grid = {"10".toCharArray(), "12".toCharArray()};
        assertThatThrownBy(() -> Solution.largestSquareArea(grid))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void singleCellGrids() {
        assertThat(Solution.largestSquareArea(new char[][] {{'0'}})).isEqualTo(0);
        assertThat(Solution.largestSquareArea(new char[][] {{'1'}})).isEqualTo(1);
    }

    @Test
    void singleRowAndSingleColumn() {
        assertThat(Solution.largestSquareArea(new char[][] {"01110".toCharArray()})).isEqualTo(1);
        char[][] col = {{'0'}, {'1'}, {'1'}, {'0'}};
        assertThat(Solution.largestSquareArea(col)).isEqualTo(1);
    }

    @Test
    void allOnesRectangularGrid() {
        char[][] grid = {
                "11111".toCharArray(),
                "11111".toCharArray(),
                "11111".toCharArray()
        };
        assertThat(Solution.largestSquareArea(grid)).isEqualTo(9);
    }

    @Test
    void singleZeroHoleBreaksThreeByThree() {
        char[][] grid = {
                "111".toCharArray(),
                "101".toCharArray(),
                "111".toCharArray()
        };
        assertThat(Solution.largestSquareArea(grid)).isEqualTo(1);
    }

    @Test
    void largestSquareAtBottomRightAfterSmallerTopLeft() {
        char[][] grid = {
                "11000".toCharArray(),
                "11111".toCharArray(),
                "00111".toCharArray(),
                "00111".toCharArray()
        };
        assertThat(Solution.largestSquareArea(grid)).isEqualTo(9);
    }

    @Test
    void doesNotMutateInputGrid() {
        char[][] grid = {
                "111".toCharArray(),
                "111".toCharArray(),
                "110".toCharArray()
        };
        assertThat(Solution.largestSquareArea(grid)).isEqualTo(4);
        assertThat(grid[0]).containsExactly('1', '1', '1');
        assertThat(grid[1]).containsExactly('1', '1', '1');
        assertThat(grid[2]).containsExactly('1', '1', '0');
    }
}
