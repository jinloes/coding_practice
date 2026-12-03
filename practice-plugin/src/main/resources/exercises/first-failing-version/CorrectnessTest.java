package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void handlesFirstAndLastVersion() {
        assertThat(Solution.firstFailing(10, v -> v >= 1)).isEqualTo(1);
        assertThat(Solution.firstFailing(10, v -> v >= 10)).isEqualTo(10);
    }

    @Test
    void handlesMaxIntWithoutMidpointOverflow() {
        AtomicInteger calls = new AtomicInteger();
        int target = Integer.MAX_VALUE - 3;
        int found = Solution.firstFailing(Integer.MAX_VALUE, v -> {
            calls.incrementAndGet();
            return v >= target;
        });
        assertThat(found).isEqualTo(target);
        assertThat(calls.get()).isLessThanOrEqualTo(35);
    }
}
