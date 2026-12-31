#!/usr/bin/env python3
"""Bits & Bobs lang (stdlib): every `en_us.json` key of the update as ONE block, written through tools/lang_add.py (an
existing key is replaced in place, so a rerun changes nothing). Owner of: the part names `item.createevenmorerecipes.<metal>_<form>`,
the machines' names and tooltips, the JEI titles / time line / info pages, the "Made in" tooltip and the advancements.
Edit the text HERE (the numbers quoted are copied by hand from `bitsbobs/BitsBobs.java` and `forms.py`: stress per RPM,
yield targets); a later chat appends its rows.

Run from the repo root:  python3 tools/smallparts/gen_smallparts_lang.py
"""
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import forms  # noqa: E402

ROOT = HERE.parent.parent
M = "createevenmorerecipes"

MACHINE_TEXT = {
    "washer_punch": dict(
        summary="Punches _washers_, _lock washers_, _shims_ and _circlips_ out of sheet metal, about _1.5x_ what a hand route would give.",
        cond="When turned from below (_4 SU_ per RPM)",
        beh="Feed it _sheets_ of iron, brass, bronze, cast iron, steel, stainless steel, titanium or carbon steel. Set the _filter_ on top to pick the part.",
        adv_title="Punch Line", adv_desc="Place a Washer Punch. Every bolt needs a washer, and now you can make a pile of them",
        info="The Washer Punch is the first machine of the Bits & Bobs update, and needs only an Andesite Mechanism. It punches a metal sheet into a batch of washers, lock washers, shims or circlips, in eight metals (iron, brass, bronze, cast iron, steel, stainless steel, titanium, carbon steel) at about 1.5 times the yield of a hand route. One metal makes several parts: set the filter on top to pick the part, or the first match by recipe id runs. Turn it from below (4 SU per RPM); the batch sizes are on the recipe pages. These parts are machine-only: nothing else makes them, and nothing turns them back into metal."),
    "cold_header": dict(
        summary="Cold-forms _screws_, _hex nuts_, _blind rivets_ and _ferrules_ from ingots, about _1.75x_ a hand route.",
        cond="When turned from below (_8 SU_ per RPM)",
        beh="Feed it _ingots_ of any of the eight Bits & Bobs metals. Set the _filter_ on top to pick the part.",
        adv_title="Head Start", adv_desc="Place a Cold Header. Screws and nuts by the dozen from a single ingot",
        info="The Cold Header squeezes an ingot through its heading die into screws, hex nuts, blind rivets or ferrules at about 1.75 times a hand route, in eight metals. It needs a Precision Mechanism to build, so it is the Brass tier. Set the filter on top to pick the part. Turn it from below (8 SU per RPM). The parts are machine-only: nothing else makes them, and nothing turns them back into metal."),
    "thread_roller": dict(
        summary="Rolls _studs_ and _threaded rod_ from ingots at _2x_ a hand route.",
        cond="When turned from below (_8 SU_ per RPM)",
        beh="Feed it _ingots_ of any of the eight Bits & Bobs metals. Set the _filter_ on top to pick the part.",
        adv_title="Thread the Needle", adv_desc="Place a Thread Roller. Rolled threads are stronger than cut ones, and quicker too",
        info="The Thread Roller rolls a thread into an ingot's worth of metal, making studs or threaded rod at twice the yield of a hand route, in eight metals. It is the Bronze tier and needs a Thermal Mechanism to build. Set the filter on top to pick the part. Turn it from below (8 SU per RPM). The parts are machine-only: nothing else makes them, and nothing turns them back into metal."),
    "wire_former": dict(
        summary="Bends _staples_, _cotter pins_ and _hooks and eyes_ out of ingots at _2x_ a hand route.",
        cond="When turned from below (_6 SU_ per RPM)",
        beh="Feed it _ingots_ of any of the eight Bits & Bobs metals. Set the _filter_ on top to pick the part.",
        adv_title="Bent Out of Shape", adv_desc="Place a Wire Former. Wire goes in, tiny useful loops come out",
        info="The Wire Former draws an ingot into wire and bends it into staples, cotter pins or hooks and eyes at twice the yield of a hand route, in eight metals. It is the Bronze tier and needs a Thermal Mechanism to build. Set the filter on top to pick the part. Turn it from below (6 SU per RPM). The parts are machine-only: nothing else makes them, and nothing turns them back into metal."),
}
MACHINE_TEXT.update({
    "gear_shaper": dict(
        summary="Cuts _bevel gears_, _worm gears_, _helical gears_, _racks_ and _sprockets_ from ingots at _2x_ a hand route.",
        cond="When turned from below (_12 SU_ per RPM)",
        beh="Feed it _ingots_ of any of the eight Bits & Bobs metals. Set the _filter_ on top to pick the part.",
        adv_title="Cog in the Machine", adv_desc="Place a Gear Shaper. Teeth cut true, by the dozen",
        info="The Gear Shaper cuts an ingot into a batch of bevel gears, worm gears, helical gears, racks or sprockets at about twice the yield of a hand route, in eight metals. It is the Steel tier and needs a Thermal Mechanism to build, along with steel gears, hex nuts and screws from the Cold Header. Set the filter on top to pick the part. Turn it from below (12 SU per RPM). The parts are machine-only: nothing else makes them, and nothing turns them back into metal."),
    "ring_roller": dict(
        summary="Rolls _piston rings_ and _collars_ from ingots at _2.25x_ a hand route.",
        cond="When turned from below (_10 SU_ per RPM)",
        beh="Feed it _ingots_ of any of the eight Bits & Bobs metals. Set the _filter_ on top to pick the part.",
        adv_title="Ring Leader", adv_desc="Place a Ring Roller. Round and round it goes, and a ring comes out",
        info="The Ring Roller rolls an ingot into a batch of piston rings or collars at about 2.25 times the yield of a hand route, in eight metals. It is a Cast Iron machine and needs a Thermal Mechanism to build, along with cast iron studs. Set the filter on top to pick the part. Turn it from below (10 SU per RPM). The parts are machine-only: nothing else makes them, and nothing turns them back into metal."),
    "bearing_assembler": dict(
        summary="Builds _roller bearings_ and _thrust bearings_ from ingots at _2x_ a hand route.",
        cond="When turned from below (_12 SU_ per RPM)",
        beh="Feed it _ingots_ of any of the eight Bits & Bobs metals. Set the _filter_ on top to pick the part.",
        adv_title="Smooth Operator", adv_desc="Place a Bearing Assembler. Less friction, more everything",
        info="The Bearing Assembler turns an ingot into a batch of roller bearings or thrust bearings at about twice the yield of a hand route, in eight metals. It is the Steel tier and needs a Thermal Mechanism to build, along with steel washers and circlips. Set the filter on top to pick the part. Turn it from below (12 SU per RPM). The parts are machine-only: nothing else makes them, and nothing turns them back into metal."),
})
MACHINE_TEXT.update({
    "micro_moulder": dict(
        summary="Moulds _O-rings_, _grommets_, _nylon washers_ and _cable ties_ from rubber and plastic: the soft parts.",
        cond="When turned from below (_6 SU_ per RPM)",
        beh="Feed it _Rubber_ (12 O-rings or 8 grommets a run), a _Plastic Sheet_ (24 nylon washers) or _Polyethylene Pellets_ (16 cable ties). Set the _filter_ on top to pick the part.",
        adv_title="Soft Spot", adv_desc="Place a Micro Moulder. Rubber and plastic in, tiny soft parts out",
        info="The Micro Moulder presses rubber and plastic into the soft parts that the metal machines cannot make: O-rings and grommets from Rubber, nylon washers from Plastic Sheets and cable ties from Polyethylene Pellets. It is the Brass tier and needs a Precision Mechanism, a Fastener Pack and a Drive Pack to build, so a Kitting Bench comes first. Set the filter on top to pick the part, or the first match by recipe id runs. Turn it from below (6 SU per RPM). The soft parts are machine-only: nothing else makes them, and nothing turns them back into the polymer."),
    "kitting_bench": dict(
        summary="Bundles parts into _packs_: a Fastener, Bearing, Seal or Drive Pack, standard or heavy.",
        cond="When turned from below (_4 SU_ per RPM)",
        beh="Four input slots hold the parts of one pack. Set the _filter_ on top to pick the pack.",
        adv_title="Kit and Caboodle", adv_desc="Place a Kitting Bench. One pack carries what a whole recipe needs",
        info="The Kitting Bench takes the parts of one pack in its four input slots and bundles them into a Fastener Pack, Bearing Pack, Seal Pack or Drive Pack, each in a standard grade (iron-class parts) and a heavy grade (steel and titanium parts). The recipes of the machines that follow take packs instead of a dozen loose parts. It is the Brass tier and needs a Precision Mechanism to build, with brass screws and hex nuts from the Cold Header. Set the filter on top to pick the pack. Turn it from below (4 SU per RPM). A pack costs exactly its parts and nothing turns it back into parts."),
    "plating_barrel": dict(
        summary="Plates fasteners with zinc so they resist corrosion: eight parts and a _zinc nugget_ make eight _plated_ parts.",
        cond="When turned from below (_6 SU_ per RPM)",
        beh="Feed it _8 parts_ of one form (ferrules, collars, washers, lock washers, screws, hex nuts, blind rivets or studs) in iron, brass, cast iron, steel or carbon steel, and a _Zinc Nugget_.",
        adv_title="Zinc Coating", adv_desc="Place a Plating Barrel. A thin layer of zinc keeps the rust away",
        info="The Plating Barrel tumbles eight parts of one form in a zinc bath and gives back the same eight parts marked as plated (they glint). It takes one Zinc Nugget a run and works on ferrules, collars, washers, lock washers, screws, hex nuts, blind rivets and studs in iron, brass, cast iron, steel and carbon steel (stainless steel, bronze and titanium resist corrosion already). A plated Ferrule or Collar right-clicked on a pipe, pump, valve or tank armours that block against corrosion for good, until the block breaks; any corrosion it already has is cleared. Plated parts work in every recipe the plain ones do. It is a Steel machine and needs a Thermal Mechanism, a Heavy Seal Pack and a Heavy Fastener Pack to build. Turn it from below (6 SU per RPM)."),
})
MACHINE_TEXT["riveting_station"] = dict(
    summary="Rivets steel plates and parts into _Riveted Tank Plates_ and _Reinforced Frames_, the heavy components of the Bits & Bobs drives.",
    cond="When turned from below (_8 SU_ per RPM)",
    beh="Four input slots hold the plates and parts of one recipe. Set the _filter_ on top to pick the product.",
    adv_title="Rivet Fever", adv_desc="Place a Riveting Station. Plates and rivets in, armour plating out",
    info="The Riveting Station takes steel plates and parts in its four input slots and rivets them together: 4 Steel Plates and 8 Steel Blind Rivets make 4 Riveted Tank Plates; 4 each of Steel Threaded Rod, Stud, Hex Nut and Collar make 1 Reinforced Frame. Both are components, not parts: nothing turns them back into metal. They go into the Compressed twins of the Bits & Bobs machines, the Screw Jack and the Fastener Deployer. It is a Steel machine and needs a Thermal Mechanism, a Heavy Fastener Pack and a Mechanical Press to build. Turn it from below (8 SU per RPM).")
