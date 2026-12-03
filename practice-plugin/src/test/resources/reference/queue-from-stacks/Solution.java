package com.jinloes.practice;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.NoSuchElementException;

public final class Solution {
    private final Deque<Integer> in = new ArrayDeque<>();
    private final Deque<Integer> out = new ArrayDeque<>();

    public Solution() {
    }

    public void push(int value) {
        in.push(value);
    }

    public int pop() {
        moveIfNeeded();
        if (out.isEmpty()) {
            throw new NoSuchElementException("Queue is empty");
        }
        return out.pop();
    }

    public int peek() {
        moveIfNeeded();
        if (out.isEmpty()) {
            throw new NoSuchElementException("Queue is empty");
        }
        return out.peek();
    }

    public boolean isEmpty() {
        return in.isEmpty() && out.isEmpty();
    }

    private void moveIfNeeded() {
        if (out.isEmpty()) {
            while (!in.isEmpty()) {
                out.push(in.pop());
            }
        }
    }
}
