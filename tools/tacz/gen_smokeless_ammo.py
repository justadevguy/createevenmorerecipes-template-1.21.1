#!/usr/bin/env python3
"""Fluid Expansion F8b: a Smokeless Powder twin of every ammo recipe that uses gunpowder.

Writes recipe/<type>/smokeless/<name>.json next to the hand-written originals (same output, `#c:gunpowders` swapped
for `createevenmorerecipes:smokeless_powder`). Deterministic: a rerun leaves git status clean.
"""
import json
import os

ROOT = os.path.join(os.path.dirname(__file__), "..", "..", "src/main/resources/data/createevenmorerecipes/recipe")
SOURCES = [
    "mixing/9mm.json",
    "sequenced_assembly/pistol_cartridge_pack.json",
    "sequenced_assembly/rifle_cartridge_pack.json",
    "sequenced_assembly/shotgun_shell_pack.json",
    "sequenced_assembly/magnum_cartridge_pack.json",
]
SMOKELESS = {"item": "createevenmorerecipes:smokeless_powder"}


def swap(node):
    if isinstance(node, dict):
        if node == {"tag": "c:gunpowders"}:
            return dict(SMOKELESS)
        return {k: swap(v) for k, v in node.items()}
    if isinstance(node, list):
        return [swap(v) for v in node]
    return node


def main():
    for src in SOURCES:
        with open(os.path.join(ROOT, src)) as f:
            data = json.load(f)
        out = swap(data)
        assert out != data, src
        folder, name = os.path.split(src)
        dest_dir = os.path.join(ROOT, folder, "smokeless")
        os.makedirs(dest_dir, exist_ok=True)
        with open(os.path.join(dest_dir, name), "w") as f:
            json.dump(out, f, indent=2)
            f.write("\n")
        print("wrote", os.path.join(folder, "smokeless", name))


if __name__ == "__main__":
    main()
