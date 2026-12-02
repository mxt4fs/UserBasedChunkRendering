# UBCR: guide for Claude Code sessions

UBCR is **one Paper plugin jar that holds every server feature as a module**. Never create a second plugin or jar for a new feature. Add a module to this one.

- Paper 26.3 (minimum), Java 25, Gradle Kotlin DSL, Paper API only (`compileOnly`). No other libraries, no shading.
- Base package `ubcr`. Main class `ubcr.UBCRPlugin`. Jar: `build/libs/UBCR_<version with dashes>.jar` (e.g. `UBCR_0-1-0.jar`).
- Build: `./gradlew build` (needs a JDK 25; set `JAVA_HOME` if the default JDK is older).
- Use only stable, non-deprecated Paper API. No NMS or server internals, so the jar keeps loading on later Paper versions.

## The module pattern

```
src/main/java/ubcr/
  UBCRPlugin.java        main class: one list of modules, config loading, enable/disable order
  module/Module.java     interface: id(), enable(ModuleContext), disable()
  module/ModuleContext.java  per-module config section, log prefix, tracked listeners, Brigadier commands
  <id>/                  ONE PACKAGE PER MODULE (e.g. distance/)
src/main/resources/
  plugin.yml             name, version, main, api-version, authors. No commands, no permissions per feature.
  config.yml             defaults for every module under modules.<id>
```

How it works:

- `Module.id()` is both the package name by convention and the config section: `modules.<id>`.
- On enable, `UBCRPlugin` saves `config.yml` if missing, copies **missing** default keys from the bundled `config.yml` into the server's file (values the user set are never changed), then enables each module whose `modules.<id>.enabled` is `true`.
- On disable, modules are disabled in reverse order of enabling. After `disable()`, the module's listeners are unregistered by `ModuleContext.close()`.
- A module that throws while enabling is logged and skipped. The other modules still run.
- Logging goes through `ModuleContext.info(..)` / `warn(..)`, which prefix the module id: `[UBCR] [distance] ...`.
- Listeners: `context.registerListener(listener)`. Never register them on the plugin directly, or they will not be removed when the module is disabled.
- Commands: `context.registerCommands(commands -> commands.register(...))`, which uses Paper's Brigadier API through `LifecycleEvents.COMMANDS`. **Never add commands or permissions to plugin.yml.** Only enabled modules call `registerCommands`, so a disabled module registers no commands. Call it from `enable()`.

## Add a module: exact steps

1. Create the package `src/main/java/ubcr/<id>/` and a class `<Id>Module implements Module` in it. Put listeners, commands and helpers in the same package.
2. In `enable(ModuleContext context)`, register listeners/commands through `context`. Read settings from `context.config()` (the `modules.<id>` section).
3. Register it with **one line** in the `modules` list in `UBCRPlugin`: `new <Id>Module()`.
4. Add its defaults to `src/main/resources/config.yml` under `modules.<id>` and always include `enabled: true` (or `false` if it should be opt-in). Add a comment line above each key. Existing servers pick the new keys up automatically on next start.
5. `./gradlew build`, then start a Paper server with the jar and check: no errors or warnings from UBCR, the new section appears in `plugins/UBCR/config.yml`, and `enabled: false` disables the module.
6. Add its manual tests to `TESTING.md` and a line to `README.md`.

Do **not**: edit plugin.yml for a feature, add a new jar/Gradle subproject, add libraries, or touch another module's package.

## Existing modules

- `distance` (`ubcr.distance`): sets every player's view and simulation distance from their own client render distance (view = render, simulation = render, both limited to Paper's 2..32). A vanilla client never sends a simulation distance, so it is derived from the render distance. There are no commands and nothing is saved per player. Applied on join, one tick after a render-distance change, world change and respawn, and to everyone online when the module is enabled.

## Rules for this repo

- It is public: no personal data, emails or chat/session links in files or commit messages.
- Keep it small. Features that were explicitly declined (lag guard, automatic distance changes, elytra limits, player messages, bStats metrics, update checker) must not be added unless the owner asks for them.
