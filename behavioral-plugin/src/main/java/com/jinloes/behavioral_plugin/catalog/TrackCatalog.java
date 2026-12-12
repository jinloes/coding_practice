package com.jinloes.behavioral_plugin.catalog;

import com.google.gson.JsonObject;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Curated practice tracks grouping behavioral interview questions by company/theme.
 */
public final class TrackCatalog {
    private static final List<Track> TRACKS = load(TrackCatalog.class::getResourceAsStream, QuestionCatalog::exists);
    private static final Map<String, Track> BY_ID = TRACKS.stream()
            .collect(Collectors.toUnmodifiableMap(Track::id, t -> t));
    private static final Map<String, List<String>> BY_QUESTION = indexByQuestion(TRACKS);

    private TrackCatalog() {
    }

    public record Track(String id, String title, String summary, List<String> questionIds) {
        public Track {
            id = Objects.requireNonNull(id, "id");
            title = Objects.requireNonNull(title, "title");
            summary = Objects.requireNonNull(summary, "summary");
            questionIds = List.copyOf(questionIds);
        }
    }

    public static List<Track> all() {
        return TRACKS;
    }

    public static Track find(String id) {
        Track track = BY_ID.get(id);
        if (track == null) {
            throw new IllegalArgumentException("Unknown track ID: " + id);
        }
        return track;
    }

    public static List<String> containing(String questionId) {
        return BY_QUESTION.getOrDefault(questionId, List.of());
    }

    static List<Track> load(Function<String, InputStream> opener, Predicate<String> questionExists) {
        return QuestionCatalog.readIndex("/tracks/index.txt", opener).stream()
                .map(id -> parse(id, QuestionCatalog.read("/tracks/" + id + ".json", opener), questionExists))
                .toList();
    }

    static Track parse(String id, String json, Predicate<String> questionExists) {
        JsonObject manifest = QuestionCatalog.parseObject("track", id, json);
        if (!id.equals(QuestionCatalog.text(manifest, id, "id"))) {
            throw new IllegalStateException("Track manifest ID does not match file name: " + id);
        }
        List<String> questionIds = QuestionCatalog.texts(manifest, id, "questionIds");
        if (questionIds.isEmpty()) {
            throw new IllegalStateException("Track " + id + " must reference at least one question");
        }
        if (questionIds.stream().distinct().count() != questionIds.size()) {
            throw new IllegalStateException("Track " + id + " lists duplicate question IDs");
        }
        for (String questionId : questionIds) {
            if (!questionExists.test(questionId)) {
                throw new IllegalStateException("Track " + id + " references unknown question " + questionId);
            }
        }
        return new Track(id, QuestionCatalog.text(manifest, id, "title"),
                QuestionCatalog.text(manifest, id, "summary"), questionIds);
    }

    private static Map<String, List<String>> indexByQuestion(List<Track> tracks) {
        Map<String, List<String>> mutable = new HashMap<>();
        for (Track track : tracks) {
            for (String questionId : track.questionIds()) {
                mutable.computeIfAbsent(questionId, ignored -> new ArrayList<>()).add(track.id());
            }
        }
        Map<String, List<String>> immutable = new HashMap<>();
        mutable.forEach((questionId, ids) -> immutable.put(questionId, List.copyOf(ids)));
        return Map.copyOf(immutable);
    }
}
