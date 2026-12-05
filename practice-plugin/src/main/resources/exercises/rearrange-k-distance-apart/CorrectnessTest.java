package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void emptyTextReturnsEmpty() {
        assertThat(new Solution().rearrange("", 4)).isEmpty();
    }

    @Test
    void zeroAndOneImposeNoSpacing() {
        assertValid("aaaa", 0, new Solution().rearrange("aaaa", 0));
        assertValid("aaaa", 1, new Solution().rearrange("aaaa", 1));
        assertValid("bbaa", 1, new Solution().rearrange("bbaa", 1));
    }

    @Test
    void adjacentSeparationWorksWhenBalanced() {
        assertValid("aabb", 2, new Solution().rearrange("aabb", 2));
        assertValid("aaabb", 2, new Solution().rearrange("aaabb", 2));
    }

    @Test
    void adjacentSeparationFailsWhenOneLetterDominates() {
        assertThat(new Solution().rearrange("aaab", 2)).isEmpty();
        assertThat(new Solution().rearrange("aa", 2)).isEmpty();
        assertThat(new Solution().rearrange("aba", 2)).isEqualTo("aba");
    }

    @Test
    void largerDistancesAreHonoured() {
        assertValid("aaabbbccc", 3, new Solution().rearrange("aaabbbccc", 3));
        assertValid("aabbccdd", 4, new Solution().rearrange("aabbccdd", 4));
        assertThat(new Solution().rearrange("aabbcc", 6)).isEmpty();
    }

    @Test
    void distanceLongerThanTheTextIsImpossibleForRepeats() {
        assertThat(new Solution().rearrange("aab", 4)).isEmpty();
        assertThat(new Solution().rearrange("aa", 2)).isEmpty();
        assertValid("abc", 9, new Solution().rearrange("abc", 9));
    }

    @Test
    void tightFitIsFoundAndOneShortIsRejected() {
        assertValid("aaabcd", 2, new Solution().rearrange("aaabcd", 2));
        assertThat(new Solution().rearrange("aaabcd", 3)).isEmpty();
        assertValid("aaabeed", 3, new Solution().rearrange("aaabeed", 3));
    }

    @Test
    void matchesFeasibilityRuleOnManyInputs() {
        long state = 99;
        for (int round = 0; round < 300; round++) {
            state = state * 6364136223846793005L + 1442695040888963407L;
            int length = 1 + (int) ((state >>> 33) % 12);
            int alphabet = 1 + (int) ((state >>> 20) % 5);
            int k = (int) ((state >>> 10) % 6);
            StringBuilder builder = new StringBuilder();
            long local = state;
            for (int i = 0; i < length; i++) {
                local = local * 6364136223846793005L + 1442695040888963407L;
                builder.append((char) ('a' + (int) ((local >>> 33) % alphabet)));
            }
            String text = builder.toString();
            String result = new Solution().rearrange(text, k);
            if (feasible(text, k)) {
                assertThat(result).as("feasible text=%s k=%d", text, k).hasSize(text.length());
                assertValid(text, k, result);
            } else {
                assertThat(result).as("infeasible text=%s k=%d", text, k).isEmpty();
            }
        }
    }

    @Test
    void handlesLargeInput() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 20000; i++) {
            builder.append((char) ('a' + i % 7));
        }
        String text = builder.toString();
        assertValid(text, 7, new Solution().rearrange(text, 7));
    }

    @Test
    void rejectsInvalidArguments() {
        assertThatThrownBy(() -> new Solution().rearrange(null, 2)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Solution().rearrange("abc", -1)).isInstanceOf(IllegalArgumentException.class);
    }

    private static boolean feasible(String text, int k) {
        if (k <= 1 || text.isEmpty()) {
            return true;
        }
        int[] counts = new int[26];
        for (char c : text.toCharArray()) {
            counts[c - 'a']++;
        }
        int max = 0;
        int ties = 0;
        for (int count : counts) {
            if (count > max) {
                max = count;
                ties = 1;
            } else if (count == max) {
                ties++;
            }
        }
        return (long) (max - 1) * k + ties <= text.length();
    }

    private static void assertValid(String text, int k, String result) {
        assertThat(sorted(result)).as("same characters as %s", text).isEqualTo(sorted(text));
        for (int i = 0; i < result.length(); i++) {
            for (int j = i + 1; j < Math.min(result.length(), i + k); j++) {
                assertThat(result.charAt(j)).as("indices %d and %d of %s", i, j, result).isNotEqualTo(result.charAt(i));
            }
        }
    }

    private static String sorted(String value) {
        char[] chars = value.toCharArray();
        Arrays.sort(chars);
        return new String(chars);
    }
}
