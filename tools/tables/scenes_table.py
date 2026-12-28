"""
Ponder scenes of anything, step by step, one entry each; run tools/tables/gen_machine_ponder.py after editing. A single-block Workshop
machine has a ready scene in ponder_table.py; machines, engines, sensors, towers, trolley parts, plates, networks, instruments, farm
machines and drives from the tables have theirs without an entry ("ponder": False on the table line turns it off).

An entry is a dict:
  id        name of the scene, not used by another
  title     "Filling a tank with a hose"
  for       [ids] of the blocks and items that show it (ours)
  build     {(x, y, z): "block id"} or {(x, y, z): ("block id", {"facing": "north"})}; a pair of corners ((x, y, z), (x, y, z)) as
            the key fills that box; the checkered plate is y = 0, 5 by 5 from (0, 0, 0)
  steps     a list, in order:
    ("show", where[, "up"])              appears, moving down (or up north east south west). `where`: (x, y, z), or two corners ((..), (..))
    ("hide", where[, "up"])              goes away
    ("layers", ((..), (..))[, ticks])    a box appears layer by layer from the bottom (8 ticks apart)
    ("highlight", where[, "green"[, "Words."]])   outlines it, with a text if given
    ("text", (x, y, z), "Words."[, "red" | "green" | "blue" | "fast" | "input" | "output"])     points at the block and waits until it is read
    ("wait", ticks)
    ("spin", where, rpm)                 turns kinetic blocks; 0 stops them
    ("click", (x, y, z), "item id"[, "left"])     a click with an item
    ("set", (x, y, z), {"lit": True})    properties, named as in its blockstate file
    ("swap", (x, y, z), "block id"[, {...}])
    ("tank", (x, y, z), ("water id", 4000))       fills a Create Fluid Tank
    ("drop", (x, y, z), "item id")       an item falls onto the block
    ("signal", where)                    turns redstone on or off (levers, dust, lamps)
Optional:
  size      5 (default): the plate's width; up to 15 (above 9 the camera zooms out)

Example:
  {"id": "relic_case_showing", "title": "Showing finds in the Relic Case", "for": ["relic_case"], "build": {(2, 1, 2): ("relic_case", {"facing": "north"})},
   "steps": [("show", (2, 1, 2)), ("text", (2, 1, 2), "The Relic Case shows four finds."), ("click", (2, 1, 2), "minecraft:emerald")]},

By hand: moving contraptions, trains, camera moves, items on belts.
"""

