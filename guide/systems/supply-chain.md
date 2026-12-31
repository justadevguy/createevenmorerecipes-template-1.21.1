# Supply Chain

Fluids, tracking, factories and contracts on top of Create's logistics (plan `guide/plans/archive/supply-chain-plan.md`). Code: `supply/` (chat 2: `supply/tracking/`); generators `tools/supply/gen_supply_chat1.py` and `gen_supply_chat2.py`; lang, recipes, models, loot, tags and the advancements come from them.

## Fluid stock (chat 1)

### The stand-in
- A fluid in a network summary is a `fluid_stock` item (`FluidStockItem`, component `stock_fluid`, stack size 1, never obtainable, in `HIDDEN_FROM_TABS`) whose count is **mB**. `InventorySummary` keys by item and components, so it sits beside items. `FluidStock.of / is / fluid / totals / format`.
- Anything that walks a summary as items must skip or special-case stand-ins (`getTotalCount` includes their mB; a filter lookup goes through `FluidStock.itemsMatching`, as the Stock Sensor and Smart Pump do): Network Monitor totals, Stock Catalog, Network Gateways and the trolley Gauge Station (a gauge in fluid mode) skip them; `CanisterStock.amountOf / fluids` count them with the canisters.
- Rendered by `FluidStockRenderer` (model `builtin/entity`): the fluid's still sprite, tinted.

### Blocks
| Block | id | What |
| --- | --- | --- |
| Fluid Stock Link | `fluid_stock_link` | a `RankedLinkBlock` (rank 0) with BE `FluidStockLinkBlockEntity extends PackagerLinkBlockEntity`; only works on a Fluid Packager; offers the tank behind it |
| Fluid Marker (item) | `fluid_marker` | right-click a tank, or with a container in the other hand; sneak in air clears |
| Dispensing Tap | `dispensing_tap` | fills the held container straight from the network's tanks (same dimension, no packages) |
| Tank Farm Board | `tank_farm_board` | totals per fluid: goggles (8 rows), chat on right-click, Display Source `tank_farm`, comparator = fill of all tanks; re-read every 20 ticks |

