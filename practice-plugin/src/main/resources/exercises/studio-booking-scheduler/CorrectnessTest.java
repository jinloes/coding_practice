package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void emptyBookingsReturnsEmptyArray() {
        assertThat(Solution.assignStudios(new int[0][], 5, 2, 10)).isEmpty();
    }

    @Test
    void singleBookingUsesStudioZero() {
        assertThat(Solution.assignStudios(new int[][] {{10, 20}}, 3, 1, 5))
                .containsExactly(0);
    }

    @Test
    void zeroResetGapReusesImmediatelyOnTouchingEndpoint() {
        int[][] bookings = {{0, 5}, {5, 10}, {10, 15}};
        assertThat(Solution.assignStudios(bookings, 0, 0, 0))
                .containsExactly(0, 0, 0);
    }

    @Test
    void picksLowestIdWhenHigherIdBecameFreeEarlier() {
        int[][] bookings = {{0, 10}, {0, 2}, {15, 20}};
        // [0,2] -> studio 0 (ready at 2), [0,10] -> studio 1 (ready at 10)
        // Wait: test reverse where studio 0 finishes later than studio 1, then both are free at 20.
        int[][] reverse = {{0, 10}, {1, 3}, {12, 15}};
        // [0,10] -> studio 0 (ready at 10); [1,3] -> studio 1 (ready at 3);
        // at t=12 both 0 and 1 are free, so studio 0 must be chosen over studio 1.
        assertThat(Solution.assignStudios(reverse, 0, 0, 0))
                .containsExactly(0, 1, 0);
        assertThat(Solution.assignStudios(bookings, 0, 0, 0))
                .containsExactly(1, 0, 0);
    }

    @Test
    void maintenanceEveryOneAppliesAfterEveryBooking() {
        int[][] bookings = {{0, 2}, {4, 6}, {5, 7}, {10, 12}};
        // resetGap=1, maintenanceEvery=1, maintenanceTime=2 => total gap = 3
        // [0,2] -> 0 (ready 5)
        // [4,6] -> 1 (ready 9)
        // [5,7] -> 0 (ready 10)
        // [10,12] -> both 0 (10) and 1 (9) free -> 0
        assertThat(Solution.assignStudios(bookings, 1, 1, 2))
                .containsExactly(0, 1, 0, 0);
    }

    @Test
    void repeatedMaintenanceCyclesOnSameStudio() {
        int[][] bookings = {{0, 1}, {1, 2}, {5, 6}, {6, 7}, {9, 10}, {10, 11}};
        // resetGap=0, maintenanceEvery=2, maintenanceTime=3
        // [0,1] -> 0 (count 1, ready 1)
        // [1,2] -> 0 (count 2, ready 5)
        // [5,6] -> 0 (count 3, ready 6)
        // [6,7] -> 0 (count 4, ready 10)
        // [9,10] -> 1 (count 1, ready 10)
        // [10,11] -> both 0 (10) and 1 (10) free -> 0
        assertThat(Solution.assignStudios(bookings, 0, 2, 3))
                .containsExactly(0, 0, 0, 0, 1, 0);
    }

    @Test
    void identicalIntervalsBreakTiesByOriginalIndex() {
        int[][] bookings = {{5, 10}, {5, 10}, {5, 10}};
        assertThat(Solution.assignStudios(bookings, 0, 0, 0))
                .containsExactly(0, 1, 2);
    }

    @Test
    void largeTimestampsDoNotOverflowReadinessTime() {
        int max = Integer.MAX_VALUE;
        int[][] bookings = {{max - 10, max - 5}, {max - 3, max}};
        // [max-10, max-5] with resetGap=10 => readyAt = max + 5 (overflows int if 32-bit!)
        // If 32-bit overflowed to negative, studio 0 would be wrongly reused for [max-3, max].
        assertThat(Solution.assignStudios(bookings, 10, 1, 10))
                .containsExactly(0, 1);
    }

    @Test
    void doesNotMutateInputArray() {
        int[][] bookings = {{5, 8}, {1, 4}, {2, 6}};
        int[][] snapshot = {{5, 8}, {1, 4}, {2, 6}};
        Solution.assignStudios(bookings, 1, 2, 3);
        assertThat(bookings).isDeepEqualTo(snapshot);
    }
}
