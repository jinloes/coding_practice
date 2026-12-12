package com.jinloes.system_design_plugin.catalog;

import com.jinloes.system_design_plugin.catalog.TrackCatalog.Track;
import com.jinloes.system_design_plugin.catalog.TrackRecency.Level;
import com.jinloes.system_design_plugin.catalog.TrackRecency.Recency;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TrackRecencyTest {
    private static final String VALID_JSON = """
            {
              "trackId": "demo",
              "updatedAt": "2026-12-11",
              "note": "Approximate study signal.",
              "levels": {
                "url-shortener": "high",
                "rate-limiter": "medium",
                "chat-messaging": "low"
              }
            }
            """;

    @Test
    void loadsBundledMicrosoftRecencyAndValidatesTrackMembership() {
        Track microsoft = TrackCatalog.find("microsoft");
        Optional<Recency> loaded = TrackRecency.forTrack("microsoft");

        assertThat(loaded).isPresent();
        Recency recency = loaded.get();
        assertThat(recency.trackId()).isEqualTo("microsoft");
        assertThat(recency.updatedAt()).isNotBlank();
        assertThat(recency.note()).isNotBlank();
        assertThat(recency.levels().keySet()).containsExactlyInAnyOrderElementsOf(microsoft.problemIds());
        assertThat(recency.levelOf("llm-inference-gateway")).isEqualTo(Level.HIGH);
        assertThat(recency.levelOf("url-shortener")).isEqualTo(Level.LOW);
        assertThat(recency.levelOf("non-existent")).isNull();
    }

    @Test
    void everyBundledRecencyFileMatchesItsTrack() {
        for (Track track : TrackCatalog.all()) {
            Optional<Recency> recency = TrackRecency.forTrack(track.id());
            if (recency.isPresent()) {
                assertThat(Set.copyOf(track.problemIds())).containsAll(recency.get().levels().keySet());
            }
        }
    }

    @Test
    void levelMetadataAndParsing() {
        assertThat(Level.HIGH.key()).isEqualTo("high");
        assertThat(Level.HIGH.label()).isEqualTo("Recent");
        assertThat(Level.MEDIUM.key()).isEqualTo("medium");
        assertThat(Level.MEDIUM.label()).isEqualTo("Moderate");
        assertThat(Level.LOW.key()).isEqualTo("low");
        assertThat(Level.LOW.label()).isEqualTo("Older");

        assertThat(Level.parse(" HIGH ")).isEqualTo(Level.HIGH);
        assertThat(Level.parse("Medium")).isEqualTo(Level.MEDIUM);
        assertThat(Level.parse("low")).isEqualTo(Level.LOW);

        assertThatThrownBy(() -> Level.parse(null)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> Level.parse("   ")).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> Level.parse("urgent")).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void localOverrideTakesPrecedenceOverBundledResource(@TempDir Path tempDir) throws IOException {
        Path override = tempDir.resolve("demo.json");
        Files.writeString(override, VALID_JSON, StandardCharsets.UTF_8);

        Optional<Recency> loaded = TrackRecency.load("demo", tempDir, path -> null);
        assertThat(loaded).isPresent();
        assertThat(loaded.get().levelOf("url-shortener")).isEqualTo(Level.HIGH);
        assertThat(loaded.get().levelOf("rate-limiter")).isEqualTo(Level.MEDIUM);
        assertThat(loaded.get().levelOf("chat-messaging")).isEqualTo(Level.LOW);
    }

    @Test
    void fallsBackToResourceAndReturnsEmptyWhenMissing(@TempDir Path tempDir) {
        Optional<Recency> fromResource = TrackRecency.load("demo", tempDir,
                path -> new ByteArrayInputStream(VALID_JSON.getBytes(StandardCharsets.UTF_8)));
        assertThat(fromResource).isPresent();

        Optional<Recency> withNullLocalDir = TrackRecency.load("demo", null,
                path -> new ByteArrayInputStream(VALID_JSON.getBytes(StandardCharsets.UTF_8)));
        assertThat(withNullLocalDir).isPresent();

        Optional<Recency> missing = TrackRecency.load("missing", tempDir, path -> null);
        assertThat(missing).isEmpty();
    }

    @Test
    void wrapsIoErrorsFromLocalFileAndResource(@TempDir Path tempDir) throws IOException {
        Path unreadable = tempDir.resolve("broken.json");
        Files.writeString(unreadable, VALID_JSON, StandardCharsets.UTF_8);
        assertThat(unreadable.toFile().setReadable(false)).isTrue();
        try {
            assertThatThrownBy(() -> TrackRecency.load("broken", tempDir, path -> null))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Could not read local recency file");
        } finally {
            unreadable.toFile().setReadable(true);
        }

        InputStream failing = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("disk error");
            }
        };
        assertThatThrownBy(() -> TrackRecency.load("demo", null, path -> failing))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Could not read recency resource");
    }

    @Test
    void rejectsMalformedOrInvalidManifests() {
        assertThatThrownBy(() -> TrackRecency.parse("demo", "{bad json"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Malformed recency manifest");
        assertThatThrownBy(() -> TrackRecency.parse("demo", "[]"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Malformed recency manifest");
        assertThatThrownBy(() -> TrackRecency.parse("demo", """
                {"trackId": "other", "updatedAt": "2026-12-11", "note": "n", "levels": {}}
                """))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("does not match");
        assertThatThrownBy(() -> TrackRecency.parse("demo", """
                {"trackId": "demo", "updatedAt": " ", "note": "n", "levels": {}}
                """))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("updatedAt");
        assertThatThrownBy(() -> TrackRecency.parse("demo", """
                {"trackId": "demo", "updatedAt": 123, "note": "n", "levels": {}}
                """))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("updatedAt");
        assertThatThrownBy(() -> TrackRecency.parse("demo", """
                {"trackId": "demo", "note": "n", "levels": {}}
                """))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("updatedAt");
        assertThatThrownBy(() -> TrackRecency.parse("demo", """
                {"trackId": "demo", "updatedAt": "2026-12-11", "note": "n", "levels": []}
                """))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("levels object");
        assertThatThrownBy(() -> TrackRecency.parse("demo", """
                {"trackId": "demo", "updatedAt": "2026-12-11", "note": "n", "levels": {"a": 1}}
                """))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("non-string level");
        assertThatThrownBy(() -> TrackRecency.parse("demo", """
                {"trackId": "demo", "updatedAt": "2026-12-11", "note": "n", "levels": {"a": {}}}
                """))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("non-string level");
    }
}
