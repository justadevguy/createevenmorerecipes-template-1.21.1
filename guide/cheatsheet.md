# Cheat sheet: add content yourself, without Claude

For your Mac. One line in a table, run its generator, test. No Java.

**Build chats edit the same table files.** Pull right before you start, keep your change on your own branch, and keep it short.

## 1. Get up to date

```bash
cd /Users/knaik/Code/Minecraft/createevenmorerecipes-template-1.21.1
git switch main
git pull fork main          # fork = your repo. origin is the old one: never pull it
git switch -c my-decor      # your own branch
python3 -c "import PIL; print(PIL.__version__)"   # want 11.3.0, else: python3 -m pip install pillow==11.3.0
```

The generators read vanilla and Create textures from Gradle's cache, so run `./gradlew build` once first if this is a new machine.

## 2. Worked example: a brown tile block with slab, stairs and wall

Open `tools/decor/gen_decor.py`. Add this line just above the `]` that closes `BLOCKS`:

```python
    ("cocoa_tile", "set", "minecraft:andesite", "minecraft:block/stone@#7a5c48", "Cocoa Tile"),
```

The fields are: id, shape, stonecutter input, texture (`@#rrggbb` recolours it), name. The file's top comment lists every shape.

### A family: `"partial"` or `"full"`

The second field picks how much you get.

`"partial"` (the same as `"set"` above): the block, slab, stairs and wall. Texture: any block texture.

`"full"`: 19 blocks, like Create's Scorchia. The id and name are the material, and the texture is a Create stone type with an optional colour:

```python
    ("cocoa", "full", "minecraft:andesite", "scorchia@#7a5c48", "Cocoa"),
```

- One block each: Cocoa, Layered Cocoa, Cocoa Pillar.
- Block, slab, stairs and wall each: Polished Cut Cocoa, Cut Cocoa, Cut Cocoa Bricks, Small Cocoa Bricks.
- Stone types (the pattern of the stone): `asurine crimsite limestone ochrum scorchia scoria veridium andesite calcite deepslate diorite dripstone granite tuff`. Leave off `@#...` to keep the stone's own colour. Just `"#7a5c48"` means scorchia.
- As with Create's, the plain block has no slab, stairs or wall.
- Stonecutter: andesite makes Cocoa, Cocoa makes the other blocks, and each of those makes its slab, stairs and wall.
- Changing a line from `"partial"` to `"full"` removes the plain block's slab, stairs and wall, also from worlds where you placed them.

## 3. Generate, check, test

```bash
python3 tools/decor/gen_decor.py                     # writes models, recipes, loot, tags, name, registration
python3 tools/build_quiet.py build                   # prints OK or the errors
python3 tools/check_all.py --fast --changed --no-warn
./gradlew runClient                                  # the game, with your change
```

In a creative world, search the inventory for "Cocoa", or put andesite in a stonecutter.

## 4. Undo (before you commit)

Delete your line and run the generator again. It removes everything it wrote, and `git status` shows no changes under `src/` or `tools/`.

If something is badly broken: `git stash push -u -- src tools` puts all changes there aside (`git stash pop` brings them back).

## 5. Keep it: commit, push, publish

```bash
git add src tools
git commit -m "Add cocoa tile"
git push -u fork my-decor
```

1. Open <https://github.com/krishnaik2031/createevenmorerecipes-template-1.21.1/compare/krishnaik2031:main...krishnaik2031:my-decor?expand=1>. Check that **base repository** says `krishnaik2031`, not `justadevguy` (your repo is a fork of theirs). On a different branch, change `my-decor` at the end of the link.
2. **Create pull request**. Wait several minutes for the green checks, then **Merge pull request** and **Confirm merge**. No Merge button means it is in the wrong repo: **Close pull request** and use the link above.
3. Back on your Mac: `git switch main`, then `git pull fork main`.

**A red check:** don't merge. Screenshot it for Claude.

**A conflict:** don't resolve it on GitHub, and don't fix generated files by hand. Copy your table line(s), then:

```bash
git switch main
git pull fork main
git switch -c my-decor-2     # a new name, the old branch still exists
# paste your line(s) back into the table file
python3 tools/decor/gen_decor.py
python3 tools/build_quiet.py build
git add src tools
git commit -m "Add cocoa tile"
git push -u fork my-decor-2
```

Open a new pull request with `my-decor-2` in the link, and close the old one. For another table, run its generator instead.

Done with a branch: `git switch main`, then `git branch -D my-decor`.

## Other things you can add this way

The comment at the top of each table file explains its fields. Copy an existing entry and change it.

| Want | Edit | Then run |
|---|---|---|
| Recipe | `tools/tables/recipes_table.py` | `python3 tools/tables/gen_recipes.py` |
| Plain item or part | `tools/tables/items_table.py` | `python3 tools/tables/gen_items.py` |
| Food | `tools/culinary/foods_table.py` and its icon in `food_art_table.py` | `python3 tools/culinary/gen_foods.py`, then `gen_food_art.py` |
| Weapon or tool set | `tools/tables/weapons_table.py` | `python3 tools/tables/gen_weapons.py` |
| Mob | `tools/tables/enemies_table.py` | `python3 tools/tables/gen_enemies.py` |
| Wave fight or siege | `tools/tables/events_table.py` | `python3 tools/tables/gen_events.py` |

After any of them, do step 3 from `build_quiet.py` on. Machines, fluids, metals, crops, structures and more have tables too: see the lists in `CLAUDE.md`.

## What still needs Java (ask Claude)

- A block or machine that behaves in a new way, its own screen or renderer.
- New kinds of mob movement, or a new action beyond those in `tools/tables/acts.py`.
- A puzzle lock that compares block states.
- Any change to how Create or TaCZ themselves work (mixins).
