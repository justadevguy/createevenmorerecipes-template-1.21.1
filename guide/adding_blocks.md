# Adding Blocks Guide (NeoForge 1.21.1)

**First: does a shortcut already make it?** Most blocks need none of the steps below. `tools/check_templates.py` (in `check_all`) warns when a new file skips one.

| You want | Do this |
| :--- | :--- |
| Decor: cube, pillar, stairs, slab, wall (all from one `"partial"`/`"set"` line; a `"full"` line makes a whole Scorchia-style family), fence, bars, or a stock shape (catwalk, railing, pipe, chimney, drainpipe, gutter, lamp, porthole, barrels, cylinders, plinth, statue, table) or your own boxes | One line in `BLOCKS` in `tools/decor/gen_decor.py`, run it; stock shapes live in `tools/decor/shapes.py` |
| Plain food or ingredient | One line in `FOODS` in `tools/culinary/foods_table.py`, run `tools/culinary/gen_foods.py` |
| Plain item or part | One line in `ITEMS` in `tools/tables/items_table.py`, run `tools/tables/gen_items.py` |
| Processing machine with its own recipe type, plus its Compressed and Supercompressed versions, JEI and Ponder | One entry in `MACHINES` in `tools/tables/machines_table.py`, run `tools/tables/gen_machines.py` |
| The same with a model or art of its own | One `MachineKit.machine(...)` line (`guide/architecture.md`, "Machine kit"), JSON from one `g.machine(...)` call in a `genlib` generator |
| Recipes of any type, single or in bulk (per metal, wood, colour) | One line in `RECIPES` in `tools/tables/recipes_table.py`, run `tools/tables/gen_recipes.py` (`--list` shows what bulk entries expand to) |
| Fluid with bucket, tags, JEI page and optional bottle and recipes | One line in `FLUIDS` in `tools/tables/fluids_table.py`, run `tools/tables/gen_fluids.py` |
| Pipe, pump, valve, tank and Steam Engine set of a material, plain and Compressed | One entry in `SETS` in `tools/tables/fluid_sets_table.py`, run `tools/tables/gen_fluid_sets.py` |
| Metal: ingot, nugget, sheet, parts, storage blocks, optionally molten with casting and an ore with world generation | One entry in `METALS` in `tools/tables/metals_table.py`, run `tools/tables/gen_metals.py` |
| Belt Connector, Chutes, Funnel, Tunnel, Vault and Depot of a metal | One entry in `SETS` in `tools/tables/transport_sets_table.py`, run `tools/tables/gen_transport_sets.py` |
| Engine that burns items or a fluid, or runs on heat, wind or water; exhaust and ash; plain and Compressed, with Ponder scene | One entry in `GENERATORS` in `tools/tables/generators_table.py`, run `tools/tables/gen_generators.py` |
| Redstone device that reads a block or its surroundings | One entry in `SENSORS` in `tools/tables/sensors_table.py`, run `tools/tables/gen_sensors.py` (Ponder scene included) |
| Inline pipe device: meter, valve, limiter, dosing pump, one-fluid filter, converter, heater | One entry in `DEVICES` in `tools/tables/pipe_devices_table.py`, run `tools/tables/gen_pipe_devices.py` |
| Two ends joined by a line: hose, buried pipe, item tube, signal cable | One entry in `LINKS` in `tools/tables/links_table.py`, run `tools/tables/gen_links.py` |
| Trolley loading station, junction, rail control part or new trolley | One entry in `TROLLEYS` in `tools/tables/trolleys_table.py`, run `tools/tables/gen_trolleys.py` |
| Plate on a host block (vault, link, gauge, inventory, tank, machine) | One entry in `ATTACHMENTS` in `tools/tables/attachments_table.py`, run `tools/tables/gen_attachments.py` |
| Pipe-like network: conduit and ports (items, fluid, redstone) | One entry in `NETWORKS` in `tools/tables/networks_table.py`, run `tools/tables/gen_networks.py` |
| Longer or new-looking heat or cold line | `carries: "heat"` or `"cold"` in `tools/tables/networks_table.py`, run `gen_networks.py` |
| Drive or transmission between two shafts (ratio, speed governor, clutch) | One entry in `DRIVES` in `tools/tables/drives_table.py`, run `tools/tables/gen_drives.py` |
| Wall panel or shaft instrument with a dial | One entry in `INSTRUMENTS` in `tools/tables/instruments_table.py`, run `tools/tables/gen_instruments.py` |
| Trap, jet, fan, sprayer, healing post: works on what is in front of it or round it | One entry in `DEVICES` in `tools/tables/area_devices_table.py`, run `tools/tables/gen_area_devices.py` |
| One-off device, pump that draws from the world, fluid-to-fluid or two-fluid converter | One entry in `DEVICES` in `tools/tables/devices_table.py` (`does` needs no Java, `code` takes your own block entity), then `python3 tools/tables/gen_devices.py` |
| Crate, cabinet, museum case, rack or plinth: keeps items and may show them | One entry in `STORAGE` in `tools/tables/storage_table.py`, run `tools/tables/gen_storage.py` |
| Tank or item store whose equal blocks join into one (up to 3x3, 16 high) | One entry in `TOWERS` in `tools/tables/towers_table.py`, run `tools/tables/gen_towers.py` |
| Advancement (own, place, effect; also a new tab) | One line in `ADVANCEMENTS` in `tools/tables/advancements_table.py`, run `tools/tables/gen_advancements.py` |
| Ponder scene of anything else, step by step | One entry in `SCENES` in `tools/tables/scenes_table.py`, run `tools/tables/gen_machine_ponder.py` |
| Stackable framework multiblock (Industry III): Controller, body and special segments in all six tiers | One entry in `FRAMES` in `tools/tables/frames_table.py`, run `tools/tables/gen_frames.py` |
| Tool that changes blocks, sprayer, throwable, worn gear with effects | One entry in `GEAR` in `tools/tables/gear_table.py`, run `tools/tables/gen_gear.py` |
| Armour set with a set bonus | One entry in `ARMOR_SETS` in `tools/tables/armor_sets_table.py`, run `tools/tables/gen_armor_sets.py` |
| Machine upgrade (speed, stress, minimum speed, by-products, loading) | One entry in `UPGRADES` in `tools/tables/upgrades_table.py`, run `tools/tables/gen_upgrades.py` |
| Crop, berry bush or herb, wild plants and trades with it | One entry in `CROPS` in `tools/tables/crops_table.py`, run `tools/tables/gen_crops.py` |
| Fossil, relic, coin: found in chests, digs, blocks, mobs or a sifter, traded | One entry in `TREASURE` in `tools/tables/treasure_table.py`, run `tools/tables/gen_treasure.py` |
| Display Link source | `DisplayKit.source(id, X.class, DisplayKit.mode(...))` (`util/DisplayKit`) and `.display(SOURCE)` on the `BlockKit` chain; table machines and engines have one |
| Ponder scene of an existing single-block Workshop machine | One entry in `SCENES` in `tools/tables/ponder_table.py`, run `tools/tables/gen_machine_ponder.py` |
| Grand Multiblock | One entry in `NEW_MULTIBLOCKS` in `tools/multiblocks/multiblocks_table.py`, run `tools/multiblocks/gen_multiblocks.py` |
| Machine with its own behaviour, heat, renderer or tiers | `WorkshopMachines.register(...)` and your own classes (same section) |
| Any other block with a block entity | One `BlockKit.block(...).entity(...)` chain (`util/BlockKit`): stress, item / fluid access and creative tab included |
| Block whose front faces the player | Extend `util/HorizontalFacingBlock` (combines with `IBE`) |
| JEI info page | Lang key `createevenmorerecipes.info.item.<id>` only (`g.info(id, text)`); Compressed versions share it |
| Food class with its own behaviour | `util/FoodSet`; Encased Fan processing type: `util/FanProcessingKit` |
| Recipe type whose recipes only have limits | `WorkshopRecipeType.create(name, RecipeLimits.items(in, out).withFluids(in, out).withHeat())`: no recipe class, its recipes are `LimitedRecipe`s |
| Moving parts, items or fluids drawn on a `MachineKit` machine | Extend `workshop/client/KitMachineRenderer`, set it with `MachineKitClient.renderer(TIERS, X::new)` |
| Drawn textures (casing, plate, noise, item shapes, letter pictures) | `g.casing`, `g.plate`, `g.noise`, `g.item_shape`, `g.pixels`, ... (`tools/art.py`) |
| New Java files | `python3 tools/java_new.py`: leave out package and imports; `--imports --changed` after edits |
| Metal casing, encased shafts and cogwheels, metal decor set | `util/MetalCasingKit`, `util/MetalDecorSet` |
| Anything else (custom model or shape) | The steps below; the JSON still comes from `genlib` (Steps 3-7) |

