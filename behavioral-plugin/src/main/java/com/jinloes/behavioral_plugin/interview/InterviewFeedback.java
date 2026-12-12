package com.jinloes.behavioral_plugin.interview;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.jinloes.behavioral_plugin.catalog.QuestionCatalog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Structured interviewer feedback for a behavioral story review (and optional follow-up Q&A round).
 */
public record InterviewFeedback(
        boolean parsed,
        String verdict,
        String summary,
        List<Dimension> dimensions,
        List<String> followUpQuestions,
        List<String> missedSignals,
        String raw) {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public InterviewFeedback {
        verdict = Objects.requireNonNullElse(verdict, "");
        summary = Objects.requireNonNullElse(summary, "");
        dimensions = List.copyOf(Objects.requireNonNullElse(dimensions, List.of()));
        followUpQuestions = List.copyOf(Objects.requireNonNullElse(followUpQuestions, List.of()));
        missedSignals = List.copyOf(Objects.requireNonNullElse(missedSignals, List.of()));
        raw = Objects.requireNonNullElse(raw, "");
    }

    public record Dimension(String name, int score, List<String> strengths, List<String> gaps) {
        public Dimension {
            name = Objects.requireNonNullElse(name, "");
            score = Math.max(1, Math.min(4, score));
            strengths = List.copyOf(Objects.requireNonNullElse(strengths, List.of()));
            gaps = List.copyOf(Objects.requireNonNullElse(gaps, List.of()));
        }
    }

    public record Stored(
            InterviewFeedback feedback,
            String fingerprint,
            String model,
            String createdAt,
            String level,
            String round,
            String followUpAnswers) {
        public Stored {
            Objects.requireNonNull(feedback, "feedback");
            fingerprint = Objects.requireNonNullElse(fingerprint, "");
            model = Objects.requireNonNullElse(model, "");
            createdAt = Objects.requireNonNullElse(createdAt, "");
            level = QuestionCatalog.normalizeLevel(level);
            round = Objects.requireNonNullElse(round, "initial");
            followUpAnswers = Objects.requireNonNullElse(followUpAnswers, "");
        }

        public String toJson() {
            return GSON.toJson(this);
        }

        public static Stored fromJson(String json) {
            try {
                Stored stored = GSON.fromJson(json, Stored.class);
                if (stored == null || stored.feedback() == null) {
                    throw new IllegalStateException("Malformed stored behavioral feedback");
                }
                return stored;
            } catch (RuntimeException exception) {
                throw new IllegalStateException("Malformed stored behavioral feedback", exception);
            }
        }
    }

    public static InterviewFeedback parse(String rawOutput) {
        String text = rawOutput == null ? "" : rawOutput.trim();
        String jsonCandidate = extractJsonObject(text);
        if (jsonCandidate == null) {
            return unparsed(text);
        }
        try {
            JsonObject obj = JsonParser.parseString(jsonCandidate).getAsJsonObject();
            String verdict = stringField(obj, "verdict");
            if (!QuestionCatalog.VERDICTS.contains(verdict)) {
                return unparsed(text);
            }
            String summary = stringField(obj, "summary");
            List<Dimension> dimensions = parseDimensions(obj.get("dimensions"));
            List<String> followUps = stringList(obj.get("followUpQuestions"));
            List<String> missed = stringList(obj.get("missedSignals"));
            return new InterviewFeedback(true, verdict, summary, dimensions, followUps, missed, text);
        } catch (JsonParseException | IllegalStateException | NumberFormatException exception) {
            return unparsed(text);
        }
    }

    private static InterviewFeedback unparsed(String raw) {
        return new InterviewFeedback(false, "", "", List.of(), List.of(), List.of(), raw);
    }

    private static String extractJsonObject(String text) {
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start < 0 || end <= start) {
            return null;
        }
        return text.substring(start, end + 1);
    }

    private static List<Dimension> parseDimensions(JsonElement element) {
        if (!(element instanceof JsonArray array)) {
            return List.of();
        }
        List<Dimension> result = new ArrayList<>(array.size());
        for (JsonElement item : array) {
            if (item instanceof JsonObject obj) {
                String name = stringField(obj, "name");
                int score = 1;
                if (obj.has("score")) {
                    JsonElement scoreEl = obj.get("score");
                    if (!(scoreEl instanceof JsonPrimitive prim) || !prim.isNumber()) {
                        throw new JsonParseException("Dimension score must be numeric");
                    }
                    score = prim.getAsInt();
                }
                result.add(new Dimension(name, score, stringList(obj.get("strengths")), stringList(obj.get("gaps"))));
            }
        }
        return result;
    }

    private static String stringField(JsonObject obj, String field) {
        JsonElement el = obj.get(field);
        return el != null && el.isJsonPrimitive() ? el.getAsString() : "";
    }

    private static List<String> stringList(JsonElement element) {
        if (!(element instanceof JsonArray array)) {
            return List.of();
        }
        List<String> items = new ArrayList<>(array.size());
        for (JsonElement el : array) {
            if (el.isJsonPrimitive()) {
                items.add(el.getAsString());
            }
        }
        return items;
    }
}
