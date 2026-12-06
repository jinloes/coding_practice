---
name: author-practice-exercise
description: Authors a new original practice-plugin coding exercise end-to-end (scaffold, manifest, tests, runner, workload, reference/known-wrong solutions, optional SVG diagram, guide/track registration, and validation).
---

# Author Practice Exercise

Use this skill when creating a new coding exercise in `practice-plugin/` (or adding a missing pattern to a study guide or company track).

## Rules

- Always read `.github/instructions/practice-plugin-content.instructions.md` and follow every manifest, test, runner, and workload invariant.
- Write 100% original statements, examples, and tests. Never copy or paraphrase third-party problem statements or company question lists.
- Never use JUnit 4, Hamcrest, `@ParameterizedTest`, `@TestFactory`, or `@Timeout` in exercise tests; use plain `@Test` + AssertJ.
- Keep `ExampleRunner.USAGE` byte-identical to `exercise.json`'s `inputSyntax`.

## Steps

1. **Choose ID & scaffold**
   - Pick a unique lowercase kebab-case `<id>` not in `practice-plugin/src/main/resources/exercises/index.txt`.
   - Run:
     ```bash
     python3 practice-plugin/scripts/catalog_tool.py scaffold <id> \
       --title "<Title>" --topics "<Primary,Secondary>" --difficulty <Easy|Medium|Hard>
     ```
2. **Author the 8 required files**
   - `src/main/resources/exercises/<id>/exercise.json`: original statement (`Contract` + `Examples`), structured `examples`, 3 progressive `hints`, `inputSyntax`, `sampleInput`, `intendedTime`, `intendedSpace`.
   - `Solution.java`: learner API only, throwing `UnsupportedOperationException("Implement <method>")`.
   - `ExamplesTest.java`: one plain `@Test` per visible example.
   - `CorrectnessTest.java`: dedicated tests for every clause in the statement's `Contract` section — every validation/exception branch, boundary/empty case, input-immutability or fresh-return guarantee, exact/64-bit arithmetic (with values that actually overflow 32-bit `int` intermediates), and every tie-breaker using **anti-correlated** inputs (higher-priority keys disagreeing with alphabetical and insertion order so omitting any comparator key fails).
   - `ExampleRunner.java`: no-arg examples (`Examples passed: N`) + custom-input parser with exact `USAGE`.
   - `Workload.java`: `UNIT`, `SIZES`, `prepare(int size)`, `run(Object state)`, `units(int size)`.
     - Use exact doubling `SIZES` (at least 2 consecutive `2x` pairs) and valid `ComplexityAnalysis` labels (`O(1)`, `O(log n)`, `O(n)`, `O(n log n)`, `O(n^2)`, `worse than O(n^2)`).
     - Scale active cardinality (distinct keys, values, or `k`) with `size` — never cap with a fixed `% constant` smaller than `size` (which disguises `O(n)`/`O(n log n)` solutions as `O(1)`).
     - On stateful data structures, call every query method `O(size)` times inside the timed loop, not once at the end.
     - Only divide by `size` in `units(size)` when `intendedTime` is per-operation (`O(1)` or `O(log n)`); whole-run `O(n)` workloads must return `1`.
     - Keep `prepare()` outside the timed region, ensure largest `rawNanos` clears 50 µs, and avoid BFS-allocated trees traversed by DFS (build trees in DFS order so cache misses don't skew ratios).
   - `src/test/resources/reference/<id>/Solution.java`: optimal reference solution (use `LinkedHashSet` rather than `HashSet` when taking `iterator().next()` from buckets that shrink, since `HashSet.iterator().next()` is `O(capacity)`).
   - `src/test/resources/known-wrong/<id>/Solution.java`: compiles cleanly against tests and fails at least one.
3. **Evaluate and author `diagram.svg` (required check)**
   - Explicitly decide whether a diagram clarifies the problem or its key invariant.
   - **Include `diagram.svg` when** the problem involves trees, graphs, 2D grids/matrices, intervals/timelines, linked-list pointers, histograms, water/elevation bars, or geometric layouts.
   - **Skip `diagram.svg` when** the problem is purely numeric/string/map manipulation where a picture adds no clarity.
   - When adding `src/main/resources/exercises/<id>/diagram.svg`:
     - Include a clear `<title>...</title>` tag (used as accessible `alt` text by `ExerciseDiagrams`).
     - Match the exact values/labels of one of the exercise's own visible examples.
     - Use a light `#f8f9fa` canvas with high-contrast strokes/text so it stays crisp in both dark and light IDE themes, with no external links or scripts.
4. **Register in manifests & similar-problem pins**
   - Append `<id>` to `practice-plugin/src/main/resources/exercises/index.txt`.
   - Add `<id>` to every matching study guide (`guides/<topic>.json`) and relevant practice track (`tracks/<track>.json`).
   - If the new exercise has a simpler **interview-accepted** approach distinct from a bonus **optimal** approach (e.g., DP vs. patience sorting, heap vs. Quickselect, hash set vs. O(1)-space trick), declare `"approaches"` in `exercise.json` with `tier: "interview-accepted"` and `tier: "optimal"` entries, and write the 3 `hints` to guide through the **interview-accepted** approach (mentioning the bonus optimal approach only as a brief note in Hint 3).
   - If the new exercise is a direct sibling or follow-up of existing catalog exercises, add an optional `"similar": [...]` array in its `exercise.json` (`SimilarExercises` treats pins symmetrically and auto-ranks remaining slots).
   - If a company track has a `recency/<track>.json` file, add `<id>` with its recency level (`high`, `medium`, or `low`).
5. **Validate & test**
   - Run `python3 practice-plugin/scripts/catalog_tool.py validate`.
   - Run:
     ```bash
     ./gradlew :practice-plugin:test \
       --tests "com.jinloes.practice_plugin.catalog.ExerciseCatalogTest" \
       --tests "com.jinloes.practice_plugin.catalog.GuideCatalogTest" \
       --tests "com.jinloes.practice_plugin.catalog.TrackCatalogTest" \
       -PcatalogOnly=<id> --console=plain
     ```
