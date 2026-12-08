package com.jinloes.practice;

public final class Solution {
    private final int[] buffer;
    private int head;
    private int tail;

    public Solution(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.buffer = new int[capacity];
    }

    public boolean enqueue(int value) {
        // Known wrong: does not wrap around, so slots freed by dequeue are never reused.
        if (tail >= buffer.length) {
            return false;
        }
        buffer[tail++] = value;
        return true;
    }

    public Integer dequeue() {
        if (head == tail) {
            return null;
        }
        return buffer[head++];
    }

    public Integer peekFront() {
        return head == tail ? null : buffer[head];
    }

    public Integer peekRear() {
        return head == tail ? null : buffer[tail - 1];
    }

    public int size() {
        return tail - head;
    }

    public boolean isEmpty() {
        return head == tail;
    }

    public boolean isFull() {
        return tail >= buffer.length;
    }
}