Uses `colorful_block` as the example throughout. Replace it with your block's name
everywhere. Names must be lowercase, with underscores instead of spaces.

Minecraft links the Java code and the files **by name**. The registry name
`colorful_block` is what the game looks for in every folder below, so a typo in any
one place breaks that piece.

---

# Checklist

All paths start at `src/main/resources/` unless they're Java files.

| What | File Path | Action |
| :--- | :--- | :--- |
| Block + item registration | `java/.../CreateEvenMoreRecipes.java`                           | Modify |
| Block class *(only for custom shapes/behaviour)* | `java/.../ColorfulBlock.java`            | Create |
| Creative tab | `java/.../CreateEvenMoreRecipes.java` → `addCreative()`                      | Modify |
| Textures | `assets/createevenmorerecipes/textures/block/<name>.png`                         | Create |
| Block model | `assets/createevenmorerecipes/models/block/colorful_block/block.json`               | Create |
| Blockstate | `assets/createevenmorerecipes/blockstates/colorful_block.json`                 | Create |
| Item model | `assets/createevenmorerecipes/models/item/colorful_block.json`                 | Create |
| Display name | `assets/createevenmorerecipes/lang/en_us.json`                               | Modify |
| Loot table (drops) | `data/createevenmorerecipes/loot_table/blocks/colorful_block.json`     | Create |
| Tool tag *(if it needs a pickaxe etc.)* | `data/minecraft/tags/block/mineable/pickaxe.json` | Modify |
| Render type *(see-through textures only)* | `assets/createevenmorerecipes/models/block/colorful_block/block.json` → `"render_type"` | Modify |
| Glass-like properties *(see-through blocks only)* | `java/.../CreateEvenMoreRecipes.java` → block properties | Modify |
| Let light through *(see-through blocks only)* | `TransparentBlock::new` in registration, or `propagatesSkylightDown` in your block class | Modify |
| Connected textures *(Create-style casings only)* | `<name>_connected.png` sheet + `java/.../CreateEvenMoreRecipesClient.java` | Create + Modify |

