"""Ponder structures of the Transportation and Storage update (read by tools/gen_ponder_structures.py).

Scenes: transport/ponder/scenes/TransportScenes (transport_chute, transport_vault, transport_belt).
Chute: a Chute Splitter at (2,2,2) with barrels below and to both sides; a Steel Chute and a Steel Filtered Chute stacked on it.
Vault: a Steel Vault at (2,1,2) with a Vault Interface on its north side, a Vault Sorter east of it (output east into a
barrel), an Overflow Funnel west of it (output west into a barrel) and a Stack Counter Sensor on top.
Belt: a Belt Splitter at (2,1,2) fed by a Steel Depot from the south with barrels in front, left and right; and a Belt Merger
at (6,1,4) fed by three Depots that feeds an Item Buffer Tunnel at (6,1,3) in front of it, into a barrel.
"""

from gen_ponder_structures import Structure, ours


def chute():
    s = Structure("transport_chute", 5, 6, 5)
    s.put(2, 2, 2, ours("chute_splitter"), facing="north")
    for x, y, z in ((1, 2, 2), (3, 2, 2), (2, 1, 2), (2, 2, 1), (2, 2, 3)):
        s.put(x, y, z, "barrel", facing="up", open=False)
    s.put(2, 3, 2, ours("steel_chute"), shape="normal")
    s.put(2, 4, 2, ours("steel_filtered_chute"), powered=False)
    return s


def vault():
    s = Structure("transport_vault", 6, 4, 5)
    s.put(2, 1, 2, ours("steel_vault"))
    s.put(2, 1, 1, ours("vault_interface"), facing="south")
    s.put(3, 1, 2, ours("vault_sorter"), facing="east", powered=False)
    s.put(4, 1, 2, "barrel", facing="up", open=False)
    s.put(1, 1, 2, ours("overflow_funnel"), facing="west")
    s.put(0, 1, 2, "barrel", facing="up", open=False)
    s.put(2, 2, 2, ours("stack_counter_sensor"), facing="down", power=3)
    return s


def belt():
    s = Structure("transport_belt", 8, 3, 6)
    s.put(2, 1, 3, ours("steel_depot"))
    s.put(2, 1, 2, ours("belt_splitter"), facing="north")
    for x, z in ((2, 1), (3, 2), (1, 2)):
        s.put(x, 1, z, "barrel", facing="up", open=False)
    for x, z in ((5, 4), (7, 4), (6, 5)):
        s.put(x, 1, z, ours("steel_depot"))
    s.put(6, 1, 4, ours("belt_merger"), facing="north")
    s.put(6, 1, 3, ours("item_buffer_tunnel"), facing="north")
    s.put(6, 1, 2, "barrel", facing="up", open=False)
    return s


STRUCTURES = [chute, vault, belt]
