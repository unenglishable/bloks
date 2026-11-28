# Multi-version support

How this repo supports more than one Minecraft version per mod, and how releases are versioned and
tagged when it does. It applies to every mod in the repo, current and future.

## Principles

- `main` always targets the **latest stable Minecraft release**.
- Each older version we choose to support lives on its own long-lived branch,
  `mc/<minecraft-version>` (for example `mc/1.20.1`). The name is the exact Minecraft version
  string.
- Versions are separate codebases. A jar cannot span obfuscated and unobfuscated Minecraft or
  different API generations, so we do not try to share one tree across them.
- Each branch is an independent release line with its own semver and its own tags.
- The Minecraft version is always visible in the released version: `1.0.0+26.3`, `0.4.1+1.20.1`.

## Branches

| Branch         | Minecraft target   | Support tier          |
| -------------- | ------------------ | --------------------- |
| `main`         | latest stable      | **Current**: all work |
| `mc/<version>` | that exact version | **Legacy**: see below |
| (tag only)     | any past version   | **EOL**: frozen       |

- **Current**: features, fixes and dependency updates land here first.
- **Legacy**: bug fixes always; features best-effort. State this in the mod's README so expectations
  are clear. A legacy branch is a commitment, so only create one for a version people actually use.
- **EOL**: stop releasing. The branch (if any) and its tags stay for reference. Old tags are never
  deleted, so any past release can be checked out.
- The version catalog (`gradle/libs.versions.toml`) is repo-wide, so one branch targets exactly one
  Minecraft version. A mod belongs to a branch by being included in that branch's
  `settings.gradle.kts`; a mod that has not been ported is simply not included there.

### Choosing which versions to support

Support a version when there is evidence of demand and you are willing to maintain it: user
requests, and the per-game-version download counts on CurseForge and Modrinth. Do not add one
speculatively. When a legacy version's demand dries up, move it to EOL.

## Versioning and tags

- `mods/<modid>/gradle.properties` holds **plain semver**. semantic-release rewrites it.
- Gradle appends the catalog's `minecraft` version as SemVer build metadata (`+26.3`), which flows
  into the jar name, `fabric.mod.json` and the Modrinth/CurseForge version. Nothing to do per
  branch.
- Tag formats (each line numbers itself, so there are no collisions):
  - `main`: `<modid>-v<semver>` (e.g. `beautiful_day_counter-v1.0.0`)
  - legacy: `<modid>-mc<minecraft>-v<semver>` (e.g. `beautiful_day_counter-mc1.20.1-v0.1.0`)
- Releases before this convention (`beautiful_day_counter-v0.1.0` to `v0.3.0`) target 1.21.11 and
  keep their original tags.
- Game version, Java version and loader on the platforms come from the branch's own catalog and
  toolchain, so a legacy release is listed under its own Minecraft version, not 26.x.

## Workflows

### When `main` moves to a new Minecraft version

The `Minecraft Update Check` workflow opens the issue (see `docs/CI_PLAN.md`). Before the version
bump lands:

1. Decide whether the version main is leaving still has demand.
2. If so, create `mc/<old-version>` from the last release tag of that version and push it.
3. Then do the upgrade on `main`. Mark it breaking (`feat(<modid>)!:` plus a `BREAKING CHANGE:`
   footer) so the next release is a major bump.

Creating the branch afterwards is still possible (cut it from the tag), but doing it first avoids
reconstructing history.

### Adding a legacy version

1. Branch `mc/<version>` from the closest ancestor. Prefer the last release tag with the same
   mappings era (obfuscated/Yarn code ports to other obfuscated versions with far fewer changes than
   Mojang-named unobfuscated code).
2. Update `gradle/libs.versions.toml`: `minecraft`, mappings (if the version is obfuscated), loader,
   `fabric_api` and `modmenu` (**release builds only**, see `AGENTS.md`), and the Loom
   version/plugin id that supports that Minecraft version.
3. Set the Java toolchain, mixin `compatibilityLevel`, and the build tasks (obfuscated versions use
   `remapJar`) for that version. Check the `depends` ids in `fabric.mod.json` against the target
   Fabric API jar instead of assuming they match `main`.
4. Set the release config to the legacy tag format and branch (`tagFormat`, `branches`) in
   `mods/<modid>/.releaserc.json` on that branch only.
5. Run the client in game before the first release, as with any version.

### Fixes and backports

- Fix on `main` first (or on the legacy branch if the bug only exists there).
- Port with `git cherry-pick -x <sha>` onto each affected `mc/*` branch, keeping the conventional
  commit type so semantic-release bumps correctly. Never merge branches into each other; the code
  has diverged.
- Each branch is released on its own schedule.

### Adding a new mod

- Put it in `mods/<modid>/` with its own `gradle.properties` and `.releaserc.json` (tag format
  `<modid>-v${version}` on `main`).
- It joins legacy branches only when someone ports it there.
- The current publish workflows hard-code `MODID=beautiful_day_counter`; see the follow-ups.

## Status and follow-ups

This is the agreed structure; the **automation for legacy branches is not built yet**:

- `release.yml` and `publish-mod.yml` only run for `main`. They need to cover `mc/**`.
- semantic-release must be told which branch it is releasing. In a `workflow_run` context GitHub
  sets `GITHUB_REF` to the default branch, so a release for `mc/*` could be attributed to `main`.
  Verify this on a throwaway branch before relying on it.
- `publish-mod.yml` picks the latest `<modid>-v*` tag across the whole repo. It needs to use the tag
  created by the release run it follows, and to understand the legacy tag format.
- The release and publish workflows are single-mod. A second mod needs a per-mod matrix.

Until those are done, cut a legacy release manually (tag, GitHub Release, and `mc-publish`) rather
than expecting the workflows to handle it.
