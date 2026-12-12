package com.jinloes.behavioral_plugin.web;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.jinloes.behavioral_plugin.catalog.QuestionCatalog;
import com.jinloes.behavioral_plugin.catalog.QuestionCatalog.Question;
import com.jinloes.behavioral_plugin.interview.InterviewFeedback;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class WebContractTest {
    private static final PageState.Theme THEME =
            new PageState.Theme(true, "#1e1e1e", "#ffffff", "#aaaaaa", "#333333", "#548af7", "sans-serif", 13);

    @Test
    void pageStateNeverSerializesInterviewerSignals() {
        Question q = QuestionCatalog.find("course-correct-off-track-project");
        InterviewFeedback fb = new InterviewFeedback(true, "Hire", "Good.", List.of(), List.of("Why?"), List.of(), "{}");
        PageState.Review review = new PageState.Review(
                new InterviewFeedback.Stored(fb, "fp", "gpt", "2026-12-11T00:00:00Z", "Principal / Staff+", "initial", ""),
                false);
        PageState.View view = new PageState.View(
                Map.of(q.id(), "Hire"), q,
                List.of(new PageState.AttemptInfo("a1", "Story 1", "")),
                "a1", 2, "Principal / Staff+", false, List.of(review), "");

        String json = PageState.toJson(view, THEME);
        for (String signal : q.signals()) {
            assertThat(json).doesNotContain(signal);
        }
        JsonObject parsed = JsonParser.parseString(json).getAsJsonObject();
        assertThat(parsed.getAsJsonArray("questions")).hasSameSizeAs(QuestionCatalog.all());
        assertThat(parsed.getAsJsonObject("selected").getAsJsonArray("hints")).hasSize(2);
        assertThat(parsed.getAsJsonArray("tracks")).isNotEmpty();
        assertThat(parsed.getAsJsonArray("reviews")).hasSize(1);

        PageState.View emptyView = new PageState.View(null, null, null, null, 0, null, true, null, null);
        JsonObject emptyJson = JsonParser.parseString(PageState.toJson(emptyView, THEME)).getAsJsonObject();
        assertThat(emptyJson.get("selected").isJsonNull()).isTrue();
        assertThat(emptyJson.get("running").getAsBoolean()).isTrue();
    }

    @Test
    void resolvesOnlyOwnOriginSafeWebAssets() {
        assertThat(WebAssets.isOwnOrigin(WebAssets.INDEX_URL)).isTrue();
        assertThat(WebAssets.isOwnOrigin("https://example.com/index.html")).isFalse();
        assertThat(WebAssets.resolve(WebAssets.INDEX_URL))
                .contains(new WebAssets.Asset("/web/index.html", "text/html; charset=utf-8"));
        assertThat(WebAssets.resolve(WebAssets.ORIGIN + "/app.js")).isPresent();
        assertThat(WebAssets.resolve(WebAssets.ORIGIN + "/styles.css")).isPresent();
        assertThat(WebAssets.resolve(WebAssets.ORIGIN + "/../secret.txt")).isEmpty();
        assertThat(WebAssets.resolve("https://evil.com/app.js")).isEmpty();
        assertThat(WebAssets.resolve(WebAssets.ORIGIN + "/unknown.exe")).isEmpty();
        assertThat(WebAssets.resolve(null)).isEmpty();
    }

    @Test
    void parsesAllPageEventsAndIgnoresMalformedPayloads() {
        assertThat(PageEvent.parse("{\"type\":\"selectQuestion\",\"id\":\"q1\"}"))
                .contains(new PageEvent.SelectQuestion("q1"));
        assertThat(PageEvent.parse("{\"type\":\"newAttempt\",\"id\":\"q1\"}"))
                .contains(new PageEvent.NewAttempt("q1"));
        assertThat(PageEvent.parse("{\"type\":\"selectAttempt\",\"id\":\"a1\"}"))
                .contains(new PageEvent.SelectAttempt("a1"));
        assertThat(PageEvent.parse("{\"type\":\"openAttempt\",\"id\":\"a1\"}"))
                .contains(new PageEvent.OpenAttempt("a1"));
        assertThat(PageEvent.parse("{\"type\":\"deleteAttempt\",\"id\":\"a1\"}"))
                .contains(new PageEvent.DeleteAttempt("a1"));
        assertThat(PageEvent.parse("{\"type\":\"renameAttempt\",\"id\":\"a1\",\"label\":\"My Story\"}"))
                .contains(new PageEvent.RenameAttempt("a1", "My Story"));
        assertThat(PageEvent.parse("{\"type\":\"revealHint\",\"id\":\"a1\"}"))
                .contains(new PageEvent.RevealHint("a1"));
        assertThat(PageEvent.parse("{\"type\":\"requestFeedback\",\"id\":\"a1\"}"))
                .contains(new PageEvent.RequestFeedback("a1"));
        assertThat(PageEvent.parse("{\"type\":\"submitFollowUp\",\"id\":\"a1\",\"answers\":\"ans\"}"))
                .contains(new PageEvent.SubmitFollowUp("a1", "ans"));
        assertThat(PageEvent.parse("{\"type\":\"selectLevel\",\"level\":\"Senior\"}"))
                .contains(new PageEvent.SelectLevel("Senior"));
        assertThat(PageEvent.parse("{\"type\":\"cancelFeedback\"}"))
                .contains(new PageEvent.CancelFeedback());
        assertThat(PageEvent.parse("{\"type\":\"openSettings\"}"))
                .contains(new PageEvent.OpenSettings());
        assertThat(PageEvent.parse("{\"type\":\"selectQuestion\",\"id\":\"\"}")).isEmpty();
        assertThat(PageEvent.parse("{\"type\":\"selectQuestion\"}")).isEmpty();
        assertThat(PageEvent.parse("{\"type\":\"unknown\"}")).isEmpty();
        assertThat(PageEvent.parse("not json")).isEmpty();
        assertThat(PageEvent.parse("")).isEmpty();
        assertThat(PageEvent.parse(null)).isEmpty();
    }
}
