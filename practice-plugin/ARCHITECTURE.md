# Algorithm Practice Plugin Architecture

This document describes the durable design of the IntelliJ Algorithm Practice
plugin. Update it whenever code changes package responsibilities, component
boundaries, runtime or data flow, persistence, generated artifacts, lifecycle,
or security assumptions.

## Purpose And Boundaries

The plugin provides original Java algorithm exercises inside IntelliJ IDEA. A
learner selects an exercise, works in a durable `Solution.java`, runs visible
examples or custom input through native IDE run/debug support, and checks the
solution in an isolated verification workspace with bundled JUnit and AssertJ
libraries.

The plugin is intentionally:

- local-only: it has no account, remote judge, telemetry, or cloud sync;
- Java-only for learner solutions;
- integrated with IntelliJ's editor, modules, run configurations, and debugger;
- a correctness and feedback tool, not a security sandbox or tamper-proof judge.

Learner and generated build code run with the current user's permissions, but
never in the IDE process itself.

## Component Map

```text
plugin.xml
  |
  +-- PracticeToolWindowFactory
  +-- PracticeIdeActions (Tools > Algorithm Practice)
        |
        v
PracticePanel -------------------------------------------+
  |                                                      |
  | selects/opens attempts                               | runs/checks/stops
  v                                                      v
ManagedPracticeWorkspace                         PracticeRunner
  |                                                      |
  | creates durable source                               +-- example/input/debug
  v                                                      |      |
IDE config/algorithm-practice/attempts/                   |      v
                                                         |  PracticeModuleWorkspace
ExerciseCatalog <--- bundled manifests/templates          |      |
  |                                                      |      v
  +-- ExampleRunner + AssertJ libraries ------------------+  native IDE run/debug
  |
  +-- tests + workload + verification libraries ----------+
                                                         |
                                                         +-- full check
                                                                |
                                                                v
                                                        VerificationWorkspace
                                                                |
                                                                v
                                                VerificationMain + test/probe JVMs

ManagedPracticeProgress <---- results, selection, limits, hints
LegacyImportService <--------- legacy reader + managed storage + progress
```

### `catalog`

`ExerciseCatalog` is the authoritative ordered registry of shipped exercises.
The bundled `exercises/index.txt` names every exercise in display order, because
a classpath directory cannot be listed reliably from a packaged plugin. The
catalog loads each listed `exercise.json`, validates metadata, derives visible and full test
counts from bundled sources, and provides safe access to exercise and harness
resources.

`GuideCatalog` is the ordered registry of topic study guides. Each bundled,
read-only `guides/<id>.json` holds a lesson and a list of exercise IDs; the
catalog resolves them through `ExerciseCatalog`, rejects unknown or duplicate
IDs, orders each guide's exercises Easy, Medium, then Hard using the exercises'
own difficulty, and precomputes an exercise-to-guides reverse index. Guides add
no persisted state.

`TrackCatalog` is the ordered registry of practice tracks: hand-curated
problem lists such as Blind 75 or a company list. Each bundled
`tracks/<id>.json` uses the guide manifest schema and validation, holding notes
instead of a lesson, and precomputes track-ID membership and exercise-to-tracks
reverse lookups. Track exercises are original problems in the shared
catalog, so a track never ships its own content. Tracks are not official or
verified question lists; company tracks are approximate pattern practice and
are not derived from third-party company-tag data. Tracks add no persisted
state.

`SimilarExercises` ranks related exercises (`forExercise`) and strictly easier
warm-up exercises (`easierFor`, `easierForTopic`) for any catalog problem by
combining symmetric explicit `"similar"` pins with shared topics, study guides,
and title keywords (excluding track-only overlap for easier warm-ups so stepping
down stays anchored to the same data structure, algorithm, or pattern).

`ExampleLibraries` reads the generated library indexes and extracts bundled
AssertJ jars for example compilation/execution and bundled JUnit Platform +
verification runner jars for offline full checks.

Exercise content is data plus Java templates under
`src/main/resources/exercises/<id>/`. Author-only reference implementations
live under `src/test/resources/reference/<id>/`, and deliberately buggy
candidates that the shipped tests must reject live under
`src/test/resources/known-wrong/<id>/`. Neither is shipped.

### `ui`

`PracticeToolWindowFactory` registers the Practice tool window.
`PracticePanel` owns presentation and user interaction:

