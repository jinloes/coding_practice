package com.jinloes.practice_plugin.workspace;

import com.intellij.ProjectTopics;
import com.intellij.execution.ExecutionException;
import com.intellij.execution.RunManager;
import com.intellij.execution.RunnerAndConfigurationSettings;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.module.JavaModuleType;
import com.intellij.openapi.module.Module;
import com.intellij.openapi.module.ModuleManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.projectRoots.JavaSdk;
import com.intellij.openapi.projectRoots.JavaSdkVersion;
import com.intellij.openapi.projectRoots.ProjectJdkTable;
import com.intellij.openapi.projectRoots.Sdk;
import com.intellij.openapi.roots.CompilerModuleExtension;
import com.intellij.openapi.roots.LanguageLevelModuleExtension;
import com.intellij.openapi.roots.ModifiableRootModel;
import com.intellij.openapi.roots.ModuleRootEvent;
import com.intellij.openapi.roots.ModuleRootListener;
import com.intellij.openapi.roots.ModuleRootManager;
import com.intellij.openapi.roots.OrderRootType;
import com.intellij.openapi.roots.ProjectRootManager;
import com.intellij.openapi.roots.libraries.Library;
import com.intellij.openapi.roots.libraries.LibraryTable;
import com.intellij.openapi.util.io.FileUtil;
import com.intellij.openapi.vfs.JarFileSystem;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VfsUtilCore;
import com.intellij.openapi.vfs.VirtualFileManager;
import com.intellij.pom.java.LanguageLevel;
import com.jinloes.practice_plugin.catalog.ExampleLibraries;
import com.jinloes.practice_plugin.catalog.ExerciseCatalog;
import com.jinloes.practice_plugin.platform.Os;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.BiFunction;

@Service(Service.Level.PROJECT)
public final class PracticeModuleWorkspace implements Disposable {
    private static final String OWNED_SDK_PREFIX = "Algorithm Practice IDE JDK ";
    private static final String EXAMPLE_LIBRARY = "algorithm-practice-example-libraries";
    private final Project project;
    private final GeneratedDirectories generated;
    private final CompilerLauncher compilerLauncher;
    private final long compileTimeoutSeconds;
    private final Set<RunnerAndConfigurationSettings> temporaryConfigurations = new LinkedHashSet<>();
    private final Map<String, Module> modules = new LinkedHashMap<>();
    private Sdk sdk;
    private Sdk ownedFallbackSdk;

    public PracticeModuleWorkspace(Project project) {
        this(project, PracticeModuleWorkspace::launchCompiler, 30);
    }

    PracticeModuleWorkspace(Project project, CompilerLauncher compilerLauncher, long compileTimeoutSeconds) {
        this.project = project;
        generated = new GeneratedDirectories(project);
        this.compilerLauncher = compilerLauncher;
        this.compileTimeoutSeconds = compileTimeoutSeconds;
        project.getMessageBus().connect(this).subscribe(ProjectTopics.PROJECT_ROOTS, new ModuleRootListener() {
            @Override
            public void rootsChanged(ModuleRootEvent event) {
                Sdk projectSdk = ProjectRootManager.getInstance(project).getProjectSdk();
                if (isUsableJavaSdk(projectSdk)) {
                    ApplicationManager.getApplication().invokeLater(
                            PracticeModuleWorkspace.this::syncOpenModulesToProjectSdk,
                            project.getDisposed());
                }
            }
        });
    }

    @FunctionalInterface
    interface CompilerLauncher {
        Process start(List<String> command, Path diagnostics) throws IOException;
    }

    public static PracticeModuleWorkspace get(Project project) {
        return project.getService(PracticeModuleWorkspace.class);
    }

