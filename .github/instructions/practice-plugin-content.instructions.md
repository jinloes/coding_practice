---
applyTo: "practice-plugin/src/main/resources/{exercises,guides,tracks}/**,practice-plugin/src/test/resources/{reference,known-wrong}/**"
---

# Practice Plugin Content Authoring Rules

Apply these rules when adding or modifying exercises, study guides, practice
tracks, or reference/known-wrong solutions in `practice-plugin/`. Also consult
the "Adding An Exercise", "Adding A Study Guide", and "Adding A Practice Track"
sections of `practice-plugin/CODE-MAP.md`.

## Exercise Content Rules

Every exercise ID listed in `src/main/resources/exercises/index.txt` must
provide:

```text
src/main/resources/exercises/<id>/
  exercise.json
  Solution.java
  ExamplesTest.java
  CorrectnessTest.java
  ExampleRunner.java
  Workload.java
  diagram.svg          (optional offline SVG illustration with a <title> for alt text)
src/test/resources/reference/<id>/Solution.java
src/test/resources/known-wrong/<id>/Solution.java
```

The known-wrong candidate compiles against the shipped tests but must fail at
least one of them; `KnownWrongSolutions` loads it from the test resources.

- Every `exercise.json` must declare `"topics"` as a non-empty array of unique,
  non-blank topic strings (never a single `"topic"` field). List the primary
  domain or data structure first and include every applicable secondary pattern
  or sub-topic (for example `["Arrays", "Two Pointers"]` or
  `["Arrays", "Hash Maps"]`). Prefer existing canonical topic names (`Arrays`,
  `Backtracking`, `Binary Search`, `Binary Trees`, `Bit Manipulation`,
  `Data Structures`, `Dynamic Programming`, `Graphs`, `Greedy`, `Hash Maps`,
  `Heaps`, `Intervals`, `Linked Lists`, `Math`, `Matrices`, `Prefix Sums`,
  `Queues`, `Sliding Window`, `Stacks`, `Strings`, `Tries`, `Two Pointers`)
  before introducing a new one.
- Starters contain only the learner API, no `main`, assertions, or harness, and
  throw `UnsupportedOperationException("Implement <method>")`.
- `ExamplesTest.java` and `CorrectnessTest.java` use one plain `@Test` per
  case. Do not use `@ParameterizedTest`, `@TestFactory`, or `@Timeout` there:
  expected test counts come from counting `@Test` annotations, and a
  parameterized or dynamic test runs more tests than it declares, so the check
  reports an incomplete run. The verification runner already applies the
  learner's per-test timeout. Plugin tests under `src/test/` are not affected.
- Test counts must match the manifest-derived `exampleCount()` and
  `fullCount()`.
- **Contract-clause test coverage (required):** Audit every bullet in the
  statement's `Contract` section and ensure `CorrectnessTest.java` has a test
  that fails if that clause is violated:
  - **Multi-key ordering & tie-breakers:** Test every tie-breaking key
    independently with **anti-correlated** inputs where the earlier tie-breaker
    disagrees with later keys (such as alphabetical order) and with input
    insertion order. Never rely on an example where tie-break keys accidentally
    agree (for example `ada` count 2, `bob` count 2, `cam` count 1).
  - **Validation & exceptions:** Test every invalid input case that must throw
    (null, blank, negative, zero, out-of-range).
  - **Arithmetic & overflow:** When exact ratios, 64-bit totals, or large
    timestamps are required, use values that actually exceed 32-bit `int`
    intermediate products/sums or separate close fractions without truncation.
  - **Immutability & fresh returns:** When the contract forbids mutating inputs
    or requires returning a new collection, assert the input is unchanged and
    earlier returned snapshots are unaffected by later calls.
- Assert any legal answer when the contract permits multiple results.
- `ExampleRunner` must support no-argument visible examples and custom-input
  mode, use AssertJ for examples, and print `Examples passed: N` on success.
- The runner's `USAGE` value must be byte-identical to the manifest
  `inputSyntax`; invalid custom input must print it.
- `Workload` must declare `UNIT`, `SIZES`, `prepare`, `run`, and `units`.
  Preparation stays outside the timed region, mutable inputs are rebuilt for
  every repetition, `SIZES` contains at least two consecutive exact doubling
  pairs, active cardinality (distinct keys/values/`k`) scales with `size`
  rather than being capped at a constant modulo, query methods run `O(size)`
  times in stateful workloads, and complexity probes measure rather than assert.
- Intended complexity strings must be compatible with the classifier labels in
  `ComplexityAnalysis` (`O(1)`, `O(log n)`, `O(n)`, `O(n log n)`, `O(n^2)`, or
  `worse than O(n^2)`).