- catalog search and guide, practice track, topic, difficulty, and progress
  filters;
- exercise statements, study guides, hints, attempts, and result rendering;
- attempt creation and opening;
- example, custom-input, debug, check, stop, cleanup, limits, and legacy-import
  actions;
- stale-result feedback when the selected solution changes.

The panel delegates storage, execution, and migration work. It does not own
their persistence or process lifecycle. `ExerciseFilters` holds the search and
filter controls, including the guide selector that narrows and orders the list
to one guide and the track selector that narrows the list (or the selected
guide) to one track, `StudyGuideView` renders the Study Guide tab for the
selected guide or, when no guide is selected, the selected track, `LimitsDialog` edits
execution limits, and `PracticeViews` provides stateless Swing building blocks;
none of them hold panel state. Pass marks come from
`ManagedPracticeProgress.passedExerciseIds()`, derived from stored history.
`RunStatusPresenter` coordinates result banners, attempt freshness checks,
edit-staleness feedback, error notifications, and `RunEvent` transitions for the
panel. `ExerciseCellRenderer`, `AttemptBar`, `ResultsView`, `HintButton`, `PracticeActions` (the run toolbar and
title actions), `PracticeIdeActions` (the global `Tools > Algorithm Practice` IDE actions for Find Action and custom keymap shortcuts), and `CustomInputPrompt` are the native Swing and action-system pieces.

#### Problem, Study Guide, and Coach pages

The Problem, Study Guide, and Coach tabs are `PageView`s that show an immutable
`PracticePage` (`Problem`, `Study`, or `Coach`, plus the passed IDs). `PracticePanel`
wraps each tab in `PageView.lazy`, so the Study Guide and Coach browsers are not created
until their tab is opened and hidden tabs do not serialize or push updates until
re-selected. There are two concrete implementations:

- `ReactPageView` hosts the React/Mantine app from `web/` in a JCEF browser.
  The panel pushes state by calling `window.practiceRender(json)`, where
  `PageJson` serializes the page and the current IDE `Theme`. The page queues
  clicks in `bridge.ts` until `window.practiceAttachSend` connects the
  `JBCefJSQuery`, forwarding JSON that `PageEvent` parses so the panel handles
  events on the EDT. A page can ask the panel to select an exercise, guide, or
  track, reset active filters, start or open the current attempt, run visible
  examples or the manifest sample input, or trigger AI Coach actions (`coachGuide`,
  `coachTrace`, `coachDiagnose`, `coachTranslate`, `coachCompare`, `coachFollowUp`,
  `coachCancel`, `coachClear`, `coachSettings`); the page itself never executes code or
  touches files directly.
- `HtmlPageView` is the fallback: a non-interactive Swing `JEditorPane` that
  reuses `PracticeViews.problemText` (including metadata, target complexity,
  input syntax, and memberships), `StudyGuideView.html`, and a static Coach view.

`CoachController` owns the AI Coach tab's unlock rule, background request
lifecycle, generation-guarded cancellation/clear/disposal, and per-attempt
history persistence; `AiComplexityController` runs opt-in post-pass Big-O
complexity analysis (`ComplexityAiAnalyzer` + `CopilotCoach.runAutoComplexity`)
cached by solution fingerprint and displays it on `ResultsView`;
`CoachSettingsDialog` edits the Copilot CLI path, model selector, timeout, and
auto-analyze Big-O toggle. `AttemptFiles.readCurrentSource` reads the live unsaved
IntelliJ `Document` text (falling back to disk) for coaching prompts.

JCEF is the optional bundled plugin `com.intellij.modules.jcef`. `plugin.xml`
declares it as an optional dependency whose `practice-jcef.xml` registers the
`ReactPages` application service (`JcefReactPages`). `PageView.create` uses the
React view only when that service exists, JCEF is supported, and the bundled
`/web/index.html` is present. Otherwise, and always in unit-test mode, it uses
the HTML fallback, so no code outside `JcefReactPages` and `ReactPageView`
references JCEF classes.

`PageJson` mirrors `web/src/types.ts`; change both together. Statement,
summary, and lesson fields are escaped by `MarkdownHtml` before the page inserts
them as HTML. Gson's HTML-safe escaping keeps the JSON safe to embed in a
script.

### `workspace`

`ManagedPracticeWorkspace` owns durable learner attempts below the IntelliJ
configuration path. It validates IDs and paths, writes starters atomically, and
fingerprints the solution together with the exercise revision and correctness
tests.