TITLES = {"riveting": "Riveting", "punching": "Punching", "cold_heading": "Cold Heading", "thread_rolling": "Thread Rolling", "wire_forming": "Wire Forming",
          "gear_shaping": "Gear Shaping", "ring_rolling": "Ring Rolling", "bearing_assembly": "Bearing Assembly",
          "micro_moulding": "Micro Moulding", "kitting": "Kitting", "plating": "Plating"}

PACK_TEXT = {
    "fastener": ("Washers, screws and hex nuts bundled for the recipes that need a handful of fasteners.", "fasteners"),
    "bearing": ("Roller bearings, thrust bearings and collars bundled for the recipes that need something to turn on.", "bearings"),
    "seal": ("O-rings, grommets and piston rings bundled for the recipes that need to keep something in.", "seals"),
    "drive": ("Gears, sprockets and racks bundled for the recipes that need something to move.", "drive parts"),
}
PACK_GRADE = {"standard": "Standard grade: iron parts.", "heavy": "Heavy grade: steel and titanium parts."}
STORAGE_TEXT = dict(
    hopper=dict(summary="A hopper for _parts and packs_ only: it moves _8 items every 8 ticks_.",
                cond1="When above or beside an inventory",
                beh1="Takes parts and packs from the inventory above and puts them into the one it faces (5 slots). A redstone signal stops it.",
                cond2="When clicked with a Nail Gun, Rivet Gun or Bolt Driver",
                beh2="Tops the gun's fasteners up from the nails, rivets and bolts inside.",
                info="The Parts Hopper holds up to five stacks of parts and packs, takes them from the inventory above and moves them into the one it faces, 8 items every 8 ticks (a vanilla hopper moves one in 8). Click it with a part to fill it by hand, with an empty hand to see how many items it holds, sneak with an empty hand to take everything back. Click it with a Nail Gun, Rivet Gun or Bolt Driver to top the gun up to 64 blocks of fasteners from the Iron Nails, Bronze Rivets and Steel Bolts inside (bolts first). A redstone signal stops it. It only takes parts and packs, so feeding a machine from it never jams on the wrong item."),
    cabinet=dict(summary="A steel cabinet with _36 slots_ that hold only parts and packs.",
                 cond1="When right-clicked",
                 beh1="Opens its drawers. Hoppers, chutes and pipes reach it from every side; a comparator reads how full it is.",
                 cond2="When clicked with a Nail Gun, Rivet Gun or Bolt Driver",
                 beh2="Tops the gun's fasteners up from the nails, rivets and bolts inside.",
                 info="The Parts Cabinet has 36 slots that take only parts and packs (everything in the Hardware Satchel's list, every Bits & Bobs part and pack). Hoppers, chutes and pipes can fill and empty it from every side, a comparator reads how full it is, and its contents drop when it is broken. Click it with a Nail Gun, Rivet Gun or Bolt Driver to top the gun up to 64 blocks of fasteners from the nails, rivets and bolts inside."),
)
ADV3 = {
    "parts_hopper": ("Hop To It", "Place a Parts Hopper. It only ever moves the right things"),
    "parts_cabinet": ("Everything in Its Place", "Place a Parts Cabinet and give every washer a drawer"),
    "pack": ("Pack It Up", "Obtain a pack from a Kitting Bench"),
}

