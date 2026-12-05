package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void rotatesByLessThanLength() {
        assertThat(values(Solution.rotateRight(build(1, 2, 3, 4, 5), 2)))
                .as("rotate [1, 2, 3, 4, 5] by 2").containsExactly(4, 5, 1, 2, 3);
    }

    @Test
    void wrapsAroundWhenStepsExceedLength() {
        assertThat(values(Solution.rotateRight(build(0, 1, 2), 4)))
                .as("rotate [0, 1, 2] by 4").containsExactly(2, 0, 1);
    }

    @Test
    void handlesEmptyList() {
        assertThat(Solution.rotateRight(null, 3)).as("rotate null by 3").isNull();
    }

    private static Solution.ListNode build(int... values) {
        Solution.ListNode head = null;
        for (int i = values.length - 1; i >= 0; i--) {
            Solution.ListNode node = new Solution.ListNode(values[i]);
            node.next = head;
            head = node;
        }
        return head;
    }

    private static List<Integer> values(Solution.ListNode head) {
        List<Integer> out = new ArrayList<>();
        for (Solution.ListNode n = head; n != null && out.size() < 10_000; n = n.next) {
            out.add(n.value);
        }
        return out;
    }
}
