package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void rejectsEnqueueWhenFullAndReportsRear() {
        Solution queue = new Solution(3);
        assertThat(queue.enqueue(10)).isTrue();
        assertThat(queue.enqueue(20)).isTrue();
        assertThat(queue.enqueue(30)).isTrue();
        assertThat(queue.enqueue(40)).isFalse();
        assertThat(queue.peekRear()).isEqualTo(30);
        assertThat(queue.isFull()).isTrue();
    }

    @Test
    void wrapsAroundAfterDequeueAndEnqueue() {
        Solution queue = new Solution(3);
        queue.enqueue(10);
        queue.enqueue(20);
        queue.enqueue(30);
        assertThat(queue.dequeue()).isEqualTo(10);
        assertThat(queue.enqueue(40)).isTrue();
        assertThat(queue.peekFront()).isEqualTo(20);
        assertThat(queue.peekRear()).isEqualTo(40);
    }

    @Test
    void emptyQueueReturnsNullForPeekAndDequeue() {
        Solution queue = new Solution(2);
        assertThat(queue.isEmpty()).isTrue();
        assertThat(queue.peekFront()).isNull();
        assertThat(queue.peekRear()).isNull();
        assertThat(queue.dequeue()).isNull();
    }
}
