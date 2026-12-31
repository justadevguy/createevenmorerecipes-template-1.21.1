"""Frontier + Workshop expansion fluid table: the single source for frontier2/Frontier2Fluids.java (generated), lang, tags and textures.

Row = (id, Kind, tint RRGGBB, flags, temperature K or 0, light or -1, title, made by, used by). Flags as in tools/fluids4/fe4_fluids.py.
Edit here, then run tools/frontier2/gen_f2_core.py. Later chats append their own rows (never reorder, never re-register an id).
Source of the numbers: guide/systems/frontier-workshop.md.
"""

FLUIDS = [
    # --- Chat 1: Foundation, fluids, fibre ---
    ('linseed_oil', 'OILY', 'C8962A', 'F,V2', 0, -1, 'Linseed Oil', 'Seed Oil Press (Flax Seeds)', 'Mixer (Lamp Oil), Mechanical Loom (Waterproof Canvas)'),
    ('tannin_liquor', 'WATERY', '4A2410', '', 0, -1, 'Tannin Liquor', 'Mixer (Tannin, heated)', 'Tanning Vat (faster leather)'),
    ('hide_glue', 'OILY', 'D8B070', 'V4', 0, -1, 'Hide Glue', 'Mixer (Rabbit Hide or Rotten Flesh, heated)', 'Spout (Sticky Piston)'),
    ('molten_beeswax', 'OILY', 'E8C040', 'V2', 345, -1, 'Molten Beeswax', 'Honey Extractor (Honeycomb)', 'Spout (Waxed Copper)'),
    ('molten_tallow', 'OILY', 'E8E0B8', 'F,V2', 330, -1, 'Molten Tallow', 'Mixer (Tallow, heated)', 'Spout (Candle)'),
    ('lamp_oil', 'OILY', 'F0E8A0', 'F', 0, -1, 'Lamp Oil', 'Mixer (Linseed Oil + Turpentine)', 'Blaze Burner fuel'),
    ('pine_pitch', 'OILY', '2C2418', 'F,V4', 0, -1, 'Pine Pitch', 'Mixer (Rosin + Charcoal, heated)', 'Blaze Burner fuel'),
    ('retting_liquor', 'WATERY', '8A9A48', 'T', 0, -1, 'Retting Liquor', 'Retting Tank (Flax, Hemp)', 'Sewage Digester (Biogas, Digestate)'),
]
