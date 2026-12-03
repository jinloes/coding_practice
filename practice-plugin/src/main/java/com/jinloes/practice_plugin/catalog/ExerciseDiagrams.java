package com.jinloes.practice_plugin.catalog;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Loads optional bundled SVG diagrams ({@code /exercises/<id>/diagram.svg}) for visual exercises
 * and encodes them as offline {@code data:image/svg+xml;base64,...} URIs safe for {@code <img>}.
 */
public final class ExerciseDiagrams {
    private static final Pattern TITLE_TAG = Pattern.compile("<title>([^<]+)</title>");

    private ExerciseDiagrams() {
    }

    public record Diagram(String dataUri, String alt) {
        public Diagram {
            dataUri = Objects.requireNonNull(dataUri, "dataUri");
            alt = Objects.requireNonNull(alt, "alt");
        }
    }

    public static Optional<Diagram> forExercise(String exerciseId) {
        return load(exerciseId, ExerciseDiagrams.class::getResourceAsStream);
    }

    static Optional<Diagram> load(String exerciseId, ExerciseCatalog.ResourceOpener opener) {
        String resourcePath = "/exercises/" + exerciseId + "/diagram.svg";
        InputStream opened = opener.open(resourcePath);
        if (opened == null) {
            return Optional.empty();
        }
        try (InputStream input = opened) {
            byte[] bytes = input.readAllBytes();
            String svg = new String(bytes, StandardCharsets.UTF_8);
            String alt = extractTitle(svg, exerciseId);
            String dataUri = "data:image/svg+xml;base64," + Base64.getEncoder().encodeToString(bytes);
            return Optional.of(new Diagram(dataUri, alt));
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read exercise diagram: " + resourcePath, exception);
        }
    }

    static String extractTitle(String svg, String exerciseId) {
        Matcher matcher = TITLE_TAG.matcher(svg);
        if (matcher.find()) {
            String title = matcher.group(1).strip();
            if (!title.isEmpty()) {
                return title;
            }
        }
        return "Diagram for " + exerciseId;
    }
}
