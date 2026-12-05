package com.jinloes.practice_plugin.workspace;

import com.intellij.execution.ExecutionException;
import com.intellij.openapi.application.WriteAction;
import com.intellij.openapi.application.PathManager;
import com.intellij.openapi.projectRoots.JavaSdk;
import com.intellij.openapi.module.ModuleManager;
import com.intellij.openapi.projectRoots.ProjectJdkTable;
import com.intellij.openapi.projectRoots.Sdk;
import com.intellij.openapi.projectRoots.SimpleJavaSdkType;
import com.intellij.openapi.roots.ModuleRootManager;
import com.intellij.openapi.roots.ProjectRootManager;
import com.intellij.testFramework.EdtTestUtil;
import com.intellij.testFramework.fixtures.IdeaProjectTestFixture;
import com.intellij.testFramework.fixtures.IdeaTestFixtureFactory;
import com.intellij.util.ui.UIUtil;
import com.jinloes.practice_plugin.catalog.ExerciseCatalog;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PracticeModuleWorkspaceSdkTest {
    @TempDir Path temporary;
    private IdeaProjectTestFixture fixture;
    private ManagedPracticeWorkspace attempts;

    @BeforeEach
    void setUp() throws Exception {
        Path host = temporary.resolve("host");
        Files.createDirectories(host);
        EdtTestUtil.runInEdtAndWait(() -> {
            fixture = IdeaTestFixtureFactory.getFixtureFactory()
                    .createFixtureBuilder("managed-module-sdks", host, false).getFixture();
            fixture.setUp();
            WriteAction.run(() -> ProjectRootManager.getInstance(fixture.getProject()).setProjectSdk(null));
        });
        attempts = new ManagedPracticeWorkspace(temporary.resolve("config"));
    }

    @AfterEach
    void tearDown() throws Exception {
        if (fixture != null) {
            EdtTestUtil.runInEdtAndWait(() -> {
                PracticeModuleWorkspace.get(fixture.getProject()).dispose();
                fixture.tearDown();
            });
        }
    }


    @Test
    void reopensADisposedCachedModuleAndReportsMissingSourceRoots() throws Exception {
        var attempt = attempts.create(ExerciseCatalog.find("pair-sum"));
        var support = PracticeModuleWorkspace.get(fixture.getProject());
        var first = EdtTestUtil.runInEdtAndGet(() -> support.open(attempt));
        EdtTestUtil.runInEdtAndWait(() -> WriteAction.run(() ->
                ModuleManager.getInstance(fixture.getProject()).disposeModule(first)));
        EdtTestUtil.runInEdtAndWait(() -> support.clearExampleHarness(attempt));
        new GeneratedDirectories(fixture.getProject()).deleteTree(generatedBase("module-output").resolve(attempt.id()));

        var reopened = EdtTestUtil.runInEdtAndGet(() -> support.open(attempt));

        assertThat(reopened).isNotSameAs(first);
        assertThat(reopened.isDisposed()).isFalse();

        var broken = attempts.create(ExerciseCatalog.find("binary-search"));
        deleteTree(broken.solution().getParent().getParent().getParent().getParent());

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> EdtTestUtil.runInEdtAndGet(() -> support.open(broken)))
                .hasMessageContaining("Cannot prepare the managed Java module");
    }


    @Test
    void disposeToleratesAnOwnedFallbackSdkAlreadyRemovedFromTheProjectTable() throws Exception {
        var attempt = attempts.create(ExerciseCatalog.find("pair-sum"));
        var support = PracticeModuleWorkspace.get(fixture.getProject());
        var module = EdtTestUtil.runInEdtAndGet(() -> support.open(attempt));
        String fallbackName = ModuleRootManager.getInstance(module).getSdk().getName();
        Sdk fallback = ProjectJdkTable.getInstance().findJdk(fallbackName);
        EdtTestUtil.runInEdtAndWait(() -> WriteAction.run(() -> ProjectJdkTable.getInstance().removeJdk(fallback)));

        EdtTestUtil.runInEdtAndWait(support::dispose);

        assertThat(ProjectJdkTable.getInstance().findJdk(fallbackName)).isNull();
    }

    @Test
    void ignoresRegisteredJavaSdksWithoutAHomeOrAModernVersionBeforeFallingBackToTheRuntimeJdk() throws Exception {
        var attempt = attempts.create(ExerciseCatalog.find("pair-sum"));
        String noHomeName = "Managed practice no home JDK " + System.nanoTime();
        String oldVersionName = "Managed practice old JDK " + System.nanoTime();
        Sdk noHome = JavaSdk.getInstance().createJdk(noHomeName, System.getProperty("java.home"), false);
        Sdk oldVersion = JavaSdk.getInstance().createJdk(oldVersionName, System.getProperty("java.home"), false);
        try {
            EdtTestUtil.runInEdtAndWait(() -> WriteAction.run(() -> {
                var noHomeModel = noHome.getSdkModificator();
                noHomeModel.setHomePath(null);
                noHomeModel.commitChanges();
                var oldVersionModel = oldVersion.getSdkModificator();
                oldVersionModel.setVersionString("1.8");
                oldVersionModel.commitChanges();
                ProjectJdkTable.getInstance().addJdk(noHome);
                ProjectJdkTable.getInstance().addJdk(oldVersion);
            }));

            var module = EdtTestUtil.runInEdtAndGet(() -> PracticeModuleWorkspace.get(fixture.getProject()).open(attempt));

            assertThat(ModuleRootManager.getInstance(module).getSdk()).isNotIn(noHome, oldVersion);
            assertThat(Path.of(ModuleRootManager.getInstance(module).getSdk().getHomePath()))
                    .isEqualTo(Path.of(System.getProperty("java.home")));
        } finally {
            removeJdk(noHomeName);
            removeJdk(oldVersionName);
        }
    }

    @Test
    void validatesSdkFallbackHarnessRootsModuleLibrariesAndDisposedModules() throws Exception {
        var attempt = attempts.create(ExerciseCatalog.find("pair-sum"));
        var support = PracticeModuleWorkspace.get(fixture.getProject());
        var module = EdtTestUtil.runInEdtAndGet(() -> support.open(attempt));

        Sdk nonJava = SimpleJavaSdkType.getInstance().createJdk("simple-jdk", System.getProperty("java.home"));
        Sdk blankVersion = JavaSdk.getInstance().createJdk("blank-version", System.getProperty("java.home"), false);
        Sdk oldVersion = JavaSdk.getInstance().createJdk("old-version", System.getProperty("java.home"), false);
        EdtTestUtil.runInEdtAndWait(() -> WriteAction.run(() -> {
            var blankMod = blankVersion.getSdkModificator();
            blankMod.setVersionString("unparseable");
            blankMod.commitChanges();
            var oldMod = oldVersion.getSdkModificator();
            oldMod.setVersionString("1.8");
            oldMod.commitChanges();
        }));
        assertThat(PracticeModuleWorkspace.isUsableJavaSdk(nonJava)).isFalse();
        assertThat(PracticeModuleWorkspace.isUsableJavaSdk(blankVersion)).isFalse();
        assertThatThrownBy(() -> support.createFallbackSdk(temporary, (name, home) -> null))
                .isInstanceOf(ExecutionException.class)
                .hasMessageContaining("not a full Java 21");
        assertThatThrownBy(() -> support.createFallbackSdk(
                Path.of(System.getProperty("java.home")), (name, home) -> oldVersion))
                .isInstanceOf(ExecutionException.class)
                .hasMessageContaining("not a full Java 21");

        Path missingHarness = temporary.resolve("missing-harness");
        Path harnessWithoutSrc = Files.createDirectories(temporary.resolve("harness-without-src"));
        EdtTestUtil.runInEdtAndWait(() -> WriteAction.run(() -> {
            assertThatThrownBy(() -> PracticeModuleWorkspace.attachHarnessRoots(
                    ModuleRootManager.getInstance(module).getModifiableModel(),
                    missingHarness, missingHarness.resolve("src"), List.of()))
                    .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> PracticeModuleWorkspace.attachHarnessRoots(
                    ModuleRootManager.getInstance(module).getModifiableModel(),
                    harnessWithoutSrc, harnessWithoutSrc.resolve("src"), List.of()))
                    .isInstanceOf(IllegalArgumentException.class);
            var model = ModuleRootManager.getInstance(module).getModifiableModel();
            model.getModuleLibraryTable().createLibrary("learner-lib");
            model.commit();
        }));

        EdtTestUtil.runInEdtAndGet(() -> support.prepareExampleHarness(attempt, ExerciseCatalog.find("pair-sum")));
        EdtTestUtil.runInEdtAndWait(() -> support.clearExampleHarness(attempt));
        EdtTestUtil.runInEdtAndWait(() -> {
            var checkModel = ModuleRootManager.getInstance(module).getModifiableModel();
            try {
                assertThat(checkModel.getModuleLibraryTable().getLibraryByName("learner-lib")).isNotNull();
            } finally {
                checkModel.dispose();
            }
        });

        Sdk selected = ModuleRootManager.getInstance(module).getSdk();
        EdtTestUtil.runInEdtAndWait(() -> WriteAction.run(() -> {
            var mod = selected.getSdkModificator();
            mod.setHomePath(null);
            mod.commitChanges();
        }));
        assertThatThrownBy(support::javaHome)
                .isInstanceOf(ExecutionException.class)
                .hasMessageContaining("No usable full Java 21");

        EdtTestUtil.runInEdtAndWait(() -> WriteAction.run(() ->
                ModuleManager.getInstance(fixture.getProject()).disposeModule(module)));
        EdtTestUtil.runInEdtAndWait(support::cleanupGeneratedArtifacts);
    }

    @Test
    void updatesOpenModulesWhenProjectOrTableSdkBecomesAvailable() throws Exception {
        var first = attempts.create(ExerciseCatalog.find("pair-sum"));
        var second = attempts.create(ExerciseCatalog.find("binary-search"));
        var support = PracticeModuleWorkspace.get(fixture.getProject());
        var firstModule = EdtTestUtil.runInEdtAndGet(() -> support.open(first));
        var secondModule = EdtTestUtil.runInEdtAndGet(() -> support.open(second));
        Sdk fallback = ModuleRootManager.getInstance(firstModule).getSdk();
        assertThat(fallback.getName()).startsWith("Algorithm Practice IDE JDK ");

        // Calling sync with no project SDK is a safe no-op.
        EdtTestUtil.runInEdtAndWait(support::syncOpenModulesToProjectSdk);
        assertThat(ModuleRootManager.getInstance(firstModule).getSdk()).isEqualTo(fallback);

        // Dispose one module to confirm sync skips disposed modules cleanly.
        EdtTestUtil.runInEdtAndWait(() -> WriteAction.run(() ->
                ModuleManager.getInstance(fixture.getProject()).disposeModule(secondModule)));

        String tableJdkName = "Managed practice table JDK " + System.nanoTime();
        String projectJdkName = "Managed practice project JDK " + System.nanoTime();
        Sdk tableJdk = JavaSdk.getInstance().createJdk(tableJdkName, System.getProperty("java.home"), false);
        Sdk projectJdk = JavaSdk.getInstance().createJdk(projectJdkName, System.getProperty("java.home"), false);
        try {
            // Adding a non-owned JDK to the table overrides the cached fallback on next open().
            EdtTestUtil.runInEdtAndWait(() -> WriteAction.run(() ->
                    ProjectJdkTable.getInstance().addJdk(tableJdk)));
            EdtTestUtil.runInEdtAndGet(() -> support.open(first));
            assertThat(ModuleRootManager.getInstance(firstModule).getSdk()).isEqualTo(tableJdk);

            // Setting the Project SDK immediately syncs already-open modules via PROJECT_ROOTS.
            EdtTestUtil.runInEdtAndWait(() -> WriteAction.run(() -> {
                ProjectJdkTable.getInstance().addJdk(projectJdk);
                ProjectRootManager.getInstance(fixture.getProject()).setProjectSdk(projectJdk);
            }));
            EdtTestUtil.runInEdtAndWait(UIUtil::dispatchAllInvocationEvents);

            assertThat(ModuleRootManager.getInstance(firstModule).getSdk()).isEqualTo(projectJdk);
            assertThat(EdtTestUtil.runInEdtAndGet(support::javaHome))
                    .isEqualTo(Path.of(projectJdk.getHomePath()));
        } finally {
            EdtTestUtil.runInEdtAndWait(() -> WriteAction.run(() ->
                    ProjectRootManager.getInstance(fixture.getProject()).setProjectSdk(null)));
            removeJdk(projectJdkName);
            removeJdk(tableJdkName);
        }
    }

    private Path generatedBase(String kind) {
        return Path.of(PathManager.getSystemPath(), "algorithm-practice", kind,
                Integer.toUnsignedString(fixture.getProject().getLocationHash().hashCode()))
                .toAbsolutePath().normalize();
    }

    private static void deleteTree(Path root) throws Exception {
        if (!Files.exists(root)) {
            return;
        }
        try (var paths = Files.walk(root)) {
            for (Path path : paths.sorted(java.util.Comparator.reverseOrder()).toList()) {
                Files.delete(path);
            }
        }
    }

    private static void removeJdk(String name) throws Exception {
        EdtTestUtil.runInEdtAndWait(() -> {
            Sdk remaining = ProjectJdkTable.getInstance().findJdk(name);
            if (remaining != null) {
                WriteAction.run(() -> ProjectJdkTable.getInstance().removeJdk(remaining));
            }
        });
    }
}
