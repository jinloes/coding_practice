package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    private static boolean isPeak(int[] numbers, int index) {
        if (index < 0 || index >= numbers.length) {
            return false;
        }
        boolean leftOk = index == 0 || numbers[index] > numbers[index - 1];
        boolean rightOk = index == numbers.length - 1 || numbers[index] > numbers[index + 1];
        return leftOk && rightOk;
    }

    private static void assertValidPeak(int[] numbers) {
        int[] copy = numbers.clone();
        int index = Solution.findPeak(numbers);
        assertThat(isPeak(copy, index))
                .as("index %d is a peak of %s", index, java.util.Arrays.toString(copy)).isTrue();
        assertThat(numbers).as("input unchanged").containsExactly(copy);
    }

    @Test
    void emptyArrayIsRejected() {
        assertThatThrownBy(() -> Solution.findPeak(new int[] {}))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void singleElement() {
        assertThat(Solution.findPeak(new int[] {42})).isEqualTo(0);
    }

    @Test
    void strictlyAscending() {
        assertThat(Solution.findPeak(new int[] {1, 2, 3, 4, 5})).isEqualTo(4);
    }

    @Test
    void strictlyDescending() {
        assertThat(Solution.findPeak(new int[] {5, 4, 3, 2, 1})).isEqualTo(0);
    }

    @Test
    void peakInTheMiddleOfThree() {
        assertThat(Solution.findPeak(new int[] {1, 3, 2})).isEqualTo(1);
    }

    @Test
    void valleyHasPeaksAtBothEnds() {
        assertValidPeak(new int[] {9, 1, 8});
        assertValidPeak(new int[] {5, 1, 2, 3, 4});
    }

    @Test
    void extremeValues() {
        assertValidPeak(new int[] {Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE});
        assertValidPeak(new int[] {Integer.MIN_VALUE, Integer.MIN_VALUE + 1});
        assertValidPeak(new int[] {Integer.MAX_VALUE, Integer.MIN_VALUE});
    }

    @Test
    void zigZagWithManyPeaks() {
        int[] numbers = new int[1001];
        for (int i = 0; i < numbers.length; i++) {
            numbers[i] = i % 2 == 0 ? i : -i;
        }
        assertValidPeak(numbers);
    }

    @Test
    void exhaustiveSmallArraysWithDistinctNeighbours() {
        for (int length = 1; length <= 6; length++) {
            int total = (int) Math.pow(4, length);
            for (int code = 0; code < total; code++) {
                int[] numbers = new int[length];
                int rest = code;
                boolean valid = true;
                for (int i = 0; i < length; i++) {
                    numbers[i] = rest % 4;
                    rest /= 4;
                    if (i > 0 && numbers[i] == numbers[i - 1]) {
                        valid = false;
                    }
                }
                if (valid) {
                    assertValidPeak(numbers);
                }
            }
        }
    }
}
