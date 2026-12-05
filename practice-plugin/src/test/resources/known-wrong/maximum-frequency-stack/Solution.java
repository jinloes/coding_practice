package com.jinloes.practice;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

public class Solution {
    private final Map<Integer, Integer> counts = new HashMap<>();
    private final Map<Integer, Deque<Integer>> levels = new HashMap<>();
    private int maxLevel;

    public Solution() {
    }

    public void push(int value) {
        int level = counts.merge(value, 1, Integer::sum);
        levels.computeIfAbsent(level, k -> new ArrayDeque<>()).push(value);
        maxLevel = Math.max(maxLevel, level);
    }

    public int pop() {
        if (maxLevel == 0) {
            throw new IllegalStateException("empty");
        }
        Deque<Integer> top = levels.get(maxLevel);
        int value = top.removeLast();
        if (top.isEmpty()) {
            levels.remove(maxLevel);
            maxLevel--;
        }
        if (counts.get(value) == 1) {
            counts.remove(value);
        } else {
            counts.merge(value, -1, Integer::sum);
        }
        return value;
    }
}