    public synchronized Module open(ManagedPracticeWorkspace.Attempt attempt) throws ExecutionException {
        sdk = selectSdk();
        Module current = modules.get(attempt.id());
        if (current != null && !current.isDisposed()) {
            syncModuleSdk(current, sdk);
            return current;
        }
        try {
            Path output = generated.base(GeneratedDirectories.MODULE_OUTPUT).resolve(attempt.id()).normalize();
            generated.createMarked(output, "output", attempt.id());
            ApplicationManager.getApplication().runWriteAction(() -> {
                Module module = ModuleManager.getInstance(project).newNonPersistentModule(
                        moduleName(attempt.id()), JavaModuleType.getModuleType().getId());
                var model = ModuleRootManager.getInstance(module).getModifiableModel();
                var contentRoot = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(attempt.directory());
                var sourceRoot = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(
                        attempt.solution().getParent().getParent().getParent().getParent());
                if (contentRoot == null || sourceRoot == null) {
                    model.dispose();
                    ModuleManager.getInstance(project).disposeModule(module);
                    throw new IllegalArgumentException("Managed attempt roots are unavailable in the IDE.");
                }
                var entry = model.addContentEntry(contentRoot);
                entry.addSourceFolder(sourceRoot, false);
                model.setSdk(sdk);
                CompilerModuleExtension compiler = model.getModuleExtension(CompilerModuleExtension.class);
                compiler.inheritCompilerOutputPath(false);
                compiler.setCompilerOutputPath(VfsUtilCore.pathToUrl(output.toString()));
                compiler.setCompilerOutputPathForTests(VfsUtilCore.pathToUrl(output.resolve("test").toString()));
                LanguageLevelModuleExtension language = model.getModuleExtension(LanguageLevelModuleExtension.class);
                language.setLanguageLevel(LanguageLevel.JDK_21);
                model.commit();
                modules.put(attempt.id(), module);
            });
            VerificationWorkspace.cleanupAbandoned();
            generated.cleanupAbandoned(GeneratedDirectories.HARNESSES, false);
            generated.cleanupAbandoned(GeneratedDirectories.MODULE_OUTPUT, false);
            return modules.get(attempt.id());
        } catch (IOException | IllegalArgumentException exception) {
            throw new ExecutionException("Cannot prepare the managed Java module: " + exception.getMessage(), exception);
        }
    }

