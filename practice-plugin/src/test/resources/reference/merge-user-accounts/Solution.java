package com.jinloes.practice;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Solution {
    private Solution() {
    }

    public static List<List<String>> mergeAccounts(List<List<String>> accounts) {
        Map<String, String> parent = new HashMap<>();
        Map<String, String> owner = new HashMap<>();
        for (List<String> account : accounts) {
            if (account.size() < 2) {
                continue;
            }
            String name = account.get(0);
            String first = account.get(1);
            parent.putIfAbsent(first, first);
            owner.put(first, name);
            for (int i = 2; i < account.size(); i++) {
                String email = account.get(i);
                parent.putIfAbsent(email, email);
                owner.put(email, name);
                union(parent, first, email);
            }
        }
        Map<String, List<String>> groups = new HashMap<>();
        for (String email : parent.keySet()) {
            String root = find(parent, email);
            groups.computeIfAbsent(root, ignored -> new ArrayList<>()).add(email);
        }
        List<List<String>> result = new ArrayList<>(groups.size());
        for (Map.Entry<String, List<String>> entry : groups.entrySet()) {
            List<String> emails = entry.getValue();
            Collections.sort(emails);
            List<String> row = new ArrayList<>(emails.size() + 1);
            row.add(owner.get(entry.getKey()));
            row.addAll(emails);
            result.add(row);
        }
        result.sort(Comparator.comparing((List<String> row) -> row.get(0))
                .thenComparing(row -> row.get(1)));
        return result;
    }

    private static String find(Map<String, String> parent, String x) {
        String root = x;
        while (!root.equals(parent.get(root))) {
            root = parent.get(root);
        }
        String curr = x;
        while (!curr.equals(root)) {
            String next = parent.get(curr);
            parent.put(curr, root);
            curr = next;
        }
        return root;
    }

    private static void union(Map<String, String> parent, String a, String b) {
        String ra = find(parent, a);
        String rb = find(parent, b);
        if (!ra.equals(rb)) {
            parent.put(ra, rb);
        }
    }
}
