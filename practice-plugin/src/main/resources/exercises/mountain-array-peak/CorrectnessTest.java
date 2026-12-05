package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void minimumLengthMountain() {
        assertThat(Solution.peakIndex(new int[] {1, 2, 1})).isEqualTo(1);
    }

    @Test
    void exhaustiveEveryLengthAndPeakPosition() {
        for (int length = 3; length <= 12; length++) {
            for (int peak = 1; peak <= length - 2; peak++) {
                int[] heights = new int[length];
                for (int i = 0; i < length; i++) {
                    heights[i] = i <= peak ? i : 2 * peak - i;
                }
                assertThat(Solution.peakIndex(heights))
                        .as("length=%d peak=%d", length, peak).isEqualTo(peak);
            }
        }
    }

    @Test
    void negativeValues() {
        assertThat(Solution.peakIndex(new int[] {-9, -5, -2, -4, -8})).isEqualTo(2);
    }

    @Test
    void extremeValues() {
        assertThat(Solution.peakIndex(new int[] {Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE}))
                .isEqualTo(1);
        assertThat(Solution.peakIndex(new int[] {Integer.MIN_VALUE, 0, Integer.MAX_VALUE, 5}))
                .isEqualTo(2);
    }

    @Test
    void peakAtOddAndEvenMidpoints() {
        assertThat(Solution.peakIndex(new int[] {1, 2, 3, 4, 5, 6, 7, 3})).isEqualTo(6);
        assertThat(Solution.peakIndex(new int[] {1, 9, 8, 7, 6, 5, 4, 3})).isEqualTo(1);
    }

    @Test
    void largeMountain() {
        int length = 200_001;
        int peak = 123_456;
        int[] heights = new int[length];
        for (int i = 0; i < length; i++) {
            heights[i] = i <= peak ? i : 2 * peak - i;
        }
        assertThat(Solution.peakIndex(heights)).isEqualTo(peak);
    }

    @Test
    void doesNotModifyInput() {
        int[] heights = {1, 3, 5, 4, 2};
        Solution.peakIndex(heights);
        assertThat(heights).containsExactly(1, 3, 5, 4, 2);
    }
}
