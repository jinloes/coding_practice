package com.jinloes.behavioral_plugin.catalog;

import com.jinloes.behavioral_plugin.catalog.QuestionCatalog.Question;
import com.jinloes.behavioral_plugin.catalog.TrackCatalog.Track;
import com.jinloes.behavioral_plugin.catalog.TrackRecency.Level;
import com.jinloes.behavioral_plugin.catalog.TrackRecency.Recency;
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

class CatalogTest {
    @Test
    void loadsAllQuestionsTracksAndRecency() {
        assertThat(QuestionCatalog.all()).isNotEmpty();
        assertThat(QuestionCatalog.storyTemplate()).contains("Situation").contains("Reflection");
        for (Question q : QuestionCatalog.all()) {
            assertThat(QuestionCatalog.exists(q.id())).isTrue();
            assertThat(QuestionCatalog.find(q.id())).isEqualTo(q);
            assertThat(q.hints()).hasSize(QuestionCatalog.HINT_COUNT);
            assertThat(q.followUps()).isNotEmpty();
            assertThat(q.signals().size()).isGreaterThanOrEqualTo(QuestionCatalog.MIN_SIGNALS);
            assertThat(TrackCatalog.containing(q.id())).isNotEmpty();
        }
        assertThat(QuestionCatalog.exists("nonexistent")).isFalse();
        assertThat(QuestionCatalog.exists(null)).isFalse();
        assertThatThrownBy(() -> QuestionCatalog.find("nonexistent"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> TrackCatalog.find("nonexistent"))
                .isInstanceOf(IllegalArgumentException.class);

        Track ms = TrackCatalog.find("microsoft-core-values");
        Optional<Recency> recency = TrackRecency.forTrack("microsoft-core-values");
        assertThat(recency).isPresent();
        assertThat(Set.copyOf(ms.questionIds())).containsExactlyInAnyOrderElementsOf(recency.get().levels().keySet());
        assertThat(recency.get().levelOf("course-correct-off-track-project")).isEqualTo(Level.HIGH);
    }

    @Test
    void normalizesLevelsAndRanksVerdicts() {
        assertThat(QuestionCatalog.normalizeLevel("Senior")).isEqualTo("Senior");
        assertThat(QuestionCatalog.normalizeLevel("unknown")).isEqualTo(QuestionCatalog.DEFAULT_LEVEL);
        assertThat(QuestionCatalog.normalizeLevel(null)).isEqualTo(QuestionCatalog.DEFAULT_LEVEL);
        assertThat(QuestionCatalog.verdictRank("Strong hire")).isZero();
        assertThat(QuestionCatalog.verdictRank("No hire")).isEqualTo(4);
        assertThat(QuestionCatalog.verdictRank("invalid")).isEqualTo(QuestionCatalog.VERDICTS.size());
        assertThat(QuestionCatalog.verdictRank(null)).isEqualTo(QuestionCatalog.VERDICTS.size());
    }

    @Test
    void validatesMalformedQuestionAndTrackManifests() {
        assertThatThrownBy(() -> QuestionCatalog.parse("x", "{bad"))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> QuestionCatalog.parse("x", "{\"id\":\"y\"}"))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> QuestionCatalog.parse("x",
                "{\"id\":\"x\",\"title\":\"T\",\"competency\":\"C\",\"level\":\"L\",\"summary\":\"S\",\"prompt\":\"P\",\"hints\":[\"h1\"],\"followUps\":[\"f1\"],\"signals\":[\"s1\",\"s2\",\"s3\",\"s4\",\"s5\"]}"))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> QuestionCatalog.parse("x",
                "{\"id\":\"x\",\"title\":\"T\",\"competency\":\"C\",\"level\":\"L\",\"summary\":\"S\",\"prompt\":\"P\",\"hints\":[\"h1\",\"h2\",\"h3\"],\"followUps\":[],\"signals\":[\"s1\",\"s2\",\"s3\",\"s4\",\"s5\"]}"))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> QuestionCatalog.parse("x",
                "{\"id\":\"x\",\"title\":\"T\",\"competency\":\"C\",\"level\":\"L\",\"summary\":\"S\",\"prompt\":\"P\",\"hints\":[\"h1\",\"h2\",\"h3\"],\"followUps\":[\"f1\"],\"signals\":[\"s1\"]}"))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> QuestionCatalog.parse("x",
                "{\"id\":\"x\",\"title\":\" \",\"competency\":\"C\",\"level\":\"L\",\"summary\":\"S\",\"prompt\":\"P\",\"hints\":[\"h1\",\"h2\",\"h3\"],\"followUps\":[\"f1\"],\"signals\":[\"s1\",\"s2\",\"s3\",\"s4\",\"s5\"]}"))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> QuestionCatalog.parse("x",
                "{\"id\":\"x\",\"title\":\"T\",\"competency\":\"C\",\"level\":\"L\",\"summary\":\"S\",\"prompt\":\"P\",\"hints\":\"bad\",\"followUps\":[\"f1\"],\"signals\":[\"s1\",\"s2\",\"s3\",\"s4\",\"s5\"]}"))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> QuestionCatalog.parse("x",
                "{\"id\":\"x\",\"title\":\"T\",\"competency\":\"C\",\"level\":\"L\",\"summary\":\"S\",\"prompt\":\"P\",\"hints\":[\" \",\"h2\",\"h3\"],\"followUps\":[\"f1\"],\"signals\":[\"s1\",\"s2\",\"s3\",\"s4\",\"s5\"]}"))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> QuestionCatalog.readIndex("/empty", p -> new ByteArrayInputStream("# comment\n\n".getBytes(StandardCharsets.UTF_8))))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> QuestionCatalog.readIndex("/dup", p -> new ByteArrayInputStream("a\na\n".getBytes(StandardCharsets.UTF_8))))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> QuestionCatalog.read("/missing", p -> null))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> TrackCatalog.parse("t", "{\"id\":\"other\"}", id -> true))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> TrackRecency.parse("d", "{\"trackId\":\"x\",\"updatedAt\":\"2026-12-11\",\"note\":\"n\",\"levels\":{}}"))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> TrackRecency.parse("d", "{\"trackId\":\"d\",\"updatedAt\":\"2026-12-11\",\"note\":\"n\",\"levels\":[]}"))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> TrackRecency.parse("d", "{\"trackId\":\"d\",\"updatedAt\":\"2026-12-11\",\"note\":\"n\",\"levels\":{\"a\":1}}"))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> TrackCatalog.parse("t", "{\"id\":\"t\",\"title\":\"T\",\"summary\":\"S\",\"questionIds\":[]}", id -> true))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> TrackCatalog.parse("t", "{\"id\":\"t\",\"title\":\"T\",\"summary\":\"S\",\"questionIds\":[\"a\",\"a\"]}", id -> true))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> TrackCatalog.parse("t", "{\"id\":\"t\",\"title\":\"T\",\"summary\":\"S\",\"questionIds\":[\"missing\"]}", id -> false))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void recencyLocalOverrideAndParsing(@TempDir Path tempDir) throws IOException {
        String json = """
                {"trackId":"demo","updatedAt":"2026-12-11","note":"n","levels":{"q1":"high","q2":"medium","q3":"low"}}
                """;
        Files.writeString(tempDir.resolve("demo.json"), json, StandardCharsets.UTF_8);
        Optional<Recency> local = TrackRecency.load("demo", tempDir, p -> null);
        assertThat(local).isPresent();
        assertThat(local.get().levelOf("q1")).isEqualTo(Level.HIGH);
        assertThat(local.get().levelOf("q2")).isEqualTo(Level.MEDIUM);
        assertThat(local.get().levelOf("q3")).isEqualTo(Level.LOW);
        assertThat(Level.HIGH.key()).isEqualTo("high");
        assertThat(Level.HIGH.label()).isEqualTo("Recent");
        assertThat(TrackRecency.load("demo", null,
                p -> new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)))).isPresent();
        assertThat(TrackRecency.load("missing", tempDir, p -> null)).isEmpty();
        assertThatThrownBy(() -> Level.parse(null)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> Level.parse("bogus")).isInstanceOf(IllegalStateException.class);
        InputStream broken = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("io");
            }
        };
        assertThatThrownBy(() -> TrackRecency.load("demo", null, p -> broken))
                .isInstanceOf(IllegalStateException.class);
    }
}
