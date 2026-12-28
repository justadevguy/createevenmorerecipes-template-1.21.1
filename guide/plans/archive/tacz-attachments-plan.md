---
name: tacz-attachments-plan
description: "TaCZ attachments expansion: more attachments and new kinds inside TaCZ's six slots, 3 chats, 22 features"
type: project
chat_topic: TaczAttachments
---

Agreed 2026-12-28.

## User decisions
- "More types" means new kinds of attachment inside TaCZ's six slots (scope, muzzle, stock, grip, laser, extended mag), with new Java behaviour where TaCZ's data cannot do it. No seventh slot.
- 3 chats, about 22 features.

## Assumptions
- Attachments are recolours of TaCZ default-pack models (no new animated models).
- A kit in the magazine slot takes the place of an extended magazine (TaCZ's own `ammo_mod_*` do this); that is the trade-off.

## Features and chats
1. DONE: Chat 1 (Sonnet medium, table and data-only kinds, 8): (1) TaCZ attachment table with modifier overrides, melee data, tags and loot-only entries; (2) ammo kits in the magazine slot: match, overpressure, subsonic, slug; (3) effect bayonets (bronze, red alloy, blazesteel, cryosteel); (4) suppressor tiers; (5) brakes, compensators and chokes; (6) drum, quick-draw, light, shotgun and sniper magazines; (7) stocks: light, heavy, marksman; (8) foregrips and hand stops.
2. DONE: Chat 2 (Sonnet medium, gadgets with behaviour, 7): (9) attachment behaviour hook (which gadgets the held gun carries) + rangefinder; (10) target designator (the aimed mob glows); (11) thermal scope (outlines mobs while aiming); (12) night-vision scope; (13) magnet grip (pulls drops while held); (14) brass catcher (gives casings back for the ammo line); (15) frost and shock muzzles (on-hit effects).
3. DONE: Chat 3 (Sonnet medium, more optics, automation and finds, 7): (16) dot sights and 2x/4x/8x scope tiers; (17) lasers in several colours and strengths; (18) a Deployer fits attachments to a gun on a belt or depot; (19) Attachment Rack for storage; (20) rare loot-only attachments in structure loot; (21) advancements and JEI pages; (22) Ponder for the Deployer fitting and the rack.

## Build notes (VERIFY first)
- TaCZ `AttachmentType` is a fixed enum: SCOPE, MUZZLE, STOCK, GRIP, LASER, EXTENDED_MAG (checked in the 1.2.0 jar).
- Attachment data takes modifiers (ADS, inaccuracy, recoil, rpm, damage, pierce, armour ignore, head shot, ammo speed, range, knockback, ignite, explosion, silence, weight, extended mag level) and `melee` with effects; see `data/attachments/bayonet_m9_data.json` in TaCZ's default pack.
- Today's attachments: `ATTACHMENTS` in `tools/tables/guns_table.py` (copies base data unchanged) plus older generators. `tools/tables/attachments_table.py` is for plates, so name the new table differently. Don't port the old entries.
- A gun only takes what its `allow_attachments` file lists. Ammo kit tags are on few default guns, and lasers have no shared tag: the table must add new attachments to the guns meant to take them.
- Ammo kits must not fight the special-ammo mixins (pierce, armour ignore, fire); see `guide/systems/tacz.md`.
- Chat 2: prefer TaCZ and NeoForge events over mixins (`EntityHurtByGunEvent` is already used by `RoundEffects`). Verify how to read a gun's installed attachments and the client aiming state. Cache by held stack, no big area scans. Positions and distances go through `SableCompat`; boot with Sable for any mixin.
- Chat 3: verify TaCZ's API for installing an attachment; `tacz/AmmoLoading` shows the Deployer hook.
- Each attachment takes its metal's existing gate (`guide/rules.md`).

## Not duplicated
The guns, special ammo and boxes of the finished TaCZ expansion; Purple Trials attachments.

## Extras to fold in per chat
Lang, JEI info, `guide/systems/tacz.md`. After chat 3: report what templates covered and the top 3 weak spots that needed custom work.

## Why
TaCZ has six slots but this mod's attachments are mostly muzzles and scopes that only change numbers.
