package com.jinloes.practice;

public final class Solution {
    public boolean hasPath(int nodeCount, int[][] edges, int source, int target) {
        if (nodeCount <= 0 || edges == null) {
            throw new IllegalArgumentException("invalid input");
        }
        if (source == target) {
            return true;
        }
        // Known wrong: only checks direct single-hop edges.
        for (int[] edge : edges) {
            if ((edge[0] == source && edge[1] == target) || (edge[1] == source && edge[0] == target)) {
                return true;
            }
        }
        return false;
    }
}
