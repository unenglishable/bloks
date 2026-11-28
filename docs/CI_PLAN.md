# CI Plan

Scope: Build/test Fabric Loom multi-mods, build jars, and publish per-module releases.

Build job (ci.yml)

- Ubuntu; Java 25 (Minecraft 26.x requires JDK 25) and Gradle 9.9.2.
- Steps: checkout → setup-java → gradle build → upload jars.

Release (release.yml)

- Trigger: tag push `<modid>-v<semver>` (legacy path or manual tags).
- Steps: parse tag → build only module → create GitHub Release → upload jars.

Publish with semantic-release (publish-mod.yml)

- Trigger: manual `workflow_dispatch` with `modid`.
- Steps:
  - Run semantic-release in `mods/<modid>` to compute next version from Angular commits, update
    `gradle.properties`, generate changelog, tag `<modid>-vX.Y.Z`, and create a draft release.
  - Build with Java 25 and upload jars to that release.
  - Optional: publish to Modrinth/CurseForge via `mc-publish` when tokens and project IDs are set.

Versioning policy

- Conventional (Angular) commits drive semantic versioning.
- Per-module versions live in `mods/<modid>/gradle.properties`.
- Java toolchain set to 25 in modules; CI uses Java 25 and Gradle 9.9.2.

Security & caching

- Gradle caches via gradle-build-action.
- Wrapper validation if wrapper files exist.

## Minecraft update check

- `.github/workflows/minecraft-update-check.yml` runs daily (and on demand) and calls
  `scripts/check-minecraft-update.sh`.
- When Fabric's latest stable Minecraft differs from `minecraft` in `gradle/libs.versions.toml`, it
  opens an "Update to Minecraft X" issue (label `minecraft-update`). When Fabric API and Mod Menu
  both have _release_ builds for X, it adds a "ready to port" comment, so GitHub emails twice: once
  when the version ships and once when it is actually portable.
- Local test: `DRY_RUN=1 scripts/check-minecraft-update.sh` (set `CATALOG` to a file with an older
  `minecraft = "..."` line to simulate an update).
