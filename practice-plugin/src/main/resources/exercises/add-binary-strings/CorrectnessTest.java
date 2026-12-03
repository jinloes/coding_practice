package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void handlesVeryLongCarryChainBeyondLongRange() {
        String ones = "1".repeat(80);
        assertThat(Solution.addBinary(ones, "1")).isEqualTo("1" + "0".repeat(80));
    }

    @Test
    void handlesDifferentLengths() {
        assertThat(Solution.addBinary("1", "1110")).isEqualTo("1111");
        assertThat(Solution.addBinary("100000", "0")).isEqualTo("100000");
    }
}
