"""What each sigil does once socketed into Dreadite gear (dread/DreadSigils says which gear takes which). Read by
tools/tables/item_hooks.py: after editing run that. The items are items_table.py lines, the text is gen_dread.py's."""

SIGILS = {
    # swords and axes
    "embers": {"hit": [("fire", 4)]},
    "frost": {"hit": [("effect", "minecraft:slowness", 3, 1), ("chance", 0.2, [("chill", 3)])]},
    "leech": {"kill": [("heal", 4)]},
    "storm": {"hit": [("chance", 0.3, [("arc", 5, 4, 3)])]},
    # armor
    "bulwark": {"hurt": [("chance", 0.3, [("knock", "away", 1.2)])]},
    "vigor": {"worn": [("self_effect", "minecraft:regeneration", 3, 0)]},
    "swiftness": {"worn": [("self_effect", "minecraft:speed", 3, 0)]},
    # pickaxes, shovels, hoes and axes
    "delving": {"held": [("self_effect", "minecraft:haste", 3, 1)]},
}
