# Algorithm Practice for IntelliJ IDEA

A reusable Java practice plugin with original algorithm and data-structure
exercises. Read a problem in the Practice tool window, implement its durable Java
attempt in the regular editor, run it on the visible examples or your own
input, and run the supplied correctness cases.

The plugin source lives here, but learners do not need to create a project,
module, folder, SDK, or Gradle import. It does not depend on this repository's
other modules or modify their exercises.

For interview-prep structure alongside the plugin, see the
[DSA Interview Study Guide](docs/README.md) (45-minute coding interview
playbook, pattern recognition and Java complexity cheat sheet, and 4-week /
8-week study plans).

## Build and install

The initial target is IntelliJ IDEA **2026.2.3**, build **262.10968.63**. The
plugin requires the bundled Java plugin (and uses the bundled JCEF plugin when
present, falling back to Swing HTML otherwise). Plugin development uses JDK 25;
exercise compilation uses Java 21's language level and API (`--release 21`).

From the repository root, with `JAVA_HOME` pointing to JDK 25:

```bash
./gradlew :practice-plugin:buildPlugin
```

To use a locally installed IDE instead of downloading the pinned SDK:

```bash
./gradlew :practice-plugin:buildPlugin \
  -PidePath="/Applications/IntelliJ IDEA CE.app"
```

Install `practice-plugin/build/distributions/practice-plugin-1.0-SNAPSHOT.zip`
using **Settings > Plugins > gear menu > Install Plugin from Disk**, then restart
if prompted. This is a local development distribution, not a Marketplace release.

To launch an isolated development IDE using the newest locally installed
IntelliJ IDEA build (or the pinned SDK with `runIde`):

```bash
./gradlew :practice-plugin:runLocalIde   # newest locally installed IntelliJ build
./gradlew :practice-plugin:runIde        # pinned target platform
```

Open either the repository root (for **Algorithm Practice Sandbox (runLocalIde)** in
`.run/`, alongside `system-design-plugin` and the Java modules) or
`practice-plugin/` standalone (for **Sandbox IDE (runLocalIde)** in
`practice-plugin/.run/`). Run it to launch the sandbox, or debug it to attach to
the sandbox IDE and breakpoint plugin code. `runLocalIde` auto-discovers the
newest locally installed IntelliJ IDEA build (Ultimate preferred over
Community) and opens a pre-trusted sandbox workspace with the Practice tool
window visible. Set `idePath` in root `gradle.properties`,
`practice-plugin/gradle.properties`, or `~/.gradle/gradle.properties` to override
the discovered IDE path (or to build against a local installation instead of
downloading the pinned SDK).

## Practice workflow

1. Open **View > Tool Windows > Practice**.
2. Choose a problem and click **Start Attempt** (or **Open Solution** /
   **Open Solution.java** when an attempt already exists, or double-click or
   press **Enter** in the exercise list). If active filters hide all exercises,
   click **Reset filters** in the header, empty list, or Problem tab to restore
   the full catalog. Creating an attempt writes
   `algorithm-practice/attempts/<exercise-id>/<attempt-id>/src/main/java/`
   `com/jinloes/practice/Solution.java` below the IDE configuration directory,
   opens it, and remembers it from every host project. **New Attempt** creates a
   distinct attempt and never overwrites an earlier one.
3. Write only the requested API in the opened `Solution.java`. Starters contain
   no main method, assertions, or test harness. The Problem tab shows three
   structured input/output examples, a **Custom input format** section with
   **Copy sample input** and **Run sample** controls, **Easier warm-up
   problems** on Medium and Hard exercises (filterable by topic/data
   structure/algorithm so you can step down to an easier version for practice),
   and **Similar problems**.
4. **Run Examples** (available on both the Problem tab and the run toolbar)
   generates a temporary AssertJ-backed `ExampleRunner.java`
   outside durable storage, compiled and launched against the AssertJ jars the
   plugin bundles, and **Debug Examples** launches those visible examples under
   the debugger. **Run With Input...** prompts for one case, shows that
   exercise's input syntax and a sample, and passes it to the same runner as a
   program argument. Custom input prints what the solution returned instead of
   asserting, so you can explore values the visible examples do not cover.
   **Debug With Input...** prompts the same way and launches that case under the
   debugger. Every mode uses a temporary native Application configuration, so a
   breakpoint in the solution gives IntelliJ's usual stepping and variable
   inspection. After a run the **Results** banner says whether the examples
   passed, did not finish successfully, or could not run; custom input only
   points you to the Run console. On the **Hints** tab, **Reveal Hint** unlocks
   progressive formatted hints (`Reveal Hint 1 of 3` .. `3 of 3`) once an
   attempt is selected and disables automatically after all hints are revealed.
