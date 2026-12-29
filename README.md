# Compass HUD

A rolling compass strip at the top of the screen, in the style of Rust's. Client-side only.

- Small ticks every 5°, large ticks with the heading under them every 10°
- Triangles with N, NE, E, SE, S, SW, W or NW at the eight directions
- A fixed tick at the top of the screen marks the exact center
- Fades out at both ends
- Boss bars move down to make room for it
- Waypoints, shown on the compass and in the world

Supported versions:

| Loader | Minecraft |
| --- | --- |
| Forge | 1.7.10 – 26.4.1 |
| Fabric and Quilt | 1.14 – 26.4.1 |
| NeoForge | 1.20.2 – 26.4.1 |

Each jar is for a group of Minecraft versions, given in its name, and works on every loader those versions have. For Minecraft 1.21.4, that is `compass-hud-v1.0.0+mc1.21-1.21.5.jar`.

Fabric API is not needed. Minecraft 1.13 and 1.13.1 are not supported, because neither Forge nor Fabric exists for them.

## Waypoints

Press the middle mouse button to put a waypoint on the side of the block you are looking at, however far away it is. Each side of a block can have its own. If no block is in sight, it goes in the air at the edge of your render distance.

Press it again while aiming at a waypoint to name it, change its color or delete it. The menu opens over the game, which keeps running behind it.

Each waypoint starts with its own color. In the world it is a small diamond that shows through walls, with its name below it. It is faint until you look toward it, dimmer when far away, and fades out as you reach it.

Waypoints belong to the dimension they were placed in, and are saved for each world and server:

- A singleplayer world keeps them in its own save folder, in `compass-hud-waypoints.json`, so they are copied and deleted with it.
- Servers have a file each under `compass-hud/servers` in the game directory, named after their address. Games opened to LAN are told apart by the host and world name, because their address changes.

By default the key shares the middle mouse button with Pick Block, and both keep working, although Controls marks them as a conflict.

## Keys

All keys can be changed on the settings screen or in Minecraft's Controls, under Compass HUD. Both always show the same keys.

| Key | Default | |
| --- | --- | --- |
| Place or edit waypoint | Middle mouse button | |
| Toggle compass | Not set | Hides the compass. Waypoints still show in the world |
| Toggle waypoints | Not set | Hides waypoints everywhere. The waypoint key does nothing until they are back |

## Configuration

Open the settings screen from the mod list: Mod Menu on Fabric and Quilt, the built-in Mods screen on Forge and NeoForge. It shows the compass as you change it.

The settings are stored in `config/compass-hud.json`, which can also be edited by hand while the game is running. Changes show up within a second.

| Setting | Default | |
| --- | --- | --- |
| `enabled` | `true` | Shows the compass |
| `waypoints` | `true` | Shows waypoints |
| `size` | `1` | Size of everything but the width. 1, the smallest, is half of Minecraft's GUI scale, rounded up to whole screen pixels. Each 0.5 more adds at least one |
| `width` | `0.4` | Fraction of the screen the strip spans, at least 0.3 |
| `distanceFromTop` | `0` | Distance from the top |
| `opacity` | `1` | |
| `waypointKey` | `key.mouse.middle` | Places waypoints, and opens the menu of the one you are aiming at |
| `toggleCompassKey` | `key.keyboard.unknown` | Not set |
| `toggleWaypointsKey` | `key.keyboard.unknown` | Not set |

`size` and `opacity` also apply to the waypoint icons. The rest of the look is fixed, at the top of `Compass.java` and `Waypoints.java`.

## Building

```bash
./gradlew build
```

The jars are written to `build/libs`, one for each group of Minecraft versions. To build just one, name its first version, like `./gradlew jar_1.21`. Gradle needs Java 17 or newer to start and downloads Java 25 for itself. The first build also downloads and sets up about twenty copies of Minecraft, so it takes several minutes.

## How the jars are put together

- `core/` has everything that does not touch Minecraft: the loader entrypoints, the config, the settings menu, the waypoints, and the compass drawing. It draws through `HudCanvas`, which has two drawing calls.
- `adapters/` has one small project per era of Minecraft's HUD code. Each implements `HudCanvas`, hooks into the HUD, and wraps the settings menu in a `Screen`. Code that several eras share is in `adapters/shared/`.
- `gradle/targets.json` lists the adapters: which loaders and versions each one is for, and what it is compiled against.
- `gradle/jars.properties` lists the jars by the first and last version each is for. A jar has one adapter per loader, so there is a new one wherever any loader changes to another adapter. The build fails if one is missing.
- Each jar gets `core/`, its adapters, and only the entrypoints and metadata its loaders read. The build moves each adapter into its own package and writes an index into the jar. At startup the mod picks the running loader's adapter. `MixinPlugin` does the same for mixins.

Everything is compiled to Java 8 bytecode, because old Forge reads every class in the jar and crashes on newer ones. The build fails if a newer class gets in.

### Adding a version

If the newest adapter still works, raise the last version in `gradle/jars.properties`. If Minecraft changed something an adapter uses, copy the closest folder in `adapters/`, fix it, add it to `gradle/targets.json` with the first version it is for, and add a line for its jar to `gradle/jars.properties`.

## Testing

`./launch.sh` builds the jar for a version and starts a real game with it. Each version keeps its own game directory under `launch/<loader>/runs`.

```bash
./launch.sh forge 1.8.9
./launch.sh fabric 1.21.4
./launch.sh neoforge 26.4 --no-build
./launch.sh --list
```

Fabric and Quilt launches include Mod Menu, except Quilt on 1.14, which cannot load it. On 26.4, Quilt only loads it because the launch drops a requirement for a newer Fabric Loader. Fabric 1.14 runs an older Fabric Loader, because its Mod Menu needs one. Loader and Mod Menu versions for these launches are in `launch/versions.properties`. Forge up to 1.20.4 goes through `launch/legacy-forge`, which runs the official Forge installer, because the Gradle plugins for those versions no longer start the game reliably. Its game directories are under `launch/legacy-forge/runs`.

## License

CC0-1.0
