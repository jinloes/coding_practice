#!/usr/bin/env python3
"""Fast static validator and scaffolder for practice-plugin catalog content.

Usage:
  python3 practice-plugin/scripts/catalog_tool.py validate
  python3 practice-plugin/scripts/catalog_tool.py scaffold <id> --title "..." --topics "Arrays,Two Pointers" --difficulty Easy|Medium|Hard
"""

from __future__ import annotations

import argparse
import json
import re
import sys
import time
from pathlib import Path

VALID_ID = re.compile(r"^[a-z0-9]+(-[a-z0-9]+)*$")
TEST_ANNOTATION = re.compile(r"@Test\b")
DIFFICULTIES = ["Easy", "Medium", "Hard"]
DIFFICULTY_ORDER = {d: i for i, d in enumerate(DIFFICULTIES)}
REQUIRED_EXERCISE_FILES = [
    "exercise.json",
    "Solution.java",
    "ExamplesTest.java",
    "CorrectnessTest.java",
    "ExampleRunner.java",
    "Workload.java",
]
TRACK_NOTE_SECTIONS = ("About this list", "What to expect", "How to prepare")
GUIDE_LESSON_SECTIONS = ("How it works", "When to reach for it", "Common patterns", "Pitfalls")
STUDY_LIST_IDS = {"blind-75", "grind-75", "neetcode-150", "coding-patterns", "ai-recommended-dsa"}
VALID_COMPLEXITY_LABELS = {"O(1)", "O(log n)", "O(n)", "O(n log n)", "O(n^2)", "worse than O(n^2)"}
SIZES_RE = re.compile(r"SIZES\s*=\s*\{([^}]+)\}")
UNIT_RE = re.compile(r'UNIT\s*=\s*"([^"]+)"')
UNITS_BODY_RE = re.compile(r"units\s*\([^)]*\)\s*\{([^}]+)\}", re.S)


def _parse_java_int(expr: str) -> int | None:
    cleaned = expr.replace("_", "").strip()
    if "<<" in cleaned:
        parts = cleaned.split("<<")
        if len(parts) == 2 and parts[0].strip().isdigit() and parts[1].strip().isdigit():
            return int(parts[0].strip()) << int(parts[1].strip())
        return None
    return int(cleaned) if cleaned.isdigit() else None


def plugin_root() -> Path:
    return Path(__file__).resolve().parent.parent


def read_index(path: Path, label: str, errors: list[str]) -> list[str]:
    if not path.is_file():
        errors.append(f"Missing {label}: {path}")
        return []
    ids: list[str] = []
    seen: set[str] = set()
    for raw in path.read_text(encoding="utf-8").splitlines():
        entry = raw.strip()
        if not entry:
            continue
        if not VALID_ID.match(entry):
            errors.append(f"Invalid ID in {label}: {entry!r}")
        if entry in seen:
            errors.append(f"Duplicate ID in {label}: {entry!r}")
        seen.add(entry)
        ids.append(entry)
    return ids


