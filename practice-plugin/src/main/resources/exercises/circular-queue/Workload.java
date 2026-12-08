package com.jinloes.practice;

/** Scaling workload for Circular Queue: O(size) wrap-around enqueue, dequeue, and peek calls. */
final class Workload {
    static final String UNIT = "operation";
    static final int[] SIZES = {4096, 8192, 16384, 32768};

    private Workload() {
    }

    static Object prepare(int size) {
        return new int[]{size};
    }

    static void run(Object state) {
        int size = ((int[]) state)[0];
        Solution queue = new Solution(size);
        int half = size / 2;
        for (int i = 0; i < half; i++) {
            queue.enqueue(i);
        }
        long checksum = 0;
        for (int i = 0; i < size; i++) {
            queue.enqueue(i);
            Integer front = queue.peekFront();
            Integer rear = queue.peekRear();
            Integer removed = queue.dequeue();
            if (front != null && rear != null && removed != null) {
                checksum += front + rear + removed;
            }
        }
        if (checksum == Long.MIN_VALUE + 1) {
            throw new IllegalStateException("Unexpected checksum");
        }
    }

    static int units(int size) {
        return size;
    }
}
