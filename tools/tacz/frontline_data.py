"""Data tables of the TaCZ Frontline update (read by gen_frontline.py)."""
from __future__ import annotations

M = "createevenmorerecipes"


def plate(m): return {"tag": f"{M}:gated/plates/{m}"}
def rod(m): return {"tag": f"{M}:gated/rods/{m}"}
def bush(m): return {"tag": f"{M}:gated/bushings/{m}"}
def gear(m): return {"tag": f"{M}:gated/gears/{m}"}
def wire(m): return {"tag": f"{M}:gated/wires/{m}"}
def it(i): return {"item": i if ":" in i else f"{M}:{i}"}


# Extra palettes (name -> (main, dark, light)); merged into gen_tacz_arsenal.PALETTES by the generator.
EXTRA_PALETTES = {
    "brass": ((206, 174, 72), (146, 116, 36), (240, 214, 120)),
    "andesite": ((126, 130, 122), (84, 88, 82), (170, 174, 166)),
    "cerakote": ((46, 46, 52), (24, 24, 28), (88, 88, 98)),
    "desert": ((206, 182, 128), (150, 128, 82), (238, 220, 170)),
    "arctic": ((226, 232, 238), (170, 180, 192), (250, 252, 255)),
    "titanium": ((150, 162, 186), (96, 106, 128), (206, 218, 240)),
}

# Per tier: palette default, damage / rpm / magazine multipliers.
TIERS = {
    0: dict(name="Andesite", mult=(1.0, 0.9, 0.9)),
    1: dict(name="Bronze", mult=(1.0, 1.0, 1.0)),
    2: dict(name="Steel", mult=(1.05, 1.0, 1.1)),
    3: dict(name="Tool Steel", mult=(1.1, 1.0, 1.2)),
    4: dict(name="Masterwork", mult=(1.2, 1.05, 1.3)),
}

