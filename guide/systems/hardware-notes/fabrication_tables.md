# Fabrication tables for the Hardware parts

Generator: `tools/fabrication/gen_fabrication_recipes.py` (new `COILING` table; `coiling` added to `FAB_DIRS`, `MACHINE_IDS`, `MACHINES`). No salvage output changed.

| Machine | Recipe | Time | Ratio |
|---|---|---|---|
| Coil Winder | 1 `c:ingots/copper` -> 8 Copper Wire | 80 | 2.00 |
| Coil Winder | 1 `c:ingots/gold` -> 8 Gold Wire | 80 | 2.00 |
| Coil Winder | 2 Iron Rod -> 4 Iron Spring | 100 | 2.00 |
| Coil Winder | 2 Steel Wire -> 2 Steel Spring | 100 | 2.00 |
| Extruder | 1 `c:ingots/steel` -> 12 Steel Bolts | 80 | 2.00 (2.25 lubricated) |
| Gear Hobber | 8 `c:plates/brass` -> 9 Brass Gear | 80 | 2.25 |
| Die Caster | 20 mB molten bronze -> 1 Bronze Bushing | - | 2.25 |
| Die Caster | 20 mB molten steel -> 1 Steel Ball Bearing | - | 2.25 |

Iron/Bronze/Steel Gear were already Hobber recipes. Springs take the Extruder's rods/wire as inputs (priced raw, so no chain bonus in the ratio). Die Caster parts are one per run (fluid is 10 mB per unit; ratio 2.25 is the closest under 2.5 for n=1). Wire and springs belong only to the Coil Winder, bolts to the Extruder, gears to the Hobber, bushings and bearings to the Die Caster. Generator checks (cap, loops, ore line) pass.
