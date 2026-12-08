package com.jinloes.practice;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public final class Solution {
    public boolean hasPath(int nodeCount, int[][] edges, int source, int target) {
        if (nodeCount <= 0 || edges == null) {
            throw new IllegalArgumentException("nodeCount must be positive and edges non-null");
        }
        if (source < 0 || source >= nodeCount || target < 0 || target >= nodeCount) {
            throw new IllegalArgumentException("source and target must be within [0, nodeCount - 1]");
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
        if (source == target) {
            return true;
        }
        boolean[] visited = new boolean[nodeCount];
        Queue<Integer> queue = new ArrayDeque<>();
        visited[source] = true;
        queue.add(source);
        while (!queue.isEmpty()) {
            int current = queue.poll();
            for (int neighbor : adjacency.get(current)) {
                if (neighbor == target) {
                    return true;
                }
                if (!visited[neighbor]) {
                    visited[neighbor] = true;
                    queue.add(neighbor);
                }
            }
        }
        return false;
    }
}
