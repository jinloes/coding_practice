package com.jinloes.practice_plugin.ui;

import com.jinloes.practice_plugin.catalog.TrackCatalog;
import com.jinloes.practice_plugin.catalog.TrackRecency;
import com.jinloes.practice_plugin.catalog.TrackRecency.Level;
import com.jinloes.practice_plugin.catalog.TrackRecency.Recency;
import com.jinloes.practice_plugin.catalog.ExerciseCatalog.Exercise;
import com.jinloes.practice_plugin.catalog.GuideCatalog;
import com.jinloes.practice_plugin.catalog.GuideCatalog.Guide;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The Swing HTML fallback for the Study Guide tab: the selected guide's lesson, or a practice track's notes,
 * and its problems grouped by difficulty. The React page in {@code web/} renders the same content when JCEF
 * is available.
 */
final class StudyGuideView {
    private StudyGuideView() {
    }

    /** Renders {@code guide}, or, when it is null, which guides and practice tracks include {@code selected}. */
    static String html(Guide guide, Exercise selected, Set<String> passed) {
        if (guide == null) {
            return chooser(selected);
        }
        boolean track = TrackCatalog.isTrack(guide.id());
        Recency recency = track ? TrackRecency.forTrack(guide.id()).orElse(null) : null;
        StringBuilder html = new StringBuilder()
                .append("<h2>").append(MarkdownHtml.inline(guide.title())).append("</h2>")
                .append("<p><i>").append(MarkdownHtml.inline(guide.summary())).append("</i></p>");
        if (recency != null) {
            html.append("<p><b>Recency updated ")
                    .append(MarkdownHtml.inline(recency.updatedAt()))
                    .append(":</b> ")
                    .append(MarkdownHtml.inline(recency.note()))
                    .append("</p>");
        }
        html.append(MarkdownHtml.toHtml(guide.lesson()));
        for (String level : GuideCatalog.DIFFICULTIES) {
            List<Exercise> exercises = guide.exercisesAt(level);
            long done = exercises.stream().filter(exercise -> passed.contains(exercise.id())).count();
            html.append("<h3>").append(level).append(" (").append(done).append('/')
                    .append(exercises.size()).append(" passed)</h3>");
            if (exercises.isEmpty()) {
                html.append("<p>No ").append(level).append(" problems in this ")
                        .append(track ? "track" : "guide").append(" yet.</p>");
                continue;
            }
            html.append("<ul>");
            for (Exercise exercise : exercises) {
                Level recencyLevel = recency == null ? null : recency.levelOf(exercise.id());
                html.append("<li>").append(MarkdownHtml.inline(exercise.title()));
                if (recencyLevel != null) {
                    html.append(" [").append(recencyLevel.label()).append(']');
                }
                html.append(passed.contains(exercise.id()) ? " (passed)" : "").append("</li>");
            }
            html.append("</ul>");
        }
        return html.toString();
    }

    private static String chooser(Exercise selected) {
        StringBuilder html = new StringBuilder(
                "<p>Choose a guide above to study a topic, or a track to practice its list.</p>");
        if (selected != null) {
            List<Guide> guides = GuideCatalog.containing(selected.id());
            html.append("<p>").append(MarkdownHtml.inline(selected.title()));
            if (guides.isEmpty()) {
                html.append(" is not part of any guide yet.</p>");
            } else {
                html.append(" appears in: ").append(titles(guides)).append(".</p>");
            }
            List<Guide> tracks = TrackCatalog.containing(selected.id());
            if (!tracks.isEmpty()) {
                html.append("<p>Practice tracks: ").append(titles(tracks)).append(".</p>");
            }
        }
        return html.toString();
    }

    private static String titles(List<Guide> guides) {
        return guides.stream().map(guide -> MarkdownHtml.inline(guide.title())).collect(Collectors.joining(", "));
    }
}
