---
name: tacz-expansion-plan
description: "TaCZ expansion: tiered ammo boxes, special ammo for any gun, more guns, 3 chats"
type: project
chat_topic: TaczExpansion
---

Agreed 2026-12-28.

## User decisions
- Special ammo: any gun can load special rounds of its own caliber (mixin into TaCZ), not one gun variant per round.
- Higher ammo box tiers give more space and perks (ground pickup, faster reloads, several calibers).
- All 3 chats, 22 features.

## Assumptions
- New guns reuse TaCZ models with new colours, stats and behaviour; no new animated gun models.
- Box capacity is in stacks of one caliber. TaCZ's own boxes: Iron 3, Gold 6, Diamond 9 (capacity = stack size x `AMMO_BOX_STACK_SIZE` x (level + 1)).

## Features and chats
1. DONE 2026-12-28. Chat 1 (Sonnet medium, ammo boxes, 8): (1) ammo box framework + Bronze box (8 stacks); (2) Steel box (12), picks up matching ammo; (3) Tool Steel box (16), faster reloads; (4) Titanium box (24), 2 calibers; (5) Blazesteel box (32), 3 calibers; (6) Cryosteel box (48), 4 calibers; (7) Bandolier, small, several calibers, early game; (8) placeable Ammo Crate that feeds Deployers and refills boxes.
2. DONE 2026-12-28. Chat 2 (Opus high, mixin into TaCZ, 7): (9) ammo switching, any gun loads special rounds of its caliber; (10) hollow point; (11) armour piercing for more calibers; (12) incendiary and Dragon's Breath; (13) cryo rounds (Cryo Forge gated); (14) shock rounds (Red Alloy); (15) tracer and rubber (stun) rounds.
3. DONE 2026-12-28. Chat 3 (Sonnet medium, guns, 7): (16) 10 guns on the unused TaCZ models ak12, m249, m9a4, qbz_191, qbz_95, qr_24, taurus500, timeless50, type_81, urgi; (17) charge-up rifle; (18) frost gun; (19) chain-shock gun; (20) rivet gun firing the mod's hardware; (21) attachments for the new guns; (22) advancements, JEI pages, Ponder for the Ammo Crate.

## Build notes (VERIFY first)
- Boxes: TaCZ reload code takes any `IAmmoBox`; subclass `AmmoBoxItem` under our own ids and override its capacity and insert methods. Check `tacz/AmmoLoading.fillBox` (Deployer loading) respects the new capacities, and how a multi-caliber box answers `getAmmoId` / `isAmmoBoxOfGun` (chat 1 may need a mixin; if so use Opus for that part).
- Boxes need the reload-speed hook verified before (3) is built.
- Ammo switching: a gun's data names one ammo id. Find the reload, fire and bullet-spawn hooks first; keep the current special ammo (`subsonic_9mm`, `incendiary_12g`, `ap_556x45`) working.
- Each box and round takes its metal's existing gate; Blazesteel and Cryosteel rules in `guide/rules.md`.
- A table template for boxes and for special ammo, one entry each, so later additions are cheap.
- Position or entity distance checks go through `SableCompat`; boot with Sable for any mixin.

Chat 1 notes: perks are cumulative upward; capacity is shared between calibers; multi-caliber needed no mixin (`guide/systems/tacz.md`, "Ammo boxes"). Chat 2 must extend `AmmoBoxItem.isAmmoBoxOfGun` for special ammo.

Chat 2 notes: `guide/systems/tacz.md`, "Special ammo". Rounds are lines of `special_ammo_table.py`; a chat 3 gun with a new caliber adds it to `CALIBERS`.

## Not duplicated
Purple trials plan: its two guns, ammo and attachments stay there; no Dread items here. War ruins draft may give TaCZ ammo as loot; no loot sources are added here.

## Extras to fold in per chat
Lang, JEI info page, advancements, `guide/systems/tacz.md`, Sable check. After chat 3: report what templates covered and the top 3 weak spots that needed custom work.

## Why
The mod has many guns but only TaCZ's three ammo boxes and three special rounds.
