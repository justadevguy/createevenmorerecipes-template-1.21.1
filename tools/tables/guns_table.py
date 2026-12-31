"""TaCZ guns, their own ammo and attachments, one entry each. Run tools/tables/gen_guns.py after editing
(before gen_special_ammo.py when a new caliber is added).

GUNS: every gun is a recolour of a default-pack gun (same model, data copied and then changed).
  id, name, base      base = TaCZ gun id
  tier                0 Andesite, 1 Bronze, 2 Steel, 3 Tool Steel, 4 Masterwork: stats multipliers and recipe
  color, desc         palette name (gen_tacz_arsenal / frontline_data), (r, g, b) or a patterned skin (skins.py), and tooltip
  extra               [(ingredient, count)] added to the tier's recipe: "ns:item" or "#tag"
  materials           [(ingredient, count)] as its whole recipe, in place of the tier's
  cast, flavour       recipe options of gen_frontline.gun_materials
  damage, rpm, mag    extra multipliers (mag also scales the extended magazines)
  ammo                own ammo id of AMMO (default: the base gun's caliber)
  pierce, armor       bullet pierce and added armour ignore
  fire_mode, charge   list of modes; charge = seconds of holding the trigger before the shot
  freeze, arc, effects   on-hit behaviour, as in special_ammo_table.py
  info                JEI page text (else the gun is only listed on the shared page)
AMMO: a caliber of our own (also list it in special_ammo_table.OWN_CALIBERS to get the special rounds).
  id, name, base (TaCZ ammo id for model and look), color, materials, count, desc
ATTACHMENTS: (id, name, desc, TaCZ base id, palette, [attachment tags], [(ingredient, count)] or None: loot only)
"""

GUNS = [
    {"id": "bronze_marshal_pistol", "name": "Bronze Marshal Pistol", "base": "m9a4", "tier": 1, "color": "bronze",
     "desc": "A long-slide 9mm service pistol with a bronze frame."},
    {"id": "bronze_militia_rifle", "name": "Bronze Militia Rifle", "base": "type_81", "tier": 1, "color": "bronze",
     "desc": "Plain 7.62x39 rifle made to be built in numbers."},
    {"id": "steel_stubby_bullpup", "name": "Steel Stubby Bullpup", "base": "qbz_95", "tier": 2, "color": "steel",
     "desc": "Short 5.8x42 bullpup with a burst setting."},
    {"id": "steel_line_rifle", "name": "Steel Line Rifle", "base": "ak12", "tier": 2, "color": "steel",
     "desc": "Modern 5.45x39 rifle with a steel receiver."},
    {"id": "tool_steel_raider_carbine", "name": "Tool-Steel Raider Carbine", "base": "urgi", "tier": 3, "color": "tool_steel",
     "desc": "Light, fast handling 5.56 carbine."},
    {"id": "tool_steel_longshot_rifle", "name": "Tool-Steel Longshot Rifle", "base": "qbz_191", "tier": 3, "color": "tool_steel",
     "desc": "Accurate 5.8x42 service rifle."},
    {"id": "cast_iron_support_gun", "name": "Cast Iron Support Gun", "base": "m249", "tier": 3, "color": "cast_iron",
     "cast": True, "desc": "Belt-fed 5.56 support gun on a cast iron receiver."},
    {"id": "titanium_vanguard_rifle", "name": "Titanium Vanguard Rifle", "base": "qr_24", "tier": 4, "color": "titanium",
     "desc": "Very fast 5.45x39 rifle in titanium carbide."},
    {"id": "hardened_bear_revolver", "name": "Hardened Bear Revolver", "base": "taurus500", "tier": 4,
     "color": "hardened_steel", "desc": "A five-shot .500 revolver that stops almost anything."},
    {"id": "blazesteel_timeless_pistol", "name": "Blazesteel Timeless Pistol", "base": "timeless50", "tier": 4,
     "color": "blazesteel", "flavour": "blazesteel", "desc": "An ornate .50 AE pistol with a thermal core."},
    {"id": "capacitor_rifle", "name": "Capacitor Rifle", "base": "scar_h", "tier": 4, "color": "red_alloy",
     "flavour": "red_alloy", "extra": [("#createevenmorerecipes:gated/plates/red_alloy", 4), ("createevenmorerecipes:precision_lens", 1)],
     "damage": 3.0, "rpm": 0.15, "mag": 0.3, "pierce": 4, "armor": 0.3, "fire_mode": ["semi"], "charge": 1.0,
     "desc": "Hold the trigger to charge, then one heavy shot.",
     "info": "Hold the trigger for 1 second to charge the Capacitor Rifle; releasing early cancels the shot. The shot does "
             "three times the damage of a rifle of its tier, ignores 30% more armour and goes through 4 targets."},
    {"id": "frost_needler", "name": "Frost Needler", "base": "p90", "tier": 4, "color": "frost",
     "extra": [("#createevenmorerecipes:gated/ingots/cryosteel", 4)], "damage": 0.85,
     "freeze": 140, "effects": [("slowness", 3, 2)],
     "desc": "Every hit chills the target.",
     "info": "Every hit of the Frost Needler freezes the target like powder snow, gives Slowness II for 3 seconds and puts "
             "out fire, at 15% less damage. It takes 5.7x28 rounds, special ones included."},
    {"id": "arc_caster", "name": "Arc Caster", "base": "vector45", "tier": 4, "color": "shock",
     "extra": [("#createevenmorerecipes:gated/wires/red_alloy", 8), ("createevenmorerecipes:precision_lens", 1)],
     "damage": 0.85, "arc": (3, 5, 3), "effects": [("slowness", 0.5, 2)],
     "desc": "Every hit arcs to nearby mobs.",
     "info": "Every hit of the Arc Caster arcs 3 damage to up to 3 more mobs within 5 blocks, at 15% less damage. It never "
             "arcs to players, allies or pets. It takes .45 ACP rounds, special ones included."},
    {"id": "rivet_driver", "name": "Rivet Driver", "base": "uzi", "tier": 1, "color": "bronze",
     "extra": [("createevenmorerecipes:rivet_gun", 1)], "ammo": "rivet", "damage": 0.9, "rpm": 0.6, "pierce": 2,
     "armor": 0.25,
     "desc": "Fires bronze rivets: slow, but they punch through armour.",
     "info": "The Rivet Driver fires Rivets, made from Bronze Rivets and gunpowder at a Gun Smith Table. Rivets ignore 25% "
             "more armour and go through 2 targets. Build it around a Rivet Gun."},
    # Dread Trials III chat 2: Dreadite skins of the line guns
    {"id": "gloam_line_rifle", "name": "Gloam Line Rifle", "base": "ak12", "tier": 3,
     "color": {"color": "dreadite", "pattern": "splinter", "second": (150, 190, 255)}, "desc": "A rifle in twilight splinter.",
     "materials": [("#createevenmorerecipes:gated/plates/dreadite", 6), ("#createevenmorerecipes:gated/rods/dreadite", 2),
                   ("createevenmorerecipes:dread_splinter", 2), ("#minecraft:planks", 4)]},
    {"id": "banisher_carbine", "name": "Banisher Carbine", "base": "urgi", "tier": 3,
     "color": {"color": "dreadite", "pattern": "bands", "second": (240, 220, 140)}, "desc": "A carbine banded in pale gold.",
     "materials": [("#createevenmorerecipes:gated/plates/dreadite", 6), ("#createevenmorerecipes:gated/gears/dreadite", 2),
                   ("createevenmorerecipes:dread_splinter", 2), ("minecraft:gold_ingot", 2)]},
]

