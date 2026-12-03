# UBCR

Paper plugin that gives every player the render distance they chose in their own Minecraft settings.

- View distance = simulation distance = the player's render distance.
- Updates when a player joins, changes render distance, changes world or respawns.
- Limited only by what Paper allows (2 to 32).
- No commands, no config.

Requires **Paper 26.3 or newer** and **Java 25**.

## Install

Put `UBCR_1-0-0.jar` into your server's `plugins/` folder and start the server.

## Build

```
./gradlew build
```

Needs JDK 25 (set `JAVA_HOME` if your default is older). The jar is `build/libs/UBCR_1-0-0.jar`.

Manual tests are in [TESTING.md](TESTING.md).

## License

GPL-3.0, see [LICENSE](LICENSE).
