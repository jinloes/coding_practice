package com.jinloes.behavioral_plugin.workspace;

import com.intellij.openapi.diagnostic.Logger;
import com.jinloes.behavioral_plugin.catalog.QuestionCatalog;
import com.jinloes.behavioral_plugin.interview.InterviewFeedback;
import com.jinloes.plugin_common.platform.OwnedDirectory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Manages learner behavioral story attempts stored under {@code .behavioral-practice/<questionId>/<attemptId>/}
 * inside the open project, using {@link OwnedDirectory} for symlink-safe deletion.
 */
public final class StoryWorkspace {
    public static final String ROOT_DIR = ".behavioral-practice";
    public static final String STORY_FILE = "story.md";
    public static final String FEEDBACK_DIR = "feedback";
    static final String MARKER = ".behavioral-practice-marker";

    private static final Logger LOG = Logger.getInstance(StoryWorkspace.class);
    private static final DateTimeFormatter ID_TIME =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss").withZone(ZoneOffset.UTC);

    private final Path rootDir;

    public record Attempt(String id, Path directory, Path storyFile, Instant createdAt) {
        public Attempt {
            id = Objects.requireNonNull(id, "id");
            directory = Objects.requireNonNull(directory, "directory");
            storyFile = Objects.requireNonNull(storyFile, "storyFile");
            createdAt = Objects.requireNonNull(createdAt, "createdAt");
        }
    }

    public StoryWorkspace(Path projectRoot) {
        this.rootDir = Objects.requireNonNull(projectRoot, "projectRoot")
                .resolve(ROOT_DIR).toAbsolutePath().normalize();
    }

    public Path rootDir() {
        return rootDir;
    }

    public Attempt createAttempt(String questionId) throws IOException {
        validateId(questionId, "questionId");
        OwnedDirectory questionOwned = ownedFor(questionId);
        Instant now = Instant.now();
        String attemptId = ID_TIME.format(now) + "-" + UUID.randomUUID().toString().substring(0, 6);
        Path attemptDir = questionOwned.resolve(attemptId);
        questionOwned.create(attemptDir, "question=" + questionId + "\n");
        Path storyFile = attemptDir.resolve(STORY_FILE);
        String header = "# " + QuestionCatalog.find(questionId).title() + "\n\n" + QuestionCatalog.storyTemplate();
        Files.writeString(storyFile, header, StandardCharsets.UTF_8);
        return new Attempt(attemptId, attemptDir, storyFile, now);
    }

    public List<Attempt> attempts(String questionId) throws IOException {
        validateId(questionId, "questionId");
        Path questionDir = rootDir.resolve(questionId);
        if (!Files.isDirectory(questionDir)) {
            return List.of();
        }
        List<Attempt> result = new ArrayList<>();
        try (Stream<Path> entries = Files.list(questionDir)) {
            for (Path dir : entries.toList()) {
                Path story = dir.resolve(STORY_FILE);
                if (Files.isDirectory(dir) && Files.isRegularFile(story)) {
                    String id = dir.getFileName().toString();
                    Instant created = parseCreatedAt(id, dir);
                    result.add(new Attempt(id, dir, story, created));
                }
            }
        }
        result.sort(Comparator.comparing(Attempt::createdAt).thenComparing(Attempt::id));
        return List.copyOf(result);
    }

    public String readStory(String questionId, String attemptId) throws IOException {
        Path story = attemptDir(questionId, attemptId).resolve(STORY_FILE);
        return Files.readString(story, StandardCharsets.UTF_8);
    }

    public String fingerprint(String questionId, String attemptId) throws IOException {
        byte[] content = Files.readAllBytes(attemptDir(questionId, attemptId).resolve(STORY_FILE));
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(content);
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }

    public void saveFeedback(String questionId, String attemptId, InterviewFeedback.Stored stored) throws IOException {
        Path feedbackDir = attemptDir(questionId, attemptId).resolve(FEEDBACK_DIR);
        Files.createDirectories(feedbackDir);
        String fileName = ID_TIME.format(Instant.now()) + "-" + UUID.randomUUID().toString().substring(0, 6) + ".json";
        Path target = feedbackDir.resolve(fileName);
        Path tmp = Files.createTempFile(feedbackDir, ".feedback-", ".tmp");
        try {
            Files.writeString(tmp, stored.toJson(), StandardCharsets.UTF_8);
            try {
                Files.move(tmp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException fallback) {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | RuntimeException exception) {
            Files.deleteIfExists(tmp);
            throw exception;
        }
    }

    public List<InterviewFeedback.Stored> feedbackHistory(String questionId, String attemptId) throws IOException {
        Path feedbackDir = attemptDir(questionId, attemptId).resolve(FEEDBACK_DIR);
        if (!Files.isDirectory(feedbackDir)) {
            return List.of();
        }
        List<Path> files;
        try (Stream<Path> entries = Files.list(feedbackDir)) {
            files = entries
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".json"))
                    .sorted(Comparator.comparing((Path p) -> p.getFileName().toString()).reversed())
                    .toList();
        }
        List<InterviewFeedback.Stored> history = new ArrayList<>(files.size());
        for (Path file : files) {
            try {
                history.add(InterviewFeedback.Stored.fromJson(Files.readString(file, StandardCharsets.UTF_8)));
            } catch (IOException | RuntimeException exception) {
                LOG.warn("Skipping unreadable behavioral feedback file " + file, exception);
            }
        }
        return List.copyOf(history);
    }

    private static Instant parseCreatedAt(String attemptId, Path dir) throws IOException {
        if (attemptId.length() >= 15) {
            try {
                return ID_TIME.parse(attemptId.substring(0, 15), Instant::from);
            } catch (RuntimeException ignored) {
                // Fall back to directory mtime for legacy or custom IDs.
            }
        }
        return Files.getLastModifiedTime(dir).toInstant();
    }

    public void deleteAttempt(String questionId, String attemptId) throws IOException {
        Path dir = attemptDir(questionId, attemptId);
        if (Files.exists(dir)) {
            ownedFor(questionId).deleteTree(dir);
        }
    }

    public Path attemptDir(String questionId, String attemptId) {
        validateId(questionId, "questionId");
        validateId(attemptId, "attemptId");
        return rootDir.resolve(questionId).resolve(attemptId);
    }

    private OwnedDirectory ownedFor(String questionId) {
        return OwnedDirectory.under(rootDir.resolve(questionId), MARKER);
    }

    private static void validateId(String id, String name) {
        if (id == null || id.isBlank() || id.contains("/") || id.contains("\\") || id.contains("..")) {
            throw new IllegalArgumentException("Invalid " + name + ": " + id);
        }
    }
}
