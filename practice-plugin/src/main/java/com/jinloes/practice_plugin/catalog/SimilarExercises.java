package com.jinloes.practice_plugin.catalog;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.jinloes.practice_plugin.catalog.ExerciseCatalog.Exercise;
import com.jinloes.practice_plugin.catalog.GuideCatalog.Guide;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Recommends similar exercises for any catalog problem by combining optional explicit {@code "similar"}
 * pins in {@code exercise.json} (treated symmetrically) with automatic scoring over shared topics,
 * study guides, practice tracks, difficulty, and title keywords.
 */
public final class SimilarExercises {
    public static final int DEFAULT_LIMIT = 5;

    private static final Set<String> STOP_WORDS = Set.of(
            "a", "an", "and", "by", "for", "from", "in", "of", "on", "or", "the", "to", "with",
            "all", "one", "two", "max", "min", "kth", "find", "count", "check", "valid");

    private static final Map<String, List<String>> EXPLICIT_PINS = loadExplicitPins(ExerciseCatalog.all());

    private SimilarExercises() {
    }

    public static List<Exercise> forExercise(Exercise target) {
        return forExercise(target, DEFAULT_LIMIT);
    }

    public static List<Exercise> forExercise(Exercise target, int limit) {
        return rank(target, ExerciseCatalog.all(), EXPLICIT_PINS, limit);
    }

    /**
     * Returns strictly easier exercises that share a data structure, algorithm, or problem type with
     * {@code target}, so learners can step down to a warm-up problem before retrying {@code target}.
     */
    public static List<Exercise> easierFor(Exercise target) {
        return easierFor(target, DEFAULT_LIMIT);
    }

    public static List<Exercise> easierFor(Exercise target, int limit) {
        return rankEasier(target, null, ExerciseCatalog.all(), EXPLICIT_PINS, limit);
    }

    /**
     * Returns strictly easier exercises matching {@code target} filtered to a specific {@code topic}
     * (data structure, algorithm, or pattern).
     */
    public static List<Exercise> easierForTopic(Exercise target, String topic) {
        return easierForTopic(target, topic, DEFAULT_LIMIT);
    }

    public static List<Exercise> easierForTopic(Exercise target, String topic, int limit) {
        return rankEasier(target, Objects.requireNonNull(topic, "topic"), ExerciseCatalog.all(), EXPLICIT_PINS, limit);
    }

    static List<Exercise> rank(
            Exercise target,
            List<Exercise> catalog,
            Map<String, List<String>> explicitPins,
            int limit) {
        Objects.requireNonNull(target, "target");
        if (limit <= 0) {
            return List.of();
        }

        Map<String, Exercise> byId = new LinkedHashMap<>();
        for (Exercise exercise : catalog) {
            byId.put(exercise.id(), exercise);
        }

        Set<String> pickedIds = new LinkedHashSet<>();
        List<Exercise> result = new ArrayList<>();
        for (String pinnedId : explicitPins.getOrDefault(target.id(), List.of())) {
            if (result.size() >= limit) {
                return List.copyOf(result);
            }
            Exercise pinned = byId.get(pinnedId);
            if (pinned != null && !pinned.id().equals(target.id()) && pickedIds.add(pinned.id())) {
                result.add(pinned);
            }
        }

        Set<String> targetTopics = new HashSet<>(target.topics());
        Set<String> targetGuides = guideIds(GuideCatalog.containing(target.id()));
        Set<String> targetTracks = guideIds(TrackCatalog.containing(target.id()));
        Set<String> targetTokens = tokens(target.id());
        int targetDiff = difficultyRank(target.difficulty());

        record Scored(Exercise exercise, int score, int diffGap, int order) {
        }
        List<Scored> scored = new ArrayList<>();
        for (int i = 0; i < catalog.size(); i++) {
            Exercise candidate = catalog.get(i);
            if (candidate.id().equals(target.id()) || pickedIds.contains(candidate.id())) {
                continue;
            }
            int score = score(target, targetTopics, targetGuides, targetTracks, targetTokens, candidate);
            if (score > 0) {
                int gap = Math.abs(targetDiff - difficultyRank(candidate.difficulty()));
                scored.add(new Scored(candidate, score, gap, i));
            }
        }
        scored.sort(Comparator.comparingInt(Scored::score).reversed()
                .thenComparingInt(Scored::diffGap)
                .thenComparingInt(Scored::order));

        for (Scored entry : scored) {
            if (result.size() >= limit) {
                break;
            }
            result.add(entry.exercise());
        }
        return List.copyOf(result);
    }

