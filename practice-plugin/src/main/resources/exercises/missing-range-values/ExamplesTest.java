package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void findsTwoMissingNumbers() {
        assertThat(Solution.findMissing(new int[]{4, 3, 2, 7, 8, 2, 3, 1})).isEqualTo(List.of(5, 6));
    }

    @Test
    void findsMissingLargestNumber() {
        assertThat(Solution.findMissing(new int[]{1, 1})).isEqualTo(List.of(2));
    }

    @Test
    void permutationMissesNothing() {
        assertThat(Solution.findMissing(new int[]{1, 2, 3})).isEmpty();
    }
}
