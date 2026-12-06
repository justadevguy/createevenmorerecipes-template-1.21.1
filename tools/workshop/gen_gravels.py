#!/usr/bin/env python3
"""Generates the textures of the eighteen sifting gravels (tuff, deepslate, blackstone, calcite, ochrum, veridium, asurine,
crimsite, granite, diorite, andesite, dripstone, limestone, scoria, scorchia, netherrack, basalt, end stone) into
textures/block/<id>.png.

Usage (from the repo root): python3 tools/workshop/gen_gravels.py

Each gravel keeps vanilla gravel.png's pebble pattern and takes the colours of its stone: every gravel pixel is mapped by
its brightness rank (a histogram match) onto the sorted pixels of the stone's own texture, then the contrast around the
median is stretched a little so the pebbles stay readable on the low-contrast stones. Sources: vanilla `gravel`, `tuff`,
`cobbled_deepslate`, `blackstone`, `calcite`, `granite`, `diorite`, `andesite`, `dripstone_block`, `netherrack`,
`basalt_side` and `end_stone` from the Minecraft client jar; Create's `ochrum`, `veridium`, `asurine` and `crimsite` natural
stone (`palettes/stone_types/natural/<stone>_0`) and `limestone`, `scoria`, `scorchia` (`palettes/stone_types/<stone>`) from
the Create jar. Deterministic: a second
run writes identical files.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from workshop_common import create_texture, luminance, minecraft_texture, save_texture

# gravel id -> (source loader, texture path)
STONES = {
    "tuff_gravel": (minecraft_texture, "block/tuff"),
    "deepslate_gravel": (minecraft_texture, "block/cobbled_deepslate"),
    "blackstone_gravel": (minecraft_texture, "block/blackstone"),
    "calcite_gravel": (minecraft_texture, "block/calcite"),
    "ochrum_gravel": (create_texture, "block/palettes/stone_types/natural/ochrum_0"),
    "veridium_gravel": (create_texture, "block/palettes/stone_types/natural/veridium_0"),
    "asurine_gravel": (create_texture, "block/palettes/stone_types/natural/asurine_0"),
    "crimsite_gravel": (create_texture, "block/palettes/stone_types/natural/crimsite_0"),
    "granite_gravel": (minecraft_texture, "block/granite"),
    "diorite_gravel": (minecraft_texture, "block/diorite"),
    "andesite_gravel": (minecraft_texture, "block/andesite"),
    "dripstone_gravel": (minecraft_texture, "block/dripstone_block"),
    "limestone_gravel": (create_texture, "block/palettes/stone_types/limestone"),
    "scoria_gravel": (create_texture, "block/palettes/stone_types/scoria"),
    "scorchia_gravel": (create_texture, "block/palettes/stone_types/scorchia"),
    "netherrack_gravel": (minecraft_texture, "block/netherrack"),
    "basalt_gravel": (minecraft_texture, "block/basalt_side"),
    "end_stone_gravel": (minecraft_texture, "block/end_stone"),
}
CONTRAST = 1.35  # stretch of the stone colours around their median, so the pebble edges stay visible


def opaque(img):
    return [(x, y, img.getpixel((x, y))) for y in range(img.height) for x in range(img.width)
            if img.getpixel((x, y))[3] > 0]


def gravel_gradient(gravel, stone):
    """For every distinct gravel colour, the stone colour at the same brightness percentile."""
    from PIL import Image
    g_px = sorted((luminance(p), p[:3]) for _, _, p in opaque(gravel))
    s_px = sorted((luminance(p), p[:3]) for _, _, p in opaque(stone))
    median = s_px[len(s_px) // 2][1]
    n = len(g_px)
    # Percentile of each distinct gravel colour = mean rank of its pixels (equal pixels get equal colours).
    ranks = {}
    for i, (_, c) in enumerate(g_px):
        ranks.setdefault(c, []).append(i)
    out = Image.new("RGBA", gravel.size)
    for x, y, p in opaque(gravel):
        r = ranks[p[:3]]
        q = (sum(r) / len(r) + 0.5) / n
        c = s_px[min(len(s_px) - 1, int(q * len(s_px)))][1]
        c = tuple(max(0, min(255, round(m + (v - m) * CONTRAST))) for v, m in zip(c, median))
        out.putpixel((x, y), c + (p[3],))
    return out


def main():
    gravel = minecraft_texture("block/gravel")
    for gid, (load, path) in STONES.items():
        save_texture("block/" + gid, gravel_gradient(gravel, load(path)))
        print("wrote", gid)


if __name__ == "__main__":
    main()
