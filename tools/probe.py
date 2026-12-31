#!/usr/bin/env python3
"""Watch something happen in a headless server, instead of writing a throwaway game test (gametest/ProbeGameTests.java).

Usage (repo root):  python3 tools/probe.py "COMMAND" ["COMMAND" ...]      (~1-2 min: builds, runs the game tests, then these)

  trigger <block id> [seconds 5] [distance 3]     places a block, stands a survival player by it, sets it off (a trigger of
                                                  triggers_table.py is activated; others are only placed); each second: its
                                                  state, what the player lost and was told, and what is around
  event <block id> [seconds 30] [fight]           a player starts an events_table.py block and walks with its wards; with
                                                  fight, the raiders are removed every that many seconds
  mob <entity id> [seconds 20] [health 1.0] [distance 6]
                                                  the mob goes for the player: what it did each second (health 0.3 tests phases)
  hit <item id> [mob id]                          the player strikes a mob with it: "hit" and "kill" item hooks
  rooms [chambers 100] [text]                     in how many of so many trial chambers each of our rooms appears
  guns <attachment id>                            which TaCZ guns accept the attachment

A bare id is ours. The player is not ticked: effects show but do not run out or hurt over time.
Example:  python3 tools/probe.py "mob overseer 30 0.3" "guns createevenmorerecipes:match_ammo_kit"
"""
import subprocess
import sys

from _check_common import ROOT

M = "createevenmorerecipes"


def full(command):
    words = command.split()
    if len(words) > 1 and words[0] in ("trigger", "mob", "guns", "hit", "event") and ":" not in words[1]:
        words[1] = "%s:%s" % (M, words[1])
    return " ".join(words)


def main(argv):
    if not argv or argv[0] in ("-h", "--help"):
        print(__doc__)
        return 0
    asked = ";".join(full(c) for c in argv)
    run = subprocess.run([str(ROOT / "gradlew"), "runGameTestServer", "-Pprobe=" + asked], cwd=ROOT, text=True,
                         errors="replace", stdout=subprocess.PIPE, stderr=subprocess.STDOUT, timeout=1800)
    lines = run.stdout.splitlines()
    shown = [line.split("[probe] ", 1)[1] for line in lines if "[probe] " in line]
    if not shown:
        print("\n".join(lines[-30:]))
        return 1
    print("\n".join(shown))
    for i, line in enumerate(lines):
        if "[probe]" in line and "failed" in line:
            print("\n".join(lines[i + 1:i + 12]))
    return run.returncode


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