> **Watch the folder names.** These must be exact: `blockstates` (plural), `loot_table` (singular),
> `loot_table/blocks` (plural), `tags/block` (singular).

Every block needs a blockstate, models, a loot table, a lang entry, and an entry in
`data/minecraft/tags/block/mineable/*.json`. Then run `python3 tools/check_all.py --fast`
(it includes `check_assets.py` and `check_gated_tags.py`).

---

# Rendering gotchas (this mod)

These are the mistakes that show up only in game or in the client log:

- Textures with transparent pixels need `"render_type": "minecraft:cutout"` (or `cutout_mipped`) in the block model JSON, or the gaps render black. `tools/check_cutout.py` finds these.
- A baked-model wrapper that merges several models must only return each sub-model's quads for render layers that model declares. Plain models return their quads for any layer, so see-through parts get drawn again in the solid layer as black. `TieredPipeAttachmentModel.getQuads` shows the fix.
- `display` transforms (`rotation`, `translation`, `scale`) in model JSON must be 3-element arrays; a 2-element one only fails in the client log (`check_assets.py` and the build miss it).
- Blockstate variant keys use the property's real name, not the field name: a `HORIZONTAL_AXIS` is `axis`, a `FACING` is `facing`. A wrong key silently matches nothing (the block renders as the missing model) and again only the client log says so.
- Most compressed models are child JSONs that `parent` Create's model and override its texture keys (`#0`, `#1`, ...). Textures are recoloured placeholders of Create's.

---

# Step 1: Textures

Draw them in Piskel at **16×16**. Save to `assets/createevenmorerecipes/textures/block/`.

