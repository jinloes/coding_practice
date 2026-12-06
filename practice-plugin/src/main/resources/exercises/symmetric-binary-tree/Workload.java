package com.jinloes.practice;

final class Workload {
    static final String UNIT = "call";
    static final int[] SIZES = {4096, 8192, 16384, 32768, 65536};

    private Workload() {}

    static Object prepare(int size) {
        return build(size - 1, 1);
    }

    static void run(Object st) {
        if (!Solution.isSymmetric((Solution.TreeNode) st)) {
            throw new IllegalStateException();
        }
    }

    static int units(int size) {
        return 1;
    }

    private static Solution.TreeNode build(int size, int v) {
        if (size <= 0) return null;
        int c = (size - 1) / 2;
        return new Solution.TreeNode(v, build(c, v + 1), build(c, v + 1));
    }
}