- **Diagrams (`diagram.svg`):** When authoring or updating an exercise, always
  evaluate whether a visual diagram makes the problem or its key invariant
  significantly clearer (especially trees, graphs, 2D grids/matrices, intervals,
  timelines, linked-list pointers, histograms, or water/elevation bars). When
  helpful, add an original offline `diagram.svg` inside
  `src/main/resources/exercises/<id>/`:
  - Include a descriptive `<title>` tag (used as accessible `alt` text by
    `ExerciseDiagrams`).
  - Match the exact numbers/labels of one of the exercise's own visible
    examples so the diagram and statement never disagree.
  - Use a light `#f8f9fa` background and high-contrast strokes/labels so the
    diagram is crisp in both dark and light IDE themes, with zero external
    fonts, images, or scripts.
- **Similar problems (`"similar"`):** `SimilarExercises` automatically computes
  similar problems for every exercise using shared topics, guides, tracks, and
  keywords. When adding a new exercise that is a direct follow-up or sibling of
  existing exercises (for example, a variant rate limiter or DP sibling), add an
  optional `"similar": ["<other-id>", ...]` array in its `exercise.json`
  (links are treated symmetrically so existing siblings automatically pick up
  the new problem, and `catalog_tool.py validate` checks every ID).
- **Multiple approaches (`"approaches"`):** Whenever a problem has a standard
  **interview-accepted** approach that is simpler than a bonus **optimal**
  approach (for example, `O(n^2)` DP vs. `O(n log n)` patience sorting for LIS,
  or heap vs. Quickselect, or `O(n)` space vs. Boyer-Moore / Floyd's `O(1)`
  space), declare an `"approaches"` array in `exercise.json` with entries
  `{ "name", "tier": "interview-accepted" | "optimal", "time", "space", "summary" }`.
  `ProblemView` displays both targets, `ComplexityReport` recognizes
  interview-accepted scaling, and `CoachPrompt` prioritizes helping learners
  land the interview-accepted approach first. For multi-approach exercises,
  structure the 3 hints to guide through the **interview-accepted** approach
  (Hint 1: gentle nudge; Hint 2: state/data structure/transition; Hint 3:
  interview-accepted complexity + a short **Bonus optimal** note).
  `catalog_tool.py validate` validates every `"approaches"` entry.

## Study Guide Content Rules

Every guide ID listed in `src/main/resources/guides/index.txt` (`GuideCatalog`)
must provide `src/main/resources/guides/<id>.json` with a matching `id`,
non-blank `title`, `summary`, and `lesson`, and a non-empty `exercises` array
of existing, non-duplicated exercise IDs.

- Lessons are original text in the `MarkdownHtml` subset (paragraphs, `- `
  bullets, inline code) and contain the label lines `How it works`,
  `When to reach for it`, `Common patterns`, and `Pitfalls`, each followed by
  bullets.
- Lessons teach the technique; they must not walk through a listed exercise's
  solution, which belongs to that exercise's hints.
- Guides never declare difficulty. Levels come from each exercise's manifest
  and must be `Easy`, `Medium`, or `Hard`.
- An exercise may appear in several guides. `GuideCatalogTest` validates
  invariants directly from `guides/index.txt` and manifests, and
  `python3 practice-plugin/scripts/catalog_tool.py validate` checks all
  exercises, guides, and tracks statically in under a second.

## Practice Track Content Rules

Every track ID listed in `src/main/resources/tracks/index.txt` (`TrackCatalog`)
must provide `src/main/resources/tracks/<id>.json` in the guide manifest schema
with a non-empty `exercises` array of existing, non-duplicated exercise IDs.
Tracks are hand-curated problem lists such as Blind 75 or a company list.

- Every summary must say the list is not an official or verified question
  list. Company tracks must also say they are approximate, and their notes must
  not claim specific questions.
- Notes are original text in the `MarkdownHtml` subset with the label lines
  `About this list`, `What to expect`, and `How to prepare`.
- Exercises on a track are original problems. Never copy or paraphrase
  third-party problem statements, and never scrape or copy third-party
  company-tag data (for example paid question-frequency lists) into a track.
- Track IDs must not collide with guide IDs. `TrackCatalogTest` validates
  invariants directly from `tracks/index.txt` and manifests, and
  `python3 practice-plugin/scripts/catalog_tool.py validate` checks all
  exercises, tracks, and recency files statically in under a second.
- Optional per-track recency files live at
  `src/main/resources/recency/<trackId>.json` (`trackId`, `updatedAt`, `note`,
  and `levels` mapping track exercise IDs to `high` / `medium` / `low` for the
  Green / Yellow / Red meter). Keep recency ratings approximate from public
  community discussion (via `.github/skills/refresh-track-recency/SKILL.md`);
  never copy paid frequency tables.