- Keep textures **square** (16×16). Minecraft can read non-square textures as animations.
- If a face is shorter than 16 pixels (e.g. an 11-tall side), still use a 16×16 canvas.
  Draw in the rows the face shows and leave the rest empty. By default a block from
  y=0 to y=11 shows the **bottom 11 rows** of the texture (rows 5–16).
- Top and sides can be different textures (e.g. `colorful_block_top.png` and
  `colorful_block_side.png`).

---

# Step 2: Model in Blockbench

## Set up
1. **File → New → Java Block/Item.**
2. **File → Project…** and set **Parent Model** to `block/block`.
   This gives the block its tilted 3D look in the inventory and hand. **Without it the
   item looks flat (2D).**

## Build and texture
1. Build the shape from cubes. A full block is 16×16×16.
2. Import your textures in the **Textures** panel (or drag the PNGs in).
3. Drag a texture onto the cube to apply it to all faces.
4. To give one face a different texture, click the face, then pick the texture in the
   **UV panel** (top left).
5. Check each face's UV rectangle covers the part of the texture you drew.
6. Make sure no face is left using `#missing`. Delete faces nobody will ever see.

## Export
1. Save each texture: right-click it in the Textures panel → **Save As**, into
   `assets/createevenmorerecipes/textures/block/`.
2. **File → Export → Export Block/Item Model**, save as
   `assets/createevenmorerecipes/models/block/colorful_block/block.json`.
3. **Open the exported JSON and check it:**

```json
{
  "parent": "block/block",
  "textures": {
    "top": "createevenmorerecipes:block/colorful_block_top",
    "side": "createevenmorerecipes:block/colorful_block_side",
    "particle": "createevenmorerecipes:block/colorful_block_top"
  },
  "elements": [ ... ]
}
```

- `"parent": "block/block"` is present.
- Every texture starts with `createevenmorerecipes:block/`. If Blockbench wrote just the
  file name or a full file path, fix it by hand. Without the namespace you get magenta
  and black squares.
- `"particle"` exists (the texture used for breaking particles).

> Blockbench may name textures `"0"`, `"1"`, `"2"` instead of `top`/`side`. That works fine.
> Rename them in the Textures panel before exporting if you want readable JSON.

## See-through textures: add a render type

If your texture has any clear or see-through pixels, add a `"render_type"` line under
`"parent"`. Without it, the block looks fine in the inventory but the clear parts are
**black** when placed. Minecraft draws placed blocks as fully solid unless told otherwise.

```json
{
  "parent": "block/block",
  "render_type": "minecraft:cutout",
  "textures": { ... },
  "elements": [ ... ]
}
```

| Render type | Use when | Example |
| :--- | :--- | :--- |
| `minecraft:cutout` | Pixels are **fully clear or fully solid** | Glass, leaves, ladders |
| `minecraft:cutout_mipped` | Same, but it looks fuzzy or flickers at a distance | Leaves, grass |
| `minecraft:translucent` | **Partly see-through** pixels (tinted or faded) | Stained glass, ice |

A vanilla or Create parent (`template_torch`, `rail_flat`, `create:block/chute/block`, ...) does **not** bring a render type:
Minecraft and Create set theirs in code. Add the line to your own model. `python3 tools/check_assets.py` reports a face that
shows clear pixels without one. If it is a face reading an empty part of the texture (Create's `axis` is only filled in the
middle 4 pixels), fix the `uv` instead. On a solid full cube, fill the texture: cutout would let you see through the block.

> Re-exporting from Blockbench may remove this line (like the parent). Check the JSON after
> every export.

To make a see-through block also **act** like glass (not suffocating players, not
blocking mob vision, not carrying redstone power), add these to its properties in Java
(Step 8):

```java
.isSuffocating((state, level, pos) -> false)
.isViewBlocking((state, level, pos) -> false)
.isRedstoneConductor((state, level, pos) -> false)
```

## See-through blocks: let light through like glass

A plain `Block` with `.noOcclusion()` lets *some* light through, but dims it by 1 level per
block and blocks sunlight from above, so the space underneath counts as indoors.

### Full cube: use `TransparentBlock`

`TransparentBlock` is the class vanilla glass uses. Register with it instead of
`registerSimpleBlock` (import `net.minecraft.world.level.block.TransparentBlock`):

