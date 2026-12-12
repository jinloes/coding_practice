package com.jinloes.behavioral_plugin.web;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.jinloes.behavioral_plugin.catalog.QuestionCatalog;
import com.jinloes.behavioral_plugin.catalog.QuestionCatalog.Question;
import com.jinloes.behavioral_plugin.catalog.TrackCatalog;
import com.jinloes.behavioral_plugin.catalog.TrackCatalog.Track;
import com.jinloes.behavioral_plugin.catalog.TrackRecency;
import com.jinloes.behavioral_plugin.catalog.TrackRecency.Recency;
import com.jinloes.behavioral_plugin.interview.InterviewFeedback;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Serializes behavioral tool-window state for {@code window.behavioralRender}.
 * Interviewer-only {@link Question#signals()} are NEVER serialized into {@code PageState}.
 */
public final class PageState {
    private static final Gson GSON = new GsonBuilder().serializeNulls().create();

    private PageState() {
    }

    public record Theme(boolean dark, String background, String foreground, String secondary,
                        String border, String accent, String fontFamily, int fontSize) {
    }

    public record AttemptInfo(String id, String label, String customLabel) {
        public AttemptInfo {
            id = Objects.requireNonNull(id, "id");
            label = Objects.requireNonNull(label, "label");
            customLabel = Objects.requireNonNullElse(customLabel, "");
        }
    }

    public record Review(InterviewFeedback.Stored stored, boolean stale) {
        public Review {
            Objects.requireNonNull(stored, "stored");
        }
    }

    public record View(
            Map<String, String> verdicts,
            Question selected,
            List<AttemptInfo> attempts,
            String selectedAttempt,
            int hintsRevealed,
            String targetLevel,
            boolean running,
            List<Review> reviews,
            String error) {
        public View {
            verdicts = Map.copyOf(Objects.requireNonNullElse(verdicts, Map.of()));
            attempts = List.copyOf(Objects.requireNonNullElse(attempts, List.of()));
            selectedAttempt = Objects.requireNonNullElse(selectedAttempt, "");
            targetLevel = QuestionCatalog.normalizeLevel(targetLevel);
            reviews = List.copyOf(Objects.requireNonNullElse(reviews, List.of()));
            error = Objects.requireNonNullElse(error, "");
        }
    }

    public static String toJson(View view, Theme theme) {
        JsonObject state = new JsonObject();
        state.add("theme", GSON.toJsonTree(theme));
        state.add("levels", GSON.toJsonTree(QuestionCatalog.LEVELS));
        state.addProperty("targetLevel", view.targetLevel());
        state.add("tracks", tracks());
        JsonArray questions = new JsonArray();
        for (Question q : QuestionCatalog.all()) {
            JsonObject item = new JsonObject();
            item.addProperty("id", q.id());
            item.addProperty("title", q.title());
            item.addProperty("competency", q.competency());
            item.addProperty("level", q.level());
            item.addProperty("summary", q.summary());
            item.add("tracks", GSON.toJsonTree(TrackCatalog.containing(q.id())));
            item.addProperty("reviewed", view.verdicts().containsKey(q.id()));
            item.addProperty("verdict", view.verdicts().getOrDefault(q.id(), ""));
            item.addProperty("selected", view.selected() != null && view.selected().id().equals(q.id()));
            questions.add(item);
        }
        state.add("questions", questions);
        state.add("selected", view.selected() == null ? null : selected(view));
        state.addProperty("running", view.running());
        JsonArray reviews = new JsonArray();
        for (Review r : view.reviews()) {
            reviews.add(review(r));
        }
        state.add("reviews", reviews);
        state.addProperty("error", view.error());
        return GSON.toJson(state);
    }

    private static JsonArray tracks() {
        JsonArray array = new JsonArray();
        for (Track track : TrackCatalog.all()) {
            JsonObject item = new JsonObject();
            item.addProperty("id", track.id());
            item.addProperty("title", track.title());
            item.addProperty("summary", track.summary());
            item.add("questionIds", GSON.toJsonTree(track.questionIds()));
            item.add("recency", TrackRecency.forTrack(track.id()).map(PageState::recency).orElse(null));
            array.add(item);
        }
        return array;
    }

    private static JsonObject recency(Recency recency) {
        JsonObject obj = new JsonObject();
        obj.addProperty("updatedAt", recency.updatedAt());
        obj.addProperty("note", recency.note());
        JsonObject levels = new JsonObject();
        recency.levels().forEach((id, level) -> levels.addProperty(id, level.key()));
        obj.add("levels", levels);
        return obj;
    }

    private static JsonObject selected(View view) {
        Question q = view.selected();
        JsonObject sel = new JsonObject();
        sel.addProperty("id", q.id());
        sel.addProperty("title", q.title());
        sel.addProperty("competency", q.competency());
        sel.addProperty("level", q.level());
        sel.addProperty("prompt", q.prompt());
        int revealed = Math.max(0, Math.min(view.hintsRevealed(), q.hints().size()));
        sel.add("hints", GSON.toJsonTree(q.hints().subList(0, revealed)));
        sel.addProperty("hintCount", q.hints().size());
        sel.add("followUps", GSON.toJsonTree(q.followUps()));
        sel.add("attempts", GSON.toJsonTree(view.attempts()));
        sel.addProperty("selectedAttempt", view.selectedAttempt());
        return sel;
    }

    private static JsonObject review(Review item) {
        InterviewFeedback.Stored stored = item.stored();
        InterviewFeedback fb = stored.feedback();
        JsonObject obj = new JsonObject();
        obj.addProperty("parsed", fb.parsed());
        obj.addProperty("verdict", fb.verdict());
        obj.addProperty("summary", fb.summary());
        obj.add("dimensions", GSON.toJsonTree(fb.dimensions()));
        obj.add("followUpQuestions", GSON.toJsonTree(fb.followUpQuestions()));
        obj.add("missedSignals", GSON.toJsonTree(fb.missedSignals()));
        obj.addProperty("raw", fb.raw());
        obj.addProperty("model", stored.model());
        obj.addProperty("createdAt", stored.createdAt());
        obj.addProperty("level", stored.level());
        obj.addProperty("round", stored.round());
        obj.addProperty("followUpAnswers", stored.followUpAnswers());
        obj.addProperty("stale", item.stale());
        return obj;
    }
}
