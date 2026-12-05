package com.jinloes.practice;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void chainOfTouchingIntervalsIsOneBlock() {
        assertThat(show(Solution.commonFreeTime(List.of(p(1, 2, 4, 5), p(2, 4))))).isEqualTo("[]");
    }
    @Test
    void nestedIntervalDoesNotShortenBlock() {
        assertThat(show(Solution.commonFreeTime(List.of(p(1, 10, 12, 13), p(2, 3, 4, 5))))).isEqualTo("[[10, 12]]");
    }
    @Test
    void outerEdgesAreNotReported() {
        assertThat(show(Solution.commonFreeTime(List.of(p(10, 12), p(20, 22))))).isEqualTo("[[12, 20]]");
    }
    @Test
    void emptyPersonListsAreIgnored() {
        assertThat(show(Solution.commonFreeTime(List.of(p(), p(1, 2, 5, 6))))).isEqualTo("[[2, 5]]");
        assertThat(show(Solution.commonFreeTime(List.of(p(), p())))).isEqualTo("[]");
        assertThat(show(Solution.commonFreeTime(List.of()))).isEqualTo("[]");
    }
    @Test
    void resultsSortedByStartRegardlessOfPersonOrder() {
        assertThat(show(Solution.commonFreeTime(List.of(p(30, 40, 60, 70), p(0, 10, 45, 50))))).isEqualTo("[[10, 30], [40, 45], [50, 60]]");
    }
    @Test
    void overlapsAcrossPeopleMergeTransitively() {
        assertThat(show(Solution.commonFreeTime(List.of(p(1, 4), p(3, 6), p(5, 8), p(10, 11))))).isEqualTo("[[8, 10]]");
    }
    @Test
    void supportsNegativeAndLargeTimes() {
        assertThat(show(Solution.commonFreeTime(List.of(p(-5, -1, 2000000000, 2100000000), p(0, 1))))).isEqualTo("[[-1, 0], [1, 2000000000]]");
    }
    @Test
    void doesNotMutateInputs() {
        List<List<int[]>> input = List.of(p(1, 3, 6, 7), p(2, 4), p(2, 5, 9, 12));
        Solution.commonFreeTime(input);
        assertThat(show(input.get(0))).isEqualTo("[[1, 3], [6, 7]]");
        assertThat(show(input.get(1))).isEqualTo("[[2, 4]]");
        assertThat(show(input.get(2))).isEqualTo("[[2, 5], [9, 12]]");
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
