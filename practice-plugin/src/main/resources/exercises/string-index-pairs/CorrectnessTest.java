package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    private final Solution solution = new Solution();

    private static int[][] oracle(String text, String[] words) {
        Set<String> set = new HashSet<>(List.of(words));
        List<int[]> out = new ArrayList<>();
        for (int s = 0; s < text.length(); s++) {
            for (int e = s; e < text.length(); e++) {
                if (set.contains(text.substring(s, e + 1))) {
                    out.add(new int[]{s, e});
                }
            }
        }
        return out.toArray(new int[0][]);
    }

    @Test
    void emptyTextHasNoMatches() {
        assertThat(solution.indexPairs("", new String[]{"a"})).isEmpty();
    }

    @Test
    void emptyWordsHasNoMatches() {
        assertThat(solution.indexPairs("abc", new String[0])).isEmpty();
    }

    @Test
    void wholeTextMatch() {
        assertThat(solution.indexPairs("abc", new String[]{"abc"})).isDeepEqualTo(new int[][]{{0, 2}});
    }

    @Test
    void singleLettersRepeat() {
        assertThat(solution.indexPairs("aaa", new String[]{"a"}))
                .isDeepEqualTo(new int[][]{{0, 0}, {1, 1}, {2, 2}});
    }

    @Test
    void outputOrderIgnoresWordOrderLongerFirst() {
        assertThat(solution.indexPairs("abcd", new String[]{"abcd", "bc", "ab", "a"}))
                .isDeepEqualTo(new int[][]{{0, 0}, {0, 1}, {0, 3}, {1, 2}});
    }

    @Test
    void outputOrderIgnoresWordOrderLaterStartFirst() {
        assertThat(solution.indexPairs("xyxy", new String[]{"y", "xy", "x"}))
                .isDeepEqualTo(new int[][]{{0, 0}, {0, 1}, {1, 1}, {2, 2}, {2, 3}, {3, 3}});
    }

    @Test
    void inputsAreNotModified() {
        String[] words = {"b", "a"};
        solution.indexPairs("ab", words);
        assertThat(words).containsExactly("b", "a");
    }

    @Test
    void matchesBruteForceOnRandomInput() {
        Random random = new Random(7);
        for (int round = 0; round < 300; round++) {
            StringBuilder sb = new StringBuilder();
            int len = random.nextInt(15);
            for (int i = 0; i < len; i++) {
                sb.append((char) ('a' + random.nextInt(3)));
            }
            Set<String> distinct = new HashSet<>();
            int count = random.nextInt(6);
            for (int i = 0; i < count; i++) {
                StringBuilder w = new StringBuilder();
                int wl = 1 + random.nextInt(4);
                for (int j = 0; j < wl; j++) {
                    w.append((char) ('a' + random.nextInt(3)));
                }
                distinct.add(w.toString());
            }
            String[] words = distinct.toArray(new String[0]);
            assertThat(solution.indexPairs(sb.toString(), words)).isDeepEqualTo(oracle(sb.toString(), words));
        }
    }

    @Test
    void longTextFinishesQuickly() {
        String text = "ab".repeat(20000);
        int[][] pairs = solution.indexPairs(text, new String[]{"ab", "ba", "abab"});
        assertThat(pairs.length).isEqualTo(20000 + 19999 + 19999);
    }
}
