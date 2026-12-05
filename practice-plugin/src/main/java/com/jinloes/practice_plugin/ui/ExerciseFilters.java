package com.jinloes.practice_plugin.ui;

import com.intellij.openapi.ui.ComboBox;
import com.intellij.ui.DocumentAdapter;
import com.intellij.ui.SearchTextField;
import com.jinloes.practice_plugin.catalog.ExerciseCatalog;
import com.jinloes.practice_plugin.catalog.ExerciseCatalog.Exercise;
import com.jinloes.practice_plugin.catalog.GuideCatalog;
import com.jinloes.practice_plugin.catalog.GuideCatalog.Guide;
import com.jinloes.practice_plugin.catalog.TrackCatalog;
import com.jinloes.practice_plugin.catalog.TrackRecency;
import com.jinloes.practice_plugin.catalog.TrackRecency.Level;
import com.jinloes.practice_plugin.catalog.TrackRecency.Recency;
import org.jetbrains.annotations.NotNull;

import javax.swing.JPanel;
import java.awt.GridLayout;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * The exercise search box and guide, practice track, topic, difficulty, progress, and sort controls above the
 * catalog list.
 */
final class ExerciseFilters {
    static final String SORT_DEFAULT = "Default order";
    static final String SORT_RECENT = "Most recent";
    private static final String ALL_GUIDES = "All guides";
    private static final String ALL_TRACKS = "All tracks";

    private final ComboBox<Object> guide = new ComboBox<>();
    private final ComboBox<Object> track = new ComboBox<>();
    private final ComboBox<String> topic = new ComboBox<>();
    private final ComboBox<String> difficulty = new ComboBox<>();
    private final ComboBox<String> progress =
            new ComboBox<>(new String[]{"All progress", "Passed before", "Not passed"});
    private final ComboBox<String> sort = new ComboBox<>(new String[]{SORT_DEFAULT, SORT_RECENT});
    private final SearchTextField search = new SearchTextField(false);

    private Recency activeTrackRecency;
    private boolean mutating;
    private Runnable onFilterChange = () -> {};
    private Runnable onCollectionChange = () -> {};

    ExerciseFilters() {
        search.getTextEditor().getEmptyText().setText("Search exercises");
        search.getTextEditor().getAccessibleContext().setAccessibleName("Search exercises");
        guide.addItem(ALL_GUIDES);
        GuideCatalog.all().forEach(guide::addItem);
        guide.setRenderer(PracticeViews.labelled(Guide.class, Guide::title));
        track.addItem(ALL_TRACKS);
        TrackCatalog.all().forEach(track::addItem);
        track.setRenderer(PracticeViews.labelled(Guide.class, Guide::title));
        track.setToolTipText("Hand-curated practice tracks such as Blind 75 and company lists; not official question lists");
        track.addActionListener(_ -> syncSortAvailability());
        topic.addItem("All topics");
        ExerciseCatalog.all().stream()
                .flatMap(exercise -> exercise.topics().stream())
                .distinct()
                .sorted()
                .forEach(topic::addItem);
        difficulty.addItem("All difficulties");
        GuideCatalog.DIFFICULTIES.forEach(difficulty::addItem);
        guide.getAccessibleContext().setAccessibleName("Guide filter");
        track.getAccessibleContext().setAccessibleName("Track filter");
        topic.getAccessibleContext().setAccessibleName("Topic filter");
        difficulty.getAccessibleContext().setAccessibleName("Difficulty filter");
        progress.getAccessibleContext().setAccessibleName("Progress filter");
        sort.getAccessibleContext().setAccessibleName("Sort order");
        syncSortAvailability();
    }

    /** Adds the search row, the guide and track row, then the filter and sort rows, to a one-column header. */
    void addTo(JPanel header) {
        header.add(search);
        JPanel collections = new JPanel(new GridLayout(1, 2, 4, 0));
        collections.add(guide);
        collections.add(track);
        header.add(collections);
        JPanel primaryFilters = new JPanel(new GridLayout(1, 2, 4, 0));
        primaryFilters.add(topic);
        primaryFilters.add(difficulty);
        header.add(primaryFilters);
        JPanel secondaryFilters = new JPanel(new GridLayout(1, 2, 4, 0));
        secondaryFilters.add(progress);
        secondaryFilters.add(sort);
        header.add(secondaryFilters);
    }

