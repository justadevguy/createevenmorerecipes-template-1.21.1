# Create Recipe Guide (Create 6.0.11, NeoForge 1.21.1)

Every format below was copied from Create's own recipes inside the jar
(`create-1.21.1-6.0.11-346.jar` → `data/create/recipe/`). When in doubt, open that
folder in your IDE (External Libraries → create) and copy a real recipe.

---

# Where Recipes Go

New recipes are one line each in `tools/tables/recipes_table.py` (bulk entries for many metals, woods or colours), not JSON files by hand; the formats below are what it writes.

Same place as vanilla recipes: `src/main/resources/data/mystical_foods/recipe/`.

You can use subfolders to keep things tidy. The subfolder becomes part of the recipe ID,
so it doesn't change how the recipe works:

```
data/mystical_foods/recipe/
├── milling/specks_of_powder.json      → mystical_foods:milling/specks_of_powder
├── mixing/sweet_powder.json
└── powdered_cookie.json               (normal crafting recipes can stay here)
```

> Recipe file names must be unique within a folder. If an item has both a crafting
> recipe and a Create recipe, put the Create one in a subfolder or give it a
> different name (e.g. `sweet_powder_from_mixing.json`).

---

# The Shared Format

Almost every Create recipe type uses the same layout:

```json
{
  "type": "create:<recipe_type>",
  "ingredients": [ ... ],
  "results": [ ... ],
  "processing_time": 100
}
```

Note the differences from vanilla:
- `ingredients` and `results` are always **lists** (`[ ]`), even with only one entry.
- It's `results` (plural), not `result`.

## Ingredients (inputs)

| Kind | JSON |
| :--- | :--- |
| One item | `{ "item": "minecraft:wheat" }` |
| Any item in a tag | `{ "tag": "c:crops/wheat" }` |
| Any of several items | `[ { "item": "minecraft:sugar" }, { "item": "minecraft:honey_bottle" } ]` (a list inside the list) |
| Fluid | `{ "type": "neoforge:single", "fluid": "minecraft:water", "amount": 250 }` |
| Fluid tag | `{ "type": "neoforge:tag", "tag": "c:milk", "amount": 250 }` |

Fluid amounts are in millibuckets (mB): 1000 = 1 bucket, 250 = 1 bottle.

## Results (outputs)

| Field | Meaning | Default |
| :--- | :--- | :--- |
| `id` | The item (or fluid) produced | required |
| `count` | How many items | `1` |
| `chance` | Probability from `0.0` to `1.0` (e.g. `0.25` = 25%) | `1.0` (always) |
| `amount` | **Use instead of `count` for fluids**, in mB | — |

