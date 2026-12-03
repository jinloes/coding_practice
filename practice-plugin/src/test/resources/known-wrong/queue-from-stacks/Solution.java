package com.jinloes.practice;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.NoSuchElementException;

public final class Solution {
    private final Deque<Integer> stack = new ArrayDeque<>();

    public Solution() {}
    public void push(int value) { stack.push(value); }
    public int pop() {
        if (stack.isEmpty()) throw new NoSuchElementException();
        return stack.pop(); // LIFO instead of FIFO
    }
    public int peek() {
        if (stack.isEmpty()) throw new NoSuchElementException();
        return stack.peek();
    }
    public boolean isEmpty() { return stack.isEmpty(); }
}
