package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void example1() {
        assertValid(Solution.buildLongest(1, 1, 7), 1, 1, 7, 8);
    }

    @Test
    void example2() {
        assertValid(Solution.buildLongest(7, 1, 0), 7, 1, 0, 5);
    }

    @Test
    void example3() {
        assertValid(Solution.buildLongest(2, 2, 1), 2, 2, 1, 5);
    }

    private static void assertValid(String result, int a, int b, int c, int expectedLen) {
        assertThat(result).isNotNull().hasSize(expectedLen);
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
