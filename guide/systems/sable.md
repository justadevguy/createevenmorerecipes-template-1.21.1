# Sable compatibility

Optional Sable (sub-level physics) support through Sable Companion. Moved verbatim from CLAUDE.md's "Cross-file systems" section; keep it up to date when changing these systems.

## Sable compatibility

**Sable compatibility** (`compat/sable/SableCompat`): Sable is optional; we jar-in-jar **Sable Companion** (MIT, `sable_companion_version`), whose default implementation answers "no sub-levels" when Sable is absent and is replaced by Sable's when installed. Sable itself is never a compile dependency (`localRuntime` only with `-Pwith_sable=true`).
- Blocks on a sub-level live at huge "plot" coordinates (around x/z 20,000,000) while players and the world stay global. Any check that mixes a block position with a global one must convert: `SableCompat.distanceSqr` (global distance between two points, either in a plot) or `toFrameOf` (a global point, e.g. eyes, into a block's frame). Comparing two positions on the same sub-level, or fixed offsets (Parallel lanes, basins two below), needs nothing. Client drawing in world space (`RenderLevelStageEvent`) has to go through `getContainingClient(pos).renderPose(partialTick)`, as `LogisticsNodeClient` does.
- Use the six-double `distanceSquaredWithSubLevels` overload: Companion 1.6.0's fallback `(Position, Position)` overload ignores Y and Z.
- Sable mixes into many of the same Create classes we do. A mixin whose target method Sable replaces fails to apply (crash when the class loads, `defaultRequire` 1): `PackagePortTargetSelectionHandler.validateDiff` is one, so our frogport reach wraps its call sites instead. When adding or changing a mixin, run the client with `-Pwith_sable=true` and make the class load (a temporary `Class.forName` of each target catches it without playing).
- Testing on a sub-level: in a game test, build normally, run `sable assemble area <from> <to>` through the server's command dispatcher, and look the sub-level up a tick or two later (`getAllIntersecting`); it falls under physics, so find blocks in the plot near `logicalPose().transformPositionInverse(old position)`.
- `SableCompat.tiltDegrees(level, pos, up)`: angle in degrees (0 to 180) between a block-frame direction and world up through the containing sub-level's `logicalPose().orientation()`; -1 off a sub-level. Used by the Mercury Tilt Switch (`redstone/gadget/`). Not tested on a live sub-level.