(The `//` comments are only explanations. JSON doesn't allow comments, so delete them if you copy this.)

```json
"results": [
  { "id": "mystical_foods:specks_of_powder" },                    // always 1
  { "id": "mystical_foods:specks_of_powder", "chance": 0.5 },     // 50% for 1 more
  { "id": "minecraft:sugar", "count": 2, "chance": 0.1 }          // 10% for 2 sugar
]
```

## Processing time

`processing_time` is in **ticks** (20 ticks = 1 second at base speed; faster rotation
processes faster). Only some types use it (milling, crushing, cutting). If you leave it
out, Create picks a default.

---

# Recipe Types

## Milling — `create:milling`
**Machine:** Millstone. Grinds one item into smaller outputs. Good for turning
berries into powder.

```json
{
  "type": "create:milling",
  "ingredients": [
    { "item": "minecraft:wheat" }
  ],
  "processing_time": 150,
  "results": [
    { "id": "create:wheat_flour" },
    { "id": "create:wheat_flour", "count": 2, "chance": 0.25 },
    { "id": "minecraft:wheat_seeds", "chance": 0.25 }
  ]
}
```

## Crushing — `create:crushing`
**Machine:** Crushing Wheels. Same format as milling, usually with longer times and
more bonus outputs.

```json
{
  "type": "create:crushing",
  "ingredients": [
    { "tag": "c:ores/aluminum" }
  ],
  "processing_time": 400,
  "results": [
    { "id": "create:crushed_raw_aluminum" },
    { "id": "create:crushed_raw_aluminum", "chance": 0.75 },
    { "id": "create:experience_nugget", "chance": 0.75 }
  ]
}
```

> Crushing Wheels can also run milling recipes, but a Millstone can't run crushing
> recipes. If you want both machines to work, use milling.

## Mixing — `create:mixing`
**Machine:** Mechanical Mixer above a Basin. Combines several items and/or fluids.
Order doesn't matter (like shapeless crafting).

```json
{
  "type": "create:mixing",
  "heat_requirement": "heated",
  "ingredients": [
    { "item": "minecraft:sugar" },
    { "item": "minecraft:cocoa_beans" },
    { "type": "neoforge:tag", "tag": "c:milk", "amount": 250 }
  ],
  "results": [
    { "id": "create:chocolate", "amount": 250 }
  ]
}
```

**`heat_requirement`** (optional, also works for compacting):

| Value | Needs |
| :--- | :--- |
| *(left out)* | No heat |
| `"heated"` | Blaze Burner under the Basin, fed with fuel |
| `"superheated"` | Blaze Burner fed with a Blaze Cake |

To repeat an ingredient, list it more than once (4 × `{ "item": "minecraft:sugar" }` = 4 sugar).

**Chance outputs work here too** (and in compacting). Create's own basin recipes just don't use them.

```json
"results": [
  { "id": "mystical_foods:sweet_powder" },
  { "id": "mystical_foods:sweet_powder", "chance": 0.25 }
]
```

**Basin limits** (mixing and compacting), from Create's `BasinRecipe` source:

| Limit | Max |
| :--- | :--- |
| Item ingredients | 64 |
| Fluid ingredients | 2 |
| Item results | 4 |
| Fluid results | 2 (fluids ignore `chance`; they always come out in full) |

> If the Basin has a filter, it is checked against the **first** entry in `results`, so put
> your guaranteed main output first.

## Compacting — `create:compacting`
**Machine:** Mechanical Press above a Basin. Same format as mixing. Used for "squish
these together" recipes.

```json
{
  "type": "create:compacting",
  "ingredients": [
    { "tag": "c:eggs" },
    { "item": "minecraft:sugar" },
    { "item": "create:cinder_flour" }
  ],
  "results": [
    { "id": "create:blaze_cake_base" }
  ]
}
```

## Pressing — `create:pressing`
**Machine:** Mechanical Press over a belt or depot. One item in, one item out.

```json
{
  "type": "create:pressing",
  "ingredients": [
    { "item": "minecraft:sugar_cane" }
  ],
  "results": [
    { "id": "minecraft:paper" }
  ]
}
```

## Cutting — `create:cutting`
**Machine:** Mechanical Saw.

```json
{
  "type": "create:cutting",
  "ingredients": [
    { "item": "create:andesite_alloy" }
  ],
  "processing_time": 200,
  "results": [
    { "id": "create:shaft", "count": 6 }
  ]
}
```

## Deploying — `create:deploying`
**Machine:** Deployer. Applies a held item to an item on a belt or depot.
- First ingredient = the item on the belt.
- Second ingredient = the item the Deployer holds.
- `"keep_held_item": true` means the held item isn't used up (good for tools).

```json
{
  "type": "create:deploying",
  "ingredients": [
    { "item": "minecraft:exposed_chiseled_copper" },
    { "tag": "minecraft:axes" }
  ],
  "keep_held_item": true,
  "results": [
    { "id": "minecraft:chiseled_copper" }
  ]
}
```

## Filling — `create:filling`
**Machine:** Spout. Pours a fluid onto an item. First ingredient is the item, second is
the fluid.

```json
{
  "type": "create:filling",
  "ingredients": [
    { "item": "create:blaze_cake_base" },
    { "type": "neoforge:single", "fluid": "minecraft:lava", "amount": 250 }
  ],
  "results": [
    { "id": "create:blaze_cake" }
  ]
}
```

## Emptying — `create:emptying`
**Machine:** Item Drain. The opposite of filling: one item in, an item **and** a fluid out.

```json
{
  "type": "create:emptying",
  "ingredients": [
    { "item": "create:builders_tea" }
  ],
  "results": [
    { "id": "minecraft:glass_bottle" },
    { "id": "create:tea", "amount": 250 }
  ]
}
```

## Fan processing: Splashing / Haunting
**Machine:** Encased Fan blowing through a block. Items are thrown in front of the fan.

| Type | Fan blows through |
| :--- | :--- |
| `create:splashing` | Water ("bulk washing") |
| `create:haunting` | Soul fire / soul campfire |

Vanilla `smoking` and `blasting` recipes run automatically with a fan through fire or lava,
so you don't need a Create recipe for those.

```json
{
  "type": "create:splashing",
  "ingredients": [
    { "item": "minecraft:gravel" }
  ],
  "results": [
    { "id": "minecraft:flint", "chance": 0.25 },
    { "id": "minecraft:iron_nugget", "chance": 0.125 }
  ]
}
```

## Sandpaper Polishing — `create:sandpaper_polishing`
**Machine:** Sandpaper (held in hand or in a Deployer).

```json
{
  "type": "create:sandpaper_polishing",
  "ingredients": [
    { "item": "create:rose_quartz" }
  ],
  "results": [
    { "id": "create:polished_rose_quartz" }
  ]
}
```

## Item Application — `create:item_application`
**How:** Right-click a placed **block** with an item (e.g. andesite alloy on a stripped log
makes Andesite Casing). First ingredient is the block, second is the item in hand.

```json
{
  "type": "create:item_application",
  "ingredients": [
    { "tag": "c:stripped_logs" },
    { "item": "create:andesite_alloy" }
  ],
  "results": [
    { "id": "create:andesite_casing" }
  ]
}
```

## Mechanical Crafting — `create:mechanical_crafting`
**Machine:** Mechanical Crafters. Like shaped crafting, but the grid can be **bigger than
3×3** (up to 9×9). Uses `key`/`pattern`/`result` (singular!) just like vanilla.

```json
{
  "type": "create:mechanical_crafting",
  "category": "misc",
  "accept_mirrored": false,
  "key": {
    "A": { "item": "create:andesite_alloy" },
    "P": { "tag": "minecraft:planks" },
    "S": { "tag": "c:stones" }
  },
  "pattern": [
    " AAA ",
    "AAPAA",
    "APSPA",
    "AAPAA",
    " AAA "
  ],
  "result": { "id": "create:crushing_wheel", "count": 2 },
  "show_notification": false
}
```

## Sequenced Assembly — `create:sequenced_assembly`
**Machines:** Several (Deployers, Presses, Spouts, Saws) along a belt. The item goes
through a list of steps, optionally repeated (`loops`), and becomes the final result.

| Field | Meaning |
| :--- | :--- |
| `ingredient` | Starting item (one object, **not** a list) |
| `transitional_item` | The "in progress" item shown between steps |
| `sequence` | List of steps. Each step is a normal deploying/pressing/filling/cutting recipe whose input **and** output are the transitional item |
| `loops` | How many times to run the whole sequence (default 1) |
| `results` | Final output(s). With several results, `chance` works as a **weight**: in the example below, 120 out of 150 total = 80% precision mechanism, the rest is "scrap" |

```json
{
  "type": "create:sequenced_assembly",
  "ingredient": { "tag": "c:plates/gold" },
  "transitional_item": { "id": "create:incomplete_precision_mechanism" },
  "loops": 5,
  "sequence": [
    {
      "type": "create:deploying",
      "ingredients": [
        { "item": "create:incomplete_precision_mechanism" },
        { "item": "create:cogwheel" }
      ],
      "results": [ { "id": "create:incomplete_precision_mechanism" } ]
    },
    {
      "type": "create:deploying",
      "ingredients": [
        { "item": "create:incomplete_precision_mechanism" },
        { "item": "create:large_cogwheel" }
      ],
      "results": [ { "id": "create:incomplete_precision_mechanism" } ]
    }
  ],
  "results": [
    { "id": "create:precision_mechanism", "chance": 120.0 },
    { "id": "create:golden_sheet", "chance": 8.0 },
    { "id": "create:andesite_alloy", "chance": 8.0 },
    { "id": "minecraft:gold_nugget", "chance": 3.0 }
  ]
}
```

> **Transitional items:** Create's own (like `incomplete_precision_mechanism`) are a special
> Java class (`SequencedAssemblyItem`) that shows a progress bar. To make your own,
> e.g. `mystical_foods:incomplete_enpowdered_cookie`, you need a small bit of Java.
> That's a good first Java task for step 2. Until then, you can test with a plain item.

---

# Extras

## Only load a recipe when a mod is present
Add `neoforge:conditions` at the top. Handy if you make Create **optional** later.

```json
{
  "neoforge:conditions": [
    { "type": "neoforge:mod_loaded", "modid": "create" }
  ],
  "type": "create:milling",
  ...
}
```

## Testing recipes in-game
1. `./gradlew runClient`, then make a world in creative.
2. Install **JEI** (Just Enough Items) in your dev environment so you can press `U` on an
   item to see all its recipes, including Create's machine recipes.
3. After editing a recipe JSON, run `/reload` in-game. You don't need to restart.
4. If a recipe doesn't show up, check `run/logs/latest.log` for `Parsing error loading recipe`.
   The line after it says which field is wrong.

## Common mistakes
| Symptom | Likely cause |
| :--- | :--- |
| Recipe silently missing | Used `"result"` instead of `"results"`, or `"item"` instead of `"id"` in a result |
| "Not a JSON array" error | `ingredients` or `results` written as an object `{ }` instead of a list `[ ]` |
| Fluid not accepted | Missing `"type": "neoforge:single"`, or used `count` instead of `amount` |
| Mixer does nothing | Recipe needs `heated` but there's no lit Blaze Burner under the Basin |
| Millstone won't take a crushing recipe | Millstones only run `create:milling` |
