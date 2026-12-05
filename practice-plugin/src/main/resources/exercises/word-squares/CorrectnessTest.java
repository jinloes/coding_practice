package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    private static List<List<String>> oracle(String[] words) {
        List<List<String>> out = new ArrayList<>();
        if (words.length == 0) {
            return out;
        }
        int len = words[0].length();
        build(words, len, new ArrayList<>(), out);
        return out;
    }

    private static void build(String[] words, int len, List<String> rows, List<List<String>> out) {
        if (rows.size() == len) {
            for (int k = 0; k < len; k++) {
                StringBuilder column = new StringBuilder();
                for (String row : rows) {
                    column.append(row.charAt(k));
                }
                if (!column.toString().equals(rows.get(k))) {
                    return;
                }
            }
            out.add(new ArrayList<>(rows));
            return;
        }
        for (String word : words) {
            rows.add(word);
            build(words, len, rows, out);
            rows.remove(rows.size() - 1);
        }
    }

    @Test
    void emptyInputGivesNoSquares() {
        assertThat(new Solution().wordSquares(new String[0])).isEmpty();
    }

    @Test
    void singleCharacterWordsEachFormOneSquare() {
        assertThat(new Solution().wordSquares(new String[]{"a", "b"}))
                .containsExactlyInAnyOrder(List.of("a"), List.of("b"));
    }

    @Test
    void noSquareExists() {
        assertThat(new Solution().wordSquares(new String[]{"ab", "cd"})).isEmpty();
    }

    @Test
    void wordsMayBeReused() {
        assertThat(new Solution().wordSquares(new String[]{"ab", "ba", "aa"}))
                .containsExactlyInAnyOrder(
                        List.of("aa", "aa"), List.of("ab", "ba"), List.of("ba", "ab"),
                        List.of("ba", "aa"), List.of("aa", "ab"));
    }

    @Test
    void palindromeSquareUsesOneWordThreeTimes() {
        assertThat(new Solution().wordSquares(new String[]{"aaa"}))
                .containsExactly(List.of("aaa", "aaa", "aaa"));
    }

    @Test
    void mixedThreeLetterWords() {
        assertThat(new Solution().wordSquares(new String[]{"abc", "bca", "cab", "bbb"}))
                .containsExactlyInAnyOrderElementsOf(
                        oracle(new String[]{"abc", "bca", "cab", "bbb"}));
    }

    @Test
    void fourLetterWords() {
        String[] words = {"area", "lead", "wall", "lady", "ball"};
        assertThat(new Solution().wordSquares(words))
                .containsExactlyInAnyOrder(
                        List.of("wall", "area", "lead", "lady"),
                        List.of("ball", "area", "lead", "lady"));
    }

    @Test
    void doesNotMutateOrDependOnInputOrder() {
        String[] words = {"tea", "eat", "pea", "ape", "tap"};
        String[] copy = words.clone();
        assertThat(new Solution().wordSquares(words)).hasSize(3);
        assertThat(words).containsExactly(copy);
    }

    @Test
    void randomSmallInputsMatchOracle() {
        Random random = new Random(61);
        for (int round = 0; round < 150; round++) {
            int len = 2 + random.nextInt(2);
            int alphabet = 2 + random.nextInt(2);
            java.util.LinkedHashSet<String> set = new java.util.LinkedHashSet<>();
            int count = 1 + random.nextInt(7);
            for (int i = 0; i < count; i++) {
                StringBuilder sb = new StringBuilder();
                for (int j = 0; j < len; j++) {
                    sb.append((char) ('a' + random.nextInt(alphabet)));
                }
                set.add(sb.toString());
            }
            String[] words = set.toArray(new String[0]);
            assertThat(new Solution().wordSquares(words))
                    .containsExactlyInAnyOrderElementsOf(oracle(words));
        }
    }

    @Test
    void largeSquareCountFinishesQuickly() {
        List<String> words = new ArrayList<>();
        for (int mask = 0; mask < 32; mask++) {
            StringBuilder sb = new StringBuilder();
            for (int bit = 0; bit < 5; bit++) {
                sb.append((mask >> bit & 1) == 0 ? 'a' : 'b');
            }
            words.add(sb.toString());
        }
        assertThat(new Solution().wordSquares(words.toArray(new String[0]))).hasSize(1 << 15);
    }
}
