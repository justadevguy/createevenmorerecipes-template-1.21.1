# Fluid Expansion II update: the fluid table

Part of `guide/systems/fluid-expansion-2.md` (the hub holds the TL;DR and the part list).

## Fluid table

Flags: P placeable, F flammable, C1 / C2 corrosive (mild / strong), T toxic, V viscous (÷ in `FluidHazards`), H molten-hot-ish (use `temperature`). Kind WATERY / OILY / GAS / MOLTEN / CRYO as in `fluid-expansion.md`. Tint is RRGGBB.

### 1. Brewery & Cellar (22)

| id | Kind | Tint | Flags | Made by | Used by |
|---|---|---|---|---|---|
| wort | WATERY | B07830 | | Brewing Kettle (Mash / wheat + water + Sugar) | Fermentation Vat, Cask |
| beer | WATERY | E0A838 | | Fermentation Vat (wort + yeast), Cask | bottles, Pot Still |
| ale | WATERY | C07820 | | Cask (beer + Sweet Berry) | bottles |
| stout | WATERY | 3A2410 | | Cask (beer + roasted Coffee Bean or Cocoa) | bottles |
| berry_wine | WATERY | 8A2858 | | Fermentation Vat (berry_juice) | bottles, Cask |
| glow_wine | WATERY | E8B83C | | Fermentation Vat (glow_berry_juice) | bottles |
| dandelion_wine | WATERY | F0E048 | | Fermentation Vat (Dandelions / Sunflower via Juice Press) | bottles |
| whiskey | OILY | B8741C | F | Pot Still (beer, 250 per 1000), aged in Oak Cask | bottles, Brewing |
| rum | OILY | 9A5A1C | F | Pot Still (molasses fermented) | bottles |
| vodka | WATERY | E8F0F4 | F | Pot Still (potato mash) | bottles, Antiseptic |
| coffee | WATERY | 3A2214 | | Brewing Kettle (roasted Coffee Bean + water) | mugs |
| apple_juice | WATERY | D8B848 | | Juice Press | Cider, bottles |
| carrot_juice | WATERY | E88A20 | | Juice Press | bottles |
| berry_juice | WATERY | B02848 | | Juice Press (Sweet Berries) | Wine, bottles |
| melon_juice | WATERY | E85868 | | Juice Press (Melon Slice) | bottles |
| glow_berry_juice | WATERY | F0C040 | | Juice Press (Glow Berries) | Wine, bottles |
| broth | WATERY | B88A48 | | Brewing Kettle (bones / meat + water) | mugs, Rendering |
| liquid_egg | WATERY | F0D060 | | Juice Press (Eggs) | Mixer (baking), bottles |
| soda_syrup | OILY | 6A3A20 | V4 | Brewing Kettle (Sugar + Sweet Berry / Cocoa) | Carbonator |
| soda_pop | WATERY | A86030 | | Carbonator (syrup + Carbon Dioxide) | bottles |
| sparkling_water | WATERY | C8E8F4 | | Carbonator (water + CO2) | bottles, soda |
| mineral_water | WATERY | D0F0F8 | | Reverse Osmosis remineralising, Settling Tank (spring) | bottles |

### 2. Polymers & Resins (14)

| id | Kind | Tint | Flags | Made by | Used by |
|---|---|---|---|---|---|
| styrene | WATERY | F0E8C0 | F T | Reactor (benzene + ethylene) | Polymerizer (polystyrene) |
| butadiene | GAS | E0E0D0 | F | Steam Cracker | Polymerizer (rubber), Reactor |
| acrylic_monomer | WATERY | EEF0E0 | F C1 T | Reactor (propylene + oxygen) | Polymerizer (acrylic) |
| polyethylene_melt | MOLTEN (460 K) | F4F4EC | | Crucible / Pot Still (Polyethylene Pellets) | Injection Molder |
| polystyrene_melt | MOLTEN (480 K) | E8F0F4 | | Polymerizer, Crucible (Polystyrene Pellets) | Injection Molder, Foam |
| nylon_melt | MOLTEN (540 K) | E8E4D0 | | Polymerizer (adipic route simplified: Hexamethylene Diamine item + Adipic Acid item) | Injection Molder, Spout (Nylon Rope) |
| polyester_melt | MOLTEN (520 K) | D8E0E8 | | Polymerizer | Injection Molder, cloth |
| pvc_melt | MOLTEN (450 K) | F0F0F0 | C1 | Crucible (PVC Resin + Plasticizer) | Injection Molder, Extruder alt |
| epoxy_resin | OILY | C8A048 | V4 P | Reactor (phenol + chlorohydrin: Chlorine + Glycerin) | Layup, Sprayer |
| epoxy_hardener | WATERY | 98B8C8 | C1 | Reactor (Ammonia + Ethylene) | Layup (2nd part) |
| silicone_oil | OILY | E4E8EC | | Reactor (Methyl Chloride + Quartz Dust) | sealant, Hydraulics, lubricant |
| methyl_chloride | GAS | E8E8F0 | F T | Reactor (Methanol + HCl) | Silicone |
| pu_foam_mix | OILY | F0E8B0 | V2 | Mixer (Polyol: Glycerin + Soap + Plasticizer) | Foam Sprayer |
| plasticizer | OILY | D8D4B8 | | Reactor (Phenol + Plant Oil) | PVC, Foam |

