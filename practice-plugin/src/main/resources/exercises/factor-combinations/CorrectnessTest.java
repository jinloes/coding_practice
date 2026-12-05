package com.jinloes.practice;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void smallValuesAreEmpty() {
        assertThat(Solution.factorCombinations(1)).isEmpty();
        assertThat(Solution.factorCombinations(2)).isEmpty();
        assertThat(Solution.factorCombinations(3)).isEmpty();
    }

    @Test
    void primesAreEmpty() {
        assertThat(Solution.factorCombinations(7)).isEmpty();
        assertThat(Solution.factorCombinations(97)).isEmpty();
        assertThat(Solution.factorCombinations(2147483647)).isEmpty();
    }

    @Test
    void squaresOfPrimes() {
        assertThat(Solution.factorCombinations(4)).containsExactlyInAnyOrder(List.of(2, 2));
        assertThat(Solution.factorCombinations(49)).containsExactlyInAnyOrder(List.of(7, 7));
    }

    @Test
    void semiprimeHasOnePair() {
        assertThat(Solution.factorCombinations(6)).containsExactlyInAnyOrder(List.of(2, 3));
        assertThat(Solution.factorCombinations(15)).containsExactlyInAnyOrder(List.of(3, 5));
    }

    @Test
    void powerOfTwo() {
        assertThat(Solution.factorCombinations(16)).containsExactlyInAnyOrder(
                List.of(2, 2, 2, 2), List.of(2, 2, 4), List.of(2, 8), List.of(4, 4));
    }

    @Test
    void thirtySix() {
        assertThat(Solution.factorCombinations(36)).containsExactlyInAnyOrder(
                List.of(2, 2, 3, 3), List.of(2, 2, 9), List.of(2, 3, 6), List.of(2, 18),
                List.of(3, 3, 4), List.of(3, 12), List.of(4, 9), List.of(6, 6));
    }

    @Test
    void combinationsAreAscendingAndMultiplyToN() {
        List<List<Integer>> result = Solution.factorCombinations(5040);
        assertThat(result).hasSize(391).doesNotHaveDuplicates();
        for (List<Integer> combo : result) {
            long product = 1;
            for (int i = 0; i < combo.size(); i++) {
                assertThat(combo.get(i)).isBetween(2, 5039);
                if (i > 0) {
                    assertThat(combo.get(i)).isGreaterThanOrEqualTo(combo.get(i - 1));
                }
                product *= combo.get(i);
            }
            assertThat(combo.size()).isGreaterThanOrEqualTo(2);
            assertThat(product).isEqualTo(5040L);
        }
    }

    @Test
    void largeHighlyCompositeNumber() {
        assertThat(Solution.factorCombinations(1_000_000)).hasSize(1042);
    }

    @Test
    void invalidInputThrows() {
        assertThatThrownBy(() -> Solution.factorCombinations(0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.factorCombinations(-12)).isInstanceOf(IllegalArgumentException.class);
    }
}
