---
name: culinary-3-plan
description: "Culinary III: 11 new cooking stations and about 70 dishes, 15 features in 2 chats, Sonnet medium"
metadata:
  type: project
chat_topic: CulinaryThree
---

# Culinary III (planned 2026-12-25, approved)

## User decisions
- Focus on new cooking stations and dishes.
- Stations come from the templates (stock machine shapes, free tiers, JEI and Ponder); only the Rotisserie and the Skewer Grill get custom turning parts.
- 15 features in 2 chats, Sonnet medium.
- Build after Dessert Expansion chats 8 to 10 (`archive/dessert-expansion-plan.md`): both edit the food tables and `en_us.json`.

## Features and chats
1. DONE 2026-12-25. Chat 1, hands-on stations (Sonnet medium): 1 Marinating Tub (cold; marinated meats, ceviche, gravlax); 2 Rotisserie (heated, Brass; roast chicken, doner, shawarma, porchetta); 3 Skewer Grill (heated; yakitori, satay, souvlaki, street corn); 4 Sauce Mill (pesto, salsa, guacamole, hummus, curry pastes); 5 Breading Station (schnitzel, katsu, tempura, finished in the Deep Fryer); 6 Dumpling Folder (ravioli, gyoza, pierogi, empanadas, wontons); 7 Rice Cooker (heated, Brass; congee, risotto, donburi, jollof); 8 Braising Pot (heated; bourguignon, tagine, carnitas, short ribs).
2. DONE 2026-12-25. Chat 2, finishers and the restaurant (Sonnet medium): 9 Salamander Broiler (heated, Brass; lasagna, gratins, French onion soup, melts); 10 Noodle Bar (Brass; ramen, pho, udon, laksa); 11 Sous Vide Bath (water and heat, Brass; steaks, confit, soft eggs); 12 six placeable feasts (whole roast, taco platter and others); 13 combo platters on the Plating Station; 14 diner orders at the Freight Office, paying vouchers; 15 Restaurant Kitchen Grand Multiblock for bulk cooking.

Gates: Andesite Mechanism unless marked Brass (Create's Precision Mechanism). Twins are Thermal gated.

## Templates
- Stations: `tools/tables/machines_table.py` (`gen_machines.py`: three tiers, JEI, Ponder, heat, cold, two fluids).
- Dishes and feasts: `tools/culinary/foods_table.py` (`servings` for feasts).
- Orders: `contracts_table.py`. Multiblock: `multiblocks_table.py`. Advancements: `advancements_table.py`. Decor: `tools/decor/gen_decor.py`.

Built in chat 1: notes in `guide/systems/culinary.md` "Culinary III chat 1 as built" (guacamole is made from zucchini, there is no avocado).

## Extras to fold in per chat
JEI info pages, Ponder scenes, advancements, Display Link sources (free with the machine kit) and a few kitchen decor blocks.
No food turns back into an ingredient; seeds and produce only from loot, grass drops and trades; no metal from orders.

## VERIFY before building
- A Frontier-tier station from `machines_table.py`: the `metal` field must not pull a gated plate into the plain recipe (own `craft` pattern, `andesite_mechanism`).
- New foods need food groups (`tools/culinary2/gen_culinary2_dining.py`) and a food-loop rank in `tools/check_food*.py`.
- Run `tools/reg_find.py` on every new id. `dutch_oven` is taken (Ironworks cookware), hence Braising Pot.
- A custom renderer on a machine-kit station: `KitMachineRenderer` (`guide/architecture.md`, "Machine kit").
- Diner orders: contracts may only ask for items, and pay vouchers and reputation.
- Restaurant Kitchen: next free wall id, limit of 9 items and 2 fluids per recipe.

## Why
Culinary I and II, Bakery and Dessert cover baking, frying, drinks, meat, world cuisines and sweets. These stations add marinating, spit roasting, skewers, sauces, breading, filled pasta, rice, braising, broiling, noodle bowls and sous vide.
