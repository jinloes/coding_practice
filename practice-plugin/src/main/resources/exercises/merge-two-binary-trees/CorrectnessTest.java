package com.jinloes.practice;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void mergesDeepOverlap() {
        assertThat(levels(Solution.mergeTrees(tree(1, 2, null, 3), tree(1, 4, null, 5)))).containsExactly(2, 6, null, 8);
    }
    @Test
    void handlesNegativeValues() {
        assertThat(levels(Solution.mergeTrees(tree(-5, -1), tree(2, 3, -4)))).containsExactly(-3, 2, -4);
    }
    @Test
    void copiesOneSidedSubtreesOnEitherSide() {
        assertThat(levels(Solution.mergeTrees(tree(1, 2, null, 3), tree(1, null, 5, 6)))).containsExactly(2, 2, 5, 3, null, 6);
    }
    @Test
    void secondNullCopiesFirst() {
        assertThat(levels(Solution.mergeTrees(tree(5, 6, 7), null))).containsExactly(5, 6, 7);
    }
    @Test
    void doesNotMutateInputs() {
        Solution.TreeNode a = tree(4, 1, 7);
        Solution.TreeNode b = tree(2, null, 3, 8);
        Solution.mergeTrees(a, b);
        assertThat(levels(a)).containsExactly(4, 1, 7);
        assertThat(levels(b)).containsExactly(2, null, 3, 8);
    }
    @Test
    void resultSharesNoNodesWithInputs() {
        Solution.TreeNode a = tree(1, 2, 3);
        Solution.TreeNode b = tree(1, null, null, null, null);
        Solution.TreeNode merged = Solution.mergeTrees(a, b);
        assertThat(merged).isNotSameAs(a).isNotSameAs(b);
        assertThat(merged.left).isNotSameAs(a.left);
        assertThat(merged.right).isNotSameAs(a.right);
        Solution.TreeNode only = tree(9, 8);
        assertThat(Solution.mergeTrees(null, only)).isNotSameAs(only);
        assertThat(Solution.mergeTrees(only, null).left).isNotSameAs(only.left);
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
