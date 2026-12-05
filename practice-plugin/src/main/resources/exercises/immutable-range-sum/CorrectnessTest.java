package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrectnessTest {
    @Test
    void singleElementRange() {
        Solution solution = new Solution(new int[]{4, -7, 9});
        assertThat(solution.sumRange(1, 1)).isEqualTo(-7L);
        assertThat(solution.sumRange(0, 0)).isEqualTo(4L);
        assertThat(solution.sumRange(2, 2)).isEqualTo(9L);
    }

    @Test
    void singleElementArray() {
        assertThat(new Solution(new int[]{5}).sumRange(0, 0)).isEqualTo(5L);
    }

    @Test
    void middleRangeExcludesNeighbours() {
        Solution solution = new Solution(new int[]{1, 10, 100, 1000, 10000});
        assertThat(solution.sumRange(1, 3)).isEqualTo(1110L);
    }

    @Test
    void repeatedQueriesGiveSameAnswer() {
        Solution solution = new Solution(new int[]{3, 1, 4, 1, 5});
        assertThat(solution.sumRange(1, 4)).isEqualTo(11L);
        assertThat(solution.sumRange(0, 2)).isEqualTo(8L);
        assertThat(solution.sumRange(1, 4)).isEqualTo(11L);
    }

    @Test
    void sumsBeyondIntRangeDoNotOverflow() {
        Solution solution = new Solution(new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE});
        assertThat(solution.sumRange(0, 2)).isEqualTo(6_442_450_941L);
        assertThat(solution.sumRange(1, 2)).isEqualTo(4_294_967_294L);
    }

    @Test
    void negativeExtremesDoNotOverflow() {
        Solution solution = new Solution(new int[]{Integer.MIN_VALUE, Integer.MIN_VALUE, 1});
        assertThat(solution.sumRange(0, 2)).isEqualTo(-4_294_967_295L);
    }

    @Test
    void laterChangesToSourceArrayAreIgnored() {
        int[] source = {1, 2, 3};
        Solution solution = new Solution(source);
        source[1] = 1000;
        assertThat(solution.sumRange(0, 2)).isEqualTo(6L);
    }

    @Test
    void constructorDoesNotModifyInput() {
        int[] source = {1, 2, 3};
        new Solution(source);
        assertThat(source).isEqualTo(new int[]{1, 2, 3});
    }

    @Test
    void rejectsNullArray() {
        assertThatThrownBy(() -> new Solution(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsInvalidRanges() {
        Solution solution = new Solution(new int[]{1, 2, 3});
        assertThatThrownBy(() -> solution.sumRange(-1, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.sumRange(0, 3)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> solution.sumRange(2, 1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void emptyArrayRejectsEveryQuery() {
        Solution solution = new Solution(new int[]{});
        assertThatThrownBy(() -> solution.sumRange(0, 0)).isInstanceOf(IllegalArgumentException.class);
    }
}