(`polystyrene_pellets`, `adipic_acid`, `hexamethylenediamine`, `acrylic_sheet` items: see Items.)

### 3. Paints & Finishes (18)

| id | Kind | Tint | Flags | Made by | Used by |
|---|---|---|---|---|---|
| `<colour>_paint` (16) | WATERY | dye colour | | Mixer: Dye + Primer 250 + Thinner 250 -> 500 | Spray Painter, Dip Tank, Spout |
| primer | OILY | D8D4C8 | F | Mixer (Titanium Dioxide + Varnish; Whitewash alt) | paints |
| clear_lacquer | OILY | F0E0A8 | F | Mixer (Rosin + Turpentine + Thinner) | Spray Painter (sealed variants), Dip Tank |

Dye colours: white F9FFFE, orange F9801D, magenta C74EBD, light_blue 3AB3DA, yellow FED83D, lime 80C71F, pink F38BAA, gray 474F52, light_gray 9D9D97, cyan 169C9C, purple 8932B8, blue 3C44AA, brown 835432, green 5E7C16, red B02E26, black 1D1D21.

### 4. Construction Chemistry (8)

| id | Kind | Tint | Flags | Made by | Used by |
|---|---|---|---|---|---|
| lime_water | WATERY | E8F0EC | C1 | Mixer (Quicklime + water) | Chalk (Carbonator), plaster, tanning |
| quicklime_slurry | OILY | F0F0E8 | C2 V2 | Mixer (Quicklime + water, 2:1) | Plaster, whitewash, Cement |
| plaster | OILY | EAE6DC | P V4 | Mixer (Quicklime Slurry + Sand + Gypsum) | Spout (Plaster Block), Sprayer |
| cement_slurry | OILY | 8A8A86 | P V4 | Mixer (Cement + water + Sand) | Sprayer, Formwork alt |
| grout | OILY | B8B4AC | V2 | Mixer (Cement + Sand + Latex) | tile decor |
| waterproof_sealant | OILY | 303840 | F | Mixer (Bitumen + Silicone Oil) | Sprayer (Sealed blocks) |
| fireproofing_compound | WATERY | E0C8A0 | | Mixer (Gypsum + Phosphoric Acid) | Sprayer (Fireproofed planks) |
| whitewash | WATERY | F4F4F0 | P | Mixer (Lime Water + Salt) | Sprayer, Primer alt |

### 5. Agrochemistry & Sewage (14)

| id | Kind | Tint | Flags | Made by | Used by |
|---|---|---|---|---|---|
| phosphoric_acid | WATERY | E4E0C8 | C2 | Reactor (Guano or Bone Meal x8 + Sulfuric Acid -> + Gypsum) | NPK, fireproofing, rust removal |
| urea_solution | WATERY | E8F0E8 | | Reactor (Ammonia + Carbon Dioxide) | NPK, Resin |
| potash_brine | WATERY | D8D0B8 | C1 | Lye Leacher (Wood Ash + water) | NPK |
| ammonium_sulfate_solution | WATERY | E0E4F0 | | Reactor (Ammonia + Sulfuric Acid) | NPK, Prilling |
| npk_solution | WATERY | A8D870 | | Mixer (urea + phosphoric + potash) | Fertigation, Sprayer, Greenhouse |
| soil_conditioner | OILY | 5A4A30 | V2 | Mixer (Digestate + Lime Water) | Sprayer (Loam bonus), Fertigation |
| growth_hormone | WATERY | 88F098 | | Autoclave (Plant Oil + Ammonia + Bio-char) | Sprayer (5x5), Tree Planter |
| pesticide | WATERY | C8C040 | T | Reactor (Chlorine + Benzene derivative) | Sprayer (kills arthropods) |
| herbicide | WATERY | 98B860 | T | Reactor (Phenol + Chlorine) | Sprayer (clears weeds) |
| manure_slurry | OILY | 4A3A20 | P V4 | Mixer (manure items + water) | Digester, Sprayer |
| sewage | OILY | 6A6048 | P V2 T | Mixer (manure + soap water), Septic Inlet | Digester, Settling Tank |
| greywater | WATERY | A0A090 | | Dip Tank / Bottler spills (washing), Mixer (soap + water) | Settling Tank (water + sludge) |
| digestate | OILY | 5A4C2C | V2 | Sewage Digester | Settling Tank, Fertigation, soil_conditioner |
| brackish_water | WATERY | 5A8A90 | | Settling Tank (estuary: Seawater + water) | Reverse Osmosis |

