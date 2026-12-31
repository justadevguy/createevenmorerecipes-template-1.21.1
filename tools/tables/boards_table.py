"""
Stock network boards, one entry each: run tools/tables/gen_boards.py after editing. An entry gives the block (linked to a stock network
like the Stock Alarm Panel), its screen, art, crafting recipe, loot, tags, name, tooltip, JEI page, goggle lines and Display Source.

An entry is a dict:
  id         "cellar_board"
  kind       "alarm" (min and max rules, redstone 15 when one is off) or "order" (sends its rows on a redstone pulse or a timer)
  rows       rules it holds, 1 to 24 (the screen shows 6 and scrolls; it has a search box)
  look       (metal, "RRGGBB" accent); metals: tables_common.METALS
  craft      (pattern, {letter: item}[, count])
  info       what it is, in a sentence (no double quotes)
Optional:
  name       shown name (default: the id in words)
  colour     map colour, a MapColor constant (default "METAL")
  priorities True: (alarm only) each rule has a priority, the redstone signal is 5, 10 or 15 for the most urgent rule that is off

Example:
  {"id": "cellar_board", "kind": "alarm", "rows": 12, "priorities": True, "look": ("steel", "4FA3C7"),
   "craft": (["SSS", "SLS"], {"S": "create:iron_sheet", "L": "create:stock_link"}), "info": "Watches the stock of a cellar."},

The hand-built Stock Alarm Panel and Order Scheduler (supply/control) are not in this table.
"""

BOARDS = [
]
