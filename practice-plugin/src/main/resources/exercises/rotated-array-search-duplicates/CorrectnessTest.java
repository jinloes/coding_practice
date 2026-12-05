package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void emptyArray() {
        assertThat(Solution.contains(new int[] {}, 1)).isFalse();
    }

    @Test
    void singleElement() {
        assertThat(Solution.contains(new int[] {4}, 4)).isTrue();
        assertThat(Solution.contains(new int[] {4}, 5)).isFalse();
    }

    @Test
    void notRotated() {
        int[] numbers = {1, 2, 3, 4, 5};
        for (int target = 0; target <= 6; target++) {
            assertThat(Solution.contains(numbers, target)).isEqualTo(target >= 1 && target <= 5);
        }
    }

    @Test
    void allEqualValues() {
        assertThat(Solution.contains(new int[] {2, 2, 2, 2, 2}, 2)).isTrue();
        assertThat(Solution.contains(new int[] {2, 2, 2, 2, 2}, 3)).isFalse();
    }

    @Test
    void pivotHiddenByEqualEnds() {
        assertThat(Solution.contains(new int[] {1, 1, 1, 0, 1}, 0)).isTrue();
        assertThat(Solution.contains(new int[] {1, 0, 1, 1, 1}, 0)).isTrue();
        assertThat(Solution.contains(new int[] {1, 1, 0, 1, 1, 1}, 0)).isTrue();
        assertThat(Solution.contains(new int[] {1, 1, 1, 0, 1}, 2)).isFalse();
    }

    @Test
    void targetAtEitherEnd() {
        int[] numbers = {4, 5, 6, 1, 2, 3};
        assertThat(Solution.contains(numbers, 4)).isTrue();
        assertThat(Solution.contains(numbers, 3)).isTrue();
    }

    @Test
    void targetOutsideRange() {
        int[] numbers = {4, 5, 6, 1, 2, 3};
        assertThat(Solution.contains(numbers, 0)).isFalse();
        assertThat(Solution.contains(numbers, 7)).isFalse();
    }

    @Test
    void extremeValues() {
        int[] numbers = {5, Integer.MAX_VALUE, Integer.MIN_VALUE, 0, 3};
        assertThat(Solution.contains(numbers, Integer.MIN_VALUE)).isTrue();
        assertThat(Solution.contains(numbers, Integer.MAX_VALUE)).isTrue();
        assertThat(Solution.contains(numbers, 4)).isFalse();
    }

    @Test
    void matchesBruteForceOverAllRotations() {
        int[][] bases = {
                {0, 0, 1, 1, 2, 2, 3},
                {1, 1, 1, 2, 2, 3, 3, 3},
                {0, 1, 1, 1, 1, 1, 2},
                {2, 2, 2, 3, 3},
                {0, 1, 2, 3, 4, 5}
        };
        for (int[] base : bases) {
            for (int shift = 0; shift < base.length; shift++) {
                int[] rotated = new int[base.length];
                for (int i = 0; i < base.length; i++) {
                    rotated[i] = base[(i + shift) % base.length];
                }
                for (int target = -1; target <= 5; target++) {
                    boolean expected = false;
                    for (int value : base) {
                        expected |= value == target;
                    }
                    assertThat(Solution.contains(rotated, target))
                            .as("rotated=%s target=%d", java.util.Arrays.toString(rotated), target)
                            .isEqualTo(expected);
                }
            }
        }
    }

    @Test
    void doesNotModifyInput() {
        int[] numbers = {2, 5, 6, 0, 0, 1, 2};
        Solution.contains(numbers, 0);
        assertThat(numbers).containsExactly(2, 5, 6, 0, 0, 1, 2);
    }
}
