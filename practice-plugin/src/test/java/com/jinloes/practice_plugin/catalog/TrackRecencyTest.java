package com.jinloes.practice_plugin.catalog;

import com.jinloes.practice_plugin.catalog.ExerciseCatalog.Exercise;
import com.jinloes.practice_plugin.catalog.GuideCatalog.Guide;
import com.jinloes.practice_plugin.catalog.TrackRecency.Level;
import com.jinloes.practice_plugin.catalog.TrackRecency.Recency;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TrackRecencyTest {
    @Test
    void loadsBundledAtlassianRecencyAndAllKeysBelongToTrack() {
        Optional<Recency> loaded = TrackRecency.load("atlassian", null, TrackRecency.class::getResourceAsStream);
        assertThat(loaded).isPresent();
        Recency recency = loaded.orElseThrow();
        assertThat(recency.trackId()).isEqualTo("atlassian");
        assertThat(recency.updatedAt()).isNotBlank();
        assertThat(recency.note()).isNotBlank();
        assertThat(recency.levelOf("closest-common-org-group")).isEqualTo(Level.HIGH);
        assertThat(recency.levelOf("studio-booking-scheduler")).isEqualTo(Level.HIGH);
        assertThat(recency.levelOf("missing-id")).isNull();

        Guide atlassian = TrackCatalog.find("atlassian");
        Set<String> trackIds = atlassian.exercises().stream().map(Exercise::id).collect(Collectors.toSet());
        assertThat(trackIds).containsAll(recency.levels().keySet());
    }

    @Test
    void returnsEmptyWhenNeitherLocalNorBundledRecencyExists(@TempDir Path tempDir) {
        assertThat(TrackRecency.load("blind-75", tempDir, path -> null)).isEmpty();
        assertThat(TrackRecency.forTrack("blind-75")).isEmpty();
    }

    @Test
    void localOverrideTakesPrecedenceOverBundledResource(@TempDir Path tempDir) throws IOException {
        Files.writeString(tempDir.resolve("atlassian.json"), """
                {
                  "trackId": "atlassian",
                  "updatedAt": "2026-12-03",
                  "note": "Local refresh",
                  "levels": {
                    "closest-common-org-group": "medium",
                    "word-count-report": "low"
                  }
                }
                """, StandardCharsets.UTF_8);

        Recency recency = TrackRecency.load("atlassian", tempDir, TrackRecency.class::getResourceAsStream)
                .orElseThrow();

        assertThat(recency.updatedAt()).isEqualTo("2026-12-03");
        assertThat(recency.note()).isEqualTo("Local refresh");
        assertThat(recency.levelOf("closest-common-org-group")).isEqualTo(Level.MEDIUM);
        assertThat(recency.levelOf("word-count-report")).isEqualTo(Level.LOW);
    }

    @Test
    void wrapsIoErrorsWhenReadingLocalOrBundledRecency(@TempDir Path tempDir) throws IOException {
        Path unreadable = tempDir.resolve("bad.json");
        Files.writeString(unreadable, "{}");
        unreadable.toFile().setReadable(false);
        try {
            if (!Files.isReadable(unreadable)) {
                assertThatThrownBy(() -> TrackRecency.load("bad", tempDir, path -> null))
                        .isInstanceOf(IllegalStateException.class)
                        .hasMessageContaining("Could not read local recency file");
            }
        } finally {
            unreadable.toFile().setReadable(true);
        }

        ExerciseCatalog.ResourceOpener failingOpener = path -> new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("boom");
            }
        };
        assertThatThrownBy(() -> TrackRecency.load("atlassian", null, failingOpener))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Could not read recency resource");
    }

    @Test
    void validatesLevelParsingAndManifestSchema() {
        assertThat(Level.HIGH.key()).isEqualTo("high");
        assertThat(Level.HIGH.label()).isEqualTo("Recent");
        assertThat(Level.MEDIUM.key()).isEqualTo("medium");
        assertThat(Level.MEDIUM.label()).isEqualTo("Moderate");
        assertThat(Level.LOW.key()).isEqualTo("low");
        assertThat(Level.LOW.label()).isEqualTo("Older");
        assertThat(Level.parse(" HIGH ")).isEqualTo(Level.HIGH);
        assertThat(Level.parse("medium")).isEqualTo(Level.MEDIUM);
        assertThat(Level.parse("LOW")).isEqualTo(Level.LOW);

        assertThatThrownBy(() -> Level.parse(null))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> Level.parse("   "))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> Level.parse("urgent"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Unknown recency level");

        assertThatThrownBy(() -> TrackRecency.parse("atlassian", "not-json"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Malformed recency manifest");
        assertThatThrownBy(() -> TrackRecency.parse("atlassian", "[]"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Malformed recency manifest");
        assertThatThrownBy(() -> TrackRecency.parse("atlassian", """
                {"trackId": "stripe", "updatedAt": "2026-12-02", "note": "n", "levels": {}}
                """))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("does not match");
        assertThatThrownBy(() -> TrackRecency.parse("atlassian", """
                {"trackId": "atlassian", "updatedAt": "", "note": "n", "levels": {}}
                """))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("updatedAt");
        assertThatThrownBy(() -> TrackRecency.parse("atlassian", """
                {"trackId": "atlassian", "updatedAt": 123, "note": "n", "levels": {}}
                """))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("updatedAt");
        assertThatThrownBy(() -> TrackRecency.parse("atlassian", """
                {"trackId": "atlassian", "note": "n", "levels": {}}
                """))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("updatedAt");
        assertThatThrownBy(() -> TrackRecency.parse("atlassian", """
                {"trackId": "atlassian", "updatedAt": "2026-12-02", "note": "n", "levels": []}
                """))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("levels object");
        assertThatThrownBy(() -> TrackRecency.parse("atlassian", """
                {"trackId": "atlassian", "updatedAt": "2026-12-02", "note": "n", "levels": {"pair-sum": 1}}
                """))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("non-string level");
        assertThatThrownBy(() -> TrackRecency.parse("atlassian", """
                {"trackId": "atlassian", "updatedAt": "2026-12-02", "note": "n", "levels": {"pair-sum": {}}}
                """))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("non-string level");
        assertThatThrownBy(() -> TrackRecency.parse("atlassian", """
                {"trackId": "atlassian", "updatedAt": "2026-12-02", "note": "n", "levels": {"pair-sum": true}}
                """))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("non-string level");
    }

    @Test
    void loadsFromCustomResourceStream() {
        String json = """
                {"trackId": "demo", "updatedAt": "2026-12-02", "note": "Demo", "levels": {"a": "high"}}
                """;
        Recency recency = TrackRecency.load("demo", null,
                path -> new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8))).orElseThrow();
        assertThat(recency.levelOf("a")).isEqualTo(Level.HIGH);
    }
}
