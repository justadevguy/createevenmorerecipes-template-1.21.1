# Adding a New Item Checklist

| What | File Path | Action |
| :--- | :--- | :--- |
| Item registration & tab | `src/main/java/com/extra/mystical_foods_codingtbh/MysticalFoods.java`   | Modify |
| Display name | `src/main/resources/assets/mystical_foods/lang/en_us.json`                       | Modify |
| Item model | `src/main/resources/assets/mystical_foods/models/item/<item_name>.json`            | Create |
| Item texture | `src/main/resources/assets/mystical_foods/textures/item/<item_name>.png`         | Create |
| Crafting recipe *(optional)* | `src/main/resources/data/mystical_foods/recipe/<item_name>.json` | Create |

---

# Crafting Recipe JSON Syntax (1.21.1)

Recipes live in `src/main/resources/data/<modid>/recipe/<name>.json` (note singular `recipe/` in 1.21+, and `result` uses `"id"` instead of `"item"`).

## Shaped Crafting (`minecraft:crafting_shaped`)

Items must be arranged in the exact `pattern` (up to 3 rows of up to 3 characters; spaces `" "` are empty slots).

```json
{
  "type": "minecraft:crafting_shaped",
  "category": "misc",
  "pattern": [
    " G ",
    "GAG",
    " G "
  ],
  "key": {
    "G": {
      "item": "minecraft:gold_ingot"
    },
    "A": {
      "item": "minecraft:apple"
    }
  },
  "result": {
    "id": "mystical_foods:test_food",
    "count": 1
  }
}
```

## Shapeless Crafting (`minecraft:crafting_shapeless`)

Ingredients can be placed in any slots in the crafting grid (up to 9 entries in `ingredients`).

```json
{
  "type": "minecraft:crafting_shapeless",
  "category": "misc",
  "ingredients": [
    {
      "item": "minecraft:apple"
    },
    {
      "item": "minecraft:gold_ingot"
    }
  ],
  "result": {
    "id": "mystical_foods:test_food",
    "count": 1
  }
}
```


## Common Options
- **`category`**: Recipe book tab — `"building"`, `"redstone"`, `"equipment"`, or `"misc"`.
- **Tags instead of a specific item**: Replace `"item": "..."` with `"tag": "minecraft:planks"` (or any item tag) in `key` or `ingredients`.
- **Multiple accepted items in one slot**: Use an array, e.g. `[{ "item": "minecraft:apple" }, { "item": "minecraft:golden_apple" }]`.

---

# Create Mod JSON Recipes (1.21.1 / Create 6.0+)

Create recipes also live in `src/main/resources/data/mystical_foods/recipe/` (you can organize them into subfolders like `recipe/mixing/<name>.json`).

## Key Rules
1. **`results` is an array**: Even for a single output, Create processing recipes use `"results": [ ... ]` (not `"result": { ... }`).
2. **Outputs use `"id"`**: Result items use `"id": "mystical_foods:..."` instead of `"item"`.
3. **Use `snake_case` fields**: In 1.21+, Create uses `processing_time` and `heat_requirement`.
4. **Optional drops**: Add `"chance": 0.5` (`0.0`–`1.0`) inside a result entry for probabilistic outputs.

## Mixing (`create:mixing`) — Mechanical Mixer + Basin

```json
{
  "type": "create:mixing",
  "heat_requirement": "heated",
  "ingredients": [
    { "item": "mystical_foods:specks_of_powder" },
    { "item": "minecraft:sugar" }
  ],
  "results": [
    {
      "id": "mystical_foods:powdered_cookie",
      "count": 1
    }
  ]
}
```
- `heat_requirement` is optional: omit it (or `"none"`) for unheated, `"heated"` for a Blaze Burner, or `"superheated"` for a Blaze Cake.

## Milling / Crushing (`create:milling` or `create:crushing`)

```json
{
  "type": "create:milling",
  "processing_time": 100,
  "ingredients": [
    { "item": "minecraft:sweet_berries" }
  ],
  "results": [
    {
      "id": "mystical_foods:specks_of_powder",
      "count": 2
    },
    {
      "id": "mystical_foods:specks_of_powder",
      "count": 1,
      "chance": 0.5
    }
  ]
}
```
- `processing_time` is in ticks (`20` ticks = 1 second).

## Mechanical Crafting (`create:mechanical_crafting`)
Works like `minecraft:crafting_shaped` (`pattern`, `key`, `result`), except the `pattern` can be larger than 3×3 (up to 9×9) and uses `"result": { "id": "...", "count": 1 }`.

## Other Common `type` Values
- `create:pressing` (Mechanical Press)
- `create:compacting` (Mechanical Press + Basin)
- `create:deploying` (Deployer)
- `create:filling` (Spout — item + fluid)
- `create:haunting` / `create:splashing` (Encased Fan + Soul Fire / Water)

> **Optional compatibility tip:** If Create were ever optional instead of required, add `"neoforge:conditions": [{ "type": "neoforge:mod_loaded", "modid": "create" }]` at the top of the JSON so NeoForge skips it when Create is absent.

