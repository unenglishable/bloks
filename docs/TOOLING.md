# Tooling — mise setup

Use [mise](https://mise.jdx.dev) to manage toolchains consistently across machines. asdf also works
because both tools read the same `.tool-versions` file.

## Install

- From the repo root: `mise install` (installs everything listed in `.tool-versions`).
- Verify: `mise ls --current`, `java -version`, `gradle --version`, `node -v`.

## Versions

- Source of truth: `.tool-versions` in the repo root.
- Currently Java 25 (Temurin; Minecraft 26.x requires it), Gradle 9.9.x, and Node 24.x (for
  tooling).
- Keep CI workflows (`.github/workflows/*.yml`) aligned with it.

## Using asdf instead

- Add plugins:
  - `asdf plugin add java https://github.com/halcyon/asdf-java.git`
  - `asdf plugin add gradle https://github.com/rfrancis/asdf-gradle.git`
  - `asdf plugin add nodejs https://github.com/asdf-vm/asdf-nodejs.git`
- Then `asdf install`. Note asdf's Java entries are named differently (e.g. `temurin-25.x`), so
  adjust `.tool-versions` for your plugin if `asdf install` can't resolve them.

## Wrapper (optional but recommended)

- Generate a Gradle wrapper locally (once):
  - Ensure Gradle is installed, then run:
    - `scripts/bootstrap-wrapper.sh` (reads the Gradle version from `.tool-versions`)
- After the wrapper exists, use `./gradlew` instead of `gradle`.
- You may commit wrapper files for convenience; CI does not require them but supports either path.

## Notes

- Ensure `java -version` reports 25.x.
- If Prettier is not installed globally, use `npx` (CI uses `npx`).
- npx requires a writable npm cache inside the Node.js install. Run `scripts/bootstrap-npm-cache.sh`
  (once per Node version) so the `<install>/.npm` directory exists; the script reads
  `.tool-versions` automatically but also accepts an explicit version argument.
