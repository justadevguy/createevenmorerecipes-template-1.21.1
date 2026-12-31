"""TaCZ attachments, one entry each. Run tools/tables/gen_gun_mods.py after editing. Needs TaCZ's default pack in run/tacz.

MODS entry:
  id, name, desc   ids are lowercase; desc is the tooltip
  base             TaCZ attachment id: model, slot (the attachment type) and the data it starts from
  color            palette name (gen_frontline.PAL, plus "frost")
  page             key of PAGES: the JEI info page it is listed on
  recipe           [(ingredient, count)] "ns:item" or "#tag" at the Gun Smith Table, or None (loot only)
  tags             TaCZ attachment tags (which guns take it); () lists it on our own guns' allow lists only
  data             keys of TaCZ's attachment data that replace the base's (weight, ads, recoil, silence, ...); None removes a key
  melee            optional melee data of the attachment (distance, range_angle, cooldown, damage, knockback, prep)
  effects          with melee: [(mob effect, seconds, level)]
  gadget           optional behaviour while the gun is held (tacz/gadgets/Gadgets): rangefinder, designator, magnet, brass
  hit              optional effect of a shot that hits: {"freeze": ticks, "arc": (damage, reach, targets),
                   "effects": [(vanilla effect path, seconds, level)]}
  vision           optional scope vision mode, TaCZ's own: NIGHT_VISION_GREEN / _WHITE, THERMAL_WHITE_HOT / _BLACK_HOT / _IRONBOW
  display          keys of TaCZ's attachment display that replace the base's
"""

_P = "#createevenmorerecipes:gated/"
_M = "createevenmorerecipes:"


def p(metal, n=1):
    return (_P + "plates/" + metal, n)


def rod(metal, n=1):
    return (_P + "rods/" + metal, n)


def bush(metal, n=1):
    return (_P + "bushings/" + metal, n)


def x(v):
    return {"multiplier": v}


def add(v):
    return {"addend": v}


def recoil(pitch, yaw):
    return {"pitch": x(pitch), "yaw": x(yaw)}


def silence(reduction):
    return {"distance_addend": -reduction, "use_silence_sound": True}


KIT = ("ammo_mod", "ammo_mod_no_he")
BAYONET = ("bayonet_ar", "bayonet_ak", "bayonet_other", "muzzle")
SILENCER = ("muzzle_silencer", "muzzle", "pistol_silencer", "pistol_muzzle")
BRAKE = ("muzzle_brake", "muzzle")
LASER = ("ar_laser", "pistol_laser")
SCOPE = ("scope_scope", "scope")
HIT_MUZZLE = ("muzzle_brake", "muzzle", "pistol_brake", "pistol_muzzle")
# a laser slot item without a visible beam
NO_BEAM = {"default_color": "0x000000", "can_edit": False, "length": 0, "width": 0, "third_person_length": 0,
           "third_person_width": 0}
# a kit sits in the magazine slot, so it gives no extra rounds; TaCZ's own kits also carry an extended magazine level
NO_MAG = {"extended_mag_level": None, "pierce": None, "armor_ignore": None, "ignite": None}

PAGES = {
    "dread": "Dreadite attachments: a night scope, a brake that saps what it hits and a bayonet that slows.",
    "kits": "Ammo kits go in the magazine slot, so a gun with a kit has no extended magazine. Match: tighter and faster, "
            "more head damage. Overpressure: 30% more damage but harder to control. Subsonic: quiet and slow, 15% less "
            "damage, little recoil. Slug: a shotgun fires one solid slug.",
    "bayonets": "Bayonets hang under the muzzle and strike in melee. Bronze poisons, Red Alloy stuns, Blazesteel withers, "
                "Cryosteel chills and weakens.",
    "suppressors": "Suppressors quieten a gun. Higher tiers are quieter, weigh less and cost less range and accuracy.",
    "muzzles": "Brakes cut recoil, compensators tighten aim from the hip and chokes narrow a shotgun's spread.",
    "mags": "Drum magazines hold the most but aim slowly. Quick-draw magazines aim faster. Light magazines weigh almost "
            "nothing. Shotguns and sniper rifles have their own.",
    "stocks": "Light stocks aim fast, heavy stocks soak recoil and hit hard in melee, marksman stocks steady aimed shots.",
    "grips": "Foregrips tame recoil. Hand stops and stubby grips aim faster and move lighter.",
    "designators": "Both fit the laser slot and work while you aim. The rangefinder shows the distance to what you look at, "
                   "up to 256 blocks. The designator makes the mob in your sights glow for everyone, up to 128 blocks.",
    "optics": "The thermal scope shows mobs as bright shapes. The night-vision scope brightens the dark through its lens.",
    "salvage": "A magnet grip pulls drops within 6 blocks while you hold the gun; sneak to stop it. A brass catcher hands "
               "back cartridge casings as you fire: about one casing for every two you spent.",
    "hit_muzzles": "A frost muzzle chills and slows what a shot hits. A shock muzzle stuns it and arcs to two mobs nearby.",
    "dot_sights": "Dot sights are the quickest optics to aim with. A Deployer holding any attachment fits it to a gun on "
                  "a belt or depot, if the gun takes it and the slot is empty.",
    "scopes": "Scopes come in 2x, 4x and 8x. The higher tier of each aims faster and holds steadier.",
    "lasers": "Lasers tighten your aim from the hip. Green is weakest, then red, blue and violet, each longer and tighter.",
    "finds": "These cannot be made. They turn up in the chests and vaults of ruins, the Purple Trials and Trial Chambers.",
    "champions": "These cannot be made. Dread champions, the marked leader of each Dread trial wave, sometimes drop one.",
}

