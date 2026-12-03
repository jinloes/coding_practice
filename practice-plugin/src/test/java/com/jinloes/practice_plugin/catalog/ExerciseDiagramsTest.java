package com.jinloes.practice_plugin.catalog;

import com.jinloes.practice_plugin.catalog.ExerciseDiagrams.Diagram;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExerciseDiagramsTest {
    @Test
    void loadsBundledDiagramAndExtractsTitle() {
        Optional<Diagram> loaded = ExerciseDiagrams.forExercise("trapped-rainwater");
        assertThat(loaded).isPresent();
        Diagram diagram = loaded.orElseThrow();
        assertThat(diagram.dataUri()).startsWith("data:image/svg+xml;base64,");
        assertThat(diagram.alt()).contains("Trapped Rainwater");
    }

    @Test
    void returnsEmptyWhenExerciseHasNoDiagram() {
        assertThat(ExerciseDiagrams.forExercise("pair-sum")).isEmpty();
        assertThat(ExerciseDiagrams.load("missing", path -> null)).isEmpty();
    }

    @Test
    void fallsBackToDefaultAltWhenSvgHasNoOrBlankTitle() {
        String noTitle = "<svg xmlns=\"http://www.w3.org/2000/svg\"></svg>";
        Diagram d1 = ExerciseDiagrams.load("sample",
                path -> new ByteArrayInputStream(noTitle.getBytes(StandardCharsets.UTF_8))).orElseThrow();
        assertThat(d1.alt()).isEqualTo("Diagram for sample");

        String blankTitle = "<svg><title>   </title></svg>";
        assertThat(ExerciseDiagrams.extractTitle(blankTitle, "sample")).isEqualTo("Diagram for sample");
    }

    @Test
    void wrapsIoErrorsWhenReadingDiagram() {
        ExerciseCatalog.ResourceOpener failing = path -> new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("boom");
            }
        };
        assertThatThrownBy(() -> ExerciseDiagrams.load("broken", failing))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Could not read exercise diagram");
    }
}
