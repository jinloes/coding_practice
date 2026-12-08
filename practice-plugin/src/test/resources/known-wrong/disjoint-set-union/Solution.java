package com.jinloes.practice;

public final class Solution {
    private final int[] group;
    private int components;

    public Solution(int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("count must be positive");
        }
        this.group = new int[count];
        for (int i = 0; i < count; i++) {
            group[i] = i;
        }
        this.components = count;
    }

    public boolean union(int a, int b) {
        // Known wrong: overwrites only b's direct group instead of merging entire component.
        if (group[a] == group[b]) {
            return false;
        }
        group[b] = group[a];
        components--;
        return true;
    }

    public boolean connected(int a, int b) {
        return group[a] == group[b];
    }

    public int componentSize(int x) {
        int count = 0;
        for (int g : group) {
            if (g == group[x]) {
                count++;
            }
        }
        return count;
    }

    public int componentCount() {
        return components;
    }
}
