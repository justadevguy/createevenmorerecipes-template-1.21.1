# Bulk Sweetening: plan and status

A fifth Encased Fan processing type. A **sugar cane plant** in the air current sweetens items on belts, on depots and on the ground. Mobs and players caught in the air get Speed, and animals get fed.

## Decisions

| Question | Decision |
|---|---|
| What happens to items | New candy items, vanilla conversions, and Awkward → Swiftness potions |
| Catalyst | Only a sugar cane plant (block tag `createevenmorerecipes:fan_processing_catalysts/sweetening`) |
| Success chance | Pumpkin → Pumpkin Pie 35%. Every other recipe 65%. A failed roll destroys the input, as with Create's chance outputs. |
| Entities | Speed I. Speed II when a Fan Extension runs at its top tier (256 RPM, 6x). Animals are fed too. |
| Candy list | Candied Apple, Sugared Berries, Sugared Glow Berries, Candied Melon, Sweet Cocoa |

## Built (first pass)

- `sweetening/Sweetening.java`: registers the recipe type, serializer and fan type, and holds the catalyst tag key.
- `sweetening/SweeteningRecipe.java`: one input, up to 12 outputs (the same shape as Create's haunting recipe).
- `sweetening/SweeteningType.java`:
  - Priority 500.
  - The air is white and pink, with sugar particles.
  - Speed is refreshed only when it is weaker or about to run out, and never overrides a stronger effect.
  - Feeding runs every 40 ticks per mob:
    - Baby animals grow by vanilla's per-feed amount.
    - Horses, donkeys and llamas heal 1 HP.
    - Untamed horses gain +3 temper, as with vanilla sugar.
- `compat/jei/`: the mod's first JEI plugin. It adds a "Bulk Sweetening" page that shows the fan with sugar cane in front. The catalysts are the Encased Fan (named "Fan behind Sugar Cane") and Sugar Cane.
- Recipes in `data/createevenmorerecipes/recipe/sweetening/`:

  | Input | Output | Chance |
  |---|---|---|
  | apple | candied apple | 65% |
  | sweet berries | sugared berries | 65% |
  | glow berries | sugared glow berries | 65% |
  | melon slice | candied melon | 65% |
  | cocoa beans | sweet cocoa | 65% |
  | wheat | cookie | 65% |
  | pumpkin | pumpkin pie | 35% |
  | awkward potion | swiftness | 65% (normal, splash and lingering) |

- Food values (nutrition / saturation modifier):

  | Item | Nutrition | Saturation modifier |
  |---|---|---|
  | Candied Apple | 6 | 0.5 |
  | Sugared Berries | 3 | 0.2 |
  | Sugared Glow Berries | 3 | 0.2 |
  | Candied Melon | 3 | 0.4 |
  | Sweet Cocoa | 2 | 0.3, fast to eat |

- Textures are placeholders: the vanilla source item, tinted, with white sugar pixels.

## Design note

- The potion recipes are plain JSON. They use NeoForge's `neoforge:components` ingredient rather than code, so they get the same chance roll and appear in JEI. The cost is that modded potions that brew with sugar aren't picked up automatically. Add a JSON file for each one.

Shipped in 1.0.4 and tested in-game.

## Still to do

- Real textures.
- Optional: a `sweetenable` attribute for Create filters, like `washable` and `hauntable`.