```java
public static final DeferredBlock<TransparentBlock> TRANSPARENT_FLOOR = BLOCKS.registerBlock(
        "transparent_floor",
        TransparentBlock::new,
        BlockBehaviour.Properties.of()
                .mapColor(MapColor.NONE)
                .strength(1.0f, 6.0f)
                .sound(SoundType.GLASS)
                .noOcclusion()
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos) -> false)
                .isRedstoneConductor((state, level, pos) -> false)
                .requiresCorrectToolForDrops());
```

| | Plain `Block` | `TransparentBlock` |
| :--- | :--- | :--- |
| Light through it | Dimmed by 1 level per block | Passes through without dimming |
| Sunlight below | Blocked; underneath counts as indoors | Reaches the ground, the same as open sky |
| Shading | Slightly darker on the block's edges | Shaded evenly, like glass |
| Two placed side by side | Shows faces between them (grid lines) | Hides the faces where they touch, looks seamless |

### Custom shape: override `propagatesSkylightDown`

A block with its own class and `getShape` (Step 9) can't also be a `TransparentBlock`.
Add this to your block class instead:

```java
@Override
protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
    return true;
}
```

### Simple full cube? Skip Blockbench

A plain cube with one texture on every side only needs this model:

```json
{
  "parent": "minecraft:block/cube_all",
  "textures": { "all": "createevenmorerecipes:block/colorful_block" }
}
```

For a different top/bottom and sides, use `minecraft:block/cube_column` with
`"end"` and `"side"` textures.

---

# Steps 3-7: Blockstate, Item Model, Name, Drops, Tool Tag

Don't write these by hand: a generator script in `tools/<system>/gen_<name>.py` does it with `tools/genlib.py` (its docstring
is the manual). For a block with one model:

```python
import sys; from pathlib import Path; sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g

g.cube_blockstate("colorful_block")   # expects the model at models/block/colorful_block/block.json; g.facing_blockstate for a front
g.block_item("colorful_block")        # the item looks like that model; pass model="ns:block/path" for another one
g.loot("colorful_block")              # without it, breaking the block drops nothing
g.tag("minecraft:block/mineable/pickaxe", ["colorful_block"])
g.lang({"block.createevenmorerecipes.colorful_block": "Colorful Block"})
```

- The tool tag is needed when the block uses `.requiresCorrectToolForDrops()`: it says which tool counts. Others:
  `mineable/axe`, `mineable/shovel`, `mineable/hoe`. For a tool tier also add `needs_iron_tool` (or `needs_stone_tool`,
  `needs_diamond_tool`).
- `en_us.json` is too big to open: a single name goes in with `python3 tools/lang_add.py KEY=VALUE`.
- Advancements: `g.advancement(...)`. List the new script in `guide/generated-files.md`.

---

# Step 8: Java Registration

In `CreateEvenMoreRecipes.java`, next to the other blocks.

## Full cube, no special behaviour

```java
public static final DeferredBlock<Block> COLORFUL_BLOCK = BLOCKS.registerSimpleBlock(
        "colorful_block",
        BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(2.0f, 6.0f)
                .sound(SoundType.METAL)
                .requiresCorrectToolForDrops());

public static final DeferredItem<BlockItem> COLORFUL_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(COLORFUL_BLOCK);
```

## Not a full cube (custom shape)

Use your own block class (see Step 9) and add `.noOcclusion()`. Without it, the faces
of blocks next to yours disappear and you can see through the world.

```java
public static final DeferredBlock<ColorfulBlock> COLORFUL_BLOCK = BLOCKS.registerBlock(
        "colorful_block",
        ColorfulBlock::new,
        BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(2.0f, 6.0f)
                .sound(SoundType.METAL)
                .noOcclusion()
                .requiresCorrectToolForDrops());

public static final DeferredItem<BlockItem> COLORFUL_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(COLORFUL_BLOCK);
```

## Useful properties

