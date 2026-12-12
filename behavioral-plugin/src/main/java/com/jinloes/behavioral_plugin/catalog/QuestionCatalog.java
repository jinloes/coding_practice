package com.jinloes.behavioral_plugin.catalog;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Bundled behavioral interview questions, target levels, rubric dimensions, and STAR+R template.
 */
public final class QuestionCatalog {
    public static final int HINT_COUNT = 3;
    public static final int MIN_SIGNALS = 5;
    public static final String DEFAULT_LEVEL = "Principal / Staff+";

    public static final List<String> LEVELS = List.of("Mid-Level", "Senior", "Principal / Staff+");

    public static final List<String> DIMENSIONS = List.of(
            "STAR structure & clarity",
            "Personal ownership & scope",
            "Decision quality & trade-offs",
            "Collaboration & influence",
            "Customer & business impact",
            "Reflection & growth mindset");

    public static final List<String> VERDICTS = List.of(
            "Strong hire",
            "Hire",
            "Lean hire",
            "Lean no hire",
            "No hire");

    private static final List<Question> QUESTIONS = load(QuestionCatalog.class::getResourceAsStream);
    private static final Map<String, Question> BY_ID = QUESTIONS.stream()
            .collect(Collectors.toUnmodifiableMap(Question::id, q -> q));
    private static final String STORY_TEMPLATE = read("/story-template.md", QuestionCatalog.class::getResourceAsStream);

    private QuestionCatalog() {
    }

    public record Question(
            String id,
            String title,
            String competency,
            String level,
            String summary,
            String prompt,
            List<String> hints,
            List<String> followUps,
            List<String> signals) {
        public Question {
            id = Objects.requireNonNull(id, "id");
            title = Objects.requireNonNull(title, "title");
            competency = Objects.requireNonNull(competency, "competency");
            level = Objects.requireNonNull(level, "level");
            summary = Objects.requireNonNull(summary, "summary");
            prompt = Objects.requireNonNull(prompt, "prompt");
            hints = List.copyOf(hints);
            followUps = List.copyOf(followUps);
            signals = List.copyOf(signals);
        }
    }

    public static List<Question> all() {
        return QUESTIONS;
    }

    public static boolean exists(String id) {
        return id != null && BY_ID.containsKey(id);
    }

    public static Question find(String id) {
        Question question = BY_ID.get(id);
        if (question == null) {
            throw new IllegalArgumentException("Unknown question ID: " + id);
        }
        return question;
    }

    public static String storyTemplate() {
        return STORY_TEMPLATE;
    }

    public static String normalizeLevel(String level) {
        return level != null && LEVELS.contains(level) ? level : DEFAULT_LEVEL;
    }

    public static int verdictRank(String verdict) {
        int index = verdict == null ? -1 : VERDICTS.indexOf(verdict);
        return index < 0 ? VERDICTS.size() : index;
    }

    static List<Question> load(Function<String, InputStream> opener) {
        return readIndex("/questions/index.txt", opener).stream()
                .map(id -> parse(id, read("/questions/" + id + ".json", opener)))
                .toList();
    }

    static Question parse(String id, String json) {
        JsonObject manifest = parseObject("question", id, json);
        if (!id.equals(text(manifest, id, "id"))) {
            throw new IllegalStateException("Question manifest ID does not match file name: " + id);
        }
        List<String> hints = texts(manifest, id, "hints");
        if (hints.size() != HINT_COUNT) {
            throw new IllegalStateException("Question " + id + " must declare exactly " + HINT_COUNT + " hints");
        }
        List<String> followUps = texts(manifest, id, "followUps");
        if (followUps.isEmpty()) {
            throw new IllegalStateException("Question " + id + " must declare at least one follow-up");
        }
        List<String> signals = texts(manifest, id, "signals");
        if (signals.size() < MIN_SIGNALS) {
            throw new IllegalStateException("Question " + id + " must declare at least " + MIN_SIGNALS + " signals");
        }
        return new Question(
                id,
                text(manifest, id, "title"),
                text(manifest, id, "competency"),
                text(manifest, id, "level"),
                text(manifest, id, "summary"),
                text(manifest, id, "prompt"),
                hints,
                followUps,
                signals);
    }

    static List<String> readIndex(String resourcePath, Function<String, InputStream> opener) {
        String raw = read(resourcePath, opener);
        List<String> ids = new ArrayList<>();
        for (String line : raw.split("\\R")) {
            String trimmed = line.strip();
            if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                ids.add(trimmed);
            }
        }
        if (ids.isEmpty()) {
            throw new IllegalStateException("Empty index: " + resourcePath);
        }
        if (ids.stream().distinct().count() != ids.size()) {
            throw new IllegalStateException("Duplicate IDs in index: " + resourcePath);
        }
        return List.copyOf(ids);
    }

    static String read(String resourcePath, Function<String, InputStream> opener) {
        InputStream stream = opener.apply(resourcePath);
        if (stream == null) {
            throw new IllegalStateException("Missing resource: " + resourcePath);
        }
        try (InputStream input = stream) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read resource: " + resourcePath, exception);
        }
    }

    static JsonObject parseObject(String kind, String id, String json) {
        try {
            return JsonParser.parseString(json).getAsJsonObject();
        } catch (JsonParseException | IllegalStateException exception) {
            throw new IllegalStateException("Malformed " + kind + " manifest: " + id, exception);
        }
    }

    static String text(JsonObject object, String id, String field) {
        JsonElement value = object.get(field);
        if (!(value instanceof JsonPrimitive primitive) || !primitive.isString()
                || primitive.getAsString().isBlank()) {
            throw new IllegalStateException("Manifest " + id + " is missing non-blank field: " + field);
        }
        return primitive.getAsString();
    }

    static List<String> texts(JsonObject object, String id, String field) {
        if (!(object.get(field) instanceof JsonArray array)) {
            throw new IllegalStateException("Manifest " + id + " is missing array field: " + field);
        }
        List<String> values = new ArrayList<>(array.size());
        for (JsonElement element : array) {
            if (!(element instanceof JsonPrimitive primitive) || !primitive.isString()
                    || primitive.getAsString().isBlank()) {
                throw new IllegalStateException("Manifest " + id + " has blank/non-string element in: " + field);
            }
            values.add(primitive.getAsString());
        }
        return List.copyOf(values);
    }
}
