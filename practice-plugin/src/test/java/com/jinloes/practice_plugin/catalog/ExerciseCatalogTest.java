package com.jinloes.practice_plugin.catalog;

import com.jinloes.practice_plugin.run.ComplexityAnalysis;
import com.jinloes.practice_plugin.run.ComplexityReport;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExerciseCatalogTest {
    private static final List<String> TEMPLATE_NAMES =
            List.of("Solution.java", "ExamplesTest.java", "CorrectnessTest.java");
    private static final Set<String> VALID_COMPLEXITY_LABELS =
            Set.of("O(1)", "O(log n)", "O(n)", "O(n log n)", "O(n^2)", "worse than O(n^2)");
    private static final java.util.regex.Pattern SIZES_PATTERN =
            java.util.regex.Pattern.compile("SIZES\\s*=\\s*\\{([^}]+)}");

    @FunctionalInterface
    private interface ExerciseCheck {
        void run(ExerciseCatalog.Exercise exercise) throws Exception;
    }

    @Test
    void indexListsEveryExerciseDirectoryOnceInDisplayOrder() throws IOException {
        List<String> indexed = ExerciseCatalog.indexedIds();
        assertThat(indexed).isNotEmpty().doesNotHaveDuplicates();
        assertThat(ExerciseCatalog.all()).extracting(ExerciseCatalog.Exercise::id)
                .containsExactlyElementsOf(indexed);
        for (String root : List.of(
                "src/main/resources/exercises", "src/test/resources/reference", "src/test/resources/known-wrong")) {
            try (var directories = Files.list(Path.of(root))) {
                assertThat(directories.filter(Files::isDirectory).map(path -> path.getFileName().toString()))
                        .as("%s must hold exactly one directory per indexed exercise", root)
                        .containsExactlyInAnyOrderElementsOf(indexed);
            }
        }
    }

    @Test
    void exposesValidMetadataForEveryExercise() {
        assertThat(ExerciseCatalog.all().stream().map(ExerciseCatalog.Exercise::title))
                .doesNotHaveDuplicates();
        for (ExerciseCatalog.Exercise exercise : ExerciseCatalog.all()) {
            assertThat(exercise.examples()).hasSize(exercise.exampleCount())
                    .allSatisfy(example -> {
                        assertThat(example.input()).isNotBlank();
                        assertThat(example.output()).isNotBlank();
                    });
            assertThat(exercise.fullCount())
                    .as("%s must hide more tests than it shows as examples", exercise.id())
                    .isGreaterThan(exercise.exampleCount());
            assertThat(exercise.hints()).hasSize(3).allSatisfy(hint -> assertThat(hint).isNotBlank());
            assertThat(exercise.inputSyntax())
                    .as("%s must document its input syntax", exercise.id())
                    .startsWith("Input: ").contains("for example: ").endsWith(exercise.sampleInput());
            assertThat(ExerciseCatalog.resource(exercise, "ExampleRunner.java"))
                    .as("%s/ExampleRunner.java usage text must match the catalog input syntax", exercise.id())
                    .contains(exercise.inputSyntax());
            assertThat(exercise.statement()).contains("Contract", "Examples");
            assertThat(exercise.intendedTime())
                    .as("%s intendedTime must match a ComplexityAnalysis label", exercise.id())
                    .isIn(VALID_COMPLEXITY_LABELS);
            assertThat(exercise.intendedSpace())
                    .as("%s intendedSpace must match a ComplexityAnalysis label", exercise.id())
                    .isIn(VALID_COMPLEXITY_LABELS);
            assertThat(countDoublingPairs(ExerciseCatalog.resource(exercise, "Workload.java")))
                    .as("%s/Workload.java SIZES must contain at least 2 consecutive doubling pairs", exercise.id())
                    .isGreaterThanOrEqualTo(2);
            assertThat(ExerciseCatalog.find(exercise.id())).isSameAs(exercise);
        }
        assertThatThrownBy(() -> ExerciseCatalog.all().clear())
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> ExerciseCatalog.find("not-an-exercise"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void loadsUtf8TemplatesAndRejectsUnknownOrUnsafeResources() {
        for (ExerciseCatalog.Exercise exercise : ExerciseCatalog.all()) {
            for (String name : TEMPLATE_NAMES) {
                String source = ExerciseCatalog.resource(exercise, name);
                assertThat(source).contains("package com.jinloes.practice;");
                assertThat(source).contains(name.equals("Solution.java") ? "class Solution" : "@Test");
                assertThat(source).doesNotContain("@Timeout", "@ParameterizedTest", "@TestFactory");
                if (!name.equals("Solution.java")) {
                    assertThat(source)
                            .as("%s/%s must assert with AssertJ", exercise.id(), name)
                            .contains("import static org.assertj.core.api.Assertions.assertThat")
                            .doesNotContain("org.junit.jupiter.api.Assertions", "org.hamcrest",
                                    "throw new AssertionError");
                }
            }
            assertThat(ExerciseCatalog.resource(exercise, "Solution.java"))
                    .contains("UnsupportedOperationException(\"Implement ");
            assertThat(ExerciseCatalog.resource(exercise, "ExampleRunner.java"))
                    .as("%s/ExampleRunner.java must assert with AssertJ", exercise.id())
                    .contains("class ExampleRunner", "public static void main(String[] args)",
                            "import static org.assertj.core.api.Assertions.assertThat",
                            "if (args.length > 0) {", "private static void runInput(String input)")
                    .doesNotContain("org.junit", "org.hamcrest", "throw new AssertionError");
            assertThat(ExerciseCatalog.resource(exercise, "ExamplesTest.java"))
                    .doesNotContain("public class ExamplesTest");
            assertThat(ExerciseCatalog.resource(exercise, "CorrectnessTest.java"))
                    .doesNotContain("public class CorrectnessTest");
            assertThat(countTestMethods(ExerciseCatalog.resource(exercise, "ExamplesTest.java")))
                    .isEqualTo(exercise.exampleCount());
            assertThat(countTestMethods(ExerciseCatalog.resource(exercise, "CorrectnessTest.java"))
                    + countTestMethods(ExerciseCatalog.resource(exercise, "ExamplesTest.java")))
                    .isEqualTo(exercise.fullCount());
        }

        ExerciseCatalog.Exercise pairSum = ExerciseCatalog.find("pair-sum");
        assertThatThrownBy(() -> ExerciseCatalog.resource(pairSum, "../Solution.java"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ExerciseCatalog.resource(pairSum, "nested/Solution.java"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ExerciseCatalog.resource(pairSum, "/Solution.java"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ExerciseCatalog.resource(pairSum, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ExerciseCatalog.resource(
                new ExerciseCatalog.Exercise("unknown", "Unknown", List.of("Test"), "Easy", "Statement",
                        List.of(), List.of(), "Input: none, for example: x", "x",
                        "O(n)", "O(1)", 0, 0),
                "Solution.java"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ExerciseCatalog.resource(pairSum, "missing.txt"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @Tag("catalog")
    void complexityProbeMeasuresEachReferenceSolutionAsItsIntendedComplexity() throws Exception {
        // Run sequentially so CPU contention does not skew per-exercise timing ratios.
        runForEachExercise(exercisesUnderTest(), false, exercise -> {
            Path root = Files.createTempDirectory(Path.of("build"), "catalog-probe-" + exercise.id() + "-");
            try {
                Path sourceRoot = root.resolve("src/com/jinloes/practice");
                Path classes = root.resolve("classes");
                Path results = root.resolve("results");
                Files.createDirectories(sourceRoot);
                Files.createDirectories(classes);
                Files.createDirectories(results);
                Files.writeString(sourceRoot.resolve("Solution.java"), referenceSource(exercise),
                        StandardCharsets.UTF_8);
                Files.writeString(sourceRoot.resolve("Workload.java"),
                        ExerciseCatalog.resource(exercise, "Workload.java"), StandardCharsets.UTF_8);
                Files.writeString(sourceRoot.resolve("ComplexityProbe.java"),
                        ExerciseCatalog.harness("ComplexityProbe.java"), StandardCharsets.UTF_8);

                CatalogSandbox.compile(List.of(sourceRoot.resolve("Solution.java"), sourceRoot.resolve("Workload.java"),
                        sourceRoot.resolve("ComplexityProbe.java")), classes, exercise.id() + " probe");
                CatalogSandbox.launchProbe(classes.toString(), results.toString());

                ComplexityReport report = ComplexityAnalysis.read(results).orElseThrow(
                        () -> new AssertionError(exercise.id() + " probe wrote no measurement"));
                assertThat(report.samples())
                        .as("%s probe must measure several input sizes", exercise.id())
                        .hasSizeGreaterThanOrEqualTo(3);
                assertThat(report.note())
                        .as("%s probe must not fail or be too brief while measuring the reference solution", exercise.id())
                        .doesNotContain("Error", "Exception", "too brief to time reliably");
                assertThat(report.timeClass())
                        .as("%s reference solution measured as %s, intended %s", exercise.id(),
                                report.timeClass(), exercise.intendedTime())
                        .matches(measured -> measured.equals(ComplexityReport.INCONCLUSIVE)
                                || measured.contains(exercise.intendedTime()));
                assertThat(report.spaceClass())
                        .as("%s reference solution allocated as %s, intended %s", exercise.id(),
                                report.spaceClass(), exercise.intendedSpace())
                        .matches(measured -> measured.equals(ComplexityReport.INCONCLUSIVE)
                                || measured.contains(exercise.intendedSpace()));
            } finally {
                CatalogSandbox.deleteTree(root);
            }
        });
    }

    @Test
    @Tag("catalog")
    void referenceSolutionsPassTheirCompleteSuites() throws Exception {
        runForEachExercise(exercisesUnderTest(), true, exercise -> {
            CatalogSandbox.RunSummary summary = CatalogSandbox.compileAndRun(exercise, referenceSource(exercise), "reference");
            assertThat(summary.failures())
                    .as("reference solution for %s: %s", exercise.id(), summary.failureDetails())
                    .isZero();
            assertThat(summary.testsFound())
                    .as("reference tests found for %s", exercise.id())
                    .isEqualTo(exercise.fullCount());
        });
    }

    @Test
    @Tag("catalog")
    void starterAndKnownWrongSolutionsAreCaughtByTheSuites() throws Exception {
        runForEachExercise(exercisesUnderTest(), true, exercise -> {
            CatalogSandbox.RunSummary starter = CatalogSandbox.compileAndRun(
                    exercise,
                    ExerciseCatalog.resource(exercise, "Solution.java"),
                    "starter");
            assertThat(starter.failures())
                    .as("starter should fail for %s", exercise.id())
                    .isGreaterThan(0);

            CatalogSandbox.RunSummary wrong = CatalogSandbox.compileAndRun(exercise, KnownWrongSolutions.source(exercise), "known-wrong");
            assertThat(wrong.failures())
                    .as("known wrong solution should fail for %s", exercise.id())
                    .isGreaterThan(0);
        });
    }

    @Test
    @Tag("catalog")
    void startersContainOnlyLearnerApiAndGeneratedRunnersPassVisibleExamples() throws Exception {
        runForEachExercise(exercisesUnderTest(), true, exercise -> {
            Path root = Files.createTempDirectory(Path.of("build"), "catalog-runner-" + exercise.id() + "-");
            try {
                Path sourceRoot = root.resolve("src/com/jinloes/practice");
                Path classes = root.resolve("classes");
                Files.createDirectories(sourceRoot);
                Files.createDirectories(classes);
                String starter = ExerciseCatalog.resource(exercise, "Solution.java");
                assertThat(starter).doesNotContain(
                        "static void main", "@Test", "assertEquals", "assertPair", "assertValues");
                Files.writeString(sourceRoot.resolve("Solution.java"), referenceSource(exercise), StandardCharsets.UTF_8);
                Files.writeString(sourceRoot.resolve("ExampleRunner.java"),
                        ExerciseCatalog.resource(exercise, "ExampleRunner.java"), StandardCharsets.UTF_8);

                CatalogSandbox.compile(List.of(sourceRoot.resolve("Solution.java"), sourceRoot.resolve("ExampleRunner.java")),
                        classes, exercise.id() + " generated runner");

                List<Path> libraries = ExampleLibraries.extractTo(root.resolve("libs"));
                String runtimeClasspath = classes + File.pathSeparator + ExampleLibraries.classpath(libraries);
                assertThat(CatalogSandbox.launchRunner(runtimeClasspath))
                        .as("%s runner without arguments must run the visible examples", exercise.id())
                        .contains("Examples passed: " + exercise.exampleCount());

                String custom = CatalogSandbox.launchRunner(runtimeClasspath, exercise.sampleInput());
                assertThat(custom)
                        .as("%s runner must accept its documented sample input", exercise.id())
                        .isNotBlank()
                        .doesNotContain("Examples passed:", "Exception in thread", exercise.inputSyntax());

                assertThat(CatalogSandbox.launchRunner(runtimeClasspath, "definitely not valid input"))
                        .as("%s runner must explain its input syntax when the input is unusable", exercise.id())
                        .contains(exercise.inputSyntax());
            } finally {
                CatalogSandbox.deleteTree(root);
            }
        });
    }

    /**
     * Runs a check for every exercise and reports all failures together so one run surfaces every
     * broken exercise instead of stopping at the first failure.
     */
    private static void runForEachExercise(
            List<ExerciseCatalog.Exercise> exercises,
            boolean parallel,
            ExerciseCheck check) throws Exception {
        List<String> failures = new ArrayList<>();
        if (!parallel || exercises.size() <= 1) {
            for (ExerciseCatalog.Exercise exercise : exercises) {
                try {
                    check.run(exercise);
                } catch (Throwable failure) {
                    failures.add(exercise.id() + ": " + failure.getMessage());
                }
            }
        } else {
            int threads = Math.min(Math.min(4, exercises.size()),
                    Math.max(2, Runtime.getRuntime().availableProcessors() / 2));
            ExecutorService pool = Executors.newFixedThreadPool(threads);
            try {
                List<Future<String>> futures = new ArrayList<>(exercises.size());
                for (ExerciseCatalog.Exercise exercise : exercises) {
                    futures.add(pool.submit(() -> {
                        try {
                            check.run(exercise);
                            return null;
                        } catch (Throwable failure) {
                            return exercise.id() + ": " + failure.getMessage();
                        }
                    }));
                }
                for (Future<String> future : futures) {
                    try {
                        String failure = future.get();
                        if (failure != null) {
                            failures.add(failure);
                        }
                    } catch (ExecutionException exception) {
                        failures.add(String.valueOf(exception.getCause()));
                    }
                }
            } finally {
                pool.shutdownNow();
            }
        }
        assertThat(failures)
                .as("Catalog failures (%d of %d exercises)", failures.size(), exercises.size())
                .isEmpty();
    }

    /**
     * The exercises the slow compile-and-run tests cover: every exercise, or only the comma-separated
     * IDs in the {@code practice.catalog.only} system property ({@code -PcatalogOnly=a,b} in Gradle)
     * while authoring.
     */
    private static List<ExerciseCatalog.Exercise> exercisesUnderTest() {
        String only = System.getProperty("practice.catalog.only", "").strip();
        if (only.isEmpty()) {
            return ExerciseCatalog.all();
        }
        Set<String> ids = Arrays.stream(only.split(",")).map(String::strip).collect(Collectors.toSet());
        ids.forEach(ExerciseCatalog::find);
        return ExerciseCatalog.all().stream().filter(exercise -> ids.contains(exercise.id())).toList();
    }

    private static String referenceSource(ExerciseCatalog.Exercise exercise) throws IOException {
        String path = "/reference/" + exercise.id() + "/Solution.java";
        try (var input = ExerciseCatalogTest.class.getResourceAsStream(path)) {
            if (input == null) {
                throw new IOException("Missing reference source: " + path);
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static int countTestMethods(String source) {
        return (int) source.lines()
                .map(String::trim)
                .filter("@Test"::equals)
                .count();
    }

    private static int countDoublingPairs(String workloadSource) {
        var matcher = SIZES_PATTERN.matcher(workloadSource);
        if (!matcher.find()) {
            return 0;
        }
        List<Integer> sizes = new ArrayList<>();
        for (String token : matcher.group(1).split(",")) {
            String cleaned = token.replace("_", "").trim();
            if (cleaned.isEmpty()) {
                continue;
            }
            if (cleaned.contains("<<")) {
                String[] parts = cleaned.split("<<");
                sizes.add(Integer.parseInt(parts[0].trim()) << Integer.parseInt(parts[1].trim()));
            } else {
                sizes.add(Integer.parseInt(cleaned));
            }
        }
        int pairs = 0;
        for (int i = 1; i < sizes.size(); i++) {
            if (sizes.get(i) == sizes.get(i - 1) * 2) {
                pairs++;
            }
        }
        return pairs;
    }
}
