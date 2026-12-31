"""Compressed and Supercompressed versions of a custom block (one that is not from a table with tiers of its own): one entry each, then
run tools/tables/gen_twins.py. In Java the plain block's BlockKit chain ends with .twins() (see util/BlockKit); a util/device block needs
nothing more.

An entry is a dict:
  id      "turnstile"   the plain block; its blockstate, models, loot and name must exist already
  metal   cast_iron | bronze | steel | titanium | carbon_steel | blazesteel | cryosteel: gears and Sheet Blocks of the Compressed recipe
          (the Supercompressed upgrade metal is art.SUPER_LINE)
Optional:
  tanks      True: the Supercompressed tooltip says it holds more fluid
  mechanism  of the Compressed recipe (default "thermal_mechanism")
  info       the Compressed tooltip (default: "A _2x faster_ <name>.")

Example:
  {"id": "turnstile", "metal": "steel"},
"""

import sys
from pathlib import Path

TWINS = [
  {"id": "chain_pump", "metal": "cast_iron", "tanks": True},
  {"id": "intensifier_pump", "metal": "carbon_steel", "tanks": True},
]

# Devices of devices_table.py with "tiers"
sys.path[:0] = [str(Path(__file__).resolve().parent)]
from devices_table import DEVICES  # noqa: E402

TWINS += [{"id": e["id"], "metal": e["metal"], "tanks": "does" in e} for e in DEVICES if e.get("tiers")]
