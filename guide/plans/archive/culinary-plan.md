---
name: culinary-plan
description: "Culinary plan, 2026-12-20: new crops, bakery/sweets/dairy/preserve machines, ~30 new drinks, Food Factory Grand Multiblock, Well Fed variety bonus, check_food.py; 29 features in 6 sequential chats; package culinary/; ALL 6 chats DONE 2026-12-20 (v1.0.112, .117, .119, .122, .126, .131)"
metadata:
  node_type: memory
  type: project
  chat_topic: Culinary
  originSessionId: 8f593397-cd4e-4f62-8778-3f82c393a833
  modified: 2026-12-20T17:22:00.575Z
---

Planned 2026-12-20 (`/plan-update A lot more foods (culinary) and drinks`). Package `culinary/` (holder `Culinary`, one sub-holder per chat, client `culinary/client/`, JEI `compat/jei/culinary/`), generators `tools/culinary/` (table -> `gen_culinary_<line>.py`, copy the `tools/fluids2/` pattern), guide `guide/systems/culinary.md` (add to `guide/README.md` in chat 1), advancement root `culinary/root`, new safety script `tools/check_food.py` (wired into `check_all.py`). Builds on Homestead (Smokehouse, Dairy Churn, Cheese Wheel, `kitchen_cooking`), Millworks M3 (Cooking Range, Pressure Cooker), Ironworks I12 (Dutch Oven, Griddle), FE1 `ExpansionFood` (7 foods), FE2 Brewery (Beverage Tap, Casks, 25 drinks, `fluids2/drinks/Fluids2Drinks`, `tools/fluids2/fe2_drinks.py`), Nature (Crop Harvester / Planter / Genetics, Loam), Grand Multiblocks, Compressed / Supercompressed. `reg_find` showed no coffee_bean, tea, tomato, rice, dough, ice_cream yet. Target ~150 new items (about 120 foods, 30 drinks).

## User decisions
- Ingredients: **new crops + vanilla** (about 10 crops).
- Form: **new machines + one Grand Multiblock** (Food Factory), plus recipes on existing Cooking Range / Pressure Cooker / Dutch Oven.
- Eating: **effects + variety bonus** (Snack / Meal / Feast tiers, Well Fed bonus for eating different foods, player data, no mixin). No spoilage.
- Drinks: **many new fluids + Cocktail Shaker + Tea/Coffee line** (about 30 drinks through the Beverage Tap and Bottler).
- Extra: a **`check_food.py`** script that checks crops are registered correctly and the like.
- Plan approved as presented; stretch item 20 (Soda Fountain) droppable. Model + effort per chat are my suggestions.

## Features and chats (sequential, each merged into main via /finish before the next)
1. **Chat 1, Foundation, crops, eating (Sonnet high) - DONE 2026-12-20, merged as v1.0.112:** (1) foundation (package, tags `culinary_foods`, advancement root, guide, `check_food.py` v1); (2) about 10 crops (tomato, rice, corn, onion, chili, lettuce, garlic, vanilla ...) with seeds, loot, Loam / Harvester / Planter / vigor support; (3) Grape Trellis, Tea Bush, Coffee Shrub (multi-harvest); (4) Well Fed variety bonus + food tiers + tooltips; (5) Spice Rack + spices (pepper, curry, cinnamon, vanilla extract).
2. **Chat 2, Bakery and kitchen (Sonnet high) - DONE 2026-12-20, merged as v1.0.117 (merged late: 1.0.116 was taken by cryosteel):** (6) Proofing Cabinet (dough rises); (7) Brick Oven (breads, pies, cakes, pizza); (8) Deep Fryer (needs a cooking-oil fluid); (9) Noodle Press (pasta, ramen); (10) Plating Station (plate + ingredients -> meal).
3. **Chat 3, Sweets, dairy, preserves (Sonnet high) - DONE 2026-12-20, merged as v1.0.119:** (11) Confectionery Kettle (candy, caramel, chocolate, jam); (12) Ice Cream Churn (Cold Plate gated); (13) Cheese Cave (aged cheeses); (14) Pickling Crock (pickles, kimchi, sauerkraut); (15) Canning Line (canned food).
4. **Chat 4, Drinks (Sonnet high) - DONE 2026-12-20, merged as v1.0.122 (branch culinary-chat4; 36 drinks, 6 machines incl. Soda Fountain; stretch Pot Still only gin):** (16) about 30 new drink fluids + items (teas, coffee variants, milk drinks, smoothies, hot chocolate, ciders, liqueurs, cocktails, sodas) on the FE2 drink pattern; (17) Tea Press + Withering Rack; (18) Coffee Roaster + Espresso Machine; (19) Cocktail Shaker (two drinks + ice, recipe type `shaking`); (20) Soda Fountain + liqueur / gin Pot Still recipes (STRETCH).
5. **Chat 5, Factory, tiers, decor (Sonnet high) - DONE 2026-12-20, merged as v1.0.126 (branch culinary-chat5; built by the main agent, no subagents):** (21) Food Factory (Grand Multiblock, Steel tier); (22) Compressed twins (Oven, Fryer, Kettle, Churn, Tea Press, Roaster, Noodle Press); (23) Supercompressed twins (`check_supercompressed.py` `PENDING` stays empty); (24) Dining decor set (tables, chairs, plates, bakery counter, market stall); (25) Pantry Cabinet (food-only storage) + Food Display Case.
6. **Chat 6, Polish (Sonnet medium; a sonnet agent for Ponder):** (26) about 8 Ponder scenes; (27) JEI categories, info pages and Display Sources for every machine; (28) about 30 advancements, lang and balance audit; (29) `check_food.py` final, guide TOC (`gen_guide_toc.py`), `check_all`, `check_boot --sable`.

