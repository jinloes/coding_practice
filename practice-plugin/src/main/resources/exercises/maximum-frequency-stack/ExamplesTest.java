package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExamplesTest {
    @Test
    void popsMostFrequentThenMostRecent() {
        Solution stack = new Solution();
        for (int value : new int[]{5, 7, 5, 7, 4, 5}) {
            stack.push(value);
        }
        assertThat(stack.pop()).isEqualTo(5);
        assertThat(stack.pop()).isEqualTo(7);
        assertThat(stack.pop()).isEqualTo(5);
        assertThat(stack.pop()).isEqualTo(4);
    }

    @Test
    void emptyPopThrows() {
        Solution stack = new Solution();
        assertThatThrownBy(stack::pop).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void repeatedValueIsReturnedBeforeSingles() {
        Solution stack = new Solution();
        stack.push(1);
        stack.push(2);
        stack.push(2);
        assertThat(stack.pop()).isEqualTo(2);
        assertThat(stack.pop()).isEqualTo(2);
        assertThat(stack.pop()).isEqualTo(1);
    }
}