    public synchronized Path prepareExampleHarness(
            ManagedPracticeWorkspace.Attempt attempt,
            ExerciseCatalog.Exercise exercise
    ) throws ExecutionException {
        Module module = open(attempt);
        Path harness = generated.base(GeneratedDirectories.HARNESSES).resolve(attempt.id()).normalize();
        try {
            if (Files.exists(harness, LinkOption.NOFOLLOW_LINKS)) {
                generated.deleteTree(harness);
            }
            generated.createMarked(harness, "harness", attempt.id());
            Path sourceRoot = harness.resolve("src");
            List<Path> libraries = ExampleLibraries.extractTo(harness.resolve("libs"));
            Path runner = sourceRoot.resolve("com/jinloes/practice/ExampleRunner.java");
            Files.createDirectories(runner.getParent());
            Files.writeString(runner, ExerciseCatalog.resource(exercise, "ExampleRunner.java"),
                    StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
            ApplicationManager.getApplication().runWriteAction(() ->
                    attachHarnessRoots(ModuleRootManager.getInstance(module).getModifiableModel(),
                            harness, sourceRoot, libraries));
            return runner;
        } catch (IOException | IllegalArgumentException exception) {
            throw new ExecutionException("Cannot prepare the generated example runner: "
                    + exception.getMessage(), exception);
        }
    }

    static void attachHarnessRoots(ModifiableRootModel model, Path harness, Path sourceRoot, List<Path> libraries) {
        var root = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(harness);
        var source = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(sourceRoot);
        if (root == null || source == null) {
            model.dispose();
            throw new IllegalArgumentException("Generated example runner is unavailable in the IDE.");
        }
        var entry = model.addContentEntry(root);
        entry.addSourceFolder(source, false);
        attachExampleLibraries(model, libraries);
        model.commit();
    }

    public synchronized void clearExampleHarness(ManagedPracticeWorkspace.Attempt attempt) {
        Path harness = generated.base(GeneratedDirectories.HARNESSES).resolve(attempt.id()).normalize();
        Module module = modules.get(attempt.id());
        if (module != null && !module.isDisposed()) {
            ApplicationManager.getApplication().runWriteAction(() -> {
                var model = ModuleRootManager.getInstance(module).getModifiableModel();
                for (var entry : model.getContentEntries()) {
                    if (VfsUtilCore.pathToUrl(harness.toString()).equals(entry.getUrl())) {
                        model.removeContentEntry(entry);
                    }
                }
                detachExampleLibraries(model);
                model.commit();
            });
        }
        try {
            if (Files.exists(harness, LinkOption.NOFOLLOW_LINKS)) {
                generated.deleteTree(harness);
            }
        } catch (IOException ignored) {
            // Preserve paths whose ownership can no longer be proved.
        }
    }

    public void compileExamples(ManagedPracticeWorkspace.Attempt attempt, Path runner) throws ExecutionException {
        Path output = generated.base(GeneratedDirectories.MODULE_OUTPUT).resolve(attempt.id()).normalize();
        Path compiler = javaHome().resolve("bin").resolve(Os.executable("javac"));
        Path diagnostics = output.resolve("compiler.log");
        Process process = null;
        try {
            List<String> command = List.of(
                    compiler.toString(),
                    "--release", "21",
                    "-encoding", "UTF-8",
                    "-g",
                    "-classpath", ExampleLibraries.classpath(exampleLibraries(attempt)),
                    "-d", output.toString(),
                    attempt.solution().toString(),
                    runner.toString());
            process = compilerLauncher.start(command, diagnostics);
            if (!process.waitFor(compileTimeoutSeconds, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                throw new ExecutionException("Example compilation exceeded " + compileTimeoutSeconds + " seconds.");
            }
            if (process.exitValue() != 0) {
                String outputText = Files.readString(diagnostics, StandardCharsets.UTF_8);
                throw new ExecutionException("Example compilation failed:\n"
                        + outputText.substring(0, Math.min(outputText.length(), 64 * 1024)));
            }
        } catch (IOException exception) {
            throw new ExecutionException("Could not compile examples: " + exception.getMessage(), exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ExecutionException("Example compilation was interrupted.", exception);
        } finally {
            if (process != null && process.isAlive()) {
                process.destroyForcibly();
            }
        }
    }

    public synchronized Path javaHome() throws ExecutionException {
        sdk = selectSdk();
        if (sdk.getHomePath() == null) {
            throw new ExecutionException("No usable full Java 21 or newer JDK is available.");
        }
        return Path.of(sdk.getHomePath());
    }

    public synchronized void track(RunnerAndConfigurationSettings settings) {
        temporaryConfigurations.add(settings);
    }

    public synchronized void untrack(RunnerAndConfigurationSettings settings) {
        temporaryConfigurations.remove(settings);
    }

    /**
     * Removes inactive generated artifacts. The caller owns the busy-state decision: this must not
     * be invoked while a practice run is active, because the run owns the modules and temporary
     * configurations removed here.
     *
     * @return always {@code true}; cleanup is unconditional once the caller has decided to run it
     */
    public synchronized boolean cleanupGeneratedArtifacts() {
        ApplicationManager.getApplication().runWriteAction(() -> {
            disposeTrackedConfigurationsAndModules();
            VerificationWorkspace.cleanupAbandoned();
            generated.cleanupAbandoned(GeneratedDirectories.HARNESSES, true);
            generated.cleanupAbandoned(GeneratedDirectories.MODULE_OUTPUT, true);
            removeAbandonedFallbackSdks();
        });
        return true;
    }

    @Override
    public synchronized void dispose() {
        ApplicationManager.getApplication().runWriteAction(() -> {
            disposeTrackedConfigurationsAndModules();
            generated.deleteAllOwned();
            if (ownedFallbackSdk != null && ProjectJdkTable.getInstance().findJdk(ownedFallbackSdk.getName()) != null) {
                ProjectJdkTable.getInstance().removeJdk(ownedFallbackSdk);
            }
            sdk = null;
            ownedFallbackSdk = null;
        });
    }

    private void disposeTrackedConfigurationsAndModules() {
        if (!project.isDisposed()) {
            RunManager manager = RunManager.getInstance(project);
            temporaryConfigurations.forEach(manager::removeConfiguration);
            modules.values().stream().filter(module -> !module.isDisposed())
                    .forEach(module -> ModuleManager.getInstance(project).disposeModule(module));
        }
        temporaryConfigurations.clear();
        modules.clear();
    }

    synchronized void syncOpenModulesToProjectSdk() {
        Sdk projectSdk = ProjectRootManager.getInstance(project).getProjectSdk();
        if (!isUsableJavaSdk(projectSdk)) {
            return;
        }
        sdk = projectSdk;
        for (Module module : modules.values()) {
            if (!module.isDisposed()) {
                syncModuleSdk(module, projectSdk);
            }
        }
    }

    private static void syncModuleSdk(Module module, Sdk target) {
        if (target.equals(ModuleRootManager.getInstance(module).getSdk())) {
            return;
        }
        ApplicationManager.getApplication().runWriteAction(() -> {
            var model = ModuleRootManager.getInstance(module).getModifiableModel();
            model.setSdk(target);
            model.commit();
        });
    }

    private Sdk selectSdk() throws ExecutionException {
        removeAbandonedFallbackSdks();
        Sdk projectSdk = ProjectRootManager.getInstance(project).getProjectSdk();
        if (isUsableJavaSdk(projectSdk)) {
            return projectSdk;
        }
        Sdk existingFallback = null;
        for (Sdk candidate : ProjectJdkTable.getInstance().getAllJdks()) {
            if (!isUsableJavaSdk(candidate)) {
                continue;
            }
            if (!candidate.getName().startsWith(OWNED_SDK_PREFIX)) {
                return candidate;
            }
            existingFallback = candidate;
        }
        if (ownedFallbackSdk != null) {
            return ownedFallbackSdk;
        }
        if (existingFallback != null) {
            return existingFallback;
        }
        return createFallbackSdk(Path.of(System.getProperty("java.home")),
                (name, home) -> JavaSdk.getInstance().createJdk(name, home, false));
    }

    Sdk createFallbackSdk(Path ideJdk, BiFunction<String, String, Sdk> jdkFactory) throws ExecutionException {
        if (!JavaSdk.getInstance().isValidSdkHome(ideJdk.toString())) {
            throw new ExecutionException("The IDE runtime is not a full Java 21 or newer JDK.");
        }
        Sdk fallback = jdkFactory.apply(
                OWNED_SDK_PREFIX + ProcessHandle.current().pid() + "-"
                        + Integer.toUnsignedString(project.getLocationHash().hashCode()),
                ideJdk.toString());
        if (!isUsableJavaSdk(fallback)) {
            throw new ExecutionException("The IDE runtime is not a full Java 21 or newer JDK.");
        }
        ApplicationManager.getApplication().runWriteAction(
                () -> ProjectJdkTable.getInstance().addJdk(fallback));
        ownedFallbackSdk = fallback;
        return fallback;
    }

    private List<Path> exampleLibraries(ManagedPracticeWorkspace.Attempt attempt) throws ExecutionException {
        Path libs = generated.base(GeneratedDirectories.HARNESSES).resolve(attempt.id()).resolve("libs").normalize();
        List<Path> jars = ExampleLibraries.names().stream().map(libs::resolve).toList();
        for (Path jar : jars) {
            if (!Files.isRegularFile(jar, LinkOption.NOFOLLOW_LINKS)) {
                throw new ExecutionException("Bundled example libraries are missing from the generated harness.");
            }
        }
        return jars;
    }

    private static void attachExampleLibraries(ModifiableRootModel model, List<Path> jars) {
        detachExampleLibraries(model);
        Library library = model.getModuleLibraryTable().createLibrary(EXAMPLE_LIBRARY);
        Library.ModifiableModel libraryModel = library.getModifiableModel();
        for (Path jar : jars) {
            LocalFileSystem.getInstance().refreshAndFindFileByNioFile(jar);
            libraryModel.addRoot(VirtualFileManager.constructUrl(JarFileSystem.PROTOCOL,
                    FileUtil.toSystemIndependentName(jar.toString()) + JarFileSystem.JAR_SEPARATOR),
                    OrderRootType.CLASSES);
        }
        libraryModel.commit();
    }

    private static void detachExampleLibraries(ModifiableRootModel model) {
        LibraryTable table = model.getModuleLibraryTable();
        for (Library library : table.getLibraries()) {
            if (EXAMPLE_LIBRARY.equals(library.getName())) {
                table.removeLibrary(library);
            }
        }
    }

    private String moduleName(String attemptId) {
        return "Algorithm Practice " + attemptId + " " + Integer.toUnsignedString(project.getLocationHash().hashCode());
    }

    private static void removeAbandonedFallbackSdks() {
        Runnable removal = PracticeModuleWorkspace::removeAbandonedFallbackSdksUnderWriteAction;
        if (ApplicationManager.getApplication().isWriteAccessAllowed()) {
            removal.run();
        } else {
            ApplicationManager.getApplication().runWriteAction(removal);
        }
    }

    private static void removeAbandonedFallbackSdksUnderWriteAction() {
        ProjectJdkTable table = ProjectJdkTable.getInstance();
        for (Sdk candidate : table.getAllJdks()) {
            if (!candidate.getName().startsWith(OWNED_SDK_PREFIX)) {
                continue;
            }
            String suffix = candidate.getName().substring(OWNED_SDK_PREFIX.length());
            int separator = suffix.indexOf('-');
            if (separator <= 0) {
                continue;
            }
            try {
                long pid = Long.parseLong(suffix.substring(0, separator));
                if (!ProcessHandle.of(pid).map(ProcessHandle::isAlive).orElse(false)) {
                    table.removeJdk(candidate);
                }
            } catch (NumberFormatException ignored) {
                // Unrecognized SDK names remain untouched.
            }
        }
    }

    static boolean isUsableJavaSdk(Sdk candidate) {
        if (candidate == null || candidate.getHomePath() == null || candidate.getSdkType() != JavaSdk.getInstance()) {
            return false;
        }
        JavaSdkVersion version = JavaSdk.getInstance().getVersion(candidate);
        return version != null && version.isAtLeast(JavaSdkVersion.JDK_21);
    }

    private static Process launchCompiler(List<String> command, Path diagnostics) throws IOException {
        return new ProcessBuilder(command)
                .redirectErrorStream(true)
                .redirectOutput(diagnostics.toFile())
                .start();
    }
}
