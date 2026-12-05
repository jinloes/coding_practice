package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    private final Solution solution = new Solution();

    private static String oracle(String[] words) {
        Set<String> set = new HashSet<>(java.util.Arrays.asList(words));
        String best = "";
        for (String word : words) {
            boolean ok = !word.isEmpty();
            for (int i = 1; i <= word.length() && ok; i++) {
                ok = set.contains(word.substring(0, i));
            }
            if (ok && (word.length() > best.length()
                    || (word.length() == best.length() && word.compareTo(best) < 0))) {
                best = word;
            }
        }
        return best;
    }

    @Test
    void emptyArrayReturnsEmpty() {
        assertThat(solution.longestWord(new String[0])).isEmpty();
    }

    @Test
    void singleLetterWord() {
        assertThat(solution.longestWord(new String[]{"q"})).isEqualTo("q");
    }

    @Test
    void tieBreakPrefersSmallerWhenLargerComesFirst() {
        assertThat(solution.longestWord(new String[]{"zz", "z", "ab", "a"})).isEqualTo("ab");
    }

    @Test
    void tieBreakPrefersSmallerWhenSmallerComesFirst() {
        assertThat(solution.longestWord(new String[]{"a", "ab", "z", "zz"})).isEqualTo("ab");
    }

    @Test
    void longerBeatsSmallerAlphabetically() {
        assertThat(solution.longestWord(new String[]{"a", "aa", "b", "bb", "bbb"})).isEqualTo("bbb");
    }

    @Test
    void missingMiddlePrefixBreaksChain() {
        assertThat(solution.longestWord(new String[]{"a", "abc", "abcd", "b", "bc"})).isEqualTo("bc");
    }

    @Test
    void duplicatesAreHarmless() {
        assertThat(solution.longestWord(new String[]{"a", "a", "ab", "ab", "abc"})).isEqualTo("abc");
    }

    @Test
    void inputIsNotModified() {
        String[] words = {"ab", "a", "abc"};
        solution.longestWord(words);
        assertThat(words).containsExactly("ab", "a", "abc");
    }

    @Test
    void matchesOracleOnRandomInput() {
        Random random = new Random(33);
        for (int round = 0; round < 300; round++) {
            String[] words = new String[random.nextInt(25)];
            for (int i = 0; i < words.length; i++) {
                int len = 1 + random.nextInt(4);
                StringBuilder sb = new StringBuilder();
                for (int j = 0; j < len; j++) {
                    sb.append((char) ('a' + random.nextInt(2)));
                }
                words[i] = sb.toString();
            }
            assertThat(solution.longestWord(words)).isEqualTo(oracle(words));
        }
    }

    @Test
    void largeChainFinishesQuickly() {
        String[] words = new String[2000];
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            sb.append((char) ('a' + i % 26));
            words[words.length - 1 - i] = sb.toString();
        }
        assertThat(solution.longestWord(words)).hasSize(2000);
    }
}
