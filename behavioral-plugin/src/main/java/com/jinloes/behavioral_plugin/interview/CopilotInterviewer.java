package com.jinloes.behavioral_plugin.interview;

import com.intellij.execution.ExecutionException;
import com.intellij.execution.configurations.GeneralCommandLine;
import com.intellij.execution.configurations.PathEnvironmentVariableUtil;
import com.intellij.execution.process.KillableProcessHandler;
import com.intellij.execution.process.ProcessEvent;
import com.intellij.execution.process.ProcessListener;
import com.intellij.execution.process.ProcessOutputTypes;
import com.intellij.openapi.application.PathManager;
import com.intellij.openapi.util.Key;
import com.intellij.util.EnvironmentUtil;
import com.jinloes.plugin_common.platform.OwnedDirectory;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;

/**
 * Runs the GitHub Copilot CLI as a behavioral mock interviewer with every tool disabled.
 * The prompt is passed on stdin in a fresh empty plugin-owned directory; never adds allow-tool flags.
 */
public final class CopilotInterviewer {
    public static final String NO_TOOLS = "practice_no_tools";
    public static final int MAX_OUTPUT_BYTES = 512 * 1024;
    public static final int LIST_TIMEOUT_SECONDS = 20;
    static final String MARKER = ".behavioral-interviewer";
    static final List<String> LIST_ARGUMENTS = List.of("--no-custom-instructions", "--disable-builtin-mcps");
    private static final long POLL_MILLIS = 100;
    private static final AtomicBoolean RUNNING = new AtomicBoolean();

    private final OwnedDirectory runs;
    private final List<String> commandPrefix;
    private final String executableName;
    private final long pollMillis;

    public record Settings(String cliPath, String model, int timeoutSeconds) {
    }

    public static final class InterviewException extends Exception {
        public InterviewException(String message) {
            super(message);
        }
    }

    public CopilotInterviewer() {
        this(Path.of(PathManager.getSystemPath()).resolve("behavioral-practice").resolve("interviewer"),
                List.of(), "copilot", POLL_MILLIS);
    }

    CopilotInterviewer(Path base, List<String> commandPrefix, String executableName, long pollMillis) {
        this.runs = OwnedDirectory.under(base, MARKER);
        this.commandPrefix = List.copyOf(commandPrefix);
        this.executableName = executableName;
        this.pollMillis = pollMillis;
    }

    /** The exact CLI argument list. Never add allow-tool flags here: the review must stay tool-free. */
    public static List<String> arguments(String executable, String model) {
        List<String> args = new ArrayList<>(List.of(
                executable, "-s", "--no-custom-instructions", "--disable-builtin-mcps",
                "--available-tools=" + NO_TOOLS, "--no-ask-user"));
        if (model != null && !model.isBlank()) {
            args.add("--model=" + model.strip());
        }
        return List.copyOf(args);
    }

    public String review(String prompt, Settings settings, BooleanSupplier cancelled) throws InterviewException {
        if (!RUNNING.compareAndSet(false, true)) {
            throw new InterviewException("An interviewer review is already running.");
        }
        Path runDir = null;
        KillableProcessHandler handler = null;
        try {
            String executable = resolveExecutable(settings.cliPath());
            runDir = runs.resolve("run-" + UUID.randomUUID());
            runs.create(runDir, "owner=behavioral-interviewer\n");

            List<String> command = new ArrayList<>(commandPrefix);
            command.addAll(arguments(executable, settings.model()));
            GeneralCommandLine cmd = new GeneralCommandLine(command)
                    .withWorkDirectory(runDir.toFile())
                    .withCharset(StandardCharsets.UTF_8)
                    .withEnvironment(EnvironmentUtil.getEnvironmentMap());

            handler = new KillableProcessHandler(cmd);
            StringBuffer stdout = new StringBuffer();
            StringBuffer stderr = new StringBuffer();
            handler.addProcessListener(new ProcessListener() {
                @Override
                public void onTextAvailable(ProcessEvent event, Key outputType) {
                    String text = event.getText();
                    if (outputType == ProcessOutputTypes.STDOUT && stdout.length() < MAX_OUTPUT_BYTES) {
                        stdout.append(text);
                    } else if (outputType == ProcessOutputTypes.STDERR && stderr.length() < MAX_OUTPUT_BYTES) {
                        stderr.append(text);
                    }
                }
            });
            handler.startNotify();
            OutputStream processInput = handler.getProcessInput();
            Thread stdinWriter = new Thread(() -> {
                try (OutputStream stdin = processInput) {
                    stdin.write(prompt.getBytes(StandardCharsets.UTF_8));
                    stdin.flush();
                } catch (IOException ignored) {
                    // Process may exit early (for example auth error); exit code/stderr reports the cause.
                }
            }, "behavioral-copilot-stdin");
            stdinWriter.setDaemon(true);
            stdinWriter.start();

            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(Math.max(10, settings.timeoutSeconds()));
            while (!handler.isProcessTerminated()) {
                if (Thread.currentThread().isInterrupted()) {
                    terminate(handler);
                    throw new InterviewException("Review interrupted.");
                }
                if (cancelled.getAsBoolean()) {
                    terminate(handler);
                    throw new InterviewException("Review cancelled.");
                }
                if (System.nanoTime() > deadline) {
                    terminate(handler);
                    throw new InterviewException("Copilot CLI timed out after " + settings.timeoutSeconds() + "s.");
                }
                Thread.sleep(pollMillis);
            }
            handler.waitFor(2_000);
            Integer exitCode = handler.getExitCode();
            if (exitCode == null || exitCode != 0) {
                String err = stderr.toString().strip();
                throw new InterviewException("Copilot CLI failed (exit " + exitCode + ")"
                        + (err.isEmpty() ? "." : ": " + err));
            }
            return stdout.toString();
        } catch (ExecutionException | IOException exception) {
            throw new InterviewException("Could not run Copilot CLI: " + exception.getMessage());
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            terminate(handler);
            throw new InterviewException("Review interrupted.");
        } finally {
            terminate(handler);
            RUNNING.set(false);
            if (runDir != null) {
                try {
                    runs.deleteTree(runDir);
                } catch (IOException ignored) {
                    // Best-effort cleanup of temp run directory.
                }
            }
        }
    }

    private static void terminate(KillableProcessHandler handler) {
        if (handler == null || handler.isProcessTerminated()) {
            return;
        }
        Process process = handler.getProcess();
        process.descendants().forEach(ProcessHandle::destroyForcibly);
        process.destroyForcibly();
        boolean wasInterrupted = Thread.interrupted();
        try {
            handler.waitFor(2_000);
        } finally {
            if (wasInterrupted) {
                Thread.currentThread().interrupt();
            }
        }
    }

    String resolveExecutable(String configured) throws InterviewException {
        if (configured != null && !configured.isBlank()) {
            Path path;
            try {
                path = Path.of(configured.strip());
            } catch (InvalidPathException invalid) {
                throw new InterviewException("Invalid Copilot CLI path: " + configured.strip());
            }
            Path normalized = path.toAbsolutePath().normalize();
            if (Files.isRegularFile(normalized)) {
                return normalized.toString();
            }
            throw new InterviewException("Copilot CLI was not found at " + path);
        }
        File found = PathEnvironmentVariableUtil.findExecutableInPathOnAnyOS(executableName);
        if (found != null && found.isFile()) {
            return found.getAbsolutePath();
        }
        throw new InterviewException("Could not find '" + executableName
                + "' on PATH. Configure the path in Interviewer settings.");
    }
}