SCENES = [
    # Supply Chain (chat 10)
    {'id': 'supply_fluid_stock', 'title': 'Fluids as network stock', 'for': ['fluid_stock_link', 'compressed_fluid_stock_link', 'tank_farm_board'], 'build': {(1, 1, 2): 'create:fluid_tank', (3, 1, 2): ('tank_farm_board', {'facing': 'north'})}, 'steps': [('show', (1, 1, 2)), ('tank', (1, 1, 2), ('minecraft:water', 4000)), ('text', (1, 1, 2), 'Put a Fluid Packager on the tank and a Fluid Stock Link on the packager.', 'input'), ('text', (1, 1, 2), 'The Stock Keeper then shows the fluid, and orders arrive in canisters.'), ('show', (3, 1, 2)), ('text', (3, 1, 2), 'A Tank Farm Board totals every fluid of the network.', 'green')]},
    {'id': 'supply_dispensing_tap', 'title': 'Filling containers from the network', 'for': ['dispensing_tap', 'compressed_dispensing_tap', 'fluid_marker'], 'build': {(2, 1, 2): ('dispensing_tap', {'facing': 'north'})}, 'steps': [('show', (2, 1, 2)), ('text', (2, 1, 2), 'Tune it to a network by clicking a stock link with the item first.'), ('click', (2, 1, 2), 'minecraft:bucket'), ('text', (2, 1, 2), "A held container is filled straight from the network's tanks.", 'green'), ('text', (2, 1, 2), 'A Fluid Marker picks which fluid it gives.')]},
    {'id': 'supply_tracking', 'title': 'Following packages', 'for': ['scan_post', 'lost_package_office', 'tracking_tablet'], 'build': {(1, 1, 2): ('scan_post', {'facing': 'north'}), (3, 1, 2): ('lost_package_office', {'facing': 'north'})}, 'steps': [('show', (1, 1, 2)), ('text', (1, 1, 2), 'Packages get a tracking number. A Scan Post adds each one passing it to the history.'), ('text', (1, 1, 2), 'The Tracking Tablet lists where every package has been.', 'blue'), ('show', (3, 1, 2)), ('text', (3, 1, 2), 'A Lost Package Office collects the ones that never arrived.', 'green')]},
    {'id': 'supply_control', 'title': 'Running the stock from one place', 'for': ['network_monitor', 'stock_alarm_panel', 'order_scheduler', 'network_remote'], 'build': {(0, 1, 2): 'network_monitor', (2, 1, 2): ('stock_alarm_panel', {'facing': 'north'}), (4, 1, 2): ('order_scheduler', {'facing': 'north'})}, 'steps': [('show', (0, 1, 2)), ('text', (0, 1, 2), 'The Network Monitor shows stock and a graph of its use.'), ('show', (2, 1, 2)), ('text', (2, 1, 2), 'A Stock Alarm Panel gives redstone when an item leaves its range.', 'red'), ('show', (4, 1, 2)), ('text', (4, 1, 2), 'An Order Scheduler sends the same order on a timer or a pulse.', 'green')]},
    {'id': 'supply_contracts', 'title': 'Freight contracts', 'for': ['freight_office', 'steel_freight_office', 'titanium_freight_office', 'delivery_dock', 'compressed_delivery_dock', 'contract_board', 'contract_clipboard', 'freight_voucher'], 'build': {(0, 1, 2): ('freight_office', {'facing': 'north'}), (2, 1, 2): ('delivery_dock', {'facing': 'north'}), (4, 1, 2): ('contract_board', {'facing': 'north'})}, 'steps': [('show', (0, 1, 2)), ('text', (0, 1, 2), 'Take a contract at the Freight Office. You get a clipboard.'), ('show', (2, 1, 2)), ('click', (2, 1, 2), 'createevenmorerecipes:contract_clipboard'), ('text', (2, 1, 2), 'Put the clipboard in a Delivery Dock, then fill it by hand, funnel or pipe.', 'input'), ('text', (2, 1, 2), 'Paid vouchers wait in the dock. The office exchanges them.', 'output'), ('show', (4, 1, 2)), ('text', (4, 1, 2), 'A Contract Board shows your open contracts.'), ('text', (0, 1, 2), 'Steel and Titanium offices offer more and pay better.', 'green')]},
    {'id': 'supply_player_orders', 'title': 'Orders between players', 'for': ['player_order_board', 'company_ledger'], 'build': {(1, 1, 2): ('player_order_board', {'facing': 'north'}), (3, 1, 2): ('company_ledger', {'facing': 'north'})}, 'steps': [('show', (1, 1, 2)), ('text', (1, 1, 2), 'Click the upper half with items to ask for them, the lower tray to put up payment.'), ('text', (1, 1, 2), 'Another player sneaks with an empty hand to take the job, then delivers.', 'input'), ('text', (1, 1, 2), 'You collect the goods and they collect the payment.', 'output'), ('show', (3, 1, 2)), ('text', (3, 1, 2), 'The Company Ledger ranks everyone by reputation.', 'green')]},
    {'id': 'supply_intermodal', 'title': 'Rail freight', 'for': ['intermodal_terminal'], 'build': {((1, 0, 1), (3, 0, 3)): 'create:industrial_iron_block', (2, 1, 2): ('intermodal_terminal', {'facing': 'north'})}, 'steps': [('layers', ((1, 0, 1), (3, 0, 3))), ('text', (2, 0, 2), 'The terminal needs a 3 by 3 floor of Industrial Iron Blocks.'), ('show', (2, 1, 2)), ('text', (2, 1, 2), 'It holds four contracts and is the only dock for rail freight.'), ('text', (2, 1, 2), 'A train fills it through a Portable Storage Interface.', 'input')]},
    {'id': 'supply_rail_docks', 'title': 'Trolleys and contracts', 'for': ['trolley_delivery_dock', 'hatch_feed_station', 'tracking_checkpoint'], 'build': {((0, 3, 2), (4, 3, 2)): ('overhead_rail', {'east': True, 'west': True}), (1, 3, 2): ('trolley_delivery_dock', {'facing': 'down', 'mode': 'unload'}), (3, 3, 2): ('tracking_checkpoint', {'east': True, 'west': True})}, 'steps': [('show', ((0, 3, 2), (4, 3, 2))), ('text', (1, 3, 2), 'A Trolley Delivery Dock holds a clipboard. Trolleys unload into it and ride on.', 'input'), ('text', (3, 3, 2), 'A Tracking Checkpoint records every package riding past.'), ('text', (2, 3, 2), 'A Hatch Feed Station against a Supply Hatch takes trolleys sent to its address.', 'green')]},
    {'id': 'supply_factory', 'title': 'Factories that order their own inputs', 'for': ['gm_supply_hatch', 'gm_fluid_supply_hatch', 'gm_dispatch_hatch', 'gm_maintenance_bin', 'factory_floor_board', 'recipe_card'], 'build': {(1, 1, 2): 'gm_supply_hatch', (3, 1, 2): 'gm_dispatch_hatch', (2, 2, 3): ('factory_floor_board', {'facing': 'north'})}, 'steps': [('show', (1, 1, 2)), ('text', (1, 1, 2), "Built into a Grand Multiblock, a Supply Hatch orders the recipe's inputs from the network.", 'input'), ('text', (1, 1, 2), 'A higher hatch tier keeps more cycles in stock.'), ('show', (3, 1, 2)), ('text', (3, 1, 2), 'A Dispatch Hatch packs the outputs and addresses them.', 'output'), ('show', (2, 2, 3)), ('text', (2, 2, 3), 'The Factory Floor Board shows every linked factory.', 'green')]},
    {"id": "making_drinking_water", "title": "Making water safe to drink", "for": ["chlorinator", "uv_steriliser"],
     "build": {(1, 1, 2): ("chlorinator", {"facing": "east"}), (3, 1, 2): ("uv_steriliser", {"facing": "east"})},
     "steps": [("show", (1, 1, 2)), ("text", (1, 1, 2), "The Chlorinator turns Soft Water into Potable Water. A redstone signal stops it.", "input"),
               ("show", (3, 1, 2)), ("text", (3, 1, 2), "The UV Steriliser turns 2 mB of Rain Water into 1 mB of Potable Water, only while it has a signal.", "green")]},
    {"id": "drinking_water", "title": "Drinking from a Fountain", "for": ["drinking_fountain", "water_cooler"],
     "build": {(1, 1, 2): ("drinking_fountain", {}), (3, 1, 2): ("water_cooler", {})},
     "steps": [("show", (1, 1, 2)), ("text", (1, 1, 2), "Pipe water into a Drinking Fountain, then drink with an empty hand. A sip takes 250 mB.", "input"),
               ("text", (1, 1, 2), "Potable, Mineral, Soft and Chilled Water each give their own effect."),
               ("show", (3, 1, 2)), ("text", (3, 1, 2), "A Water Cooler beside a Cold Plate, at Chilled or colder, makes effects last twice as long.", "blue")]},
    # Dessert Expansion chat 9: the blocks worked by hand
    {"id": "sundae_counter_building", "title": "Building a sundae", "for": ["sundae_counter", "sundae_glass"],
     "build": {(2, 1, 2): "sundae_counter"},
     "steps": [("show", (2, 1, 2)), ("text", (2, 1, 2), "Right click with a Sundae Glass, or a Banana for a split."),
               ("click", (2, 1, 2), "createevenmorerecipes:sundae_glass"), ("text", (2, 1, 2), "Then add up to three scoops and three toppings."),
               ("click", (2, 1, 2), "createevenmorerecipes:vanilla_ice_cream"), ("click", (2, 1, 2), "createevenmorerecipes:sprinkles"),
               ("text", (2, 1, 2), "An empty hand serves it.", "green")]},
    {"id": "milk_tea_bar_building", "title": "Making a milk tea", "for": ["milk_tea_bar", "tea_cup"],
     "build": {(2, 1, 2): "milk_tea_bar"},
     "steps": [("show", (2, 1, 2)), ("text", (2, 1, 2), "Right click with a Tea Cup first."), ("click", (2, 1, 2), "createevenmorerecipes:tea_cup"),
               ("text", (2, 1, 2), "Then a mug of tea, a Milk Bucket, pearls and a sweetener."),
               ("click", (2, 1, 2), "createevenmorerecipes:mug_of_matcha"), ("click", (2, 1, 2), "minecraft:milk_bucket"),
               ("click", (2, 1, 2), "createevenmorerecipes:tapioca_pearls"), ("click", (2, 1, 2), "minecraft:sugar"),
               ("text", (2, 1, 2), "An empty hand serves it, and gives the mug and bucket back.", "green")]},
    {"id": "cup_sealer_sealing", "title": "Sealing milk teas", "for": ["cup_sealer", "cup_lid"],
     "build": {(2, 1, 2): ("cup_sealer", {"facing": "north"})},
     "steps": [("show", (2, 1, 2)), ("spin", (2, 1, 2), 32), ("text", (2, 1, 2), "The Cup Sealer is turned by a shaft on its front or back."),
               ("click", (2, 1, 2), "createevenmorerecipes:cup_lid"), ("click", (2, 1, 2), "createevenmorerecipes:milk_tea"),
               ("text", (2, 1, 2), "It puts a lid on each cup. Sealed teas stack and drink faster.", "green")]},
    {"id": "dessert_vending_machine_selling", "title": "Selling desserts", "for": ["dessert_vending_machine"],
     "build": {(2, 1, 2): ("dessert_vending_machine", {"facing": "north"})},
     "steps": [("show", (2, 1, 2)), ("text", (2, 1, 2), "Its owner stocks each of four selections by clicking with food."),
               ("click", (2, 1, 2), "createevenmorerecipes:mochi"),
               ("text", (2, 1, 2), "Sneak and click with the price to set it, such as emeralds."),
               ("text", (2, 1, 2), "Others pay by clicking with the price. An empty hand collects the earnings.", "green")]},
    {"id": "chocolate_fondue_pot_dipping", "title": "Dipping at the Fondue Pot", "for": ["chocolate_fondue_pot"],
     "build": {(2, 1, 2): "chocolate_fondue_pot"},
     "steps": [("show", (2, 1, 2)), ("text", (2, 1, 2), "Fill it with a bucket of tempered chocolate for eight dips."),
               ("text", (2, 1, 2), "Click with a treat to dip it in the chocolate.", "green")]},
    # Sifting Industry
    {'id': 'deck_sifter_decks', 'title': 'Sorting with a Deck Sifter', 'for': ['deck_sifter', 'compressed_deck_sifter', 'supercompressed_deck_sifter', 'mesh_changer'], 'build': {(2, 1, 2): ('create:creative_motor', {'facing': 'up'}), (2, 2, 2): 'deck_sifter', (3, 2, 2): ('mesh_changer', {'facing': 'east'})}, 'steps': [('show', (2, 1, 2)), ('show', (2, 2, 2)), ('spin', (2, 1, 2), 64), ('click', (2, 2, 2), 'createevenmorerecipes:iron_mesh'), ('text', (2, 2, 2), 'A Deck Sifter holds three meshes. Matching meshes make it faster.', 'green'), ('click', (2, 2, 2), 'createevenmorerecipes:coarse_mesh'), ('text', (2, 2, 2), 'Different meshes sort: a material goes through the top deck that can sift it.'), ('show', (3, 2, 2), 'west'), ('text', (3, 2, 2), 'A Mesh Changer beside it swaps out worn meshes and fits the right one.', 'blue')]},
    {'id': 'worm_farming', 'title': 'Keeping worms', 'for': ['worm_bin', 'earthworm', 'grub'], 'build': {(2, 1, 2): 'worm_bin'}, 'steps': [('show', (2, 1, 2)), ('click', (2, 1, 2), 'createevenmorerecipes:earthworm'), ('text', (2, 1, 2), 'Put Earthworms or Grubs in the Worm Bin.', 'input'), ('click', (2, 1, 2), 'minecraft:wheat_seeds'), ('text', (2, 1, 2), 'Then feed it compostable scraps, by hand or hopper.', 'input'), ('text', (2, 1, 2), 'Eight scraps make one Rich Compost. Take it with an empty hand or a hopper below.', 'output')]},
    {'id': 'graded_soils', 'title': 'Farming on graded soil', 'for': ['graded_loam', 'black_earth', 'soil_grader'], 'build': {(1, 1, 2): 'graded_loam', (1, 2, 2): 'minecraft:farmland', (1, 3, 2): 'minecraft:wheat', (3, 1, 2): 'black_earth', (3, 2, 2): 'minecraft:farmland', (3, 3, 2): 'minecraft:wheat'}, 'steps': [('show', (1, 1, 2)), ('show', (3, 1, 2)), ('show', ((1, 2, 2), (1, 3, 2))), ('show', ((3, 2, 2), (3, 3, 2))), ('text', (1, 1, 2), 'Graded Loam under farmland gives the crop extra growth.'), ('text', (3, 1, 2), 'Black Earth does it much more often.', 'green')]},
    # Fast Travel
    {'id': 'rider_seats', 'title': 'Riding the Overhead Rail', 'for': ['trolley_seat', 'express_seat', 'titanium_seat', 'tandem_seat', 'boarding_station', 'rider_call_button'], 'build': {((0, 3, 2), (4, 3, 2)): ('overhead_rail', {'east': True, 'west': True}), (0, 3, 2): ('overhead_rail', {'east': True}), (4, 3, 2): ('overhead_rail', {'west': True}), (3, 3, 2): ('boarding_station', {'east': True, 'west': True}), (3, 3, 1): ('rider_call_button', {'facing': 'north'})}, 'steps': [('show', ((0, 3, 2), (4, 3, 2))), ('click', (1, 3, 2), 'createevenmorerecipes:trolley_seat'), ('text', (1, 3, 2), 'Click a rail with a seat to ride the way you look.'), ('text', (3, 3, 2), 'A Boarding Station lets you pick a destination. Name it with a Package Filter.', 'green'), ('show', (3, 3, 1), 'south'), ('text', (3, 3, 1), 'A Rider Call Button brings an empty seat from another station.'), ('text', (2, 3, 2), 'Sneak to get off. Faster seats are capped by the slowest rail.')]},
    {'id': 'rider_branches', 'title': 'Switches and interchanges', 'for': ['rider_switch'], 'build': {(0, 3, 2): ('overhead_rail', {'east': True}), (1, 3, 2): ('overhead_rail', {'east': True, 'west': True}), (2, 3, 2): ('rider_switch', {'east': True, 'west': True, 'south': True}), (3, 3, 2): ('overhead_rail', {'east': True, 'west': True}), (4, 3, 2): ('overhead_rail', {'west': True}), (2, 3, 3): ('overhead_rail', {'north': True, 'south': True}), (2, 3, 4): ('overhead_rail', {'north': True})}, 'steps': [('show', ((0, 3, 2), (4, 3, 2))), ('show', ((2, 3, 3), (2, 3, 4)), 'north'), ('text', (2, 3, 2), 'A free ride stops here and takes the branch you look down.', 'green'), ('text', (2, 3, 4), 'Stations within 10 blocks are an interchange: the picker lists their lines too.')]},
    {'id': 'zipline_cables', 'title': 'Stringing a zipline', 'for': ['cable_anchor', 'rope_cable', 'steel_zip_cable', 'zipline_pulley', 'powered_pulley', 'motorised_winch', 'arrival_brake'], 'build': {((0, 1, 2), (0, 3, 2)): 'minecraft:stone_bricks', (4, 1, 2): 'minecraft:stone_bricks', (0, 4, 2): ('cable_anchor', {'facing': 'up'}), (4, 2, 2): ('cable_anchor', {'facing': 'up'}), (4, 2, 3): 'arrival_brake', (4, 2, 1): ('motorised_winch', {'facing': 'north'}), (4, 2, 0): ('create:creative_motor', {'facing': 'south'})}, 'steps': [('show', ((0, 1, 2), (0, 4, 2))), ('show', (4, 1, 2)), ('show', (4, 2, 2)), ('click', (0, 4, 2), 'createevenmorerecipes:rope_cable'), ('click', (4, 2, 2), 'createevenmorerecipes:rope_cable'), ('text', (0, 4, 2), 'Click one Cable Anchor, then the other, to link them.', 'green'), ('click', (0, 4, 2), 'createevenmorerecipes:zipline_pulley'), ('text', (0, 4, 2), 'Ride downhill with a pulley. A Powered Pulley also works on the flat.'), ('show', (4, 2, 3), 'north'), ('text', (4, 2, 3), 'An Arrival Brake sets you down gently.'), ('show', ((4, 2, 0), (4, 2, 1)), 'south'), ('spin', ((4, 2, 0), (4, 2, 1)), 64), ('text', (4, 2, 1), 'A Motorised Winch hauls riders uphill.', 'blue')]},
    {'id': 'parcel_runner', 'title': 'Parcels down a line', 'for': ['package_runner', 'cable_junction'], 'build': {(0, 1, 2): 'minecraft:stone_bricks', (0, 2, 2): ('cable_anchor', {'facing': 'up'}), (4, 1, 2): ('cable_junction', {'facing': 'up'}), (0, 2, 3): 'package_runner', (4, 1, 3): 'package_runner'}, 'steps': [('show', (0, 1, 2)), ('show', (0, 2, 2)), ('show', (4, 1, 2)), ('show', (0, 2, 3), 'north'), ('show', (4, 1, 3), 'north'), ('text', (0, 2, 3), 'A Package Runner sends its package down the cable.', 'input'), ('text', (4, 1, 3), 'The runner at the other end takes it in.', 'output'), ('text', (4, 1, 2), 'A Cable Junction joins up to 8 cables. Riders pick a branch by looking.', 'green')]},
    {'id': 'ropeway_loop', 'title': 'Building a ropeway', 'for': ['ropeway_drive_station', 'compressed_ropeway_drive_station', 'support_tower', 'ropeway_mid_station', 'chairlift', 'gondola', 'cargo_bucket', 'express_gondola'], 'build': {(0, 1, 2): ('support_tower', {}), (2, 1, 2): 'ropeway_mid_station', (4, 1, 2): 'support_tower', (0, 1, 1): ('ropeway_drive_station', {'facing': 'north'}), (0, 1, 0): ('create:creative_motor', {'facing': 'south'})}, 'steps': [('show', (0, 1, 2)), ('show', (2, 1, 2)), ('show', (4, 1, 2)), ('click', (0, 1, 2), 'createevenmorerecipes:rope_cable'), ('text', (4, 1, 2), 'Cable a line of Support Towers together.'), ('show', (0, 1, 1), 'south'), ('show', (0, 1, 0), 'south'), ('click', (0, 1, 1), 'createevenmorerecipes:chairlift'), ('spin', ((0, 1, 0), (0, 1, 1)), 64), ('text', (0, 1, 1), 'Put a Drive Station beside the end tower, give it rotation and hang carriers on it.', 'green'), ('text', (4, 1, 2), 'Click a tower or the station with an empty hand to board the next car.'), ('text', (2, 1, 2), 'A car ends its ride at an unpowered Mid-Station.')]},
    {'id': 'minecart_lines', 'title': 'Fast minecart lines', 'for': ['steel_speed_rail', 'titanium_express_rail', 'timed_station_rail', 'brake_rail', 'cart_dispenser_rail', 'cart_catcher_rail'], 'build': {(0, 1, 2): ('cart_dispenser_rail', {'shape': 'east_west'}), (1, 1, 2): ('steel_speed_rail', {'shape': 'east_west'}), (2, 1, 2): ('titanium_express_rail', {'shape': 'east_west'}), (3, 1, 2): ('brake_rail', {'shape': 'east_west'}), (4, 1, 2): ('cart_catcher_rail', {'shape': 'east_west'}), (0, 1, 3): 'minecraft:barrel', (2, 1, 3): ('timed_station_rail', {'shape': 'east_west'})}, 'steps': [('show', ((0, 1, 2), (4, 1, 2))), ('show', (0, 1, 3), 'north'), ('show', (2, 1, 3), 'north'), ('text', (1, 1, 2), 'Speed rails boost carts past the vanilla limit.', 'fast'), ('text', (3, 1, 2), 'A Brake Rail slows carts. A redstone signal turns it off.'), ('text', (2, 1, 3), 'A Timed Station Rail waits with a passenger, then sends them on.'), ('text', (0, 1, 2), 'A Dispenser Rail makes carts from the inventory beside it on a redstone pulse.', 'input'), ('text', (4, 1, 2), 'A Catcher Rail stores arriving carts and lets the rider out.', 'output')]},
    {'id': 'launch_cannon_flight', 'title': 'Aiming a Launch Cannon', 'for': ['launch_cannon', 'compressed_launch_cannon', 'launch_marker', 'rescue_net', 'angled_launch_pad'], 'build': {(0, 1, 2): ('launch_cannon', {'facing': 'east'}), (0, 1, 1): ('create:creative_motor', {'facing': 'south'}), (4, 1, 2): 'launch_marker', (4, 1, 4): 'rescue_net', (2, 1, 4): ('angled_launch_pad', {'facing': 'east'})}, 'steps': [('show', (4, 1, 2)), ('show', (0, 1, 2)), ('click', (4, 1, 2), 'minecraft:air'), ('text', (4, 1, 2), 'Click a Launch Marker to store it.', 'green'), ('click', (0, 1, 2), 'minecraft:air'), ('show', (0, 1, 1), 'south'), ('spin', (0, 1, 1), 64), ('text', (0, 1, 2), 'Then aim the powered cannon. Click it to fly, or pulse it with redstone.'), ('show', (4, 1, 4), 'north'), ('text', (4, 1, 4), 'A Rescue Net stops all fall damage.'), ('show', (2, 1, 4), 'north'), ('text', (2, 1, 4), 'An Angled Launch Pad throws you the way it faces.')]},
    {'id': 'updraft', 'title': 'Flying up an Updraft Vent', 'for': ['updraft_vent'], 'build': {(2, 1, 2): ('create:creative_motor', {'facing': 'up'}), (2, 2, 2): 'updraft_vent'}, 'steps': [('show', (2, 1, 2)), ('show', (2, 2, 2)), ('spin', (2, 1, 2), 128), ('text', (2, 2, 2), 'Powered from below, the vent lifts players, mobs and items. Sneak to sink.', 'green')]},
    {'id': 'personal_flight', 'title': 'Fuelling a jetpack', 'for': ['fuelling_stand', 'jetpack', 'titanium_jetpack', 'glider_booster', 'canvas_glider', 'steel_glider'], 'build': {(2, 1, 2): 'fuelling_stand'}, 'steps': [('show', (2, 1, 2)), ('text', (2, 1, 2), 'Pipe jet fuel into the Fuelling Stand.', 'input'), ('click', (2, 1, 2), 'createevenmorerecipes:jetpack'), ('text', (2, 1, 2), 'Click with a jetpack or booster to fill it. An empty hand tops up the one you wear.'), ('text', (2, 1, 2), 'In the air, hold jump to fly. Gliders need no fuel; a Glider Booster gives them a push.')]},
    {'id': 'walkways', 'title': 'Walkways and escalators', 'for': ['moving_walkway', 'express_walkway', 'escalator'], 'build': {(1, 1, 1): ('moving_walkway', {'facing': 'north'}), (1, 1, 2): ('moving_walkway', {'facing': 'north'}), (1, 1, 3): ('moving_walkway', {'facing': 'north'}), (1, 1, 4): ('create:creative_motor', {'facing': 'north'}), (3, 1, 3): ('escalator', {'facing': 'north'}), (3, 2, 2): ('escalator', {'facing': 'north'}), (3, 3, 1): ('escalator', {'facing': 'north'}), (3, 1, 4): ('create:creative_motor', {'facing': 'north'})}, 'steps': [('show', ((1, 1, 1), (1, 1, 3))), ('show', (1, 1, 4), 'north'), ('spin', ((1, 1, 1), (1, 1, 4)), 64), ('text', (1, 1, 2), 'A walkway carries you along its shaft. Reverse the rotation to reverse it.', 'green'), ('show', (3, 1, 4), 'north'), ('show', (3, 1, 3)), ('show', (3, 2, 2)), ('show', (3, 3, 1)), ('spin', (3, 1, 4), 64), ('spin', (3, 1, 3), 64), ('spin', (3, 2, 2), 64), ('spin', (3, 3, 1), 64), ('text', (3, 2, 2), 'One motor drives a whole flight of escalator steps.', 'blue')]},
    {'id': 'lifts_and_slides', 'title': 'Going up and down', 'for': ['paternoster_lift', 'slide_pole', 'spiral_chute'], 'build': {(1, 1, 2): ('create:creative_motor', {'facing': 'up'}), ((1, 2, 2), (1, 4, 2)): ('paternoster_lift', {'facing': 'north'}), ((3, 1, 1), (3, 4, 1)): 'slide_pole', ((3, 1, 3), (3, 4, 3)): ('spiral_chute', {'facing': 'north'})}, 'steps': [('show', (1, 1, 2)), ('layers', ((1, 2, 2), (1, 4, 2))), ('spin', ((1, 1, 2), (1, 4, 2)), 64), ('text', (1, 3, 2), 'A Paternoster Lift carries you up. Sneak to hover.', 'green'), ('layers', ((3, 1, 1), (3, 4, 1))), ('layers', ((3, 1, 3), (3, 4, 3))), ('text', (3, 3, 1), 'Slide Poles and Spiral Chutes take you down unpowered, without fall damage.')]},
    {'id': 'passenger_tubes', 'title': 'Passenger Tubes', 'for': ['passenger_tube', 'tube_station'], 'build': {(0, 1, 2): ('create:creative_motor', {'facing': 'up'}), (0, 2, 2): 'tube_station', ((1, 2, 2), (3, 2, 2)): ('passenger_tube', {'east': True, 'west': True}), (4, 2, 2): 'tube_station', (4, 1, 2): ('create:creative_motor', {'facing': 'up'})}, 'steps': [('show', (0, 1, 2)), ('show', (0, 2, 2)), ('show', ((1, 2, 2), (3, 2, 2))), ('show', (4, 1, 2)), ('show', (4, 2, 2)), ('spin', (0, 1, 2), 64), ('text', (0, 2, 2), 'Power a Tube Station from below. Sneak-click it to choose a destination.', 'input'), ('click', (0, 2, 2), 'minecraft:air'), ('text', (4, 2, 2), 'Click to ride through the tubes to the other station.', 'output')]},
    {'id': 'water_currents', 'title': 'Currents and towing', 'for': ['current_jet', 'express_jet', 'tow_winch', 'mooring_stage', 'guide_buoy'], 'build': {(0, 1, 1): ('current_jet', {'facing': 'east'}), (0, 1, 0): ('create:creative_motor', {'facing': 'south'}), (2, 1, 3): 'guide_buoy', (4, 1, 3): 'guide_buoy', (4, 1, 1): ('mooring_stage', {'facing': 'east'}), (0, 1, 3): ('tow_winch', {'facing': 'north'}), (1, 1, 3): ('cable_anchor', {'facing': 'up'})}, 'steps': [('show', (0, 1, 1)), ('show', (0, 1, 0), 'south'), ('spin', (0, 1, 0), 64), ('text', (0, 1, 1), 'A Current Jet pushes boats along the water in front of it.', 'green'), ('show', (2, 1, 3)), ('show', (4, 1, 3)), ('text', (2, 1, 3), 'Click one Guide Buoy, then the next: boats follow the chain.'), ('show', (4, 1, 1)), ('text', (4, 1, 1), 'A Mooring Stage holds boats until a click, a signal or a timer.'), ('show', (0, 1, 3)), ('show', (1, 1, 3)), ('text', (0, 1, 3), 'A Tow Winch beside a Cable Anchor tows boats along the cable.', 'blue')]},
    {'id': 'boat_lock', 'title': 'Building a boat lock', 'for': ['lock_gate', 'lock_pump'], 'build': {((0, 1, 1), (4, 2, 1)): 'minecraft:stone_bricks', ((0, 1, 3), (4, 2, 3)): 'minecraft:stone_bricks', ((1, 1, 2), (1, 2, 2)): 'lock_gate', ((4, 1, 2), (4, 2, 2)): 'lock_gate', (2, 1, 2): 'lock_pump'}, 'steps': [('show', ((0, 1, 1), (4, 2, 1))), ('show', ((0, 1, 3), (4, 2, 3))), ('show', ((1, 1, 2), (1, 2, 2))), ('show', ((4, 1, 2), (4, 2, 2))), ('text', (1, 2, 2), 'Lock Gates open on a click or a signal. Touching gates move together.'), ('show', (2, 1, 2)), ('text', (2, 1, 2), 'A powered Lock Pump underneath fills the walled chamber on a redstone signal, and drains it without one.', 'green')]},
    {'id': 'fare_gates', 'title': 'Tickets and announcements', 'for': ['turnstile', 'ticket', 'season_pass', 'ticket_punch', 'station_announcer', 'waypoint_signpost', 'route_map_table'], 'build': {(2, 1, 2): ('turnstile', {'facing': 'north'}), (1, 1, 2): 'minecraft:stone_bricks', (3, 1, 2): 'minecraft:stone_bricks', (0, 1, 0): ('waypoint_signpost', {'facing': 'south'}), (4, 1, 0): 'route_map_table', (4, 1, 3): ('station_announcer', {'facing': 'west'})}, 'steps': [('show', ((1, 1, 2), (3, 1, 2))), ('click', (2, 1, 2), 'createevenmorerecipes:ticket'), ('set', (2, 1, 2), {'open': True}), ('text', (2, 1, 2), 'A punched ticket or a Season Pass opens the Turnstile.'), ('wait', 10), ('set', (2, 1, 2), {'open': False}), ('show', (4, 1, 3)), ('text', (4, 1, 3), 'A Station Announcer calls out arrivals and redstone pulses.'), ('show', (0, 1, 0)), ('text', (0, 1, 0), 'Name a Waypoint Signpost with a Name Tag to list the nearest posts.'), ('show', (4, 1, 0)), ('text', (4, 1, 0), 'The Route Map Table draws the lines from the nearest station.', 'green')]},
    # ---- Oil Expansion polish ----
    {'id': 'drum_filling', 'title': 'Filling drums in bulk', 'for': ['drum_filling_line'], 'build': {(2, 1, 2): 'drum_filling_line'}, 'steps': [('show', (2, 1, 2)), ('text', (2, 1, 2), 'Pipes fill its tank; a shaft drives it.'), ('text', (2, 1, 2), 'Jerrycans, Steel Drums and buckets put in come out full.')]},
    {'id': 'filling_station_selling', 'title': 'Selling fuel', 'for': ['filling_station'], 'build': {(2, 1, 2): 'filling_station'}, 'steps': [('show', (2, 1, 2)), ('text', (2, 1, 2), 'The owner names a price by using an item on it.'), ('text', (2, 1, 2), 'Others use a Jerrycan on it and pay that per bucket.'), ('click', (2, 1, 2), 'createevenmorerecipes:jerrycan')]},
    {'id': 'engine_sump_oiling', 'title': 'Oiling and boosting a Combustion Engine', 'for': ['engine_sump', 'turbocharger'], 'build': {(2, 1, 2): 'combustion_engine', (1, 1, 2): 'engine_sump', (3, 1, 2): 'turbocharger'}, 'steps': [('show', (2, 1, 2)), ('show', (1, 1, 2), 'east'), ('text', (1, 1, 2), 'Fed Motor Oil, the sump makes fuel last a third longer.', 'input'), ('text', (1, 1, 2), 'Half the oil comes back as Spent Oil.', 'output'), ('show', (3, 1, 2), 'west'), ('text', (3, 1, 2), 'With the oil flowing, a Turbocharger adds half again in stress capacity.')]},
    {'id': 'control_room_watching', 'title': 'Watching a production line', 'for': ['control_room'], 'build': {(2, 1, 2): 'control_room'}, 'steps': [('show', (2, 1, 2)), ('text', (2, 1, 2), 'Use the item on each machine first, then place the room.'), ('text', (2, 1, 2), 'Goggles list which step is starved or blocked.'), ('text', (2, 1, 2), 'A comparator counts the machines that need attention.')]},
    {'id': 'rubber_banbury', 'title': 'Mixing rubber compound', 'for': ['banbury_mixer', 'compressed_banbury_mixer'], 'build': {(2, 1, 2): 'banbury_mixer'}, 'steps': [('show', (2, 1, 2)), ('text', (2, 1, 2), 'Crumb Rubber, Carbon Black, sulfur and Base Oil make Rubber Compound.'), ('text', (2, 1, 2), 'The compound goes on to the Calender and the Tyre Press.')]},
    {'id': 'rubber_calender', 'title': 'Rolling rubber', 'for': ['calender', 'compressed_calender'], 'build': {(2, 1, 2): 'calender'}, 'steps': [('show', (2, 1, 2)), ('text', (2, 1, 2), 'Synthetic Fabric and compound roll into rubberised fabric.'), ('text', (2, 1, 2), 'String and compound make tyre cord.')]},
    {'id': 'rubber_tyre_press', 'title': 'Pressing tyres', 'for': ['tyre_press', 'compressed_tyre_press'], 'build': {(2, 1, 2): 'tyre_press'}, 'steps': [('show', (2, 1, 2)), ('text', (2, 1, 2), 'Compound and tyre cord are pressed into tyres of three sizes.')]},
    {'id': 'rubber_shredder', 'title': 'Shredding tyres', 'for': ['tyre_shredder', 'compressed_tyre_shredder'], 'build': {(2, 1, 2): 'tyre_shredder'}, 'steps': [('show', (2, 1, 2)), ('text', (2, 1, 2), 'Old tyres become crumb, Carbon Black and Fuel Oil, always at a loss.')]},
    {'id': 'plastics_blowing', 'title': 'Blow moulding', 'for': ['blow_moulder', 'compressed_blow_moulder'], 'build': {(2, 1, 2): 'blow_moulder'}, 'steps': [('show', (2, 1, 2)), ('text', (2, 1, 2), 'Pellets and sheets become bottles, cans and drums.')]},
    {'id': 'plastics_recycling', 'title': 'Recycling plastic', 'for': ['plastics_recycler', 'compressed_plastics_recycler'], 'build': {(2, 1, 2): 'plastics_recycler'}, 'steps': [('show', (2, 1, 2)), ('text', (2, 1, 2), 'Spent plastic goods become Regrind, and Regrind becomes pellets again.')]},
    {'id': 'tar_distilling', 'title': 'Splitting tar', 'for': ['tar_still', 'compressed_tar_still'], 'build': {(2, 1, 2): 'tar_still'}, 'steps': [('show', (2, 1, 2)), ('text', (2, 1, 2), 'Heated from below, it splits tar into light oil, naphthalene, creosote and pitch.')]},
    {'id': 'lube_dewaxing', 'title': 'Dewaxing lube', 'for': ['dewaxing_unit', 'compressed_dewaxing_unit'], 'build': {(2, 1, 2): 'dewaxing_unit'}, 'steps': [('show', (2, 1, 2)), ('text', (2, 1, 2), 'Lube Cut goes in; Motor Oil and slack wax come out.'), ('text', (2, 1, 2), 'Motor Oil keeps an Engine Sump full.')]},
    {'id': 'assay_blending', 'title': 'Blending crudes', 'for': ['crude_assay_lab'], 'build': {(2, 1, 2): 'crude_assay_lab'}, 'steps': [('show', (2, 1, 2)), ('text', (2, 1, 2), 'Two unlike crudes make Blended Crude.'), ('text', (2, 1, 2), 'Blended Crude gives 15%% more cuts in a Column or Petroleum Complex.')]},
    # Steel Variants chat 10
    {'id': 'alloy_crane', 'title': 'Lifting steel with the Electromagnet Crane', 'for': ['electromagnet_crane'], 'build': {(2, 1, 2): 'minecraft:chest', (2, 4, 2): ('electromagnet_crane', {'facing': 'north'})}, 'steps': [('show', (2, 1, 2)), ('show', (2, 4, 2)), ('text', (2, 4, 2), 'A shaft from above drives the Electromagnet Crane.'), ('spin', (2, 4, 2), 32), ('text', (2, 1, 2), 'It lifts magnetic items out of the inventory below into the one it faces.', 'input'), ('text', (2, 4, 2), 'A redstone signal pauses it.', 'red')]},
    {'id': 'alloy_puller', 'title': 'Pulling steel off a line', 'for': ['magnetic_belt_puller'], 'build': {(2, 1, 2): 'create:depot', (2, 3, 2): ('magnetic_belt_puller', {'facing': 'east'}), (3, 3, 2): 'minecraft:barrel'}, 'steps': [('show', (2, 1, 2)), ('show', (2, 3, 2)), ('show', (3, 3, 2)), ('text', (2, 3, 2), 'Two blocks above a belt or depot, the Magnetic Belt Puller lifts off magnetic items.'), ('text', (3, 3, 2), 'They go into the inventory it faces.', 'output')]},
    {'id': 'alloy_billet', 'title': 'Heating billets', 'for': ['induction_billet_heater'], 'build': {(2, 1, 2): 'create:depot', (2, 3, 2): ('induction_billet_heater', {'facing': 'north'})}, 'steps': [('show', (2, 1, 2)), ('show', (2, 3, 2)), ('spin', (2, 3, 2), 64), ('text', (2, 3, 2), 'At 64 RPM or more it smelts magnetic items on the belt or depot below.'), ('text', (2, 1, 2), 'One item at a time, faster with more speed.')]},
    {'id': 'alloy_hearth_line', 'title': 'Banking heat', 'for': ['forge_hearth', 'compressed_forge_hearth', 'ember_oven', 'heat_recovery_grate'], 'build': {(1, 1, 2): 'forge_hearth', (2, 1, 2): 'ember_oven', (3, 1, 2): 'heat_recovery_grate'}, 'steps': [('show', (1, 1, 2)), ('text', (1, 1, 2), 'A Forge Hearth over a burner passes heat up and stores it.'), ('show', (2, 1, 2)), ('text', (2, 1, 2), 'The Ember Oven bakes Silal Heat Bricks until they glow.', 'input'), ('show', (3, 1, 2)), ('text', (3, 1, 2), 'The Grate takes heat back from glowing bricks into a Hearth beside it.', 'output')]},
    {'id': 'alloy_conveyor', 'title': 'Moving hot items', 'for': ['hot_item_conveyor'], 'build': {((1, 1, 2), (3, 1, 2)): ('hot_item_conveyor', {'facing': 'east'}), (4, 1, 2): 'minecraft:barrel'}, 'steps': [('show', ((1, 1, 2), (3, 1, 2))), ('show', (4, 1, 2)), ('spin', ((1, 1, 2), (3, 1, 2)), 64), ('drop', (1, 2, 2), 'createevenmorerecipes:glowing_silal_heat_brick'), ('text', (2, 1, 2), 'The Hot Item Conveyor carries dropped items, fired from below.'), ('text', (4, 1, 2), 'The last piece puts them into the inventory ahead.', 'output')]},
    {'id': 'alloy_catcher', 'title': 'Catching packages', 'for': ['impact_package_catcher'], 'build': {(2, 1, 2): 'impact_package_catcher'}, 'steps': [('show', (2, 1, 2)), ('text', (2, 1, 2), 'A Package that lands on the cushion is kept in one of nine slots.'), ('text', (2, 1, 2), 'Funnels, arms and hoppers take it out. Falling on it does no harm.', 'output')]},
    {'id': 'alloy_bulkhead', 'title': 'Opening a bulkhead', 'for': ['bulkhead_door'], 'build': {((1, 1, 2), (3, 2, 2)): ('bulkhead_door', {'facing': 'north'})}, 'steps': [('show', ((1, 1, 2), (3, 2, 2))), ('text', (2, 2, 2), 'Bulkhead Doors facing the same way act as one.'), ('set', (1, 1, 2), {'open': True}), ('set', (2, 1, 2), {'open': True}), ('set', (3, 1, 2), {'open': True}), ('set', (1, 2, 2), {'open': True}), ('set', (2, 2, 2), {'open': True}), ('set', (3, 2, 2), {'open': True}), ('text', (2, 2, 2), 'A redstone signal to any of them opens all of them. Explosions cannot break them.', 'green')]},
    {'id': 'alloy_buffer', 'title': 'Unloading minecarts', 'for': ['rail_freight_buffer'], 'build': {(1, 1, 2): ('rail_freight_buffer', {'facing': 'east'}), (2, 1, 2): 'minecraft:rail'}, 'steps': [('show', (2, 1, 2)), ('show', (1, 1, 2)), ('text', (1, 1, 2), 'The Rail Freight Buffer takes stacks from a chest or hopper minecart in front of it.'), ('text', (1, 1, 2), 'A redstone signal pauses it.', 'red')]},
    # Fluid Expansion V chat 2
    {"id": "hose_couplings", "title": "Joining tanks with a hose",
     "for": ["braided_coupling", "reinforced_coupling", "quick_coupling", "braided_hose", "reinforced_hose", "quick_hose"],
     "build": {(0, 1, 2): "create:fluid_tank", (1, 1, 2): ("braided_coupling", {"facing": "west"}),
               (3, 1, 2): ("braided_coupling", {"facing": "east"}), (4, 1, 2): "create:fluid_tank"},
     "steps": [("show", ((0, 1, 2), (1, 1, 2))), ("show", ((3, 1, 2), (4, 1, 2))),
               ("text", (1, 1, 2), "Place a coupling against each tank."),
               ("click", (1, 1, 2), "createevenmorerecipes:braided_hose"), ("click", (3, 1, 2), "createevenmorerecipes:braided_hose"),
               ("text", (1, 1, 2), "Click one, then the other, with its hose. The first one sends; a Wrench turns it round.", "input"),
               ("text", (3, 1, 2), "Each tier has its own hose: Braided reaches 32 blocks, Reinforced 64, and the fast Quick Coupling 6.", "green")]},
    {"id": "dosing_a_recipe", "title": "Measuring an exact dose", "for": ["dosing_valve"],
     "build": {(2, 1, 2): ("dosing_valve", {"facing": "east"})},
     "steps": [("show", (2, 1, 2)), ("text", (2, 1, 2), "Set a dose on the dial, from 10 to 1000 mB.", "input"),
               ("text", (2, 1, 2), "Each new redstone signal lets exactly one dose through."),
               ("text", (2, 1, 2), "Pulse two valves together to mix fluids in an exact ratio.", "green")]},
    # Fluid Expansion V (chat 3)
    {"id": "fluid5_salinity", "title": "Power from salt and fresh water", "for": ["salinity_power_unit", "compressed_salinity_power_unit"],
     "build": {(2, 1, 2): ("salinity_power_unit", {"facing": "north"}), (0, 1, 2): "create:fluid_tank", (4, 1, 2): "create:fluid_tank"},
     "steps": [("show", (2, 1, 2)), ("show", (0, 1, 2)), ("show", (4, 1, 2)), ("tank", (0, 1, 2), ("createevenmorerecipes:brine", 4000)),
               ("tank", (4, 1, 2), ("minecraft:water", 4000)),
               ("text", (2, 1, 2), "Pipe in Brine and fresh water. The shaft at the back turns.", "input"),
               ("set", (2, 1, 2), {"lit": True}), ("spin", (2, 1, 2), 16),
               ("text", (2, 1, 2), "Both leave as Brackish Water. Drain it, or the unit stops.", "output")]},
    {"id": "fluid5_chain_pump", "title": "Lifting water without pipes", "for": ["chain_pump", "compressed_chain_pump"],
     "build": {(2, 3, 2): ("chain_pump", {"facing": "north"}), (2, 4, 2): "create:fluid_tank", (2, 1, 2): "minecraft:water"},
     "steps": [("show", (2, 1, 2)), ("show", (2, 3, 2)), ("text", (2, 3, 2), "The Chain Pump reaches up to 32 blocks straight down."),
               ("spin", (2, 3, 2), 64), ("show", (2, 4, 2)),
               ("text", (2, 4, 2), "It lifts a bucket at a time into its tank, and into a tank on top.", "green"),
               ("text", (2, 1, 2), "Water beside two other sources never runs out.", "blue")]},
    {"id": "fluid5_pumped_storage", "title": "Storing power as raised water", "for": ["pumped_storage"],
     "build": {(2, 1, 2): "pumped_storage", (2, 4, 2): "create:fluid_tank"},
     "steps": [("show", (2, 1, 2)), ("text", (2, 1, 2), "Pumped Storage charges from spare stress like a flywheel."),
               ("show", (2, 4, 2)), ("tank", (2, 4, 2), ("minecraft:water", 8000)),
               ("text", (2, 4, 2), "Water in a tank above sets the capacity. Higher and fuller holds more.", "blue"),
               ("text", (2, 1, 2), "Only 70 percent comes back when the other sources stop.", "red")]},
    # Industry V chat 2
    {"id": "line_shaft_drop", "title": "Dropping power from a line shaft", "for": ["line_shaft", "drop_pulley"],
     "build": {((0, 4, 2), (1, 4, 2)): ("line_shaft", {"axis": "x"}), (2, 4, 2): ("drop_pulley", {"axis": "x"}),
               ((3, 4, 2), (4, 4, 2)): ("line_shaft", {"axis": "x"}), (2, 1, 2): ("drop_pulley", {"axis": "x"})},
     "steps": [("show", ((0, 4, 2), (4, 4, 2))), ("spin", ((0, 4, 2), (4, 4, 2)), 32),
               ("text", (1, 4, 2), "A Line Shaft carries rotation overhead."),
               ("show", (2, 1, 2)), ("spin", (2, 1, 2), 32),
               ("text", (2, 1, 2), "A Drop Pulley 2 to 6 blocks straight below one on the line belts itself to it and turns alike.", "green"),
               ("text", (2, 4, 2), "Keep the space between open, or the belt comes off.", "red")]},
    # Industry V chat 3
    {"id": "fitting_a_rotor", "title": "Fitting a rotor to a turbine", "for": ["steel_rotor", "titanium_rotor", "carbon_steel_rotor", "vibration_monitor"],
     "build": {(2, 1, 2): ("hydro_turbine", {"facing": "north"}), (1, 1, 2): ("vibration_monitor", {"facing": "east"})},
     "steps": [("show", (2, 1, 2)), ("click", (2, 1, 2), "createevenmorerecipes:steel_rotor"),
               ("text", (2, 1, 2), "Click a balanced rotor on a turbine: it carries more stress.", "green"),
               ("text", (2, 1, 2), "It wears while the turbine runs. Worn out, it gives nothing until balanced again.", "red"),
               ("show", (1, 1, 2), "east"), ("text", (1, 1, 2), "A Vibration Monitor reads the wear as redstone."),
               ("text", (2, 1, 2), "Sneak with an empty hand to take the rotor out.", "input")]},
    # Fluid Expansion V: pressure and hydraulics
    {"id": "fluid5_intensifier", "title": "Making High-Pressure Water", "for": ["intensifier_pump", "compressed_intensifier_pump", "supercompressed_intensifier_pump"],
     "build": {(2, 1, 2): ("intensifier_pump", {"facing": "north"}), (0, 1, 2): "create:fluid_tank", (4, 1, 2): "create:fluid_tank"},
     "steps": [("show", (2, 1, 2)), ("show", (0, 1, 2)), ("show", (4, 1, 2)), ("tank", (0, 1, 2), ("minecraft:water", 4000)),
               ("text", (2, 1, 2), "Pipe water in and turn the shaft at 64 RPM or more.", "input"), ("spin", (2, 1, 2), 64),
               ("text", (2, 1, 2), "High-Pressure Water goes into any tank touching the pump, or out through pipes.", "output")]},
    {"id": "fluid5_jack", "title": "Jacking a block up", "for": ["hydraulic_jack"],
     "build": {(2, 1, 2): "hydraulic_jack", (2, 2, 2): "minecraft:smooth_stone", (2, 3, 2): "minecraft:smooth_stone", (1, 1, 2): "minecraft:lever"},
     "steps": [("show", (2, 1, 2)), ("show", (2, 2, 2)), ("show", (1, 1, 2)),
               ("text", (2, 1, 2), "Fill the jack with High-Pressure Water.", "input"),
               ("signal", (1, 1, 2)), ("swap", (2, 2, 2), "jack_ram"), ("show", (2, 3, 2)),
               ("text", (2, 3, 2), "A redstone signal from the side or below pushes the block above up by one.", "green"),
               ("text", (2, 1, 2), "Without the signal it comes down again. Chests and other machines stay put.", "red")]},
    # Fluid Expansion V: living water
    {"id": "fluid5_air_pump", "title": "Diving on an air line", "for": ["diving_air_pump", "surface_diving_helmet"],
     "build": {(2, 1, 2): ("diving_air_pump", {"facing": "north"})},
     "steps": [("show", (2, 1, 2)), ("spin", (2, 1, 2), 32),
               ("text", (2, 1, 2), "Turn the Diving Air Pump at 16 RPM or more.", "input"),
               ("text", (2, 1, 2), "Anyone under water within 32 blocks in a Surface Diving Helmet breathes.", "green"),
               ("text", (2, 1, 2), "Out of reach, the air stops.", "red")]},
    {"id": "fluid5_flume", "title": "Floating items down a flume", "for": ["item_flume"],
     "build": {((2, 1, 0), (2, 1, 3)): ("item_flume", {"facing": "south"}), (2, 1, 4): "create:depot"},
     "steps": [("show", ((2, 1, 0), (2, 1, 4))),
               ("text", (2, 1, 0), "An Item Flume needs water touching its head.", "input"),
               ("set", (2, 1, 0), {"reach": 32}), ("set", (2, 1, 1), {"reach": 31}), ("set", (2, 1, 2), {"reach": 30}),
               ("set", (2, 1, 3), {"reach": 29}), ("drop", (2, 1, 1), "minecraft:apple"),
               ("text", (2, 1, 2), "While wet it carries dropped items the way it faces, for 32 pieces.", "green")]},
    {"id": "fluid5_radiator", "title": "Heating a district", "for": ["district_radiator"],
     "build": {(2, 1, 2): "district_radiator", (0, 1, 2): "create:fluid_tank"},
     "steps": [("show", (2, 1, 2)), ("show", (0, 1, 2)), ("tank", (0, 1, 2), ("steam", 4000)),
               ("text", (2, 1, 2), "Pipe in Steam or hot Thermal Oil.", "input"), ("set", (2, 1, 2), {"warm": True}),
               ("text", (2, 1, 2), "Snow and ice thaw within 12 blocks, and nobody there freezes.", "green"),
               ("text", (2, 1, 2), "Pipe the condensed water or cooled oil back out.", "output")]},
    {"id": "fluid5_snow_gun", "title": "Making snow", "for": ["snow_gun"],
     "build": {(2, 1, 3): ("snow_gun", {"facing": "north"}), (1, 1, 3): "minecraft:lever"},
     "steps": [("show", (2, 1, 3)), ("show", (1, 1, 3)),
               ("text", (2, 1, 3), "Fill the Snow Gun with water.", "input"), ("signal", (1, 1, 3)),
               ("text", (2, 1, 3), "With a redstone signal it covers the ground in front with snow.", "green")]},
    # Dread trials
    {"id": "dread_spawner", "title": "A Dread trial", "for": ["dread_trial_spawner", "bottle_of_dread"],
     "build": {(2, 1, 2): "dread_trial_spawner", (0, 1, 4): "dread_pillar", (4, 1, 4): "dread_pillar"},
     "steps": [("show", (2, 1, 2)), ("show", (0, 1, 4)), ("show", (4, 1, 4)),
               ("text", (2, 1, 2), "Walk up with the Dread Omen and a trial spawner turns purple."),
               ("text", (2, 1, 2), "More mobs, better gear, a random modifier on each, and purple hazard clouds.", "red"),
               ("text", (2, 1, 2), "One champion has two modifiers and always drops a Dread Key.", "green")]},
    {"id": "dread_vault", "title": "Opening a Dread Vault", "for": ["dread_vault"],
     "build": {(2, 1, 2): ("dread_vault", {"facing": "north"})},
     "steps": [("show", (2, 1, 2)), ("text", (2, 1, 2), "An ominous vault turns purple while you hold a Dread Key nearby."),
               ("click", (2, 1, 2), "dread_key"),
               ("text", (2, 1, 2), "Each player opens a Dread Vault once, for machine parts and trophies.", "green")]},
    {"id": "dread_sanctum", "title": "The Dread Sanctum", "for": ["dread_chart"],
     "build": {(2, 1, 2): "dread_vault", (0, 1, 0): "dread_trial_spawner", (4, 1, 0): "dread_trial_spawner",
               (0, 1, 4): "dread_trial_spawner", (4, 1, 4): "dread_trial_spawner"},
     "steps": [("show", (2, 1, 2)), ("show", (0, 1, 0)), ("show", (4, 1, 0)), ("show", (0, 1, 4)), ("show", (4, 1, 4)),
               ("text", (2, 1, 2), "A Dread Chart maps the way to a Sanctum, buried deep underground."),
               ("text", (0, 1, 0), "Four spawners there are always purple.", "red"),
               ("text", (2, 1, 2), "The Dread Guardian stands watch over the vaults.", "red")]},
    {"id": "ammo_crate_feeding", "title": "Feeding Deployers and filling boxes", "for": ["ammo_crate"],
     "build": {(2, 1, 2): ("ammo_crate", {"facing": "north"}), (3, 1, 2): ("create:deployer", {"facing": "west"})},
     "steps": [("show", (2, 1, 2)), ("text", (2, 1, 2), "The Ammo Crate stores rounds. Put them in by hand, hopper or funnel.", "input"),
               ("show", (3, 1, 2)), ("text", (3, 1, 2), "Each second it pushes rounds into a Deployer that touches it.", "output"),
               ("text", (2, 1, 2), "Right click with an Ammo Box to fill the box from the crate.", "green")]},
]