5. **Check Solution** copies the saved solution and bundled tests to a unique
   plugin-owned workspace, compiles them with `javac --release 21`, and executes
   examples and additional correctness cases offline against bundled JUnit and
   AssertJ jars in an isolated child JVM. Read the **Results** tab for a summary
   and assertion details, or the native **Run** console for compiler diagnostics
   and process output. When every test passes, a separate child JVM measures how
   the saved solution scales and reports the result alongside the exercise's
   intended complexity. While editing `Solution.java`, you can also invoke
   **Start or Open Attempt**, **Run Examples**, **Debug Examples**,
   **Check Solution**, and **Stop Practice Run** from **Tools > Algorithm
   Practice**, **Find Action**, or custom **Settings > Keymap** shortcuts.
6. **AI Coach** (available on the **Coach** tab and via **Ask AI Coach** on the
   **Results** tab) is available as soon as you start or resume an attempt:
   before running **Check Solution**, you can use **Guide me** (Socratic nudge
   toward a clean interview-accepted approach without spoilers), **Trace an
   example**, or ask a free-form question (with automatic ELI5-style coaching
   for DP, graphs, backtracking, tries, bit manipulation, and Hard problems).
   Once at least one full **Check Solution** finishes with a terminal result
   (`PASSED`, `ASSERTION_FAILED`, `COMPILATION_FAILED`, `RUNTIME_ERROR`, or
   `TIMED_OUT`), post-check actions also unlock: **Diagnose my attempt**,
   **Translate my approach** (stepping toward a clean interview-accepted
   approach first), and **Compare with optimal** (contrasting interview-accepted
   and bonus optimal approaches inferred from the problem statement, since
   bundled reference solutions are never sent). Each request runs the local GitHub
   Copilot CLI (`copilot`) in an isolated empty scratch directory with tools,
   file access, URL fetches, and custom instructions disabled, using the current
   editor buffer (including unsaved edits). Configure the CLI path, model
   (fetched dynamically via the Copilot SDK), timeout (`15`–`600` seconds), and
   an optional **Automatically analyze Big-O complexity after a passing check**
   toggle from **AI Coach Settings**. When enabled, a passing check triggers a
   tool-free AI time/space derivation (cached by solution fingerprint) displayed
   on the **Results** tab alongside the empirical runtime and allocation probe.

The catalog is defined in `src/main/resources/exercises/index.txt` (which lists
every exercise ID in display order) and spans Easy, Medium, and Hard problems
across all major interview topics. Browse them in the Practice tool window by
topic, difficulty, guide, or track. Each exercise has an explicit contract and
three optional hints. The last hint discusses the intended complexity.

## Study guides

Pick a topic in the **Guide** selector above the filters to study one interview
data structure or technique: Hash Maps and Sets, Two Pointers, Sliding Window,
Stacks and Queues, Linked Lists, Binary Search, Prefix Sums, Heaps and Priority
Queues, Graphs and Topological Sort, Binary Trees and Search Trees, Tries,
Backtracking, Dynamic Programming, Intervals, Bit Manipulation, Matrices and
Grids, Greedy, or Math and Geometry. The **Study Guide** tab shows a short
lesson (how it works, when to reach for it, common patterns, and pitfalls) and
the guide's problems grouped Easy, Medium, and Hard with your pass progress.
The exercise list narrows to those problems, easiest first, and the other
filters still apply. One problem can belong to several guides; with
**All guides** selected, the tab lists the guides that include the selected
problem.

## Practice tracks

Pick a list in the **Track** selector next to the guide selector to work
through a curated set of problems. Tracks can also include an optional
approximate recency meter (**Green** = Recent, **Yellow** = Moderate,
**Red** = Older) backed by `src/main/resources/recency/<trackId>.json` (or a
local override in `~/.practice-plugin/recency/<trackId>.json` refreshed with
the `refresh-track-recency` skill without rebuilding the plugin). When a track
has recency ratings, you can sort its problems by **Most recent** (Recent,
Moderate, Older) in both the catalog filter bar and the **Practice Track**
view. Bundled
tracks:

- **Blind 75**: original practice versions of the 75 problems on the widely
  shared Blind 75 interview list, covering arrays, binary, dynamic programming,
  graphs, intervals, linked lists, matrices, strings, trees, and heaps. The
  statements, examples, and tests are written for this plugin, not copied.
- **Grind 75**: original practice versions of the 75 problems on the widely
  shared Grind 75 study plan, with balanced Easy, Medium, and Hard coverage.
- **NeetCode 150**: original practice versions of the NeetCode 150 study list,
  which keeps the Blind 75 and adds 75 more problems on stacks, backtracking,
  advanced graphs, two-dimensional dynamic programming, greedy, and math.