# Machine Upgrades (Roller Bearing Kit 0.60 stress, Worm Gearset 1.75 speed / 1.05 stress, Seal Kit): numbers in `bitsbobs/BitsBobs`.
UPGRADE_TEXT = {
    "roller_bearing_kit": ("Roller Bearing Kit",
        "A caged ring of rollers that makes a machine _run lighter_.",
        "Fits to the machine: it needs _40%% less stress_ at the same RPM. It does not change what the machine makes. A machine holds one upgrade (two on a Compressed one), one of each kind: it takes the place of a bearing kit.",
        "A Roller Bearing Kit is a bearing upgrade, fitted by right-clicking a Workshop machine. It cuts the machine's stress by 40%%, a little better than the Fortified Steel kit (38%%) and not quite the Titanium kit (45%%). It is made from a Steel Bearing Kit and steel roller and thrust bearings, so it needs the Bearing Assembler. Sneak and right-click with an empty hand to take it back."),
    "worm_gearset": ("Worm Gearset",
        "A worm-driven gearset that makes a machine _work faster_ without much extra load.",
        "Fits to the machine: it works _75%% faster_ at the same RPM, for only _5%% more stress_. It does not change what the machine makes. A machine holds one upgrade (two on a Compressed one), one of each kind: it takes the place of a gearset.",
        "A Worm Gearset is a gearset upgrade, fitted by right-clicking a Workshop machine. The machine works 75%% faster at the same RPM, for only 5%% more stress: faster than the Steel Gearset (50%%) and far lighter than the Hardened one. It is made from a Steel Gearset and steel worm and helical gears from the Gear Shaper. Sneak and right-click with an empty hand to take it back."),
    "seal_kit": ("Seal Kit",
        "A rubber seal with steel rings that lets a machine _rest for free_.",
        "Fits to the machine: while the machine has _nothing to do_ (no recipe in it) it counts as _no stress_ on the network, and it counts in full again the moment it starts working. A machine holds one upgrade (two on a Compressed one), one of each kind.",
        "A Seal Kit is fitted by right-clicking a Workshop machine. While the machine has no recipe in it, the network counts none of its stress; when it starts a recipe it counts in full again, so a network can overstress when idle machines start together. A stalled machine (output full) still counts as working. It is made from steel piston rings and collars, so it needs the Ring Roller. The Seal Kit is its own kind of upgrade, so a Compressed machine (two slots) can hold it together with a bearing kit or a gearset. Sneak and right-click with an empty hand to take it back."),
}

