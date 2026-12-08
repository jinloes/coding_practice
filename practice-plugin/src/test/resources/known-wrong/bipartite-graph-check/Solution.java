package com.jinloes.practice;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public final class Solution {
    public boolean isBipartite(int nodeCount, int[][] edges) {
        if (nodeCount <= 0 || edges == null) {
            throw new IllegalArgumentException("invalid input");
        }
        List<List<Integer>> adj = new ArrayList<>(nodeCount);
        for (int i = 0; i < nodeCount; i++) {
            adj.add(new ArrayList<>());
        }
        for (int[] edge : edges) {
            adj.get(edge[0]).add(edge[1]);
            adj.get(edge[1]).add(edge[0]);
        }
        // Known wrong: only runs BFS from vertex 0 and ignores disconnected components.
        int[] color = new int[nodeCount];
        Queue<Integer> queue = new ArrayDeque<>();
        color[0] = 1;
        queue.add(0);
        while (!queue.isEmpty()) {
            int current = queue.poll();
            for (int neighbor : adj.get(current)) {
                if (color[neighbor] == 0) {
                    color[neighbor] = -color[current];
                    queue.add(neighbor);
                } else if (color[neighbor] == color[current]) {
                    return false;
                }
            }
        }
        return true;
    }
}
