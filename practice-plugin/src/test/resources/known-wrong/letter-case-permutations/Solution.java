package com.jinloes.practice;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Solution {
    /** Bug: only toggles the case of letters that start lowercase, so uppercase letters stay fixed. */
    public static List<String> casePermutations(String text) {
        if (text == null || text.length() > 12 || !text.matches("[A-Za-z0-9]*")) {
            throw new IllegalArgumentException("text must be up to 12 letters or digits");
        }
        List<String> result = new ArrayList<>();
        build(text, 0, new StringBuilder(), result);
        Collections.sort(result);
        return result;
    }

    private static void build(String text, int index, StringBuilder current, List<String> result) {
        if (index == text.length()) {
            result.add(current.toString());
            return;
        }
        char c = text.charAt(index);
        if (Character.isLowerCase(c)) {
            for (char option : new char[] {c, Character.toUpperCase(c)}) {
                current.append(option);
                build(text, index + 1, current, result);
                current.setLength(current.length() - 1);
            }
        } else {
            current.append(c);
            build(text, index + 1, current, result);
            current.setLength(current.length() - 1);
        }
    }
}