# Sprocket Chain Drives (ranges / links / stress from forms.SPROCKET_DRIVES, copied into the text below)
SPROCKET_TEXT = dict(
    summary="A toothed wheel on a shaft that passes rotation to other sprockets along a _chain_.",
    cond1="When right-clicked with a _chain_, then another sprocket",
    beh1="Links the two with chains (one per two blocks) if they turn on the _same axis_, sit in a _straight line_ and are within range: _%s blocks_, %s links per sprocket, _%s SU_ per RPM. Rotation passes at the same speed and direction.",
    cond2="When sneaking, with an empty hand",
    beh2="Cuts the newest link and gives the chains back.",
    info="A Sprocket Chain Drive is a wheel on a shaft. Click it with a vanilla chain and then another sprocket that turns on the same axis, in a straight line from it, and the two are linked: they turn at the same speed in the same direction, and the stress adds up on one network. A link costs one chain per two blocks of distance (rounded up), given back when it is cut (sneak and right-click with an empty hand) or a sprocket is broken. Tiers: Steel reaches 8 blocks with 2 links per sprocket (2 SU per RPM), Titanium 16 blocks with 3 links (1.5 SU), Carbon Steel 32 blocks with 4 links (1 SU). A link takes the shorter range of its two sprockets. The Rope Drive Pulley links two pulleys end to end along their shafts; a chain links shafts side by side.",
)
SPROCKET_ADV = dict(title="Chain Reaction", desc="Place a Sprocket Chain Drive. Two shafts, side by side, turning as one")


