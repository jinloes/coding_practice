package com.jinloes.practice;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public final class ExampleRunner {
    private static final String USAGE =
            "Input: n <size> followed by comma-separated 'row col player' moves, for example: n 3, 0 0 1, 0 2 2, 2 2 1, 1 1 2, 2 0 1, 1 0 2, 2 1 1";

    private ExampleRunner() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runInput(String.join(" ", args));
            return;
        }
        Solution g1 = new Solution(3);
        assertThat(g1.move(0, 0, 1)).isEqualTo(0);
        assertThat(g1.move(0, 2, 2)).isEqualTo(0);
        assertThat(g1.move(2, 2, 1)).isEqualTo(0);
        assertThat(g1.move(1, 1, 2)).isEqualTo(0);
        assertThat(g1.move(2, 0, 1)).isEqualTo(0);
        assertThat(g1.move(1, 0, 2)).isEqualTo(0);
        assertThat(g1.move(2, 1, 1)).isEqualTo(1);

        Solution g2 = new Solution(2);
        assertThat(g2.move(0, 1, 2)).isEqualTo(0);
        assertThat(g2.move(0, 0, 1)).isEqualTo(0);
        assertThat(g2.move(1, 0, 2)).isEqualTo(2);

        Solution g3 = new Solution(1);
        assertThat(g3.move(0, 0, 1)).isEqualTo(1);

        System.out.println("Examples passed: 3");
    }

    private static void runInput(String input) {
        try {
            String[] parts = input.split(",");
            if (parts.length < 2) {
                throw new IllegalArgumentException("Expected n and at least one move");
            }
            String[] header = parts[0].trim().split("\\s+");
            if (header.length != 2 || !"n".equals(header[0])) {
                throw new IllegalArgumentException("Expected 'n <size>'");
            }
            int n = Integer.parseInt(header[1]);
            Solution game = new Solution(n);
            List<String> outputs = new ArrayList<>();
            for (int i = 1; i < parts.length; i++) {
                String[] tokens = parts[i].trim().split("\\s+");
                if (tokens.length != 3) {
                    throw new IllegalArgumentException("Expected 'row col player'");
                }
                int row = Integer.parseInt(tokens[0]);
                int col = Integer.parseInt(tokens[1]);
                int player = Integer.parseInt(tokens[2]);
                outputs.add(Integer.toString(game.move(row, col, player)));
            }
            System.out.println(String.join(", ", outputs));
        } catch (RuntimeException exception) {
            System.out.println(USAGE);
        }
    }
}
