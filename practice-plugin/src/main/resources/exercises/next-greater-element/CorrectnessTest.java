package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void handlesEmptyAndSingleElementArrays() {
        Solution solution = new Solution();
        assertThat(solution.nextGreater(new int[0])).isEmpty();
        assertThat(solution.nextGreater(new int[]{7})).containsExactly(-1);
    }

    @Test
    void skipsDuplicatesAndResolvesToLaterStrictlyGreater() {
        assertThat(new Solution().nextGreater(new int[]{5, 5, 5, 6}))
                .containsExactly(6, 6, 6, -1);
    }

    @Test
    void handlesExtremeIntBoundsIncludingMinusOneAsLegitimateValue() {
        int[] input = {Integer.MIN_VALUE, -1, Integer.MAX_VALUE};
        assertThat(new Solution().nextGreater(input))
                .containsExactly(-1, Integer.MAX_VALUE, -1);
    }

    @Test
    void returnsFreshArrayAndDoesNotMutateInput() {
        int[] input = {2, 1, 2, 4, 3};
        int[] result = new Solution().nextGreater(input);
        assertThat(result).containsExactly(4, 2, 4, -1, -1);
        assertThat(result).isNotSameAs(input);
        assertThat(input).containsExactly(2, 1, 2, 4, 3);
    }

    @Test
    void rejectsNullInput() {
        assertThatThrownBy(() -> new Solution().nextGreater(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
