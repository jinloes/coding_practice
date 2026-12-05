package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    private static int bruteForcePop(List<Integer> items) {
        int best = -1;
        int bestCount = -1;
        for (int i = items.size() - 1; i >= 0; i--) {
            int value = items.get(i);
            int count = 0;
            for (int other : items) {
                if (other == value) {
                    count++;
                }
            }
            if (count > bestCount) {
                bestCount = count;
                best = i;
            }
        }
        return items.remove(best);
    }

    @Test
    void tieGoesToMostRecentlyPushedWhenSmallerValueIsNewer() {
        Solution stack = new Solution();
        stack.push(9);
        stack.push(3);
        assertThat(stack.pop()).isEqualTo(3);
        assertThat(stack.pop()).isEqualTo(9);
    }

    @Test
    void tieGoesToMostRecentlyPushedWhenLargerValueIsNewer() {
        Solution stack = new Solution();
        stack.push(3);
        stack.push(9);
        assertThat(stack.pop()).isEqualTo(9);
        assertThat(stack.pop()).isEqualTo(3);
    }

    @Test
    void recencyIsPerFrequencyLevel() {
        Solution stack = new Solution();
        for (int value : new int[]{1, 2, 1, 2, 1}) {
            stack.push(value);
        }
        assertThat(stack.pop()).isEqualTo(1);
        assertThat(stack.pop()).isEqualTo(2);
        assertThat(stack.pop()).isEqualTo(1);
        assertThat(stack.pop()).isEqualTo(2);
        assertThat(stack.pop()).isEqualTo(1);
    }

    @Test
    void popLowersCountSoValueCanLoseLater() {
        Solution stack = new Solution();
        stack.push(4);
        stack.push(4);
        stack.push(8);
        stack.push(8);
        assertThat(stack.pop()).isEqualTo(8);
        stack.push(6);
        assertThat(stack.pop()).isEqualTo(4);
    }

    @Test
    void extremeAndNegativeValues() {
        Solution stack = new Solution();
        stack.push(Integer.MIN_VALUE);
        stack.push(-1);
        stack.push(Integer.MIN_VALUE);
        stack.push(Integer.MAX_VALUE);
        assertThat(stack.pop()).isEqualTo(Integer.MIN_VALUE);
        assertThat(stack.pop()).isEqualTo(Integer.MAX_VALUE);
        assertThat(stack.pop()).isEqualTo(-1);
        assertThat(stack.pop()).isEqualTo(Integer.MIN_VALUE);
        assertThatThrownBy(stack::pop).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void containerCanBeEmptiedAndReused() {
        Solution stack = new Solution();
        stack.push(1);
        assertThat(stack.pop()).isEqualTo(1);
        assertThatThrownBy(stack::pop).isInstanceOf(IllegalStateException.class);
        stack.push(2);
        assertThat(stack.pop()).isEqualTo(2);
    }

    @Test
    void instancesAreIndependent() {
        Solution first = new Solution();
        Solution second = new Solution();
        first.push(1);
        assertThatThrownBy(second::pop).isInstanceOf(IllegalStateException.class);
        assertThat(first.pop()).isEqualTo(1);
    }

    @Test
    void matchesBruteForceOnRandomOperations() {
        Random random = new Random(21);
        for (int round = 0; round < 100; round++) {
            Solution stack = new Solution();
            List<Integer> model = new ArrayList<>();
            for (int step = 0; step < 60; step++) {
                if (model.isEmpty() || random.nextInt(5) < 3) {
                    int value = random.nextInt(5) - 2;
                    stack.push(value);
                    model.add(value);
                } else {
                    assertThat(stack.pop()).isEqualTo(bruteForcePop(model));
                }
            }
            while (!model.isEmpty()) {
                assertThat(stack.pop()).isEqualTo(bruteForcePop(model));
            }
        }
    }

    @Test
    void manyOperationsFinishQuickly() {
        Solution stack = new Solution();
        for (int i = 0; i < 200000; i++) {
            stack.push(i % 100);
        }
        for (int i = 0; i < 200000; i++) {
            stack.pop();
        }
        assertThatThrownBy(stack::pop).isInstanceOf(IllegalStateException.class);
    }
}
