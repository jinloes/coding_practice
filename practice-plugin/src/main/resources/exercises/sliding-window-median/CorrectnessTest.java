package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    private static double[] oracle(int[] numbers, int k) {
        double[] out = new double[numbers.length - k + 1];
        for (int i = 0; i < out.length; i++) {
            int[] window = Arrays.copyOfRange(numbers, i, i + k);
            Arrays.sort(window);
            out[i] = k % 2 == 1 ? window[k / 2] : ((long) window[k / 2 - 1] + window[k / 2]) / 2.0;
        }
        return out;
    }

    @Test
    void windowCoveringWholeArray() {
        assertThat(new Solution().medianSlidingWindow(new int[]{5, 1, 3}, 3)).containsExactly(3.0);
    }

    @Test
    void evenWindowsAverageHalves() {
        assertThat(new Solution().medianSlidingWindow(new int[]{1, 2, 3, 4}, 2)).containsExactly(1.5, 2.5, 3.5);
    }

    @Test
    void maxValuePairDoesNotOverflow() {
        assertThat(new Solution().medianSlidingWindow(new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE - 2}, 2))
                .containsExactly(2147483646.0);
    }

    @Test
    void minValuePairDoesNotOverflow() {
        assertThat(new Solution().medianSlidingWindow(new int[]{Integer.MIN_VALUE, Integer.MIN_VALUE, 0}, 2))
                .containsExactly(-2147483648.0, -1073741824.0);
    }

    @Test
    void duplicatesAreTrackedSeparately() {
        assertThat(new Solution().medianSlidingWindow(new int[]{2, 2, 2, 9, 2, 2}, 3))
                .containsExactly(2.0, 2.0, 2.0, 2.0);
    }

    @Test
    void descendingAndAscendingInputs() {
        int[] up = {1, 2, 3, 4, 5, 6, 7};
        int[] down = {7, 6, 5, 4, 3, 2, 1};
        assertThat(new Solution().medianSlidingWindow(up, 4)).containsExactly(oracle(up, 4));
        assertThat(new Solution().medianSlidingWindow(down, 4)).containsExactly(oracle(down, 4));
    }

    @Test
    void invalidArgumentsAreRejected() {
        Solution solution = new Solution();
        assertThatThrownBy(() -> solution.medianSlidingWindow(new int[]{1, 2}, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.medianSlidingWindow(new int[]{1, 2}, 3)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.medianSlidingWindow(null, 1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void matchesBruteForceOnRandomInputs() {
        Random random = new Random(11);
        for (int round = 0; round < 200; round++) {
            int n = 1 + random.nextInt(30);
            int[] numbers = new int[n];
            for (int i = 0; i < n; i++) {
                numbers[i] = round % 2 == 0 ? random.nextInt(7) - 3 : random.nextInt();
            }
            int k = 1 + random.nextInt(n);
            assertThat(new Solution().medianSlidingWindow(numbers, k)).containsExactly(oracle(numbers, k));
        }
    }

    @Test
    void largeInputFinishesQuickly() {
        Random random = new Random(5);
        int[] numbers = new int[20000];
        for (int i = 0; i < numbers.length; i++) {
            numbers[i] = random.nextInt(1000);
        }
        double[] result = new Solution().medianSlidingWindow(numbers, 500);
        assertThat(result).hasSize(19501);
        int[] window = Arrays.copyOfRange(numbers, 19000, 19500);
        Arrays.sort(window);
        assertThat(result[19000]).isEqualTo(((long) window[249] + window[250]) / 2.0);
    }
}
