#!/usr/bin/env python3
"""Reruns the table generators in the working tree, after a merge joined the work of two branches (tools/cloud_finish.sh --sync).

    python3 tools/regen_merged.py

Manifests and Generated*.java of both sides are merged without conflicts (.gitattributes), so only a generator run makes them right
again. Unchanged tables leave the tree as it is. Needs what the generators read (a build once). Exit 1 when one still fails after a
second try (another one's output may have been missing on the first). Stdlib only.
"""
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
# In this order: the Ponder scenes and texts read what the others wrote
SCRIPTS = ["tables/gen_*.py", "multiblocks/gen_*.py", "culinary/gen_foods.py", "decor/gen_decor.py", "supercompressed/gen_supercompressed.py",
           "tables/gen_machine_ponder.py", "gen_ponder_structures.py", "gen_ponder_lang.py"]


def run(scripts):
    """-> {script: end of its output} of those that failed"""
    failed = {}
    for script in scripts:
        proc = subprocess.run([sys.executable, str(script)], cwd=ROOT, capture_output=True, text=True)
        if proc.returncode:
            failed[script] = (proc.stderr.strip() or proc.stdout.strip())[-600:]
    return failed


def main():
    if len(sys.argv) > 1:
        print(__doc__)
        return 2
    failed = run(s for pattern in SCRIPTS for s in sorted((ROOT / "tools").glob(pattern)))
    for script, output in run(failed).items():
        print("%s failed:\n%s" % (script.relative_to(ROOT), output))
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
