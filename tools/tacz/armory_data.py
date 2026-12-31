"""Armory data tables shared by gen_armory.py: the machine-made parts (id, name, machine, look, recipe)."""
from __future__ import annotations

MOD = "createevenmorerecipes"


def T(form, metal):
    return {"tag": f"{MOD}:gated/{form}/{metal}"}


def I(item):
    return {"item": item if ":" in item else f"{MOD}:{item}"}


def TAG(tag):
    return {"tag": tag}


# machine -> recipe type name (ArmoryKind.recipeName)
RECIPE = {"rifling_bench": "rifling", "receiver_mill": "receiver_milling", "furniture_press": "furniture_pressing",
          "optics_bench": "optics_grinding", "ordnance_filling_station": "ordnance_filling", "forge_fold_anvil": "forge_folding"}

# id, name, machine, shape, material, accent, description, ingredients [(spec, n)], fluid (id, mB) or None, result count, ticks, rare
PARTS = [
    # ---- Rifling Bench: barrels ----
    ("short_rifled_barrel", "Short Rifled Barrel", "rifling_bench", "barrel", "steel", "wrought_iron",
     "A short cut-rifled barrel for pistols and submachine guns.", [(T("rods", "steel"), 2), (T("bolts", "steel"), 1)], None, 1, 100, False),
    ("long_rifled_barrel", "Long Rifled Barrel", "rifling_bench", "barrel_long", "tool_steel", "steel",
     "A long tool-steel barrel with a slow, accurate twist for rifles.", [(T("rods", "tool_steel"), 3), (T("bushings", "tool_steel"), 1)], None, 1, 160, False),
    ("heavy_fluted_barrel", "Heavy Fluted Barrel", "rifling_bench", "barrel_long", "titanium_carbide", "tool_steel",
     "A fluted carbide-lined barrel that stays true through long bursts. Masterwork grade.",
     [(T("rods", "titanium"), 2), (T("rods", "tool_steel"), 1), (T("bushings", "titanium_carbide"), 1)], None, 1, 220, True),
    ("smoothbore_barrel", "Smoothbore Barrel", "rifling_bench", "barrel", "wrought_iron", "steel",
     "A plain bored barrel for shot and slugs.", [(T("rods", "steel"), 2), (T("plates", "steel"), 1)], None, 1, 80, False),
    ("barrel_shroud", "Barrel Shroud", "rifling_bench", "tube", "steel", "tool_steel",
     "A perforated sleeve that shields the hand and hides the muzzle flash.", [(T("plates", "steel"), 2), (T("rods", "steel"), 1)], None, 1, 100, False),
    ("gas_tube", "Gas Tube", "rifling_bench", "tube", "spring_steel", "steel",
     "A thin tube that carries gas back to the action.", [(T("rods", "spring_steel"), 1), (T("bushings", "spring_steel"), 1)], None, 2, 60, False),
    # ---- Receiver Mill: receivers, groups, fuzes, shells ----
    ("pistol_frame", "Pistol Frame", "receiver_mill", "frame", "steel", "wrought_iron",
     "A milled steel pistol frame.", [(T("plates", "steel"), 2), (T("bolts", "steel"), 2)], None, 1, 100, False),
    ("carbine_receiver", "Carbine Receiver", "receiver_mill", "frame", "steel", "tool_steel",
     "A light milled receiver for carbines and submachine guns.",
     [(T("plates", "steel"), 2), (T("plates", "tool_steel"), 1), (T("bolts", "steel"), 2), (T("bushings", "tool_steel"), 1)], None, 1, 140, False),
    ("rifle_receiver", "Rifle Receiver", "receiver_mill", "frame", "tool_steel", "spring_steel",
     "A stout tool-steel receiver for rifles and battle rifles.",
     [(T("plates", "tool_steel"), 3), (T("bolts", "tool_steel"), 2), (T("bushings", "tool_steel"), 1)], None, 1, 180, False),
    ("heavy_receiver", "Heavy Receiver", "receiver_mill", "frame", "titanium_carbide", "hardened_steel",
     "A hardened receiver milled from carbide-faced plate for big cartridges. Masterwork grade.",
     [(T("plates", "hardened_steel"), 3), (T("bolts", "titanium"), 2), (T("bushings", "titanium_carbide"), 1)], None, 1, 260, True),
    ("bolt_carrier_group", "Bolt Carrier Group", "receiver_mill", "group", "tool_steel", "steel",
     "A bolt, carrier and spring ready to cycle.", [(T("rods", "tool_steel"), 2), (T("springs", "spring_steel"), 1), (T("bolts", "steel"), 2)], None, 1, 120, False),
    ("trigger_group", "Trigger Group", "receiver_mill", "group", "spring_steel", "steel",
     "A milled sear, hammer and trigger.", [(T("springs", "spring_steel"), 2), (T("bolts", "steel"), 1), (T("plates", "steel"), 1)], None, 1, 100, False),
    ("magazine_well", "Magazine Well", "receiver_mill", "frame", "steel", "pewter",
     "A flared well that seats a magazine.", [(T("plates", "steel"), 1), (T("rods", "steel"), 1), (T("springs", "steel"), 1)], None, 2, 80, False),
    ("grenade_shell", "Grenade Shell", "receiver_mill", "shell", "steel", "wrought_iron",
     "An empty milled grenade body, ready for the Ordnance Filling Station.", [(T("plates", "steel"), 2), (T("rods", "steel"), 1)], None, 2, 80, False),
    ("shaped_liner", "Shaped-Charge Liner", "receiver_mill", "shell", "copper", "steel",
     "A copper cone that turns a blast into a jet.", [(I("create:copper_sheet"), 2), (T("plates", "steel"), 1)], None, 1, 100, False),
    ("timer_fuze", "Timer Fuze", "receiver_mill", "fuze", "spring_steel", "gold",
     "A clockwork fuze that counts down after the pin is pulled.", [(T("springs", "spring_steel"), 1), (T("wires", "steel"), 1), (T("bolts", "steel"), 1)], None, 2, 60, False),
    ("impact_fuze", "Impact Fuze", "receiver_mill", "fuze", "steel", "red_alloy",
     "A fuze that fires on a hard knock.", [(T("springs", "steel"), 1), (T("bolts", "steel"), 2), (I("minecraft:gunpowder"), 1)], None, 2, 60, False),
    ("proximity_fuze", "Proximity Fuze", "receiver_mill", "fuze", "red_alloy", "titanium_carbide",
     "A fuze that senses a target nearby.", [(T("wires", "red_alloy"), 2), (I("create:electron_tube"), 1), (T("springs", "spring_steel"), 1)], None, 1, 120, False),
    # ---- Furniture Press: stocks, grips, handguards ----
    ("wooden_stock", "Wooden Stock", "furniture_press", "stock", "wood", "steel",
     "A pressed and varnished wooden stock.", [(TAG("minecraft:planks"), 3)], ("varnish", 100), 1, 100, False),
    ("polymer_stock", "Polymer Stock", "furniture_press", "stock", "plastic", "steel",
     "A moulded stock that shrugs off the weather.", [(I("plastic_sheet"), 2), (I("rubber"), 1)], None, 1, 120, False),
    ("pistol_grip", "Pistol Grip", "furniture_press", "grip", "rubber", "steel",
     "A textured rubber grip.", [(I("rubber"), 2), (I("plastic_sheet"), 1)], None, 2, 80, False),
    ("wooden_handguard", "Wooden Handguard", "furniture_press", "stock", "wood", "rubber",
     "A latex-sealed forend.", [(TAG("minecraft:planks"), 2), (I("rubber"), 1)], ("latex", 100), 1, 100, False),
    ("recoil_pad", "Recoil Pad", "furniture_press", "grip", "rubber", "wood",
     "A latex-moulded butt pad that soaks recoil.", [(I("rubber"), 2)], ("latex", 100), 2, 80, False),
    ("folding_stock", "Folding Stock", "furniture_press", "stock", "spring_steel", "plastic",
     "A hinged stock that folds flat.", [(T("plates", "spring_steel"), 1), (I("plastic_sheet"), 1), (T("springs", "spring_steel"), 1)], None, 1, 120, False),
    ("rail_segment", "Rail Segment", "furniture_press", "rail", "plastic", "steel",
     "A ribbed rail for mounting optics.", [(I("plastic_sheet"), 1), (T("bolts", "steel"), 2)], None, 2, 60, False),
    # ---- Optics Bench ----
    ("optic_lens", "Optic Lens", "optics_bench", "lens", "glass", "quartz",
     "A ground and polished glass lens.", [(I("quartz_sandpaper"), 1)], ("molten_glass", 250), 2, 120, False),
    ("scope_tube", "Scope Tube", "optics_bench", "tube", "titanium", "rubber",
     "A sealed, nitrogen-ready scope body.", [(T("rods", "titanium"), 2), (I("rubber_gasket"), 1), (T("bushings", "titanium_carbide"), 1)], None, 1, 140, False),
    ("reticle_module", "Reticle Module", "optics_bench", "lens", "red_alloy", "glass",
     "A lit reticle behind a lens.", [(I("optic_lens"), 1), (T("wires", "red_alloy"), 2), (I("create:electron_tube"), 1)], None, 1, 120, False),
    ("red_dot_housing", "Red Dot Housing", "optics_bench", "tube", "steel", "red_alloy",
     "A compact sight housing with an emitter.", [(T("plates", "steel"), 1), (I("optic_lens"), 1), (T("wires", "red_alloy"), 1), (I("rubber"), 1)], None, 1, 100, False),
    ("precision_lens", "Precision Lens", "optics_bench", "lens", "quartz", "diamond",
     "A flawless multi-element lens. Masterwork grade.", [(I("optic_lens"), 2), (I("diamond_grit"), 1)], ("molten_glass", 125), 1, 200, True),
    # ---- Forge-Fold Anvil: blades ----
    ("folded_steel_blade", "Folded Steel Blade", "forge_fold_anvil", "blade", "steel", "steel",
     "Steel folded on itself until the grain runs true.", [(T("plates", "steel"), 4)], None, 1, 200, False),
    ("damascus_blade", "Damascus Blade", "forge_fold_anvil", "blade", "tool_steel", "spring_steel",
     "Layers of hard and springy steel, welded and etched.", [(T("plates", "tool_steel"), 2), (T("plates", "steel"), 2), (T("plates", "spring_steel"), 1)], None, 1, 260, False),
    ("heavy_head", "Heavy Head", "forge_fold_anvil", "head", "hardened_steel", "steel",
     "A forged head for hammers and axes.", [(T("plates", "hardened_steel"), 2), (T("plates", "steel"), 2)], None, 1, 240, False),
    ("cross_guard", "Cross Guard", "forge_fold_anvil", "guard", "steel", "gold",
     "A forged guard and pommel set.", [(T("plates", "steel"), 1), (T("bolts", "steel"), 2)], None, 2, 80, False),
    ("wrapped_haft", "Wrapped Haft", "forge_fold_anvil", "haft", "wood", "leather",
     "A haft bound with leather and rubber.", [(I("minecraft:stick"), 2), (I("minecraft:leather"), 1), (I("rubber"), 1)], None, 2, 60, False),
    ("chain_link_set", "Chain Link Set", "forge_fold_anvil", "chain", "steel", "wrought_iron",
     "Forged and welded links.", [(T("rods", "steel"), 2), (T("wires", "steel"), 2)], None, 2, 100, False),
    ("masterwork_blade", "Masterwork Blade", "forge_fold_anvil", "blade", "titanium_carbide", "titanium",
     "A carbide-edged blade folded round a titanium core. Masterwork grade.",
     [(T("plates", "titanium_carbide"), 2), (T("plates", "tool_steel"), 2), (T("plates", "titanium"), 1)], None, 1, 400, True),
]


