package com.jinloes.practice;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public final class Solution {
    public boolean isBipartite(int nodeCount, int[][] edges) {
        if (nodeCount <= 0 || edges == null) {
            throw new IllegalArgumentException("nodeCount must be positive and edges non-null");
        }
        List<List<Integer>> adjacency = new ArrayList<>(nodeCount);
        for (int i = 0; i < nodeCount; i++) {
            adjacency.add(new ArrayList<>());
        }
        for (int[] edge : edges) {
            if (edge == null || edge.length != 2) {
                throw new IllegalArgumentException("Each edge must have length 2");
            }
            int u = edge[0];
            int v = edge[1];
            if (u < 0 || u >= nodeCount || v < 0 || v >= nodeCount) {
                throw new IllegalArgumentException("Edge endpoints must be within [0, nodeCount - 1]");
            }
            adjacency.get(u).add(v);
            adjacency.get(v).add(u);
        }
        int[] color = new int[nodeCount];
        Queue<Integer> queue = new ArrayDeque<>();
        for (int start = 0; start < nodeCount; start++) {
            if (color[start] != 0) {
                continue;
            }
            color[start] = 1;
            queue.add(start);
            while (!queue.isEmpty()) {
                int current = queue.poll();
                for (int neighbor : adjacency.get(current)) {
                    if (color[neighbor] == 0) {
                        color[neighbor] = -color[current];
                        queue.add(neighbor);
                    } else if (color[neighbor] == color[current]) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}
