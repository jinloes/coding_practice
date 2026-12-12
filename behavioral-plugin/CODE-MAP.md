# Behavioral Interview Practice Code Map

Package root: `src/main/java/com/jinloes/behavioral_plugin/`.

## Packages

| Package | Key classes |
|---|---|
| `catalog` | `QuestionCatalog` (questions from `questions/index.txt`, `LEVELS`, `DIMENSIONS`, `VERDICTS`, `story-template.md`), `TrackCatalog` (tracks from `tracks/index.txt`), `TrackRecency` (optional recency JSON from `~/.behavioral-plugin/recency/<id>.json` or bundled `/recency/<id>.json`) |
| `workspace` | `StoryWorkspace` (STAR+R `story.md` attempts, SHA-256 staleness fingerprints, feedback history, symlink-safe deletion via `plugin-common`'s `OwnedDirectory`) |
| `state` | `BehavioralProgress` (persistent project state: selections, target level, monotonic best verdicts, revealed hints, interviewer CLI settings) |
| `interview` | `InterviewPrompt` (level calibration and fenced candidate content), `InterviewFeedback` (JSON parser & storage), `CopilotInterviewer` (locked-down tool-free CLI runner; uses `plugin-common`'s `CopilotModels`) |
| `web` | `WebAssets` (private origin `https://behavioral-practice.local`), `PageEvent`, `PageState` (never serializes interviewer-only `signals`) |
| `ui` | `BehavioralToolWindowFactory`, `BehavioralController`, `BrowserPage`, `WebAssetHandler`, `InterviewerSettingsDialog`, `IdeTheme` |

Resources: `questions/index.txt`, `questions/<id>.json`, `tracks/index.txt`, `tracks/<id>.json`, `recency/<trackId>.json`, `story-template.md`, `web/{index.html,styles.css,app.js}`, and `META-INF/plugin.xml`.