    void onChange(Runnable changed) {
        onFilterChange = changed;
        topic.addActionListener(_ -> {
            if (!mutating) {
                changed.run();
            }
        });
        difficulty.addActionListener(_ -> {
            if (!mutating) {
                changed.run();
            }
        });
        progress.addActionListener(_ -> {
            if (!mutating) {
                changed.run();
            }
        });
        sort.addActionListener(_ -> {
            if (!mutating) {
                changed.run();
            }
        });
        search.addDocumentListener(new DocumentAdapter() {
            @Override
            protected void textChanged(@NotNull javax.swing.event.DocumentEvent event) {
                if (!mutating) {
                    changed.run();
                }
            }
        });
    }

    /** Runs {@code changed} when the selected guide or practice track changes. */
    void onGuideChange(Runnable changed) {
        onCollectionChange = changed;
        guide.addActionListener(_ -> {
            if (!mutating) {
                changed.run();
            }
        });
        track.addActionListener(_ -> {
            if (!mutating) {
                changed.run();
            }
        });
    }

    /** The selected guide, or null for all guides. */
    Guide selectedGuide() {
        return guide.getSelectedItem() instanceof Guide selected ? selected : null;
    }

    /** The selected practice track, or null for all tracks. */
    Guide selectedTrack() {
        return track.getSelectedItem() instanceof Guide selected ? selected : null;
    }

    /** What the Study Guide tab shows: the selected guide, else the selected practice track, else null. */
    Guide shownGuide() {
        Guide selected = selectedGuide();
        return selected != null ? selected : selectedTrack();
    }

    /** Recency ratings for the currently selected practice track, or null when unavailable. */
    Recency selectedTrackRecency() {
        return activeTrackRecency;
    }

    boolean isSortByRecentEnabled() {
        return sort.isEnabled();
    }

    boolean isSortByRecent() {
        return sort.isEnabled() && SORT_RECENT.equals(sort.getSelectedItem());
    }

    /**
     * The exercises to list: the selected guide's, else the selected track's, easiest first,
     * or the whole catalog in its own order. A selected track also narrows a selected guide
     * to the problems both share. The other filters then narrow the result, and when the
     * selected track has recency ratings and "Most recent" is chosen, results are stably
     * ordered Recent, Moderate, Older, then unrated.
     */
    List<Exercise> visible(Set<String> passed) {
        Guide shown = shownGuide();
        Guide selectedTrack = selectedTrack();
        Set<String> trackIds = selectedTrack == null ? null
                : selectedTrack.exercises().stream().map(Exercise::id).collect(java.util.stream.Collectors.toSet());
        List<Exercise> candidates = shown == null ? ExerciseCatalog.all() : shown.exercises();
        var filtered = candidates.stream()
                .filter(exercise -> trackIds == null || trackIds.contains(exercise.id()))
                .filter(exercise -> matches(exercise, passed.contains(exercise.id())));
        if (isSortByRecent() && activeTrackRecency != null) {
            Recency recency = activeTrackRecency;
            filtered = filtered.sorted(Comparator.comparingInt(exercise -> recencyRank(recency, exercise)));
        }
        return filtered.toList();
    }

    private static int recencyRank(Recency recency, Exercise exercise) {
        Level level = recency.levelOf(exercise.id());
        return level == null ? Level.values().length : level.ordinal();
    }

    private void syncSortAvailability() {
        Guide selected = selectedTrack();
        activeTrackRecency = selected == null ? null : TrackRecency.forTrack(selected.id()).orElse(null);
        boolean available = activeTrackRecency != null;
        sort.setEnabled(available);
        sort.setToolTipText(available
                ? "Sort by the selected track's recency signal"
                : "Select a track with recency ratings to sort by recent");
        if (!available && sort.getSelectedIndex() != 0) {
            boolean previous = mutating;
            mutating = true;
            try {
                sort.setSelectedIndex(0);
            } finally {
                mutating = previous;
            }
        }
    }

    void selectGuide(String id) {
        guide.setSelectedItem(id == null ? ALL_GUIDES : GuideCatalog.find(id));
    }