New items (Agro): `manure` (Cow, Pig, Sheep, Chicken pens: a Nature Animal machine drop; if Nature drops none, add a 20% chance to its Feed Trough output: read `nature.md` animals), `sludge_fertilizer` (Fertilizer tier between Nitrate and Phosphate, 4 steps, `FertilizerItem`).

### 6. Biorefinery (12)

| id | Kind | Tint | Flags | Made by | Used by |
|---|---|---|---|---|---|
| sugar_syrup | OILY | E8D8A0 | V4 | Brewing Kettle (Sugar Cane / Beetroot + water), Juice Press (Cane) | Brewery, Fermentation |
| molasses | OILY | 3A2410 | P V8 | Centrifuge (sugar_syrup, 2nd stage) | rum, Fermentation, feed |
| starch_slurry | OILY | E8E4D8 | V2 | Juice Press (Potato / Wheat) | Hydrolyzer, bioplastic |
| glucose_solution | WATERY | F0ECD0 | | Hydrolyzer (starch / cellulose + Enzyme) | Fermentation Vat (ethanol, butanol), Polymers |
| cellulose_pulp | OILY | D8D0A8 | V2 | Hydrolyzer / Sawmill pulping (Nature) | Paper, glucose |
| lignin_liquor | OILY | 5A4228 | C1 | Pulping (Sawmill + Lye) | fuel, Road Paint binder, Bitumen alt |
| butanol | WATERY | EEF0E8 | F T | Fermentation Vat (glucose + Clostridium culture) | Gas Turbine, Combustion Engine, solvents |
| algae_slurry | OILY | 4A9A3C | V2 | Algae Bioreactor | Press, Fermentation, feed |
| algae_oil | OILY | 6A9A30 | F | Oil Press (algae_slurry) | Biodiesel, bio_jet_fuel |
| bio_jet_fuel | OILY | E8D890 | F | Hydrotreater (Algae Oil + Crude Hydrogen; never Dry Hydrogen) | Jet Fuel grade (Oil Works Fuel Blending), Jerrycan |
| yeast_culture | OILY | E8D8B0 | V2 | Fermentation Vat (sugar + water) | every fermentation recipe (1 per 1000) |
| enzyme_solution | WATERY | F0E0A0 | | Fermentation Vat (Mushroom + yeast culture) | Hydrolyzer |

### 7. Solvents & Coolants (9)

| id | Kind | Tint | Flags | Made by | Used by |
|---|---|---|---|---|---|
| acetone | WATERY | F0F4F8 | F T | Reactor (Isopropanol dehydrogenation) / Pyroligneous Column | thinner, Solvent Extractor |
| isopropanol | WATERY | EEF2F6 | F | Reactor (Propylene + water) | Acetone, Antiseptic |
| diethyl_ether | WATERY | F4F4FA | F T | Reactor (Ethanol + Sulfuric Acid) | Anesthetic, Extractor |
| hexane | WATERY | F4F2EC | F T | Distillation (Naphtha) | Extractor (oils, Plant Oil), Degreaser |
| ethyl_acetate | WATERY | F2F4EC | F | Reactor (Ethanol + Acetic Acid) | paints, Extractor |
| ethylene_glycol | WATERY | E8F0F8 | | Reactor (Ethylene + Oxygen + water) | Antifreeze, Polyester, Hydraulic |
| antifreeze | WATERY | 58E8A0 | | Mixer (Glycol + water 1:1) | Cold Plate (CHILLED, half drain), Cooling Tower |
| thinner | WATERY | EEECE4 | F T | Mixer (Acetone + Ethyl Acetate) | paints |
| degreaser | WATERY | D0E4F0 | C1 | Mixer (Lye + Hexane + Soap) | Dip Tank (cleaning), Acid Wash step |