# ---- Weapons ----
P = lambda *ids: [(I(i.split("*")[0]), int(i.split("*")[1]) if "*" in i else 1) for i in ids]

# Guns, all from machine-made parts only. id, name, desc, type, base TaCZ gun, palette, damage, rpm, ammo_amount, ignite, pierce, parts, sort
GUNS = [
    ("forged_service_pistol", "Forged Service Pistol", "A machined sidearm in .45 ACP: cut barrel, milled frame, hand-fitted trigger group.",
     "pistol", "m1911", "steel", 13.0, 380, 10, False, 1,
     P("pistol_frame", "short_rifled_barrel", "trigger_group", "pistol_grip", "bolt_carrier_group")),
    ("machined_pdw", "Machined PDW", "A compact personal defence weapon: fast, light and forgiving.",
     "smg", "hk_mp7a1", "tool_steel", 7.0, 850, 40, False, 1,
     P("carbine_receiver", "short_rifled_barrel", "trigger_group", "folding_stock", "magazine_well")),
    ("precision_carbine", "Precision Carbine", "A gas-operated 5.56 carbine with a long rifled barrel.",
     "rifle", "spr15hb", "steel", 14.0, 600, 20, False, 1,
     P("carbine_receiver", "long_rifled_barrel", "bolt_carrier_group", "trigger_group", "polymer_stock", "gas_tube")),
    ("machined_battle_rifle", "Machined Battle Rifle", "Full-power .308 from a milled rifle receiver. Slow, heavy, decisive.",
     "rifle", "scar_h", "hardened_steel", 18.0, 520, 20, False, 1,
     P("rifle_receiver", "long_rifled_barrel", "bolt_carrier_group", "trigger_group", "gas_tube", "polymer_stock", "magazine_well")),
    ("machined_marksman_rifle", "Machined Marksman Rifle", "A bolt-action marksman rifle on a walnut stock with a ground scope.",
     "sniper", "m700", "spring_steel", 30.0, 150, 5, False, 2,
     P("rifle_receiver", "long_rifled_barrel", "trigger_group", "wooden_stock", "scope_tube", "optic_lens")),
    ("machined_combat_shotgun", "Machined Combat Shotgun", "A pump shotgun with a smoothbore barrel, wood furniture and a recoil pad.",
     "shotgun", "m870", "cast_iron", 4.5, 100, 8, False, 1,
     P("carbine_receiver", "smoothbore_barrel", "trigger_group", "wooden_handguard", "wooden_stock", "recoil_pad")),
    # Masterwork: the rare parts
    ("masterwork_carbine", "Masterwork Carbine", "Masterwork: a heavy fluted barrel on a heavy receiver. Rounds pierce.",
     "rifle", "spr15hb", "titanium_carbide", 18.0, 650, 30, False, 2,
     P("heavy_receiver", "heavy_fluted_barrel", "bolt_carrier_group", "trigger_group", "polymer_stock", "gas_tube", "magazine_well")),
    ("masterwork_battle_rifle", "Masterwork Battle Rifle", "Masterwork: incendiary-chambered battle rifle that sets targets alight.",
     "rifle", "scar_h", "blazesteel", 23.0, 540, 20, True, 2,
     P("heavy_receiver", "heavy_fluted_barrel", "bolt_carrier_group", "trigger_group", "gas_tube", "polymer_stock", "rail_segment")),
    ("masterwork_marksman_rifle", "Masterwork Marksman Rifle", "Masterwork: a precision-ground lens and reticle on a fluted barrel. One shot.",
     "sniper", "m700", "gold", 42.0, 140, 5, False, 3,
     P("heavy_receiver", "heavy_fluted_barrel", "trigger_group", "wooden_stock", "scope_tube", "precision_lens", "reticle_module")),
]