    void selectTrack(String id) {
        track.setSelectedItem(id == null ? ALL_TRACKS : TrackCatalog.find(id));
    }

    /** Opens a study guide from a Problem-tab link, clearing any selected track so the guide owns the view. */
    void openGuide(String id) {
        Object target = id == null ? ALL_GUIDES : GuideCatalog.find(id);
        mutating = true;
        try {
            track.setSelectedItem(ALL_TRACKS);
            guide.setSelectedItem(target);
        } finally {
            mutating = false;
        }
        onCollectionChange.run();
    }

    /** Opens a practice track from a Problem-tab link, clearing any selected guide so the track owns the view. */
    void openTrack(String id) {
        Object target = id == null ? ALL_TRACKS : TrackCatalog.find(id);
        mutating = true;
        try {
            guide.setSelectedItem(ALL_GUIDES);
            track.setSelectedItem(target);
        } finally {
            mutating = false;
        }
        onCollectionChange.run();
    }

    boolean hasActiveFilters() {
        return !search.getText().isBlank()
                || guide.getSelectedIndex() != 0
                || track.getSelectedIndex() != 0
                || topic.getSelectedIndex() != 0
                || difficulty.getSelectedIndex() != 0
                || progress.getSelectedIndex() != 0
                || isSortByRecent();
    }

    void resetAll() {
        if (!hasActiveFilters()) {
            if (!search.getText().isEmpty()) {
                mutating = true;
                try {
                    search.setText("");
                } finally {
                    mutating = false;
                }
            }
            return;
        }
        boolean collectionWasActive = guide.getSelectedIndex() != 0 || track.getSelectedIndex() != 0;
        mutating = true;
        try {
            search.setText("");
            guide.setSelectedIndex(0);
            track.setSelectedIndex(0);
            topic.setSelectedIndex(0);
            difficulty.setSelectedIndex(0);
            progress.setSelectedIndex(0);
            sort.setSelectedIndex(0);
        } finally {
            mutating = false;
        }
        if (collectionWasActive) {
            onCollectionChange.run();
        } else {
            onFilterChange.run();
        }
    }

    /**
     * Clears whichever filters would hide {@code exercise}: the search, topic, difficulty, and progress
     * filters, and the guide or track only when it does not include the exercise.
     */
    void reveal(Exercise exercise) {
        boolean collectionChanged = false;
        mutating = true;
        try {
            search.setText("");
            topic.setSelectedIndex(0);
            difficulty.setSelectedIndex(0);
            progress.setSelectedIndex(0);
            Guide selected = selectedGuide();
            if (selected != null && !selected.exercises().contains(exercise)) {
                guide.setSelectedItem(ALL_GUIDES);
                collectionChanged = true;
            }
            Guide selectedTrack = selectedTrack();
            if (selectedTrack != null && !selectedTrack.exercises().contains(exercise)) {
                track.setSelectedItem(ALL_TRACKS);
                collectionChanged = true;
            }
        } finally {
            mutating = false;
        }
        if (collectionChanged) {
            onCollectionChange.run();
        } else {
            onFilterChange.run();
        }
    }

    void selectDifficulty(String value) {
        difficulty.setSelectedItem(value);
    }

    void selectTopic(String value) {
        topic.setSelectedItem(value);
    }

    void selectProgress(String value) {
        progress.setSelectedItem(value);
    }

    void selectSort(String value) {
        sort.setSelectedItem(value);
    }

    void setSearchText(String value) {
        search.setText(value);
    }

    private boolean matches(Exercise exercise, boolean passed) {
        String query = search.getText().strip().toLowerCase(Locale.ROOT);
        return (topic.getSelectedIndex() == 0 || exercise.topics().contains(topic.getSelectedItem()))
                && (difficulty.getSelectedIndex() == 0 || exercise.difficulty().equals(difficulty.getSelectedItem()))
                && (progress.getSelectedIndex() == 0 || passed == (progress.getSelectedIndex() == 1))
                && (query.isEmpty() || (exercise.title() + " " + String.join(" ", exercise.topics()))
                        .toLowerCase(Locale.ROOT).contains(query));
    }
}
