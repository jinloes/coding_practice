package com.jinloes.practice;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void twelve() {
        assertThat(Solution.factorCombinations(12)).as("factorCombinations(12)")
                .containsExactlyInAnyOrder(List.of(2, 2, 3), List.of(2, 6), List.of(3, 4));
    }

    @Test
    void eight() {
        assertThat(Solution.factorCombinations(8)).as("factorCombinations(8)")
                .containsExactlyInAnyOrder(List.of(2, 2, 2), List.of(2, 4));
    }

    @Test
    void primeIsEmpty() {
        assertThat(Solution.factorCombinations(13)).as("factorCombinations(13)").isEmpty();
    }
}