- **Coding Patterns**: a pattern-based curriculum organizing core interview
  exercises around reusable techniques (two pointers, sliding windows,
  fast/slow pointers, linked-list reversal, trees, graphs, binary search,
  backtracking, heaps, tries, intervals, and dynamic programming).
- **AI Recommended DSA**: an AI-curated 60-problem curriculum (Easy, Medium,
  and Hard) spanning core data structures implemented from scratch (stacks,
  circular queues, chained hash tables, binary heaps, prefix trees,
  disjoint-set union, Fenwick trees, LRU/LFU caches) and classic algorithms
  (two pointers, sliding windows, prefix sums, binary search, BFS/DFS,
  bipartite 2-coloring, topological sort, Dijkstra, Tarjan bridges,
  backtracking, and dynamic programming).
- **Google**: problems whose patterns are commonly reported in Google coding
  interviews. Company tracks are approximate and are not copied from any
  company-tag service.
- **Apple**: Easy, Medium, and Hard problems whose patterns are commonly
  reported in Apple coding interviews, including string parsing, grid and
  image transforms, and small data-structure designs.
- **Atlassian**: Easy, Medium, and Hard problems whose patterns are commonly
  reported in Atlassian coding and code-design interviews, including rate
  limiting, collection storage aggregation, wildcard path routing, ranked
  voting, and stateful grid simulation.
- **Meta**: Easy, Medium, and Hard problems focused on two-pointer string/array
  checks, prefix sums, trees, graph BFS/DFS, sliding windows, intervals, and
  heaps.
- **Amazon**: Easy, Medium, and Hard problems covering autocomplete and tries,
  heaps and top-k selection, grid BFS, greedy scheduling, caches, and sliding
  windows.
- **Stripe**: Easy, Medium, and Hard problems focused on HTTP header and string
  parsing, shop/schedule penalty optimization, rate limiting, route matching,
  and stateful APIs.
- **Anthropic**: Easy, Medium, and Hard problems covering in-memory filesystems,
  versioned snapshots, caches, task scheduling, rate limiting, and dependency
  ordering.
- **Databricks**: Easy, Medium, and Hard problems covering snapshot arrays,
  time-series counters, k-way merging, interval coverage, caches, and
  sliding-window aggregations.
- **OpenAI**: Easy, Medium, and Hard problems covering transactional KV stores,
  versioned snapshots, in-memory filesystems, LRU/LFU caches, lazy iterators,
  rate limiters, and task schedulers.
- **Uber & DoorDash**: Easy, Medium, and Hard problems focused on transit and
  grid shortest paths, weighted job scheduling, spatial heaps, intervals, and
  currency/dispatch graphs.
- **Microsoft**: Easy, Medium, and Hard problems covering linked lists, binary
  trees and codecs, matrix transforms, string parsing, iterators, and caches.
- **Coinbase & Airbnb**: Easy, Medium, and Hard problems covering transactional
  KV stores, currency exchange graphs, lazy iterators, limit order books,
  filesystems, and range modules.
- **Bloomberg & Citadel**: Easy, Medium, and Hard problems covering limit order
  books, currency exchange graphs, streaming medians and leaderboards, LRU/LFU
  caches, monotonic stacks, and trading DP.

Tracks are hand curated from the plugin's own original exercises; they are not
official, verified, or leaked question lists. When a track is open without a
study guide selected, the guide tab switches to **Practice Track** and shows the
track's notes (about the list, what to expect, and how to prepare) and its
problems grouped by difficulty with your pass progress. Choosing a guide as
well narrows that guide to the problems in the track, and the other filters
still apply.

## What a passing result means

- All expected tests from a **fresh full check** completed without failures or
  skips. Running examples or custom input alone never marks an attempt passed.
- Reports are read from a unique directory for each execution, so an old report
  can never turn into a new pass.
- Results refer to the saved files that were checked. Edits make a previous
  result stale; save and check again. A historical pass remains visible.
- Tests are intentionally inspectable and editable. This is not a tamper-proof
  judge or proof of correctness for every possible input.
- The scaling measurement is advisory and never decides a pass or a failure. It
  times the solution on doubling inputs and counts cumulative bytes allocated
  (shown as **Allocation (measured)** rather than peak live heap, since
  short-lived loop churn such as `HashSet` nodes or boxed primitives can scale
  O(n) even when live space is O(1)), displaying
  the doubling ratios (or constant-space threshold) that produced each growth
  classification, so it describes observed growth on this machine under its
  current load rather than static code analysis or proof of complexity. Enable
  auto-analyze Big-O in **AI Coach Settings** or use **Ask AI Coach** for a
  line-by-line Big-O derivation from your code. Timing
  at these sizes cannot separate O(1) from O(log n) or
  O(n) from O(n log n), so those are reported as one range. A per-operation
  time can be legitimately tiny for a fast solution; only a measured call whose
  own total wall-clock time was too brief for the timer to trust is reported
  as inconclusive rather than guessed, and the same applies to noisy readings.
