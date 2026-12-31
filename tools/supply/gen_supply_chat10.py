#!/usr/bin/env python3
"""Writes the JEI info pages of the Supply Chain blocks and items of chats 1 to 6 (never hand-edit them). Their Ponder scenes are
entries of tools/tables/scenes_table.py.

Usage (from the repo root):

    python3 tools/supply/gen_supply_chat10.py
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g  # noqa: E402

PAGES = {
    "fluid_stock_link": "Put it on a Fluid Packager: the tank behind the packager shows up as stock in its network, in mB.",
    "fluid_marker": "Names a fluid for Factory Gauges, Dispensing Taps and rule boards. Right-click a tank with it, or hold a "
                    "container in the other hand. Sneak and use it in the air to clear it.",
    "dispensing_tap": "Fills the held container straight from the tanks of its network. Click a stock link with the item before "
                      "placing it.",
    "tank_farm_board": "Totals every fluid in the network's tanks: goggles, chat, Display Link and a comparator.",
    "scan_post": "Packages passing it are added to their tracking history.",
    "tracking_tablet": "Lists tracked packages and where each one has been.",
    "lost_package_office": "Collects packages that never arrived.",
    "network_monitor": "Shows what its network holds, with a graph of how the stock changed.",
    "stock_alarm_panel": "Holds minimum and maximum rules for stocked items and gives redstone while one is broken.",
    "order_scheduler": "Sends its order on a redstone pulse or a timer. A contract clipboard loads what the contract still lacks, "
                       "and a standing contract is ordered once every round.",
    "network_remote": "Opens its stock network from anywhere you stand.",
    "freight_office": "Offers freight contracts and exchanges Freight Vouchers. Filling contracts raises your reputation.",
    "delivery_dock": "Holds a contract clipboard and takes what the contract lacks, by hand, funnel, pipe or package.",
    "contract_board": "Shows the contracts of whoever placed it.",
    "contract_clipboard": "A contract from the Freight Office. Put it in a Delivery Dock.",
    "freight_voucher": "The pay for a filled contract. Exchange it at a Freight Office.",
    "factory_floor_board": "Lists the factories linked to it and what each one is waiting for.",
}


if __name__ == "__main__":
    entries = {}
    for name, text in PAGES.items():
        entries.update(g.info(name, text))
    g.lang(entries)
