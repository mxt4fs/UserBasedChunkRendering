# Manual tests

Run these on a Paper 26.3 server with `UBCR_0-1-0.jar` in `plugins/`, joining with a real Minecraft client. Use a fresh world with only you online. Set `view-distance=32` in `server.properties` so the result clearly comes from the plugin and not from the server default.

Watch loaded chunks with `paper chunkinfo` in the console (or as an operator in game). With the plugin, view distance equals your render distance, and Paper loads radius `view + 1` around you (the border ring the client needs), so the expected `Total` is about `(2 * (render + 1) + 1)²` plus a few spawn chunks. The numbers below are calculated from that rule, not measured. Compare them to the real output and judge the *shape*: small at low render distance, large at 32, and always changing when you change the setting.

## Expected values

| Client render distance | view distance | simulation distance | `Total` chunks (approx.) |
|---|---|---|---|
| 2 | 2 | 2 | ~49 |
| 8 | 8 | 8 | ~361 |
| 16 | 16 | 16 | ~1,225 |
| 32 | 32 | 32 | ~4,489 |

## Tests

1. **Low render distance.** Join with render distance 8, run `paper chunkinfo` in the console.
   Result: `Total` is around 360, nowhere near the ~4,500 that a server-wide view distance of 32 would load.
2. **Change render distance while online.** Set render distance to 32 in Video Settings, wait a couple of seconds, run `paper chunkinfo` again.
   Result: `Total` grows to roughly 4,500. Set it back to 8: `Total` shrinks back to around 360 within a few seconds.
3. **Tiny render distance.** Set render distance to 2.
   Result: `Total` is roughly 50 and the console shows no errors.
4. **Relog.** At render distance 8, leave and rejoin.
   Result: `Total` is around 360 again right after joining (no stuck value from the previous session).
5. **Change world.** Travel to the Nether (or `/execute in minecraft:the_nether run tp @s 0 100 0`), then run `paper chunkinfo`.
   Result: the Nether total matches your render distance, not the server's 32.
6. **Respawn.** Die (`/kill`) and respawn, then run `paper chunkinfo`.
   Result: same totals as before dying.
7. **Simulation follows render distance.** Compare `Entity Ticking` in `paper chunkinfo` at render distance 4 and at 16.
   Result: the `Entity Ticking` count is clearly larger at 16 than at 4.
8. **Module switch.** Set `modules.distance.enabled: false` in `plugins/UBCR/config.yml` and restart. Join at render distance 8.
   Result: console shows `[UBCR] [distance] disabled in config.yml`, and `paper chunkinfo` shows the server-wide view distance being loaded (far more than ~360 chunks).
9. **Startup is clean.** Delete `plugins/UBCR/config.yml` and start the server.
   Result: UBCR enables with no errors or warnings, and the new `config.yml` contains `modules.distance.enabled: true`.
10. **Defaults merge.** Put `custom-user-key: 7` and `modules: {}` in `config.yml`, restart.
    Result: `modules.distance` (with its comments and `enabled: true`) is added and `custom-user-key: 7` is untouched.

## Automatically checked (no client needed), Paper 26.3 build 273

- Tests 8 (log line only), 9 and 10 were run on a headless server: UBCR enabled with no errors or warnings from the plugin, config defaults were written, an existing user value (`enabled: false`) and an unrelated key were kept, and a missing section was added with comments.
- The Brigadier command hook was checked with a throwaway module: a command registered by an enabled module worked, and the same command did not exist when that module was disabled.
- Tests 1 to 7 need a real client and were **not run**.
