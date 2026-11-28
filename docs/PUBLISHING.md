# Publishing

This monorepo publishes each Fabric mod independently via tags and GitHub Releases.

Tagging scheme

- Format: `<modid>-v<semver>` (examples: `beautiful_day_counter-v0.1.0`).
- Legacy Minecraft versions use `<modid>-mc<minecraft>-v<semver>` on `mc/*` branches; see
  [MULTI_VERSION.md](MULTI_VERSION.md).
- The workflow builds only the tagged mod and attaches its JAR to the release.

Version format

- Git tags and `gradle.properties` hold plain semver (`beautiful_day_counter-v1.0.0`);
  semantic-release owns these.
- Gradle appends the Minecraft version from `gradle/libs.versions.toml` as SemVer build metadata, so
  the jar, `fabric.mod.json` and the Modrinth/CurseForge version are all `1.0.0+26.3`. The publish
  workflows read `game-versions` from the same place, so bumping `minecraft` in the catalog is the
  only change needed to retarget a release.

Per‑module versioning

- Each mod defines its own version in `mods/<modid>/gradle.properties` (e.g., `version=0.1.0`).
- Gradle uses this property as `project.version` for the module and injects it into
  `fabric.mod.json`, jar names, etc.
- Semantic-release configuration lives alongside the mod (`mods/<modid>/.releaserc.json`).
  - Tag format must be namespaced (e.g., `beautiful_day_counter-v${version}`) so multiple mods can
    coexist in one repo.
  - The `prepare` step should update the mod’s `gradle.properties` (set
    `version=${nextRelease.version}`) and build the jar (`gradle :mods:<modid>:build`) so the
    release assets match the new version.
  - `@semantic-release/git` commits `gradle.properties` + `CHANGELOG.md`.
  - `@semantic-release/github` should upload the built jar (e.g., `build/libs/<modid>-*.jar`) so the
    GitHub Release reflects the mod version.

Release workflows

- Tag-driven: `.github/workflows/release.yml` builds on tags `<modid>-v*` and uploads jars.
- Semantic-release (recommended): `.github/workflows/publish-mod.yml` runs on demand with input
  `modid`, computes the next version from commit history, updates the module’s `gradle.properties`,
  creates the tag and GitHub Release, builds jars, and uploads artifacts.

Platform publishing (optional)

- Modrinth: set `MODRINTH_PROJECT_ID` (repo variable) and `MODRINTH_TOKEN` (secret).
- CurseForge: set `CURSEFORGE_PROJECT_ID` (repo variable) and `CURSEFORGE_TOKEN` (secret).
- The `publish-mod.yml` workflow uses `mc-publish` to publish when IDs and tokens are present.

Developer usage

- Recommend: trigger `Publish Mod (Semantic Release)` workflow with `modid` to auto-bump version,
  tag, and publish artifacts (and optionally to platforms).
- Alternative: manual tag and push (`<modid>-vX.Y.Z`) to trigger the tag-driven release workflow.
