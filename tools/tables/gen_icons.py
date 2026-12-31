"""Draws the icons of icons_table.py: run `python3 tools/tables/gen_icons.py` after editing the table."""
from tables_common import g
from icons_table import ICONS, SHAPES
import blockart
import icons


def main():
    for name, rows in SHAPES.items():
        if len(rows) != 16 or any(len(r) != 16 for r in rows):
            raise SystemExit("icons_table.py: shape %s is not 16 x 16" % name)
    for uid, spec in ICONS.items():
        if not (g.ASSETS / ("models/item/%s.json" % uid)).exists():
            raise SystemExit("icons_table.py: no item model %s (run the item's generator first)" % uid)
        picture = blockart.paint(uid, "icon", spec) if isinstance(spec, dict) else icons.shape(*spec)
        g.save_png(g.ASSETS / ("textures/item/%s.png" % uid), picture)
    print("%d icons" % len(ICONS))


if __name__ == "__main__":
    main()