- No LeetCode account, scraping, remote submission, AI service, or telemetry is
  involved. Statements and tests are original content bundled with the plugin.

## Execution and storage

Each opened attempt receives its own non-persistent Java module with real content
and source roots, Java 21 language/API level, and a usable JDK 21 or newer. The
plugin prefers the host project SDK, then another registered JDK, then a temporary
SDK backed by the full IDE runtime. It never changes the host project SDK, roots,
build files, or persistent module metadata. Full checks compile and run the saved
solution in isolated child JVMs; learner and test code never run in the IDE
process.

Default limits are 5 seconds per test, 60 seconds for test execution, and a
256 MiB test heap. Change these with **Limits** in the Practice tool window.
The advisory scaling measurement has a separate 10-second child deadline
(its cooperative workload budget is about six seconds), plus up to five seconds
for owned-tree cleanup. An expired measurement is unavailable, not a failed
correctness check. A separate 30-second coordinator limit detects probing
or cleanup failure.
Compilation has a separate 60-second startup limit.
**Stop** cancels the owned execution; timed-out checks stop their owned process
tree. Example, custom-input, and debug runs have no automatic timeout, so
breakpoints remain usable.

These process boundaries are **not a security sandbox**: learner code runs with
your user permissions. Run only trusted local code. Bundled JUnit and AssertJ
jars are extracted locally, so example runs and full checks both work offline
from first use.

Solutions live below the IDE configuration path in the durable
`algorithm-practice/attempts/` hierarchy. Progress, limits, AI Coach settings
and per-attempt conversation history (capped at 20 turns), selected attempts,
revealed hints, fingerprints, and
historical passes are stored in a non-roaming application setting keyed by attempt
ID; they are not uploaded or synchronized. Full-check workspaces and reports are
created below the IDE system path, marked for ownership, and removed after
terminal runs. **Clean Generated Artifacts** removes only marked,
confirmed-inactive harness, output, and verification leftovers; attempts and
host or legacy files are never cleanup targets.

When the current project is a marked project created by an earlier plugin
version, **Import Legacy Attempts** validates and copies each valid attempt once.
Originals remain untouched. Selections, hints, historical-pass dates, and valid
execution limits (when managed limits are still at their defaults) are migrated,
while every imported attempt starts at `NOT_RUN` and requires a fresh full
check. Invalid, missing, foreign, or redirecting entries are skipped.

## Development

See [ARCHITECTURE.md](ARCHITECTURE.md) for component boundaries, runtime flows,
storage, lifecycle, and security assumptions. See [CODE-MAP.md](CODE-MAP.md) for the
package map, coding conventions, exercise extension procedure, and validation
checklists. Both documents are maintained as part of code changes that affect
their contents.

```bash
./practice-plugin/gradlew -p practice-plugin \
  -PidePath="/Applications/IntelliJ IDEA CE.app" test buildPlugin
```

Tests use JUnit Jupiter and AssertJ. Content fixtures keep reference solutions
under `src/test/resources/reference/`, separate from the shipped starter
templates. The catalog tests compile exercise sources with `--release 21` and
exercise the actual bundled test suites.

The IntelliJ fixture harness needs a runtime-only JUnit 4 compatibility
dependency. This is an approved exception for the SDK bootstrap only: plugin
tests are authored with Jupiter, and neither generated projects nor the shipped
plugin depend on JUnit 4.

To add content, append a stable ID to `src/main/resources/exercises/index.txt`
and add `exercise.json` (an original statement, three hints, structured visible
examples, `inputSyntax`, `sampleInput`, and intended time/space complexity),
`Solution.java`, `ExamplesTest.java`, `CorrectnessTest.java`,
`ExampleRunner.java`, and `Workload.java` under
`src/main/resources/exercises/<id>/`. Keep tests deterministic, use individual
`@Test` methods, validate equivalent legal answers rather than one particular
implementation, and add an author-only reference fixture under
`src/test/resources/reference/<id>/Solution.java` plus a deliberately wrong
candidate under `src/test/resources/known-wrong/<id>/Solution.java`. Tests and
the example runner assert with AssertJ; bundled jars in
`resources/example-libraries/` and `resources/verification-libraries/` come from
the `exampleLibraries` and `verificationLibraries` configurations in
`build.gradle`.

Not included: other solution languages, arbitrary existing-project injection,
remote judging, secure hidden tests, visualizations, automatic complexity
grading, cloud sync, or Marketplace publishing.