### 8. Propellants & Fire (14)

| id | Kind | Tint | Flags | Made by | Used by |
|---|---|---|---|---|---|
| liquid_hydrogen | CRYO (20 K) | E8F0FF | F | Gas Compressor / Cryo Chiller from **Dry Hydrogen** + `cold: cryogenic` | Rocket update, Dewar, Gas Turbine (best) |
| rocket_kerosene | OILY | E0C878 | F | Column (Kerosene hydrotreated + Reformate) | Rocket update, Turbine |
| liquid_methane | CRYO (112 K) | D0E8E8 | F | Gas Compressor (Natural Gas, `cold: cryogenic`) | Rocket update, Gas Turbine |
| hydrogen_peroxide | WATERY | E8F0F8 | C1 | Reactor (Crude Hydrogen + Oxygen, `cold: chilled`; never Dry Hydrogen) | Hydrazine, bleaching |
| hydrazine | WATERY | E4E8F0 | C1 T F | Reactor (Ammonia + Hydrogen Peroxide) | Hypergolic Fuel, Rocket update |
| hypergolic_fuel | WATERY | F0E4C0 | C1 T F | Reactor (Hydrazine + Methanol) | Rocket update, Flare Cartridge |
| nitrogen_tetroxide | WATERY | C07040 | C2 T | Nitrator (Nitric Acid + Sulfur Dioxide) | Rocket update (oxidiser), Nitroglycerin |
| ammonium_perchlorate_slurry | OILY | E8E8E0 | C1 V2 | Reactor (Chlorine + Ammonia + Lye) | Solid Propellant |
| solid_propellant_slurry | OILY | 505048 | V4 F | Propellant Mixer (Perchlorate + Synthetic Rubber + Plant Oil) | Propellant Grain (Caster) |
| nitroglycerin | OILY | F0E8C8 | V2 F T | Nitrator (Glycerin + Nitric + Sulfuric, `cold: chilled`) | Blasting Charge, Smokeless Powder alt |
| napalm | OILY | E0A030 | P V8 F | Mixer (Gasoline + Soap + Rubber) | Incendiary Flask, Sprayer |
| greek_fire | OILY | C8C070 | P F | Mixer (Naphtha + Sulfur + Resin) | Fire Pot item |
| flare_mix | OILY | F04040 | F | Mixer (Rosin + Sulfur + Rocket Kerosene) | Flare Stack boost, Signal Flare |
| smoke_mix | OILY | 909090 | F | Mixer (Rosin + Potash Brine) | Smoke Canister, Sprayer |

