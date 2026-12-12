# Behavioral Interview Practice Plugin

IntelliJ IDEA plugin for practicing behavioral and leadership interviews using STAR+R structure, calibrated to **Microsoft Core Values** (Grit, Adaptability, Growth Mindset, Collaboration, Customer Obsession, One Microsoft) and **Principal / Staff+** scope.

## Features

- **Curated Behavioral Tracks & Recency Sorting**: Practice tracks (`microsoft-core-values`, `principal-leadership`, `conflict-and-failures`) with approximate Green/Yellow/Red recency badges and "Most recent" sorting.
- **STAR+R Story Bank**: Create and iterate on Markdown story drafts (`story.md`) under `.behavioral-practice/<questionId>/<attemptId>/`, opened directly in the IntelliJ editor.
- **5-Minute STAR Delivery Timer & Coaching Hints**: Time your spoken delivery and reveal progressive hints + realistic follow-up probes.
- **Tool-Free Copilot Mock Interviewer**: Runs your local GitHub Copilot CLI with all tools disabled (`--available-tools=practice_no_tools`, `--no-custom-instructions`, `--disable-builtin-mcps`) in a fresh empty temp directory to evaluate stories across 6 calibrated rubric dimensions and run interactive follow-up Q&A.

## Build and Run

```bash
./gradlew :behavioral-plugin:check
./gradlew :behavioral-plugin:runLocalIde
```
