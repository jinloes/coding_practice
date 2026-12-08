# Algorithm Practice Plugin Code Map

This document is the implementation map for the plugin. Update it in the same
change whenever packages, important classes, build commands, coding
conventions, extension procedures, or validation requirements change. System
boundaries and runtime flows belong in `ARCHITECTURE.md`.

## Project Layout

```text
practice-plugin/
  build.gradle
  settings.gradle           includes ../plugin-common and ../gradle/libs.versions.toml
  gradle.properties
  docs/                     DSA interview study guide (playbook, pattern/complexity cheat sheet, study plans)
  scripts/catalog_tool.py   <1s static catalog validator (exercises, guides, tracks) & exercise scaffolder
  src/main/java/com/jinloes/practice_plugin/
    app/
    catalog/
    coach/
    platform/
    run/
    state/
    ui/
    workspace/
  src/verificationRunner/java/com/jinloes/practice_plugin/runner/
    VerificationMain.java
    JUnitSuiteRunner.java
  src/main/resources/
    exercises/index.txt
    exercises/<id>/
    guides/index.txt
    guides/<id>.json
    tracks/index.txt
    tracks/<id>.json
    recency/<trackId>.json  (optional per-track recency signal)
    harness/ComplexityProbe.java
    META-INF/plugin.xml
  src/test/java/com/jinloes/practice_plugin/
  src/test/resources/reference/<id>/Solution.java
  src/test/resources/known-wrong/<id>/Solution.java
  web/                      React + Mantine pages (Vite, Vitest, TypeScript)
    src/types.ts            JSON contract mirrored by ui/PageJson.java
```

## Package Responsibilities

| Package | Responsibility | Important classes |
|---|---|---|
| `app` | Cross-package application use cases | `LegacyImportService` |
| `catalog` | Exercise, study guide, practice track, optional recency, optional SVG diagram, multi-approach, and similar/easier-warmup exercise registries, manifest parsing, bundled example/verification libraries | `ExerciseCatalog`, `ExerciseApproaches`, `ExerciseDiagrams`, `SimilarExercises`, `GuideCatalog`, `TrackCatalog`, `TrackRecency`, `ExampleLibraries` |
| `coach` | Pre-submission and post-check AI Coach prompt assembly and sandboxed Copilot CLI execution (`CopilotModels` comes from `plugin-common`) | `CoachPrompt`, `CopilotCoach` |
| `platform` | OS differences (`OwnedDirectory` comes from `plugin-common`) | `Os` |
| `run` | Run/debug/check lifecycle, process control, reports, complexity | `PracticeRunner`, `ExampleExecution`, `RunEvent`, `RunDecisions` (pure run messages/decisions), `RunSession`, `FullCheck`, `FullCheckLaunchCleanup`, `CheckRunConfigurations`, `ExampleRunConfigurations`, `CheckResult`, `TestReports`, `ComplexityAnalysis` |
| `runner` (`verificationRunner`) | Java 21 child-JVM coordinator and JUnit Platform XML runner packaged into `verification-runner.jar` | `VerificationMain`, `JUnitSuiteRunner` |
| `state` | IntelliJ persistent state | `ManagedPracticeProgress`, legacy `PracticeProgress` |
| `ui` | Tool window UI, rendering, and IDE actions | `PracticePanel`, `RunStatusPresenter`, `CoachController`, `CoachSettingsDialog`, `ExerciseFilters`, `AttemptBar`, `ResultsView` (result and run banners), `HintButton`, `PracticeActions`, `PracticeIdeActions`, `ExerciseCellRenderer`, `CustomInputPrompt`, `PracticePage`, `PageView` (`LazyPageView`/`ReactPageView`/`HtmlPageView`), `PageJson`, `PageEvent`, `StudyGuideView`, `LimitsDialog`, `PracticeViews`, `BackgroundTasks`, `AttemptFiles`, `PracticeToolWindowFactory`, `MarkdownHtml` |
| `workspace` | Durable attempts, IDE modules, generated checks, legacy format | `ManagedPracticeWorkspace`, `PracticeModuleWorkspace`, `GeneratedDirectories`, `VerificationWorkspace`, `PracticeWorkspace` |

