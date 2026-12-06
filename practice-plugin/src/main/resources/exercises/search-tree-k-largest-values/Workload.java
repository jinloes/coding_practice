package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {4096, 8192, 16384, 32768, 65536};

    private Workload() {}

    static Object prepare(int size) {
        return new Object[]{build(0, size - 1), size / 2};
    }

    static void run(Object st) {
        Object[] data = (Object[]) st;
        if (Solution.kLargest((Solution.TreeNode) data[0], (Integer) data[1]).size() != (Integer) data[1]) {
            throw new IllegalStateException();
        }
    }

    static int units(int size) {
        return 1;
    }

    private static Solution.TreeNode build(int l, int h) {
        if (l > h) return null;
        int m = (l + h) >>> 1;
        return new Solution.TreeNode(m, build(l, m - 1), build(m + 1, h));
    }
}
