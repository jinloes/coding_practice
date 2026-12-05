package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void takesCheapestPairsFromTheFront() {
        List<int[]> result = new Solution().smallestPairs(new int[]{1, 7, 11}, new int[]{2, 4, 6}, 3);
        assertThat(result).containsExactly(new int[]{1, 2}, new int[]{1, 4}, new int[]{1, 6});
    }

    @Test
    void duplicateValuesFormSeparatePairs() {
        List<int[]> result = new Solution().smallestPairs(new int[]{1, 1, 2}, new int[]{1, 2, 3}, 2);
        assertThat(result).containsExactly(new int[]{1, 1}, new int[]{1, 1});
    }

    @Test
    void returnsEverythingWhenKExceedsPairCount() {
        List<int[]> result = new Solution().smallestPairs(new int[]{1, 2}, new int[]{3}, 5);
        assertThat(result).containsExactly(new int[]{1, 3}, new int[]{2, 3});
    }
}
