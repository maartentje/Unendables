# Developer Guide

## Requirements

- Java 25
- Minecraft 26.1.2 / NeoForge (versions in [gradle.properties](../gradle.properties))

## Build

Use the included Gradle wrapper:

```sh
./gradlew build
```

On Windows:

```powershell
.\gradlew.bat build
```

The release JAR is generated in `build/libs/`.

## Development client

```sh
./gradlew runClient
```

The development runtime includes optional integration and compatibility-testing mods. Test the release JAR separately in a clean NeoForge instance to verify standalone operation.

See [AGENTS.md](../AGENTS.md) for repository development conventions and [LICENSE](../LICENSE) for licensing.
