"""Writes the freight_contract and freight_exchange datapack JSON of contracts_table.py (format there)."""

from pathlib import Path

from contracts_table import CONTRACTS, EXCHANGE
from tables_common import Owned, check_keys, g, parse

import sys

sys.path.insert(0, str(g.TOOLS / "supply"))
import gen_supply_chat6 as shipped  # noqa: E402  (its ids and the voucher rules)

HERE = Path(__file__).resolve().parent


def amount(spec):
    count, chance, name = parse(spec)
    if chance is not None:
        sys.exit("%r: a contract line has no chance" % spec)
    return {**g.ing(name), "count": count}


def contract(e):
    check_keys(e, {"id", "title", "level", "vouchers", "reputation"}, {"items", "fluids", "weight", "time", "standing", "courier", "freight"})
    uid = e["id"]
    if not 1 <= e["level"] <= 5 or e["vouchers"] < 1 or e["reputation"] < 1:
        sys.exit("%s: level is 1 to 5, vouchers and reputation at least 1" % uid)
    if not e.get("items") and not e.get("fluids") and not e.get("courier"):
        sys.exit("%s: needs items or fluids" % uid)
    if uid in shipped.CONTRACTS:
        sys.exit("%s: gen_supply_chat6.py already has this contract" % uid)
    data = {"level": e["level"], "vouchers": e["vouchers"], "reputation": e["reputation"]}
    if "weight" in e:
        data["weight"] = e["weight"]
    for key in ("time", "standing", "courier", "freight"):
        if key in e:
            data[key] = e[key]
    if e.get("items"):
        data["items"] = [amount(s) for s in e["items"]]
    if e.get("fluids"):
        data["fluids"] = [{("tag" if f.startswith("#") else "fluid"): g.ref(f.lstrip("#")), "amount": mb} for f, mb in e["fluids"]]
    return data


def offer(e):
    check_keys(e, {"id", "item", "count", "cost", "level"}, set())
    uid, item = e["id"], e["item"]
    gates = (g.TOOLS / "gates.json").read_text()
    if uid in shipped.EXCHANGE:
        sys.exit("%s: gen_supply_chat6.py already has this offer" % uid)
    if not item.startswith("minecraft:") or any(w in item.split(":")[1] for w in shipped.FORBIDDEN) or '"%s"' % item in gates:
        sys.exit("%s: vouchers buy vanilla comforts only, no metal and nothing gated" % uid)
    return {"item": item, "count": e["count"], "cost": e["cost"], "level": e["level"]}


def main():
    owned = Owned(HERE / "generated_contracts.json", __file__)
    for e in CONTRACTS:
        data, key = contract(e), "contract.%s.%s" % (g.MOD, e["id"])
        owned.new(e["id"], e, key)
        path = g.DATA / ("freight_contract/%s.json" % e["id"])
        g.write_json(path, data)
        owned.file(path)
        owned.lang({key: e["title"]})
    for e in EXCHANGE:
        data = offer(e)
        owned.new("exchange_" + e["id"], e, None)
        path = g.DATA / ("freight_exchange/%s.json" % e["id"])
        g.write_json(path, data)
        owned.file(path)
    gone = owned.finish()
    print("%d contracts, %d offers, %d removed" % (len(CONTRACTS), len(EXCHANGE), gone))


if __name__ == "__main__":
    main()
