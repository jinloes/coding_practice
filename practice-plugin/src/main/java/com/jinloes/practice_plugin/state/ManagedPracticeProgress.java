package com.jinloes.practice_plugin.state;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.RoamingType;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.jinloes.practice_plugin.run.CheckResult;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service(Service.Level.APP)
@State(name = "AlgorithmPracticeManaged", storages = @Storage(
        value = "algorithm-practice-managed.xml", roamingType = RoamingType.DISABLED))
public final class ManagedPracticeProgress implements PersistentStateComponent<ManagedPracticeProgress.Data> {
    public static final int DEFAULT_TEST_SECONDS = 5;
    public static final int MIN_TEST_SECONDS = 1;
    public static final int MAX_TEST_SECONDS = 300;
    public static final int DEFAULT_SUITE_SECONDS = 60;
    public static final int MIN_SUITE_SECONDS = 1;
    public static final int MAX_SUITE_SECONDS = 1800;
    public static final int DEFAULT_HEAP_MB = 256;
    public static final int MIN_HEAP_MB = 64;
    public static final int MAX_HEAP_MB = 2048;
    public static final int DEFAULT_COACH_TIMEOUT_SECONDS = 120;
    public static final int MIN_COACH_TIMEOUT_SECONDS = 15;
    public static final int MAX_COACH_TIMEOUT_SECONDS = 600;
    public static final int MAX_COACH_TURNS = 20;
    public static final int MAX_COACH_TURN_CHARS = 16_000;

    public static final class Data {
        public Map<String, Entry> attempts = new LinkedHashMap<>();
        public Map<String, String> selectedAttempts = new LinkedHashMap<>();
        public Map<String, String> legacyMappings = new LinkedHashMap<>();
        public int testSeconds = DEFAULT_TEST_SECONDS;
        public int suiteSeconds = DEFAULT_SUITE_SECONDS;
        public int heapMb = DEFAULT_HEAP_MB;
        public String coachCliPath = "";
        public String coachModel = "";
        public int coachTimeoutSeconds = DEFAULT_COACH_TIMEOUT_SECONDS;
        public boolean coachAutoAnalyzeComplexity;
    }

    public static final class CoachTurn {
        public String role = "";
        public String text = "";
        public String createdAt = "";

        public CoachTurn() {
        }

        public CoachTurn(String role, String text, String createdAt) {
            this.role = role;
            this.text = text;
            this.createdAt = createdAt;
        }
    }

    public static final class Entry {
        public String exerciseId = "";
        public String revision = "1";
        public String status = CheckResult.Status.NOT_RUN.name();
        public String checkedFingerprint = "";
        public String checkedAt = "";
        public String lastPassedAt = "";
        public String details = "";
        public String complexity = "";
        public int hintsRevealed;
        public int tests;
        public int failures;
        public List<CoachTurn> coachHistory = new ArrayList<>();
        public String aiComplexityFingerprint = "";
        public String aiComplexityTime = "";
        public String aiComplexitySpace = "";
        public boolean aiComplexityTimeMatches;
        public boolean aiComplexitySpaceMatches;
        public String aiComplexitySummary = "";
        public String aiComplexityModel = "";
    }

    private Data data = new Data();

    public static ManagedPracticeProgress get() {
        return ApplicationManager.getApplication().getService(ManagedPracticeProgress.class);
    }

    @Override
    public Data getState() {
        return data;
    }

    @Override
    public void loadState(Data state) {
        if (state.attempts == null) {
            state.attempts = new LinkedHashMap<>();
        }
        if (state.selectedAttempts == null) {
            state.selectedAttempts = new LinkedHashMap<>();
        }
        if (state.legacyMappings == null) {
            state.legacyMappings = new LinkedHashMap<>();
        }
        if (state.coachCliPath == null) {
            state.coachCliPath = "";
        }
        if (state.coachModel == null) {
            state.coachModel = "";
        }
        if (!validCoachTimeout(state.coachTimeoutSeconds)) {
            state.coachTimeoutSeconds = DEFAULT_COACH_TIMEOUT_SECONDS;
        }
        if (state.testSeconds < MIN_TEST_SECONDS || state.testSeconds > MAX_TEST_SECONDS) {
            state.testSeconds = DEFAULT_TEST_SECONDS;
        }
        if (state.suiteSeconds < MIN_SUITE_SECONDS || state.suiteSeconds > MAX_SUITE_SECONDS) {
            state.suiteSeconds = DEFAULT_SUITE_SECONDS;
        }
        if (state.heapMb < MIN_HEAP_MB || state.heapMb > MAX_HEAP_MB) {
            state.heapMb = DEFAULT_HEAP_MB;
        }
        for (Entry entry : state.attempts.values()) {
            if (entry.coachHistory == null) {
                entry.coachHistory = new ArrayList<>();
            } else {
                normalizeCoachHistory(entry.coachHistory);
            }
            entry.aiComplexityFingerprint = Objects.requireNonNullElse(entry.aiComplexityFingerprint, "");
            entry.aiComplexityTime = Objects.requireNonNullElse(entry.aiComplexityTime, "");
            entry.aiComplexitySpace = Objects.requireNonNullElse(entry.aiComplexitySpace, "");
            entry.aiComplexitySummary = Objects.requireNonNullElse(entry.aiComplexitySummary, "");
            entry.aiComplexityModel = Objects.requireNonNullElse(entry.aiComplexityModel, "");
        }
        data = state;
    }