Safety: no explosions. Nitroglycerin and the throwables only burn (reuse Oil Works' Flash Fire hooks for the flammable ones at most; nothing new). Hypergolic Fuel + Nitrogen Tetroxide in the same Mixer batch does nothing (no recipe).

### 9. Noble Gases (4)

| id | Kind | Tint | Flags | Made by | Used by |
|---|---|---|---|---|---|
| neon | GAS | FF7048 | | Noble Gas Column (Argon bleed, `cold: cryogenic`) | Neon Tubes |
| krypton | GAS | C0F0E0 | | Noble Gas Column | Neon Tubes, Krypton Glass |
| xenon | GAS | A8B8FF | | Noble Gas Column | Xenon Floodlight, Neon Tubes |
| liquid_helium | CRYO (4 K) | F0F8FF | P | Gas Compressor (Helium, `cold: cryogenic`) | Dewar, Cold Plate (CRYOGENIC alt, half drain) |

### 10. Nether & End Alchemy (10)

| id | Kind | Tint | Flags | Made by | Used by |
|---|---|---|---|---|---|
| soul_oil | OILY | 48C0D0 | P V2 F | Soul Still (Soul Sand / Soul Soil) | Burner fuel (blue flame), Lanterns, Mixer |
| nether_brine | WATERY | A83828 | P C1 | Mixer (Netherrack dust + Lye + water) | Salt Crust, Quartz |
| crimson_sap | WATERY | B03050 | | Tree Tap (Crimson Stem) | Evaporation Pan (Crimson Syrup), Mixer |
| warped_sap | WATERY | 30B0A0 | | Tree Tap (Warped Stem) | Evaporation Pan, Mixer |
| chorus_juice | WATERY | A878C0 | | Juice Press (Chorus Fruit) | Ender Vapor |
| ender_vapor | GAS | 5030A0 | T | Autoclave (Ender Pearl + Chorus Juice) | Dragon's Breath, teleport leaks |
| dragons_breath | GAS | C050E0 | T | Autoclave (Ender Vapor + Blaze Powder, heated) | Lingering Potion filler, Dewar |
| liquid_light | WATERY | FFF0A0 | | Mixer (Glowstone Dust + Acetic Acid) | Neon Tubes (dimmer-free), lamps |
| liquid_experience | WATERY | 90F040 | P | Crucible (Experience Nugget 30 mB), Centrifuge (Bottle o' Enchanting 70 mB) | Mending Bath, Mixer |
| magma_slurry | MOLTEN (900 K) | C85820 | H | Crucible (Magma Block) | Slag, Obsidian, Dewar test |

Leak effects (`LEAK_EFFECT`, the same hook as Chlorine etc.): **Ender Vapor** open pipe end / leaking container: living entities within 3 blocks teleport up to 6 blocks to a safe spot (chorus-fruit rule, Sable-aware distance via `SableCompat`), at most once per 5 s each; **Dragon's Breath**: lingering cloud (Instant Damage I tick every 2 s, 3 blocks, 10 s) with purple particles. Neither breaks blocks.

### 11. Pharmacy (7)

| id | Kind | Tint | Flags | Made by | Used by |
|---|---|---|---|---|---|
| saline_solution | WATERY | E8F4F8 | | Mixer (Salt + Distilled Water) | Pharmacy Reactor |
| antiseptic | WATERY | D8E8F0 | F | Mixer (Isopropanol or Vodka + water) | Bandages, Medkit |
| anesthetic | WATERY | E8E8F4 | F T | Pharmacy Reactor (Ether + Saline) | Medkit (pain relief), Stim |
| healing_salve | OILY | A8D870 | V2 | Pharmacy Reactor (Plant Oil + Honey + Glistering Melon) | Medkit, Bandage |
| antidote | WATERY | D8F0A8 | | Pharmacy Reactor (Charcoal + Saline + Milk) | Antidote Vial |
| stimulant | WATERY | F0A8A8 | T | Pharmacy Reactor (Coffee + Ammonia + Glistering Melon) | Stim Shot |
| tonic | WATERY | 98D8E8 | | Pharmacy Reactor (Mineral Water + Honey + Antidote) | Tonic Flask |

### 12. Mining Fluids (6)

| id | Kind | Tint | Flags | Made by | Used by |
|---|---|---|---|---|---|
| fracking_fluid | WATERY | 98B0A0 | C1 V2 | Mixer (Water + Bentonite Slurry + Acid Wash 10%) | Wellhead frack boost |
| proppant_slurry | OILY | C8B890 | V4 | Mixer (Sand + water + Guar: Plant Oil) | Fracking Fluid enhancer |
| bentonite_slurry | OILY | 8A7A60 | V4 | Mixer (Clay + water) | Mud Pump (cheaper Drilling Mud), Fracking |
| anfo_emulsion | OILY | E0D8C0 | V2 F | Reactor (Ammonium Nitrate + Diesel) | Charge Loader |
| dust_suppressant | WATERY | D8E4D8 | | Mixer (Glycerin + water + Soap) | Sprayer (Road), Bulk Crushing hook |
| acid_wash | WATERY | E8F0A0 | P C2 | Mixer (Phosphoric Acid + Hydrochloric Acid + water) | Dip Tank (uncolour, descale) |

### 13. Hydraulics (2)

| id | Kind | Tint | Flags | Made by | Used by |
|---|---|---|---|---|---|
| hydraulic_fluid | OILY | E8A838 | V2 F | Mixer (Base Oil + Silicone Oil 5%) | Hydraulic Power Unit / Motor / Press, Accumulator |
| synthetic_hydraulic_fluid | OILY | 78D8E8 | | Mixer (Synthetic Lubricant + Ethylene Glycol) | same, never leaks, no viscosity penalty, 2x efficiency bonus (see Hydraulics) |

Total: 22 + 14 + 18 + 8 + 14 + 12 + 9 + 14 + 4 + 10 + 7 + 6 + 2 = **140** fluids.
