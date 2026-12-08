package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void capacityOneSupportsRepeatedFillAndDrain() {
        Solution queue = new Solution(1);
        assertThat(queue.isEmpty()).isTrue();
        assertThat(queue.isFull()).isFalse();
        assertThat(queue.size()).isZero();

        assertThat(queue.enqueue(-5)).isTrue();
        assertThat(queue.isFull()).isTrue();
        assertThat(queue.peekFront()).isEqualTo(-5);
        assertThat(queue.peekRear()).isEqualTo(-5);
        assertThat(queue.enqueue(99)).isFalse();
        assertThat(queue.peekFront()).isEqualTo(-5);
        assertThat(queue.peekRear()).isEqualTo(-5);

        assertThat(queue.dequeue()).isEqualTo(-5);
        assertThat(queue.isEmpty()).isTrue();
        assertThat(queue.dequeue()).isNull();
        assertThat(queue.enqueue(7)).isTrue();
        assertThat(queue.peekFront()).isEqualTo(7);
        assertThat(queue.peekRear()).isEqualTo(7);
    }

    @Test
    void preservesFifoOrderAcrossManyWrapAroundCycles() {
        Solution queue = new Solution(4);
        int nextIn = 1;
        int nextOut = 1;
        for (int round = 0; round < 25; round++) {
            assertThat(queue.enqueue(nextIn++)).isTrue();
            assertThat(queue.enqueue(nextIn++)).isTrue();
            assertThat(queue.dequeue()).isEqualTo(nextOut++);
            assertThat(queue.enqueue(nextIn++)).isTrue();
            assertThat(queue.dequeue()).isEqualTo(nextOut++);
            assertThat(queue.dequeue()).isEqualTo(nextOut++);
            assertThat(queue.isEmpty()).isTrue();
            assertThat(queue.size()).isZero();
        }
    }

    @Test
    void rejectedEnqueueDoesNotCorruptExistingElements() {
        Solution queue = new Solution(2);
        assertThat(queue.enqueue(100)).isTrue();
        assertThat(queue.enqueue(200)).isTrue();
        assertThat(queue.enqueue(300)).isFalse();
        assertThat(queue.size()).isEqualTo(2);
        assertThat(queue.dequeue()).isEqualTo(100);
        assertThat(queue.dequeue()).isEqualTo(200);
        assertThat(queue.dequeue()).isNull();
    }

    @Test
    void rejectsNonPositiveCapacity() {
        assertThatThrownBy(() -> new Solution(0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Solution(-3)).isInstanceOf(IllegalArgumentException.class);
    }
}
