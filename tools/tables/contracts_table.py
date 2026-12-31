"""
Freight Office contracts and voucher exchange offers, one entry each: run tools/tables/gen_contracts.py after editing.

A CONTRACTS entry is a dict:
  id          "mason_guild"
  title       "Mason's Guild"
  level       1 to 5 (the reputation level that sees it)
  items       ["64x minecraft:bricks", "32x #minecraft:stone_bricks"]   (specs: tables_common.py; a bare id is ours)
  fluids      [("minecraft:water", 8000)]                              (items, fluids or both)
  vouchers, reputation
Optional: weight (default 1: how often it is offered), time (rush: seconds to fill it once taken), standing (True: restarts when
filled, one reward per round), courier (blocks: a Sealed Crate to carry that far to a Delivery Dock; no items needed), freight (True: only an Intermodal
Terminal takes the clipboard)

An EXCHANGE entry: {"id": "clock", "item": "minecraft:clock", "count": 1, "cost": 5, "level": 2}. Vanilla comforts and decoration
only: no metal and nothing gated (checked).

The contracts and offers that shipped with Supply Chain are written by tools/supply/gen_supply_chat6.py, not from here.
"""

CONTRACTS = [
    {"id": "pearl_merchant", "title": "Pearl Merchant", "level": 3, "items": ["4x pearl", "black_pearl"], "vouchers": 22, "reputation": 9},
    {"id": "coin_collector", "title": "Coin Collector", "level": 1, "items": ["8x old_coin"], "vouchers": 6, "reputation": 3},
    {"id": "silver_collector", "title": "Silver Cabinet", "level": 2, "items": ["4x silver_coin"], "vouchers": 8, "reputation": 4},
    {"id": "natural_history", "title": "Natural History Society", "level": 2, "items": ["ammonite_fossil", "trilobite_fossil", "2x fern_fossil"], "vouchers": 10, "reputation": 5},
    {"id": "antiquarian", "title": "The Antiquarian", "level": 3, "items": ["2x clay_idol", "crown_coin"], "vouchers": 18, "reputation": 8},
    {"id": "royal_museum", "title": "Royal Museum", "level": 4, "items": ["rune_tablet", "2x raptor_bone"], "vouchers": 40, "reputation": 14},
    # Rail freight: bulk loads that only an Intermodal Terminal takes (fill it by train, funnels, trolleys or pipes).
    {"id": "rail_timber", "title": "Timber Trainload", "level": 3, "items": ["512x #minecraft:logs"], "vouchers": 32, "reputation": 55, "freight": True},
    {"id": "rail_stone", "title": "Ballast Trainload", "level": 3, "items": ["1024x minecraft:cobblestone", "512x minecraft:gravel"], "vouchers": 36, "reputation": 60, "freight": True},
    {"id": "rail_harvest", "title": "Harvest Trainload", "level": 4, "items": ["768x minecraft:wheat", "256x minecraft:potato", "256x minecraft:carrot"], "vouchers": 48, "reputation": 90, "freight": True},
    {"id": "rail_tankers", "title": "Tank Wagons", "level": 4, "fluids": [("minecraft:water", 128000), ("minecraft:lava", 32000)], "vouchers": 50, "reputation": 90, "freight": True},
    {"id": "rail_industry", "title": "Industry Trainload", "level": 5, "items": ["128x create:brass_casing", "256x create:iron_sheet", "512x minecraft:coal"], "vouchers": 80, "reputation": 150, "freight": True},
    # Courier runs: carry a Sealed Crate.
    {"id": "parcel_run", "title": "Parcel Run", "level": 1, "vouchers": 4, "reputation": 10, "courier": 300},
    {"id": "county_courier", "title": "County Courier", "level": 2, "vouchers": 10, "reputation": 20, "courier": 1000},
    {"id": "long_haul", "title": "Long Haul", "level": 4, "vouchers": 30, "reputation": 60, "courier": 4000, "time": 2400},
    # Rush orders: a time limit, better pay.
    {"id": "rush_breakfast", "title": "Rush Breakfast", "level": 1, "items": ["32x minecraft:bread", "16x minecraft:cooked_chicken"], "vouchers": 8, "reputation": 14, "time": 600},
    {"id": "rush_repairs", "title": "Rush Repairs", "level": 2, "items": ["64x minecraft:stone_bricks", "32x minecraft:glass"], "vouchers": 18, "reputation": 28, "time": 900},
    {"id": "rush_gearbox", "title": "Rush Gearbox", "level": 3, "items": ["64x create:cogwheel", "32x create:large_cogwheel"], "vouchers": 30, "reputation": 45, "time": 1200},
    # Standing contracts: they start over when filled.
    {"id": "standing_grain", "title": "Standing Grain Order", "level": 2, "items": ["128x minecraft:wheat"], "vouchers": 6, "reputation": 8, "standing": True},
    {"id": "standing_timber", "title": "Standing Timber Order", "level": 2, "items": ["128x #minecraft:logs"], "vouchers": 6, "reputation": 8, "standing": True},
    {"id": "standing_stone", "title": "Standing Stone Order", "level": 3, "items": ["256x minecraft:cobblestone"], "vouchers": 8, "reputation": 10, "standing": True},
    # Industry and bulk fluids.
    {"id": "boiler_works", "title": "Boiler Works", "level": 3, "items": ["16x createevenmorerecipes:cast_iron_ingot", "64x minecraft:coal"], "vouchers": 24, "reputation": 40},
    {"id": "bronze_fittings", "title": "Bronze Fittings", "level": 3, "items": ["32x #createevenmorerecipes:gated/ingots/bronze"], "vouchers": 22, "reputation": 40},
    {"id": "mill_supply", "title": "Mill Supply", "level": 2, "items": ["64x createevenmorerecipes:white_flour"], "vouchers": 10, "reputation": 20},
    {"id": "gasket_order", "title": "Gasket Order", "level": 3, "items": ["32x createevenmorerecipes:rubber"], "vouchers": 18, "reputation": 32},
    {"id": "bolted_frames", "title": "Bolted Frames", "level": 4, "items": ["64x createevenmorerecipes:wrought_iron_bolts"], "vouchers": 32, "reputation": 60},
    {"id": "diesel_depot", "title": "Diesel Depot", "level": 4, "fluids": [("createevenmorerecipes:diesel", 16000)], "vouchers": 30, "reputation": 55},
    {"id": "fuel_blend", "title": "Fuel Blend", "level": 4, "fluids": [("createevenmorerecipes:ethanol", 16000), ("createevenmorerecipes:biodiesel", 8000)], "vouchers": 32, "reputation": 60},
    {"id": "refinery_bulk", "title": "Bulk Lubricant", "level": 5, "fluids": [("createevenmorerecipes:synthetic_lubricant", 24000)], "vouchers": 50, "reputation": 100},
    {"id": "harbour_water", "title": "Harbour Water", "level": 3, "fluids": [("minecraft:water", 64000)], "vouchers": 20, "reputation": 36},
    # Dread bounties (Dread Trials II chat 4): trophies and sigils for vouchers.
    {"id": "bounty_champions", "title": "Bounty: Champions", "level": 3, "items": ["2x champion_sigil"], "vouchers": 24, "reputation": 40},
    {"id": "bounty_guardian", "title": "Bounty: The Guardian", "level": 3, "items": ["guardian_skull"], "vouchers": 30, "reputation": 50},
    {"id": "bounty_warden", "title": "Bounty: The Chain Warden", "level": 4, "items": ["warden_shackle"], "vouchers": 36, "reputation": 60},
    {"id": "bounty_sovereign", "title": "Bounty: The Sovereign", "level": 5, "items": ["sovereign_crown"], "vouchers": 64, "reputation": 120},
    {"id": "bounty_ascended", "title": "Bounty: The Ascended", "level": 5, "items": ["ascended_halo"], "vouchers": 64, "reputation": 120},
    # Diner orders (Culinary III): dishes for vouchers.
    {'id': 'diner_lunch', 'title': 'Diner Lunch Order', 'level': 1, 'items': ['4x schnitzel', '4x yakitori', '4x salsa'], 'vouchers': 14, 'reputation': 20},
    {'id': 'diner_brunch', 'title': 'Sunday Brunch', 'level': 2, 'items': ['8x onsen_egg', '4x french_onion_soup'], 'vouchers': 18, 'reputation': 26},
    {'id': 'diner_noodle', 'title': 'Noodle Night', 'level': 2, 'items': ['4x tonkotsu_ramen', '4x beef_pho', '4x kitsune_udon'], 'vouchers': 22, 'reputation': 32},
    {'id': 'diner_melts', 'title': 'Melt Counter', 'level': 2, 'items': ['6x patty_melt', '6x tuna_melt', '6x mac_and_cheese'], 'vouchers': 22, 'reputation': 32},
    {'id': 'diner_supper', 'title': 'Supper Club', 'level': 3, 'items': ['4x sous_vide_steak', '4x potato_gratin', '4x chicken_confit'], 'vouchers': 28, 'reputation': 44},
    {'id': 'diner_banquet', 'title': 'Banquet Booking', 'level': 3, 'items': ['2x whole_roast', '2x seafood_tower'], 'vouchers': 36, 'reputation': 56},
    {'id': 'diner_catering', 'title': 'Catering Van', 'level': 4, 'items': ['8x mixed_grill_platter', '8x bistro_platter'], 'vouchers': 48, 'reputation': 80},
    # Dread Trials III chat 3: incursion bounties and warding orders
    {"id": "bounty_splinters", "title": "Bounty: Rift Splinters", "level": 2, "items": ["16x dread_splinter"], "vouchers": 16, "reputation": 24},
    {"id": "bounty_howlers", "title": "Bounty: Howlers", "level": 3, "items": ["3x howler_horn"], "vouchers": 26, "reputation": 44},
    {"id": "bounty_idol", "title": "Bounty: The Hollow Idol", "level": 4, "items": ["hollow_idol"], "vouchers": 40, "reputation": 70},
    {"id": "standing_warding", "title": "Standing Warding Order", "level": 2, "items": ["32x warding_herb"], "vouchers": 8, "reputation": 10, "standing": True},
    {"id": "warding_rations", "title": "Warding Rations", "level": 3, "items": ["8x warding_bread", "4x warding_broth"], "vouchers": 24, "reputation": 36},
]

EXCHANGE = [
    {"id": "ward_candles", "item": "minecraft:purple_candle", "count": 4, "cost": 4, "level": 1},
    {"id": "ward_glass", "item": "minecraft:purple_stained_glass", "count": 8, "cost": 5, "level": 2},
    {"id": "ward_obsidian", "item": "minecraft:crying_obsidian", "count": 2, "cost": 10, "level": 3},
]