## Extras to fold in per chat
Each chat adds its own JEI info page, generic Workshop machine Display Source, 2-5 advancements, lang (`lang_add.py`), guide section and `check_all.py`; chat 6 does Ponder and the audit. Event-driven caching, no area scans (Cheese Cave humidity cached from neighbour changes).

## Gates and rules that bite
- Frontier tier (Proofing Cabinet, Brick Oven, Noodle Press, Cheese Cave, Pickling Crock): Andesite Mechanism, no Bronze / Cast Iron / Steel / Thermal Mechanism. Plating Station: Brass (Precision Mechanism). Deep Fryer, Roaster, Canning Line (Cast Iron / Steel) and Confectionery Kettle (Bronze): gated tags `createevenmorerecipes:gated/<form>/<metal>` only, which makes them Thermal-gated. Compressed twins Thermal-gated. Final choice per machine in its chat.
- No infinite food: no recipe turns food back into an ingredient (`check_food.py` loop check); nutrition and saturation capped; crop yield only multiplied by Crop Genetics' fixed cap.
- Cans cost iron nuggets, never refunded as metal. No new metal; Blazesteel gate untouched.
- Crops must be `CropBlock` / Stem-like so Crop Harvester and Planter work (`CropPlanterBlockEntity`, `CropHarvesterBlockEntity`).
- Hand-copied numbers (nutrition, times, mB) in lang and JEI text must be updated with the code. Machine-pumped fluids into `OWN_NATURAL_FLUIDS` in `tools/check_progression.py`. Lang-writing generators append after the ponder block: run `gen_ponder_lang.py` last. Never re-register a fluid or item id.
- Sable: any check mixing block position with player/entity position goes through `SableCompat`.

## VERIFY before building
- Chat 1: how the Crop Planter / Harvester treat tall crops (corn); whether Loam + farmland tags suffice for a rice paddy; `reg_find.py` on every id.
- Chat 2: whether a cooking-oil fluid already exists (`reg_find oil`; FE4 plan has an Oil Expeller).
- Chat 4: how new drinks register (FE2 `fe2_fluids.py` -> `gen_fe2_core.py` vs FE3 pattern) and the `drinks` fluid tag; Pot Still recipe format.
- Chat 5: Grand Multiblock hatch API (`grand-multiblocks.md`); whether Compressed twins reuse `fluids3/Tiered`; the Supercompressed rule.

## Why
User wants 15+ features and loves extra content; no mixins and no new gate, so Sonnet throughout (no Opus). Crops first because every later chat uses them. Chat 6 last so Ponder and the audit see the final set. Do NOT run in parallel with [[fluid-expansion-4-plan]] or [[cryosteel-plan]]: shared lang, tags, advancement folders and the `mod_version` race. Related: [[finished-updates]].

## Chat 1 built (facts the guide may not hold)
- Coffee Bush already existed (`fluids2/coffee`): reused, not rebuilt. Oil pressing (`oil_pressing` recipe type) already exists: chat 2's Deep Fryer can reuse it, no new oil fluid needed.
- First seed sources: 4% grass / fern drop (global loot modifier `culinary_seeds`) and Farmer / Wandering Trader trades. Well Fed via `LivingEntityUseItemEvent.Finish` + player attachment, no mixin.
- `gen_culinary_core.py` appends to shared tags (`mineable/axe` kept sorted so `gen_multiblocks` does not drift). Lang is written by the generators via `culinary_common.write_lang`; after a lang merge conflict take main's `en_us.json` and rerun the generators.
- Not seen in game: textures, Well Fed, trades, grass drop. Parts Cabinet (`bitsbobs/storage/PartsCabinet*`) is the GUI pattern for chat 5's Pantry Cabinet.

