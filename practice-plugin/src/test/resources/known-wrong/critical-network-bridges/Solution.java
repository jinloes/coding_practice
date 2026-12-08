package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

public final class Solution {
    public List<List<Integer>> findBridges(int nodeCount, int[][] edges) {
        if (nodeCount <= 0 || edges == null) {
            throw new IllegalArgumentException("invalid input");
        }
        // Known wrong: returns every edge whose endpoint has degree 1, missing internal bridges between cycles.
        int[] degree = new int[nodeCount];
        for (int[] e : edges) {
            degree[e[0]]++;
            degree[e[1]]++;
        }
        List<List<Integer>> result = new ArrayList<>();
        for (int[] e : edges) {
            if (degree[e[0]] == 1 || degree[e[1]] == 1) {
                result.add(List.of(Math.min(e[0], e[1]), Math.max(e[0], e[1])));
            }
        }
        return result;
    }
}