def validate_exercises(root: Path, errors: list[str]) -> dict[str, dict]:
    ex_dir = root / "src/main/resources/exercises"
    ref_dir = root / "src/test/resources/reference"
    wrong_dir = root / "src/test/resources/known-wrong"
    indexed = read_index(ex_dir / "index.txt", "exercises/index.txt", errors)
    indexed_set = set(indexed)

    for label, d in (("exercises", ex_dir), ("reference", ref_dir), ("known-wrong", wrong_dir)):
        dirs = {p.name for p in d.iterdir() if p.is_dir()} if d.is_dir() else set()
        missing = sorted(indexed_set - dirs)
        extra = sorted(dirs - indexed_set)
        if missing:
            errors.append(f"{label} missing directories for indexed IDs: {missing}")
        if extra:
            errors.append(f"{label} has unindexed directories: {extra}")

    titles: dict[str, str] = {}
    manifests: dict[str, dict] = {}
    for ex_id in indexed:
        d = ex_dir / ex_id
        for fname in REQUIRED_EXERCISE_FILES:
            if not (d / fname).is_file():
                errors.append(f"{ex_id}: missing {fname}")
        if not (ref_dir / ex_id / "Solution.java").is_file():
            errors.append(f"{ex_id}: missing reference/Solution.java")
        if not (wrong_dir / ex_id / "Solution.java").is_file():
            errors.append(f"{ex_id}: missing known-wrong/Solution.java")

        manifest_path = d / "exercise.json"
        if not manifest_path.is_file():
            continue
        try:
            data = json.loads(manifest_path.read_text(encoding="utf-8"))
        except json.JSONDecodeError as exc:
            errors.append(f"{ex_id}/exercise.json: invalid JSON: {exc}")
            continue
        manifests[ex_id] = data

        title = data.get("title", "")
        if not isinstance(title, str) or not title.strip():
            errors.append(f"{ex_id}: blank title")
        elif title in titles:
            errors.append(f"{ex_id}: duplicate title {title!r} (also used by {titles[title]})")
        else:
            titles[title] = ex_id

        difficulty = data.get("difficulty")
        if difficulty not in DIFFICULTY_ORDER:
            errors.append(f"{ex_id}: invalid difficulty {difficulty!r}")

        if "topic" in data:
            errors.append(f"{ex_id}: use 'topics' array instead of single 'topic'")
        topics = data.get("topics")
        if (
            not isinstance(topics, list)
            or not topics
            or any(not isinstance(t, str) or not t.strip() for t in topics)
            or len(topics) != len(set(topics))
        ):
            errors.append(f"{ex_id}: topics must be a non-empty list of unique non-blank strings")

        hints = data.get("hints")
        if not isinstance(hints, list) or len(hints) != 3 or any(not isinstance(h, str) or not h.strip() for h in hints):
            errors.append(f"{ex_id}: hints must be 3 non-blank strings")

        statement = data.get("statement", "")
        if "Contract" not in statement or "Examples" not in statement:
            errors.append(f"{ex_id}: statement must include Contract and Examples sections")

        input_syntax = data.get("inputSyntax", "")
        sample_input = data.get("sampleInput", "")
        if not (
            isinstance(input_syntax, str)
            and isinstance(sample_input, str)
            and input_syntax.startswith("Input: ")
            and "for example: " in input_syntax
            and input_syntax.endswith(sample_input)
        ):
            errors.append(f"{ex_id}: inputSyntax must start with 'Input: ', contain 'for example: ', and end with sampleInput")

        runner_path = d / "ExampleRunner.java"
        if runner_path.is_file():
            runner = runner_path.read_text(encoding="utf-8")
            if input_syntax and input_syntax not in runner:
                errors.append(f"{ex_id}/ExampleRunner.java: missing verbatim inputSyntax")
            for required in (
                "class ExampleRunner",
                "public static void main(String[] args)",
                "import static org.assertj.core.api.Assertions.assertThat",
                "if (args.length > 0) {",
                "private static void runInput(String input)",
            ):
                if required not in runner:
                    errors.append(f"{ex_id}/ExampleRunner.java: missing {required!r}")
            for forbidden in ("org.junit", "org.hamcrest", "throw new AssertionError"):
                if forbidden in runner:
                    errors.append(f"{ex_id}/ExampleRunner.java: forbidden {forbidden!r}")

        starter_path = d / "Solution.java"
        if starter_path.is_file():
            starter = starter_path.read_text(encoding="utf-8")
            if "UnsupportedOperationException(\"Implement " not in starter:
                errors.append(f"{ex_id}/Solution.java: starter must throw UnsupportedOperationException(\"Implement ...\")")
            for forbidden in ("static void main", "@Test", "assertEquals", "assertPair", "assertValues"):
                if forbidden in starter:
                    errors.append(f"{ex_id}/Solution.java: starter contains forbidden {forbidden!r}")
            if re.search(r"public\s+static\s+(?:final\s+)?class\s+\w+", starter) and "public String toString()" not in starter:
                errors.append(f"{ex_id}/Solution.java: nested static class must override toString() for readable assertion output")

        examples = data.get("examples")
        ex_count = len(examples) if isinstance(examples, list) else -1
        examples_test_count = 0
        correctness_test_count = 0
        for tname in ("ExamplesTest.java", "CorrectnessTest.java"):
            tpath = d / tname
            if not tpath.is_file():
                continue
            src = tpath.read_text(encoding="utf-8")
            if "import static org.assertj.core.api.Assertions.assertThat" not in src:
                errors.append(f"{ex_id}/{tname}: must use AssertJ assertThat")
            for forbidden in (
                "org.junit.jupiter.api.Assertions",
                "org.hamcrest",
                "throw new AssertionError",
                "@Timeout",
                "@ParameterizedTest",
                "@TestFactory",
                f"public class {tname[:-5]}",
            ):
                if forbidden in src:
                    errors.append(f"{ex_id}/{tname}: forbidden {forbidden!r}")
            count = len(TEST_ANNOTATION.findall(src))
            if tname == "ExamplesTest.java":
                examples_test_count = count
            else:
                correctness_test_count = count

        if ex_count != examples_test_count:
            errors.append(f"{ex_id}: exercise.json has {ex_count} examples but ExamplesTest has {examples_test_count} @Test methods")
        if correctness_test_count <= 0:
            errors.append(f"{ex_id}: CorrectnessTest must have at least 1 @Test method")

        for field in ("intendedTime", "intendedSpace"):
            val = data.get(field)
            if val not in VALID_COMPLEXITY_LABELS:
                errors.append(f"{ex_id}: {field} {val!r} is not compatible with ComplexityAnalysis")

        workload_path = d / "Workload.java"
        if workload_path.is_file():
            wl = workload_path.read_text(encoding="utf-8")
            m_sizes = SIZES_RE.search(wl)
            if not m_sizes:
                errors.append(f"{ex_id}/Workload.java: missing SIZES array")
            else:
                parsed = [_parse_java_int(tok) for tok in m_sizes.group(1).split(",") if tok.strip()]
                if any(v is None or v <= 0 for v in parsed):
                    errors.append(f"{ex_id}/Workload.java: unparseable or non-positive entry in SIZES")
                else:
                    doubling_pairs = sum(1 for i in range(1, len(parsed)) if parsed[i] == parsed[i - 1] * 2)
                    if doubling_pairs < 2:
                        errors.append(
                            f"{ex_id}/Workload.java: SIZES {parsed} must include at least 2 consecutive doubling pairs"
                        )
            m_unit = UNIT_RE.search(wl)
            m_units = UNITS_BODY_RE.search(wl)
            unit_label = m_unit.group(1) if m_unit else ""
            units_body = m_units.group(1).strip() if m_units else ""
            if (
                data.get("intendedTime") in ("O(n)", "O(n log n)")
                and "size" in units_body
                and unit_label not in ("search", "query")
            ):
                errors.append(
                    f"{ex_id}/Workload.java: units(size) divides by size ({units_body!r}) with whole-run intendedTime {data.get('intendedTime')!r}"
                )

    for ex_id, data in manifests.items():
        similar = data.get("similar")
        if similar is None:
            continue
        if not isinstance(similar, list):
            errors.append(f"{ex_id}: similar must be an array of exercise IDs")
            continue
        seen_sim: set[str] = set()
        for sim_id in similar:
            if not isinstance(sim_id, str) or not sim_id.strip():
                errors.append(f"{ex_id}: similar contains non-string or blank ID")
            elif sim_id == ex_id:
                errors.append(f"{ex_id}: similar must not reference itself")
            elif sim_id in seen_sim:
                errors.append(f"{ex_id}: duplicate similar ID {sim_id!r}")
            elif sim_id not in manifests:
                errors.append(f"{ex_id}: unknown similar exercise {sim_id!r}")
            else:
                seen_sim.add(sim_id)

    valid_tiers = {"interview-accepted", "optimal"}
    for ex_id, data in manifests.items():
        approaches = data.get("approaches")
        if approaches is None:
            continue
        if not isinstance(approaches, list) or not approaches:
            errors.append(f"{ex_id}: approaches must be a non-empty array")
            continue
        for idx, entry in enumerate(approaches):
            if not isinstance(entry, dict):
                errors.append(f"{ex_id}: approaches[{idx}] must be an object")
                continue
            for field in ("name", "tier", "time", "space", "summary"):
                if not isinstance(entry.get(field), str) or not entry[field].strip():
                    errors.append(f"{ex_id}: approaches[{idx}] missing non-blank {field}")
            if entry.get("tier") not in valid_tiers:
                errors.append(f"{ex_id}: approaches[{idx}] invalid tier {entry.get('tier')!r}")

    return manifests


