package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void rotatesSevenElementsByThree() {
        int[] numbers = {1, 2, 3, 4, 5, 6, 7};
        Solution.rotate(numbers, 3);
        assertThat(numbers).isEqualTo(new int[]{5, 6, 7, 1, 2, 3, 4});
    }

    @Test
    void rotatesNegativeValues() {
        int[] numbers = {-1, -100, 3, 99};
        Solution.rotate(numbers, 2);
        assertThat(numbers).isEqualTo(new int[]{3, 99, -1, -100});
    }

    @Test
    void wrapsStepsLargerThanLength() {
        int[] numbers = {1, 2};
        Solution.rotate(numbers, 5);
        assertThat(numbers).isEqualTo(new int[]{2, 1});
    }
}