    private static void normalizeCoachHistory(List<CoachTurn> history) {
        while (history.size() > MAX_COACH_TURNS) {
            history.remove(0);
        }
        for (CoachTurn turn : history) {
            turn.role = turn.role == null ? "" : turn.role;
            turn.createdAt = turn.createdAt == null ? "" : turn.createdAt;
            if (turn.text == null) {
                turn.text = "";
            } else if (turn.text.length() > MAX_COACH_TURN_CHARS) {
                turn.text = turn.text.substring(0, MAX_COACH_TURN_CHARS);
            }
        }
    }

    public Entry entry(String attemptId, String exerciseId) {
        Entry entry = data.attempts.computeIfAbsent(attemptId, ignored -> {
            Entry created = new Entry();
            created.exerciseId = exerciseId;
            return created;
        });
        if (!entry.exerciseId.equals(exerciseId)) {
            throw new IllegalArgumentException("Attempt is already associated with another exercise.");
        }
        return entry;
    }

    /** Exercises with at least one attempt that has ever passed a full check. Derived, not stored. */
    public Set<String> passedExerciseIds() {
        return data.attempts.values().stream()
                .filter(entry -> !entry.lastPassedAt.isEmpty())
                .map(entry -> entry.exerciseId)
                .collect(Collectors.toUnmodifiableSet());
    }

    public void record(String attemptId, String exerciseId, String fingerprint, CheckResult result) {
        Entry entry = entry(attemptId, exerciseId);
        boolean codeChanged = !entry.checkedFingerprint.isEmpty() && !entry.checkedFingerprint.equals(fingerprint);
        entry.checkedFingerprint = fingerprint;
        entry.checkedAt = Instant.now().toString();
        entry.status = result.status().name();
        entry.details = result.details();
        if (!result.complexity().isBlank()) {
            entry.complexity = result.complexity();
        }
        entry.tests = result.tests();
        entry.failures = result.failures();
        if (result.status() == CheckResult.Status.PASSED) {
            entry.lastPassedAt = entry.checkedAt;
        }
        if (codeChanged
                && result.status() != CheckResult.Status.CANCELLED
                && result.status() != CheckResult.Status.RUNNER_ERROR) {
            entry.coachHistory.clear();
            clearAiComplexity(entry);
        }
    }

    public void recordAiComplexity(
            String attemptId,
            String exerciseId,
            String fingerprint,
            String time,
            String space,
            boolean timeMatches,
            boolean spaceMatches,
            String summary,
            String model) {
        Entry entry = entry(attemptId, exerciseId);
        entry.aiComplexityFingerprint = Objects.requireNonNullElse(fingerprint, "");
        entry.aiComplexityTime = Objects.requireNonNullElse(time, "");
        entry.aiComplexitySpace = Objects.requireNonNullElse(space, "");
        entry.aiComplexityTimeMatches = timeMatches;
        entry.aiComplexitySpaceMatches = spaceMatches;
        entry.aiComplexitySummary = Objects.requireNonNullElse(summary, "");
        entry.aiComplexityModel = Objects.requireNonNullElse(model, "");
    }

    private static void clearAiComplexity(Entry entry) {
        entry.aiComplexityFingerprint = "";
        entry.aiComplexityTime = "";
        entry.aiComplexitySpace = "";
        entry.aiComplexityTimeMatches = false;
        entry.aiComplexitySpaceMatches = false;
        entry.aiComplexitySummary = "";
        entry.aiComplexityModel = "";
    }

    public String importedAttempt(String legacyRoot, String legacyAttemptId) {
        return data.legacyMappings.get(legacyKey(legacyRoot, legacyAttemptId));
    }

    public void recordImport(String legacyRoot, String legacyAttemptId, String managedAttemptId) {
        data.legacyMappings.putIfAbsent(legacyKey(legacyRoot, legacyAttemptId), managedAttemptId);
    }

    public static boolean validLimits(int testSeconds, int suiteSeconds, int heapMb) {
        return testSeconds >= 1 && testSeconds <= 300
                && suiteSeconds >= testSeconds && suiteSeconds <= 1800
                && heapMb >= 64 && heapMb <= 2048;
    }

    public boolean hasDefaultLimits() {
        return data.testSeconds == DEFAULT_TEST_SECONDS
                && data.suiteSeconds == DEFAULT_SUITE_SECONDS
                && data.heapMb == DEFAULT_HEAP_MB;
    }

    public void validateLimits() {
        if (!validLimits(data.testSeconds, data.suiteSeconds, data.heapMb)) {
            throw new IllegalArgumentException(
                    "Use 1-300 seconds per test, at least that long and at most 1800 seconds per suite, and 64-2048 MiB.");
        }
    }

    public static boolean validCoachTimeout(int timeoutSeconds) {
        return timeoutSeconds >= MIN_COACH_TIMEOUT_SECONDS && timeoutSeconds <= MAX_COACH_TIMEOUT_SECONDS;
    }

    public void appendCoachTurn(String attemptId, String exerciseId, String role, String text) {
        Entry entry = entry(attemptId, exerciseId);
        String bounded = text.length() > MAX_COACH_TURN_CHARS
                ? text.substring(0, MAX_COACH_TURN_CHARS)
                : text;
        entry.coachHistory.add(new CoachTurn(role, bounded, Instant.now().toString()));
        while (entry.coachHistory.size() > MAX_COACH_TURNS) {
            entry.coachHistory.remove(0);
        }
    }

    public void clearCoachHistory(String attemptId, String exerciseId) {
        entry(attemptId, exerciseId).coachHistory.clear();
    }

    public List<CoachTurn> coachHistory(String attemptId, String exerciseId) {
        return List.copyOf(entry(attemptId, exerciseId).coachHistory);
    }

    private static String legacyKey(String legacyRoot, String legacyAttemptId) {
        return legacyRoot + "\n" + legacyAttemptId;
    }
}
