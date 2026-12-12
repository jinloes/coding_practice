package com.jinloes.behavioral_plugin.state;

import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.openapi.project.Project;
import com.jinloes.behavioral_plugin.catalog.QuestionCatalog;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Persistent project-level progress and interviewer settings for Behavioral Interview Practice.
 */
@Service(Service.Level.PROJECT)
@State(name = "BehavioralPracticeProgress", storages = @Storage("behavioral-practice.xml"))
public final class BehavioralProgress implements PersistentStateComponent<BehavioralProgress.Data> {
    public static final int DEFAULT_TIMEOUT_SECONDS = 120;
    public static final int MIN_TIMEOUT_SECONDS = 15;
    public static final int MAX_TIMEOUT_SECONDS = 600;

    public static final class Data {
        public String selectedQuestion = "";
        public String targetLevel = QuestionCatalog.DEFAULT_LEVEL;
        public Map<String, String> selectedAttempts = new LinkedHashMap<>();
        public Map<String, String> attemptLabels = new LinkedHashMap<>();
        public Map<String, Integer> hintsRevealed = new LinkedHashMap<>();
        public Map<String, String> bestVerdicts = new LinkedHashMap<>();
        public String cliPath = "";
        public String model = "";
        public int timeoutSeconds = DEFAULT_TIMEOUT_SECONDS;
    }

    private Data data = new Data();

    public static BehavioralProgress of(Project project) {
        return project.getService(BehavioralProgress.class);
    }

    @Override
    public @NotNull Data getState() {
        return data;
    }

    @Override
    public void loadState(@NotNull Data state) {
        if (state.bestVerdicts == null) {
            state.bestVerdicts = new LinkedHashMap<>();
        } else {
            state.bestVerdicts.entrySet().removeIf(
                    entry -> entry.getKey() == null || entry.getKey().isBlank()
                            || entry.getValue() == null || !QuestionCatalog.VERDICTS.contains(entry.getValue()));
        }
        if (state.timeoutSeconds < MIN_TIMEOUT_SECONDS || state.timeoutSeconds > MAX_TIMEOUT_SECONDS) {
            state.timeoutSeconds = DEFAULT_TIMEOUT_SECONDS;
        }
        this.data = state;
    }

    public String selectedQuestion() {
        return data.selectedQuestion == null ? "" : data.selectedQuestion;
    }

    public void selectQuestion(String questionId) {
        data.selectedQuestion = questionId == null ? "" : questionId;
    }

    public String targetLevel() {
        return QuestionCatalog.normalizeLevel(data.targetLevel);
    }

    public void setTargetLevel(String level) {
        data.targetLevel = QuestionCatalog.normalizeLevel(level);
    }

    public String selectedAttempt(String questionId) {
        return data.selectedAttempts.getOrDefault(questionId, "");
    }

    public void selectAttempt(String questionId, String attemptId) {
        if (attemptId == null || attemptId.isBlank()) {
            data.selectedAttempts.remove(questionId);
        } else {
            data.selectedAttempts.put(questionId, attemptId);
        }
    }

    public String attemptLabel(String attemptId) {
        return data.attemptLabels.getOrDefault(attemptId, "");
    }

    public void renameAttempt(String attemptId, String label) {
        String normalized = label == null ? "" : label.strip();
        if (normalized.isEmpty()) {
            data.attemptLabels.remove(attemptId);
        } else {
            data.attemptLabels.put(attemptId, normalized);
        }
    }

    public int hintsRevealed(String attemptId) {
        return data.hintsRevealed.getOrDefault(attemptId, 0);
    }

    public int revealNextHint(String attemptId) {
        int next = Math.min(QuestionCatalog.HINT_COUNT, hintsRevealed(attemptId) + 1);
        data.hintsRevealed.put(attemptId, next);
        return next;
    }

    public Map<String, String> bestVerdicts() {
        return Map.copyOf(data.bestVerdicts);
    }

    public void recordVerdict(String questionId, String verdict) {
        if (questionId == null || questionId.isBlank()
                || verdict == null || !QuestionCatalog.VERDICTS.contains(verdict)) {
            return;
        }
        String existing = data.bestVerdicts.get(questionId);
        if (existing == null || QuestionCatalog.verdictRank(verdict) < QuestionCatalog.verdictRank(existing)) {
            data.bestVerdicts.put(questionId, verdict);
        }
    }

    public void clearAttempt(String attemptId) {
        data.attemptLabels.remove(attemptId);
        data.hintsRevealed.remove(attemptId);
    }

    public String cliPath() {
        return data.cliPath == null ? "" : data.cliPath;
    }

    public String model() {
        return data.model == null ? "" : data.model;
    }

    public int timeoutSeconds() {
        return data.timeoutSeconds >= MIN_TIMEOUT_SECONDS && data.timeoutSeconds <= MAX_TIMEOUT_SECONDS
                ? data.timeoutSeconds : DEFAULT_TIMEOUT_SECONDS;
    }

    public void updateInterviewerSettings(String cliPath, String model, int timeoutSeconds) {
        data.cliPath = cliPath == null ? "" : cliPath.strip();
        data.model = model == null ? "" : model.strip();
        data.timeoutSeconds = timeoutSeconds >= MIN_TIMEOUT_SECONDS && timeoutSeconds <= MAX_TIMEOUT_SECONDS
                ? timeoutSeconds : DEFAULT_TIMEOUT_SECONDS;
    }
}