def validate_tracks(root: Path, manifests: dict[str, dict], errors: list[str]) -> int:
    tracks_dir = root / "src/main/resources/tracks"
    indexed = read_index(tracks_dir / "index.txt", "tracks/index.txt", errors)
    disk = {p.stem for p in tracks_dir.glob("*.json")} if tracks_dir.is_dir() else set()
    missing = sorted(set(indexed) - disk)
    extra = sorted(disk - set(indexed))
    if missing:
        errors.append(f"tracks/ missing json files for indexed IDs: {missing}")
    if extra:
        errors.append(f"tracks/ has unindexed json files: {extra}")

    for track_id in indexed:
        path = tracks_dir / f"{track_id}.json"
        if not path.is_file():
            continue
        try:
            data = json.loads(path.read_text(encoding="utf-8"))
        except json.JSONDecodeError as exc:
            errors.append(f"tracks/{track_id}.json: invalid JSON: {exc}")
            continue
        summary = data.get("summary", "")
        if "not an official or verified question list" not in summary:
            errors.append(f"tracks/{track_id}.json: summary missing official-list disclaimer")
        if track_id not in STUDY_LIST_IDS and "Approximate" not in summary:
            errors.append(f"tracks/{track_id}.json: company track summary must contain 'Approximate'")

        lesson_lines = {line.strip() for line in data.get("lesson", "").splitlines()}
        for sec in TRACK_NOTE_SECTIONS:
            if sec not in lesson_lines:
                errors.append(f"tracks/{track_id}.json: lesson missing section {sec!r}")

        ex_ids = data.get("exercises", [])
        if len(ex_ids) != len(set(ex_ids)):
            errors.append(f"tracks/{track_id}.json: duplicate exercises")
        present_diffs: set[str] = set()
        for ex_id in ex_ids:
            if ex_id not in manifests:
                errors.append(f"tracks/{track_id}.json: unknown exercise {ex_id!r}")
            else:
                present_diffs.add(manifests[ex_id].get("difficulty", ""))
        if track_id not in STUDY_LIST_IDS:
            for diff in DIFFICULTIES:
                if diff not in present_diffs:
                    errors.append(f"tracks/{track_id}.json: company track missing {diff} exercise")

    return len(indexed)


