package com.jinloes.system_design_plugin.catalog;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * Optional approximate recency ratings for system design tracks, stored as static JSON files.
 *
 * <p>Checks {@code ~/.system-design-plugin/recency/<trackId>.json} first so local refreshes take
 * effect immediately without rebuilding the plugin, then falls back to the bundled resource
 * {@code /recency/<trackId>.json}.
 */
public final class TrackRecency {
    private TrackRecency() {
    }

    /** Relative recency signal: green (recent), yellow (moderate), or red (older). */
    public enum Level {
        HIGH("high", "Recent"),
        MEDIUM("medium", "Moderate"),
        LOW("low", "Older");

        private final String key;
        private final String label;

        Level(String key, String label) {
            this.key = key;
            this.label = label;
        }

        public String key() {
            return key;
        }

        public String label() {
            return label;
        }

        public static Level parse(String raw) {
            if (raw == null || raw.isBlank()) {
                throw new IllegalStateException("Recency level must be high, medium, or low");
            }
            return switch (raw.trim().toLowerCase(Locale.ROOT)) {
                case "high" -> HIGH;
                case "medium" -> MEDIUM;
                case "low" -> LOW;
                default -> throw new IllegalStateException("Unknown recency level: " + raw);
            };
        }
    }

    public record Recency(String trackId, String updatedAt, String note, Map<String, Level> levels) {
        public Recency {
            trackId = Objects.requireNonNull(trackId, "trackId");
            updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
            note = Objects.requireNonNull(note, "note");
            levels = Collections.unmodifiableMap(new LinkedHashMap<>(Objects.requireNonNull(levels, "levels")));
        }

        public Level levelOf(String problemId) {
            return levels.get(problemId);
        }
    }

    public static Optional<Recency> forTrack(String trackId) {
        return load(trackId, defaultLocalDir(), TrackRecency.class::getResourceAsStream);
    }

    static Path defaultLocalDir() {
        return Path.of(System.getProperty("user.home"), ".system-design-plugin", "recency");
    }

    static Optional<Recency> load(String trackId, Path localDir, Function<String, InputStream> opener) {
        if (localDir != null) {
            Path override = localDir.resolve(trackId + ".json");
            if (Files.isRegularFile(override)) {
                try {
                    return Optional.of(parse(trackId, Files.readString(override, StandardCharsets.UTF_8)));
                } catch (IOException exception) {
                    throw new IllegalStateException("Could not read local recency file: " + override, exception);
                }
            }
        }
        String resourcePath = "/recency/" + trackId + ".json";
        InputStream opened = opener.apply(resourcePath);
        if (opened == null) {
            return Optional.empty();
        }
        try (InputStream input = opened) {
            return Optional.of(parse(trackId, new String(input.readAllBytes(), StandardCharsets.UTF_8)));
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read recency resource: " + resourcePath, exception);
        }
    }

    static Recency parse(String expectedTrackId, String json) {
        JsonObject manifest;
        try {
            manifest = JsonParser.parseString(json).getAsJsonObject();
        } catch (JsonParseException | IllegalStateException exception) {
            throw new IllegalStateException("Malformed recency manifest for " + expectedTrackId, exception);
        }
        if (!expectedTrackId.equals(text(manifest, expectedTrackId, "trackId"))) {
            throw new IllegalStateException("Recency trackId does not match file name: " + expectedTrackId);
        }
        String updatedAt = text(manifest, expectedTrackId, "updatedAt");
        String note = text(manifest, expectedTrackId, "note");
        if (!(manifest.get("levels") instanceof JsonObject rawLevels)) {
            throw new IllegalStateException("Recency " + expectedTrackId + " must declare a levels object");
        }
        Map<String, Level> levels = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : rawLevels.entrySet()) {
            if (!(entry.getValue() instanceof JsonPrimitive primitive) || !primitive.isString()) {
                throw new IllegalStateException("Recency " + expectedTrackId + " has non-string level for "
                        + entry.getKey());
            }
            levels.put(entry.getKey(), Level.parse(primitive.getAsString()));
        }
        return new Recency(expectedTrackId, updatedAt, note, levels);
    }

    private static String text(JsonObject manifest, String trackId, String field) {
        JsonElement value = manifest.get(field);
        if (!(value instanceof JsonPrimitive primitive) || !primitive.isString()
                || primitive.getAsString().isBlank()) {
            throw new IllegalStateException("Recency " + trackId + " is missing non-blank field: " + field);
        }
        return primitive.getAsString();
    }
}
