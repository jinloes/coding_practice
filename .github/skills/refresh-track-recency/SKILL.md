---
name: refresh-track-recency
description: Refreshes approximate Red/Yellow/Green recency ratings for a practice-plugin company track by researching recent public community interview reports and writing the static recency JSON read by the plugin.
---

# Refresh Track Recency

Use this skill when the user asks to refresh, update, or generate recency ratings for a company track in `practice-plugin` (for example, "refresh recency for atlassian" or "update stripe recency").

## Rules

- **No scraping or copying paid data:** Never scrape or copy paid third-party frequency tables or verbatim proprietary interview questions. Synthesize approximate recency tiers (`high`, `medium`, `low`) only from public community discussions and interview guides.
- **Original exercises only:** Only rate exercise IDs that already exist in `practice-plugin/src/main/resources/tracks/<trackId>.json`. If a major recent pattern has no matching exercise in the track, report the gap and offer to author an original exercise separately.
- **Meter semantics:**
  - `"high"` = Green (Recent / highest study priority)
  - `"medium"` = Yellow (Moderate / regularly reported)
  - `"low"` = Red (Older / foundational warm-up or lower recent signal)

## Steps

1. Verify `<trackId>` exists in `practice-plugin/src/main/resources/tracks/index.txt` and read `practice-plugin/src/main/resources/tracks/<trackId>.json` to get its exact `exercises` list.
2. Run targeted web searches for recent (last 6–12 months) public software engineer phone screen, coding, and code-design interview reports for that company.
3. Map every exercise ID in the track's `exercises` array to `"high"`, `"medium"`, or `"low"` based on how recently and frequently its underlying pattern is reported.
4. Write `practice-plugin/src/main/resources/recency/<trackId>.json` with schema:
   ```json
   {
     "trackId": "<trackId>",
     "updatedAt": "YYYY-MM-DD",
     "note": "Approximate study signal synthesized from public <years> community reports; not an official <Company> list.",
     "levels": {
       "<exercise-id>": "high | medium | low"
     }
   }
   ```
5. Also copy the file to `~/.practice-plugin/recency/<trackId>.json` (creating the directory if needed) so any running IntelliJ instance picks up the update immediately on track reload without rebuilding the plugin.
6. Run `python3 practice-plugin/scripts/catalog_tool.py validate` to verify the recency manifest matches the track and schema.
7. Summarize the top `"high"` (Green) exercises and any notable gaps found.
