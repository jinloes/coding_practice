package com.jinloes.practice;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void singleDigit() {
        assertThat(Solution.digitCombinations(1, 5)).containsExactly(List.of(5));
        assertThat(Solution.digitCombinations(1, 10)).isEmpty();
        assertThat(Solution.digitCombinations(1, 0)).isEmpty();
    }

    @Test
    void pairsAreAscendingAndDistinct() {
        assertThat(Solution.digitCombinations(2, 10)).containsExactly(List.of(1, 9), List.of(2, 8), List.of(3, 7),
                List.of(4, 6));
        assertThat(Solution.digitCombinations(2, 4)).containsExactly(List.of(1, 3));
        assertThat(Solution.digitCombinations(2, 17)).containsExactly(List.of(8, 9));
    }

    @Test
    void digitsCannotRepeat() {
        assertThat(Solution.digitCombinations(2, 18)).isEmpty();
        assertThat(Solution.digitCombinations(3, 3)).isEmpty();
    }

    @Test
    void largerCountsAreOrderedLexicographically() {
        assertThat(Solution.digitCombinations(4, 20)).containsExactly(
                List.of(1, 2, 8, 9), List.of(1, 3, 7, 9), List.of(1, 4, 6, 9), List.of(1, 4, 7, 8),
                List.of(1, 5, 6, 8), List.of(2, 3, 6, 9), List.of(2, 3, 7, 8), List.of(2, 4, 5, 9),
                List.of(2, 4, 6, 8), List.of(2, 5, 6, 7), List.of(3, 4, 5, 8), List.of(3, 4, 6, 7));
    }

    @Test
    void allNineDigits() {
        assertThat(Solution.digitCombinations(9, 45)).containsExactly(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9));
        assertThat(Solution.digitCombinations(9, 44)).isEmpty();
    }

    @Test
    void negativeAndHugeTargetsAreEmpty() {
        assertThat(Solution.digitCombinations(3, -5)).isEmpty();
        assertThat(Solution.digitCombinations(3, Integer.MAX_VALUE)).isEmpty();
    }

    @Test
    void countOutOfRangeThrows() {
        assertThatThrownBy(() -> Solution.digitCombinations(0, 5)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.digitCombinations(10, 45)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.digitCombinations(-1, 5)).isInstanceOf(IllegalArgumentException.class);
    }
}