Dependencies should point toward focused lower-level services. Keep
cross-package orchestration in `app`, `run`, or `ui`; do not make filesystem
types depend on UI or persistent-state types.

## Build And Run

Run from `practice-plugin/`:

```bash
./gradlew test
python3 scripts/catalog_tool.py validate   # <1s static check of all exercises and tracks
./gradlew test -Pfast                      # fast unit suite (excludes @Tag("catalog") and @Tag("gradle-integration"))
./gradlew test --tests "com.jinloes.practice_plugin.catalog.ExerciseCatalogTest" -PcatalogOnly=id1,id2
./gradlew check            # full suite plus the coverage gate
./gradlew buildPlugin
./gradlew runLocalIde      # sandbox IDE on newest locally installed IntelliJ build
./gradlew runIde           # sandbox IDE on pinned target platform
```

The build is an isolated Gradle build included in the repository root via
`includeBuild("practice-plugin")`, so tasks also run from the root as
`./gradlew :practice-plugin:<task>` while keeping `practice-plugin/` usable
standalone. Plugin compilation uses JDK 25. Learner and generated verification
compilation uses Java 21.

`ExerciseCatalogTest` compiles and runs every exercise (reference, starter,
known-wrong, and complexity probe), which takes several minutes for the full
catalog. `-PcatalogOnly` (passed to the test JVM as `practice.catalog.only`)
restricts those per-exercise checks to the listed IDs while authoring. The
complexity probe is timing-sensitive; run the final full suite on an otherwise
idle machine.

Set `idePath` in `practice-plugin/gradle.properties` or user-level Gradle
properties to use a local IDE. Never commit a real machine path. Plugin
sandboxes (`build/sandbox`) live under `build/`, while `.intellijPlatform/`
retains cached IDE/platform artifacts across `clean` builds. `runLocalIde` and
`generateIdeRunConfig` live in the shared root `../gradle/local-sandbox.gradle`. On Windows, forked
IDE and test JVMs set `winp.folder.preferred` to `build/winp` so `winp` never
extracts native helpers into Gradle's immutable platform transform cache.

### Web pages

`processResources` builds `web/` with a Gradle-downloaded Node (`npm ci`, then
`npm run build`), and `check` runs `webTest` (`npm test` / `vitest run`), so no
local Node is needed for the plugin build. To iterate on the pages in a browser
with sample data (`#problem`, `#guide`, `#chooser`):

```bash
cd web && npm ci && npm test && npm run dev
```

- Change `web/src/types.ts` and `ui/PageJson.java` together, and update
  `PageJsonTest`.
- New page actions need a `PageEvent.Type` (`selectExercise`, `selectGuide`,
  `selectTrack`, `clearFilters`, `startOrOpen`, `runExamples`, `runSample`,
  `coachDiagnose`, `coachTranslate`, `coachCompare`, `coachFollowUp`,
  `coachCancel`, `coachClear`, `coachSettings`), a
  handler in `PracticePanel.onPageEvent`, and a `PageEventTest` case.
- Pages must work offline: Vite inlines all JS and CSS into one `index.html`,
  so do not add runtime CDN or font URLs.
- `HtmlPageView` is the fallback when JCEF is unavailable and in unit tests.
  Keep it showing the same information, without the interactivity.

## Coding Conventions

- Package names stay below `com.jinloes.practice_plugin`; generated learner
  sources use `com.jinloes.practice`.
- Prefer immutable records for snapshots and explicit service ownership for
  mutable lifecycle state.
- Preserve IntelliJ threading rules. Filesystem/process work belongs off the
  event dispatch thread; IDE model changes use the required write context.
- Dispose listeners, temporary run configurations, modules, watchdogs, and
  child processes with their owning IntelliJ service or UI component.
- Fail closed for ownership and path validation. If cleanup cannot prove that a
  path is plugin-owned and inactive, preserve it.
- Treat marker schemas, attempt IDs, resource names, persistent fields, and
  `ManagedPracticeWorkspace.SOLUTION_PATH` as compatibility contracts.
- Keep user-facing errors actionable, bounded, and suitable for display in the
  tool window.