`PracticeModuleWorkspace` projects a managed attempt into the current IDE as a
non-persistent Java module. It selects a usable JDK, applies Java 21 language
level, manages compiler output, extracts example libraries, creates temporary
example harnesses, and tracks temporary run configurations. It delegates
marker-based ownership of harness and module-output directories to
`GeneratedDirectories`, which it guards with its own monitor.

`VerificationWorkspace` creates a marked, per-run verification directory below
the IDE system path. It copies the saved solution, tests, workload, complexity
probe, and bundled verification libraries (`ExampleLibraries`), and owns process
markers and conservative cleanup without requiring Gradle or network access.

`PracticeWorkspace` is a read-only compatibility reader for the legacy
project-based storage format. New attempts never use it.

### `run`

`PracticeRunner` is a project service and the single coordinator for execution.
It allows one active practice run per project, saves documents before launch,
publishes structured `RunEvent`s to UI listeners, owns cancellation and watchdog behavior, and
records full-check results.

`ExampleExecution` prepares, compiles, launches, and cleans up visible-example
and custom-input runs on behalf of `PracticeRunner` while operating against the
runner's atomic `RunSession` guard rather than owning separate run state.

`FullCheck` launches one full check on behalf of the runner: it builds the
verification process, enforces setup and suite limits with a watchdog, bounds
console output through `BoundedProcessHandler`, and translates the finished
process into a `CheckResult`. It never touches the run guard; the runner claims
the guard first and releases it when `FullCheck` reports completion.
`CheckRunConfigurations` builds the temporary full-check run configuration and
`ExampleRunConfigurations` builds the temporary native Application
configuration for example and custom-input runs.

`RunSession` models the lifecycle as one atomic idle-or-active state. Mutable
signals such as the live process, watchdog, cancellation reason, and child
processes are scoped to one `RunControl`, preventing state leakage between
runs.

`PracticeRunConfiguration` and `PracticeConfigurationType` connect full checks
to IntelliJ's execution infrastructure. `TestReports`, `FailureText`,
`CheckResult`, `ComplexityAnalysis`, and `ComplexityReport` translate generated
run artifacts into user-facing results.

### `coach`

`CopilotCoach` runs the local GitHub Copilot CLI in a fresh empty temporary
directory with `-s`, `--no-custom-instructions`, `--disable-builtin-mcps`,
`--available-tools=practice_no_tools`, `--no-ask-user`, and optional `--model=<id>`,
piping the prompt on stdin with bounded output (512 KiB),
timeout, and cancellation cleanup. `CopilotModels` lists and filters available
enabled models via the official `com.microsoft:copilot-sdk` client (also spawned from an
isolated empty scratch directory). `CoachPrompt` builds size-bounded prompts
(capped at 48,000 chars, with statement, curated tutor hints, approaches, check
output, learner source, and follow-up individually bounded) with untrusted
learner code, check output, history, and follow-up questions delimited in XML
tags.

### `state`

`ManagedPracticeProgress` is non-roaming application state keyed by managed
attempt ID. It stores selections, limits, AI Coach settings (`coachCliPath`,
`coachModel`, `coachTimeoutSeconds`, `coachAutoAnalyzeComplexity`), cached
fingerprint-keyed AI complexity results, and per-attempt `coachHistory` (capped at
20 turns / 16,000 chars per turn), hint progress, fingerprints,
current/previous results, complexity text, historical passes, and legacy
mappings.

`PracticeProgress` is project-level legacy state retained only to support
migration.

### `app`

`LegacyImportService` is the application use case spanning legacy workspace
reading, managed attempt creation, and progress migration. Keeping orchestration
here prevents the `workspace` package from depending on `run` or `state`.

### `platform`

`OwnedDirectory` centralizes marker-based ownership and safe recursive cleanup.
`Os` holds platform-specific executable naming. Generated or verification paths
must prove ownership before deletion.

## Runtime Flows

### Start Or Resume

1. The panel asks `ManagedPracticeWorkspace` for attempts for the selected
   exercise.
2. Creating an attempt writes the bundled starter atomically to the managed
   configuration-path hierarchy.
3. `PracticeModuleWorkspace` creates or reuses a non-persistent module rooted at
   that attempt and opens `Solution.java`.
