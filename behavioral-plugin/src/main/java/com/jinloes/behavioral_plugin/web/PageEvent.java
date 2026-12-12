package com.jinloes.behavioral_plugin.web;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.util.Optional;

/**
 * Events sent from the bundled behavioral tool-window page back to the IntelliJ controller.
 */
public sealed interface PageEvent {
    record SelectQuestion(String id) implements PageEvent {}
    record NewAttempt(String questionId) implements PageEvent {}
    record SelectAttempt(String attemptId) implements PageEvent {}
    record OpenAttempt(String attemptId) implements PageEvent {}
    record DeleteAttempt(String attemptId) implements PageEvent {}
    record RenameAttempt(String attemptId, String label) implements PageEvent {}
    record RevealHint(String attemptId) implements PageEvent {}
    record RequestFeedback(String attemptId) implements PageEvent {}
    record SubmitFollowUp(String attemptId, String answers) implements PageEvent {}
    record SelectLevel(String level) implements PageEvent {}
    record CancelFeedback() implements PageEvent {}
    record OpenSettings() implements PageEvent {}

    static Optional<PageEvent> parse(String json) {
        if (json == null || json.isBlank()) {
            return Optional.empty();
        }
        JsonObject obj;
        try {
            obj = JsonParser.parseString(json).getAsJsonObject();
        } catch (JsonParseException | IllegalStateException exception) {
            return Optional.empty();
        }
        String type = str(obj, "type");
        return switch (type) {
            case "selectQuestion" -> nonBlank(obj, "id").map(SelectQuestion::new);
            case "newAttempt" -> nonBlank(obj, "id").map(NewAttempt::new);
            case "selectAttempt" -> nonBlank(obj, "id").map(SelectAttempt::new);
            case "openAttempt" -> nonBlank(obj, "id").map(OpenAttempt::new);
            case "deleteAttempt" -> nonBlank(obj, "id").map(DeleteAttempt::new);
            case "renameAttempt" -> nonBlank(obj, "id").map(id -> new RenameAttempt(id, str(obj, "label")));
            case "revealHint" -> nonBlank(obj, "id").map(RevealHint::new);
            case "requestFeedback" -> nonBlank(obj, "id").map(RequestFeedback::new);
            case "submitFollowUp" -> nonBlank(obj, "id").map(id -> new SubmitFollowUp(id, str(obj, "answers")));
            case "selectLevel" -> nonBlank(obj, "level").map(SelectLevel::new);
            case "cancelFeedback" -> Optional.of(new CancelFeedback());
            case "openSettings" -> Optional.of(new OpenSettings());
            default -> Optional.empty();
        };
    }

    private static String str(JsonObject obj, String field) {
        return obj.has(field) && obj.get(field).isJsonPrimitive() ? obj.get(field).getAsString() : "";
    }

    private static Optional<String> nonBlank(JsonObject obj, String field) {
        String value = str(obj, field);
        return value.isBlank() ? Optional.empty() : Optional.of(value);
    }
}