## Chat 2 built (facts the guide may not hold)
- Five machines on the Workshop machine base (Brick Oven and Deep Fryer heated via Millworks `HeatedKitchenBlockEntity`), recipe types `proofing`, `baking`, `frying`, `noodle_pressing`, `dish_plating` (NOT `plating`: Bits and Bobs owns it). Deep Fryer uses existing `plant_oil` (50 mB), no new fluid. 45 dishes, 12 ingredients in `culinary/kitchen/Dishes`; `check_food.py` rank 2 for ingredients, 3 for dishes.
- `culinary_foods` is written whole by `gen_culinary_core.py` (includes `DISHES` from the table): later chats add foods to `culinary_table.py`, never append from their own generator (gen-drift).
- On a lang merge conflict take main's `en_us.json` (`--theirs`) and rerun the three culinary generators. Not seen in game: machine textures, dish art, actual machine processing (no game test).

## Chat 3 built (facts the guide may not hold)
- Larder machines reuse chat 2's `Station` enum (five more rows) and `StationBlockEntity` / `HeatedStationBlockEntity`; only the Ice Cream Churn has a new BE (`ChilledStationBlockEntity`: Cold Plate CHILLED+ read every 10 ticks, `ColdDemander`, reuses state `NEEDS_HEAT` worded "Needs a Cold Plate"). Package `culinary/larder/` (`Larder`, `LarderFoods`, `LarderRecipes`); generator `gen_culinary_larder.py` + `culinary_larder_art.py`; table has `LARDER_*` plus `ALL_DISHES / ALL_INGREDIENTS / ALL_STATIONS` (use these in checks). 37 foods + 5 ingredients (Caramel, 3 jams, Empty Can), `check_food.py` `food-larder`.
- Max 3 ingredient entries per recipe (a repeated entry counts). Run order after a lang merge conflict (take main's en_us.json): larder, core, kitchen, advancements, then `gen_ponder_lang.py`. A fresh worktree's first `check_boot` logs a harmless `server.properties` error: rerun.
- Skipped on purpose: Cheese Cave humidity mechanic (aging is just slow). Not seen in game: all art (contact sheet only), Churn cold logic, machine processing (no game test). Chat 4 should note: no `shaking`/drinks work started; `milk` fluid is `minecraft:milk`, Cold Plate is `createevenmorerecipes:cold_plate`.

## Chat 4 built (facts the guide may not hold)
- New drinks register through `Fluids2Drinks.register(...)` (new extension point; generated `CulinaryDrinkTable`), fluids via `ExpansionFluids.def` in generated `CulinaryFluids`. `cider_bottle` / `mead_bottle` are FE1's: never redo them; ids were scanned against all registrations.
- Workshop machines take one fluid in / one out + up to 3 item entries (Shaker = one fluid + items). Drinks are in tag `culinary_drinks`, NOT `culinary_foods` (no Well Fed variety).
- `KitchenCategory.setRecipe` now draws fluid results. Generators rerun clean. `check_food.py` has `food-drinks`. Not seen in game: all art, machine processing, Soda Fountain cold, Beverage Tap pouring new drinks. Chat 5 Compressed twins should include Tea Press / Roaster; Ponder + audit chat 6.
- Chat 5 built: 7 Compressed twins (`culinary/twins/CulinaryTwins`, same KitchenMachineBlock with `compressed=true` ctors) + 7 Supercompressed (`SupercompressedMachines9`, only the gold frame recoloured); Food Factory (Steel, 5x4x5, 20 `scaled_copy` bulk recipes, 3x-4x); 8 decor blocks generated from boxes (`gen_culinary_decor.py` writes `DiningPieces.java`); `culinary/pantry/` (Pantry Cabinet GUI 36 food slots, Food Display Case 4 slots + renderer, `PantryDisplaySource`); `PantryClient.init` hooked from `CreateEvenMoreRecipesClient`; 5 advancements; `food-twins` / `food-decor` checks. Not seen in game: all art/models, decor box proportions, display renderer, pantry GUI, twin processing, Food Factory runs. Chairs are NOT sittable (chat 6 could add). Chat 6 must do Ponder for Food Factory + twins/pantry, JEI categories for Food Factory recipes, `check_food.py` final.
- Chat 6 built (v1.0.131): 9 Ponder scenes by a sonnet agent (`culinary/ponder/`, `tools/ponder/culinary.py`; gen_ponder_lang.py needs the CulinaryPonderTags entry), 21 more advancements (kinds `all` / `stack`), `check_food.py` `food-final`. JEI and Display Sources needed nothing new. Planted-block advancement icons must be an item (cuttings).
