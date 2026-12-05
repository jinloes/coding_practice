package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

public class Solution {
    private static final class Node {
        final Node[] next = new Node[26];
        boolean end;
    }

    public int[][] indexPairs(String text, String[] words) {
        Node root = new Node();
        for (String word : words) {
            Node node = root;
            for (int i = 0; i < word.length(); i++) {
                int c = word.charAt(i) - 'a';
                if (node.next[c] == null) {
                    node.next[c] = new Node();
                }
                node = node.next[c];
            }
            node.end = true;
        }
        List<int[]> pairs = new ArrayList<>();
        for (int start = 0; start < text.length(); start++) {
            Node node = root;
            for (int end = start; end < text.length(); end++) {
                node = node.next[text.charAt(end) - 'a'];
                if (node == null) {
                    break;
                }
                if (node.end) {
                    pairs.add(new int[]{start, end});
                }
            }
        }
        return pairs.toArray(new int[0][]);
    }
}