| Property | What it does |
| :--- | :--- |
| `.strength(hardness, resistance)` | How long it takes to break / explosion resistance. Stone is `1.5f, 6.0f`, iron block `5.0f, 6.0f` |
| `.sound(SoundType.X)` | Break/step sounds: `METAL`, `STONE`, `WOOD`, `GLASS`, `COPPER`, … |
| `.mapColor(MapColor.X)` | Colour on maps |
| `.noOcclusion()` | Required for anything that isn't a full solid cube |
| `.requiresCorrectToolForDrops()` | Only drops with the right tool (needs Step 7) |
| `.lightLevel(state -> 15)` | Makes the block glow (0–15) |
| `.noCollission()` | Walk through it (spelled with two s's in Minecraft's code) |

**A block with a `facing` or `axis` needs `rotate` and `mirror`**, or it faces the wrong way in a rotated schematic. Vanilla's
`HorizontalDirectionalBlock` has them; `DirectionalBlock` and plain `Block` do not. Use `util/Rotations` (`facing`, `axis`, `lane`,
`connections`); a smoke test checks it.

> Shortcut: `BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)` copies all of a
> vanilla block's properties. Works with Create blocks too, e.g. `AllBlocks.BRASS_CASING.get()`.

## Creative tab

JEI lists only what is in a creative tab, so an item that is in no tab cannot be found in JEI. Add every item once, inside the
Create-tab branch of `addCreative()` (`CreateEvenMoreRecipes.java`), with `out.accept(X)` or `Holder.tabItems().forEach(out)`:

```java
if (event.getTabKey() == AllCreativeModeTabs.BASE_CREATIVE_TAB.getKey()) {
    Consumer<Object> out = entry -> acceptOnce(event, entry);
    out.accept(MY_BLOCK_ITEM);          // never event.accept( here
    MyHolder.tabItems().forEach(out);   // or a holder's own list
}
```

Rules (a mistake here cost 1.0.50 most of its JEI entries): never list an item twice, because NeoForge throws on a duplicate; `out` skips
and records it, but fix the listing. A subclass of a Create `BlockItem` whose constructor fixes the block (`BeltConnectorItem`:
`super(AllBlocks.BELT.get(), ..)`) must override `registerBlocks(Map<Block, Item>, Item)` with an empty body, or it replaces Create's
own item for Create's block (see `TierBeltConnectorItem`). `check_tabs.py` (in `check_all.py`) and the smoke test
`everyItemIsInACreativeTab` (`check_boot.py`) catch both and any item in no tab. Hide an item on purpose in
`SmokeGameTests.HIDDEN_FROM_TABS`.

---

# Step 9: Hitbox (Custom Shapes Only)

A full cube gets a full-block hitbox automatically. For anything else, make a block
class and return a shape from `getShape`.

## How shapes work
- `Block.box(fromX, fromY, fromZ, toX, toY, toZ)` is one box, in **pixels inside the
  block** (0–16). The numbers are **the same as Blockbench's `from` and `to`**. Copy
  them straight from the model JSON.
- `0, 0, 0` is the bottom north-west corner, `16, 16, 16` the top south-east corner.
  A full block is `Block.box(0, 0, 0, 16, 16, 16)` (or `Shapes.block()`).
- `Shapes.or(a, b, c, ...)` glues boxes together into one shape.
- Think of it like `/fill` with two corners, except it doesn't place anything. It only
  describes an invisible region.

## Example: base + four corner lights

```java
package com.more_recipes.even_more_recipes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ColorfulBlock extends Block {
    private static final VoxelShape BASE    = Block.box(0, 0, 0, 16, 11, 16);
    private static final VoxelShape LIGHT_1 = Block.box(0, 11, 0, 4, 15, 4);
    private static final VoxelShape LIGHT_2 = Block.box(12, 11, 0, 16, 15, 4);
    private static final VoxelShape LIGHT_3 = Block.box(12, 11, 12, 16, 15, 16);
    private static final VoxelShape LIGHT_4 = Block.box(0, 11, 12, 4, 15, 16);

    private static final VoxelShape SHAPE = Shapes.or(BASE, LIGHT_1, LIGHT_2, LIGHT_3, LIGHT_4);

    public ColorfulBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
```

## Notes
- `getShape` controls the black outline, where clicks land, **and** collision.
- To walk through parts but still see their outline, also override `getCollisionShape`
  and return a smaller shape (e.g. only `BASE`).