def validate_guides(root: Path, manifests: dict[str, dict], errors: list[str]) -> int:
    guides_dir = root / "src/main/resources/guides"
    indexed = read_index(guides_dir / "index.txt", "guides/index.txt", errors)
    disk = {p.stem for p in guides_dir.glob("*.json")} if guides_dir.is_dir() else set()
    missing = sorted(set(indexed) - disk)
    extra = sorted(disk - set(indexed))
    if missing:
        errors.append(f"guides/ missing json files for indexed IDs: {missing}")
    if extra:
        errors.append(f"guides/ has unindexed json files: {extra}")

    in_any_guide: set[str] = set()
    for guide_id in indexed:
        path = guides_dir / f"{guide_id}.json"
        if not path.is_file():
            continue
        try:
            data = json.loads(path.read_text(encoding="utf-8"))
        except json.JSONDecodeError as exc:
            errors.append(f"guides/{guide_id}.json: invalid JSON: {exc}")
            continue
        if not isinstance(data.get("summary"), str) or not data["summary"].strip():
            errors.append(f"guides/{guide_id}.json: blank summary")
        lesson_lines = {line.strip() for line in data.get("lesson", "").splitlines()}
        for sec in GUIDE_LESSON_SECTIONS:
            if sec not in lesson_lines:
                errors.append(f"guides/{guide_id}.json: lesson missing section {sec!r}")
        ex_ids = data.get("exercises", [])
        if not ex_ids:
            errors.append(f"guides/{guide_id}.json: empty exercises list")
        if len(ex_ids) != len(set(ex_ids)):
            errors.append(f"guides/{guide_id}.json: duplicate exercises")
        for ex_id in ex_ids:
            if ex_id not in manifests:
                errors.append(f"guides/{guide_id}.json: unknown exercise {ex_id!r}")
            else:
                in_any_guide.add(ex_id)

    unguided = sorted(set(manifests) - in_any_guide)
    if unguided:
        errors.append(f"exercises not listed in any study guide: {unguided}")

    return len(indexed)


