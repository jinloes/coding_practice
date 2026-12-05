package com.jinloes.practice;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void nullArrayGivesNull() {
        assertThat(Solution.buildMaxTree(null)).isNull();
    }
    @Test
    void singleValue() {
        assertThat(levels(Solution.buildMaxTree(new int[] {-8}))).containsExactly(-8);
    }
    @Test
    void descendingValuesLeanRight() {
        assertThat(levels(Solution.buildMaxTree(new int[] {3, 2, 1}))).containsExactly(3, null, 2, null, 1);
    }
    @Test
    void handlesNegativeValues() {
        assertThat(levels(Solution.buildMaxTree(new int[] {-5, -1, -9, -3}))).containsExactly(-1, -5, -3, null, null, -9);
    }
    @Test
    void keepsOriginalOrderInSubtrees() {
        assertThat(levels(Solution.buildMaxTree(new int[] {2, 1, 5, 4, 3, 6, 0}))).containsExactly(6, 5, 0, 2, 4, null, null, null, 1, null, 3);
    }
    @Test
    void doesNotModifyArray() {
        int[] values = {4, 9, 2, 7, 1};
        Solution.buildMaxTree(values);
        assertThat(values).containsExactly(4, 9, 2, 7, 1);
    }
    @Test
    void longAscendingRunIsAllLeftChildren() {
        int n = 5000;
        int[] values = new int[n];
        for (int i = 0; i < n; i++) values[i] = i;
        Solution.TreeNode cur = Solution.buildMaxTree(values);
        int expected = n - 1;
        while (cur != null) {
            assertThat(cur.value).isEqualTo(expected--);
            assertThat(cur.right).isNull();
            cur = cur.left;
        }
        assertThat(expected).isEqualTo(-1);
    }
    private static Solution.TreeNode tree(Integer... levels) {
        if (levels.length == 0 || levels[0] == null) return null;
        Solution.TreeNode root = new Solution.TreeNode(levels[0]);
        ArrayDeque<Solution.TreeNode> q = new ArrayDeque<>();
        q.add(root);
        int i = 1;
        while (!q.isEmpty() && i < levels.length) {
            Solution.TreeNode n = q.poll();
            if (levels[i] != null) { n.left = new Solution.TreeNode(levels[i]); q.add(n.left); }
            i++;
            if (i < levels.length && levels[i] != null) { n.right = new Solution.TreeNode(levels[i]); q.add(n.right); }
            i++;
        }
        return root;
    }

    private static List<Integer> levels(Solution.TreeNode root) {
        List<Integer> out = new ArrayList<>();
        LinkedList<Solution.TreeNode> q = new LinkedList<>();
        q.add(root);
        while (!q.isEmpty()) {
            Solution.TreeNode n = q.poll();
            if (n == null) { out.add(null); continue; }
            out.add(n.value);
            q.add(n.left);
            q.add(n.right);
        }
        while (!out.isEmpty() && out.get(out.size() - 1) == null) out.remove(out.size() - 1);
        return out;
    }
}
