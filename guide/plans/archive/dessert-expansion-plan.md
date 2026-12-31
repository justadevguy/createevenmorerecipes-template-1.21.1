---
name: dessert-expansion-plan
description: Dessert Expansion (desserts only) - 48 features in 8 build chats + polish + audit; all 10 chats done
metadata:
  type: project
chat_topic: DessertExpansion
---

# Dessert Expansion (planned 2026-12-21, approved)

## User decisions
- Desserts only (not general culinary). 10 chats: 6 features each for chats 1-8, then 1 polish and 1 audit chat.
- Families: chocolate from bean, custards and world desserts, candy works, frozen parlour, boba/milk tea and matcha.
- Headline features, both wanted: build-your-own sundae, and dessert display + vending.
- A few new dessert effects besides the existing Sugar Rush.

## Features and chats
1. Bean to bar (Sonnet medium): 1 Cocoa Conche; 2 cocoa mass, butter, powder; 3 Tempering Table; 4 Chocolate Moulder + moulds; 5 dark, milk, ruby, white bars; 6 giant placeable chocolate bar. DONE 2026-12-21, merged as v1.0.228 (guide/systems/dessert.md).
2. Chocolatier II (Sonnet low): 7 Enrober; 8 pralines and filled chocolates; 9 placeable assortment box; 10 surprise chocolate eggs; 11 chocolate drinks and fondue pot; 12 chocolate sculptures; chocolate effect. DONE 2026-12-21, merged as v1.0.232.
3. Frozen (Sonnet low): 13 Gelato Freezer; 14 gelato flavours; 15 Soft Serve machine; 16 Cone Iron + cones; 17 Ice Shaver + shaved ice; 18 ice cream sandwiches and bars; cooling effect. DONE 2026-12-21, merged as v1.0.238 (Refreshed effect; food in frozen/FrozenFoods.java, not foods_table.py).
4. Parlour and shop (Sonnet medium): 19 Sundae Counter; 20 build-your-own sundae + banana split; 21 Soda Fountain floats; 22 Dessert Display Case; 23 candy jars; 24 Vending Machine. DONE 2026-12-22, merged as v1.0.241.
5. Candy works (Sonnet low): 25 Cotton Candy Spinner; 26 Taffy Puller; 27 candy canes; 28 rock candy crystallizer; 29 jawbreaker drum; 30 gummy and jelly moulds. DONE 2026-12-22, merged as v1.0.244.
6. Custards and meringue (Sonnet low): 31 Custard Pot; 32 flan, pudding, panna cotta (wobble when placed); 33 creme brulee with torching step; 34 mousse, tiramisu; 35 meringue, macarons; 36 souffle, trifle. DONE 2026-12-22, v1.0.253
7. World desserts (Sonnet low): 37 Waffle Iron; 38 Crepe Griddle; 39 Mochi Mortar + mochi; 40 dorayaki, dango; 41 gulab jamun, kulfi; 42 churro and fried variants. DONE 2026-12-22, v1.0.259
8. Boba and matcha (Sonnet low): 43 cassava and taro crops; 44 tapioca + popping pearls; 45 Milk Tea Bar (tea, milk, pearls, sweetness); 46 Cup Sealer; 47 matcha desserts; 48 tea house decor. DONE 2026-12-25.
9. Polish (Sonnet low): Ponder, JEI info, advancements, lang, balance. DONE 2026-12-25.
10. Audit (Opus high): all build chats, food loops, performance, Sable. DONE 2026-12-25 (run on Sonnet medium, no Sable run: no mixins in this update).

## Notes from building
- v1.0.236: plain foods/ingredients go in `tools/culinary/foods_table.py` (one line each, `gen_foods.py`); new generators import `tools/genlib.py`. No real food uses the table yet (chat 3 did not use it: the note landed while it was building; first use: chat 4).
- New foods also need `tools/culinary2/gen_culinary2_dining.py` (food groups) and a food-loop rank (`CHOCOLATIER_RANKS` pattern).
- Recipe type `tempering` belongs to utility alloys, so ours is `chocolate_tempering`. Grep a new recipe type or lang key before using it.
- Recipe classes go one per file (check_limits cannot read nested ones).
- In culinary generators `ing`: `c:x` is `create:x`, `m:x` is `minecraft:x`.
- Chat 7: gulab jamun was already built (v1.0.219, culinary/mithai); only kulfi is left of feature 41.

- Chat 4: our vendor is `dessert_vending_machine` (`vending_machine` is Postal's); `sprinkles` is Bakery's; Whipped Cream is a fluid (topping = Cream Dollop). `#culinary_candies` (gen_culinary_parlour.py) lists sweets for the Candy Jar: add chat 5's candies to it.

- Chat 5: `grape_jelly` is the larder's (ours is `grape_gumdrop`); grep new item ids with `reg_find.py` first. New station recipe classes: set input count and `canRequireHeat` to match. Fresh worktrees fail `check_boot` once on a missing server.properties (rerun).

- Chat 6: chocolate_mousse, custard and the meringue dishes are lines of `foods_table.py`; placeable desserts reuse `WobbleDessertBlock` (`culinary/custard/`).

## Extras to fold in per chat
Compressed + Supercompressed twins (generators), JEI categories, advancements, Display Link sources, a little themed decor.
Gates: simple machines Andesite Mechanism, advanced Precision Mechanism, frozen need a Cold Plate, twins Thermal. No food back into ingredients (check_food.py ranks). No infinite metal.
Reuse, don't duplicate: Chocolate Bar, ice creams, milkshakes, matcha/matcha powder, Tea Press, cocoa nibs (Coffee Roaster), Bakery Station framework (guide/systems/bakery.md), culinary.md chat 3.
Vending sells only to players from owner stock (no villager auto-buy: emerald farm); Sable: entity/player distance via SableCompat.
VERIFY: per-stack FOOD data component for sundae / milk tea; one input one recipe per machine; new effect vs cap.
Droppable: surprise eggs, popping pearls, sculptures.

## Why
Bakery already covers cakes, pastry, cookies, donuts and simple sweets, so this adds new families. Pyro and Steel Variants plans may run in parallel: shared en_us.json, tag files, version number.
