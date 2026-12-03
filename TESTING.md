# Manual tests

Run these on a Paper 26.3 server with `UBCR_1-0-0.jar` in `plugins/`, joining with a Minecraft client. Use a fresh world with only you online. Set `view-distance=32` and `simulation-distance=10` in `server.properties` so the result clearly comes from the plugin and not from the server settings.

Watch chunks with `paper chunkinfo` in the console. `Total` includes `Inactive` chunks that Paper unloads after a delay (`delay-chunk-unloads-by`, 10 s by default), so right after lowering the render distance compare `Total - Inactive`.

## Expected values

| Render distance | `Total - Inactive` | `Entity Ticking` |
|---|---|---|
| 2 | 81 | 25 |
| 8 | 441 | 289 |
| 12 | 841 | 625 |
| 16 | 1,369 | 1,089 |
| 32 | 4,761 | 4,225 |

`Total - Inactive` = (2 × (render + 2) + 1)². `Entity Ticking` = (2 × render + 1)².

Without the plugin the same server loads 4,761 chunks and ticks 441 at every render distance.

## Tests

1. **Join.** Join with render distance 8.
   Result: 441 / 289.
2. **Change render distance while online.** Set it to 32, then 2, then 16.
   Result: 4,761 / 4,225, then 81 / 25, then 1,369 / 1,089.
3. **Change world.** At 16, go to the Nether (`/execute in minecraft:the_nether run tp @s 0 100 0`).
   Result: the Nether shows 1,369 / 1,089.
4. **Respawn.** At 8, `/kill` and respawn.
   Result: 441 / 289.
5. **Rejoin.** Leave, set render distance 12, join again.
   Result: 841 / 625.
6. **No errors.** The console shows no errors or warnings from UBCR.

## Results, Paper 26.3 build 273

All six tests were run with a protocol test client (not a real Minecraft client) that sends the render distance in its client settings like a real client does. A probe plugin logged Paper's own values for the player.

| Step | Client | View | Simulation | `Total - Inactive` | `Entity Ticking` |
|---|---|---|---|---|---|
| Join | 8 | 8 | 8 | 441 | 289 |
| Changed online | 32 | 32 | 32 | 4,761 | 4,225 |
| Changed online | 2 | 2 | 2 | 81 | 25 |
| Changed online | 16 | 16 | 16 | 1,369 | 1,089 |
| Nether | 16 | 16 | 16 | 1,369 | 1,089 |
| Respawn | 8 | 8 | 8 | 441 | 289 |
| Rejoin | 12 | 12 | 12 | 841 | 625 |

Same server without UBCR: view 32 and simulation 10 at every step, 4,761 chunks loaded and 441 entity ticking whether the client was on 2, 8, 16 or 32.

UBCR logged nothing except loading, enabling and disabling. No errors or warnings came from it.