    static List<Exercise> rankEasier(
            Exercise target,
            String requiredTopic,
            List<Exercise> catalog,
            Map<String, List<String>> explicitPins,
            int limit) {
        Objects.requireNonNull(target, "target");
        int targetDiff = difficultyRank(target.difficulty());
        if (limit <= 0 || targetDiff == 0) {
            return List.of();
        }

        Map<String, Exercise> byId = new LinkedHashMap<>();
        for (Exercise exercise : catalog) {
            byId.put(exercise.id(), exercise);
        }

        Set<String> pickedIds = new LinkedHashSet<>();
        List<Exercise> result = new ArrayList<>();
        for (String pinnedId : explicitPins.getOrDefault(target.id(), List.of())) {
            if (result.size() >= limit) {
                return List.copyOf(result);
            }
            Exercise pinned = byId.get(pinnedId);
            if (isEligibleEasier(target, pinned, targetDiff, requiredTopic) && pickedIds.add(pinned.id())) {
                result.add(pinned);
            }
        }

        Set<String> targetTopics = new HashSet<>(target.topics());
        Set<String> targetGuides = guideIds(GuideCatalog.containing(target.id()));
        Set<String> targetTokens = tokens(target.id());

        record ScoredEasier(Exercise exercise, int score, int diffRank, int order) {
        }
        List<ScoredEasier> scored = new ArrayList<>();
        for (int i = 0; i < catalog.size(); i++) {
            Exercise candidate = catalog.get(i);
            if (!isEligibleEasier(target, candidate, targetDiff, requiredTopic)
                    || pickedIds.contains(candidate.id())) {
                continue;
            }
            int score = patternScore(target, targetTopics, targetGuides, targetTokens, candidate);
            if (score > 0) {
                scored.add(new ScoredEasier(candidate, score, difficultyRank(candidate.difficulty()), i));
            }
        }
        scored.sort(Comparator.comparingInt(ScoredEasier::score).reversed()
                .thenComparingInt(ScoredEasier::diffRank)
                .thenComparingInt(ScoredEasier::order));

        for (ScoredEasier entry : scored) {
            if (result.size() >= limit) {
                break;
            }
            result.add(entry.exercise());
        }
        return List.copyOf(result);
    }

    private static boolean isEligibleEasier(
            Exercise target,
            Exercise candidate,
            int targetDiff,
            String requiredTopic) {
        if (candidate == null || candidate.id().equals(target.id())) {
            return false;
        }
        if (difficultyRank(candidate.difficulty()) >= targetDiff) {
            return false;
        }
        return requiredTopic == null || candidate.topics().contains(requiredTopic);
    }

    static Map<String, List<String>> loadExplicitPins(List<Exercise> catalog) {
        Map<String, Set<String>> symmetric = new LinkedHashMap<>();
        for (Exercise exercise : catalog) {
            String json = ExerciseCatalog.read("/exercises/" + exercise.id() + "/exercise.json");
            for (String pinned : parseSimilar(exercise.id(), json)) {
                symmetric.computeIfAbsent(exercise.id(), ignored -> new LinkedHashSet<>()).add(pinned);
                symmetric.computeIfAbsent(pinned, ignored -> new LinkedHashSet<>()).add(exercise.id());
            }
        }
        Map<String, List<String>> frozen = new LinkedHashMap<>();
        for (Map.Entry<String, Set<String>> entry : symmetric.entrySet()) {
            frozen.put(entry.getKey(), List.copyOf(entry.getValue()));
        }
        return Map.copyOf(frozen);
    }

    static List<String> parseSimilar(String exerciseId, String json) {
        JsonObject manifest;
        try {
            manifest = JsonParser.parseString(json).getAsJsonObject();
        } catch (JsonParseException | IllegalStateException exception) {
            throw new IllegalStateException("Malformed exercise manifest for " + exerciseId, exception);
        }
        JsonElement raw = manifest.get("similar");
        if (raw == null) {
            return List.of();
        }
        if (!(raw instanceof JsonArray array)) {
            throw new IllegalStateException("Exercise " + exerciseId + " similar field must be an array");
        }
        Set<String> seen = new LinkedHashSet<>();
        for (JsonElement element : array) {
            if (!(element instanceof JsonPrimitive primitive) || !primitive.isString()
                    || primitive.getAsString().isBlank()) {
                throw new IllegalStateException("Exercise " + exerciseId + " has invalid similar ID");
            }
            String id = primitive.getAsString();
            if (id.equals(exerciseId) || !seen.add(id)) {
                throw new IllegalStateException("Exercise " + exerciseId + " has self or duplicate similar ID: " + id);
            }
        }
        return List.copyOf(seen);
    }

    private static int patternScore(
            Exercise target,
            Set<String> targetTopics,
            Set<String> targetGuides,
            Set<String> targetTokens,
            Exercise candidate) {
        int score = 0;
        if (target.topic().equals(candidate.topic())) {
            score += 5;
        }
        for (String topic : candidate.topics()) {
            if (targetTopics.contains(topic)) {
                score += 3;
            }
        }
        for (Guide guide : GuideCatalog.containing(candidate.id())) {
            if (targetGuides.contains(guide.id())) {
                score += 2;
            }
        }
        for (String token : tokens(candidate.id())) {
            if (targetTokens.contains(token)) {
                score += 2;
            }
        }
        return score;
    }

    private static int score(
            Exercise target,
            Set<String> targetTopics,
            Set<String> targetGuides,
            Set<String> targetTracks,
            Set<String> targetTokens,
            Exercise candidate) {
        int score = patternScore(target, targetTopics, targetGuides, targetTokens, candidate);
        for (Guide track : TrackCatalog.containing(candidate.id())) {
            if (targetTracks.contains(track.id())) {
                score += 2;
            }
        }
        if (score > 0 && target.difficulty().equals(candidate.difficulty())) {
            score += 1;
        }
        return score;
    }

    private static Set<String> guideIds(List<Guide> guides) {
        Set<String> ids = new HashSet<>();
        for (Guide guide : guides) {
            ids.add(guide.id());
        }
        return ids;
    }

    private static Set<String> tokens(String id) {
        Set<String> result = new HashSet<>();
        for (String part : id.split("-")) {
            if (part.length() >= 3 && !STOP_WORDS.contains(part)) {
                result.add(part);
            }
        }
        return result;
    }

    private static int difficultyRank(String difficulty) {
        return switch (difficulty) {
            case "Easy" -> 0;
            case "Medium" -> 1;
            default -> 2;
        };
    }
}
