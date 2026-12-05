package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void wholeRowUsesTwoTypes() {
        assertThat(Solution.longestTwoTypes(new int[]{1, 2, 1}))
                .as("longestTwoTypes([1, 2, 1])").isEqualTo(3);
    }

    @Test
    void dropsTheFirstTypeWhenAThirdAppears() {
        assertThat(Solution.longestTwoTypes(new int[]{0, 1, 2, 2}))
                .as("longestTwoTypes([0, 1, 2, 2])").isEqualTo(3);
    }

    @Test
    void picksTheLongerStretch() {
        assertThat(Solution.longestTwoTypes(new int[]{1, 2, 3, 2, 2}))
                .as("longestTwoTypes([1, 2, 3, 2, 2])").isEqualTo(4);
    }
}
