# Willow's Multiversal Loader

Build a Minecraft Java mod for Fabric, NeoForge, Forge and Quilt from a shared source tree. Each build selects one loader and one game version. No Architectury dependency.

## Start a mod

1. Use **Use this template** on GitHub, or copy the checkout including `.github` into a fresh Git repository without the original `.git` directory.
2. Edit `gradle.properties`. Replace `examplemod` in the NeoForge annotation with your mod ID. When renaming the Java package, also update the Fabric entrypoint in `src/fabric/resources/fabric.mod.json`.
3. Use the included Gradle 9.8.0 wrapper (Windows users can run `gradlew.bat`) with JDK 21 for 1.x or JDK 25 for 26.x. ForgeGradle also needs JDK 25 installed for its Mavenizer. Import the root as a Gradle project. Set the default target in `gradle.properties` and refresh the IDE after changing it.
4. Configure automatic updates below.

```sh
./gradlew -Ploader=forge -Pmc=1.7.10 wmlInfo build
./gradlew -Ploader=quilt -Pmc=1.19.2 wmlInfo build
./gradlew -Ploader=fabric -Pmc=1.8.9 wmlInfo build
./gradlew -Ploader=neoforge -Pmc=26.4 wmlInfo build
```

Look in `build/<loader>/<mc>/libs`. [The target list](wml/targets.json) pins dependencies. The build workflow checks representative versions. Intermediate versions include beta dependencies and need testing. Adding a target requires checking its loader plugins, Java requirements and Minecraft API changes.

## Minecraft 1.7.10 through 26.4

The 191 configured combinations cover 70 Java Edition releases. Some Minecraft versions have no published build for a particular loader. Each row represents a separate JAR. A listed target may still require runtime testing.

| Loader | Targets | Available versions |
| --- | ---: | --- |
| Fabric | 65 | Use `fabric` for standard Fabric from 1.14 through 26.4 and for Legacy Fabric on 1.7.10, 1.8 through 1.8.9, 1.9.4, 1.10.2, 1.11.2, 1.12.2 and 1.13.2 |
| Forge | 57 | Selected published releases from 1.7.10 through 26.4 |
| NeoForge | 24 | 1.20.1 through 26.4, including beta releases |
| Quilt | 45 | 1.14.4 through 26.3 plus an experimental 26.4 build. Check the Quilt catalog before relying on 26.4 at runtime. |

List the exact combinations locally with Python 3 or open [the JSON catalog](wml/targets.json).

```sh
python wml/matrix.py
python wml/matrix.py --mc 1.7.10
python wml/matrix.py --loader forge
```

In **Actions → Build Minecraft mods → Run workflow**, enter a Minecraft release to build all configured loaders for it. Add a loader to narrow it to one JAR. With no version, CI uses a representative set. Check the catalog before selecting a pair.

The catalog follows [Fabric](https://meta.fabricmc.net/v2/versions/game), [Legacy Fabric](https://meta.legacyfabric.net/v2/versions/game), [Forge](https://maven.minecraftforge.net/net/minecraftforge/forge/maven-metadata.xml), [NeoForge](https://maven.neoforged.net/releases/net/neoforged/neoforge/maven-metadata.xml) and [Quilt](https://meta.quiltmc.org/v3/versions/game). The four loaders have no configured targets here for 1.9.1–1.9.3, 1.10.1, 1.11.1, 1.13 or 1.13.1.

### Entrypoints and mappings

Forge through 1.12.2 uses FML event handlers and `mcmod.info`. Minecraft 1.7.10 uses the older `cpw.mods.fml` package. NeoForge 1.20.1 uses its original Forge-compatible API, a generated adapter and `src/neoforge-1201` in place of `src/neoforge`. On 1.20.2 through 1.20.4 the resource processor emits `META-INF/mods.toml`.

Forge and Quilt generate their adapters under the target build directory. Set `wml_initializer=com.yourmod.Common` in `gradle.properties` to call your own public static `Common.init()`. The default is `dev.example.Example.init()`. Quilt uses Quilt Loader's built-in `main` hook with its bundled `ModInitializer` interface and a native `quilt.mod.json`. No Quilt Standard Libraries dependency is required.

To provide your own Forge and Quilt metadata and entrypoints, pass `-Pwml_custom_adapter` and add them under the selected loader's source root. Keep loader-specific API calls in those roots. For old releases, shared Java must compile with the corresponding release level (8, 16, 17 or 21). Use feature manifests to exclude newer APIs. An older build cannot backport a shared class automatically.

For Forge before 1.20.5, install the plain JAR. The extra `-unobfuscated.jar` is for development. Projects adding Mixins should configure their refmaps and Mixin-specific remapping in `mod.gradle`. Legacy Fabric uses Legacy Yarn, early 1.14 Fabric and Quilt 1.14.4 use Yarn, and early Forge uses MCP. Keep Minecraft API differences in version-gated sources. On 26.x the game ships unobfuscated.

## Where code belongs

| Path | Purpose |
| --- | --- |
| `src/main` | Shared Java and resources |
| `src/fabric`, `src/neoforge`, `src/forge`, `src/quilt` | Loader entrypoints, metadata and adapters |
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

Existing copies using Gradle 9.6 need the updated [wrapper properties](gradle/wrapper/gradle-wrapper.properties) for modern Loom. The root wrapper and workflow files are outside the sync directory.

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
