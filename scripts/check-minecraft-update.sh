#!/usr/bin/env bash
# Opens a GitHub issue when a newer stable Minecraft release exists than the one pinned in the
# version catalog, and comments once Fabric API and Mod Menu both publish a release for it.
#
# Env: GH_TOKEN (needed unless DRY_RUN=1), CATALOG (default gradle/libs.versions.toml),
#      DRY_RUN=1 to print the issue/comment actions instead of performing them.
set -euo pipefail

CATALOG="${CATALOG:-gradle/libs.versions.toml}"
UA="minecraft-update-check"
READY_MARKER="<!-- mc-update-ready -->"

current=$(sed -n 's/^minecraft = "\(.*\)"/\1/p' "$CATALOG")
latest=$(curl -fsS -A "$UA" https://meta.fabricmc.net/v2/versions/game \
  | jq -r '[.[] | select(.stable)][0].version')

if [ -z "$current" ] || [ -z "$latest" ] || [ "$latest" = "null" ]; then
  echo "Could not determine versions (current='$current', latest='$latest')" >&2
  exit 1
fi
echo "Pinned: $current | Latest stable (Fabric meta): $latest"
if [ "$current" = "$latest" ]; then
  echo "Up to date."
  exit 0
fi

# Number of Modrinth *release* (not beta/alpha) files for a project on a Minecraft version.
release_count() {
  curl -fsS -G -A "$UA" "https://api.modrinth.com/v2/project/$1/version" \
    --data-urlencode "game_versions=[\"$2\"]" \
    --data-urlencode 'loaders=["fabric"]' \
    | jq '[.[] | select(.version_type == "release")] | length'
}
fabric_api=$(release_count fabric-api "$latest")
modmenu=$(release_count modmenu "$latest")
ready=false
if [ "$fabric_api" -gt 0 ] && [ "$modmenu" -gt 0 ]; then ready=true; fi

mark() { if [ "$1" -gt 0 ]; then echo "x"; else echo " "; fi; }
title="Update to Minecraft $latest"
body="Minecraft **$latest** is the latest stable release (pinned: $current).

Dependency releases for $latest (betas do not count, see AGENTS.md):
- [$(mark "$fabric_api")] Fabric API
- [$(mark "$modmenu")] Mod Menu

Steps: bump \`minecraft\`, \`fabric_api\`, \`modmenu\` in \`gradle/libs.versions.toml\`, check the
required Java version, fix API changes, and run the client before releasing."

if [ "${DRY_RUN:-0}" = "1" ]; then
  echo "[dry run] would ensure issue '$title' exists. ready=$ready"
  echo "$body"
  exit 0
fi

gh label create minecraft-update --color 5865F2 \
  --description "New Minecraft release to port to" 2>/dev/null || true

existing=$(gh issue list --label minecraft-update --state open --limit 100 \
  --json number,title --jq "map(select(.title == \"$title\"))[0].number // empty")

if [ -z "$existing" ]; then
  if [ "$ready" = "true" ]; then body="$body

$READY_MARKER Fabric API and Mod Menu both have releases, so this is ready to port now."; fi
  gh issue create --title "$title" --label minecraft-update --body "$body"
elif [ "$ready" = "true" ] \
  && ! gh issue view "$existing" --json comments --jq '.comments[].body' | grep -qF "$READY_MARKER"; then
  gh issue comment "$existing" --body "$READY_MARKER Fabric API and Mod Menu now both have releases for $latest. Ready to port."
else
  echo "Issue #$existing already open; nothing new to report."
fi
