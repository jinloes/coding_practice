package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    private static int oracle(String[] words, String prefix, String suffix) {
        for (int i = words.length - 1; i >= 0; i--) {
            if (words[i].startsWith(prefix) && words[i].endsWith(suffix)) {
                return i;
            }
        }
        return -1;
    }

    @Test
    void emptyWordListFindsNothing() {
        assertThat(new Solution(new String[0]).find("", "")).isEqualTo(-1);
    }

    @Test
    void emptyPrefixAndSuffixMatchLastWord() {
        assertThat(new Solution(new String[]{"a", "bb", "c"}).find("", "")).isEqualTo(2);
    }

    @Test
    void emptyPrefixUsesSuffixOnly() {
        assertThat(new Solution(new String[]{"cat", "dot", "hat", "dog"}).find("", "at")).isEqualTo(2);
    }

    @Test
    void emptySuffixUsesPrefixOnly() {
        assertThat(new Solution(new String[]{"cat", "dot", "hat", "dog"}).find("d", "")).isEqualTo(3);
    }

    @Test
    void prefixAndSuffixMayOverlap() {
        assertThat(new Solution(new String[]{"aba"}).find("ab", "ba")).isEqualTo(0);
    }

    @Test
    void duplicateWordsReturnLargestIndex() {
        assertThat(new Solution(new String[]{"go", "stop", "go"}).find("g", "o")).isEqualTo(2);
    }

    @Test
    void earlierWordMatchesWhenLaterOnesDoNot() {
        assertThat(new Solution(new String[]{"tree", "trap", "tiny"}).find("tr", "ee")).isEqualTo(0);
    }

    @Test
    void prefixAndSuffixMustBothMatchTheSameWord() {
        assertThat(new Solution(new String[]{"abxx", "yyab"}).find("ab", "ab")).isEqualTo(-1);
    }

    @Test
    void queryLongerThanWordDoesNotMatch() {
        assertThat(new Solution(new String[]{"ab"}).find("abc", "")).isEqualTo(-1);
        assertThat(new Solution(new String[]{"ab"}).find("", "cab")).isEqualTo(-1);
    }

    @Test
    void matchesBruteForceOnRandomInput() {
        Random random = new Random(11);
        for (int round = 0; round < 100; round++) {
            String[] words = new String[1 + random.nextInt(15)];
            for (int i = 0; i < words.length; i++) {
                words[i] = randomWord(random, 1 + random.nextInt(5));
            }
            Solution solution = new Solution(words);
            for (int q = 0; q < 40; q++) {
                String prefix = randomWord(random, random.nextInt(3));
                String suffix = randomWord(random, random.nextInt(3));
                assertThat(solution.find(prefix, suffix)).isEqualTo(oracle(words, prefix, suffix));
            }
        }
    }

    @Test
    void manyWordsAndQueriesFinishQuickly() {
        Random random = new Random(5);
        String[] words = new String[20000];
        for (int i = 0; i < words.length; i++) {
            words[i] = randomWord(random, 3 + random.nextInt(6));
        }
        Solution solution = new Solution(words);
        for (int q = 0; q < 20000; q++) {
            int index = random.nextInt(words.length);
            String w = words[index];
            int p = random.nextInt(w.length() + 1);
            int s = random.nextInt(w.length() + 1);
            String prefix = w.substring(0, p);
            String suffix = w.substring(w.length() - s);
            assertThat(solution.find(prefix, suffix)).isGreaterThanOrEqualTo(index);
        }
    }

    private static String randomWord(Random random, int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append((char) ('a' + random.nextInt(3)));
        }
        return sb.toString();
    }
}
