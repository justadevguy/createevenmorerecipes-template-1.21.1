---
name: industrial-update-plan
description: "Infrastructure (ex-Industrial) update, shipped as v1.0.34 with Foundry + Frontier: ~80% functional Bronze/Cast Iron/Steel infrastructure blocks + generated decor/paint set; built + merged into main"
metadata:
  node_type: memory
  type: project
  originSessionId: 6bf39742-f8b7-42f7-a360-388615ac6222
  modified: 2026-12-06T22:43:18.972Z
---

Planned and built 2026-12-06, merged into main as 32d6751d (planned v1.0.35; the user set the shipped version to 1.0.34 on 2026-12-06, 2b55b90e). Renamed from "Industrial" to **Infrastructure** (package `infrastructure/`, guide `guide/systems/infrastructure.md`, advancement root `infrastructure/root`) so it isn't confused with the existing `industry/` package. Verified: build, check_assets, generators, game-test server (all blocks place, E-Stop stops a motor, mixins apply incl. with Sable, datapack loads), client log clean. NOT checked by eye: models, textures, renderers (Blast Door slide, Warning Beacon lens), particles, 17 Ponder scenes.

User decisions:
- Split is **80% functional, 20% decor** (by effort); decor still gets the **full set per tier + 16 painted Steel Plating colours + Hazard Plating**, made by one generator script.
- Functional blocks, all chosen: Pressure Gauge, Sprinkler, Faucet, Steam Vent, Bronze Bell Alarm (Bronze); Smokestack, Floor Drain with rain collecting, Fire Hydrant, Cast Iron Anvil, Incinerator (Cast Iron); Flow Meter, Relief Valve + Manifold, Blast Door, Steel Scaffolding, Factory Siren, Warning Beacon, Weighbridge, Steel Drum, E-Stop Button, Steel Silo (Steel).
- Extras chosen: Bronze Casing (+ encased shaft/cog/large cog/pipe), Fabrication routes for decor (through the Fabrication generator, 2.5x checked), Steel Silo, Ponder + advancements.
- User said "add all the extras and go": also Compressed Smokestack (Blazesteel, 16 segments), Steel Sprinkler (radius 5, auto fire trigger), Smoke Detector (redstone on fire/smoke, triggers Hydrant/Sprinkler/Siren), Display Sources for Weighbridge/Silo/Drum, Drum + Silo mounted on contraptions, Boiler Smokestack bonus mixin (Opus does it).
- Smokestack: +5% faster heat-up AND -5% fuel per segment, cap 8 segments (40%).

Related: [[foundry-tier-plan]], [[industry-line-plan]], [[fabrication-update-plan]], [[parallel-stage-agents]]