- Keep each source and test file under about 20 KB so agent tooling can read it
  in one pass. Split by responsibility (for example, `ExampleExecution` and
  `FullCheck` out of `PracticeRunner`, or `RunStatusPresenter` out of
  `PracticePanel`) rather than by arbitrary line ranges.

## Test Conventions

- Use JUnit Jupiter and AssertJ only for authored tests.
- Keep test classes and methods package-private.
- Exercise test templates (`ExamplesTest.java`, `CorrectnessTest.java`) use
  only plain `@Test`: counts are derived from those annotations and the
  verification runner supplies the timeout. Plugin tests may use any JUnit
  Jupiter feature.
- Prefer behavior-level tests through public or package-visible seams.
- Process fixtures use silent or waiting current-JDK children, never a
  platform shell. Headless activation fixtures invoke the actual retained
  plugin `DoubleClickListener`, explicitly selecting the row rather than
  dispatching through Swing's display-dependent delegates.
- Add regression tests for lifecycle, cleanup, persistence, path safety, report
  parsing, and generated source behavior when changing those areas.
- The runtime-only JUnit 4 dependency exists only because the IntelliJ fixture
  bootstrap references legacy APIs.

### Coverage Gate

JaCoCo runs with every `test` task and writes
`build/reports/jacoco/test/html/index.html`. `jacocoTestCoverageVerification`
is part of `check`. It reads the last run's `build/jacoco/test.exec`, so it can
also run after test failures with `--continue`.

- **Gated:** every package except `ui`, measured on the instrumented classes
  (`instrumentCode`). The test IDE loads plugin classes with `PathClassLoader`,
  which is why the test task sets `includeNoLocationClasses`.
- **Minimums:** 100% line (`1.00`) and 100% branch (`1.00`) across all non-`ui`
  packages (Windows requires Developer Mode or symlink privileges so the
  symlink-safety tests run). Never lower these minimums. Avoid `@NotNull` on
  gated Java classes because IntelliJ's `instrumentCode` weaves synthetic
  null-check branches that cannot be reached through normal callers.
- **Excluded, with reasons:**
  - `ui/**`: Swing and JCEF components need a live IDE or browser. Its pure
    logic and action wiring are still tested directly (`PageJsonTest`,
    `PageEventTest`, `HtmlPageViewTest`, `StudyGuideViewTest`,
    `MarkdownHtmlTest`, `ResultsViewTest`, `HintButtonTest`, `AttemptBarTest`,
    `ExerciseFiltersTest`, `PracticeIdeActionsTest`, `PracticePanelTest`).
- To add an exclusion, change `coverageExclusions` in `build.gradle` and add
  the class and its reason to the list above.

## Adding An Exercise

1. Choose a stable lowercase kebab-case ID and append it to
   `src/main/resources/exercises/index.txt`, which lists exercises in display
   order. `ExerciseCatalogTest` checks that the index, the exercise directories,
   and the reference and known-wrong directories all agree.
2. Add `src/main/resources/exercises/<id>/exercise.json` with:
   - stable `id`, title, `topics` (non-empty array of unique topics, primary first,
     plus any applicable secondary patterns such as `["Arrays", "Two Pointers"]`),
     and difficulty;
   - an original statement with `Contract` and `Examples`;
   - structured visible examples;
   - exactly three progressive hints;
   - exact `inputSyntax` and a matching `sampleInput`;
   - intended time and space labels compatible with `ComplexityAnalysis`.
3. Add the five shipped Java files (plus an optional `diagram.svg` when a
   visual illustration clarifies the problem—see `.github/instructions/practice-plugin-content.instructions.md`
   or the `author-practice-exercise` skill in `.github/skills/author-practice-exercise/SKILL.md`):
   - `Solution.java`: learner API and throwing starter only;
   - `ExamplesTest.java`: one plain `@Test` per visible example;
   - `CorrectnessTest.java`: deterministic additional coverage;
   - `ExampleRunner.java`: visible-example and custom-input modes;
   - `Workload.java`: representative doubling workload;
   - the manifest already listed above.
4. Add the author-only reference implementation at
   `src/test/resources/reference/<id>/Solution.java`.
