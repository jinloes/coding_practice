package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void findsTwoDuplicates() {
        assertThat(Solution.findDuplicates(new int[]{4, 3, 2, 7, 8, 2, 3, 1})).isEqualTo(List.of(2, 3));
    }

    @Test
    void findsRepeatedFirstValue() {
        assertThat(Solution.findDuplicates(new int[]{1, 1, 2})).isEqualTo(List.of(1));
    }

    @Test
    void singleElementHasNoDuplicates() {
        assertThat(Solution.findDuplicates(new int[]{1})).isEmpty();
    }
}
