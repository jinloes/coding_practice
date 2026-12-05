package com.jinloes.practice;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void findsGapsBetweenMergedBusyBlocks() {
        assertThat(show(Solution.commonFreeTime(List.of(p(1, 3, 6, 7), p(2, 4), p(2, 5, 9, 12))))).isEqualTo("[[5, 6], [7, 9]]");
    }
    @Test
    void touchingIntervalsLeaveNoGap() {
        assertThat(show(Solution.commonFreeTime(List.of(p(1, 2), p(2, 3))))).isEqualTo("[]");
    }
    @Test
    void onePersonHasNoInnerGapHere() {
        assertThat(show(Solution.commonFreeTime(List.of(p(4, 5))))).isEqualTo("[]");
    }

    private static List<int[]> p(int... flat) {
        List<int[]> out = new ArrayList<>();
        for (int i = 0; i < flat.length; i += 2) out.add(new int[] {flat[i], flat[i + 1]});
        return out;
    }

    private static String show(List<int[]> intervals) {
        return Arrays.deepToString(intervals.toArray());
    }
}