5. Add a compile-compatible known-wrong implementation at
   `src/test/resources/known-wrong/<id>/Solution.java`; it must fail at least
   one shipped test. `KnownWrongSolutions` loads it.
   `ExerciseCatalogTest` compiles and runs it through `CatalogSandbox`.
6. Add the exercise ID to every study guide whose technique it practices, and
   to any practice track whose list or commonly reported patterns it matches.
7. Run `python3 scripts/catalog_tool.py validate`, then the catalog test
   (`-PcatalogOnly=<id>`), then the full plugin suite. (You can also bootstrap
   a new exercise with `python3 scripts/catalog_tool.py scaffold <id> --title ... --topics "Arrays,Two Pointers" --difficulty ...`.)

## Adding A Study Guide

1. Choose a stable lowercase kebab-case ID and append it to
   `src/main/resources/guides/index.txt` in display order (`GuideCatalog` loads
   from that index).
2. Add `src/main/resources/guides/<id>.json` with `id`, `title`, a one-line
   `summary`, a `lesson`, and an `exercises` array of existing exercise IDs.
   Order within a level follows the array; levels come from each exercise's
   difficulty, so do not repeat difficulty in the guide.
3. Write the lesson in the `MarkdownHtml` subset with the label lines
   `How it works`, `When to reach for it`, `Common patterns`, and `Pitfalls`,
   each followed by `- ` bullets. Teach the technique without solving a listed
   exercise.
4. Run `python3 scripts/catalog_tool.py validate` and `GuideCatalogTest`
   (which validates `guides/index.txt` and manifest invariants directly rather
   than hardcoding a guide list).

## Adding A Practice Track

1. Choose a stable lowercase kebab-case ID (for example `blind-75` or a company
   name) that does not collide with a guide ID, and append it to
   `src/main/resources/tracks/index.txt` in display order (`TrackCatalog` loads
   from that index).
2. Add `src/main/resources/tracks/<id>.json` using the guide manifest schema:
   `id`, `title`, `summary`, `lesson`, and `exercises`. The summary must state
   that the list is not an official or verified question list; company tracks
   must also call themselves approximate.
3. Write the notes in the `MarkdownHtml` subset with the label lines
   `About this list`, `What to expect`, and `How to prepare`, in original
   words. Never copy third-party problem statements, scrape company-tag data,
   or claim specific questions.
4. Add any missing exercises first (see Adding An Exercise), update the README
   track list if needed, and run `python3 scripts/catalog_tool.py validate` and
   `TrackCatalogTest` (which checks manifest invariants rather than hardcoded
   membership lists).
5. Optional recency ratings for a track live in `src/main/resources/recency/<trackId>.json`
   (and can be overridden locally at `~/.practice-plugin/recency/<trackId>.json`
   without rebuilding the plugin). Use the repo-local `refresh-track-recency`
   skill (`.github/skills/refresh-track-recency/SKILL.md`) to refresh a track's
   approximate Green/Yellow/Red (`high`/`medium`/`low`) recency meter.

### Exercise Assertions

Generated tests and example runners use static AssertJ imports. Prefer
`containsExactly`, `isEqualTo`, `isSameAs`, `isNull`, `isEmpty`, and range
assertions over boolean comparisons. Add `.as(...)` context when values alone
do not identify the call or iteration.

When multiple outputs satisfy the contract, test validity rather than one
reference choice.

### Example Runner Contract

With no arguments, the runner asserts every visible example and prints:

```text
Examples passed: <count>
```

With arguments, it joins them into one input string, validates/parses one case,
and prints the learner result. It must not embed a reference implementation.
The `USAGE` constant must exactly match manifest `inputSyntax`, and parse
failures must print it.

AssertJ jars come from the `exampleLibraries` Gradle configuration. The build
packages them and creates an index; runtime code extracts that index rather than
hard-coding jar names.

### Complexity Workload Contract

Every `Workload.java` declares:

```java
static final String UNIT;
static final int[] SIZES;
static Object prepare(int size);
static void run(Object state);
static int units(int size);
```

`prepare` is outside the timed region and runs before every repetition. Rebuild
mutable input there. `run` should force representative work and may throw only
when the probe setup itself is invalid. `units` returns the number of logical
operations represented by one run so measurements can be normalized.

