# Willow's Multiversal Loader

Build a Minecraft Java mod for Fabric and NeoForge from a shared source tree. Each build selects one loader and one game version. No Architectury dependency.

## Start a mod

1. Use **Use this template** on GitHub, or copy the checkout including `.github` into a fresh Git repository without the original `.git` directory.
2. Edit `gradle.properties`. Replace `examplemod` in the NeoForge annotation with your mod ID. When renaming the Java package, also update the Fabric entrypoint in `src/fabric/resources/fabric.mod.json`.
3. Use the included Gradle 9.6.0 wrapper (Windows users can run `gradlew.bat`) with JDK 21 for 1.21.x or JDK 25 for 26.x. Import the root as a Gradle project. Set the default target in `gradle.properties` and refresh the IDE after changing it.
4. Configure automatic updates below.

```sh
./gradlew -Ploader=fabric -Pmc=1.21.1 wmlInfo build
./gradlew -Ploader=neoforge -Pmc=26.3 wmlInfo build
```

Look in `build/<loader>/<mc>/libs`. [The target list](wml/targets.json) pins dependencies. The build workflow checks the two endpoints for both loaders. Intermediate versions include beta dependencies and need testing. Adding a target requires checking its loader plugins, Java requirements and Minecraft API changes.

## Where code belongs

| Path | Purpose |
| --- | --- |
| `src/main` | Shared Java and resources |
| `src/fabric`, `src/neoforge` | Loader entrypoints, metadata and adapters |
| `mod.gradle` | Optional project-specific dependencies and build tasks |
| `features/<name>` | Optional code and resources selected before compilation |
| `wml/` | Shared build scripts and version pins maintained upstream |

Each source root takes `java/` and `resources/`. A feature uses the same layout, for example `features/modern/main/java`. Remove the sample feature when starting your project.

A feature manifest at `features/weather/feature.json` could contain

```json
{"min":"26.1","max":"26.3","loaders":["fabric"],"requires":["modern"]}
```

All fields are optional. Bounds are inclusive numeric release versions. Requirements use folder names. When a feature is unavailable its dependants also drop out. Keep optional imports, registrations and Mixin references out of unconditional files. This selector excludes whole source directories and cannot rewrite arbitrary Java references or loader metadata. Use `wmlInfo` to see the selected features.

## Automatic updates

The [sync workflow](.github/workflows/wml-sync.yml) runs in downstream repositories at minute 23 each hour, or manually from Actions on the default branch. It follows `WillowWLJPearl/multiversion-loader-template` on `main`.

- While the source is private, add an Actions repository secret named `WML_READ_TOKEN` to each downstream repo. Use a fine-grained token scoped to the template with read-only Contents access. Never put it in a tracked file.
- Enable Actions and allow the workflow to write contents on the default branch. Protected branches may reject direct pushes. The workflow never force-pushes.
- Only `wml/` syncs, including deletions. The workflow, settings bootstrap, mod files and project configuration stay under downstream control. Review bootstrap changes separately.
- The updater matches the downstream directory against upstream Git history, even across independent template copies. Unrecognized edits stop the update. Keep local overrides in `mod.gradle`.
- Treat upstream changes as trusted build code. Updates commit directly without a build gate. Review the upstream CI before merging template changes. Disable the downstream sync workflow to pause updates.

For a manual preview from a clean downstream checkout, run

```sh
bash wml/sync.sh https://github.com/WillowWLJPearl/multiversion-loader-template.git
git diff --cached -- wml
```

This stages the update only. Commit after review. Local Git needs access to the private repository.

## CI outputs

Set the Actions repository variable `WML_UPLOAD_JARS` to `true` for three-day artifact uploads when storage is available. The builds and JAR checks run without uploads by default.
