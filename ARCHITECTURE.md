# OMWH architecture

OMWH is a small server-side mod for Fabric and NeoForge. Production behavior stays in one Java package so ownership is visible without an extra service or framework layer.

```text
omwh/
├── .github/workflows/ci.yml         # Canonical CI build and regression gate
├── ARCHITECTURE.md, BEHAVIOR.md, CHANGELOG.md, CONFIGURATION.md, README.md, MODRINTH.md, LICENSE
├── docs/images/                     # Submitted screenshots, resized without color edits
├── build.gradle                     # mergedJar (one jar for both loaders) and linkCheck
├── gradle.properties                # Version, supported Minecraft range, loader versions
├── settings.gradle                  # Project list
├── build-logic/                     # Shared Gradle setup for the loader projects
├── tools/LinkCheck.java             # Proves the jar links against every supported version
├── common/                          # All OMWH behavior; only sees vanilla Minecraft
│   └── src/main/
│       ├── java/xyz/pyrehaven/omwh/
│       │   ├── Omwh.java            # Start-up and the event methods each loader calls
│       │   ├── OmwhConfig.java
│       │   ├── OmwhCommands.java
│       │   ├── Cooldowns.java
│       │   ├── HomeDestination.java
│       │   ├── SpawnDestination.java
│       │   ├── DestinationSafety.java
│       │   ├── TeleportService.java
│       │   ├── Beds.java            # Bed checks that work on every supported version
│       │   └── SelfTest.java        # Start-up check, only with -Domwh.selfTest=true
│       └── resources/assets/omwh/icon.png
├── fabric/                          # Fabric entry point, fabric.mod.json, regression suites
│   └── src/
│       ├── main/java/xyz/pyrehaven/omwh/fabric/OmwhFabric.java
│       └── test/java/xyz/pyrehaven/omwh/
│           ├── ConfigTest.java
│           ├── CommandsAndCooldownsTest.java
│           ├── DestinationsTest.java
│           └── TeleportServiceTest.java
├── neoforge/                        # NeoForge entry point and neoforge.mods.toml
│   └── src/main/java/xyz/pyrehaven/omwh/neoforge/OmwhNeoForge.java
├── fabric-smoke/                    # Starts a Fabric server on any version with the finished jar
└── neoforge-smoke/                  # Starts a NeoForge server on any version with the finished jar
```

## One jar, two loaders, several versions

Minecraft 26.x isn't obfuscated, so Fabric and NeoForge see the same class names. `mergedJar` packs the Fabric and NeoForge builds into `build/libs/omwh-<version>.jar`. Each loader only reads its own metadata and entry class (`OmwhFabric` or `OmwhNeoForge`), and both just forward server events to `Omwh`.

The jar is compiled against the newest supported version. `./gradlew linkCheck -PmcJars=<folder with 26.1.jar, 26.1.1.jar, ...>` checks it against each older version's official jar and fails if OMWH uses something that doesn't exist there. Anything version-specific goes behind a small helper like `Beds`.

## Dependency direction

`Omwh` wires the runtime. `OmwhCommands` coordinates policy owners but does not duplicate destination or movement logic. `HomeDestination` and `SpawnDestination` produce prepared destinations through `DestinationSafety`. Only `TeleportService` mutates the root/passenger tree. `Cooldowns` and `OmwhConfig` do not depend on command scheduling.

Tests exercise dependency-free policy seams and the production scheduler. A policy seam is useful only when the corresponding Minecraft adapter calls it; narrow fixture collaborators belong in tests rather than production overloads.

## Contributor notes

Minecraft's saved-respawn and End-arrival algorithms are version-coupled boundaries (written against 26.3 and rechecked on 26.4, where only spectators stopped getting the End platform). Recheck the mapped vanilla reads, order, and side effects on a Minecraft update. Work and chunk constants sit beside the production loops they bound, and traversal/state-machine comments record invariants that are not obvious from local syntax.

Before submitting a change, run:

```bash
./gradlew clean build
./gradlew linkCheck -PmcJars=<folder with the official client jars>
./gradlew :fabric-smoke:runServer -PtestMinecraft=26.1 -PtestFabricApi=0.145.1+26.1
./gradlew :neoforge-smoke:runServer -PtestNeoForge=26.1.0.19-beta
git diff --check
```

Do not add generated Gradle output to the source tree.