- The whole thing is still **one block**: looking at any part highlights and breaks all of it.
- Keep it to a few boxes. You don't need every tiny detail.
- You can go slightly outside 0–16 (e.g. `-2` or `18`) for parts that stick out, but
  not much further.
- Blocks that face different directions need a rotated shape for each direction.

---

# Step 10: Test

Run the **Client** launch config (or `./gradlew runClient`) and look in the creative tab.

| What you see | Cause | Fix |
| :--- | :--- | :--- |
| Magenta/black block | Texture path wrong in the model | Texture needs `createevenmorerecipes:block/...` |
| Magenta/black **full cube**, ignores your model | Blockstate missing or misnamed | Check `blockstates/<name>.json` |
| Item is a flat magenta square | Item model missing | Add `models/item/<name>.json` |
| Item looks flat / 2D in inventory | Model has no parent | Add `"parent": "block/block"` |
| Name shows as `block.createevenmorerecipes.colorful_block` | Lang entry missing | Add it to `en_us.json` |
| Breaks but drops nothing | Loot table missing or in wrong folder | Must be `loot_table/blocks/` (plural) |
| Drops nothing even with a loot table | `requiresCorrectToolForDrops()` but no tool tag | Add to `mineable/pickaxe.json` |
| Can see through the world next to the block | Missing `.noOcclusion()` | Add it to the block properties |
| Clear parts are black when placed (fine in inventory) | No render type | Add `"render_type"` to the model (Step 2) |
| See-through block still makes it darker underneath | Plain `Block` dims light | Use `TransparentBlock` or `propagatesSkylightDown` (Step 2) |
| Grid lines between see-through blocks placed side by side | Plain `Block` draws touching faces | Use `TransparentBlock` (Step 2) |
| Outline/hitbox is a full cube | No `getShape` override | Add a block class (Step 9) |
| Game won't start / JSON error in log | Typo in a JSON file | Look for a missing comma or bracket |

> **Tip:** You don't always need to restart the game:
> - **F3 + T** reloads `assets/` (textures, models, blockstates, lang).
> - **`/reload`** reloads `data/` (loot tables, tags, recipes).
> - Java changes always need a restart.
>
> Either reload only picks up changes after Gradle copies them over. If an edit doesn't
> show up, restart.

---

# Extra: Connected Textures (Like Create's Casings)

Makes touching blocks of the same type merge into one big panel, with no borders between
them. Minecraft can't do this on its own. Create swaps in a special model that checks the
neighbouring blocks and picks the right tile from a texture sheet for each face.

Uses `my_casing` as the example (not set up in this mod).

> This uses Create's internal code, which has no documentation for addons. A future
> Create update could change these classes. If the build breaks after updating Create,
> look here first.

## 1. Textures

Two textures, here in a subfolder `textures/block/my_casing/`:

| File | Size | What it is |
| :--- | :--- | :--- |
| `my_casing.png` | 16×16 | Normal casing with full borders. Used for the item and as a fallback |
| `my_casing_connected.png` | 128×128 | Sheet of **8×8 tiles** (each 16×16). Each tile is the casing with different edges removed |

**Easiest way to make the sheet:** copy Create's `andesite_casing_connected.png` (Create jar →
`assets/create/textures/block/`) and paint over each tile in Piskel, keeping the layout.
With 32×32 tiles the sheet is 256×256.

## 2. Normal block files

Same as Steps 3–7, with a plain `cube_all` model using the **normal** texture. Nothing
special goes in the JSON:

```json
{
  "parent": "minecraft:block/cube_all",
  "textures": { "all": "createevenmorerecipes:block/my_casing/my_casing" }
}
```

Create's casings are in both `mineable/axe.json` and `mineable/pickaxe.json`.

## 3. Register the block

In `CreateEvenMoreRecipes.java`. Using Create's `CasingBlock` class lets you pick it up by
sneak-right-clicking with a wrench, like Create's casings
(import `com.simibubi.create.content.decoration.encasing.CasingBlock`):

```java
public static final DeferredBlock<CasingBlock> MY_CASING = BLOCKS.registerBlock(
        "my_casing",
        CasingBlock::new,
        BlockBehaviour.Properties.of()
                .mapColor(MapColor.PODZOL)
                .strength(1.5f, 6.0f)     // same as Create's casings
                .sound(SoundType.WOOD));  // Create's casings use wood sounds

public static final DeferredItem<BlockItem> MY_CASING_ITEM = ITEMS.registerSimpleBlockItem(MY_CASING);
```

