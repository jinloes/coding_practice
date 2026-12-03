package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void example1() {
        int[][] bookings = {{0, 4}, {2, 5}, {5, 8}, {6, 9}};
        assertThat(Solution.assignStudios(bookings, 1, 0, 0))
                .containsExactly(0, 1, 0, 1);
    }

    @Test
    void example2() {
        int[][] bookings = {{0, 2}, {3, 5}, {6, 8}, {11, 13}};
        assertThat(Solution.assignStudios(bookings, 1, 2, 4))
                .containsExactly(0, 0, 1, 0);
    }

    @Test
    void example3() {
        int[][] bookings = {{5, 8}, {0, 5}, {0, 3}, {4, 7}};
        assertThat(Solution.assignStudios(bookings, 1, 0, 0))
                .containsExactly(2, 1, 0, 0);
    }
}
