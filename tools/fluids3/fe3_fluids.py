"""Fluid Expansion III fluid table: the single source for fluids3/Fluids3.java (generated), lang, tags and textures.

Row = (id, Kind, tint RRGGBB, flags, temperature K or 0, light or -1, title, made by, used by). Flags as in ExpansionFluids.def
(P placeable, F flammable, C1/C2 corrosive, C3 superacid (only PTFE holds it), T toxic, H hot, Vn viscosity divisor). Edit here, then run tools/fluids3/gen_fe3_core.py.
Chat 1 (Earth Fluids) rows; later chats append their own rows (never reorder, never re-register an id).
Source of the numbers: guide/systems/fluid-expansion-3.md.
"""

FLUIDS = [
    # --- Water family ---
    ('rain_water', 'WATERY', '9CC4E4', '', 0, -1, 'Rain Water', 'Rain Catcher (only while it rains)', 'Water Treatment Tower (potable), any water recipe via pipes'),
    ('atmospheric_water', 'WATERY', 'B8E0F0', '', 0, -1, 'Atmospheric Water', 'Atmospheric Water Generator', 'Water Treatment Tower (potable)'),
    ('artesian_water', 'WATERY', 'A4D4F0', '', 0, -1, 'Artesian Water', 'Aquifer Well (fresh aquifer)', 'Water Treatment Tower (potable)'),
    ('hard_water', 'WATERY', 'C4CCC8', '', 0, -1, 'Hard Water', 'Aquifer Well (limestone aquifer)', 'Water Treatment Tower (softening)'),
    ('soft_water', 'WATERY', '98C8F0', '', 0, -1, 'Soft Water', 'Water Treatment Tower (softening hard water)', 'Water Treatment Tower (Boiler Feedwater, Chilled Water)'),
    ('boiler_feedwater', 'WATERY', 'B0DCF4', '', 0, -1, 'Boiler Feedwater', 'Water Treatment Tower (soft water, heated and polished)', 'steam power and Heat Pump (planned, chats 3)'),
    ('potable_water', 'WATERY', '88C8F8', '', 0, -1, 'Potable Water', 'Water Treatment Tower (filtered rain, atmospheric or artesian water)', 'drinking and brewing water'),
    ('warm_water', 'WATERY', '78B8E8', 'P', 305, -1, 'Warm Water', 'Aquifer Well (warm aquifer)', 'Spa Bath'),
    ('chilled_water', 'WATERY', '68C0F0', 'P', 278, -1, 'Chilled Water', 'Water Treatment Tower (soft water + Ice)', 'Heat Pump (planned, chat 3)'),
    ('condensate', 'WATERY', 'D8EEFA', '', 340, -1, 'Condensate', 'Water Treatment Tower (condensed Geothermal Steam)', 'Water Treatment Tower (Distilled Water)'),
    # --- Brines and mineral waters ---
    ('deep_brine', 'WATERY', '8EA898', 'P,C1', 0, -1, 'Deep Brine', 'Aquifer Well (brine aquifer)', 'Water Treatment Tower (Salt)'),
    ('spent_brine', 'WATERY', '7A8C88', 'C1', 0, -1, 'Spent Brine', 'Water Treatment Tower (flashed Geothermal Brine)', 'Water Treatment Tower (Salt, Distilled Water)'),
    ('mineral_concentrate', 'OILY', '9C9078', 'V2,C1', 0, -1, 'Mineral Concentrate', 'Water Treatment Tower (deep brine reject stream)', 'Water Treatment Tower (Salt, Sand)'),
    ('scale_slurry', 'OILY', 'D4D0C0', 'P,V2', 0, -1, 'Scale Slurry', 'Water Treatment Tower (hard water softening)', 'Water Treatment Tower (Calcite)'),
    ('sulfur_water', 'WATERY', 'D8D470', 'P,C1,T', 0, -1, 'Sulfur Water', 'Aquifer Well (sulfur aquifer)', 'Water Treatment Tower (Sulfur)'),
    ('carbonic_water', 'WATERY', 'C0E8E0', '', 0, -1, 'Carbonic Water', 'Aquifer Well (carbonic aquifer)', 'Water Treatment Tower (Carbon Dioxide, Soft Water)'),
    ('silica_sol', 'WATERY', 'E8E4DC', '', 0, -1, 'Silica Sol', 'Water Treatment Tower (flashed Geothermal Brine)', 'Water Treatment Tower (Glass)'),
    # --- Geothermal ---
    ('geothermal_brine', 'WATERY', 'A87050', 'P,C1', 450, -1, 'Geothermal Brine', 'Geothermal Well (liquid field)', 'Heat Exchanger (Heated, no other fuel), Water Treatment Tower'),
    ('geothermal_steam', 'GAS', 'E4ECF0', '', 400, -1, 'Geothermal Steam', 'Geothermal Well (dry steam field)', 'Water Treatment Tower (Condensate)'),
    ('fumarole_gas', 'GAS', 'C8C890', 'C1,T', 0, -1, 'Fumarole Gas', 'Geothermal Well (sour steam field)', 'Water Treatment Tower (Hydrogen Sulfide, Carbon Dioxide)'),
    ('hot_spring_water', 'WATERY', '6CC8D8', 'P', 330, -1, 'Hot Spring Water', 'Hot Spring (world), Water Treatment Tower (Warm Water + Salt, heated)', 'Spa Bath, Heat Pump (heat source)'),
    ('thermal_mud', 'OILY', '7C6850', 'P,V4', 320, -1, 'Thermal Mud', 'Hot Spring (mud pot)', 'Spa Bath (mud pack)'),
    # --- Chat 2: Exotic Chemistry (fluorine, superacids, ozone, syngas) ---
    ('hydrofluoric_acid', 'WATERY', 'D8F0C8', 'P,C2,T', 0, -1, 'Hydrofluoric Acid', 'Chemical Reactor (Fluorite + Sulfuric Acid), Scrubber Tower (Fumarole Gas)', 'Electrolyzer (Fluorine), Titanium Chemical Reactor (R-22, Fluorosulfuric Acid, HF alkylation)'),
    ('fluorine', 'GAS', 'E8F088', 'C3,T', 0, -1, 'Fluorine', 'Electrolyzer (Hydrofluoric Acid)', 'Titanium Chemical Reactor (Fluorosulfuric Acid, superacid regeneration)'),
    ('fluorosulfuric_acid', 'WATERY', 'F0E0A0', 'P,C3,T', 0, -1, 'Fluorosulfuric Acid', 'Titanium Chemical Reactor (HF + Sulfuric Acid + Fluorine)', 'Titanium Chemical Reactor (superacid isomerization and cracking)'),
    ('spent_superacid', 'WATERY', 'A89868', 'C2,T', 0, -1, 'Spent Superacid', 'Titanium Chemical Reactor (superacid runs)', 'Titanium Chemical Reactor (regenerated with Fluorine)'),
    ('chloroform', 'WATERY', 'E8ECF4', 'T', 0, -1, 'Chloroform', 'Chemical Reactor (Natural Gas + Chlorine)', 'Titanium Chemical Reactor (R-22)'),
    ('chlorodifluoromethane', 'GAS', 'D8E8F8', '', 0, -1, 'Chlorodifluoromethane', 'Titanium Chemical Reactor (Chloroform + Hydrofluoric Acid)', 'Titanium Chemical Reactor (Tetrafluoroethylene)'),
    ('tetrafluoroethylene', 'GAS', 'F0F8F4', 'F', 0, -1, 'Tetrafluoroethylene', 'Titanium Chemical Reactor (R-22 pyrolysis)', 'Polymerizer (PTFE Resin)'),
    ('ozone', 'GAS', 'A8C8F8', 'C1,T', 0, -1, 'Ozone', 'Ozone Generator', 'Chemical Reactor (water disinfection, pulp bleaching, ozonolysis)'),
    ('syngas', 'GAS', 'D8C8A0', 'F,T', 0, -1, 'Syngas', 'Gasifier (coal, coke, charcoal, wood, bitumen or tar + steam)', 'Fischer-Tropsch Reactor, Chemical Reactor (water-gas shift, Methanol), Heat Exchanger, Gas Turbine'),
    ('carbon_monoxide', 'GAS', 'C8D0D8', 'F,T', 0, -1, 'Carbon Monoxide', 'Chemical Reactor (Boudouard: Carbon Dioxide + coal)', 'Chemical Reactor (Acetic Acid), Heat Exchanger, Gas Turbine'),
    ('synthetic_crude', 'OILY', '8C6C3C', 'P,F', 0, -1, 'Synthetic Crude', 'Fischer-Tropsch Reactor (Syngas, Producer Gas or Wood Gas)', 'Distillation Column (clean, sulfur-free fuels and wax), Heat Exchanger (Heated), Workshop burners'),
    # --- Chat 3: Power and Thermal (Redox Flow Battery) ---
    ('charged_electrolyte', 'WATERY', '8A3CD8', 'P,C1', 0, -1, 'Charged Electrolyte', 'Redox Charger (Discharged Electrolyte, spends kinetic stress)', 'Redox Discharger (turns it back into rotation at 70 percent efficiency), Canisters (portable power)'),
    ('discharged_electrolyte', 'WATERY', 'A8B83C', 'C1', 0, -1, 'Discharged Electrolyte', 'Chemical Reactor (Formaldehyde + Sulfuric Acid + Distilled Water), Redox Discharger', 'Redox Charger'),
    # --- More Multiblocks chat 3: Steam (the id the Pressure Cooker Boiler and the Economizer Hatch already looked up) ---
    ('steam', 'GAS', 'F2F6FA', '', 400, -1, 'Steam', 'Boiler House, Pressure Cooker Boiler, Economizer Hatch', 'Steam Turbine Hall, Hyperbolic Cooling Tower (condensed back to Water)'),
    # --- More Multiblocks chat 5: Superheated Steam of the Solar Salt Tower (a gas; Steam Turbine Hall condenses it) ---
    ('superheated_steam', 'GAS', 'DDE8F4', 'H', 700, -1, 'Superheated Steam', 'Solar Salt Tower (daytime, Water + Molten Salt)', 'Steam Turbine Hall (condensed back to Water)'),
]