The probe is advisory and must not fail a correctness check.

Before measuring, the probe runs the smallest size until its timing settles
(at least 300 ms, at most 2 s), so JIT compilation and CPU clock ramp-up do not
inflate the first measurement. When writing a workload:

- keep the largest size's working set small enough to stay in CPU cache;
  crossing a cache boundary between sizes looks like superlinear growth;
- make `SIZES` strictly doubling (at least two consecutive `2x` pairs), because
  `ComplexityAnalysis` only computes ratios across exact doubling steps;
- scale active cardinality (distinct keys, values, or query counts `k`) with
  `size` rather than capping them at a small constant modulo, and invoke query
  methods `O(size)` times inside the timed loop so `O(n)` / `O(n log n)`
  implementations cannot disguise themselves as `O(1)`;
- only divide by `size` in `units(size)` when `intendedTime` is per-operation
  (`O(1)` or `O(log n)`); whole-run `O(n)` workloads must return `1`;
- make the largest size's raw run take well over 50 µs, repeating the call
  inside `run` if a single call is too brief, so its timing is trusted;
- check each reference with several probe runs, not just one.

## Changing Execution

When modifying example or full-check execution, inspect these surfaces
together:

- `PracticeRunner`, `ExampleExecution`, and `RunSession` for ownership and state
  transitions;
- `FullCheck` and `BoundedProcessHandler` for full-check launch, watchdog
  limits, output bounds, and result translation;
- `CheckRunConfigurations` and `ExampleRunConfigurations` for temporary check
  and example/input run configurations;
- `PracticeModuleWorkspace` for module, SDK, harness, compilation, and native
  run integration, with `GeneratedDirectories` for marked harness and output
  directories;
- `VerificationWorkspace`, `VerificationMain`, and `JUnitSuiteRunner` for
  offline full checks;
- `ManagedPracticeProgress` for persisted result semantics;
- `PracticePanel` and `RunStatusPresenter` for controls, status, and
  stale-result presentation;
- integration tests for cancellation, timeout, cleanup, and report freshness:
  `ExampleExecutionIntegrationTest` and `FullCheckIntegrationTest`, which share
  the fixture in `PracticeExecutionTestBase`.

Do not introduce a second independent run-state flag. The atomic `RunSession`
is the source of truth. `ExampleExecution` operates against that shared
`RunSession` reference, and `FullCheck` holds no guard state (`PracticeRunner`
claims the guard before starting it and releases it from the completion
callback).

Keep correctness and advisory deadlines separate. An expired probe must
terminate its owned tree and preserve passing XML results; a hard coordinator
bound still applies. Retain an acquired root before fallible marker registration,
and prove root/descendant termination before safe cleanup and guard release.
The launch regression runs through the real runner guard and registration path,
using project-scoped command setup to acquire controlled children and observe
bounded waits; helper-only cleanup tests do not prove launch ownership.
Failed launches also remove the completion listener and, once the acquired
process has exited, start notification and drain the IDE handler on the
background executor without publishing a successful result.

## Changing Storage Or Cleanup

Storage changes require:

- compatibility analysis for existing attempts and persistent XML state;
- schema or revision handling rather than silent reinterpretation;
- path normalization and symlink/redirect tests;
- ownership-marker tests for every deletion path;
- updates to `ARCHITECTURE.md` and this guide.

Never broaden recursive cleanup without proving the target is beneath the
expected base, marked by the plugin, and inactive.

## Documentation Change Matrix

| Code change | Required documentation |
|---|---|
| Package/class responsibility or dependency direction | `ARCHITECTURE.md`, `CODE-MAP.md` |
| Runtime, storage, lifecycle, security, or data flow | `ARCHITECTURE.md` |
| Build commands, dependencies, conventions, or extension steps | `CODE-MAP.md` |
| User workflow or supported feature set | `README.md` |
| Contributor/agent invariant | `AGENTS.md` (and `../.github/instructions/practice-plugin-content.instructions.md` for catalog content rules) |

Documentation-only changes do not require tests unless a test explicitly
validates that documentation.
