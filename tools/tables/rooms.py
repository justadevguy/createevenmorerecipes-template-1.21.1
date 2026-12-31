"""
Ready-made rooms for the layouts of structures_table.py: the Builder has these besides put / fill / walls.

A room is a closed box: a floor two thick (y, y+1), walls, a ceiling on its top layer, air between; you stand at y+2, the height
of a vanilla trial hallway. theme: a key of THEMES, or a dict like one.

  r = b.room(x, z, w, d, h=7, theme="stone", y=0, doors="", roof=True)   doors: sides "n" "s" "e" "w", each 3 x 3, mid-wall
                                                                          (deck=N: doors, spawners and chests N blocks above the floor, over water or a pit)
  b.corridor(x, z, length, along="x" | "z", theme=..., y=0, h=7)          5 wide, open at both ends: joins two doors
  b.arena(cx, cz, radius, theme=..., y=0, h=6)                            a round open pit: floor, rim wall, clear air
  b.tower(x, z, size, height, theme=..., y=0)                             hollow, a ladder to a railed top
  b.yard(x, z, w, d, ground="coarse_dirt|coarse_dirt|gravel|dirt_path", y=0, air=8)             open ground with the air above it cleared

A room has x1 x2 z1 z2 (the walls), y (floor), h, cx, cz, feet (= y+2) and, each returning the room so that they chain:
  .spawner(loadout, dx=0, dz=0)   off the middle
  .vault(table, side="s")         against the middle of a wall, facing in (not a wall with a door)
  .chest(table, corner="nw")  .barrel(table, corner="ne")       corners: "nw" "ne" "sw" "se"
  .pillars(inset=2)  .lights()  .traps(kind, count=2)           traps: ruin traps in the floor
  .furnish(kind)                  "barracks", "armory", "storage", "library", "forge" or "cell"
  .at(dx, dz, block)  .scatter(block, count, sunk=False)  .path("n", "s", block, width)  .channel(block, along, offset, width)
  .pool(block, radius)  .row(block, side, every)  .ring(block, radius, every)
  .draw(legend, layer, ...)       the inside drawn as text (b.draw / textmap: a whole layout as text)
  .contents(spawners=[...], vault=..., chest=..., barrel=..., traps=..., furnish=..., pillars=..., scatter=[...],
            triggers=[...])       the whole inside in one call (see its docstring)
  b.wall_run(a, b, height) b.fort(x, z, w, d, height, tower, gate="s") b.tent(x, z, w, d) b.hull(x, z, length, beam, keep=0.9)
  b.bridge(x, z, length, along) b.stairway(x, z, height, facing) b.moat(x, z, w, d) b.decay(a, b, keep=0.85, rubble=None)
"""
import re

