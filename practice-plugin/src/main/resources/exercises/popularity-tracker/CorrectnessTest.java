package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void ignoresUnknownDecrementsAndAcceptsTies() {
        Solution t = new Solution();
        t.decreasePopularity(99);
        assertThat(t.mostPopular()).isEqualTo(-1);
        t.increasePopularity(1);
        t.increasePopularity(2);
        assertThat(t.mostPopular()).isIn(1, 2);
    }

    @Test
    void followsChangingMaximum() {
        Solution t = new Solution();
        for (int id : new int[]{1, 1, 2, 2, 2, 3, 3, 3}) {
            t.increasePopularity(id);
        }
        assertThat(t.mostPopular()).isIn(2, 3);
        t.decreasePopularity(2);
        t.decreasePopularity(3);
        assertThat(t.mostPopular()).isIn(1, 2, 3);
        t.decreasePopularity(1);
        t.decreasePopularity(1);
        assertThat(t.mostPopular()).isIn(2, 3);
    }

    @Test
    void unknownDecrementDoesNotStoreNegativeCount() {
        Solution t = new Solution();
        t.decreasePopularity(99);
        t.decreasePopularity(99);
        t.increasePopularity(99);
        assertThat(t.mostPopular()).as("unknown decrements must be ignored, not accumulate negative counts").isEqualTo(99);
        t.increasePopularity(42);
        t.increasePopularity(42);
        t.decreasePopularity(42);
        assertThat(t.mostPopular()).isIn(99, 42);
        t.decreasePopularity(42);
        assertThat(t.mostPopular()).isEqualTo(99);
    }

    @Test
    void removingIdAtZeroIgnoresExtraDecrementsAndFallsBackToLowerMaximum() {
        Solution t = new Solution();
        t.increasePopularity(7);
        t.increasePopularity(7);
        t.increasePopularity(7);
        t.increasePopularity(8);
        t.decreasePopularity(7);
        t.decreasePopularity(7);
        t.decreasePopularity(7);
        assertThat(t.mostPopular()).isEqualTo(8);
        t.decreasePopularity(7);
        t.decreasePopularity(7);
        t.decreasePopularity(8);
        assertThat(t.mostPopular()).isEqualTo(-1);
        t.increasePopularity(7);
        assertThat(t.mostPopular()).as("re-adding removed id after extra decrements starts at count 1").isEqualTo(7);
    }
}
