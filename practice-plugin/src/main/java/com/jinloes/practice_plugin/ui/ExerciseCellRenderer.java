package com.jinloes.practice_plugin.ui;

import com.intellij.icons.AllIcons;
import com.intellij.ui.ColoredListCellRenderer;
import com.intellij.ui.JBColor;
import com.intellij.ui.SimpleTextAttributes;
import com.intellij.util.ui.EmptyIcon;
import com.intellij.util.ui.UIUtil;
import com.jinloes.practice_plugin.catalog.ExerciseCatalog.Exercise;
import com.jinloes.practice_plugin.catalog.TrackRecency.Level;
import com.jinloes.practice_plugin.catalog.TrackRecency.Recency;
import org.jetbrains.annotations.NotNull;

import javax.swing.JList;
import java.awt.Color;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/** Catalog rows: a passed check mark, the title, a colored difficulty, optional recency, and the topic. */
final class ExerciseCellRenderer extends ColoredListCellRenderer<Exercise> {
    private static final Map<String, JBColor> DIFFICULTY_COLORS = Map.of(
            "Easy", new JBColor(new Color(0x067D5B), new Color(0x6CD173)),
            "Medium", new JBColor(new Color(0xA35C00), new Color(0xE0A83E)),
            "Hard", new JBColor(new Color(0xC92A2A), new Color(0xF06C6C)));
    private static final Map<Level, JBColor> RECENCY_COLORS = Map.of(
            Level.HIGH, DIFFICULTY_COLORS.get("Easy"),
            Level.MEDIUM, DIFFICULTY_COLORS.get("Medium"),
            Level.LOW, DIFFICULTY_COLORS.get("Hard"));

    private final Supplier<Set<String>> passed;
    private final Supplier<Recency> recency;

    ExerciseCellRenderer(Supplier<Set<String>> passed, Supplier<Recency> recency) {
        this.passed = passed;
        this.recency = recency;
    }

    static JBColor difficultyColor(String difficulty) {
        return DIFFICULTY_COLORS.getOrDefault(difficulty, JBColor.GRAY);
    }

    @Override
    protected void customizeCellRenderer(
            @NotNull JList<? extends Exercise> list, Exercise exercise, int index, boolean selected, boolean focus
    ) {
        if (exercise == null) {
            return;
        }
        boolean done = passed.get().contains(exercise.id());
        setIcon(done ? AllIcons.RunConfigurations.TestPassed : EmptyIcon.ICON_16);
        append(exercise.title());
        append("  " + exercise.difficulty(),
                new SimpleTextAttributes(SimpleTextAttributes.STYLE_PLAIN, difficultyColor(exercise.difficulty())));
        Recency activeRecency = recency.get();
        Level recencyLevel = activeRecency == null ? null : activeRecency.levelOf(exercise.id());
        if (recencyLevel != null) {
            append("  " + recencyLevel.label(),
                    new SimpleTextAttributes(SimpleTextAttributes.STYLE_PLAIN,
                            RECENCY_COLORS.getOrDefault(recencyLevel, JBColor.GRAY)));
        }
        append("  " + exercise.topicSummary(),
                new SimpleTextAttributes(SimpleTextAttributes.STYLE_PLAIN, UIUtil.getContextHelpForeground()));
        setToolTipText(done ? "Passed a full check before" : null);
    }
}
