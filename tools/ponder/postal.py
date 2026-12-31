"""Ponder structures of the Postal (Vanilla+ Logistics) update (read by tools/gen_ponder_structures.py).

Scenes: postal/ponder/scenes/PostalScenes (ids `postal/<name>`), files `ponder/postal/<name>.nbt`. Every block is placed in its
default state; the scene edits block state by hand (FLAG, POWERED, POWERED rail, FILLED, LIT, STATUS).

parcels: Package Crate (2, 1, 3); Delivery Bell (6, 1, 3).
mail: Mailbox (2, 1, 3); Mail Slot (5, 1, 3) facing south with a Package Crate behind it (5, 1, 2); Package Shelf (8, 1, 3).
carts: a rail line along z at x = 4 with the Cart Stop Rail at (4, 1, 3); an unloading Cart Dock (5, 1, 3) with a crate (6, 1, 3);
       a loading Cart Dock (3, 1, 3) with a crate (2, 1, 3).
frogs: Relay Frogports (2, 1, 3) and (6, 1, 3); a Steel Long-Tongue Frogport (9, 1, 3) with a Frog Pond (10, 1, 3);
       a Stone Frog Statue (2, 1, 5) and a Wooden Frog Perch (4, 1, 5).
shops: Shop Counter (2, 1, 3) with a Price Board above (2, 2, 3) and a Till (4, 1, 3); Vending Machine (7, 1, 3);
       Order Lectern (10, 1, 3).
gauges: Link Lantern (2, 1, 3); Gauge Status Frame (5, 1, 3); the 8 Postal Decor blocks in a row (1..8, 1, 5).
"""

from gen_ponder_structures import Structure, ours

DECOR = ["postal_counter", "pigeonholes", "postal_sign", "sorting_table", "parcel_scale", "postal_lamp_post", "mail_sack",
         "notice_board"]


def parcels():
    s = Structure("postal/parcels", 9, 4, 7)
    s.put(2, 1, 3, ours("package_crate"))
    s.put(6, 1, 3, ours("delivery_bell"), powered=False)
    return s


def mail():
    s = Structure("postal/mail", 11, 4, 7)
    s.put(2, 1, 3, ours("mailbox"), facing="south", flag=False)
    s.put(5, 1, 2, ours("package_crate"))
    s.put(5, 1, 3, ours("mail_slot"), facing="south")
    s.put(8, 1, 3, ours("package_shelf"), facing="south")
    return s


def carts():
    s = Structure("postal/carts", 9, 4, 7)
    for z in (0, 1, 2, 4, 5, 6):
        s.put(4, 1, z, "rail")
    s.put(4, 1, 3, ours("cart_stop_rail"), powered=False)
    s.put(5, 1, 3, ours("cart_dock"), facing="west", load=False)
    s.put(6, 1, 3, ours("package_crate"))
    s.put(3, 1, 3, ours("cart_dock"), facing="east", load=True)
    s.put(2, 1, 3, ours("package_crate"))
    return s


def frogs():
    s = Structure("postal/frogs", 12, 4, 7)
    s.put(2, 1, 3, ours("relay_frogport"))
    s.put(6, 1, 3, ours("relay_frogport"))
    s.put(9, 1, 3, ours("steel_long_tongue_frogport"))
    s.put(10, 1, 3, ours("frog_pond"))
    s.put(2, 1, 5, ours("stone_frog_statue"), facing="south")
    s.put(4, 1, 5, ours("wooden_frog_perch"), facing="south")
    return s


def shops():
    s = Structure("postal/shops", 13, 4, 7)
    s.put(2, 1, 3, ours("shop_counter"), facing="south")
    s.put(2, 2, 3, ours("price_board"), facing="south")
    s.put(4, 1, 3, ours("till"), facing="south")
    s.put(7, 1, 3, ours("vending_machine"), facing="south")
    s.put(10, 1, 3, ours("order_lectern"), facing="south", filled=False)
    return s


def gauges():
    s = Structure("postal/gauges", 10, 4, 7)
    s.put(2, 1, 3, ours("link_lantern"), facing="down", lit=False)
    s.put(5, 1, 3, ours("gauge_status_frame"), facing="down", status="off")
    for i, name in enumerate(DECOR):
        s.put(1 + i, 1, 5, ours(name), facing="south")
    return s


STRUCTURES = [parcels, mail, carts, frogs, shops, gauges]