THEMES = {
    "stone": {"floor": "cobblestone|mossy_cobblestone|andesite", "wall": "stone_bricks|stone_bricks|mossy_stone_bricks|cracked_stone_bricks",
              "trim": "chiseled_stone_bricks", "roof": "stone_bricks|cobblestone", "pillar": "polished_andesite",
              "light": "lantern[hanging=true]"},
    "deepslate": {"floor": "cobbled_deepslate|tuff", "wall": "deepslate_bricks|deepslate_bricks|cracked_deepslate_bricks",
                  "trim": "chiseled_deepslate", "roof": "deepslate_tiles", "pillar": "polished_deepslate",
                  "light": "soul_lantern[hanging=true]"},
    "mud": {"floor": "packed_mud|gravel", "wall": "mud_bricks|mud_bricks|packed_mud", "trim": "stripped_spruce_log[axis=y]",
            "roof": "spruce_planks", "pillar": "stripped_spruce_log[axis=y]", "light": "lantern[hanging=true]"},
    "blackstone": {"floor": "blackstone|gravel", "wall": "polished_blackstone_bricks|polished_blackstone_bricks|cracked_polished_blackstone_bricks",
                   "trim": "chiseled_polished_blackstone", "roof": "polished_blackstone", "pillar": "polished_basalt[axis=y]",
                   "light": "soul_lantern[hanging=true]"},
    "trial": {"floor": "tuff_bricks", "wall": "tuff_bricks", "trim": "chiseled_tuff_bricks", "roof": "polished_tuff",
              "pillar": "waxed_copper_block", "light": "waxed_copper_bulb[lit=true,powered=false]",
              "surface": "waxed_oxidized_cut_copper"},
    "frost": {"floor": "tuff_bricks|tuff_bricks|packed_ice", "surface": "packed_ice",
              "wall": "tuff_bricks|tuff_bricks|polished_tuff|createevenmorerecipes:frost_quartz_bricks|createevenmorerecipes:hoar_tile",
              "trim": "createevenmorerecipes:frost_quartz_block", "roof": "polished_tuff|tuff_bricks",
              "pillar": "createevenmorerecipes:frost_quartz_pillar", "light": "soul_lantern[hanging=true]"},
    "drowned": {"floor": "prismarine_bricks|tuff_bricks|createevenmorerecipes:brine_bricks", "surface": "createevenmorerecipes:brine_bricks",
                "wall": "prismarine_bricks|createevenmorerecipes:brine_bricks|dark_prismarine|waxed_weathered_cut_copper|tuff_bricks|createevenmorerecipes:riveted_prismarine",
                "trim": "waxed_oxidized_cut_copper", "roof": "dark_prismarine|tuff_bricks",
                "pillar": "waxed_weathered_copper", "light": "createevenmorerecipes:porthole_lamp"},
    "ember": {"floor": "blackstone|polished_blackstone_bricks|basalt[axis=y]", "surface": "polished_blackstone_bricks",
              "wall": "polished_blackstone_bricks|polished_blackstone_bricks|cracked_polished_blackstone_bricks|createevenmorerecipes:ember_brick|createevenmorerecipes:foundry_plating",
              "trim": "chiseled_polished_blackstone", "roof": "deepslate_tiles|blackstone",
              "pillar": "polished_basalt[axis=y]", "light": "createevenmorerecipes:furnace_lamp"},
}
OPPOSITE = {"n": "south", "s": "north", "e": "west", "w": "east"}
_FLIP = {"x": {"east": "west", "west": "east", "left": "right", "right": "left"},
         "z": {"north": "south", "south": "north", "left": "right", "right": "left"}}


def _flipped(thing, axis):
    """A legend value as its mirror image: facings and door hinges turn over."""
    swap = _FLIP[axis]
    if isinstance(thing, str):
        return re.sub(r"(facing|hinge|shape)=([a-z_]+)", lambda m: "%s=%s" % (m[1], "_".join(swap.get(w, w) for w in m[2].split("_"))), thing)
    return tuple(swap.get(v, v) if isinstance(v, str) else v for v in thing)


def _mirror(layers, legend, axis):
    """Layers and legend with the mirror image appended: the last column / row of what is drawn is the middle and is not doubled."""
    legend = dict(legend)
    other = {}
    for ch, thing in list(legend.items()):
        twin = _flipped(thing, axis)
        if twin != thing:
            other[ch] = chr(0x100 + len(other))
            legend[other[ch]] = twin
    out = []
    for rows in layers:
        if axis == "x":
            out.append([row + "".join(other.get(c, c) for c in row[-2::-1]) for row in rows])
        else:
            out.append(rows + ["".join(other.get(c, c) for c in row) for row in rows[-2::-1]])
    return out, legend


def textmap(legend, *layers, at=(0, 0, 0), mirror=""):
    """A whole layout as text, for "layout" in structures_table.py: textmap(LEGEND, layer0, (layer1, 3), layer2). See b.draw."""
    return lambda b: b.draw(legend, *layers, at=at, mirror=mirror)


def theme_of(theme):
    return THEMES[theme] if isinstance(theme, str) else theme