# (id, name, base, tier, palette, description, overrides)
# overrides: rpm_mult, ammo (special ammo id), ignite, pierce, armor_add, cast (cast-iron build), flavour
GUNS = [
    # Tier 0: pre-Bronze (Andesite Mechanism, wrought iron, brass)
    ("wrought_trapdoor_rifle", "Wrought Trapdoor Rifle", "springfield1873", 0, "wrought_iron",
     "Single-shot black-powder-era rifle of wrought iron. Slow, but it hits hard.", {}),
    ("brass_yellowboy_carbine", "Brass Yellowboy Carbine", "m1866", 0, "brass",
     "Lever-action carbine with a brass receiver.", {}),
    ("prospector_long_pistol", "Prospector's Long Pistol", "lonetrail", 0, "wrought_iron",
     "A long single-shot pistol for hunters who can't wait for a rifle.", {}),
    ("andesite_pump_shotgun", "Andesite Pump Shotgun", "m1897", 0, "andesite",
     "Hand-cycled pump shotgun with a mechanism-driven action.", {}),
    ("andesite_machine_pistol", "Andesite Machine Pistol", "tec_9", 0, "andesite",
     "Crude automatic pistol. The andesite mechanism cycles slowly, so the rate of fire is low.", {"rpm_mult": 0.6}),
    ("brass_rhino_revolver", "Brass Rhino Revolver", "rhino357", 0, "brass",
     "Short-barrelled .357 revolver with brass trim.", {}),
    ("wrought_pocket_revolver", "Wrought Pocket Revolver", "taurus943", 0, "wrought_iron",
     "Small .22 revolver forged from wrought iron.", {}),
    # Tier 1: Bronze
    ("bronze_service_pistol", "Bronze Service Pistol", "cz75", 1, "bronze",
     "Reliable 9mm sidearm built on a stamped bronze receiver.", {}),
    ("bronze_sprayer_smg", "Bronze Sprayer SMG", "uzi", 1, "bronze",
     "Open-bolt bronze SMG with a generous magazine.", {}),
    ("bronze_peasant_rifle", "Bronze Peasant Rifle", "ak47", 1, "bronze",
     "Simple, sturdy 7.62x39 rifle that tolerates any amount of dirt.", {}),
    ("bronze_tactical_carbine", "Bronze Tactical Carbine", "sks_tactical", 1, "bronze",
     "Semi-automatic carbine with a bronze action.", {}),
    ("bronze_assault_rifle", "Bronze Assault Rifle", "m16a1", 1, "bronze",
     "Early 5.56 assault rifle with a stamped bronze receiver.", {}),
    ("bronze_burst_pistol", "Bronze Burst Pistol", "b93r", 1, "bronze",
     "Machine pistol with a clockwork burst mechanism.", {}),
    ("bronze_duck_gun", "Bronze Duck Gun", "db_long", 1, "bronze",
     "Long double-barrel 12g with bronze fittings.", {}),
    ("bronze_trench_smg", "Bronze Trench SMG", "ump45", 1, "bronze",
     "Heavy .45 submachine gun for close quarters.", {}),
    ("bronze_squad_gun", "Bronze Squad Gun", "rpk", 1, "bronze",
     "Drum-fed light machine gun in 7.62x39.", {}),
    ("bronze_heavy_sidearm", "Bronze Heavy Sidearm", "hk_mk23", 1, "bronze",
     "Large-frame .45 pistol with a bronze slide.", {}),
    # Tier 2: Steel
    ("steel_compact_pistol", "Steel Compact Pistol", "glock_17", 2, "steel",
     "Compact 9mm firing Subsonic 9mm: weaker, but it never alerts the neighbours.", {"ammo": "subsonic_9mm"}),
    ("steel_modular_pistol", "Steel Modular Pistol", "p320", 2, "steel",
     "Modular .45 pistol with a steel chassis.", {}),
    ("steel_pdw", "Steel PDW", "p90", 2, "steel",
     "Bullpup personal defence weapon with a 50 round magazine.", {}),
    ("steel_vortex_smg", "Steel Vortex SMG", "vector45", 2, "steel",
     "Extremely fast .45 submachine gun.", {}),
    ("steel_patrol_rifle", "Steel Patrol Rifle", "ak74m", 2, "steel",
     "Modernised 5.45 patrol rifle.", {}),
    ("steel_carbine", "Steel Carbine", "m4a1", 2, "steel",
     "Standard steel 5.56 carbine.", {}),
    ("steel_cqb_carbine", "Steel CQB Carbine", "mk18", 2, "steel",
     "Short-barrelled carbine for close quarters.", {}),
    ("steel_compact_rifle", "Steel Compact Rifle", "g36k", 2, "steel",
     "Compact 5.56 rifle with a translucent magazine.", {}),
    ("steel_combat_rifle", "Steel Combat Rifle", "scar_l", 2, "steel",
     "Modular combat rifle in 5.56.", {}),
    ("steel_tactical_shotgun", "Steel Tactical Shotgun", "spas_12", 2, "steel",
     "Pump or semi shotgun firing Incendiary 12g: every pellet ignites its target.", {"ammo": "incendiary_12g"}),
    ("steel_auto_shotgun", "Steel Auto-Shotgun", "aa12", 2, "steel",
     "Fully automatic 12g shotgun.", {}),
    ("steel_service_rifle", "Steel Service Rifle", "m16a4", 2, "steel",
     "Long-barrelled 5.56 service rifle.", {}),
    # Tier 3: Tool Steel / Cast Iron
    ("tool_steel_dmr", "Tool-Steel DMR", "mk14", 3, "tool_steel",
     "Semi-automatic 7.62 marksman rifle.", {}),
    ("tool_steel_sniper", "Tool-Steel Sniper", "svd", 3, "tool_steel",
     "Self-loading sniper rifle.", {}),
    ("cast_iron_bolt_rifle", "Cast Iron Bolt Rifle", "kar98", 3, "cast_iron",
     "Heavy bolt-action rifle with a cast iron action.", {"cast": True}),
    ("tool_steel_battle_rifle", "Tool-Steel Battle Rifle", "fn_fal", 3, "tool_steel",
     "Hard-hitting 7.62 battle rifle.", {}),
    ("tool_steel_heavy_dmr", "Tool-Steel Heavy DMR", "scar_mk20", 3, "tool_steel",
     "Heavy designated marksman rifle.", {}),
    ("cast_iron_belt_gun", "Cast Iron Belt Gun", "pkm", 3, "cast_iron",
     "Belt-fed machine gun with a massive cast iron receiver.", {"cast": True}),
    ("cast_iron_heavy_rifle", "Cast Iron Heavy Rifle", "hcar", 3, "cast_iron",
     "Heavy .30-06 automatic rifle built on cast iron.", {"cast": True}),
    ("tool_steel_operator_rifle", "Tool-Steel Operator Rifle", "hk416d", 3, "tool_steel",
     "Piston-driven 5.56 rifle with a very high rate of fire.", {}),
    ("tool_steel_bullpup", "Tool-Steel Bullpup", "aug", 3, "tool_steel",
     "Bullpup rifle firing AP 5.56: armour-piercing, and rounds go through two targets.", {"ammo": "ap_556x45", "pierce": 2}),
    # Tier 4: masterwork
    ("titanium_long_rifle", "Titanium Long Rifle", "ai_awp", 4, "titanium",
     "Precision .338 rifle with titanium-carbide plating.", {}),
    ("blazesteel_antimateriel_rifle", "Blazesteel Anti-Materiel Rifle", "m95", 4, "blazesteel",
     "Bolt-action .50 BMG rifle with a thermal core.", {"flavour": "blazesteel"}),
    ("hardened_heavy_sniper", "Hardened Heavy Sniper", "hm50b", 4, "hardened_steel",
     "Semi-automatic .50 BMG sniper rifle.", {}),
    ("red_alloy_rotary_cannon", "Red-Alloy Rotary Cannon", "minigun", 4, "red_alloy",
     "Electrically spun rotary cannon. Needs a heavy receiver and red alloy wiring.", {"flavour": "red_alloy", "minigun": True}),
    ("titanium_precision_rifle", "Titanium Precision Rifle", "mrad", 4, "titanium",
     "Modular .338 precision rifle.", {}),
    ("golden_hand_cannon", "Golden Hand Cannon", "deagle_golden", 4, "gold",
     "Gold-plated .357 hand cannon.", {"flavour": "gold"}),
    ("red_alloy_burst_carbine", "Red-Alloy Burst Carbine", "mcx_spear_lt", 4, "red_alloy",
     "Very fast .300 BLK carbine with red alloy trigger wiring.", {"flavour": "red_alloy"}),
]

