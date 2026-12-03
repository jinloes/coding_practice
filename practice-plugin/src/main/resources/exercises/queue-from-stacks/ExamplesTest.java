package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void example1() {
        Solution q = new Solution();
        q.push(1);
        q.push(2);
        assertThat(q.peek()).isEqualTo(1);
        assertThat(q.pop()).isEqualTo(1);
        assertThat(q.isEmpty()).isFalse();
    }

    @Test
    void example2() {
        Solution q = new Solution();
        q.push(5);
        assertThat(q.pop()).isEqualTo(5);
        assertThat(q.isEmpty()).isTrue();
    }

    @Test
    void example3() {
        Solution q = new Solution();
        q.push(1);
        q.push(2);
        assertThat(q.pop()).isEqualTo(1);
        q.push(3);
        assertThat(q.pop()).isEqualTo(2);
        assertThat(q.pop()).isEqualTo(3);
    }
}