- Recipes (Brass level): link = Stock Link + Fluid Pipe + Logistics Mechanism; marker = paper + electron tube; tap = Copper Casing + Fluid Pipe + Electron Tube + Logistics Mechanism; board = Copper Casing + Display Board + Electron Tube + Logistics Mechanism.
- Tap and Board extend `NetworkBlockEntity` (network from the item's `Freq`, tuned by clicking a link with the item). `NetworkTanks` lists the tanks behind a network's Fluid Stock Links, each multiblock once (`NetworkTanks.key` is its controller).

### How an order runs
- The link overrides `fetchSummaryFromPackager` and `processRequest`. Link Filter / Reserve / Gate / Quota plates therefore do nothing on a Fluid Stock Link.
- `processRequest` plans min(asked, tank, capacity of the buffered empty canisters), less what this order already planned on the same tank or packager (`PLANNED`), so links that share one never promise the same fluid twice. `FluidStockLinkBlockEntity.shippable(network, standIn, ignored)` is the same sum for a whole network: use it, not the summary, to ask "can this be sent".
- `FluidPackagerBlockEntity.attemptToSend` gives Create the canister requests alone (it ignores the link index, so mixed queues lost their last-package mark), then hands fluid to `FluidPacking.send`: it fills empties (the last partly, so the amount is exact), at most 9 a package, with Create's order fragment data. No empties = the request is dropped.
- **Closing an order** (`LogisticsManagerMixin.closeFluidOrder`): Create marks the last link only when the last entry is covered in full. Fluid can come up short, and a Repackager would then hold the whole order for good. An order with a stand-in is closed at the highest link index that answered; orders without fluid are untouched.
- `LogisticsManagerMixin.fluidLink`: a Fluid Stock Link has no `InventoryIdentifier`, so Create does not take it for a second link on the packager's inventory and drop one of the two (a Stock Link beside it keeps offering canisters). The link dedupes the tank itself (lowest `linkId` of the network reports it).
- Promises: a link whose tank level rises tells the network's promise queue (`lazyTick`, only the link that reports the tank; what was packed is taken off the level it compares with; an unreachable tank resets it). Unpacking canisters into a tank tells the restocker gauges on that block (`FluidGauge.arrived`).

### Factory Gauge fluid mode (`FluidGauge`, `FactoryPanelBehaviourFluidMixin`)
- A marker put in the filter becomes the stand-in. The gauge shows and compares **buckets**; orders and promises are mB.
- Restocker: on a Fluid Packager or Tank Port; level = that tank; one order is at most `RESTOCK_CAP` = 16 B. It promises only what links really planned, never orders from its own tank, and obeys Gauge Priority, Guard and Ledger (their amounts are buckets on a fluid gauge).
- Recipe mode: inputs are buckets, limited by `shippable` (`FactoryPanelBehaviourFluidMixin`, priority 1100, runs outside the Logistics Extensions wraps); a fluid output is promised in mB and fulfilled by the link's rising tank.

### Stock Keeper (`mixin/client/StockKeeperFluidMixin`)
- Amounts draw as `12.5B`; click 1 B, Ctrl 10 B, Shift 16 B; scroll 1 B, Ctrl 10 B. Search finds the fluid's name.

### Tested (chat 1)
- Temporary game test (deleted): water 7,000 mB beside 40 iron on one network; a mixed order packed exactly 2,500 mB; Tank Port unpacked it; restocker gauge filled the tank to 4,000+ mB and cleared its promise; tap filled a bucket.
- Not seen in a client: stand-in icon, Stock Keeper counts and clicks, the three block models, goggles, Display Link.

## Tracking (chat 2)

### Numbers and history
- Components `tracking_number` and `package_priority` on the package; history in `PackageLedger` (SavedData `createevenmorerecipes_packages` on the overworld): 2000 shipments, 12 events each (the first is kept), priority rules (32).
- Numbered when a packager puts a box on the tray or into its exit queue (`PackagerBlockEntityTrackingMixin`; `FluidPacking.send` calls `Tracking.packed` itself). A re-sent box keeps its number. **A box with neither address nor order is not numbered**: numbers would make equal boxes unstackable and different in every filter and storage. The Repackager's new boxes are not numbered; a box it passes on whole is in transit again (`RepackagerTrackingMixin`).
- Arrival (`DELIVERED`): a packager's `unwrapBox` (`PackagerUnwrapTrackingMixin`, also the Repackager; the Fluid Packager calls `Tracking.delivered`), or a player opening the box (`PackageItemTrackingMixin` on `PackageItem.open`; using a box without sneaking throws it, which is no arrival). A box that ends in a depot or frogport stays in transit.
- Overdue = in transit with no event for 10 minutes (`PackageLedger.OVERDUE`).

### Priorities and the queue
- A rule (address pattern as Create matches addresses, level 1-3, the trolley Priority Tag's names) gives a box its level when packed (a re-addressed box loses the old level); `Tracking.enqueue` puts it before the first lower one in the exit queue. The box already on the tray is not displaced.
- Only the packager's `queuedExitingPackages` is reordered: Create has no separate request queue, so the order's fragments are unchanged (a Repackager waits for all of them anyway).
- Queue viewer: up, down, cycle priority, take out (the player gets the box; a gauge's promise for it expires by itself; a taken fragment leaves its order incomplete until that box is sent on).

### Blocks and items
| Id | What |
| --- | --- |
| `tracking_tablet` | use: shipments, history, rules (offhand package selects it); sneak-use a packager: its queue |
| `scan_post` | inline (belt, chute, funnel): logs tracked boxes; right-click a package numbers and scans it, a Name Tag names the post; comparator 15 for 1 s; Display Source `scan_post` |
| `lost_package_office` | every 2 s takes `PackageEntity`s lying 30 s within 12 blocks, not riding anything (18 held); hopper or empty hand extracts; comparator, goggles; Display Source `lost_package_office` (minutes overdue) |

- Recipes: tablet = Brass Sheet + Electron Tube + Display Board + Logistics Mechanism; post = Brass Casing + Electron Tube + Redstone + Logistics Mechanism; office = Brass Casing + Barrel + Package Frogport + Logistics Mechanism.
- Packets (`TrackingPackets`): rule and queue changes need the tablet in hand; queue changes also 12 blocks reach and the row's tracking number still at that index.

### Tested (chat 2)
- Temporary game test (deleted), also with Sable: tray box numbered, an "urgent" box jumped two queued ones, unwrap marked delivered, hand scan numbered a loose box, the Office took a lying box, ledger saved.
- Not seen in a client: both screens, the three models, goggles, Display Links, queue buttons.

## Mixin review (chat 3)
- Fixed: the bugs behind the bold and mixin notes above, plus a multiblock tank counted once per block position, promises made without empties, bucket/mB mix-ups in the gauge plates, filled containers from the tap landing in armour slots, the Fluid Production Port not marking arrivals.
- Temporary game tests (deleted), with and without Sable, 50 checks: 12 B multiblock counted once; restock of 5 B conserved, delivered and settled; two packagers on one tank asked for 9,000 of 7,000 mB pack exactly 7,000 and the order completes in a Repackager; iron + fluid completes with and without empties; canisters + fluid from one packager; plain iron orders unchanged; promises and ledger equal after a save and reload; priority, pass-on, throw and open.
- `StockKeeperFluidMixin` applies in a real client (class loaded); its drawing and clicks were not seen. The recipe-mode input limit has no test of its own, and tick cost was judged by reading, not profiled.

## Control centre (chat 4)

Code `supply/control/` (holder `ControlCentre`, registered from `SupplyChain`), screens `supply/client/StockScreen` and `RulesScreen`, generator `tools/supply/gen_supply_chat4.py`.

| Id | What |
| --- | --- |
| `network_monitor` (network tier block, extended) | right-click: stock list, reserve, order to an address, graph; samples every 10 s (180 kept, items only): arrived, left, watched stack's level; goggles items per minute; Display Source mode "Throughput" |
| `stock_alarm_panel` | 6 rows of min / max (0 = no max), read every 20 ticks; redstone 15 while any row is out, comparator = rows out; Display Source lists them |
| `order_scheduler` | 6 rows of counts, address, timer off / 30 s / 1 / 5 / 10 / 30 min, rising redstone edge, "Send now"; a filled Order Slip on it copies order and address; partial stock is sent; Display Source seconds left |
| `network_remote` | tuned on a link or control block; the monitor's screen (no graph) anywhere |

- Rows: right-click with an item or Fluid Marker (mB, shown in buckets); empty hand opens the screen. Recipes: Brass Casing / Sheet + Electron Tube + Logistics Mechanism + lamp (alarm), clock (scheduler), Transmitter (remote).
- Packets (`ControlPackets`): every press checks the network lock (`Create.LOGISTICS.mayInteract`) and 12 blocks' reach (through `SableCompat`), or the held remote.

### Reservations (`Reservations`, SavedData per network, 32 stacks)
- Mixins: `LogisticsManagerMixin` cuts the order at the head of `findPackagersForRequest` (an order with crafting recipes that would be cut is emptied) and lowers `getStockOf` (restocking gauges); `FactoryPanelBehaviourReserveMixin` lowers the input count of recipe gauges, so no gauge promises what will not be sent.
- A caller that records what it ordered must count with `Reservations.free` / `unreserved` (Order Slips, both Production Ports; trolley `OrderBook` is covered by `getStockOf`). `Dispensing Tap` respects them too.
- The Stock Keeper still shows the full stock and sends less; Stock Sensors and the Tank Farm Board count reserved stock.

### Tested (chat 4)
- Temporary game test (deleted), with and without Sable: reserve 80 of 100 cuts a slip to 20, a later request sends nothing; alarm row and redstone; scheduler send, save/load, redstone pulse; monitor counts arrivals.
- Not seen in a client: both screens and the graph, the three models, goggles, Display Links, the Remote; no gauge test with a reservation.

## Smart factories (chat 5)

Four Grand Multiblock hatch roles (`HatchRole.SUPPLY`, `DISPATCH`, `FLUID_SUPPLY`, `MAINTENANCE_BIN`; blocks, textures and recipes from `gen_multiblocks.py`) and the Factory Floor Board (`multiblocks/FloorBoard*`, `tools/supply/gen_supply_chat5.py`). Hatches have no ticker: `MultiblockControllerBlockEntity.driveSupply` runs `multiblocks/FactorySupply` every 5 s for the hatches the last scan found.

| Id | What |
| --- | --- |
| `gm_supply_hatch` | orders item ingredients (one slot per ingredient, one to two cycles, at most a stack) |
| `gm_fluid_supply_hatch` | orders fluid ingredients as stand-ins (never more than the tank holds) |
| `gm_maintenance_bin` | best lubricant below 2000 mB up to 4000; catalyst below 8 up to 32 (with a Catalyst Basket) |
| `gm_dispatch_hatch` | packs up to 9 output stacks into an addressed package held until taken |
| `factory_floor_board` | Link Tool: click board, then up to 8 controllers within 64 blocks; goggles, chat, Display Source, comparator = problem count |

- Tuning: `SupplyHatchItem` (Create's `LogisticallyLinkedBlockItem.assignFrequency` casts the block to `IBE`, so it is not used). Address: named Name Tag or Order Slip on the hatch.
- Arrivals: the Supply / Fluid / Bin capabilities count what is put in; what was ordered and not yet seen is "pending" (forgotten after 60 s, not saved). Arrival needs a Packager (items) or Fluid Packager (fluid) against the hatch; a Packager with a Stock Link would offer the inputs back to the network.
- Recipe choice: a Recipe Card or set Fluid Marker on the controller or a supply / dispatch hatch (`choose`); it also restricts what the structure runs. Sneak + empty hand on either clears it. Order target: the locked recipe, else the last one run, else (with a choice) the first matching.
- Comparator: supply hatches 15 while the network lacks something; Dispatch 15 while a package waits.

### Tested (chat 5)
- Temporary game test (deleted): Charcoal Pit Mound, barrel + packager + Stock Link: supply ordered and packed 32 logs, dispatch boxed the output, board listed the structure. Force-load chunks around any network in such a test (a link outside ticking chunks drops off the network).
- Not tested in game: fluid and maintenance ordering, Recipe Card / Marker choice, hatch tuning by clicking a link, arrivals through a real Packager, visuals.

## Contracts (chat 6)

Code `supply/contracts/` (holder `Contracts`), screen `supply/client/ContractScreen`, generator `tools/supply/gen_supply_chat6.py` (blocks, recipes, every contract and exchange JSON, lang). No mixins, no tickers except the board's 1 s re-read.

| Id | What |
| --- | --- |
| `freight_office` | screen: offers, taken contracts, voucher exchange; a clipboard used on it drops that contract |
| `delivery_dock` | one clipboard; item + fluid capability, takes only what is missing (a package only when all of it is wanted); vouchers wait inside; comparator progress, 15 with vouchers; Display Source |
| `contract_board` | wall board of the placer's taken contracts: goggles, chat, Display Source, comparator = count |
| `contract_clipboard` (item) | from the office; component `ContractRef` mirrors the ledger (refreshed every 40 ticks); on an Order Scheduler it loads what is missing |
| `freight_voucher` (item) | pay; only the exchange takes it |

- **Ledger** (`ContractLedger`, SavedData `createevenmorerecipes_contracts`, per player): reputation, 4 offers (redrawn every 10 min or for 2 vouchers), taken contracts with progress. It is the truth: a copied clipboard cannot be filled twice; a dropped or filled one reads "closed".
- **Levels** 1-5 (Courier, Hauler, Shipper, Freighter, Magnate) at 0 / 50 / 150 / 350 / 700 reputation; taken contracts max level + 1.
- **Datapack:** `data/<ns>/freight_contract/<name>.json` = `level`, `items` (`SizedIngredient` flat: `item`/`tag` + `count`), `fluids` (`SizedFluidIngredient` flat: `fluid`/`tag` + `amount`), `vouchers`, `reputation`, `weight`; title is lang `contract.<ns>.<name>`. `freight_exchange/<name>.json` = `item`, `count`, `cost`, `level`.
- **Vouchers never buy metal or gated items:** the generator's `check_exchange` refuses them (our own offers; a datapack is free to add what it likes).
- Recipes (Brass level): office = Brass Casing + Lectern + Electron Tube + Logistics Mechanism; dock = Brass Casing + Chute + Electron Tube + Logistics Mechanism; board = Andesite Casing + Display Board + Paper + Logistics Mechanism.
- For chat 7: `ContractRef` carries its own lines, but the dock matches them against `ContractDefs` by id, so player-posted contracts need their own lookup there.
- **Tested** (temporary game test, deleted): all contracts and exchange offers load; a dock filled one by items and packages (a box with a stray stick refused) and one by fluid across a reload, paid vouchers and reputation; a dropped clipboard refused; the board counts.
- Not seen in a client: the office screen and its buttons, the three models, goggles, Display Links, the Order Scheduler taking a clipboard.

## Advanced and multiplayer contracts (chat 7)

Generator `tools/supply/gen_supply_chat7.py`; the new contracts are lines in `tools/tables/contracts_table.py`.

- **Terms** (`ContractRef.Terms`; contract JSON keys `time`, `standing`, `courier`): rush contracts vanish at their deadline (the ledger drops them on every `get`); standing ones restart with `round + 1` and pay each round; courier ones add a Sealed Crate line.
- **Sealed Crate**: handed out with a courier contract, stores instance, the taker's position and dimension. The dock takes it only `courier` blocks away (`SableCompat.distanceSqr`), same dimension.
- **Standing contracts from the network**: a standing clipboard used on an Order Scheduler makes it follow the contract: the whole round's missing items are ordered once (never partial), again after the round is filled. Loading a slip ends it.
- **Player Order Board**: owner clicks with items, upper part asks (6 lines, 999 each), lower part (the tray, below 6/16) holds payment (9 stacks). One courier takes the job (sneak, empty hand); deliveries by hand, funnel or package. Filled: owner collects the goods (or pipes them out), courier the payment. Only the owner can break it; comparator = progress, 15 when filled.
- **Company Ledger**: every player with a filled contract, best reputation first (goggles, chat, Display Source, comparator = leader's level x 3).
- **Tested** (temporary game test, deleted): order board from payment to payout across a reload; standing restart; crate refused near and taken far; rush expiry; the new contracts load. Not seen in a client: models, tooltips, tag texts in the office screen, Display Link.

## Transport links (chat 8)

Generator `tools/supply/gen_supply_chat8.py` (run after the trolley generators). The dock logic lives in `supply/contracts/ContractBay` (clipboards, intake, vouchers); every delivery block holds one.

- **Intermodal Terminal**: `IntermodalTerminalBlockEntity extends DeliveryDockBlockEntity`, 4 clipboards, takes `freight` contracts (only it does), works on a 3x3 floor of Create Industrial Iron Blocks (checked once a second). Trains fill it through a Portable Storage Interface.
- **Trolley Delivery Dock**: a `LoadingStationBlockEntity` with its own bay, unload only; item and tanker trolleys give what the contract still wants and leave.
- **Hatch Feed Station**: an Addressed Station whose address is the hatch it faces; feeds Supply Hatches.
- **Tracking Checkpoint**: a `trolleys_table` control part with `does: scan` (new; adds a "scanned" event for every package riding past).
- **Rail freight contracts**: five `freight: true` lines in `contracts_table.py`.
- **Tested** (temporary game test, deleted): plain dock refuses freight, terminal refuses items until the floor is there, fills and pays; trolley dock takes items and keeps its clipboard across a reload. Not tested: a trolley actually riding into the two stations or past the checkpoint, a train at the terminal, the hatch address match.

## Tiers and decor (chat 9)

Generator `tools/supply/gen_supply_chat9.py` (recoloured copies of the plain models); decor is nine lines in `gen_decor.py`.

- **Compressed Fluid Stock Link**: the plain link's BE type, `LinkRank` -1, so its tank is drawn from first.
- **Compressed Dispensing Tap**: fills the whole held stack of containers in one click.
- **Compressed Delivery Dock**: three clipboards. Recipes of the three Compressed blocks contain a Thermal Mechanism.
- **Steel / Titanium Freight Office**: tier 1 / 2: 6 / 8 offers, +1 / +2 contracts held, +15% / +30% vouchers (fixed when the contract is taken).
- **Compressed Supply and Dispatch Hatches were not made as blocks**: hatches already have `HatchTier` upgrades, so Supply and Fluid Supply Hatches now keep `1 + multiplier` cycles stocked (Cast Iron unchanged at 2). The Dispatch Hatch is unchanged.
- **Tested** (temporary game test, deleted): office tiers' offers and bonus, two clipboards in the Compressed Dock. Not tested: tap stack filling, link rank in a real order, hatch stocking.

## Polish and audit (chat 10)

- **Ponder**: nine `supply_*` scenes in `tools/tables/scenes_table.py`. **JEI pages** of the chats 1-6 blocks: `tools/supply/gen_supply_chat10.py`.
- **Fixed**: a scheduler following a standing contract rebuilds its rows each round (it kept the amounts from when the clipboard was used); a better Freight Office tops offers up instead of redrawing them (that was a free reroll); the Compressed tap recomputes the reservation limit for each container; rush expiry is checked at most once a second.
- Sable game-test run passed. Nothing of chats 7-10 has been played by hand.

## Shared screens, ledger and tables (travel templates chat 2)
- **`util/screen/`**: a block entity implements `ScreenHost` (`screenId`, `screenData`, `mayUse`, `press`); `ScreenPackets.open` sends the data, the one `Press` packet comes back with the reach check (12 blocks, `SableCompat`). `client/ControlScreen` gives the frame, a scrolling searchable list of the compounds in "Rows", number columns (scroll; Ctrl 10, Shift 64) and cycle columns (click), the remove x and a footer. A new screen is a subclass plus a line in `client/ClientScreens`.
- **`util/data/Ledger`**: `Ledger.of(name, codec).get(server)` is a saved string-keyed map (`put`, `remove`, `edit`). Nothing in the mod uses it yet.
- **Stock-linked blocks**: extend `NetworkBlockEntity`; the item is a `LogisticallyLinkedBlockItem` (see `util/board/Boards`).
- **Boards** (`tools/tables/boards_table.py`, `gen_boards.py`, `util/board/`): alarm or order boards with 1-24 rows, one line each. They reuse the Stock Alarm Panel and Order Scheduler logic; alarm boards may give each rule a priority (signal 5/10/15). No Ponder scenes yet (chat 3).
- **Contracts** (`tools/tables/contracts_table.py`, `gen_contracts.py`): new Freight Office contracts and voucher offers. The shipped ones stay in `tools/supply/gen_supply_chat6.py`.
- The older screens (Stock, Rules, Tracking, Queue, Contract) keep their own code.