class Room:
    def __init__(self, b, x, z, w, d, h, theme, y, deck=0):
        self.b, self.t, self.y, self.h = b, theme, y, h
        self.x1, self.x2, self.z1, self.z2 = x, x + w - 1, z, z + d - 1
        self.cx, self.cz, self.feet = x + w // 2, z + d // 2, y + 2 + deck

    def draw(self, legend, *layers, dy=0, mirror=""):
        """The room's inside as text (RoomKit.draw): from the north-west floor spot, the first layer where you stand."""
        self.b.draw(legend, *layers, at=(self.x1 + 1, self.feet + dy, self.z1 + 1), mirror=mirror)
        return self

    def door(self, side):
        for off in (-1, 0, 1):
            for y in range(self.feet, self.feet + 3):
                x, z = {"n": (self.cx + off, self.z1), "s": (self.cx + off, self.z2),
                        "w": (self.x1, self.cz + off), "e": (self.x2, self.cz + off)}[side]
                self.b.put(x, y, z, "air")
        return self

    def corner(self, corner):
        return (self.x1 + 1 if corner[1] == "w" else self.x2 - 1), (self.z1 + 1 if corner[0] == "n" else self.z2 - 1)

    def spawner(self, loadout, dx=0, dz=0):
        self.b.spawner(self.cx + dx, self.feet, self.cz + dz, loadout)
        return self

    def vault(self, table, side="s"):
        x, z = {"n": (self.cx, self.z1 + 1), "s": (self.cx, self.z2 - 1),
                "w": (self.x1 + 1, self.cz), "e": (self.x2 - 1, self.cz)}[side]
        self.b.vault(x, self.feet, z, OPPOSITE[side], table)
        return self

    def chest(self, table, corner="nw"):
        x, z = self.corner(corner)
        self.b.chest(x, self.feet, z, "south" if corner[0] == "n" else "north", table)
        return self

    def barrel(self, table, corner="ne"):
        x, z = self.corner(corner)
        self.b.barrel(x, self.feet, z, table)
        return self

    # ---- hazards, paths and rows: (dx, dz) are off the middle, "on the floor" is where you stand ----

    def at(self, dx, dz, block, dy=0):
        self.b.put(self.cx + dx, self.feet + dy, self.cz + dz, block)
        return self

    def mid(self, side, inset=1):
        """The spot `inset` blocks in from the middle of a side."""
        return {"n": (self.cx, self.z1 + inset), "s": (self.cx, self.z2 - inset),
                "w": (self.x1 + inset, self.cz), "e": (self.x2 - inset, self.cz)}[side]

    def spots(self, inset=1, keep_middle=1):
        """Floor spots in a fixed random order, off the walls, the middle and the doorways."""
        found = [(x, z) for x in range(self.x1 + inset, self.x2 - inset + 1) for z in range(self.z1 + inset, self.z2 - inset + 1)
                 if max(abs(x - self.cx), abs(z - self.cz)) > keep_middle and abs(x - self.cx) > 1 and abs(z - self.cz) > 1]
        return sorted(found, key=lambda s: self.b.chance(s[0], self.y + 7, s[1]))

    def scatter(self, block, count, sunk=False, inset=1):
        """`count` of a block strewn over the floor (sunk: set into it, for ice, magma, water)."""
        for x, z in self.spots(inset)[:count]:
            self.b.put(x, self.y + 1 if sunk else self.feet, z, block)
        return self

    def path(self, a, b, block, width=1):
        """A strip in the floor from door to door (or wall to wall) by way of the middle."""
        for side in (a, b):
            x, z = self.mid(side)
            for off in range(-(width // 2), width - width // 2):
                for px in range(min(x, self.cx), max(x, self.cx) + 1):
                    for pz in range(min(z, self.cz), max(z, self.cz) + 1):
                        self.b.put(px + (off if side in "ns" else 0), self.y + 1, pz + (off if side in "we" else 0), block)
        return self

    def channel(self, block="water", along="x", offset=0, width=1):
        """A trench in the floor, wall to wall."""
        for i in range(width):
            if along == "x":
                self.b.fill((self.x1 + 1, self.y + 1, self.cz + offset + i), (self.x2 - 1, self.y + 1, self.cz + offset + i), block)
            else:
                self.b.fill((self.cx + offset + i, self.y + 1, self.z1 + 1), (self.cx + offset + i, self.y + 1, self.z2 - 1), block)
        return self

    def pool(self, block, radius=2, dx=0, dz=0):
        """A round patch set into the floor."""
        for x in range(self.cx + dx - radius, self.cx + dx + radius + 1):
            for z in range(self.cz + dz - radius, self.cz + dz + radius + 1):
                if (x - self.cx - dx) ** 2 + (z - self.cz - dz) ** 2 <= radius * radius + 1 and self.x1 < x < self.x2 \
                        and self.z1 < z < self.z2:
                    self.b.put(x, self.y + 1, z, block)
        return self

    def row(self, block, side, every=2, inset=1, dy=0):
        """Blocks along a wall, skipping the doorway."""
        ns = side in "ns"
        line = self.mid(side, inset)[1 if ns else 0]
        for i in range((self.x1 if ns else self.z1) + 2, (self.x2 if ns else self.z2) - 1, every):
            if abs(i - (self.cx if ns else self.cz)) > 1:
                self.b.put(*((i, self.feet + dy, line) if ns else (line, self.feet + dy, i)), block)
        return self

    def ring(self, block, radius, every=1, dy=0):
        """A circle round the middle (dy=-1: set into the floor)."""
        for x in range(self.cx - radius, self.cx + radius + 1):
            for z in range(self.cz - radius, self.cz + radius + 1):
                if abs(((x - self.cx) ** 2 + (z - self.cz) ** 2) ** 0.5 - radius) < 0.5 and (x + z) % every == 0:
                    self.b.put(x, self.feet + dy, z, block)
        return self

    def contents(self, spawners=(), vault=None, chest=None, barrel=None, traps=None, furnish=None, pillars=False, lights=True,
                 scatter=(), triggers=()):
        """A room's whole inside in one call. spawners: loadouts or (loadout, dx, dz); vault: table or (table, side);
        chest / barrel: table or (table, corner); traps: (kind, count); scatter: [(block, count)];
        triggers: [(id, dx, dz) or (id, dx, dz, order)] blocks of triggers_table.py."""
        pick = lambda v, default: v if isinstance(v, tuple) else (v, default)
        if pillars:
            self.pillars()
        if lights:
            self.lights()
        if furnish:
            self.furnish(furnish)
        for entry in spawners:
            self.spawner(*(entry if isinstance(entry, tuple) else (entry,)))
        if vault:
            self.vault(*pick(vault, "s"))
        if chest:
            self.chest(*pick(chest, "nw"))
        if barrel:
            self.barrel(*pick(barrel, "ne"))
        if traps:
            self.traps(*traps)
        for block, count in scatter:
            self.scatter(block, count)
        for name, dx, dz, *order in triggers:
            self.b.trigger(self.cx + dx, self.feet, self.cz + dz, name, *order)
        return self

    def pillars(self, inset=2):
        for x in (self.x1 + inset, self.x2 - inset):
            for z in (self.z1 + inset, self.z2 - inset):
                self.b.column(x, z, self.feet, self.y + self.h - 2, self.t["pillar"])
        return self

    def lights(self):
        top = self.y + self.h - 1
        for x in (self.x1 + 2, self.x2 - 2):
            for z in (self.z1 + 2, self.z2 - 2):
                if self.t["light"].startswith(("lantern", "soul_lantern")):
                    self.b.put(x, top - 1, z, self.t["light"])
                else:
                    self.b.put(x, top, z, self.t["light"])
        return self

    def traps(self, kind, count=2):
        spots = [(dx, dz) for dx in range(self.x1 + 2, self.x2 - 1) for dz in range(self.z1 + 2, self.z2 - 1)
                 if (dx, dz) != (self.cx, self.cz)]
        spots.sort(key=lambda s: self.b.chance(s[0], self.y, s[1]))
        for x, z in spots[:count]:
            self.b.trap(x, self.y + 1, z, kind)
        return self

    def furnish(self, kind):
        b, y = self.b, self.feet
        north, south = self.z1 + 1, self.z2 - 1
        xs = [x for x in range(self.x1 + 2, self.x2 - 1) if abs(x - self.cx) > 1]
        if kind == "barracks":
            for x in xs[::2]:
                b.put(x, y, north, "brown_wool")
                b.put(x, y, north + 1, "white_wool|brown_wool")
        elif kind == "armory":
            for i, x in enumerate(xs):
                b.put(x, y, north, "anvil[facing=east]|grindstone[face=floor,facing=south]|smithing_table|air" if i % 2 else
                      "createevenmorerecipes:war_crate")
        elif kind == "storage":
            for x in xs:
                for z in (north, north + 1):
                    b.put(x, y, z, "createevenmorerecipes:war_crate|createevenmorerecipes:sandbags|air")
        elif kind == "library":
            for x in xs:
                b.column(x, north, y, y + 2, "bookshelf|bookshelf|cobweb")
            b.put(self.cx, y, south, "lectern[facing=north]")
        elif kind == "forge":
            for x in xs[:3]:
                b.put(x, y, north, "blast_furnace[facing=south,lit=false]|smithing_table|cauldron")
            b.put(self.x2 - 2, y - 1, self.cz, "magma_block")
        elif kind == "cell":
            for x in range(self.x1 + 1, self.x2):
                b.column(x, self.z1 + 3, y, y + 2, "iron_bars[east=true,west=true]|iron_bars[east=true,west=true]|air")
        else:
            raise SystemExit("no furnishing %r" % kind)
        return self


class RoomKit:
    """Mixed into the Builder of gen_structures.py."""

    def draw(self, legend, *layers, at=(0, 0, 0), mirror=""):
        """Blocks drawn as text. A layer is a picture of one height, bottom first: its lines run north to south (z), the
        characters west to east (x). `(layer, n)` repeats it n high. Indentation and blank lines around it are dropped, so a
        line cannot begin or end with a space: " " inside a line, or a character missing from a short line, leaves the cell alone.
          legend  {char: what}; "." is air unless given. what: a block ("oak_log[axis=y]", "a|b" mixes), or a Builder call
                  as a tuple without the position: ("chest", "south", table), ("barrel", table), ("vault", "north", table),
                  ("spawner", loadout), ("trigger", id), ("trap", kind), ("drum", arena), ("bell", mobs), ("mortar",), ("dump",)
          at      (x, y, z) of the first character of the first layer
          mirror  "x", "z" or "xz": draw the west and/or north half up to and with the middle line; facings turn over"""
        sheets = []
        for layer in layers:
            text, high = layer if isinstance(layer, tuple) else (layer, 1)
            rows = [row.strip() for row in text.strip().splitlines()]
            sheets += [rows] * high
        legend = {".": "air", **legend}
        for axis in mirror:
            sheets, legend = _mirror(sheets, legend, axis)
        x0, y0, z0 = at
        for dy, rows in enumerate(sheets):
            for dz, row in enumerate(rows):
                for dx, ch in enumerate(row):
                    if ch == " ":
                        continue
                    if ch not in legend:
                        raise SystemExit("textmap: %r is not in the legend (layer %d, line %d)" % (ch, dy, dz))
                    what = legend[ch]
                    if isinstance(what, str):
                        self.put(x0 + dx, y0 + dy, z0 + dz, what)
                    else:
                        getattr(self, what[0])(x0 + dx, y0 + dy, z0 + dz, *what[1:])
        return self

    def room(self, x, z, w, d, h=7, theme="stone", y=0, doors="", roof=True, deck=0):
        t = theme_of(theme)
        r = Room(self, x, z, w, d, h, t, y, deck)
        self.fill((x, y, z), (r.x2, y, r.z2), t["floor"])
        self.fill((x, y + 1, z), (r.x2, y + 1, r.z2), t.get("surface", t["floor"]))
        self.fill((x, y + 2, z), (r.x2, y + h - 1, r.z2), "air")
        self.walls((x, y + 1, z), (r.x2, y + h - 1, r.z2), t["wall"])
        self.walls((x, y + h - 2, z), (r.x2, y + h - 2, r.z2), t["trim"])
        for cx in (x, r.x2):
            for cz in (z, r.z2):
                self.column(cx, cz, y + 1, y + h - 1, t["pillar"])
        if roof:
            self.fill((x, y + h - 1, z), (r.x2, y + h - 1, r.z2), t["roof"])
        for side in doors:
            r.door(side)
        return r

    def yard(self, x, z, w, d, ground="coarse_dirt|gravel", y=0, air=8):
        self.fill((x, y, z), (x + w - 1, y, z + d - 1), ground)
        self.fill((x, y + 1, z), (x + w - 1, y + 1, z + d - 1), ground)
        self.fill((x, y + 2, z), (x + w - 1, y + 1 + air, z + d - 1), "air")

    def corridor(self, x, z, length, along="x", theme="stone", y=0, h=7):
        t = theme_of(theme)
        for i in range(length):
            for j in range(5):
                px, pz = (x + i, z + j) if along == "x" else (x + j, z + i)
                self.put(px, y, pz, t["floor"])
                self.put(px, y + 1, pz, t.get("surface", t["floor"]))
                for py in range(y + 2, y + h):
                    self.put(px, py, pz, t["wall"] if j in (0, 4) else "air" if py < y + 5 else t["roof"])
            if i % 5 == 2:
                px, pz = (x + i, z + 2) if along == "x" else (x + 2, z + i)
                self.put(px, y + 5, pz, t["light"])

    def arena(self, cx, cz, radius, theme="stone", y=0, h=6):
        t = theme_of(theme)
        for x in range(cx - radius, cx + radius + 1):
            for z in range(cz - radius, cz + radius + 1):
                d = ((x - cx) ** 2 + (z - cz) ** 2) ** 0.5
                if d > radius + 0.5:
                    continue
                self.put(x, y, z, t["floor"])
                self.put(x, y + 1, z, t.get("surface", t["floor"]))
                self.column(x, z, y + 2, y + h - 1, "air")
                if d > radius - 0.6:
                    self.column(x, z, y + 2, y + 3, t["wall"])
        for x, z in ((cx - radius, cz), (cx + radius, cz), (cx, cz - radius), (cx, cz + radius)):
            self.column(x, z, y + 2, y + h - 1, t["pillar"])

    def tower(self, x, z, size, height, theme="stone", y=0):
        t = theme_of(theme)
        x2, z2 = x + size - 1, z + size - 1
        self.fill((x, y, z), (x2, y + 1, z2), t["floor"])
        self.fill((x, y + 2, z), (x2, y + height, z2), "air")
        self.walls((x, y + 2, z), (x2, y + height - 1, z2), t["wall"])
        self.fill((x, y + height, z), (x2, y + height, z2), t["roof"])
        for px in range(x, x2 + 1):
            for pz in range(z, z2 + 1):
                if (px in (x, x2) or pz in (z, z2)) and (px + pz) % 2 == 0:
                    self.put(px, y + height + 1, pz, t["wall"])
        self.ladder(x + 1, z + 1, y + 2, y + height, "south")
        self.column(x + 1, z, y + 2, y + height - 1, t["pillar"])
        for y_ in range(y + 2, y + 5):
            self.put(x + size // 2, y_, z2, "air")

    # ---- open-air shapes: forts, tents, hulls, bridges, moats, decay. y is the ground; things stand at y + 2 ----

    def wall_run(self, a, b, height=4, theme="stone", y=0, crenels=True):
        """A wall one thick from (x, z) to (x, z), straight or slanted."""
        t = theme_of(theme)
        (x1, z1), (x2, z2) = a, b
        steps = max(abs(x2 - x1), abs(z2 - z1), 1)
        for i in range(steps + 1):
            x, z = round(x1 + (x2 - x1) * i / steps), round(z1 + (z2 - z1) * i / steps)
            self.column(x, z, y, y + 1, t["floor"])
            self.column(x, z, y + 2, y + 1 + height, t["wall"])
            if crenels and i % 2 == 0:
                self.put(x, y + 2 + height, z, t["wall"])

    def fort(self, x, z, w, d, height=4, tower=5, theme="stone", y=0, gate="s"):
        """Curtain walls with a tower on each corner and a 3 wide gate in the sides named."""
        x2, z2 = x + w - 1, z + d - 1
        sides = {"n": ((x, z), (x2, z)), "s": ((x, z2), (x2, z2)), "w": ((x, z), (x, z2)), "e": ((x2, z), (x2, z2))}
        for side, (a, b) in sides.items():
            self.wall_run(a, b, height, theme, y)
        for tx in (x, x2 - tower + 1):
            for tz in (z, z2 - tower + 1):
                self.tower(tx, tz, tower, height + 3, theme, y)
        for side in gate:
            (ax, az), (bx, bz) = sides[side]
            mx, mz = (ax + bx) // 2, (az + bz) // 2
            for off in (-1, 0, 1):
                px, pz = (mx + off, mz) if side in "ns" else (mx, mz + off)
                self.column(px, pz, y + 2, y + 4, "air")

    def tent(self, x, z, w=5, d=6, cloth="white_wool", pole="spruce_fence", along="z", y=0):
        """An A-frame: cloth sloping from both sides to a ridge, open at both ends, a pole under each end of the ridge."""
        half = (w - 1) // 2
        for i in range(d):
            for j in range(w):
                rise = min(j, w - 1 - j, half)
                px, pz = (x + j, z + i) if along == "z" else (x + i, z + j)
                self.put(px, y + 2 + rise, pz, cloth)
                for py in range(y + 2, y + 2 + rise):
                    self.put(px, py, pz, pole if j == half and i in (0, d - 1) else "air")

    def hull(self, x, z, length, beam=7, plank="spruce_planks", rib="stripped_spruce_log[axis=y]", height=4, keep=1.0, y=0):
        """A ship's hull along x, pointed at both ends, decked, a rib every 4th block; keep < 1 knocks planks out."""
        mid = z + beam // 2
        for i in range(length):
            taper = min(1.0, (min(i, length - 1 - i) + 1) / (beam * 0.75))
            half = max(1, round((beam // 2) * taper))
            for k in range(height):
                wide = max(1, half - max(0, height - 2 - k))
                for off in range(-wide, wide + 1):
                    px, py, pz = x + i, y + 2 + k, mid + off
                    edge = abs(off) == wide or k == 0
                    block = rib if edge and i % 4 == 0 else plank if edge or k == height - 1 else "air"
                    if block != plank or self.chance(px, py, pz) < keep:
                        self.put(px, py, pz, block)

    def bridge(self, x, z, length, along="x", width=3, deck="spruce_planks", rail="spruce_fence", y=0):
        for i in range(length):
            for j in range(width):
                px, pz = (x + i, z + j) if along == "x" else (x + j, z + i)
                self.put(px, y + 1, pz, deck)
                if rail and j in (0, width - 1):
                    self.put(px, y + 2, pz, rail)

    def stairway(self, x, z, height, facing="east", block="stone_brick_stairs", under="stone_bricks", width=2, y=0):
        """Steps climbing toward `facing` from the floor (y + 2 up), solid underneath, head room above."""
        dx, dz = {"east": (1, 0), "west": (-1, 0), "south": (0, 1), "north": (0, -1)}[facing]
        for i in range(height):
            for j in range(width):
                px, pz = x + dx * i + (j if dz else 0), z + dz * i + (j if dx else 0)
                self.put(px, y + 2 + i, pz, "%s[facing=%s]" % (block, facing))
                for py in range(y + 2, y + 2 + i):
                    self.put(px, py, pz, under)
                self.column(px, pz, y + 3 + i, y + 4 + i, "air")

    def moat(self, x, z, w, d, width=3, depth=2, block="water", y=0):
        """A ditch round the rectangle, its bed `depth` below the floor top."""
        for px in range(x - width, x + w + width):
            for pz in range(z - width, z + d + width):
                if not (x <= px < x + w and z <= pz < z + d):
                    self.column(px, pz, y + 2 - depth, y + 1, block)

    def decay(self, a, b, keep=0.85, rubble=None):
        """Knocks blocks out of a built box, a fixed random share of them; rubble goes where they were."""
        for x in range(a[0], b[0] + 1):
            for y in range(a[1], b[1] + 1):
                for z in range(a[2], b[2] + 1):
                    if (x, y, z) in self.cells and self.chance(x, y + 31, z) >= keep:
                        self.put(x, y, z, rubble or "air")

    def jigsaw(self, x, y, z, facing, name="empty", target="empty", pool="empty", final="air"):
        """facing: "north_up", "up_north", ... (the jigsaw's orientation). Names and pools without a colon are vanilla's."""
        full = lambda v: v if ":" in v else "minecraft:" + v
        self.put(x, y, z, "jigsaw[orientation=%s]" % facing, nbt={
            "id": "minecraft:jigsaw", "name": full(name), "target": full(target), "pool": full(pool),
            "final_state": full(final), "joint": "aligned"})

    def entrance(self, room):
        """The way in of a trial chamber room (TRIAL_ROOMS, pool "hallway"): on its north wall, z 0."""
        room.door("n")
        self.jigsaw(room.cx, room.feet + 1, room.z1, "north_up", name="in_connector")

    def way_on(self, room, side="s", pool="trial_chambers/hallway"):
        """A way out of a trial chamber room: the chamber (or, with a pool of ours, our own wing) goes on from there."""
        room.door(side)
        x, z = {"s": (room.cx, room.z2), "e": (room.x2, room.cz), "w": (room.x1, room.cz)}[side]
        self.jigsaw(x, room.feet + 1, z, OPPOSITE[{"s": "n", "e": "w", "w": "e"}[side]] + "_up", target="in_connector", pool=pool)
