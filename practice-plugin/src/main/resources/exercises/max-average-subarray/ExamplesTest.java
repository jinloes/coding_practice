package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class ExamplesTest {
    @Test
    void findsBestWindowOfFour() {
        assertThat(Solution.maxAverage(new int[]{1, 12, -5, -6, 50, 3}, 4)).isCloseTo(12.75, within(1e-9));
    }

    @Test
    void singleElement() {
        assertThat(Solution.maxAverage(new int[]{5}, 1)).isCloseTo(5.0, within(1e-9));
    }

    @Test
    void allNegativeValues() {
        assertThat(Solution.maxAverage(new int[]{-1, -2, -3}, 2)).isCloseTo(-1.5, within(1e-9));
    }
}
