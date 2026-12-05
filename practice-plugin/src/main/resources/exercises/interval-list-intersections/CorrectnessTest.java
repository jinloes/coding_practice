package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void bothEmpty() {
        assertThat(Solution.intersect(new int[][] {}, new int[][] {})).isDeepEqualTo(new int[][] {});
    }

    @Test
    void emptySecondList() {
        assertThat(Solution.intersect(new int[][] {{1, 2}}, new int[][] {})).isDeepEqualTo(new int[][] {});
    }

    @Test
    void noOverlapAtAll() {
        assertThat(Solution.intersect(new int[][] {{1, 2}, {5, 6}}, new int[][] {{3, 4}, {7, 8}}))
                .isDeepEqualTo(new int[][] {});
    }

    @Test
    void touchingEndpointsGiveSinglePoint() {
        assertThat(Solution.intersect(new int[][] {{1, 3}}, new int[][] {{3, 5}}))
                .isDeepEqualTo(new int[][] {{3, 3}});
        assertThat(Solution.intersect(new int[][] {{3, 5}}, new int[][] {{1, 3}}))
                .isDeepEqualTo(new int[][] {{3, 3}});
    }

    @Test
    void identicalLists() {
        int[][] list = {{0, 1}, {4, 9}, {12, 12}};
        assertThat(Solution.intersect(list, list)).isDeepEqualTo(new int[][] {{0, 1}, {4, 9}, {12, 12}});
    }

    @Test
    void containment() {
        assertThat(Solution.intersect(new int[][] {{0, 100}}, new int[][] {{10, 20}, {30, 40}}))
                .isDeepEqualTo(new int[][] {{10, 20}, {30, 40}});
        assertThat(Solution.intersect(new int[][] {{10, 20}, {30, 40}}, new int[][] {{0, 100}}))
                .isDeepEqualTo(new int[][] {{10, 20}, {30, 40}});
    }

    @Test
    void pointIntervals() {
        assertThat(Solution.intersect(new int[][] {{5, 5}, {7, 7}}, new int[][] {{5, 5}, {6, 8}}))
                .isDeepEqualTo(new int[][] {{5, 5}, {7, 7}});
    }

    @Test
    void oneIntervalOverlapsTwoOfTheOtherList() {
        assertThat(Solution.intersect(new int[][] {{1, 5}, {8, 12}}, new int[][] {{4, 9}}))
                .isDeepEqualTo(new int[][] {{4, 5}, {8, 9}});
    }

    @Test
    void extremeValues() {
        assertThat(Solution.intersect(
                new int[][] {{Integer.MIN_VALUE, 0}, {5, Integer.MAX_VALUE}},
                new int[][] {{Integer.MIN_VALUE, Integer.MAX_VALUE}}))
                .isDeepEqualTo(new int[][] {{Integer.MIN_VALUE, 0}, {5, Integer.MAX_VALUE}});
        assertThat(Solution.intersect(
                new int[][] {{Integer.MAX_VALUE, Integer.MAX_VALUE}},
                new int[][] {{Integer.MIN_VALUE, Integer.MAX_VALUE}}))
                .isDeepEqualTo(new int[][] {{Integer.MAX_VALUE, Integer.MAX_VALUE}});
    }

    @Test
    void negativeValues() {
        assertThat(Solution.intersect(new int[][] {{-10, -4}, {-2, 3}}, new int[][] {{-6, -3}, {0, 1}}))
                .isDeepEqualTo(new int[][] {{-6, -4}, {0, 1}});
    }

    @Test
    void matchesBruteForceOnRandomLists() {
        java.util.Random random = new java.util.Random(7);
        for (int round = 0; round < 300; round++) {
            int[][] first = randomList(random);
            int[][] second = randomList(random);
            assertThat(Solution.intersect(first, second))
                    .as("round %d", round).isDeepEqualTo(bruteForce(first, second));
        }
    }

    @Test
    void resultIsFreshAndInputsUntouched() {
        int[][] first = {{1, 4}, {6, 9}};
        int[][] second = {{2, 7}};
        int[][] result = Solution.intersect(first, second);
        result[0][0] = 99;
        result[1][1] = -99;
        assertThat(first).isDeepEqualTo(new int[][] {{1, 4}, {6, 9}});
        assertThat(second).isDeepEqualTo(new int[][] {{2, 7}});
    }

    private static int[][] randomList(java.util.Random random) {
        int count = random.nextInt(6);
        int[][] list = new int[count][];
        int cursor = random.nextInt(4);
        for (int i = 0; i < count; i++) {
            int start = cursor;
            int end = start + random.nextInt(5);
            list[i] = new int[] {start, end};
            cursor = end + 1 + random.nextInt(4);
        }
        return list;
    }

    private static int[][] bruteForce(int[][] first, int[][] second) {
        java.util.List<int[]> out = new java.util.ArrayList<>();
        for (int[] a : first) {
            for (int[] b : second) {
                int lo = Math.max(a[0], b[0]);
                int hi = Math.min(a[1], b[1]);
                if (lo <= hi) {
                    out.add(new int[] {lo, hi});
                }
            }
        }
        out.sort((x, y) -> Integer.compare(x[0], y[0]));
        return out.toArray(new int[0][]);
    }
}
