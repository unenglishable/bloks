# Bloks Minecraft Mods Monorepo

In this project, we are building Minecraft Java mods with Fabric (Loom) in a Gradle multi-module
repo. Each mod lives under `mods/<modid>` and can be built and released independently.

## Structure

- Root Gradle
  - [settings.gradle.kts](settings.gradle.kts) includes modules under `mods/`
  - [build.gradle.kts](build.gradle.kts) shared repos/config
  - [gradle/libs.versions.toml](gradle/libs.versions.toml) MC/loader/API/loom versions
- Mods
  - mods/<modid>/
    - [build.gradle.kts](mods/beautiful_day_counter/build.gradle.kts) Loom + deps (Java 25)
    - src layout: `src/main/...` code;
      [fabric.mod.json](mods/beautiful_day_counter/src/main/resources/fabric.mod.json)
    - `src/client/...` client-only code
    - [gradle.properties](mods/beautiful_day_counter/gradle.properties) per-module version
    - Planning: [PLAN.md](mods/beautiful_day_counter/PLAN.md),
      [DESIGN.md](mods/beautiful_day_counter/DESIGN.md)
- Shared & CI
  - [scripts/bootstrap-wrapper.sh](scripts/bootstrap-wrapper.sh) create local Gradle wrapper
- [ci.yml](.github/workflows/ci.yml) PR/branch build (Java 25, Gradle 9.9.2), versions from
  `.tool-versions`
  - [release.yml](.github/workflows/release.yml) tag-driven release `<modid>-v*` (Java 25)
  - [publish-mod.yml](.github/workflows/publish-mod.yml) semantic-release per mod (manual)
  - Docs: [AGENTS.md](AGENTS.md), [CI_PLAN.md](docs/CI_PLAN.md),
    [PUBLISHING.md](docs/PUBLISHING.md), [PLATFORM_SETUP.md](docs/PLATFORM_SETUP.md),
    [MULTI_VERSION.md](docs/MULTI_VERSION.md)

## CI & Releases

- CI builds on pushes/PRs and uploads jars from `mods/*/build/libs`.
- Per-module release paths:
  - Tags: push `<modid>-vX.Y.Z` to build that module and attach jars to a GitHub Release (see
    [release.yml](.github/workflows/release.yml)).
  - Semantic Release: run Publish Mod (Semantic Release) with `modid` (see
    [publish-mod.yml](.github/workflows/publish-mod.yml)) to bump version from commits, tag, build
    (Java 25), upload jars, and optionally publish to Modrinth/CurseForge.
- Token setup: see [docs/PLATFORM_SETUP.md](docs/PLATFORM_SETUP.md). Publishing details in
  [docs/PUBLISHING.md](docs/PUBLISHING.md).

## Test In-Game

- Local dev client: `./gradlew :mods:<modid>:runClient` (fastest for iteration).
- Build a jar: `./gradlew :mods:<modid>:build` → find jar in `mods/<modid>/build/libs/` and copy it
  to your Fabric `mods/` folder (client or server).
- From CI: open a CI run artifact `mod-jars-java-<ver>` and download the jar.

## Lint & Code Quality

- Format check: `./gradlew spotlessCheck` (auto-fix: `spotlessApply`).
- Lint: `./gradlew checkstyleMain checkstyleTest`.
- Static analysis: `./gradlew spotbugsMain spotbugsTest` (HTML reports in `build/reports/spotbugs`).
  CI runs all of the above on every push/PR.

## Best Practices Before Publishing (Generic)

- Functional checks: verify core features trigger exactly as intended (no duplicate triggers),
  toggles and config take effect, and behavior matches expectations across saves.
- Compatibility: test singleplayer and multiplayer, multiple dimensions, and with/without any
  optional server components your mod supports.
- UX: validate keybinding defaults and conflicts, configuration UX, and visibility/placement of UI.
- Performance: check for frame drops or spikes; test alongside commonly used mods.
- Packaging: confirm metadata in `fabric.mod.json`, jar naming, and that only required resources are
  packaged. Ensure CI build is green.

## Docs Formatting

- Format Markdown with Prettier:
  - Check: `npx prettier --check "**/*.md"`
  - Write: `npx prettier --write "**/*.md"`

## Getting Started (new machine)

1. Install with mise (recommended; asdf also works): see [docs/TOOLING.md](docs/TOOLING.md).
2. Ensure `java -version` reports 25.x; install Gradle (9.9.2) and Node per `.tool-versions` via
   `mise install`.
3. Option A (wrapper): run `scripts/bootstrap-wrapper.sh` once (reads Gradle version from
   `.tool-versions`), then use `./gradlew`. Option B (no wrapper): use `gradle` directly if
   installed via mise.
4. Build: `./gradlew build` (or `gradle build`).
5. Run dev: `./gradlew :mods:<modid>:runClient` or `:runServer`.
6. For publishing, add tokens/IDs as in `docs/PLATFORM_SETUP.md`.

## Conventions

- Conventional Commits (Angular). Split changes by type/scope. Stage explicit files only.
- Java toolchain 25 in modules; CI uses Java 25.
- Mod IDs lowercase with underscores; packages `com.yourorg.<modid>`.

## Current Mods

- [mods/beautiful_day_counter](mods/beautiful_day_counter) subtle HUD day counter + new-day toast.
  See [PLAN.md](mods/beautiful_day_counter/PLAN.md).
