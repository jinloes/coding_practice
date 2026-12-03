package com.jinloes.practice_plugin.catalog;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.jinloes.practice_plugin.catalog.ExerciseCatalog.Exercise;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Optional multi-approach metadata ({@code "approaches"} in {@code exercise.json}) distinguishing
 * an {@link Tier#INTERVIEW_ACCEPTED interview-accepted} solution from a bonus {@link Tier#OPTIMAL optimal}
 * solution. Exercises without an explicit {@code "approaches"} array default to a single optimal
 * target derived from {@code intendedTime} / {@code intendedSpace}.
 */
public final class ExerciseApproaches {
    private static final Map<String, List<Approach>> BY_EXERCISE = loadAll(ExerciseCatalog.all());

    private ExerciseApproaches() {
    }

    public enum Tier {
        INTERVIEW_ACCEPTED("interview-accepted", "Interview-accepted"),
        OPTIMAL("optimal", "Optimal");

        private final String key;
        private final String label;

        Tier(String key, String label) {
            this.key = key;
            this.label = label;
        }

        public String key() {
            return key;
        }

        public String label() {
            return label;
        }

        public static Tier parse(String raw) {
            if (raw == null || raw.isBlank()) {
                throw new IllegalStateException("Approach tier must be interview-accepted or optimal");
            }
            return switch (raw.trim().toLowerCase(Locale.ROOT)) {
                case "interview-accepted" -> INTERVIEW_ACCEPTED;
                case "optimal" -> OPTIMAL;
                default -> throw new IllegalStateException("Unknown approach tier: " + raw);
            };
        }
    }

    public record Approach(String name, Tier tier, String time, String space, String summary) {
        public Approach {
            name = Objects.requireNonNull(name, "name");
            tier = Objects.requireNonNull(tier, "tier");
            time = Objects.requireNonNull(time, "time");
            space = Objects.requireNonNull(space, "space");
            summary = Objects.requireNonNull(summary, "summary");
        }
    }

    public static List<Approach> forExercise(Exercise exercise) {
        Objects.requireNonNull(exercise, "exercise");
        return BY_EXERCISE.getOrDefault(exercise.id(), List.of());
    }

    public static Optional<Approach> interviewAccepted(Exercise exercise) {
        return interviewAccepted(forExercise(exercise));
    }

    static Optional<Approach> interviewAccepted(List<Approach> approaches) {
        return approaches.stream()
                .filter(approach -> approach.tier() == Tier.INTERVIEW_ACCEPTED)
                .findFirst();
    }

    static Map<String, List<Approach>> loadAll(List<Exercise> catalog) {
        Map<String, List<Approach>> map = new LinkedHashMap<>();
        for (Exercise exercise : catalog) {
            String json = ExerciseCatalog.read("/exercises/" + exercise.id() + "/exercise.json");
            List<Approach> parsed = parse(exercise.id(), json);
            if (!parsed.isEmpty()) {
                map.put(exercise.id(), parsed);
            }
        }
        return Map.copyOf(map);
    }

    static List<Approach> parse(String exerciseId, String json) {
        JsonObject manifest;
        try {
            manifest = JsonParser.parseString(json).getAsJsonObject();
        } catch (JsonParseException | IllegalStateException exception) {
            throw new IllegalStateException("Malformed exercise manifest for " + exerciseId, exception);
        }
        JsonElement raw = manifest.get("approaches");
        if (raw == null) {
            return List.of();
        }
        if (!(raw instanceof JsonArray array) || array.isEmpty()) {
            throw new IllegalStateException("Exercise " + exerciseId + " approaches must be a non-empty array");
        }
        List<Approach> result = new ArrayList<>();
        for (JsonElement element : array) {
            if (!(element instanceof JsonObject obj)) {
                throw new IllegalStateException("Exercise " + exerciseId + " approach entry must be an object");
            }
            String name = text(obj, exerciseId, "name");
            Tier tier = Tier.parse(text(obj, exerciseId, "tier"));
            String time = text(obj, exerciseId, "time");
            String space = text(obj, exerciseId, "space");
            String summary = text(obj, exerciseId, "summary");
            result.add(new Approach(name, tier, time, space, summary));
        }
        return List.copyOf(result);
    }

    private static String text(JsonObject obj, String exerciseId, String field) {
        JsonElement value = obj.get(field);
        if (!(value instanceof JsonPrimitive primitive) || !primitive.isString()
                || primitive.getAsString().isBlank()) {
            throw new IllegalStateException("Exercise " + exerciseId + " approach missing non-blank field: " + field);
        }
        return primitive.getAsString();
    }
}