def validate_recency(root: Path, errors: list[str]) -> int:
    recency_dir = root / "src/main/resources/recency"
    if not recency_dir.is_dir():
        return 0
    tracks_dir = root / "src/main/resources/tracks"
    valid_levels = {"high", "medium", "low"}
    files = sorted(recency_dir.glob("*.json"))
    for path in files:
        track_id = path.stem
        track_path = tracks_dir / f"{track_id}.json"
        if not track_path.is_file():
            errors.append(f"recency/{path.name}: no matching track {track_id!r}")
            continue
        try:
            data = json.loads(path.read_text(encoding="utf-8"))
        except json.JSONDecodeError as exc:
            errors.append(f"recency/{path.name}: invalid JSON: {exc}")
            continue
        if data.get("trackId") != track_id:
            errors.append(f"recency/{path.name}: trackId {data.get('trackId')!r} != {track_id!r}")
        for field in ("updatedAt", "note"):
            if not isinstance(data.get(field), str) or not data[field].strip():
                errors.append(f"recency/{path.name}: missing non-blank {field}")
        levels = data.get("levels")
        if not isinstance(levels, dict):
            errors.append(f"recency/{path.name}: levels must be an object")
            continue
        try:
            track_exercises = set(json.loads(track_path.read_text(encoding="utf-8")).get("exercises", []))
        except json.JSONDecodeError:
            continue
        for ex_id, level in levels.items():
            if ex_id not in track_exercises:
                errors.append(f"recency/{path.name}: exercise {ex_id!r} is not in track {track_id!r}")
            if not isinstance(level, str) or level not in valid_levels:
                errors.append(f"recency/{path.name}: invalid level {level!r} for {ex_id!r}")
    return len(files)


def cmd_validate(_: argparse.Namespace) -> int:
    start = time.monotonic()
    root = plugin_root()
    errors: list[str] = []
    manifests = validate_exercises(root, errors)
    guide_count = validate_guides(root, manifests, errors)
    track_count = validate_tracks(root, manifests, errors)
    recency_count = validate_recency(root, errors)
    elapsed_ms = int((time.monotonic() - start) * 1000)
    if errors:
        print(f"FAIL ({len(errors)} issue(s) across {len(manifests)} exercises, {guide_count} guides, {track_count} tracks, {recency_count} recency files in {elapsed_ms} ms):")
        for err in errors:
            print(f"  - {err}")
        return 1
    print(f"OK: validated {len(manifests)} exercises, {guide_count} guides, {track_count} tracks, and {recency_count} recency files in {elapsed_ms} ms.")
    return 0


