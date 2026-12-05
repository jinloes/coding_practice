package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void separatesEqualLettersByThree() {
        String result = new Solution().rearrange("aabbcc", 3);
        assertValid("aabbcc", 3, result);
    }

    @Test
    void reportsImpossibleSpacing() {
        assertThat(new Solution().rearrange("aaabc", 3)).isEmpty();
    }

    @Test
    void zeroDistanceAllowsAnyPermutation() {
        assertValid("abc", 0, new Solution().rearrange("abc", 0));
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