AMMO = [
    {"id": "rivet", "name": "Rivet", "base": "9mm", "color": (196, 132, 66),
     "materials": [("createevenmorerecipes:bronze_rivets", 6), ("#c:gunpowders", 1)], "count": 32,
     "desc": "Bronze rivets with a powder charge, for the Rivet Driver."},
]

_P = "#createevenmorerecipes:gated/"
ATTACHMENTS = [
    ("titanium_holo_sight", "Titanium Holo Sight", "Wide holographic sight in a titanium hood.", "sight_uh1", "titanium",
     ["scope_sight", "scope_scope", "scope"], [(_P + "plates/titanium_carbide", 1), ("createevenmorerecipes:optic_lens", 1)]),
    ("cryosteel_dot_sight", "Cryosteel Dot Sight", "Frost-proof pistol dot sight.", "sight_deltapoint_pistol", "frost",
     ["pistol_sight"], [(_P + "ingots/cryosteel", 1), ("createevenmorerecipes:optic_lens", 1)]),
    ("steel_quiet_tube", "Steel Quiet Tube", "Baffled steel suppressor.", "muzzle_silencer_mirage", "steel",
     ["muzzle_silencer", "muzzle"], [(_P + "plates/steel", 3), (_P + "bushings/tool_steel", 1)]),
    ("red_alloy_sight_laser", "Red-Alloy Sight Laser", "Bright red laser that tightens hip fire.", "laser_peq15", "shock",
     [], [(_P + "wires/red_alloy", 2), (_P + "plates/steel", 1)]),
    ("bronze_saddle_grip", "Bronze Saddle Grip", "Ergonomic foregrip for long bursts.", "grip_se_5", "bronze",
     ["grip"], [(_P + "plates/bronze", 2), (_P + "rods/wrought_iron", 1)]),
    ("hardened_pistol_mag", "Hardened Pistol Magazine", "The largest extended magazine for sidearms.",
     "light_extended_mag_3", "hardened_steel", ["light_extended_mag"], [(_P + "plates/hardened_steel", 2)]),
    # Trial Chambers: found in vaults, never built (no recipe)
    ("overseers_optic", "Overseer's Optic", "The sight the Overseer watched the chambers through. Found, never built.",
     "sight_coyote", "verdigris", ["scope_sight", "scope_scope", "scope"], None),
    ("gale_muzzle", "Gale Muzzle", "A copper brake that bleeds off recoil like wind. Found, never built.",
     "muzzle_brake_cyclone_d2", "verdigris", ["muzzle_brake", "muzzle"], None),
]
