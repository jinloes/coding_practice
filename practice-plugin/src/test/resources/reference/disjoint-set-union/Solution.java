package com.jinloes.practice;

import java.util.Arrays;

public final class Solution {
    private final int[] parent;
    private final int[] size;
    private int components;

    public Solution(int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("count must be positive");
        }
        this.parent = new int[count];
        this.size = new int[count];
        for (int i = 0; i < count; i++) {
            parent[i] = i;
        }
        Arrays.fill(size, 1);
        this.components = count;
    }

    public boolean union(int a, int b) {
        checkIndex(a);
        checkIndex(b);
        int rootA = find(a);
        int rootB = find(b);
        if (rootA == rootB) {
            return false;
        }
        if (size[rootA] < size[rootB]) {
            int tmp = rootA;
            rootA = rootB;
            rootB = tmp;
        }
        parent[rootB] = rootA;
        size[rootA] += size[rootB];
        components--;
        return true;
    }

    public boolean connected(int a, int b) {
        checkIndex(a);
        checkIndex(b);
        return find(a) == find(b);
    }

    public int componentSize(int x) {
        checkIndex(x);
        return size[find(x)];
    }

    public int componentCount() {
        return components;
    }

    private int find(int x) {
        int root = x;
        while (parent[root] != root) {
            root = parent[root];
        }
        int curr = x;
        while (parent[curr] != root) {
            int next = parent[curr];
            parent[curr] = root;
            curr = next;
        }
        return root;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= parent.length) {
            throw new IllegalArgumentException("Index out of range: " + index);
        }
    }
}