def cmd_scaffold(args: argparse.Namespace) -> int:
    ex_id = args.id
    if not VALID_ID.match(ex_id):
        print(f"Error: invalid exercise ID {ex_id!r} (expected lowercase kebab-case)", file=sys.stderr)
        return 2
    root = plugin_root()
    ex_dir = root / "src/main/resources/exercises" / ex_id
    ref_dir = root / "src/test/resources/reference" / ex_id
    wrong_dir = root / "src/test/resources/known-wrong" / ex_id
    if ex_dir.exists() or ref_dir.exists() or wrong_dir.exists():
        print(f"Error: exercise {ex_id!r} already exists", file=sys.stderr)
        return 2

    topics = [t.strip() for t in args.topics.split(",") if t.strip()]
    if not topics or len(topics) != len(set(topics)):
        print("Error: --topics must be a non-empty comma-separated list of unique topics", file=sys.stderr)
        return 2

    ex_dir.mkdir(parents=True)
    ref_dir.mkdir(parents=True)
    wrong_dir.mkdir(parents=True)

    manifest = {
        "id": ex_id,
        "title": args.title,
        "topics": topics,
        "difficulty": args.difficulty,
        "statement": (
            f"TODO: Describe {args.title}.\n\n"
            "Contract\n"
            "- TODO: Specify exact inputs, outputs, and edge cases.\n\n"
            "Examples\n"
            "1. Input: [1, 2, 3]\n"
            "   Output: 0"
        ),
        "examples": [
            {"input": "[1, 2, 3]", "output": "0"},
        ],
        "hints": [
            "TODO: First gentle nudge.",
            "TODO: Key data structure or invariant.",
            "TODO: Intended time and space complexity.",
        ],
        "inputSyntax": "Input: comma-separated integers, for example: 1,2,3",
        "sampleInput": "1,2,3",
        "intendedTime": "O(n)",
        "intendedSpace": "O(n)",
    }
    (ex_dir / "exercise.json").write_text(json.dumps(manifest, indent=2) + "\n", encoding="utf-8")

    (ex_dir / "Solution.java").write_text(
        "package com.jinloes.practice;\n\n"
        "public final class Solution {\n"
        "    public int solve(int[] nums) {\n"
        f"        throw new UnsupportedOperationException(\"Implement {args.title}\");\n"
        "    }\n"
        "}\n",
        encoding="utf-8",
    )

    (ex_dir / "ExamplesTest.java").write_text(
        "package com.jinloes.practice;\n\n"
        "import org.junit.jupiter.api.Test;\n\n"
        "import static org.assertj.core.api.Assertions.assertThat;\n\n"
        "class ExamplesTest {\n"
        "    @Test\n"
        "    void example1() {\n"
        "        assertThat(new Solution().solve(new int[] {1, 2, 3})).isEqualTo(0);\n"
        "    }\n"
        "}\n",
        encoding="utf-8",
    )

    (ex_dir / "CorrectnessTest.java").write_text(
        "package com.jinloes.practice;\n\n"
        "import org.junit.jupiter.api.Test;\n\n"
        "import static org.assertj.core.api.Assertions.assertThat;\n\n"
        "class CorrectnessTest {\n"
        "    @Test\n"
        "    void edgeCase() {\n"
        "        assertThat(new Solution().solve(new int[0])).isEqualTo(0);\n"
        "    }\n"
        "}\n",
        encoding="utf-8",
    )

    (ex_dir / "ExampleRunner.java").write_text(
        "package com.jinloes.practice;\n\n"
        "import java.util.Arrays;\n\n"
        "import static org.assertj.core.api.Assertions.assertThat;\n\n"
        "public final class ExampleRunner {\n"
        "    private static final String USAGE = \"Input: comma-separated integers, for example: 1,2,3\";\n\n"
        "    private ExampleRunner() {\n"
        "    }\n\n"
        "    public static void main(String[] args) {\n"
        "        if (args.length > 0) {\n"
        "            runInput(String.join(\" \", args));\n"
        "            return;\n"
        "        }\n"
        "        assertThat(new Solution().solve(new int[] {1, 2, 3})).isEqualTo(0);\n"
        "        System.out.println(\"Examples passed: 1\");\n"
        "    }\n\n"
        "    private static void runInput(String input) {\n"
        "        try {\n"
        "            int[] nums = Arrays.stream(input.split(\",\")).map(String::trim).mapToInt(Integer::parseInt).toArray();\n"
        "            System.out.println(new Solution().solve(nums));\n"
        "        } catch (RuntimeException exception) {\n"
        "            System.out.println(USAGE);\n"
        "        }\n"
        "    }\n"
        "}\n",
        encoding="utf-8",
    )

    (ex_dir / "Workload.java").write_text(
        "package com.jinloes.practice;\n\n"
        "public final class Workload {\n"
        "    public int[] sizes() {\n"
        "        return new int[] {1_000, 4_000, 16_000, 64_000};\n"
        "    }\n\n"
        "    public Object prepare(int n) {\n"
        "        int[] nums = new int[n];\n"
        "        for (int i = 0; i < n; i++) {\n"
        "            nums[i] = i;\n"
        "        }\n"
        "        return nums;\n"
        "    }\n\n"
        "    public Object run(Object input) {\n"
        "        return new Solution().solve((int[]) input);\n"
        "    }\n"
        "}\n",
        encoding="utf-8",
    )

    (ref_dir / "Solution.java").write_text(
        "package com.jinloes.practice;\n\n"
        "public final class Solution {\n"
        "    public int solve(int[] nums) {\n"
        "        return 0;\n"
        "    }\n"
        "}\n",
        encoding="utf-8",
    )

    (wrong_dir / "Solution.java").write_text(
        "package com.jinloes.practice;\n\n"
        "public final class Solution {\n"
        "    public int solve(int[] nums) {\n"
        "        return -1;\n"
        "    }\n"
        "}\n",
        encoding="utf-8",
    )

    print(f"Scaffolded 8 files for {ex_id!r}.")
    print("Next steps:")
    print(f"  1. Fill in the problem, tests, reference, and known-wrong files under {ex_dir.relative_to(root)}")
    print(f"  2. Add {ex_id!r} to practice-plugin/src/main/resources/exercises/index.txt")
    print(f"  3. Run: python3 practice-plugin/scripts/catalog_tool.py validate")
    print(f"  4. Run: ./gradlew :practice-plugin:test --tests 'com.jinloes.practice_plugin.catalog.ExerciseCatalogTest' -PcatalogOnly={ex_id}")
    return 0


def main() -> int:
    parser = argparse.ArgumentParser(description="Validate or scaffold practice-plugin catalog content.")
    sub = parser.add_subparsers(dest="command", required=True)
    sub.add_parser("validate", help="Statically validate all exercises and tracks in <1s.")
    sc = sub.add_parser("scaffold", help="Create the 8-file skeleton for a new exercise.")
    sc.add_argument("id", help="Exercise ID (lowercase kebab-case)")
    sc.add_argument("--title", required=True, help="Exercise display title")
    sc.add_argument(
        "--topics",
        "--topic",
        dest="topics",
        required=True,
        help="Comma-separated exercise topics (primary first, e.g. 'Arrays,Two Pointers')",
    )
    sc.add_argument("--difficulty", required=True, choices=DIFFICULTIES, help="Exercise difficulty")
    args = parser.parse_args()
    if args.command == "validate":
        return cmd_validate(args)
    return cmd_scaffold(args)


if __name__ == "__main__":
    raise SystemExit(main())