MODS = [
    # ---- ammo kits (magazine slot)
    {"id": "match_ammo_kit", "name": "Match Ammo Kit", "desc": "Hand-loaded rounds: accurate and fast.",
     "base": "ammo_mod_fmj", "color": "bronze", "page": "kits", "tags": KIT,
     "recipe": [p("bronze", 2), (_M + "smokeless_powder", 4)],
     "data": {**NO_MAG, "damage": x(1.0), "inaccuracy": x(0.75), "aim_inaccuracy": x(0.6), "ammo_speed": x(1.15),
              "head_shot": add(0.25), "weight": 0.3}},
    {"id": "overpressure_ammo_kit", "name": "Overpressure Ammo Kit", "desc": "Hot loads: more damage, more kick.",
     "base": "ammo_mod_overpressure_recoil", "color": "red_alloy", "page": "kits", "tags": KIT,
     "recipe": [p("steel", 2), (_M + "smokeless_powder", 8)],
     "data": {**NO_MAG, "damage": x(1.3), "ammo_speed": x(1.1), "recoil": recoil(1.3, 1.25), "inaccuracy": x(1.25),
              "aim_inaccuracy": x(1.25), "knockback": x(1.5), "weight": 0.3}},
    {"id": "subsonic_ammo_kit", "name": "Subsonic Ammo Kit", "desc": "Slow, quiet loads with a soft kick.",
     "base": "ammo_mod_hp", "color": "cast_iron", "page": "kits", "tags": KIT,
     "recipe": [p("cast_iron", 2), ("minecraft:gunpowder", 4)],
     "data": {**NO_MAG, "damage": x(0.85), "ammo_speed": x(0.6), "recoil": recoil(0.75, 0.75), "silence": silence(20),
              "weight": 0.3}},
    {"id": "slug_ammo_kit", "name": "Slug Ammo Kit", "desc": "Turns a shotgun blast into one solid slug.",
     "base": "ammo_mod_slug", "color": "tool_steel", "page": "kits", "tags": ("ammo_mod_slug", "ammo_mod_shotgun_exclusive"),
     "recipe": [p("tool_steel", 2), (_M + "smokeless_powder", 6)],
     "data": {**NO_MAG, "damage": x(0.8), "inaccuracy": x(0.5), "aim_inaccuracy": x(0.15), "ammo_speed": x(1.15),
              "weight": 0.3}},
    # ---- effect bayonets
    {"id": "bronze_barbed_bayonet", "name": "Barbed Bronze Bayonet", "desc": "Hooked blade that poisons.",
     "base": "bayonet_m9", "color": "bronze", "page": "bayonets", "tags": BAYONET,
     "recipe": [p("bronze", 2), rod("wrought_iron")], "data": {"weight": 0.35},
     "melee": {"distance": 2, "range_angle": 45, "cooldown": 0, "damage": 6, "knockback": 0.4, "prep": 0.1},
     "effects": [("minecraft:poison", 4, 1)]},
    {"id": "red_alloy_shock_bayonet", "name": "Red-Alloy Shock Bayonet", "desc": "Live blade that stuns on a hit.",
     "base": "bayonet_6h3", "color": "red_alloy", "page": "bayonets", "tags": BAYONET,
     "recipe": [p("red_alloy", 2), (_P + "wires/red_alloy", 2), rod("steel")], "data": {"weight": 0.4},
     "melee": {"distance": 2, "range_angle": 45, "cooldown": 0, "damage": 6, "knockback": 0.4, "prep": 0.1},
     "effects": [("minecraft:slowness", 1, 4), ("minecraft:glowing", 5, 1)]},
    {"id": "blazesteel_searing_bayonet", "name": "Blazesteel Searing Bayonet", "desc": "A hot blade that leaves wounds festering.",
     "base": "bayonet_m9", "color": "blazesteel", "page": "bayonets", "tags": BAYONET,
     "recipe": [p("blazesteel", 2), rod("blazesteel")], "data": {"weight": 0.4},
     "melee": {"distance": 2, "range_angle": 45, "cooldown": 0, "damage": 9, "knockback": 0.4, "prep": 0.1},
     "effects": [("minecraft:wither", 4, 2)]},
    {"id": "cryosteel_rime_bayonet", "name": "Cryosteel Rime Bayonet", "desc": "Frozen blade that slows and saps.",
     "base": "bayonet_6h3", "color": "frost", "page": "bayonets", "tags": BAYONET,
     "recipe": [p("cryosteel", 2), rod("cryosteel")], "data": {"weight": 0.35},
     "melee": {"distance": 2.5, "range_angle": 45, "cooldown": 0, "damage": 9, "knockback": 0.6, "prep": 0.1},
     "effects": [("minecraft:slowness", 4, 3), ("minecraft:weakness", 4, 2)]},
    # ---- suppressor tiers
    {"id": "bronze_muffler", "name": "Bronze Muffler", "desc": "A simple can that takes the edge off the shot.",
     "base": "muzzle_silencer_ptilopsis", "color": "bronze", "page": "suppressors", "tags": SILENCER,
     "recipe": [p("bronze", 3), bush("bronze")],
     "data": {"weight": 0.4, "ads": add(0.04), "inaccuracy": x(1.15), "effective_range": x(0.75), "silence": silence(12)}},
    {"id": "hardened_suppressor", "name": "Hardened Suppressor", "desc": "Thick hardened baffles that last and hush.",
     "base": "muzzle_silencer_ursus", "color": "hardened_steel", "page": "suppressors", "tags": SILENCER,
     "recipe": [p("hardened_steel", 3), bush("tool_steel", 2)],
     "data": {"weight": 0.5, "ads": add(0.05), "inaccuracy": x(1.0), "effective_range": x(0.95), "silence": silence(26),
              "recoil": recoil(0.85, 0.85)}},
    {"id": "titanium_monocore_suppressor", "name": "Titanium Monocore Suppressor", "desc": "Featherweight one-piece baffle core.",
     "base": "muzzle_silencer_phantom_s1", "color": "titanium", "page": "suppressors", "tags": SILENCER,
     "recipe": [p("titanium_carbide", 3), bush("titanium_carbide", 2)],
     "data": {"weight": 0.15, "ads": add(0.02), "inaccuracy": x(0.95), "effective_range": x(1.1), "silence": silence(28), "rpm": None,
              "recoil": recoil(0.85, 0.85)}},
    {"id": "cryosteel_whisper_suppressor", "name": "Cryosteel Whisper Suppressor", "desc": "Cold steel that swallows the sound.",
     "base": "muzzle_silencer_knight_qd", "color": "frost", "page": "suppressors", "tags": SILENCER,
     "recipe": [p("cryosteel", 3), bush("cryosteel", 2)],
     "data": {"weight": 0.25, "ads": add(0.03), "inaccuracy": x(0.85), "effective_range": x(1.25), "silence": silence(36),
              "head_shot": add(0.2), "recoil": recoil(0.75, 0.8)}},
    # ---- brakes, compensators, chokes
    {"id": "hardened_muzzle_brake", "name": "Hardened Muzzle Brake", "desc": "Heavy brake for big kicks.",
     "base": "muzzle_brake_pioneer", "color": "hardened_steel", "page": "muzzles", "tags": BRAKE,
     "recipe": [p("hardened_steel", 2), bush("tool_steel")],
     "data": {"weight": 0.45, "ads": add(0.035), "inaccuracy": x(1.1), "recoil": recoil(0.65, 0.7)}},
    {"id": "titanium_compensator", "name": "Titanium Compensator", "desc": "Light compensator for hip fire.",
     "base": "muzzle_compensator_trident", "color": "titanium", "page": "muzzles", "tags": ("muzzle_compensator", "muzzle"),
     "recipe": [p("titanium_carbide", 2), bush("titanium_carbide")],
     "data": {"weight": 0.05, "ads": add(0.0), "inaccuracy": x(0.7), "recoil": recoil(0.9, 0.55)}},
    {"id": "bronze_pistol_compensator", "name": "Bronze Pistol Compensator", "desc": "Keeps a sidearm on target.",
     "base": "muzzle_brake_timeless50", "color": "bronze", "page": "muzzles", "tags": ("pistol_compensator", "pistol_muzzle"),
     "recipe": [p("bronze", 2), bush("bronze")],
     "data": {"weight": 0.15, "ads": add(0.015), "recoil": recoil(0.8, 0.75), "inaccuracy": x(0.9)}},
    {"id": "bronze_skeet_choke", "name": "Bronze Skeet Choke", "desc": "Light choke: a tighter spread, hardly any kick.",
     "base": "muzzle_choke_sg", "color": "bronze", "page": "muzzles", "tags": ("muzzle_shotgun",),
     "recipe": [p("bronze", 2), bush("bronze")],
     "data": {"weight": 0.2, "ads": add(0.02), "inaccuracy": x(0.8), "aim_inaccuracy": x(0.8), "sneak_inaccuracy": x(0.8),
              "lie_inaccuracy": x(0.8), "recoil": recoil(1.0, 1.0)}},
    {"id": "titanium_full_choke", "name": "Titanium Full Choke", "desc": "The tightest choke: a narrow, long-reaching spread.",
     "base": "muzzle_choke_sg", "color": "titanium", "page": "muzzles", "tags": ("muzzle_shotgun",),
     "recipe": [p("titanium_carbide", 2), bush("titanium_carbide")],
     "data": {"weight": 0.3, "ads": add(0.05), "inaccuracy": x(0.4), "aim_inaccuracy": x(0.4), "sneak_inaccuracy": x(0.4),
              "lie_inaccuracy": x(0.4), "effective_range": x(1.3), "recoil": recoil(1.1, 1.1)}},
    # ---- magazines
    {"id": "cast_iron_drum_mag", "name": "Cast Iron Drum Magazine", "desc": "Holds the most rounds, slow to bring up.",
     "base": "extended_mag_3", "color": "cast_iron", "page": "mags", "tags": ("extended_mag",),
     "recipe": [p("cast_iron", 3), (_P + "springs/spring_steel", 2)],
     "data": {"weight": 1.3, "ads": add(0.09), "extended_mag_level": 3}},
    {"id": "bronze_quickdraw_mag", "name": "Bronze Quick-Draw Magazine", "desc": "A flared well for faster handling.",
     "base": "extended_mag_1", "color": "bronze", "page": "mags", "tags": ("extended_mag", "light_extended_mag"),
     "recipe": [p("bronze", 2), (_P + "springs/spring_steel", 1)],
     "data": {"weight": -0.1, "ads": add(-0.04), "extended_mag_level": 1}},
    {"id": "titanium_light_mag", "name": "Titanium Light Magazine", "desc": "More rounds for almost no weight.",
     "base": "extended_mag_2", "color": "titanium", "page": "mags", "tags": ("extended_mag", "light_extended_mag"),
     "recipe": [p("titanium_carbide", 2), (_P + "springs/spring_steel", 2)],
     "data": {"weight": 0.0, "ads": add(-0.01), "extended_mag_level": 2}},
    {"id": "hardened_shotgun_mag", "name": "Hardened Shell Tube", "desc": "The longest shell tube.",
     "base": "shotgun_extended_mag_3", "color": "hardened_steel", "page": "mags", "tags": ("shotgun_extended_mag",),
     "recipe": [p("hardened_steel", 2), rod("tool_steel", 2)],
     "data": {"weight": 0.5, "ads": add(0.02), "extended_mag_level": 3}},
    {"id": "titanium_sniper_mag", "name": "Titanium Sniper Magazine", "desc": "A deep, light box for a marksman's rifle.",
     "base": "sniper_extended_mag_3", "color": "titanium", "page": "mags", "tags": ("sniper_extended_mag",),
     "recipe": [p("titanium_carbide", 3), rod("titanium_carbide")],
     "data": {"weight": 0.5, "ads": add(0.035), "extended_mag_level": 3}},
    # ---- stocks
    {"id": "titanium_skeleton_stock", "name": "Titanium Skeleton Stock", "desc": "Barely there: aims and moves fast.",
     "base": "stock_ripstock", "color": "titanium", "page": "stocks", "tags": ("stock",),
     "recipe": [p("titanium_carbide", 1), rod("titanium_carbide", 2)],
     "data": {"weight": -0.4, "ads": add(-0.035), "aim_inaccuracy": x(1.1), "recoil": recoil(0.95, 0.95)}},
    {"id": "cast_iron_bulwark_stock", "name": "Cast Iron Bulwark Stock", "desc": "Heavy, steady, and a fine club.",
     "base": "stock_heavy_ctr", "color": "cast_iron", "page": "stocks", "tags": ("stock",),
     "recipe": [p("cast_iron", 4), rod("steel", 2)],
     "data": {"weight": 1.6, "ads": add(0.07), "recoil": recoil(0.6, 0.55)},
     "melee": {"distance": 2, "range_angle": 40, "cooldown": 0.3, "damage": 9, "knockback": 1.0, "prep": 0.2}},
    {"id": "tool_steel_marksman_stock", "name": "Tool-Steel Marksman Stock", "desc": "Cheek weld for long shots.",
     "base": "stock_psg", "color": "tool_steel", "page": "stocks", "tags": ("stock_sniper", "stock"),
     "recipe": [p("tool_steel", 3), rod("tool_steel")],
     "data": {"weight": 0.7, "ads": add(0.04), "aim_inaccuracy": x(0.65), "head_shot": add(0.2), "recoil": recoil(0.8, 0.75)}},
    # ---- foregrips and hand stops
    {"id": "bronze_hand_stop", "name": "Bronze Hand Stop", "desc": "A small stop that lets you aim quickly.",
     "base": "grip_magpul_afg", "color": "bronze", "page": "grips", "tags": ("grip_afg", "grip"),
     "recipe": [p("bronze", 1), rod("wrought_iron")],
     "data": {"weight": -0.1, "ads": add(-0.02), "recoil": recoil(1.0, 0.9)}},
    {"id": "hardened_hand_stop", "name": "Hardened Hand Stop", "desc": "A firm stop that stops the muzzle wandering.",
     "base": "grip_se_5", "color": "hardened_steel", "page": "grips", "tags": ("grip_afg", "grip"),
     "recipe": [p("hardened_steel", 2), rod("tool_steel")],
     "data": {"weight": 0.1, "ads": add(-0.015), "recoil": recoil(0.9, 0.65), "inaccuracy": x(0.85)}},
    {"id": "tool_steel_stubby_grip", "name": "Tool-Steel Stubby Grip", "desc": "Short grip for hip fire on the move.",
     "base": "grip_td", "color": "tool_steel", "page": "grips", "tags": ("grip_vertical", "grip"),
     "recipe": [p("tool_steel", 2), bush("tool_steel")],
     "data": {"weight": 0.05, "inaccuracy": x(0.7), "aim_inaccuracy": x(0.85), "recoil": recoil(0.9, 0.9)}},
    {"id": "titanium_vertical_grip", "name": "Titanium Vertical Grip", "desc": "Light grip that holds the muzzle down.",
     "base": "grip_vertical_talon", "color": "titanium", "page": "grips", "tags": ("grip_vertical", "grip"),
     "recipe": [p("titanium_carbide", 2), bush("titanium_carbide")],
     "data": {"weight": 0.1, "aim_inaccuracy": x(0.75), "recoil": recoil(0.65, 0.85)}},
    # ---- gadgets (laser slot)
    {"id": "bronze_rangefinder", "name": "Bronze Rangefinder", "desc": "Shows the distance to your target while aiming.",
     "base": "laser_peq15", "color": "bronze", "page": "designators", "tags": LASER, "gadget": "rangefinder",
     "recipe": [p("bronze", 2), ("create:precision_mechanism", 1), ("minecraft:amethyst_shard", 2)], "data": {}},
    {"id": "red_alloy_target_designator", "name": "Red-Alloy Target Designator", "desc": "The mob you aim at glows.",
     "base": "laser_lopro", "color": "red_alloy", "page": "designators", "tags": LASER, "gadget": "designator",
     "recipe": [p("red_alloy", 2), (_P + "wires/red_alloy", 2), ("minecraft:glowstone_dust", 4)], "data": {}},
    # ---- vision scopes
    {"id": "titanium_thermal_scope", "name": "Titanium Thermal Scope", "desc": "Sees body heat.",
     "base": "scope_reap_ir", "color": "titanium", "page": "optics", "tags": SCOPE, "vision": "THERMAL_WHITE_HOT",
     "recipe": [p("titanium_carbide", 2), (_M + "thermal_mechanism", 1), ("minecraft:tinted_glass", 2)], "data": {}},
    {"id": "bronze_night_vision_scope", "name": "Bronze Night-Vision Scope", "desc": "Turns night into a green day.",
     "base": "scope_acog_ta31", "color": "bronze", "page": "optics", "tags": SCOPE, "vision": "NIGHT_VISION_GREEN",
     "recipe": [p("bronze", 3), ("minecraft:golden_carrot", 2), ("minecraft:tinted_glass", 2)], "data": {}},
    # ---- salvage
    {"id": "red_alloy_magnet_grip", "name": "Red-Alloy Magnet Grip", "desc": "Pulls in drops while you hold the gun.",
     "base": "grip_vertical_military", "color": "red_alloy", "page": "salvage", "tags": ("grip_vertical", "grip"),
     "gadget": "magnet", "recipe": [p("red_alloy", 2), (_P + "wires/red_alloy", 4), p("steel", 1)],
     "data": {"weight": 0.6, "ads": add(0.03)}},
    {"id": "bronze_brass_catcher", "name": "Bronze Brass Catcher", "desc": "Saves some of your casings.",
     "base": "laser_peq6", "color": "bronze", "page": "salvage", "tags": LASER, "gadget": "brass",
     "display": {"laser": NO_BEAM}, "recipe": [p("bronze", 3), ("create:brass_funnel", 1), ("minecraft:leather", 2)],
     "data": {"weight": 0.2, "ads": add(0.01)}},
    # ---- on-hit muzzles
    {"id": "cryosteel_frost_muzzle", "name": "Cryosteel Frost Muzzle", "desc": "Every hit chills.",
     "base": "muzzle_brake_pioneer", "color": "frost", "page": "hit_muzzles", "tags": HIT_MUZZLE,
     "hit": {"freeze": 140, "effects": [("slowness", 3, 2)]},
     "recipe": [p("cryosteel", 2), bush("cryosteel"), ("minecraft:blue_ice", 2)],
     "data": {"weight": 0.45, "ads": add(0.03)}},
    {"id": "red_alloy_shock_muzzle", "name": "Red-Alloy Shock Muzzle", "desc": "Hits stun and arc to nearby mobs.",
     "base": "muzzle_compensator_trident", "color": "shock", "page": "hit_muzzles", "tags": HIT_MUZZLE,
     "hit": {"arc": (2.0, 4, 2), "effects": [("slowness", 1, 3)]},
     "recipe": [p("red_alloy", 3), (_P + "wires/red_alloy", 4), rod("steel")],
     "data": {"weight": 0.45, "ads": add(0.035)}},
    # ---- dot sights
    {"id": "bronze_dot_sight", "name": "Bronze Dot Sight", "desc": "A simple red dot.",
     "base": "sight_rmr_dot", "color": "bronze", "page": "dot_sights", "tags": ("scope_sight", "scope"),
     "recipe": [p("bronze", 2), ("minecraft:glass_pane", 2), ("minecraft:redstone", 2)],
     "data": {"weight": 0.1, "ads": add(-0.005)}},
    {"id": "steel_holo_sight", "name": "Steel Holographic Sight", "desc": "A wide, clear window.",
     "base": "sight_uh1", "color": "steel", "page": "dot_sights", "tags": ("scope_sight", "scope"),
     "recipe": [p("steel", 2), ("minecraft:tinted_glass", 2), ("minecraft:redstone", 4)],
     "data": {"weight": 0.3, "ads": add(0.015), "aim_inaccuracy": x(0.8)}},
    {"id": "red_alloy_quick_sight", "name": "Red-Alloy Quick Sight", "desc": "A bright dot that settles fast.",
     "base": "sight_552", "color": "red_alloy", "page": "dot_sights", "tags": ("scope_sight", "scope"),
     "recipe": [p("red_alloy", 2), (_P + "wires/red_alloy", 2), ("minecraft:tinted_glass", 2)],
     "data": {"weight": 0.2, "ads": add(-0.015), "aim_inaccuracy": x(0.85)}},
    {"id": "titanium_micro_dot", "name": "Titanium Micro Dot", "desc": "Light as a feather.",
     "base": "sight_t2", "color": "titanium", "page": "dot_sights", "tags": ("scope_sight", "scope"),
     "recipe": [p("titanium_carbide", 2), ("minecraft:tinted_glass", 2), ("minecraft:glowstone_dust", 2)],
     "data": {"weight": 0.05, "ads": add(-0.02), "aim_inaccuracy": x(0.75)}},
    # ---- scopes
    {"id": "bronze_2x_scope", "name": "Bronze 2x Scope", "desc": "Double the reach of your eye.",
     "base": "scope_retro_2x", "color": "bronze", "page": "scopes", "tags": SCOPE,
     "recipe": [p("bronze", 2), ("minecraft:spyglass", 1)],
     "data": {"weight": 1.2, "ads_addend": None, "ads": add(0.02)}},
    {"id": "titanium_2x_scope", "name": "Titanium 2x Scope", "desc": "A light, fast 2x.",
     "base": "scope_retro_2x", "color": "titanium", "page": "scopes", "tags": SCOPE,
     "recipe": [p("titanium_carbide", 2), ("minecraft:spyglass", 1), ("minecraft:tinted_glass", 1)],
     "data": {"weight": 0.6, "ads_addend": None, "ads": add(0.0), "aim_inaccuracy": x(0.85)}},
    {"id": "steel_4x_scope", "name": "Steel 4x Scope", "desc": "The all-round scope.",
     "base": "scope_acog_ta31", "color": "steel", "page": "scopes", "tags": SCOPE,
     "recipe": [p("steel", 3), ("minecraft:spyglass", 1), ("minecraft:tinted_glass", 2)],
     "data": {"weight": 1.3, "ads_addend": None, "ads": add(0.04), "aim_inaccuracy": x(0.85)}},
    {"id": "blazesteel_4x_scope", "name": "Blazesteel 4x Scope", "desc": "Stays on target.",
     "base": "scope_elcan_4x", "color": "blazesteel", "page": "scopes", "tags": SCOPE,
     "recipe": [p("blazesteel", 2), ("minecraft:spyglass", 1), ("minecraft:tinted_glass", 2)],
     "data": {"weight": 1.1, "ads_addend": None, "ads": add(0.025), "aim_inaccuracy": x(0.7)}},
    {"id": "hardened_steel_8x_scope", "name": "Hardened-Steel 8x Scope", "desc": "For long shots.",
     "base": "scope_standard_8x", "color": "hardened_steel", "page": "scopes", "tags": SCOPE,
     "recipe": [p("hardened_steel", 3), ("minecraft:spyglass", 2), ("minecraft:tinted_glass", 2)],
     "data": {"weight": 2.0, "ads_addend": None, "ads": add(0.08), "aim_inaccuracy": x(0.8)}},
    {"id": "cryosteel_8x_scope", "name": "Cryosteel 8x Scope", "desc": "Steady as ice.",
     "base": "scope_standard_8x", "color": "cryosteel", "page": "scopes", "tags": SCOPE,
     "recipe": [p("cryosteel", 2), ("minecraft:spyglass", 2), ("minecraft:tinted_glass", 2)],
     "data": {"weight": 1.5, "ads_addend": None, "ads": add(0.055), "aim_inaccuracy": x(0.6)}},
    # ---- lasers
    {"id": "bronze_green_laser", "name": "Bronze Green Laser", "desc": "A short green beam.",
     "base": "laser_compact", "color": "bronze", "page": "lasers", "tags": LASER,
     "recipe": [p("bronze", 2), ("minecraft:emerald", 1), ("minecraft:redstone", 4)], "display": {"laser": {"default_color": "0x40FF60", "can_edit": True, "length": 30}},
     "data": {"weight": 0.1, "inaccuracy": x(0.85)}},
    {"id": "red_alloy_red_laser", "name": "Red-Alloy Red Laser", "desc": "A bright red beam.",
     "base": "laser_peq15", "color": "red_alloy", "page": "lasers", "tags": LASER,
     "recipe": [p("red_alloy", 2), ("minecraft:redstone_block", 1), ("minecraft:glass_pane", 1)], "display": {"laser": {"default_color": "0xFF3030", "can_edit": True, "length": 60}},
     "data": {"weight": 0.2, "inaccuracy": x(0.75)}},
    {"id": "steel_blue_laser", "name": "Steel Blue Laser", "desc": "A long blue beam.",
     "base": "laser_lopro", "color": "steel", "page": "lasers", "tags": LASER,
     "recipe": [p("steel", 2), ("minecraft:lapis_lazuli", 4), ("minecraft:amethyst_shard", 2)], "display": {"laser": {"default_color": "0x3080FF", "can_edit": True, "length": 90}},
     "data": {"weight": 0.25, "inaccuracy": x(0.65), "ads": add(-0.01)}},
    {"id": "titanium_violet_laser", "name": "Titanium Violet Laser", "desc": "The sharpest beam there is.",
     "base": "laser_ngal", "color": "titanium", "page": "lasers", "tags": LASER,
     "recipe": [p("titanium_carbide", 2), ("minecraft:amethyst_shard", 4), ("create:precision_mechanism", 1)], "display": {"laser": {"default_color": "0xB050FF", "can_edit": True, "length": 130}},
     "data": {"weight": 0.2, "inaccuracy": x(0.55), "ads": add(-0.02)}},
    # ---- loot only
    {"id": "legion_marksman_scope", "name": "Legion Marksman Scope", "desc": "Issued to the Legion's best.",
     "base": "scope_mk5hd", "color": "pewter", "page": "finds", "tags": SCOPE,
     "recipe": None,
     "data": {"weight": 1.0, "ads_addend": None, "ads": add(0.02), "aim_inaccuracy": x(0.55)}},
    {"id": "warlord_reflex_sight", "name": "Warlord's Reflex Sight", "desc": "Gilded, and very quick.",
     "base": "sight_exp3", "color": "gold", "page": "finds", "tags": ("scope_sight", "scope"),
     "recipe": None,
     "data": {"weight": 0.05, "ads": add(-0.03), "aim_inaccuracy": x(0.65)}},
    {"id": "sentinel_laser", "name": "Sentinel Laser", "desc": "Old copper, a teal beam.",
     "base": "laser_peq15", "color": "verdigris", "page": "finds", "tags": LASER,
     "recipe": None, "display": {"laser": {"default_color": "0x40E0C0", "can_edit": True, "length": 120}},
     "data": {"weight": 0.15, "inaccuracy": x(0.55), "ads": add(-0.02)}},
    {"id": "dreadnought_compensator", "name": "Dreadnought Compensator", "desc": "Salvaged from a fallen airship.",
     "base": "muzzle_compensator_trident", "color": "cerakote", "page": "finds", "tags": HIT_MUZZLE,
     "recipe": None,
     "data": {"weight": 0.3, "recoil": recoil(0.55, 0.55), "inaccuracy": x(0.8)}},
    {"id": "overseers_stock", "name": "Overseer's Stock", "desc": "Built for someone who never missed.",
     "base": "stock_tactical_ar", "color": "desert", "page": "finds", "tags": ("stock",),
     "recipe": None,
     "data": {"weight": 0.3, "ads": add(-0.03), "recoil": recoil(0.65, 0.7), "aim_inaccuracy": x(0.8)}},
    # ---- Dread Trials II chat 4: dropped by Dread champions
    {"id": "reaver_bayonet", "name": "Reaver's Bayonet", "desc": "A champion's blade. Its cuts wither.",
     "base": "bayonet_m9", "color": "dreadite", "page": "champions", "tags": BAYONET, "recipe": None,
     "melee": {"distance": 3.0, "range_angle": 40, "cooldown": 0.6, "damage": 9, "knockback": 0.6, "prep": 0.1},
     "effects": [("wither", 4, 2)], "data": {"weight": 0.4}},
    {"id": "hexer_laser", "name": "Hexer's Eye", "desc": "A violet beam that marks what you look at.",
     "base": "laser_peq15", "color": "dreadite", "page": "champions", "tags": LASER, "recipe": None, "gadget": "designator",
     "display": {"laser": {"default_color": "0xB060FF", "can_edit": True, "length": 120}},
     "data": {"weight": 0.15, "inaccuracy": x(0.6), "ads": add(-0.03)}},
    {"id": "gaolers_muzzle", "name": "Gaoler's Muzzle", "desc": "Shots drag at what they hit.",
     "base": "muzzle_brake_pioneer", "color": "dreadite", "page": "champions", "tags": HIT_MUZZLE, "recipe": None,
     "hit": {"effects": [("slowness", 2, 3)]},
     "data": {"weight": 0.3, "recoil": recoil(0.7, 0.7)}},
    {"id": "warlord_compensator", "name": "Warlord's Compensator", "desc": "Heavy steel that pins what it hits.",
     "base": "muzzle_compensator_trident", "color": "desert", "page": "hit_muzzles", "tags": HIT_MUZZLE, "recipe": None,
     "hit": {"effects": [("slowness", 2, 2), ("glowing", 4, 1)]}, "data": {"weight": 0.3}},
    # Village Siege II chat 4
    {"id": "usurper_brake", "name": "Usurper's Brake", "desc": "A gilded brake that saps the strength of what it hits.",
     "base": "muzzle_compensator_trident", "color": "desert", "page": "hit_muzzles", "tags": HIT_MUZZLE,
     "recipe": [(_M + "usurpers_sigil", 1), p("steel", 2), bush("bronze", 1)],
     "hit": {"effects": [("weakness", 4, 0), ("glowing", 4, 0)]}, "data": {"weight": 0.3, "recoil": recoil(0.8, 0.8)}},
    # ---- Dread Trials III chat 2
    {"id": "dreadnight_sight", "name": "Dreadnight Scope", "desc": "Sees what hides in the dark.",
     "base": "scope_standard_8x", "color": {"color": "dreadite", "pattern": "splinter", "second": (232, 190, 255)}, "page": "dread",
     "tags": SCOPE, "vision": "NIGHT_VISION_WHITE", "recipe": [(_P + "plates/dreadite", 3), ("minecraft:spyglass", 1)],
     "data": {"weight": 0.4, "ads": add(0.02)}},
    {"id": "banishers_brake", "name": "Banisher's Brake", "desc": "Shots sap the strength of what they hit.",
     "base": "muzzle_brake_pioneer", "color": {"color": "dreadite", "pattern": "bands", "second": (240, 220, 140)}, "page": "dread",
     "tags": HIT_MUZZLE, "recipe": [(_P + "plates/dreadite", 2), (_P + "rods/dreadite", 1), (_M + "dread_splinter", 2)],
     "hit": {"effects": [("weakness", 4, 2), ("glowing", 4, 1)]}, "data": {"weight": 0.3, "recoil": recoil(0.75, 0.75)}},
    {"id": "gloam_bayonet", "name": "Gloam Bayonet", "desc": "A blade of twilight. Its cuts slow.",
     "base": "bayonet_m9", "color": {"color": "dreadite", "pattern": "stripes", "second": (150, 190, 255)}, "page": "dread",
     "tags": BAYONET, "recipe": [(_P + "plates/dreadite", 3), (_M + "dread_splinter", 1)],
     "melee": {"distance": 3.0, "range_angle": 40, "cooldown": 0.6, "damage": 10, "knockback": 0.6, "prep": 0.1},
     "effects": [("slowness", 4, 2)], "data": {"weight": 0.4}},
]