# Attachment kits: id, name, desc, type, base attachment, palette, tag files, parts
ATTACH = [
    ("armory_suppressor", "Armory Suppressor", "A machined baffle suppressor.", "muzzle", "muzzle_silencer_phantom_s1", "tool_steel",
     ["muzzle_silencer", "pistol_silencer"], P("barrel_shroud*2", "gas_tube")),
    ("machined_compensator", "Machined Compensator", "A slotted compensator that tames recoil.", "muzzle", "muzzle_compensator_trident", "steel",
     ["muzzle_compensator", "muzzle", "pistol_compensator", "pistol_muzzle"], P("barrel_shroud", "gas_tube")),
    ("ground_scope", "Ground-Glass Scope", "A scope tube with a ground lens and etched reticle.", "scope", "scope_mk5hd", "titanium_carbide",
     ["scope", "scope_sniper"], P("scope_tube", "optic_lens*2", "reticle_module")),
    ("armory_red_dot", "Armory Red Dot", "A red-dot sight in a milled housing.", "scope", "sight_t1", "red_alloy",
     ["scope_sight", "pistol_sight"], P("red_dot_housing", "optic_lens")),
    ("furniture_stock", "Pressed Polymer Stock", "A pressed stock with a recoil pad.", "stock", "stock_tactical_ar", "wood",
     ["stock"], P("polymer_stock", "recoil_pad")),
    ("damascus_bayonet", "Damascus Bayonet", "A folded-steel bayonet.", "muzzle", "bayonet_m9", "titanium_carbide",
     ["bayonet_ar", "bayonet_ak", "bayonet_other"], P("damascus_blade", "cross_guard")),
]