def main():
    kv = []
    for form in forms.FORMS:
        for metal in forms.METALS:
            kv.append(("item.%s.%s" % (M, forms.part_id(metal, form)), forms.part_name(metal, form)))
    for machine in forms.MACHINES:
        mid, t = machine["id"], MACHINE_TEXT[machine["id"]]
        kv += [("block.%s.%s" % (M, mid), machine["name"]),
               ("block.%s.%s.tooltip.summary" % (M, mid), t["summary"]),
               ("block.%s.%s.tooltip.condition1" % (M, mid), t["cond"]),
               ("block.%s.%s.tooltip.behaviour1" % (M, mid), t["beh"]),
               ("%s.recipe.%s" % (M, machine["type"]), TITLES[machine["type"]]),
               ("%s.info.bitsbobs.%s" % (M, mid), t["info"]),
               ("advancements.%s.fabrication.%s.title" % (M, mid), t["adv_title"]),
               ("advancements.%s.fabrication.%s.description" % (M, mid), t["adv_desc"])]
    for drive in forms.SPROCKET_DRIVES:
        did, t = drive["id"], SPROCKET_TEXT
        kv += [("block.%s.%s" % (M, did), drive["name"]),
               ("block.%s.%s.tooltip.summary" % (M, did), t["summary"]),
               ("block.%s.%s.tooltip.condition1" % (M, did), t["cond1"]),
               ("block.%s.%s.tooltip.behaviour1" % (M, did), t["beh1"] % (drive["range"], drive["links"], drive["stress"])),
               ("block.%s.%s.tooltip.condition2" % (M, did), t["cond2"]),
               ("block.%s.%s.tooltip.behaviour2" % (M, did), t["beh2"])]
    kv += [("%s.info.bitsbobs.sprocket_chain_drive" % M, SPROCKET_TEXT["info"]),
           ("advancements.%s.fabrication.sprocket_chain_drive.title" % M, SPROCKET_ADV["title"]),
           ("advancements.%s.fabrication.sprocket_chain_drive.description" % M, SPROCKET_ADV["desc"]),
           ("%s.sprocket.goggles" % M, "Chain links: %s / %s (range %s blocks)"),
           ("%s.sprocket.first" % M, "First sprocket marked: click the second one with the chain"),
           ("%s.sprocket.cancelled" % M, "Linking cancelled"),
           ("%s.sprocket.lost" % M, "A sprocket is gone: start again"),
           ("%s.sprocket.axis" % M, "The sprockets must turn on the same axis"),
           ("%s.sprocket.aligned" % M, "The sprockets must be in a straight line, side by side (not along the shaft)"),
           ("%s.sprocket.too_close" % M, "The sprockets are too close: they need at least 2 blocks between their centres"),
           ("%s.sprocket.too_far" % M, "Too far: the longest link is %s blocks"),
           ("%s.sprocket.already" % M, "These two are already linked"),
           ("%s.sprocket.full" % M, "A sprocket has no free link left"),
           ("%s.sprocket.need_chain" % M, "You need %s chains for this link"),
           ("%s.sprocket.linked" % M, "Linked over %s blocks"),
           ("%s.sprocket.cut" % M, "Link cut"),
           ("%s.upgrade.goggles.seal" % M, "free while idle"),
           ("%s.info.hardware.upgrade.seal" % M, UPGRADE_TEXT["seal_kit"][3])]
    for uid, (name, summary, behaviour, info) in UPGRADE_TEXT.items():
        kv += [("item.%s.%s" % (M, uid), name),
               ("item.%s.%s.tooltip.summary" % (M, uid), summary),
               ("item.%s.%s.tooltip.condition1" % (M, uid), "When right-clicked on a Workshop machine"),
               ("item.%s.%s.tooltip.behaviour1" % (M, uid), behaviour),
               ("%s.info.bitsbobs.%s" % (M, uid), info)]
    for soft in forms.SOFT:
        kv.append(("item.%s.%s" % (M, soft["id"]), soft["name"]))
    for pack in forms.PACKS:
        text, what = PACK_TEXT[pack["kind"]]
        parts = []
        for tag, metal, count in pack["inputs"]:
            form = next((f for f in forms.FORMS if f["tag"] == tag), None) or next(f for f in forms.SOFT if f["tag"] == tag)
            parts.append("%d %s%s" % (count, forms.metal_by_id(metal)["name"] + " " if metal else "", form["name"] + "s"))
        kv += [("item.%s.%s" % (M, pack["id"]), pack["name"]),
               ("item.%s.%s.tooltip.summary" % (M, pack["id"]), text + " " + PACK_GRADE[pack["grade"]]),
               ("item.%s.%s.tooltip.condition1" % (M, pack["id"]), "Contents (the parts it was made from)"),
               ("item.%s.%s.tooltip.behaviour1" % (M, pack["id"]), ", ".join(parts) + ". Made in a Kitting Bench; it cannot be unpacked.")]
    for keg in forms.keg_ids():
        kv.append(("block.%s.%s" % (M, keg["id"]), keg["name"]))
    kv += [("%s.bitsbobs.plated" % M, "Plated: resists corrosion"),
           ("%s.bitsbobs.armour.done" % M, "Armoured: this block no longer corrodes"),
           ("%s.bitsbobs.armour.already" % M, "This block is already armoured"),
           ("%s.bitsbobs.hopper.contents" % M, "%s items inside"),
           ("%s.bitsbobs.refill.done" % M, "Fasteners topped up: %s blocks of credit"),
           ("%s.bitsbobs.refill.none" % M, "Nothing to add (credit %s of 64)"),
           ("%s.recipe.bits_catalog" % M, "Bits & Bobs Catalog"),
           ("%s.bitsbobs.catalog.per_run" % M, "%s per run"),
           ("%s.bitsbobs.catalog.ratio" % M, "%sx the metal of a hand route (the part cost by hand is about %s nuggets)"),
           ("%s.bitsbobs.catalog.soft" % M, "Soft part: no metal, no hand route"),
           ("%s.bitsbobs.catalog.made_in" % M, "Made in a %s, %s s a run at 16 RPM"),
           ("%s.bitsbobs.catalog.stock_ingot" % M, "Stock: one ingot"),
           ("%s.bitsbobs.catalog.stock_plate" % M, "Stock: one sheet"),
           ("%s.bitsbobs.catalog.stock_item" % M, "Stock: one item")]
    for key, label in (("hopper", "parts_hopper"), ("cabinet", "parts_cabinet")):
        t = STORAGE_TEXT[key]
        kv += [("block.%s.%s" % (M, label), "Parts " + key.capitalize()),
               ("block.%s.%s.tooltip.summary" % (M, label), t["summary"]),
               ("block.%s.%s.tooltip.condition1" % (M, label), t["cond1"]),
               ("block.%s.%s.tooltip.behaviour1" % (M, label), t["beh1"]),
               ("block.%s.%s.tooltip.condition2" % (M, label), t["cond2"]),
               ("block.%s.%s.tooltip.behaviour2" % (M, label), t["beh2"]),
               ("%s.info.bitsbobs.%s" % (M, label), t["info"])]
    for aid, (title, desc) in ADV3.items():
        kv += [("advancements.%s.fabrication.%s.title" % (M, aid), title),
               ("advancements.%s.fabrication.%s.description" % (M, aid), desc)]
    kv += [("%s.bitsbobs.made_in" % M, "Made in a %s"),
           ("%s.bitsbobs.jei_time" % M, "%s s per run at 16 RPM, %s s at 32")]
    cmd = [sys.executable, str(ROOT / "tools/lang_add.py")] + ["%s=%s" % (k, v) for k, v in kv]
    out = subprocess.run(cmd, capture_output=True, text=True)
    print(out.stdout.strip().splitlines()[-1] if out.stdout.strip() else out.stderr.strip())
    return out.returncode


if __name__ == "__main__":
    sys.exit(main())
