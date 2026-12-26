# Compass HUD

A rolling compass strip at the top of the screen, in the style of Rust's. Client-side only.

- Small ticks every 5°, large ticks with the heading under them every 10°
- Triangles with N, E, S or W at the cardinal directions
- A fixed tick at the top of the screen marks the exact center
- Fades out at both ends

One jar runs on every supported version and loader:

| Loader | Minecraft |
| --- | --- |
| Forge | 1.8 – 26.4 |
| Fabric and Quilt | 1.14 – 26.4 |
| NeoForge | 1.20.2 – 26.4 |

Fabric API is not needed. Minecraft 1.13 and 1.13.1 are not supported, because neither Forge nor Fabric exists for them.

## Configuration

Open the settings screen from the mod list: Mod Menu on Fabric and Quilt, the built-in Mods screen on Forge and NeoForge. It shows the compass as you change it. Forge 1.13.2 has no settings button, because its screens work differently from every later version's; use the file there.

The settings are stored in `config/compass-hud.json`, which can also be edited by hand while the game is running. Changes show up within a second.

| Setting | Default | |
| --- | --- | --- |
| `enabled` | `true` | |
| `size` | `1` | Size of everything but the width. 1 is half of Minecraft's GUI scale. Rounded up to whole screen pixels |
| `width` | `0.333` | Fraction of the screen the strip spans |
| `distanceFromTop` | `0` | Distance from the top |
| `opacity` | `1` | |

The rest of the look is fixed, at the top of `Compass.java`.

## Building

```bash
./gradlew build
```

The jar is written to `build/libs`. Gradle needs Java 17 or newer to start and downloads Java 25 for itself. The first build also downloads and sets up about twenty copies of Minecraft, so it takes several minutes.

## How one jar covers every version

- `core/` has everything that does not touch Minecraft: the loader entrypoints, the config, the settings menu, and the compass drawing. It draws through `HudCanvas`, which has two drawing calls.
- `adapters/` has one small project per era of Minecraft's HUD code. Each implements `HudCanvas`, hooks into the HUD, and wraps the settings menu in a `Screen`. Code that several eras share is in `adapters/shared/`.
- `gradle/targets.json` lists the adapters: which loaders and versions each one is for, and what it is compiled against.
- The build moves each adapter into its own package and writes an index into the jar. At startup the mod picks the newest adapter that is not newer than the running game. `MixinPlugin` does the same for mixins.

Everything is compiled to Java 8 bytecode, because old Forge reads every class in the jar and crashes on newer ones. The build fails if a newer class gets in.

### Adding a version

If the newest adapter still works, raise the version limits in `mc_range` (`gradle.properties`), `fabric.mod.json` and the two `mods.toml` files. If Minecraft changed something an adapter uses, copy the closest folder in `adapters/`, fix it, and add it to `gradle/targets.json` with the first version it is for.

## Testing

`./launch.sh` builds the jar and starts a real game with it. Each version keeps its own game directory under `launch/<loader>/runs`.

```bash
./launch.sh forge 1.8.9
./launch.sh fabric 1.21.4
./launch.sh neoforge 26.4 --no-build
./launch.sh --list
```

Fabric and Quilt launches include Mod Menu, except Quilt on 26.4, which cannot load it yet. Loader and Mod Menu versions for these launches are in `launch/versions.properties`. Forge up to 1.20.4 goes through `launch/legacy-forge`, which runs the official Forge installer, because the Gradle plugins for those versions no longer start the game reliably. Its game directories are under `launch/legacy-forge/runs`.

## License

CC0-1.0