# Special ammo gunsmith recipes: id, group, ammo item, count, materials
AMMO = [
    ("armory_ap_556", "rifle", "tacz:556x45", 48, [(I("rifle_cartridge_pack"), 4), (T("nuggets", "tool_steel"), 4), (I("smokeless_powder"), 2)]),
    ("armory_ap_308", "sniper", "tacz:308", 40, [(I("rifle_cartridge_pack"), 4), (T("nuggets", "titanium_carbide"), 2), (I("smokeless_powder"), 2)]),
    ("armory_slugs_12g", "shotgun", "tacz:12g", 24, [(I("rifle_cartridge_pack"), 3), (T("nuggets", "pewter"), 4), (I("smokeless_powder"), 2)]),
]

# Grenades filled at the Ordnance Filling Station: id, name, desc, body, band, shell count, fuze, fluid, extra ingredients, ticks
GRENADES = [
    ("tear_gas_grenade", "Tear Gas Grenade", "Releases a long-lasting cloud: nausea, blindness, slowness and poison.",
     "pewter", "gold", "timer_fuze", ("chlorine", 250), [], 120),
    ("napalm_grenade", "Napalm Grenade", "Bursts into a sticky fire pool and sets everything nearby alight for 14 seconds.",
     "blazesteel", "gold", "impact_fuze", ("gasoline", 250), [], 120),
    ("smoke_grenade", "Smoke Grenade", "A thick screen: anyone inside is hidden from view.",
     "steel", "pewter", "timer_fuze", ("pyroligneous_acid", 250), [], 100),
    ("cluster_grenade", "Cluster Grenade", "Scatters six bomblets over a wide area. No block damage.",
     "hardened_steel", "red_alloy", "timer_fuze", ("petroleum_gas", 500), [("grenade_shell", 2)], 160),
    ("shaped_charge_grenade", "Shaped Charge Grenade", "Sticks to its target, then fires an armour-ignoring jet. No block damage.",
     "titanium_carbide", "blazesteel", "impact_fuze", ("nitric_acid", 250), [("shaped_liner", 1)], 180),
    ("concussion_grenade", "Concussion Grenade", "A blast of pressure: huge knockback, nausea and slowness, no block damage.",
     "wrought_iron", "slime", "proximity_fuze", ("nitrogen", 500), [], 120),
]

