package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void twoLongestChains() {
        assertThat(Solution.countLongest(new int[] {1, 3, 5, 4, 7})).as("countLongest([1, 3, 5, 4, 7])").isEqualTo(2L);
    }

    @Test
    void allEqualValues() {
        assertThat(Solution.countLongest(new int[] {2, 2, 2, 2, 2})).as("countLongest([2, 2, 2, 2, 2])").isEqualTo(5L);
    }

    @Test
    void threeLongestChains() {
        assertThat(Solution.countLongest(new int[] {1, 2, 4, 3, 5, 4, 7, 2}))
                .as("countLongest([1, 2, 4, 3, 5, 4, 7, 2])").isEqualTo(3L);
    }
}
