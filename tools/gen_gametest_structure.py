#!/usr/bin/env python3
"""Writes the empty structure template of the permanent game tests (src/main/java/.../gametest/).

Output: src/main/resources/data/createevenmorerecipes/structure/smoke.nbt (a 9x6x9 box with no blocks; the tests
place what they need themselves). A rerun leaves `git status` clean. Standard library only.
"""

import gzip
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from gen_ponder_structures import DATA_VERSION, Int, nbt_bytes  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "src/main/resources/data/createevenmorerecipes/structure/smoke.nbt"


def main():
    root = {
        "size": [Int(9), Int(6), Int(9)],
        "entities": [],
        "blocks": [],
        "palette": [{"Name": "minecraft:air"}],
        "DataVersion": Int(DATA_VERSION),
    }
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_bytes(gzip.compress(nbt_bytes(root), mtime=0))
    print("wrote", OUT.relative_to(ROOT))


if __name__ == "__main__":
    main()
