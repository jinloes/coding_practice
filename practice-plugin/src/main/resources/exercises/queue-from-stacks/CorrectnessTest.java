package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void emptyQueueThrowsOnPopAndPeek() {
        Solution q = new Solution();
        assertThat(q.isEmpty()).isTrue();
        assertThatThrownBy(q::pop).isInstanceOf(NoSuchElementException.class);
        assertThatThrownBy(q::peek).isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void interleavedPushesAndPopsPreserveFifoOrder() {
        Solution q = new Solution();
        for (int i = 0; i < 10; i++) {
            q.push(i);
        }
        for (int i = 0; i < 5; i++) {
            assertThat(q.peek()).isEqualTo(i);
            assertThat(q.pop()).isEqualTo(i);
        }
        for (int i = 10; i < 15; i++) {
            q.push(i);
        }
        for (int i = 5; i < 15; i++) {
            assertThat(q.pop()).isEqualTo(i);
        }
        assertThat(q.isEmpty()).isTrue();
    }

    @Test
    void handlesNegativeAndExtremeIntegers() {
        Solution q = new Solution();
        q.push(Integer.MIN_VALUE);
        q.push(0);
        q.push(Integer.MAX_VALUE);
        assertThat(q.pop()).isEqualTo(Integer.MIN_VALUE);
        assertThat(q.pop()).isEqualTo(0);
        assertThat(q.pop()).isEqualTo(Integer.MAX_VALUE);
    }
}
