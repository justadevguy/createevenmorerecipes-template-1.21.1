"""Fluid Expansion IV fluid table: the single source for fluids4/Fluids4.java (generated), lang, tags and textures.

Row = (id, Kind, tint RRGGBB, flags, temperature K or 0, light or -1, title, made by, used by). Flags as in tools/fluids3/fe3_fluids.py.
Edit here, then run tools/fluids4/gen_fe4_core.py. Later chats append their own rows (never reorder, never re-register an id).
Source of the numbers: guide/systems/fluid-expansion-4.md.
"""

FLUIDS = [
    # --- Chat 1: Cryogenic Air ---
    ('dry_air', 'GAS', 'D8EAF4', '', 0, -1, 'Dry Air', 'Air Prepurifier (Compressed Air)', 'Chilling (Liquid Air)'),
    ('crude_argon', 'GAS', 'C0C8E8', '', 0, -1, 'Crude Argon', 'Cryogenic Air Separation Plant (Liquid Air)', 'Cryogenic Air Separation Plant (Argon)'),
    ('neon_helium_mix', 'GAS', 'F0A090', '', 0, -1, 'Neon-Helium Mix', 'Cryogenic Air Separation Plant (Liquid Air, noble gas bleed)', 'Noble Gas Adsorber (Neon, Helium)'),
    ('krypton_xenon_mix', 'GAS', 'B898E0', '', 0, -1, 'Krypton-Xenon Mix', 'Cryogenic Air Separation Plant (Liquid Air, noble gas bleed)', 'Noble Gas Adsorber (Krypton, Xenon)'),
    ('liquid_argon', 'CRYO', 'B8C8F8', '', 87, -1, 'Liquid Argon', 'Chilling (Argon, cold: cryogenic)', 'Cold Plate (Cryogenic coolant)'),
    ('liquid_neon', 'CRYO', 'F8A078', '', 27, -1, 'Liquid Neon', 'Chilling (Neon, cold: cryogenic)', 'Cold Plate (Cryogenic coolant)'),
    ('liquid_krypton', 'CRYO', 'C0A8F0', '', 120, -1, 'Liquid Krypton', 'Chilling (Krypton, cold: cryogenic)', 'Cold Plate (Cryogenic coolant)'),
    ('liquid_xenon', 'CRYO', '9078D8', '', 165, -1, 'Liquid Xenon', 'Chilling (Xenon, cold: cryogenic)', 'Cold Plate (Cryogenic coolant)'),
    # --- Chat 2: Biorefinery ---
    ('methoxide_solution', 'WATERY', 'E4D8A4', 'C1,T', 0, -1, 'Methoxide Solution', 'Mixer (Methanol + Lye)', 'Mixer (Oil-Methoxide Mix), Transesterifier (tallow)'),
    ('oil_methoxide_mix', 'OILY', 'D8B04C', 'C1,V2', 0, -1, 'Oil-Methoxide Mix', 'Mixer (Plant Oil or Algae Oil + Methoxide Solution)', 'Transesterifier, Biorefinery Complex'),
    ('crude_biodiesel', 'OILY', 'B89438', 'F,V2', 0, -1, 'Crude Biodiesel', 'Transesterifier', 'Distillation (Biodiesel, Methanol)'),
    ('crude_glycerin', 'OILY', '8C6C44', 'V4', 0, -1, 'Crude Glycerin', 'Transesterifier', 'Distillation (Glycerin, Distilled Water)'),
    ('stillage', 'OILY', '7C5C34', 'V2', 0, -1, 'Stillage', 'Fermentation Hall (Lactic Acid, Molasses)', 'Sewage Digester (Biogas, Digestate)'),
    ('lactic_acid', 'WATERY', 'F0ECCC', 'C1', 0, -1, 'Lactic Acid', 'Fermentation Hall (Glucose Solution, Sugar Syrup)', 'Bioplastic Polymerizer, Biorefinery Complex'),
    # --- Chat 3: Electronics chemistry ---
    ('trichlorosilane', 'WATERY', 'E4E8D0', 'C2,T', 0, -1, 'Trichlorosilane', 'Siemens Reactor (Silicon Lump + Hydrochloric Acid)', 'Siemens Reactor (polysilicon), Mixer (Silane)'),
    ('silane', 'GAS', 'E8F4E8', 'F,T', 0, -1, 'Silane', 'Mixer (Trichlorosilane + Dry Hydrogen)', 'Doping Chamber (epitaxy), Semiconductor Fab'),
    ('phosphine', 'GAS', 'C8DC88', 'F,T', 0, -1, 'Phosphine', 'Mixer (Phosphoric Acid + Dry Hydrogen)', 'Doping Chamber (n-type), Semiconductor Fab'),
    ('diborane', 'GAS', '88B4DC', 'F,T', 0, -1, 'Diborane', 'Mixer (Borax + Dry Hydrogen)', 'Doping Chamber (p-type), Semiconductor Fab'),
    ('photoresist', 'OILY', 'B04C34', 'F,V4', 0, -1, 'Photoresist', 'Mixer (Epoxy Resin + Acetone)', 'Photoresist Coater, Semiconductor Fab'),
    ('developer_solution', 'WATERY', 'ECE0A0', 'C1', 0, -1, 'Developer Solution', 'Mixer (Lye + Distilled Water)', 'Wet Etch Bench (develop)'),
    ('buffered_oxide_etch', 'WATERY', 'C8E0E8', 'C3,T', 0, -1, 'Buffered Oxide Etch', 'Mixer (Hydrofluoric Acid + Ammonia)', 'Wet Etch Bench, Semiconductor Fab'),
    # --- Chat 4: Glass, ceramics and fibre ---
    ('porcelain_slip', 'OILY', 'F2EEE2', 'V2', 0, -1, 'Porcelain Slip', 'Mixer (Clay Balls + Water + Soda Ash)', 'Compacting (Bisque Tile)'),
    ('glaze_slip', 'OILY', 'DCE6EC', 'V1', 0, -1, 'Glaze Slip', 'Mixer (Silica Sol + Borax + Distilled Water)', 'Glaze Sprayer'),
    ('mordant', 'WATERY', 'E8D8B0', 'C1', 0, -1, 'Mordant', 'Mixer (Salt + Soda Ash + Distilled Water)', 'Dye Vat'),
]