# Plates per class for the recipe.
CLASS_PLATES = {"pistol": 2, "smg": 3, "rifle": 4, "shotgun": 4, "dmr": 4, "sniper": 5, "mg": 6}
LONG_CLASSES = {"rifle", "shotgun", "dmr", "sniper", "mg"}

# Extra Armory parts of tier 2 by class.
T2_PARTS = {
    "pistol": ["short_rifled_barrel", "pistol_grip"],
    "smg": ["short_rifled_barrel", "folding_stock", "magazine_well"],
    "rifle": ["long_rifled_barrel", "bolt_carrier_group", "polymer_stock", "gas_tube"],
    "dmr": ["long_rifled_barrel", "bolt_carrier_group", "polymer_stock", "gas_tube"],
    "sniper": ["long_rifled_barrel", "bolt_carrier_group", "polymer_stock"],
    "mg": ["long_rifled_barrel", "bolt_carrier_group", "polymer_stock", "gas_tube"],
    "shotgun": ["smoothbore_barrel", "wooden_handguard"],
}

# Finishes: (suffix, name word, palette, dye) and the five guns (by id) each one is offered for.
FINISHES = [
    ("cerakote", "Cerakote", "cerakote", "minecraft:black_dye",
     ["steel_compact_pistol", "steel_carbine", "steel_patrol_rifle", "tool_steel_bullpup", "steel_tactical_shotgun"]),
    ("desert", "Desert", "desert", "minecraft:yellow_dye",
     ["steel_combat_rifle", "tool_steel_dmr", "steel_service_rifle", "bronze_assault_rifle", "tool_steel_sniper"]),
    ("arctic", "Arctic", "arctic", "minecraft:white_dye",
     ["titanium_long_rifle", "steel_pdw", "tool_steel_operator_rifle", "tool_steel_battle_rifle", "steel_auto_shotgun"]),
]

# Special ammo: id, name, base ammo id, description, damage mult, armor_ignore add, ignite
AMMO = [
    ("subsonic_9mm", "Subsonic 9mm", "9mm", "Quiet, slow 9mm rounds. Less damage, no muzzle crack.", 0.9, 0.0, False,
     [({"item": "tacz:9mm"}, 0)]),
    ("incendiary_12g", "Incendiary 12g", "12g", "12 gauge shells packed with blaze powder. Pellets set targets on fire.", 1.0, 0.0, True, []),
    ("ap_556x45", "AP 5.56x45", "556x45", "Hardened-core 5.56 rounds. Pierces armour and passes through two targets.", 1.0, 0.2, False, []),
]
