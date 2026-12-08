package com.jinloes.practice;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public final class Solution {
    public List<List<Integer>> findBridges(int nodeCount, int[][] edges) {
        if (nodeCount <= 0 || edges == null) {
            throw new IllegalArgumentException("nodeCount must be positive and edges non-null");
        }
        int m = edges.length;
        int[] head = new int[nodeCount];
        Arrays.fill(head, -1);
        int[] to = new int[m * 2];
        int[] edgeId = new int[m * 2];
        int[] next = new int[m * 2];
        int cursor = 0;
        for (int i = 0; i < m; i++) {
            int[] edge = edges[i];
            if (edge == null || edge.length != 2) {
                throw new IllegalArgumentException("Each edge must have length 2");
            }
            int u = edge[0];
            int v = edge[1];
            if (u < 0 || u >= nodeCount || v < 0 || v >= nodeCount) {
                throw new IllegalArgumentException("Edge endpoints must be within [0, nodeCount - 1]");
            }
            to[cursor] = v;
            edgeId[cursor] = i;
            next[cursor] = head[u];
            head[u] = cursor++;

            to[cursor] = u;
            edgeId[cursor] = i;
            next[cursor] = head[v];
            head[v] = cursor++;
        }

        int[] disc = new int[nodeCount];
        int[] low = new int[nodeCount];
        int[] parentEdge = new int[nodeCount];
        int[] iter = new int[nodeCount];
        int[] stack = new int[nodeCount];
        int timer = 0;
        List<int[]> bridges = new ArrayList<>();

        for (int start = 0; start < nodeCount; start++) {
            if (disc[start] != 0) {
                continue;
            }
            int top = 0;
            disc[start] = low[start] = ++timer;
            parentEdge[start] = -1;
            iter[start] = head[start];
            stack[top++] = start;

            while (top > 0) {
                int u = stack[top - 1];
                int e = iter[u];
                if (e != -1) {
                    iter[u] = next[e];
                    int eid = edgeId[e];
                    if (eid == parentEdge[u]) {
                        continue;
                    }
                    int v = to[e];
                    if (disc[v] == 0) {
                        disc[v] = low[v] = ++timer;
                        parentEdge[v] = eid;
                        iter[v] = head[v];
                        stack[top++] = v;
                    } else if (disc[v] < low[u]) {
                        low[u] = disc[v];
                    }
                } else {
                    top--;
                    if (top > 0) {
                        int p = stack[top - 1];
                        if (low[u] < low[p]) {
                            low[p] = low[u];
                        }
                        if (low[u] > disc[p]) {
                            bridges.add(new int[]{Math.min(p, u), Math.max(p, u)});
                        }
                    }
                }
            }
        }

        bridges.sort(Comparator.comparingInt((int[] a) -> a[0]).thenComparingInt(a -> a[1]));
        List<List<Integer>> result = new ArrayList<>(bridges.size());
        for (int[] b : bridges) {
            result.add(List.of(b[0], b[1]));
        }
        return result;
    }
}
