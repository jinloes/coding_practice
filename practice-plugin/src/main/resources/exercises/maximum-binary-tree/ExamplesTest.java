package com.jinloes.practice;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void buildsSplitAtMaximum() {
        assertThat(levels(Solution.buildMaxTree(new int[] {4, 9, 2, 7, 1}))).containsExactly(9, 4, 7, null, null, 2, 1);
    }
    @Test
    void ascendingValuesLeanLeft() {
        assertThat(levels(Solution.buildMaxTree(new int[] {1, 2, 3}))).containsExactly(3, 2, null, 1);
    }
    @Test
    void emptyArrayGivesNull() {
        assertThat(Solution.buildMaxTree(new int[] {})).isNull();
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
