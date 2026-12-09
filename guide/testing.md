# Testing

There are no unit tests, no permanent game tests and no linter. Verify a change by
building (`./gradlew build`), running `python3 tools/check_assets.py` and
`python3 tools/check_gated_tags.py`, then launching the client and grepping the log for
`/ERROR]`, `InvalidInjection`, `Missing textures`, `Unable to`. The `minecraft:placeable`
tag error comes from TaCZ and is expected. Mixin changes also need a run with
`-Pwith_sable=true` (see `guide/systems/sable.md`).

## Temporary game tests

For logic that needs a real server world, write a temporary game test and delete it
before committing:

- A class annotated `@GameTestHolder(MODID)` + `@PrefixGameTestTemplate(false)`
  (NeoForge registers it automatically).
- An empty structure `.nbt` under `data/createevenmorerecipes/structure/` as its template.
- Run `./gradlew runGameTestServer` (no EULA needed).

Rules:

- Give each `@GameTest` its own `batch` when it builds outside its template.
- Never build over or power the structure block at relative (0,0,0).
- Use `FakePlayerFactory` (TaCZ breaks `makeMockServerPlayerInLevel`).
- Power kinetics with `create:creative_motor` and poll for results instead of
  asserting after a fixed tick count.
- The game-test server ticks much faster than real time, so anything on a wall clock
  (TaCZ's draw and fire cooldowns) needs a long `timeoutTicks`.

Per-system tips are in each guide under `guide/systems/`.
