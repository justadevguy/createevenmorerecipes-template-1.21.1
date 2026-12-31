---
name: bakery-plan
description: "Bakery & Cakes plan, 2026-12-20: placeable flavour cakes + tiers, frosting fluids, Decorating Station, pastry / cookie / donut / sourdough machines, showpieces, chocolatier + decor, twins, seasonal bakes, audit; 30 features in 6 sequential chats; package culinary/bakery/; builds on finished Culinary (v1.0.131); chat 1 (Cakes) DONE 2026-12-20 (v1.0.133); chat 2 (Pastry) DONE 2026-12-20, merged as v1.0.142; chat 3 (Showpieces) DONE 2026-12-20, merged as v1.0.145; chat 4 (Chocolatier) DONE 2026-12-20, merged as v1.0.148; chat 5 (Tiers and extras) DONE 2026-12-20, merged as v1.0.154; chat 6 (Audit) DONE 2026-12-20, merged as v1.0.157; plan finished"
metadata:
  node_type: memory
  type: project
  chat_topic: BakeryCakes
  originSessionId: 408c7cf6-0a44-4e9e-9235-9ac373ac752c
  modified: 2026-12-20T21:37:35.248Z
---

Planned 2026-12-20 (`/plan-update Bakery stuff, like cakes`), after Culinary (6 chats, v1.0.131) was fully merged. A bolt-on to Culinary: package `culinary/bakery/` (holder `Bakery`, sub-holders per chat, client `culinary/bakery/client/`), generators `tools/culinary/gen_culinary_bakery*.py` + table `tools/culinary/culinary_bakery_table.py` (copy `culinary_table.py` / `gen_culinary_larder.py` pattern), guide `guide/systems/bakery.md` (add to `guide/README.md` in chat 1, `gen_guide_toc.py`), advancement folder `culinary/bakery/`, check `food-bakery` in `tools/check_food.py`.

Already built (do NOT redo): Brick Oven (`baking`, 17 recipes incl. croissant, cinnamon roll, carrot cake slice, pies, pizza, muffins, cupcakes, pretzel, baguette), Proofing Cabinet (4 doughs), Deep Fryer (Plant Oil), Confectionery Kettle (Chocolate Bar, Caramel), Ice Cream Churn, Plating Station, dining decor (`bakery_counter`, `market_stall`, `striped_awning`, `plate_setting`, tables), Pantry Cabinet + Food Display Case, Food Factory, Compressed / Supercompressed twins of 7 stations (`culinary/twins/CulinaryTwins`), 60 culinary advancements, 9 Ponder scenes. Existing items: `butter`, fluid `cream`, `chocolate_bar`, `cocoa_nibs`, `minecraft:milk`, Create wheat flour, `yeast_culture`, Dinner Plate, `culinary_foods` / `culinary_ingredients` tags. `reg_find` showed no whipped cream, sprinkles, sourdough, cake blocks yet.

## User decisions
- Run **after culinary chat 6** (done): no parallel culinary work.
- Cakes: **placeable flavour cake blocks with slices + stackable Wedding Cake tiers** (not items only).
- Frosting: **frosting fluids** (Mixer-made, applied in a Decorating Station / Spout), not items.
- 30 features in 6 chats: 5 chats of 5 features, then an audit chat of 5 (user asked to pump up from 22 / 4).
- Plan approved as presented; stretch item 25 (Baking Pans) droppable. Model + effort per chat are my suggestions.

