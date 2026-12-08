package com.jinloes.practice_plugin.ui;

import com.jinloes.practice_plugin.catalog.TrackCatalog;
import com.jinloes.practice_plugin.catalog.ExerciseCatalog;
import com.jinloes.practice_plugin.catalog.GuideCatalog;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class StudyGuideViewTest {

    @Test
    void rendersTheLessonAndEachLevelWithPassCounts() {
        var guide = GuideCatalog.find("stacks-queues");

        String html = StudyGuideView.html(guide, null, Set.of("array-stack", "pair-sum"));

        assertThat(html)
                .contains("<h2>Stacks and Queues</h2>")
                .contains("<p><i>" + MarkdownHtml.inline(guide.summary()) + "</i></p>")
                .contains(MarkdownHtml.toHtml(guide.lesson()))
                .contains("<li>Array Stack (passed)</li>");
        for (String level : GuideCatalog.DIFFICULTIES) {
            var exercises = guide.exercisesAt(level);
            long passed = exercises.stream().filter(exercise -> exercise.id().equals("array-stack")).count();
            String header = "<h3>" + level + " (" + passed + "/" + exercises.size() + " passed)</h3>";
            assertThat(html).contains(header);
            assertThat(html.substring(html.indexOf(header)))
                    .as("%s problems in guide order", level)
                    .containsSubsequence(exercises.stream()
                            .map(exercise -> "<li>" + MarkdownHtml.inline(exercise.title()))
                            .toList());
        }
        assertThat(html.indexOf("<h3>Easy")).isLessThan(html.indexOf("<h3>Medium"));
        assertThat(html.indexOf("<h3>Medium")).isLessThan(html.indexOf("<h3>Hard"));
    }

    @Test
    void marksOnlyPassedExercises() {
        String html = StudyGuideView.html(GuideCatalog.find("stacks-queues"), null, Set.of());

        assertThat(html).as("nothing passed, nothing marked").doesNotContain("(passed)</li>");
    }

    @Test
    void saysWhenALevelHasNoProblemsYet() {
        var hard = ExerciseCatalog.all().stream()
                .filter(exercise -> "Hard".equals(exercise.difficulty()))
                .findFirst()
                .orElseThrow();
        var guide = new GuideCatalog.Guide("hard-only", "Hard Only", "Summary", "Lesson", List.of(hard));

        String html = StudyGuideView.html(guide, null, Set.of(hard.id()));

        assertThat(html)
                .contains("<h3>Easy (0/0 passed)</h3><p>No Easy problems in this guide yet.</p>")
                .contains("<h3>Hard (1/1 passed)</h3>")
                .contains("<li>" + MarkdownHtml.inline(hard.title()) + " (passed)</li>");
    }

    @Test
    void withoutAGuideListsTheGuidesThatIncludeTheSelectedExercise() {
        assertThat(StudyGuideView.html(null, null, Set.of()))
                .isEqualTo("<p>Choose a guide above to study a topic, or a track to practice its list.</p>");
        String expectedTracks = TrackCatalog.containing("merge-sorted-lists").stream()
                .map(GuideCatalog.Guide::title)
                .reduce((a, b) -> a + ", " + b)
                .orElseThrow();
        assertThat(StudyGuideView.html(null, ExerciseCatalog.find("merge-sorted-lists"), Set.of()))
                .contains("<p>Merge Sorted Lists appears in: Two Pointers, Linked Lists.</p>")
                .contains("<p>Practice tracks: " + expectedTracks + ".</p>");
        var unguided = new ExerciseCatalog.Exercise(
                "unguided-sample", "Unguided Sample", List.of("Topic"), "Easy", "Statement",
                java.util.List.of(), java.util.List.of(), "Input: x", "x", "O(1)", "O(1)", 0, 0);
        assertThat(StudyGuideView.html(null, unguided, Set.of()))
                .contains("<p>Unguided Sample is not part of any guide yet.</p>")
                .doesNotContain("Practice tracks");
        String expectedCourseTracks = TrackCatalog.containing("course-schedule").stream()
                .map(GuideCatalog.Guide::title)
                .reduce((a, b) -> a + ", " + b)
                .orElseThrow();
        assertThat(StudyGuideView.html(null, ExerciseCatalog.find("course-schedule"), Set.of()))
                .contains("<p>Practice tracks: " + expectedCourseTracks + ".</p>");
    }

    @Test
    void rendersAPracticeTrackWithItsNotesAndLevels() {
        var track = TrackCatalog.find("google");

        String html = StudyGuideView.html(track, null, Set.of("course-schedule"));

        assertThat(html)
                .contains("<h2>Google</h2>")
                .contains(MarkdownHtml.toHtml(track.lesson()))
                .contains("<li>Course Schedule (passed)</li>");

        var sparseTrack = new GuideCatalog.Guide(
                track.id(), track.title(), track.summary(), track.lesson(),
                track.exercisesAt("Medium"));
        assertThat(StudyGuideView.html(sparseTrack, null, Set.of()))
                .contains("No Easy problems in this track yet.")
                .doesNotContain("in this guide yet.");

        String atlassianHtml = StudyGuideView.html(TrackCatalog.find("atlassian"), null, Set.of());
        assertThat(atlassianHtml)
                .contains("Recency updated")
                .contains("[Recent]")
                .contains("[Moderate]")
                .contains("[Older]");
    }
}
