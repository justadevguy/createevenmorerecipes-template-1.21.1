---
name: transport-storage-plan
description: "Transportation & Storage update plan (2026-12-12): chutes, funnels, tunnels, belts, vaults, depots in 5 metal tiers (Bronze, Cast Iron, Steel, Titanium, Blazesteel), 11 extras; planned, not built"
metadata:
  node_type: memory
  type: project
  originSessionId: d6925241-732c-4653-8480-8ff3844f8ced
  modified: 2026-12-12T20:05:40.645Z
---

**Decisions (user, 2026-12-12):** all of the proposed shape; 5 metal tiers **Bronze, Cast Iron, Steel, Titanium, Blazesteel**, no Compressed tier; include belts; "default vault cap"; all 11 extras.

**Families:** Chutes (Steel Chute already exists in `millworks/conveyance/`, fold into the ladder, fix M14 mixin), Funnels + Belt Funnels, Tunnels, Belts, Vaults, Depots.

**Extras (all in):** Filtered Chute, Chute Splitter, Vault Interface, Vault Sorter, Locked Vault, Vault fill Display Source + comparator-by-item, Belt Splitter/Merger, Overflow Funnel, Item Buffer Tunnel (9 slots), Stack Counter Sensor, Ponder + JEI info + `transport/root` advancements.

**Create 6.0.11 findings (checked in sources jar):**
- Belts: Create tests `AllBlocks.BELT.has(state)` ~20 times (BeltBlock, BeltSlicer, BeltRenderer, BeltTunnelBlock, BeltFunnelBlock, movement handler). A separate belt block class would break all of them -> **keep Create's belt block, store the tier on the belt block entity** (NBT), mixin `BeltBlockEntity.getBeltMovementSpeed()` (`getSpeed()/480f`) to multiply it, a tiered Belt Connector item (`BeltConnectorItem` hard-codes `AllBlocks.BELT`) that tags the belts it places, and a tint/texture swap in the belt renderer.
- Vaults: `ItemVaultBlockEntity` hard-codes `AllBlockEntityTypes.ITEM_VAULT`, capacity `AllConfigs.logistics.vaultCapacity` per block, `getMaxWidth()` = 3, `getMaxLength(r)` = r*3: subclass with own BE type (Silo pattern), override both.
- Funnels: `FunnelBlockEntity` cooldown from `AllConfigs...defaultExtractionTimer`; "is brass" = `AllBlocks.BRASS_*FUNNEL.has` (filter slot) -> override in subclass BE; belt funnel/tunnel check `AllBlocks.BELT`, which stays valid with the BE-tier approach.
- Chutes: `AbstractChuteBlock.isChute` is `instanceof`, `getExtractionAmount()` and `getItemMotion()` overridable (Steel Chute does it).

**Defaults to confirm:** vault dims/slots per tier (watch performance: handler size = slots x blocks): Bronze 3x3x9 @20, Cast Iron 4x4x12 @22, Steel 5x5x15 @24, Titanium 6x6x18 @28, Blazesteel 7x7x21 @32. Speeds: chute x1.6/x2.5(Steel exists)/..., belt x1.5/2/2.5/3/4 via the tier field.

**Gates:** Bronze+ Thermal-gated (Thermal Mechanism or gated input), gated metal tags `createevenmorerecipes:gated/<form>/<metal>` (titanium, cast_iron, blazesteel, steel, bronze exist), Cast Iron only via Blast Furnace chain, Blazesteel gated by Titanium + Ultra heat.

**Status:** planning; no branch/worktree yet. Next version after 1.0.48.

**Status 2026-12-12:** built in worktree `cemr-transport`, uncommitted, mod_version 1.0.50. Belt multipliers 1.25-2.5x. Tunnel connected textures skipped; depot tier only enlarges the output buffer. Overlaps the stale tiered-vaults WIP (ids are `<tier>_vault`). Ponder/visuals not checked by eye.

**Update:** merged into main 783a1825; tunnel connected textures added (TierTunnelCT). Other session's 1.0.49 bump left in `git stash`.
