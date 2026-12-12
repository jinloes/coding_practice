package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void negativeCountsThrow() {
        assertThatThrownBy(() -> Solution.buildLongest(-1, 0, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.buildLongest(0, -2, 1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Solution.buildLongest(1, 2, -3))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void allZerosReturnsEmpty() {
        assertThat(Solution.buildLongest(0, 0, 0)).isEmpty();
    }

    @Test
    void singleLetterCapsAtTwo() {
        assertValid(Solution.buildLongest(1, 0, 0), 1, 0, 0);
        assertValid(Solution.buildLongest(0, 2, 0), 0, 2, 0);
        assertValid(Solution.buildLongest(0, 0, 10), 0, 0, 10);
    }

    @Test
    void balancedCountsUseAllCharacters() {
        assertValid(Solution.buildLongest(5, 5, 5), 5, 5, 5);
        assertValid(Solution.buildLongest(4, 3, 2), 4, 3, 2);
    }

    @Test
    void heavilySkewedDominantLetter() {
        assertValid(Solution.buildLongest(100, 1, 1), 100, 1, 1);
        assertValid(Solution.buildLongest(1, 50, 2), 1, 50, 2);
    }

    @Test
    void exactBoundaryTwoToOneRatio() {
        // m == 2 * (others + 1) -> all characters fit exactly.
        assertValid(Solution.buildLongest(10, 2, 2), 10, 2, 2);
        assertValid(Solution.buildLongest(11, 2, 2), 11, 2, 2);
    }

    @Test
    void twoLettersOnly() {
        assertValid(Solution.buildLongest(0, 8, 3), 0, 8, 3);
        assertValid(Solution.buildLongest(6, 0, 2), 6, 0, 2);
    }

    private static void assertValid(String result, int a, int b, int c) {
        int total = a + b + c;
        int maxCount = Math.max(a, Math.max(b, c));
        int others = total - maxCount;
        int expectedLen = others + Math.min(maxCount, 2 * (others + 1));

        assertThat(result).as("counts (%d, %d, %d)", a, b, c).isNotNull().hasSize(expectedLen);
        assertThat(result).doesNotContain("aaa").doesNotContain("bbb").doesNotContain("ccc");
        int ca = 0;
        int cb = 0;
        int cc = 0;
        for (int i = 0; i < result.length(); i++) {
            char ch = result.charAt(i);
            assertThat(ch).isIn('a', 'b', 'c');
            if (ch == 'a') {
                ca++;
            } else if (ch == 'b') {
                cb++;
            } else {
                cc++;
            }
        }
        assertThat(ca).isLessThanOrEqualTo(a);
        assertThat(cb).isLessThanOrEqualTo(b);
        assertThat(cc).isLessThanOrEqualTo(c);
    }
}
