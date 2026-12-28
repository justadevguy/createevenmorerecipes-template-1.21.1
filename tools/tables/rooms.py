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
"""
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
}
OPPOSITE = {"n": "south", "s": "north", "e": "west", "w": "east"}


def theme_of(theme):
    return THEMES[theme] if isinstance(theme, str) else theme


class Room:
    def __init__(self, b, x, z, w, d, h, theme, y, deck=0):
        self.b, self.t, self.y, self.h = b, theme, y, h
        self.x1, self.x2, self.z1, self.z2 = x, x + w - 1, z, z + d - 1
        self.cx, self.cz, self.feet = x + w // 2, z + d // 2, y + 2 + deck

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
