# Fast Travel

<!-- tldr -->
**TL;DR** Faster ways to move players (plan memory `fast-travel-plan`, 36 features, 6 build chats + polish/audit). Chat 1 built **rider seats** on the trolleys' Overhead Rails, chat 2 **ziplines** (cables between anchors), chat 3 **ropeways** (carriers looping on those cables); chat 4 the **minecart lines**, chat 5 the **launchers**, chat 6 **personal flight** (gliders, jetpacks); more are later chats.
- **Code**: `travel/` (holder `Travel`), generator `tools/travel/gen_travel_chat1.py` (assets, recipes, tags, advancements, lang), JEI `compat/jei/TravelInfo`.
- **A rider is not a trolley**: it is the entity `rider_seat` (`RiderSeatEntity`) on a route fixed at launch. Server and client both advance it, `lerpTo` is ignored, so there are no movement packets. Routes come from `RiderRoutes` (own BFS over connected rail parts: switch filters, signals and terminals are ignored; no line in-flight limit).
- **Sable**: a route never leaves its sub-level (adjacency only); positions and dismount spots go through `SableCompat`. Not tested on a live sub-level.
- **Personal flight** (`travel/flight/`, holder `Flight`, client `FlightClient`, generator `gen_travel_chat6.py`): gliders use NeoForge's elytra item hooks; jetpack movement is client-side, the server burns fuel.
- **Numbers** live in `SeatTier` and `BoardingStationBlockEntity.CAPACITY`, copied by hand into the generator's lang text.
- **Ziplines** (`travel/zip/`, holder `Ziplines`, generator `gen_travel_chat2.py`): ride entity `zipline_ride` on a `CableRoute` fixed at launch; curve and costs in `CableMath`, speeds in `CableRoute`.
- **Water routes** (`travel/water/`, holder `Waterways`, generator `gen_travel_chat9.py`): boats move on the controlling side (client for a player's), so every water block ticks on both sides and `Boating.steer` writes only where `isControlledByLocalInstance()`.
- **Ropeways** (`travel/rope/`, holder `Ropeways`, generator `gen_travel_chat3.py`): the Drive Station's cars are not entities (position = synced phase); only a ridden car is a `ropeway_car` entity. Numbers in `CarrierTier`, `Ropeways`, `RopewayDriveBlockEntity`.
- **Network and stations** (`travel/station/`, holder `Stations`, generator `gen_travel_chat11.py`): map table, signposts, tickets, turnstile, announcer; everything looks things up on a click or an arrival, never per tick.
<!-- /tldr -->

## Chat 1: rider seats
- **Seats** (`RiderSeatItem`, stack 1, tag `item/rider_seats`): Trolley Seat 1 block/tick (Frontier: Andesite Mechanism, 2 iron sheets, leather, chain), Express Seat 2 (Trolley Seat + 2 gated Steel plates + Thermal Mechanism), Titanium Seat 4 (Express Seat + 2 gated Titanium plates + Thermal Mechanism).
- **Speed** (`Rides.speed`): min(seat, slowest rail on the route), Frontier speed when the route has no rail. A running Drive Wheel gives |RPM|/64 up to that; with none, the trolleys' gravity rule (no climb, one drop per 8 parts, 0.3).
- **Riding**: click a rail with a seat = free ride the way you look (straight on, else the closest branch; stops at a Boarding Station, dead end or 512 parts). Click a Boarding Station (empty hand or seat) = `DestinationScreen` (`RiderPackets`: server sends up to 64 stations, client answers; server rechecks reach, path, seat, speed). Seat used: hand, then inventory, then the station's stock (borrowed). Sneak gets off early: the seat returns to the rider (a borrowed one to its origin station). Arrival: a safe spot up to 5 blocks below the station; borrowed seats stay at the destination. A broken rail ahead ends the ride.
- **Boarding Station** (`boarding_station`, a lane-2 rail part; trolleys pass): name = Package Filter address on top (else its position), stock of 8 seats (sneak-click with a seat stores, sneak empty hand takes), goggles, drops its seats when broken.
- **Rider Call Button** (`rider_call_button`, any face): pressed next to a station with no spare seat, sends an empty seat from the nearest station that has one and can reach it.
- **Departure Board**: the display source `departure_board` on the station (name, seats, last destination, reachable stations with distance); no new block.
- Recipes `recipe/crafting/travel/`; advancements `kinetic/rider_trolleys` (child of `overhead_line`), `kinetic/express_riders`.
- **Tested** with a temporary game test (deleted): a gravity route between two stations, ride with a held seat (dismounted, seat returned), then a call that moved a stocked seat to the other station. Not tested: a Drive Wheel line, free ride, sneak dismount, logout mid-ride, the picker screen, the seat renderer, models and textures (never seen in a client), Sable, Display Link.

## Chat 2: ziplines
- **Cable Anchor** (`cable_anchor`, any face): up to 4 links, stored at both ends as offsets (`CableAnchorBlockEntity`). Cable items link two anchors by clicking one then the other; 1 cable per 8 blocks of span; refused across a Sable sub-level, when blocked, too long or full. Sneak empty hand (or breaking an anchor) cuts and refunds at that anchor.
- **Cables**: `rope_cable` (span 32, rides up to 1 block/tick) and `steel_zip_cable` (span 96, up to 1.5; gated Steel plates). The id `steel_cable` is already a Steelworks block.
- **Riding** (`ZiplinePulleyItem` / `PoweredPulleyItem` on an anchor): takes the rideable cable closest to the look direction, then carries on (16 spans max) without turning back. Gravity needs a drop of 1 in 32, speed 0.3 + 2 x slope. `motorised_winch` beside the destination anchor: |RPM|/64 up to 2 from 16 RPM, any slope, stress 4. `powered_pulley`: at least 0.5 anywhere; a Copper Backtank pays (100 rides) instead of durability. Sneak drops off.
- **Arrival Brake** (`arrival_brake` beside the last anchor): slows the last 6 blocks, sets the rider down, redstone pulse (10 ticks). Without one, a ride faster than 0.6 throws the rider on.
- **Package Runner** (`package_runner` beside an anchor): every 20 ticks sends its waiting package (slot 0, insert only) along the first cable that runs away from it, to the next runner (slot 1, extract only) or drops it at the end. Redstone holds it. Only loaded spans.
- A ride ends early when the next span's cable is gone or a full block is where the rider's body is.
- Anchor and runner blocks pass clicks with a held item through to the item (`SKIP_DEFAULT_BLOCK_INTERACTION`).
- Recipes `recipe/crafting/travel/`; advancements `kinetic/ziplines`, `kinetic/parcel_lines`.
- **Tested** with a temporary game test (deleted): linking by clicking, downhill / uphill route rules, a ride to a brake, a parcel between two runners, cutting. Not tested: winch, momentum throw, multi-span rides, cable and ride renderers, models and textures (never seen in a client), Sable.

## Chat 3: ropeways
- **Support Tower** (`support_tower`, always upright): a `CableAnchorBlock` subclass, so cables and ziplines treat it as an anchor. A ropeway runs only through towers (33 at most, `RopeLine`), from a tower with exactly one cable; loaded chunks past the end are trusted from the last scan. The tower remembers its station.
- **Drive Station** (`ropeway_drive_station`, beside the end tower, shaft horizontal, stress 8): hang 1-16 carriers of one kind (one per 4 blocks of loop). Speed |RPM|/64 from 16 RPM, capped by the carrier. Rebuilds the line and resyncs every 40 ticks. Sneak empty hand takes everything back.
- **Carriers**: `chairlift` (1 rider, 0.5), `gondola` (4, 0.6), `cargo_bucket` (items, 0.75), `express_gondola` (4, 1.5, every span steel; gated Titanium + Thermal Mechanism).
- **Boarding**: empty-hand click on the station or a tower queues the player for the next car passing that tower (middle towers: the way you look; stay within 7 blocks). The ride goes to the end of that direction, sets riders down like a zipline, and frees the car. Sneak gets off; a cut cable ends the ride.
- **Cargo**: a bucket passing the station takes a stack from its 9 slots (funnels insert only; redstone stops loading) and empties into any item handler beside the far tower, keeping what does not fit.
- The loop hangs 0.75 blocks either side of the cable; cars pass through terrain (no collision check, unlike ziplines).
- Recipes `recipe/crafting/travel/`; advancements `kinetic/ropeways`, `kinetic/express_ropeway`.
- **Tested** with a temporary game test (deleted): cargo to a chest at the far end, then a car ride with a pig to the far tower. The test had to force-load the line's chunks (a pig loads none). Not tested: queued boarding by a player, several riders, the return leg, models, textures and renderers (never seen in a client), Sable.

## Minecart lines (chat 4)

`travel/rail/`, registered by `Rails` (items in the Fast Travel tab and JEI via `Travel.tabItems`). Assets, recipes,
advancements and lang: `tools/travel/gen_travel_chat4.py`.

- **Speed rails** (`SpeedRailBlock` extends vanilla `PoweredRailBlock`): the cap is `getRailMaxSpeed` (NeoForge takes
  `min(rail, cart cap 1.2)`; no mixin). Steel 0.8 blocks/tick + 0.04 extra boost, Titanium 1.2 + 0.1; halved in water.
  Recipes use the gated ingot tags; Titanium also a Thermal Mechanism.
- **`StraightRailBlock`** (base of the other four): straight shapes only, reads redstone itself, never boosts, brakes or ejects
  (a `PoweredRailBlock` with `isPoweredRail=false` is an Activator Rail and would eject riders when powered).
- **Timed Station Rail:** holds carts with a passenger 2/5/10/20 s (R-Click cycles), then sends them on at 0.4; powered or
  empty carts pass. Visit state is in the cart's persistent data `cemr_station`.
- **Brake Rail:** caps speed at 0.15; powered = off.
- **Cart Dispenser Rail:** rising redstone edge spawns one vanilla cart taken from an inventory below or beside it.
- **Cart Catcher Rail:** stores the cart item in an adjacent inventory and ejects the rider; loaded carts or no room = held;
  powered = pass.

## Launchers (chat 5)

`travel/launch/`, holder `Launchers` (items in the Fast Travel tab and JEI via `Travel.tabItems`), generator
`tools/travel/gen_travel_chat5.py`. Numbers are copied by hand into its lang text.

- **Launch Cannon / Compressed Launch Cannon** (`CannonTier`: range 96 / 384, speed |RPM|/64 from 0.5 up to 1.5 / 3 blocks a
  tick, stress 8 / 16, needs 16 RPM). Aim: R-Click a marker (stored in the player's data), then the cannon; sneak-click
  clears. Empty-hand R-Click flies; a redstone rising edge launches every living entity on top. Fire gated (compressed
  also Thermal).
- **Flight** (`LaunchArc`, entity `launch_ride`): a parabola fixed at launch, advanced by server and client. The arc is
  checked for blocks once (three heights tried, else "blocked"); in flight only the current point is checked. Arrival
  teleports onto the marker; sneaking or an obstacle drops the rider. Either way the next fall does no damage
  (`Launchers.softLanding`, `LivingFallEvent`). Refused across Sable sub-levels.
- **Launch Marker**: 3 px plate, 10-tick redstone pulse on arrival.
- **Rescue Net** (`rescue_net`, not the Package Cannons' `landing_net`): no fall damage, no bounce; from a Safety Net. Its
  shape is 5 px so the game counts it as the block landed on.
- **Angled Launch Pad**: throws the way it was placed; R-Click cycles strength 1-3; soft landing.
- **Updraft Vent**: shaft from below, stress 4, column |RPM|/8 blocks (16 at most, ends at a full block), lifts living
  entities and items, sneaking sinks. One small entity query per powered vent per tick.
- Advancements `kinetic/launchers`, `kinetic/long_shot`.
- **Tested** with a temporary game test (deleted): a powered cannon landed a pig on a marker 40 blocks away unharmed; a
  vent lifted a pig. Not tested: a player's flight and aiming, redstone launch, the pad, the net, models and textures
  (never seen in a client), Sable.

## Personal flight (chat 6)

`travel/flight/`, holder `Flight` (items in the Fast Travel tab and JEI via `Travel.tabItems`), client
`travel/client/FlightClient` + `GliderLayer`, generator `tools/travel/gen_travel_chat6.py`. Numbers are copied by hand
into its lang text.

- **Gliders** (`GliderItem`, chest slot, `canElytraFly` / `elytraFlightTick`, no mixin): Canvas 240 s of flight,
  horizontal drag 0.985, cap 0.9, repairs with Leather; Steel 900 s, no drag, cap 1.8, repairs with gated Steel plates.
  Drag and caps are applied on the flying client. Wings are a vanilla `ElytraLayer` subclass on players and armor stands.
- **Fuel** (`FlightTank`): jerrycan fuels in `Canisters.FLUID_CONTENT`, item fluid handler (Spouts fill it). Tag
  `fluid/jet_grade_fuels` (jet, bio jet, rocket kerosene) burns half as fast.
- **Jetpacks** (`JetpackItem`, chestplate): 2000 / 6000 mB, 2 mB a tick of thrust. Thrust starts after jump is held 6
  ticks in the air; Titanium also hovers on sneak. The client moves and sends `JetpackThrust.Input` on change; the
  server burns, resets fall distance and zeroes `aboveGroundTickCount` (`ServerGamePacketListenerAccessor`, else vanilla
  kicks for floating). HUD line bottom right. Combustion gated (Titanium also a Thermal Mechanism).
- **Glider Booster** (1000 mB, 100 a burst, 30-tick cooldown, only while gliding; Fire gated).
- **Fuelling Stand** (`fuelling_stand`, 8000 mB, pipes fill only, comparator, goggles): R-Click with a jetpack or booster
  fills it (sneak gives back), empty hand tops up the worn jetpack.
- Advancements `kinetic/gliders`, `kinetic/jetpacks`.
- **Tested** with a temporary game test (deleted), with Sable: stand fill and transfer to a worn jetpack and a booster,
  jet grade cost, glider hook, one server thrust tick. Client resources load. Not tested: actual flight and its feel,
  drag numbers, hover, HUD, wing and jetpack rendering in game.

## Deeper lines (chat 7)
Generator `tools/travel/gen_travel_chat7.py`; no new mixins, `trolley/` untouched.
- **Rider Switch** (`rider_switch`, a rail part with a plain `RailPartBlockEntity`): a free ride's route ends on it (`RiderRoutes.follow`) and `RiderSeatEntity.end` swaps in a new seat down the branch closest to the look, never back. Picker rides and trolleys pass through.
- **Transfers** (`Journeys`): Boarding Stations within 10 blocks (same Sable frame) are an interchange; the picker lists their lines' stations too, up to 3 changes (fewest first). The entity keeps only the `goal` and replans at the end of each leg, teleporting the rider to the next station. A borrowed seat cut short goes back to `home`.
- **Tandem Seat** (`SeatTier.TANDEM`, 1.5, 2 riders): at departure takes the nearest free player within 4 blocks, else an animal the rider has leashed (the lead drops).
- **Cable Junction** (`cable_junction`, shares the anchor's block entity type; `maxLinks()` 8): rider routes end on it and `ZiplineRideEntity` rehooks down the cable looked at, excluding the one it came by. An Arrival Brake beside it ends the ride there. Parcels pass straight.
- **Mid-Station** (`ropeway_mid_station`, a `SupportTowerBlock` subclass): a boarding rider's car ends at the next unpowered one (checked at boarding); `RopeLine.nodeAt` finds the set-down tower.
- **Compressed Drive Station** (`compressed_ropeway_drive_station`, own block entity type, Thermal gated): 32 carriers, 64 spans, stress 16.
- **Tested** with a temporary game test (deleted): switch stop and branch choice, two-leg planning, junction routes and parcels, block entities placing. Not tested (no rider in a test world): the actual swap at a switch, junction or transfer, Tandem passengers, the Mid-Station set-down, models and textures in a client, Sable.

## Walkways and lifts (chat 8)
Package `travel/walk/` (`Walks` registers), generator `tools/travel/gen_travel_chat8.py`, no mixins.
- **Moving / Express Walkway** (`moving_walkway` pre-Bronze, `express_walkway` Steel): kinetic, shaft along the travel axis, rotation sign sets the direction. rpm/320 up to 0.4 blocks per tick (express rpm/160, up to 0.8), stress 1 / 4. `stepOn` adds velocity on both sides; sneaking stands still. The plate must stay 4 px high or `stepOn` hits the block below.
- **Escalator** (`escalator`, facing = uphill): same, up to 0.3, stress 2. `EscalatorBlockEntity` passes rotation diagonally to the next step (custom propagation), so one motor runs a flight.
- **Paternoster Lift** (`paternoster_lift`, shaft Y): positive rotation lifts, rpm/256 up to 0.5, sneak hovers, unpowered slows falls; stress 2. Back wall is the only collision.
- **Passenger Tube + Tube Station** (`passenger_tube`, `tube_station`, Brass): `TubeRoutes` searches the tube (1024 blocks) on click only; sneak-click cycles the destination. Station powered from below, rpm/128 clamped 0.2..1.5, stress 8. `TubeRideEntity` follows the block path on both sides; dismounting early or a broken tube sets the rider beside the closer end. Stations in the air drop the rider (soft landing).
- **Slide Pole** (0.45, sneaking 0.1) and **Spiral Chute** (0.9, sneaking 0.3): unpowered, down only, no fall damage.
- **Flow state:** walkways, escalator and lift carry `flow` (still / forward / back) set by `FlowBlockEntity` for the animated belt textures.
- Advancements `kinetic/walkways`, `kinetic/passenger_tube`.
- **Tested** with a temporary game test (deleted): diagonal rotation up a 4-step flight, walkway carry and lift speed, tube routing and a full ride with a pig. Not tested: a player riding any of them, models and animation in game, slide pole and chute, Sable.

## Water routes (chat 9)
`travel/water/`, holder `Waterways`, no mixins, no new vehicles (vanilla boats and rafts). `Boating` finds boats near a segment (Sable frame conversions live there) and steers them: at `speed` along it, drawn onto the line, never slowing a faster boat.
- **Current Jet / Express Jet** (`current_jet`, `express_jet`): shaft in the back, faces the push (placed the way you look, sneaking reverses). Range 24 / 48, cut where the line's level and the one above are both full blocks; 16 RPM minimum, rpm/256 up to 0.5 and rpm/128 up to 1.0; stress 4 / 8. Gates: andesite; express also gated Steel plates.
- **Tow Winch** (`tow_winch`, beside a Cable Anchor): the server traces up to 16 spans (straightest way, never back) and syncs the line; boats within 2 blocks and up to 8 below are towed away from the winch, rpm/256 capped 0.6 rope / 1.0 steel; redstone stops it; stress 4.
- **Lock Gate** (`lock_gate`): waterloggable full block; open = no collision. Click or redstone, touching gates (32) move together. Registered `forceSolidOn` so water cannot wash it away.
- **Lock Pump** (`lock_pump`, shaft below): redstone fills the walled space above up to 1-8 layers (click cycles, default 3), else drains; a layer over 48 cells or holding another fluid is left out. One layer every max(10, 1280/RPM) ticks; stress 8. Gates count as walls. Boats in the chamber are lifted with the surface (under water they would sink and eject).
- **Mooring Stage** (`mooring_stage`, waterloggable plate, faces the way out): holds boats above it; click, redstone or a 5/10/20 s timer (sneak-click) releases them at 0.6 for 40 ticks.
- **Guide Buoy** (`guide_buoy`, placed on water): click one then the next (32 blocks, same Sable frame) to chain; sneak-click unchains. Boats within 2.5 of a link move at 0.35 towards the next buoy.
- Recipes `recipe/crafting/travel/`; advancements `kinetic/water_routes`, `kinetic/boat_locks`.
- **Tested** with a temporary game test (deleted) on unmanned boats: jet push, buoy chain, mooring hold and redstone release, tow, lock fill (no leak past the gate), boat rise and drain. Not tested: a player-steered boat (the client path), Express Jet, gate clicking, buoy linking by clicking, mooring timer, models and textures in a client, Sable.

## Wearables (chat 10)
`travel/wear/`, holder `Wearables`, generator `tools/travel/gen_travel_chat10.py`, no mixins. All boots render as iron boots.
- **Roller / Steel Skates:** server-side speed modifier (+60% / +90% on `tags/block/skate_surfaces`, +10% / +20% elsewhere; kept in the air); Steel also +0.5 step height. Gates: andesite; Steel plates.
- **Rail Grinders** (Brass): sprinting (or moving 0.25+) onto any `BaseRailBlock` grinds along its shape, +0.02 per tick up to 0.7; sneak gets off. Client-side (`isLocalPlayer`), world rails only (not Sable sub-levels). Empty-hand R-click on a Cable Anchor starts a normal unpowered zipline ride carrying the boots (1 durability).
- **Magnet Boots** (Brass): touching `tags/block/magnetic_surfaces`, walking into it climbs 0.15, sneak holds, else slides 0.1; no fall damage while touching; standing on it gives full knockback resistance. Magnet Boots needed no mixin.
- **Steel / Titanium Grappling Hook:** `GrapplingHookItem.Tier` range 20 / 32 / 48, pull 1.15 / 1.6 / 2.1, cooldown 30 / 25 / 20 ticks. Titanium is Thermal gated.
- Advancements `kinetic/skates`, `kinetic/grapples`. Not tested in game: any of the movement (needs a real player), textures.

## Network and stations (chat 11)

`travel/station/`, holder `Stations`, client `RouteMapScreen` and `SignpostRenderer`, generator `tools/travel/gen_travel_chat11.py`. All Andesite gated (the Season Pass is Brass).
- **Route Map Table:** reads the nearest Boarding Station within `Journeys.TRANSFER_RANGE` (10) and sends up to 48 `Journeys.destinations` (packet `route_map`); the screen is north-up, lines run from the home station, coloured by line changes.
- **Waypoint Signpost:** named with a Name Tag (BE plus `SignpostData`, per-dimension SavedData, so reading never scans); empty hand lists the 6 nearest named posts with compass direction, same Sable frame only.
- **Tickets:** `ticket`; the Ticket Punch stamps the other hand's Tickets (into `punched_ticket`) or `season_pass` with its anvil name (custom data `PassLine`, "" for unnamed).
- **Turnstile:** 1.5-high collision, opens 40 ticks for a punched ticket (consumed) or Season Pass; a punch click restricts it to that line ("" = any); redstone holds it open, comparator 15 while open; never closes on a mob or player inside.
- **Station Announcer:** action bar + chime to players within 16 blocks, on a redstone rising edge or `ringAround` (called from `RailPartBlockEntity.landed` and `RiderSeatEntity.end` when arrived). Name Tag message wins over "Now arriving at <station beside it>".
- **Decor** (from `tools/decor/gen_decor.py`): Station Tile, Hazard Platform Tile, Station Bricks, Platform Pillar.
- Advancements `kinetic/wayfinding`, `kinetic/fare_please`. Tested with a temporary game test: punching, line-restricted entry, auto-close, redstone hold, signpost naming. Not seen in game: the map screen, signpost text, models, announcer.

## Tables for new parts (`travel/TravelKit`)
New rails, walkways, escalators, launch cannons and pads, seats and ropeway carriers: one entry in `tools/tables/travel_table.py`, then `gen_travel.py` (writes `travel/GeneratedTravel`). Gliders, jetpacks, skates and climbing boots: the `glide`, `flight`, `skates`, `climb` kinds of `gear_table.py` (`gen_gear.py`). Formats in the table docstrings.
- The look is a copy of a sibling's blockstate, models and textures in the entry's colour, and the block and item tags the sibling is in (`tools/tables/travel_art.py`).
- Generated walkways, escalators and cannons join the sibling's block entity type through `BlockEntityTypeAddBlocksEvent`, so renderers and behaviour are shared.
- The tiers (`SeatTier`, `CarrierTier`, `CannonTier`, glider, jetpack and skate `Tier`) are plain classes with static constants, not enums. A ropeway car saves its carrier as `TierId`; old saves hold the index `Tier`.
- Not tables: Paternoster, tubes, poles, ziplines, boats, stations, grapples, magnet and grinder boots (one of a kind, no family yet).
- A new part gets no advancement or Ponder scene by itself.

## Polish (chat 12)
- **Ponder:** 15 step scenes in `tools/tables/scenes_table.py` ("# Fast Travel") cover seats, switches, ziplines, parcels, ropeways, minecart lines, launchers, the vent, the jetpack stand, walkways, lifts, tubes, water routes, locks and fare gates. Cables are not drawn in the scenes (they live in block entity data). New parts from `travel_table.py` still need their id added to a scene's `for`.
- **Decor** (`gen_decor.py`): Station Railing, Station Lamp, Station Bench, Timetable Board, Tower Lattice, Tower Footing, Canopy Roof set.
- Advancements were already added by each chat. Ponder scenes are not seen in game.

## Audit (chat 13)
- Read the ride entities, ropeway, cable, rail, water, flight and station code. Fixed: the Cart Catcher Rail holds carts that carry a Create contraption (it used to eject it); Cable Anchors, Junctions, Support Towers and Mid-Stations are in `create:non_movable` (a moved anchor kept its links while the far end was not told, which could refund a cable twice).
- Left as they are: a Tow Winch queries boats once per span per tick (up to 16); starting a zipline ride can load far chunks once; gates and recipes pass the balance checks. Still nothing was played in a client.

