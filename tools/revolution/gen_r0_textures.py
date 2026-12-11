#!/usr/bin/env python3
"""Deterministic Pillow texture generator for Industrial Revolution Stage R0."""
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[2]
TEX = ROOT / "src/main/resources/assets/createevenmorerecipes/textures"

CAST_IRON_RAMP = [
    (0x1E, 0x1F, 0x22),
    (0x3B, 0x3D, 0x42),
    (0x55, 0x58, 0x5E),
    (0x7A, 0x7E, 0x86),
]
STEEL_RAMP = [
    (0x20, 0x22, 0x26),
    (0x35, 0x39, 0x3F),
    (0x45, 0x4A, 0x52),
    (0x83, 0x8D, 0x9C),
    (0x9A, 0xA6, 0xB8),
]
BRONZE_RAMP = [
    (0x5D, 0x33, 0x0F),
    (0x75, 0x41, 0x12),
    (0xA4, 0x59, 0x16),
    (0xD6, 0x94, 0x5A),
    (0xD5, 0xB0, 0x8F),
]


def recolor_ramp(src_path: Path, dst_path: Path, ramp: list[tuple[int, int, int]]) -> None:
    img = Image.open(src_path).convert("RGBA")
    px = img.load()
    w, h = img.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
            idx = min(len(ramp) - 1, max(0, int(lum * len(ramp))))
            cr, cg, cb = ramp[idx]
            px[x, y] = (cr, cg, cb, a)
    dst_path.parent.mkdir(parents=True, exist_ok=True)
    img.save(dst_path)


def make_balls(dst_path: Path, ramp: list[tuple[int, int, int]]) -> None:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    for cx, cy in [(5, 5), (10, 6), (7, 10), (11, 11)]:
        d.ellipse([cx - 3, cy - 3, cx + 3, cy + 3], fill=ramp[1] + (255,), outline=ramp[0] + (255,))
        d.ellipse([cx - 2, cy - 2, cx + 1, cy + 1], fill=ramp[-2] + (255,))
        d.point((cx - 1, cy - 1), fill=ramp[-1] + (255,))
    dst_path.parent.mkdir(parents=True, exist_ok=True)
    img.save(dst_path)


def make_blueprint(dst_path: Path) -> None:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([2, 2, 13, 13], fill=(0x1F, 0x4E, 0x8C, 255), outline=(0x12, 0x2F, 0x57, 255))
    d.rectangle([3, 3, 12, 12], outline=(0x4A, 0x86, 0xC8, 255))
    # White technical grid / gear diagram
    d.line([4, 6, 11, 6], fill=(0xE6, 0xF2, 0xFF, 255))
    d.line([4, 9, 11, 9], fill=(0xE6, 0xF2, 0xFF, 255))
    d.line([6, 4, 6, 11], fill=(0xE6, 0xF2, 0xFF, 255))
    d.ellipse([7, 7, 10, 10], outline=(0xFF, 0xFF, 0xFF, 255))
    dst_path.parent.mkdir(parents=True, exist_ok=True)
    img.save(dst_path)


def make_drafting_table() -> None:
    out_dir = TEX / "block/revolution"
    out_dir.mkdir(parents=True, exist_ok=True)
    # Top: blueprint + bronze rim
    top = Image.new("RGBA", (16, 16), BRONZE_RAMP[2] + (255,))
    d = ImageDraw.Draw(top)
    d.rectangle([0, 0, 15, 15], outline=BRONZE_RAMP[0] + (255,))
    d.rectangle([2, 2, 13, 13], fill=(0x1F, 0x4E, 0x8C, 255), outline=BRONZE_RAMP[3] + (255,))
    d.line([3, 5, 12, 5], fill=(0xD8, 0xEC, 0xFF, 255))
    d.line([5, 3, 5, 12], fill=(0xD8, 0xEC, 0xFF, 255))
    d.ellipse([7, 7, 11, 11], outline=(0xFF, 0xFF, 0xFF, 255))
    top.save(out_dir / "drafting_table_top.png")

    side = Image.new("RGBA", (16, 16), BRONZE_RAMP[1] + (255,))
    ds = ImageDraw.Draw(side)
    ds.rectangle([0, 0, 15, 3], fill=BRONZE_RAMP[2] + (255,))
    ds.rectangle([0, 0, 15, 15], outline=BRONZE_RAMP[0] + (255,))
    ds.rectangle([3, 5, 12, 13], fill=BRONZE_RAMP[2] + (255,), outline=BRONZE_RAMP[0] + (255,))
    side.save(out_dir / "drafting_table_side.png")

    bottom = Image.new("RGBA", (16, 16), BRONZE_RAMP[1] + (255,))
    ImageDraw.Draw(bottom).rectangle([0, 0, 15, 15], outline=BRONZE_RAMP[0] + (255,))
    bottom.save(out_dir / "drafting_table_bottom.png")


def main() -> None:
    thermal_mech = TEX / "item/thermal_mechanism.png"
    inc_thermal = TEX / "item/incomplete_thermal_mechanism.png"
    if thermal_mech.exists():
        recolor_ramp(thermal_mech, TEX / "item/casting_mechanism.png", CAST_IRON_RAMP)
        recolor_ramp(thermal_mech, TEX / "item/industrial_mechanism.png", STEEL_RAMP)
    if inc_thermal.exists():
        recolor_ramp(inc_thermal, TEX / "item/incomplete_casting_mechanism.png", CAST_IRON_RAMP)
        recolor_ramp(inc_thermal, TEX / "item/incomplete_industrial_mechanism.png", STEEL_RAMP)
    make_balls(TEX / "item/cast_iron_balls.png", CAST_IRON_RAMP)
    make_balls(TEX / "item/steel_balls.png", STEEL_RAMP)
    make_blueprint(TEX / "item/machining_blueprint.png")
    make_drafting_table()
    print("Generated R0 textures.")


if __name__ == "__main__":
    main()
