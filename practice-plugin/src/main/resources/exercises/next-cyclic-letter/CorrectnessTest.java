package com.jinloes.practice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CorrectnessTest {
    @Test
    void singleLetterAlwaysWraps() {
        assertThat(Solution.nextLetter(new char[] {'m'}, 'a')).isEqualTo('m');
        assertThat(Solution.nextLetter(new char[] {'m'}, 'm')).isEqualTo('m');
        assertThat(Solution.nextLetter(new char[] {'m'}, 'z')).isEqualTo('m');
    }

    @Test
    void duplicatesOfTargetAreAllSkipped() {
        assertThat(Solution.nextLetter(new char[] {'a', 'b', 'b', 'b', 'b', 'd'}, 'b')).isEqualTo('d');
    }

    @Test
    void allLettersIdentical() {
        assertThat(Solution.nextLetter(new char[] {'k', 'k', 'k', 'k'}, 'k')).isEqualTo('k');
        assertThat(Solution.nextLetter(new char[] {'k', 'k', 'k', 'k'}, 'j')).isEqualTo('k');
    }

    @Test
    void targetBetweenLetters() {
        assertThat(Solution.nextLetter(new char[] {'c', 'f', 'j'}, 'd')).isEqualTo('f');
        assertThat(Solution.nextLetter(new char[] {'c', 'f', 'j'}, 'g')).isEqualTo('j');
    }

    @Test
    void targetAboveAllWraps() {
        assertThat(Solution.nextLetter(new char[] {'c', 'f', 'j'}, 'z')).isEqualTo('c');
    }

    @Test
    void alphabetBoundaries() {
        assertThat(Solution.nextLetter(new char[] {'a', 'z'}, 'a')).isEqualTo('z');
        assertThat(Solution.nextLetter(new char[] {'a', 'z'}, 'z')).isEqualTo('a');
    }

    @Test
    void exhaustiveAgainstLinearScan() {
        char[] letters = {'b', 'b', 'd', 'g', 'g', 'g', 'k', 'p', 'p', 't', 'y'};
        for (char target = 'a'; target <= 'z'; target++) {
            char expected = letters[0];
            for (char c : letters) {
                if (c > target) {
                    expected = c;
                    break;
                }
            }
            assertThat(Solution.nextLetter(letters, target)).as("target=%s", target).isEqualTo(expected);
        }
    }

    @Test
    void largeInput() {
        char[] letters = new char[100_000];
        for (int i = 0; i < letters.length; i++) {
            letters[i] = (char) ('a' + (i * 26L / letters.length));
        }
        assertThat(Solution.nextLetter(letters, 'm')).isEqualTo('n');
        assertThat(Solution.nextLetter(letters, 'z')).isEqualTo('a');
    }

    @Test
    void doesNotModifyInput() {
        char[] letters = {'c', 'f', 'j'};
        Solution.nextLetter(letters, 'f');
        assertThat(letters).containsExactly('c', 'f', 'j');
    }
}
