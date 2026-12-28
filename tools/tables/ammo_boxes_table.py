"""
Tiered TaCZ ammo boxes, one entry each: run tools/tables/gen_ammo_boxes.py after editing. Writes the registration, art, model, recipe,
lang, tooltip, JEI page and advancement.

  id        "steel_ammo_box"
  stacks    space, in stacks of the ammo's own stack size, shared by its calibers
  calibers  how many calibers it can hold at once
  look      (body RGB, band RGB)
  craft     (pattern, key). A box in the key keeps its ammo when upgraded
  info      a sentence; space, calibers and perks are added
Optional: pickup True (matching ammo on the ground goes into it), fast True (guns it feeds reload in 80% of the time),
          fireproof True, name, shape "bandolier" (default "box")
"""

_P = "#createevenmorerecipes:gated/plates/"


def _upgrade(metal, old, mechanism):
    return (["PMP", "PBP", " P "], {"P": _P + metal, "B": old, "M": mechanism})


BOXES = [
    {"id": "bandolier", "stacks": 4, "calibers": 3, "shape": "bandolier", "look": ((112, 74, 44), (196, 130, 70)),
     "craft": (["S  ", "LCL", "  S"], {"S": "minecraft:string", "L": "minecraft:leather", "C": "minecraft:copper_ingot"}),
     "info": "A leather strap of loops for a few kinds of ammo."},
    {"id": "bronze_ammo_box", "stacks": 8, "calibers": 1, "look": ((168, 112, 62), (214, 166, 100)),
     "craft": (["P P", "PCP", "PPP"], {"P": _P + "bronze", "C": "#c:chests/wooden"}), "info": "A roomy bronze ammo box."},
    {"id": "steel_ammo_box", "stacks": 12, "calibers": 1, "pickup": True, "look": ((112, 120, 130), (176, 186, 196)),
     "craft": _upgrade("steel", "bronze_ammo_box", "create:precision_mechanism"), "info": "A steel ammo box."},
    {"id": "tool_steel_ammo_box", "stacks": 16, "calibers": 1, "pickup": True, "fast": True, "look": ((76, 86, 108), (130, 148, 184)),
     "craft": _upgrade("tool_steel", "steel_ammo_box", "create:precision_mechanism"), "info": "A tool steel ammo box with a feed spring."},
    {"id": "titanium_ammo_box", "stacks": 24, "calibers": 2, "pickup": True, "fast": True, "look": ((168, 176, 188), (116, 124, 150)),
     "craft": _upgrade("titanium", "tool_steel_ammo_box", "thermal_mechanism"), "info": "A light, divided titanium ammo box."},
    {"id": "blazesteel_ammo_box", "stacks": 32, "calibers": 3, "pickup": True, "fast": True, "fireproof": True,
     "look": ((86, 52, 48), (240, 140, 50)),
     "craft": _upgrade("blazesteel", "titanium_ammo_box", "thermal_mechanism"), "info": "A fireproof blazesteel ammo box."},
    {"id": "cryosteel_ammo_box", "stacks": 48, "calibers": 4, "pickup": True, "fast": True, "fireproof": True,
     "look": ((74, 120, 150), (170, 232, 246)),
     "craft": _upgrade("cryosteel", "blazesteel_ammo_box", "cryo_mechanism"), "info": "The biggest ammo box, in cryosteel."},
]
