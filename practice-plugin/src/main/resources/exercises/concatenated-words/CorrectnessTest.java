package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    private static boolean canSplit(String word, int start, Set<String> set, String self, int pieces) {
        if (start == word.length()) {
            return pieces >= 2;
        }
        for (int end = start + 1; end <= word.length(); end++) {
            String piece = word.substring(start, end);
            if (!piece.equals(self) && set.contains(piece)
                    && canSplit(word, end, set, self, pieces + 1)) {
                return true;
            }
        }
        return false;
    }

    private static List<String> oracle(String[] words) {
        Set<String> set = new HashSet<>(List.of(words));
        List<String> result = new ArrayList<>();
        for (String word : words) {
            if (canSplit(word, 0, set, word, 0)) {
                result.add(word);
            }
        }
        result.sort(null);
        return result;
    }

    @Test
    void emptyArrayReturnsEmptyList() {
        assertThat(new Solution().findConcatenated(new String[0])).isEmpty();
    }

    @Test
    void singleWordIsNotBuiltFromItself() {
        assertThat(new Solution().findConcatenated(new String[]{"aa"})).isEmpty();
    }

    @Test
    void wordCannotUseItselfAsOnePiece() {
        assertThat(new Solution().findConcatenated(new String[]{"cat", "dog"})).isEmpty();
    }

    @Test
    void greedyPieceChoiceFails() {
        assertThat(new Solution().findConcatenated(new String[]{"ab", "abc", "cd", "abcd"}))
                .containsExactly("abcd");
    }

    @Test
    void pieceMayBeReused() {
        assertThat(new Solution().findConcatenated(new String[]{"ab", "ababab"}))
                .containsExactly("ababab");
    }

    @Test
    void piecesMustBeShorterWords() {
        assertThat(new Solution().findConcatenated(new String[]{"a", "aa"})).containsExactly("aa");
    }

    @Test
    void resultIsSortedLexicographicallyRegardlessOfInputOrderOrLength() {
        String[] words = {"zzzz", "zz", "aaaaaa", "aaa", "zzz", "aa", "a"};
        assertThat(new Solution().findConcatenated(words))
                .containsExactly("aa", "aaa", "aaaaaa", "zzzz");
    }

    @Test
    void prefixMissingBlocksWord() {
        assertThat(new Solution().findConcatenated(new String[]{"ab", "cd", "abxcd"})).isEmpty();
    }

    @Test
    void matchesBruteForceOnRandomInput() {
        Random random = new Random(23);
        for (int round = 0; round < 150; round++) {
            Set<String> unique = new HashSet<>();
            int count = 1 + random.nextInt(10);
            while (unique.size() < count) {
                StringBuilder sb = new StringBuilder();
                int length = 1 + random.nextInt(6);
                for (int i = 0; i < length; i++) {
                    sb.append((char) ('a' + random.nextInt(2)));
                }
                unique.add(sb.toString());
            }
            String[] words = unique.toArray(new String[0]);
            assertThat(new Solution().findConcatenated(words)).isEqualTo(oracle(words));
        }
    }

    @Test
    void largeInputFinishesQuickly() {
        String[] words = new String[800];
        for (int i = 0; i < words.length; i++) {
            words[i] = "a".repeat(i + 1);
        }
        List<String> result = new Solution().findConcatenated(words);
        assertThat(result).hasSize(799);
        assertThat(result).doesNotContain("a");
    }
}
