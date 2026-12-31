---
name: food-art-plan
description: "Food art restyle: 3 chats redraw every food icon, placed food block and food crop in a hand-pixelled Farmer's Delight style"
metadata:
  type: project
chat_topic: FoodArt
---

Food art restyle, planned 2026-12-27. Goal: the mod's food looks in the style of the mod Farmer's Delight. All art is original: never copy, trace or recolour that mod's textures. Art only: no gameplay, id, recipe or balance changes.

**User decisions:** restyle ALL food art: food and ingredient item icons, placed pies, cakes and feasts, and the food crops. Machine textures stay as they are. The user was shown 8 sample icons (`food-art-samples.py`) and picked the scope; no changes to the samples were asked for. The new art replaces the old (no toggle). This deliberately reworks old content with the new kit.

**The style:** dark outlines tinted toward the object's hue (never black); 3-5 tones per material with hue shifting (shadows redder, highlights yellower); light from the top left; wooden bowls for soups, stews and curries instead of white plates; ingredients as readable clusters of 2-4 pixels, not single-pixel speckle; one distinct silhouette per food family; every dish has its own detail, so no two are a pure recolour of each other.

**Current state:** about 700 PNGs under `textures/item/culinary` (716 files, a few not food), mostly blobs, plates, bars and bottles drawn by ellipse code in `tools/culinary/culinary*_art.py`, `gen_culinary_*.py`, `tools/culinary2/` and `tools/culinary/gen_foods.py`; 538 `textures/block/culinary` files of which about 320 are machine faces (out of scope) and about 130 are plants. Food elsewhere: at least `tools/fluids/gen_food_textures.py`; the rest must be listed in chat 3.

## Features and chats

21 features, sequential, each merged into main first; Sonnet medium for all.

1. Chat 1 (Sonnet medium, the new framework) DONE 2026-12-27: (1) art kit `tools/culinary/foodart.py`: pixel grids with palette slots, ramps with hue shift, shared wooden bowl, plate, jar and bottle bases, outline; (2) one art table (item id -> template, colours, garnish) with its generator, and the old generators skip the ids it owns, so each PNG has one writer; (3) `tools/food_sheet.py` (before/after contact sheets) and a check that fails on identical or unlisted food art; then redraw (4) soups, stews and curries, (5) plated meals and salads, (6) breads and loaves, (7) pies and tarts, (8) sandwiches, burgers, skewers and meats.
2. Chat 2 (Sonnet medium) DONE 2026-12-27: (9) cakes and cake slices, (10) pastries, cookies and doughnuts, (11) frozen desserts, (12) candy and chocolate, (13) world sweets, custards and puddings, (14) bottled drinks, mugs and boba, (15) jars, cans and preserves. 303 icons, shapes in `foodart.py`, lines in `food_art_table.py`; 187 icons left in `food_art_pending.txt` for chat 3 (ingredients, doughs, spices and jars of spice, produce, moulds, number candles, plates).
3. Chat 3 (Sonnet medium) DONE 2026-12-27: (16) ingredients, doughs, batters and spices, (17) produce and seeds, (18) food outside the culinary folder, (19) placed pies and cakes (top, side, cut face, bottom), (20) feasts and other servings blocks, (21) crop, bush and fruit tree stages.

**Extras to fold in per chat:**
- A preview sheet per category, shown to the user after each chat.
- Chat 1: put the whole sheet of its categories next to the old art for a go-ahead before chat 2.
- Chat 3: servings blocks show a clear cut face and filling at every stage; `check_client.py --world changed` pictures of the placed food and crops.

**VERIFY before building:**
- How each generator writes its item PNGs (a shared save function to skip owned ids, or one edit per script), and that a rerun of every touched generator leaves `git status` clean.
- Which textures are shared between an item icon and a block, overlay or GUI (number candles, cupcakes), so a redraw does not break a model.
- The full list of edible items (Java food properties) against the art table.

**Why:** today many foods are the same blob, bar or plate with other colours, with single-pixel speckle and grey-white outlines that read poorly at inventory size.

**How to apply:** `/chat food-art`. Chat 1 reads `guide/systems/culinary.md` heads and `tools/culinary/gen_foods.py` first, and used the sample sheet as the reference. As built: `guide/systems/culinary.md` "Food art kit"; chats 2 and 3 move ids from `food_art_pending.txt` into the table.