4. Selection and hint state are persisted by `ManagedPracticeProgress`.

The stable solution path is
`src/main/java/com/jinloes/practice/Solution.java`. It is an on-disk storage
contract because every existing attempt contains it.

### Visible Examples And Custom Input

1. `PracticeRunner` saves documents and claims the one-run guard.
2. `PracticeModuleWorkspace` creates a marked temporary harness and extracts
   bundled AssertJ libraries.
3. The learner solution and generated `ExampleRunner` compile with
   `javac --release 21`.
4. A temporary native Application run configuration starts under Run or Debug.
5. No arguments run AssertJ-backed visible examples. One joined input argument
   runs the parser and prints the learner result without embedding a hidden
   reference solution.
6. Termination removes temporary execution state and releases the run guard.

These runs are exploratory and never update correctness progress.

### Full Check

1. `PracticeRunner` saves documents, validates limits, reads the managed
   attempt, and computes a fingerprint.
2. `VerificationWorkspace` builds a unique marked workspace from the saved
   solution and bundled verification libraries.
3. A child `VerificationMain` coordinator JVM compiles sources with
   `javac --release 21`, runs `JUnitSuiteRunner` in a heap-bounded child JVM,
   and—when every test passes—runs the advisory `ComplexityProbe` in a separate
   child JVM.
   Setup has a 60-second deadline and testing retains the configured suite
   deadline. Phase markers are staged to sibling temporary files and moved into
   place atomically, and completed suite reports immediately transition timing
   away from the testing deadline. Advisory probing has its own 10-second child
   deadline, with up to five seconds for owned-tree termination; expiry reports
   unavailable measurement without cancelling a correctness pass. A separate
   30-second probing coordinator bound detects failure to finish or clean up.
4. Visible and correctness tests run offline against the bundled JUnit Platform
   and AssertJ jars, writing per-suite XML reports.
5. The runner reads fresh report files, compares the checked fingerprint with
   current content, records the result, marks the workspace finished, and
   removes it.
6. Timeout, cancellation, or disposal terminates owned children. Uncertain
   ownership or process state causes preservation rather than risky deletion.
   The acquired root remains reachable before marker registration. Registration
   failure terminates and bounded-waits for it and its known descendants before
   launch failure releases the guard or cleans the workspace. Failed termination
   preserves the workspace and is logged and attached to the original error.
   Failure also removes the completion listener and, once the acquired process
   has exited, starts notification and drains the IDE handler on the background
   executor without publishing a check result.

The scaling report never determines pass/fail. Its classifier deliberately
groups growth rates that wall-clock measurements cannot reliably distinguish.

## Storage And Generated Artifacts

| Data | Location base | Lifetime |
|---|---|---|
| Learner attempts | IDE configuration path | Durable |
| Managed progress | `algorithm-practice-managed.xml` | Durable, non-roaming |
| Legacy progress | Project workspace state | Read for migration |
| Example harnesses | IDE system path | Temporary, marked |
| Module outputs | IDE system path | Temporary, marked |
| Verification workspaces | IDE system path | Per check, marked |

Cleanup never targets learner attempts, foreign files, redirecting paths, or
unmarked directories.

## Build-Time Resource Assembly

The standalone Gradle build:

- compiles plugin code with a JDK 25 toolchain and `verificationRunner` with
  `--release 21`;
- resolves `exampleLibraries` and `verificationLibraries`, packages their jars
  (plus `verification-runner.jar`) without duplicating shared jars, and
  generates `index.txt` manifests;
- packages exercise, study guide, practice track, harness, and plugin
  descriptor resources;
- downloads a pinned Node (node-gradle), runs `npm ci`, `webTest` (`vitest run`),
  and `webUi` in `web/`, and packages the single self-contained `web/index.html`
  it produces. The page loads no network resources.

Runtime code must not assume dependency jar filenames. It consumes the generated
library index.

## Architectural Invariants

- There is at most one active practice execution per project.
- Durable attempts are independent of the currently open host project.
- Attempts and generated workspaces never mutate host project SDKs, roots, or
  build files.
- Full checks operate on saved source and fresh report directories.
- A result belongs to a content fingerprint; later edits make it stale.
- Reference solutions are test resources only.
- Generated directories require ownership markers before cleanup.
- Legacy formats remain readable until an explicit compatibility decision and
  migration removes them.
- Exercise tests and runners compile against Java 21 and AssertJ.
