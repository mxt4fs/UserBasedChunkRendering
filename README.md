# UBCR

One Paper plugin jar for server features, built as modules. Each module has its own on/off switch and config section.

Requires **Paper 26.3 or newer** and **Java 25**.

## Modules

### distance

Gives every player their own view and simulation distance, taken from the render distance in their own Minecraft settings.

- **View distance** = the player's render distance. A player on 8 gets 8, not the server-wide maximum.
- **Simulation distance** = the player's render distance too (how far around them mobs, crops and redstone tick).
- Both are limited only by what Paper allows (2 to 32).
- Updates right away when a player joins, changes render distance, changes world or respawns.
- No commands, nothing is saved: it follows the player's settings. A vanilla client never sends a simulation distance, so it is derived from the render distance.

## Install

1. Build it (see below) or take the jar from `build/libs/`.
2. Put `UBCR_<version>.jar` into your server's `plugins/` folder and start the server.
3. Edit `plugins/UBCR/config.yml` if you want to switch a module off:

```yaml
modules:
  distance:
    enabled: true
```

New config keys added by later versions are filled in automatically; values you set are never changed.

## Build

```
./gradlew build
```

Needs a JDK 25 (set `JAVA_HOME` if your default is older). The jar is `build/libs/UBCR_0-1-0.jar` (version with dashes).

## Adding features

Every feature is a module in this same jar. See [CLAUDE.md](CLAUDE.md) for the pattern and exact steps. Manual tests are in [TESTING.md](TESTING.md).

## License

GPL-3.0, see [LICENSE](LICENSE).