## Features and chats (sequential, each merged into main via /finish before the next)
1. **Chat 1, Cakes (Sonnet high) - DONE 2026-12-20, merged as v1.0.133:** (1) foundation (package, table, `food-bakery` check + rank ladder batter < sponge < frosting < finished cake < slice, guide, advancement folder); (2) seven frosting fluids (Buttercream, Chocolate Ganache, Cream Cheese Frosting, Whipped Cream, Fondant, Sugar Glaze, Caramel Sauce) + Mixer recipes from Butter / Cream / Chocolate Bar (Ganache, Caramel heated); (3) five batters (vanilla, chocolate, carrot, red velvet, lemon) baked in the Brick Oven into sponge layers + about 6 toppings (sprinkles, candied cherry, fondant flower, chocolate shavings ...); (4) about 8 placeable flavour cake blocks (the five sponge flavours + Cheesecake, Strawberry, Black Forest) with a slice item each and a Cake Knife; (5) Decorating Station (`cake_decorating`: sponge + frosting fluid + toppings -> cake).
2. **Chat 2, Pastry (Sonnet high) - DONE 2026-12-20, merged as v1.0.142:** (6) Pastry Sheeter (`laminating`: Dough + Butter -> Laminated Dough, then croissant variants, pain au chocolat, danishes, palmiers); (7) cookies and bars (about 10: chocolate chip, oatmeal, shortbread, gingerbread, brownie, biscotti ...); (8) Glazing Rack (`glazing`) + donuts (Deep Fryer, then glazed, chocolate, sprinkle) + glazed cinnamon rolls; (9) Sourdough Crock (`sourdough`: Starter from flour + water, then sourdough, rye, brioche, bagel, focaccia); (10) filled pastries and tarts (eclair, cream puff, cannoli, fruit tart, strudel, baklava; filled in the Decorating Station).
3. **Chat 3, Showpieces (Sonnet high) - DONE 2026-12-20, merged as v1.0.145:** (11) Wedding Cake (stackable up to 3 tiers, big Feast slice); (12) Birthday Cake (lightable candles, blown out on the first slice, confetti particles) + number candles 0-9; (13) Sugar Rush effect (short Speed + Haste from desserts, level I cap, no crash; tag `culinary_desserts`); (14) Cake Stand + Cake Dome; (15) Cupcake Tower (holds up to 12 cupcakes, Spice Rack-style).
4. **Chat 4, Chocolatier, decor, seasonal - DONE 2026-12-20, merged as v1.0.148 (Sonnet high; haiku agent only for decor JSON copied from named siblings):** (16) Baker decor set (Bread Basket, Baker's Rack, Flour Sack, Pastry Shelf; NOT another awning / counter: `striped_awning` and `bakery_counter` exist); (17) Cooling Rack (`cooling`: sets glazes and chocolate); (18) Chocolate Fountain + dipped treats (strawberries, pretzels, marshmallows); (19) Gingerbread House block (Decorating Station); (20) Pinata block (drops confectionery only, never metal).
5. **Chat 5, Tiers and extras - DONE 2026-12-20, merged as v1.0.154 (Sonnet high; Baking Pans (25) DROPPED):** (21) Compressed twins of all 6 new machines (Decorating Station, Pastry Sheeter, Glazing Rack, Sourdough Crock, Cooling Rack, Chocolate Fountain): add rows to `CulinaryTwins` / `gen_culinary_twins.py`; (22) Supercompressed twins (`AUTO` rows in `gen_supercompressed.py`, `PENDING` stays empty); (23) seasonal bakes (pumpkin pie, yule log, fruitcake, hot cross buns, panettone, stollen, mince pie, gingerbread men); (24) baker trades (Farmer / Wandering Trader sell toppings, sprinkles, Cake Knife via `CulinaryTrades`); (25) STRETCH: Baking Pans (reusable catalyst pans).
6. **Chat 6, Audit (Sonnet medium; a sonnet agent for Ponder):** (26) about 8 Ponder scenes (decorating, tiers, glazing, laminating, sourdough, cake knife, chocolate fountain, showpieces; structures in `tools/ponder/culinary.py` pattern); (27) JEI categories + info pages + Display Sources for every machine (or earlier chats already did: audit that); (28) about 30 advancements + lang pass; (29) balance audit (nutrition caps, no food loops, performance review); (30) final `check_food.py`, guide TOC, `check_all`, `check_boot --sable`.

## Extras to fold in per chat
Each chat adds its JEI info pages, generic Workshop machine Display Source, 3-6 advancements (`gen_culinary_advancements.py` pattern), lang, guide section and `check_all.py`. `food-final` (existing) requires every machine to have a JEI info page, an advancement and a `CulinaryPonderTags` entry, and every dish / ingredient to be a recipe result: new machines register their Ponder tag in chat 6 (or stub earlier so the check stays green). Event-driven only: candles use block state + one scheduled tick; tiers by neighbour change, no scans.

## Gates and rules that bite
- Frontier tier (no Bronze / Cast Iron / Steel / Thermal Mechanism): Pastry Sheeter, Glazing Rack, Sourdough Crock, Cooling Rack (Andesite Mechanism). Brass (Create's Precision Mechanism): Decorating Station, Cake Knife, Chocolate Fountain. Compressed twins Thermal-gated (Bronze / Steel gated tags `createevenmorerecipes:gated/<form>/<metal>`). Final choice per machine in its chat.
- No infinite food: slices never turn back into cakes or ingredients; Starter comes only from flour, never from food; nutrition and saturation capped; `check_food.py` loop check gets the new ranks. Sugar Rush capped at level I, no stacking.
- Pinata drops confectionery only; no new metal, no gem or metal rewards from trades or blocks (no-infinite-metal rule); Blazesteel / Cryosteel gates untouched.
- Lang and tags: bakery generator writes its own lang and tags; `culinary_foods` is written whole by `gen_culinary_core.py` from `culinary_table.py` (`ALL_DISHES`): add bakery foods to the table that script reads, never append from the bakery generator (gen-drift). After a lang merge conflict take main's `en_us.json` and rerun the culinary generators, then `gen_ponder_lang.py` last.
- Hand-copied numbers (nutrition, times, mB) in lang, JEI and Ponder text must be updated with the code. Machine-pumped fluids into `OWN_NATURAL_FLUIDS` in `tools/check_progression.py`. Never re-register a fluid or item id (`reg_find.py` every id).
- Version race: other plans run in parallel (small-items, frontier-workshop, logistics-extensions); `/finish` merges main first and bumps `mod_version`.
- Sable: any check mixing block position with player / entity position goes through `SableCompat`.

## VERIFY before building
- Chat 1: whether `Station` / `StationBlockEntity` can take a fluid tank + 3 item entries for the Decorating Station (Shaker and Tea Press already do: one fluid in / one out); whether vanilla `CakeBlock` can be subclassed for flavours or `BITES` needs its own property; how frostings register (`ExpansionFluids.def` via generated `CulinaryFluids`, see guide "Chat 4 as built"); `reg_find` on every id.
- Chat 2: whether the Pastry Sheeter can reuse the Noodle Press / Proofing Cabinet pattern; Deep Fryer donut recipes use existing `plant_oil`.
- Chat 3: tier design for the Wedding Cake as block state (property `tiers` or three blocks); candle lighting and the scheduled tick; Cupcake Tower copies the Spice Rack handler pattern.
- Chat 4: compare with `culinary/decor/` names (`DiningBlock`, boxes in `gen_culinary_decor.py`) so decor does not duplicate.
- Chat 5: how `CulinaryTwins` STATIONS and `gen_culinary_twins.py` / `SupercompressedMachines9` AUTO rows are laid out; whether `Station` recipes can hold a catalyst (Baking Pans; drop the stretch if not).

## Why
User wants 15+ features and loves extra content (30 chosen); no mixins and no new gate, so Sonnet throughout (no Opus). Cakes first because pastry, showpieces and decor all use the batters, frostings and Decorating Station; twins after all machines exist; audit last so Ponder and balance see the final set. Related: [[finished-updates]] (Culinary v1.0.131).

## Chat 1 as built (facts the guide `guide/systems/bakery.md` may not stress)
- Table is `tools/culinary/culinary_bakery_table.py`, imported by `culinary_table.py` into `ALL_DISHES/INGREDIENTS/STATIONS` (add chat 2 rows there, in new `BAKERY2_*` lists or append). Ranks live in `BAKERY_RANKS` (batter/topping 4 < sponge 5 < cake 6 < slice 7; a Chocolate Bar is rank 3, so anything made from it needs rank >= 4; the Brick Oven's `carrot_cake_slice` forced to 7).
- Decorating Station reuses `StationBlockEntity` + one new `Station` row (4 in / 1 out / 2000 mB tank), recipe type `cake_decorating`, `Bakery` holder. `check_food.py` `food-bakery` added; `check_kitchen_java` reads `BakeryFoods.java` too.
- Cakes are `FlavorCakeBlock` (bites 0-6, no BE); frostings are `ExpansionFluids.def` in generated `BakeryFluids`; `gen_fluid_textures.py` imports `culinary_bakery_table.FLUIDS`.
- `decorating_station` stubbed into `CulinaryPonderTags` (no scene yet: chat 6). Frostings not in the `drinks` tag. VERIFY items of chat 1 resolved: Station takes tank + 4 items fine; vanilla `BITES` property reused, not `CakeBlock` subclass.
- Not seen in game: all art, cake placing/eating, the Station running. Version race: main was 1.0.132 (frontier-workshop chat 3).

## Chat 2 as built (facts the guide may not stress)
- 3 Frontier machines `pastry_sheeter` / `glazing_rack` / `sourdough_crock` (holder `BakeryPastry`, recipe types `laminating` / `glazing` / `sourdough`), 11 ingredients (rank 4) + 34 foods (rank 5); generator `tools/culinary/gen_culinary_pastry.py` (+ `culinary_pastry_art.py`, table `PASTRY_*` in `culinary_bakery_table.py`), generated `BakeryPastryFoods.java`. Rows of 10 advancements added to `gen_culinary_advancements.py`; machines stubbed in `CulinaryPonderTags` (scenes chat 6). Compressed twins of the 3 machines: chat 5.
- Reused existing `doughnut` / `cinnamon_roll` / `croissant` (Glazing Rack takes them). Gingerbread man stays free for chat 5 (chat 2 has `gingerbread_cookie`). Plan said 6 filled pastries, built 7 (+ chocolate tart); 7 baked pastries; 10 cookies / bars.
- VERIFY resolved: Station recipes may omit the fluid on a tank machine (Sourdough brioche); Pastry Sheeter is a plain Station, no Noodle Press pattern needed.
- Not seen in game: all art, machines running, JEI layout.
- Version race: the main checkout was dirty for a while (another session), so the branch was re-merged with main three times (1.0.136 -> .139 -> .140 -> .142).

## Chat 3 as built (facts the guide may not stress)
- No machine, no new gate. Hand-written blocks in `BakeryShowpieces` (+ `WeddingCakeBlock`, `BirthdayCakeBlock` extend `FlavorCakeBlock`, whose `takeBite` is now an overridable instance method; `CakeSupport` holds the stand / dome guard), generated `BakeryShowpieceFoods` (2 slices, 4 frosted cupcakes, 10 Number Candles), generator `gen_culinary_showpieces.py` (+ `culinary_showpiece_art.py`, `SHOWPIECE_*` / `FROSTED_CUPCAKES` / `OLD_DESSERTS` in `culinary_bakery_table.py`). Sugar Rush = event on `LivingEntityUseItemEvent.Finish` + cake bites, tag `culinary_desserts` (generated whole). New advancement kind `rush`.
- Plan deviations: Number Candles are Stonecutter recipes from `#minecraft:candles` (not Station); Cake Dome is a model that reaches up into the block above (y to 32); Cupcake Tower needed 4 frosted cupcakes (not in plan). No tier-3 advancement (placed_block can't see tiers).
- Chat 4 hooks: the Cooling Rack / Chocolate Fountain are plain Station rows (copy `BakeryPastry`); `check_food.py` `check_showpieces` exists; the next free dessert additions go in `OLD_DESSERTS` or the tables so `culinary_desserts` picks them up.
- Not seen in game: all art, domed model, candle cards / flame, tier stacking, Tower with hoppers, Sugar Rush modifiers.
- Version race: main was 1.0.144 (culinary-2 chat 4) at merge; lang conflict resolved by taking main's `en_us.json` and rerunning the culinary generators + `gen_ponder_lang.py`.

## Chat 4 as built (facts the guide may not stress)
- Holder `BakeryChocolatier`, generator `gen_culinary_chocolatier.py` (+ `culinary_chocolatier_art.py`, table `CHOC_*` in `culinary_bakery_table.py`), generated `BakeryChocolatierFoods` (13 foods). Two `Station` rows with 4 in / 3 out slots + 2000 mB tank: Cooling Rack (Frontier) and Chocolate Fountain (Brass). Gingerbread House = `FlavorCakeBlock` subclass (7 bite models from one box list), Pinata = block with `hits`, its loot table decides drops (Stick right click, 4th hit). Baker decor = 4 more `PIECES` in `gen_culinary_decor.py`.
- Deviations: recipe types are `bakery_cooling` / `chocolate_dipping` (`cooling` and `dipping` already exist: Maintenance, Varnish; a duplicate type or JEI category id would clash). Seasonal bakes and gingerbread man stay chat 5. A Station recipe's max input count counts entries (a repeat is an entry): 4 cookies = 4 entries. Any new dish/food set needs `gen_culinary2_dining.py` rerun (food_group tags, `generated` check fails otherwise).
- Chat 5 hooks: add `cooling_rack` / `chocolate_fountain` (and the 3 pastry machines + Decorating Station) to `CulinaryTwins`; seasonal bakes use `CHOC_DESSERTS`-style desserts listing (add ids to the table so `culinary_desserts` picks them up).
- Not seen in game: all art (contact sheet only), the machines running, Pinata hits / burst, house bite stages.

## Chat 5 as built (facts the guide may not stress)
- Twins: just appended the 6 stations to `CulinaryTwins.STATIONS` (Supercompressed loops it), `TWINS` in `gen_culinary_twins.py` (all Bronze: none heated), `AUTO` in `gen_supercompressed.py`, `twin()/supertwin()` args in the 6 bakery `CulinaryJEI` categories, 12 ids in `CulinaryPonderTags`. Generator run order that worked: all `tools/culinary/gen_*.py` alphabetically, then `culinary2/gen_*.py`, `gen_supercompressed.py`, `gen_ponder_lang.py`.
- Seasonal bakes = 8 more `PASTRY_DISHES` rows (group `seasonal`; `spiced_pumpkin_pie` because vanilla has `pumpkin_pie`); Brick Oven has only 3 input slots (boot test failed on 4-input recipes: new `check_food` input-slot check, counts distinct items).
- `BakeryTrades` self-subscribed (Farmer toppings + Cake Knife lvl 5, Wanderer sprinkles / fondant flower). Baking Pans dropped: no catalyst field on Station recipes.
- Chat 6 hooks: 6 machines + 12 twins need Ponder scenes / `CulinaryPonderTags` already stubbed; advancements added so far in chat 5: `compressed_bakery`, `holiday_baking`, `holiday_spread`.
- Not seen in game: twin frames, seasonal textures, trades.

## Chat 6 as built (facts the guide may not stress)
- Six Ponder scenes (`CulinaryBakeryScenes`, `tools/ponder/bakery.py`): decorating, pastry, sourdough, chocolatier, cakes, showpieces (plan said ~8; twins ride on their machine's scene). JEI, Display Sources and the 33 advancements were already done by chats 1-5 (`food-final` green), so no extra advancements were added.
- Version race: main was 1.0.156 at merge; lang conflict taken from main, culinary generators rerun, `gen_ponder_lang.py` last.
- Not seen in game: every scene (camera, text length, dome / tier models, candle flame).