# Melee: id, name, kind class name, blade palette, hilt palette, accent, desc, crafting pattern, key (part ids)
MELEE = [
    ("folded_steel_machete", "Folded-Steel Machete", "steel", "wood", "wrought_iron", "Bleeds its target with a short Wither.",
     ["B", "G", "H"], {"B": "folded_steel_blade", "G": "cross_guard", "H": "wrapped_haft"}),
    ("damascus_katana", "Damascus Katana", "titanium_carbide", "wood", "gold", "The opening cut: +5 damage against a target at full health.",
     ["B", "G", "H"], {"B": "damascus_blade", "G": "cross_guard", "H": "wrapped_haft"}),
    ("forge_war_hammer", "Forge War Hammer", "hardened_steel", "wood", "cast_iron", "Staggers: heavy knockback, slowness and weakness; ignores some armour.",
     ["T", "H", "H"], {"T": "heavy_head", "H": "wrapped_haft"}),
    ("chain_whip", "Chain Whip", "steel", "wood", "pewter", "Two extra blocks of reach; lashes the target in and tangles it.",
     ["C", "C", "H"], {"C": "chain_link_set", "H": "wrapped_haft"}),
    ("masterwork_carbide_saber", "Masterwork Carbide Saber", "titanium_carbide", "wood", "blazesteel", "Cuts through armour and sets the wound alight.",
     ["B", "G", "H"], {"B": "masterwork_blade", "G": "cross_guard", "H": "wrapped_haft"}),
]
