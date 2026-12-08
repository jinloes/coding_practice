package com.jinloes.practice;

public final class Solution {
    private final int[] buffer;
    private int head;
    private int count;

    public Solution(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.buffer = new int[capacity];
    }

    public boolean enqueue(int value) {
        if (count == buffer.length) {
            return false;
        }
        int tail = (head + count) % buffer.length;
        buffer[tail] = value;
        count++;
        return true;
    }

    public Integer dequeue() {
        if (count == 0) {
            return null;
        }
        int value = buffer[head];
        head = (head + 1) % buffer.length;
        count--;
        return value;
    }

    public Integer peekFront() {
        return count == 0 ? null : buffer[head];
    }

    public Integer peekRear() {
        if (count == 0) {
            return null;
        }
        int rear = (head + count - 1) % buffer.length;
        return buffer[rear];
    }

    public int size() {
        return count;
    }

    public boolean isEmpty() {
        return count == 0;
    }

    public boolean isFull() {
        return count == buffer.length;
    }
}
