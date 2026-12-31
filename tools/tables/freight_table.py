"""
Heavy packages and their packagers, one entry each: run tools/tables/gen_freight.py after editing. An entry gives a package item, the
packager that packs it and, if asked, the Compressed and Supercompressed packager: code, art (the Cargo Crate and Container Packager
repainted), recipes, loot, tags, names, tooltips, JEI pages and a place in the freight Ponder scene.

An entry is a dict:
  id        "steel_container": the package
  packager  "steel_container_packager": the block
  slots     stacks a package holds, 1-256. Over 27 it is heavy freight (Freight Postbox and Frogport only, like the Shipping Container)
  colour    (r, g, b)
  craft     (pattern, key[, count]) of the packager. Keep the gates: guide/rules.md
  info      what the packager is for, in a sentence
Optional:
  single    True: one item type a package, like the Pallet Wrapper
  twins     True: Compressed and Supercompressed packagers too (Steel and Blazesteel Sheet Blocks plus a Thermal Mechanism)
  name      shown name of the package (default: the id in words); "packager_name" the same for the block
  map       MapColor constant (default COLOR_ORANGE)

Example:
  {"id": "steel_container", "packager": "steel_container_packager", "slots": 135, "colour": (120, 135, 150), "twins": True,
   "craft": (["SSS", "SPS", "SSS"], {"S": "#gated/plates/steel", "P": "createevenmorerecipes:container_packager"}),
   "info": "Packs five Cargo Crates' worth into one box."},

By hand: a package that carries fluids (the Tank Container), a packager that works in a new way.
"""

FREIGHT = [
    {"id": "armoured_crate", "packager": "armoured_crate_packager", "slots": 54, "colour": (96, 108, 92), "twins": True,
     "craft": (["SSS", "SPS", "SSS"], {"S": "#createevenmorerecipes:gated/plates/armour_steel", "P": "create:packager"}), "info": "Packs two chests' worth into one blast-proof box."},
    {"id": "hygienic_crate", "packager": "hygienic_crate_packager", "slots": 27, "colour": (206, 214, 224), "single": True,
     "craft": (["SSS", "SPS", "SSS"], {"S": "#createevenmorerecipes:gated/plates/stainless_steel", "P": "create:packager"}), "info": "Packs one kind of item, clean, into a stainless box."},
]