It's a solid full cube, so no `.noOcclusion()` and no render type.

## 4. Hook up the connected textures (client only)

In `CreateEvenMoreRecipesClient.java`. This goes in the client class because textures and
models only exist on the player's game, not on a server.

```java
import com.simibubi.create.CreateClient;
import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTModel;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import com.simibubi.create.foundation.block.connected.SimpleCTBehaviour;
import net.minecraft.resources.ResourceLocation;

public class CreateEvenMoreRecipesClient {
    // Links the normal texture to its connected sheet.
    public static final CTSpriteShiftEntry MY_CASING_CT = CTSpriteShifter.getCT(
            AllCTTypes.OMNIDIRECTIONAL,
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/my_casing/my_casing"),
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/my_casing/my_casing_connected"));

    public CreateEvenMoreRecipesClient(ModContainer container) {
        // ... existing code ...
        registerConnectedTextures("my_casing", MY_CASING_CT);
    }

    private static void registerConnectedTextures(String blockName, CTSpriteShiftEntry ct) {
        CreateClient.MODEL_SWAPPER.getCustomBlockModels().register(
                ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, blockName),
                model -> new CTModel(model, new SimpleCTBehaviour(ct)));
    }
}
```

- **Use `SimpleCTBehaviour`, not `EncasedCTBehaviour`.** `SimpleCTBehaviour` connects to
  any neighbour that is the same block. `EncasedCTBehaviour` (what Create's casings use)
  only connects blocks that are *also* registered in Create's casing-connectivity list.
  Without that extra step, nothing connects.
- The texture paths are the same as in the model JSON, including any subfolder, without `.png`.
- The block name in `registerConnectedTextures` must match the registry name exactly.

### Adding another connected block

1. Make its two textures and normal block files (steps 1–3).
2. Add another entry next to `MY_CASING_CT`:
   ```java
   public static final CTSpriteShiftEntry OTHER_CASING_CT = CTSpriteShifter.getCT(
           AllCTTypes.OMNIDIRECTIONAL,
           ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/other_casing/other_casing"),
           ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/other_casing/other_casing_connected"));
   ```
3. Add one line in the constructor:
   ```java
   registerConnectedTextures("other_casing", OTHER_CASING_CT);
   ```

## Connection types

Each type needs its own sheet layout. Copy a Create texture that uses the same type to get it.

| Type | Sheet (16px tiles) | Connects | Used for |
| :--- | :--- | :--- | :--- |
| `AllCTTypes.OMNIDIRECTIONAL` | 8×8 tiles (128×128) | Every direction | Casings, framed glass |
| `AllCTTypes.RECTANGLE` | 4×4 tiles (64×64) | Every direction, simpler shapes | Windows |
| `AllCTTypes.HORIZONTAL` | 2×2 tiles (32×32) | Side to side only | Blocks that only join in a row |
| `AllCTTypes.VERTICAL` | 2×2 tiles (32×32) | Up and down only | Vertical framed glass |

## Notes

- Only blocks of the **same type** connect. Two `my_casing` blocks merge, but not with
  Create's andesite casing.
- The inventory icon uses the normal 16×16 texture. Connections only show on placed blocks.
- Create's own casings also connect to encased shafts and cogs. That's extra work
  (Create's `casingConnectivity`) and is not covered here.

## Troubleshooting

| What you see | Cause | Fix |
| :--- | :--- | :--- |
| Each block keeps its full border | Wrong behaviour class, or connected model not applied | Use `SimpleCTBehaviour` (not `EncasedCTBehaviour`); block name in `registerConnectedTextures` must match the registry name |
| Some edges or corners look wrong | A tile is in the wrong place on the sheet | Compare its position with Create's `andesite_casing_connected.png` |
| Magenta/black block | Texture path doesn't match the file | Check paths include the subfolder and match the filenames |
| Build fails after updating Create | Create changed its internal classes | Look at how Create registers its casings in the new version (`AllSpriteShifts`, `BuilderTransformers.casing`) |
