package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExamplesTest {
    @Test
    void frequentLetterFirst() {
        assertThat(Solution.sortByFrequency("tree"))
                .as("sortByFrequency(\"tree\")").isEqualTo("eert");
    }

    @Test
    void equalCountsOrderedByCharacter() {
        assertThat(Solution.sortByFrequency("cccaaa"))
                .as("sortByFrequency(\"cccaaa\")").isEqualTo("aaaccc");
    }

    @Test
    void uppercaseSortsBeforeLowercase() {
        assertThat(Solution.sortByFrequency("Aabb"))
                .as("sortByFrequency(\"Aabb\")").isEqualTo("bbAa");
    }
}
