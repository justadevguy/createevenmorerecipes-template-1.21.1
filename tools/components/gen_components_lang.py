#!/usr/bin/env python3
"""Small Items (components), chat 1: every lang key (through tools/lang_add.py; en_us.json is never edited by hand).

Run from the repo root:  python3 tools/components/gen_components_lang.py   (a rerun changes nothing)
Keys: item names, the machines' names / tooltips / JEI info pages, the JEI category titles, the "Made in" tooltip, the
catalog page titles and the advancements. Numbers (batch sizes, times, stress) come from `comp_table.py`, so they cannot drift.
Run `tools/gen_ponder_lang.py` last after lang-writing generators (a Ponder scene comes in chat 5).
"""
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import comp_table as T  # noqa: E402

ROOT = HERE.parent.parent
M = T.MOD


def names(kind):
    return ", ".join(p["name"] + "s" for p in T.PARTS if p["kind"] == kind)


def batches(mid):
    return "; ".join("%d %s%s" % (p["count"], p["name"], "" if p["count"] == 1 else "s") for p in T.parts_of(mid))


MACHINE_TEXT = {
    "component_assembler": dict(
        summary="Assembles the _passive parts_ of electronics (resistors, capacitors, coils, ferrite magnets, fuses, bare circuit boards) and simple _mechanical parts_ (escapements, cams, ratchets, governor weights, clutch plates).",
        cond="When turned from below (_%d SU_ per RPM)" % T.machine("component_assembler")["stress"],
        beh="Feed it wire, clay, carbon black, copper sheets and the like in its _four input slots_. Set the _filter_ on top to pick the part.",
        adv_title="Parts Department", adv_desc="Place a Component Assembler. Every circuit starts with resistors and capacitors",
        info="The Component Assembler is the first machine of the Small Items update. It is a Brass machine (a Precision Mechanism, brass plates and a Mechanical Press) and has four input slots, so a recipe can take up to four different inputs. It makes the passive parts (resistors to circuit-board blanks) and the mechanical ones (escapements, cams, ratchets, governor weights, clutch plates): per run, %s. One input makes several parts, so set the filter on top to pick the part, or the first match by recipe id runs. Turn it from below (%d SU per RPM); the times are on the recipe pages. The parts are machine-only: nothing else makes them, and nothing turns them back into metal. They go into new machines and gadgets, starting with the Precision Assembler." % (
            batches("component_assembler"), T.machine("component_assembler")["stress"])),
    "precision_assembler": dict(
        summary="Assembles the _active parts_ (diodes, transistors, LEDs, piezo elements, relays, circuit boards) and the _drive parts_ (planetary gear sets, servo and stepper motors).",
        cond="When turned from below (_%d SU_ per RPM)" % T.machine("precision_assembler")["stress"],
        beh="Feed it silicon wafers, gold wire and parts from the Component Assembler in its _four input slots_. Set the _filter_ on top to pick the part.",
        adv_title="Fine Assembly", adv_desc="Place a Precision Assembler. Silicon, gold wire and a steady hand",
        info="The Precision Assembler makes the active parts, then the drive parts built from them (planetary gear set, servo and stepper motors): per run, %s. It is a Thermal machine: it needs a Thermal Mechanism to build, along with a Resistor, Capacitor, Inductor Coil, Fuse and Ferrite Magnet from the Component Assembler. The semiconductors are cut from Silicon Wafers; the Relay takes an Inductor Coil and an Iron Spring made elsewhere, and the Circuit Board takes a Bare PCB, 2 Resistors, 2 Capacitors and 2 Transistors. It has four input slots; set the filter on top to pick the part. Turn it from below (%d SU per RPM). The parts are machine-only: nothing else makes them, and nothing turns them back into metal." % (
            batches("precision_assembler"), T.machine("precision_assembler")["stress"])),
}

VS_INFO = ("The Vacuum Sealer makes the fluid and heat parts: per run, %s. It is a Thermal machine: it needs a Thermal Mechanism to build, along with two Relays from the Precision Assembler, brass plates, a Brass Casing and a Mechanical Pump. It seals rubber, brass, mesh and fibre into the valves, membranes, nozzles, impellers and filters that fluid machines need, and winds the Heating Element from Nichrome wire. It has four input slots; set the filter on top to pick the part. Turn it from below (%d SU per RPM). The parts are machine-only: nothing else makes them, and nothing turns them back into metal.")
MACHINE_TEXT["vacuum_sealer"] = dict(
    summary="Seals up the _fluid and heat parts_: check valves, diaphragms, nozzle tips, impellers, filter elements, heating elements and pressure sensors.",
    cond="When turned from below (_%d SU_ per RPM)" % T.machine("vacuum_sealer")["stress"],
    beh="Feed it brass sheets, rubber, mesh and the like in its _four input slots_. Set the _filter_ on top to pick the part.",
    adv_title="Airtight", adv_desc="Place a Vacuum Sealer. A good seal is half of any fluid machine",
    info=VS_INFO % (batches("vacuum_sealer"), T.machine("vacuum_sealer")["stress"]))

PB_INFO = ("The Photonics Bench is the Titanium machine of the Small Items update: it needs titanium plates, a Thermal Mechanism, a Microchip, a Logic Chip, a Brass Casing and an Optic Lens to build. It makes the optical parts (mirrors, photodiodes, laser diodes, beam splitters, fibre optic strands) and the precision-grade parts (a laser-trimmed Precision Resistor, Precision Capacitor and Precision Inductor, and the Precision Servo): per run, %s. The optical parts take Silicon Wafers, glass and gold wire, plus Optic Lenses from the Optics Bench and Prisms from the quartz line; the precision grades refine the industrial grades the Precision Assembler makes. It has four input slots; set the filter on top to pick the part. Turn it from below (%d SU per RPM). The parts are machine-only: nothing else makes them, and nothing turns them back into metal.")
MACHINE_TEXT["photonics_bench"] = dict(
    summary="Builds the _optical parts_ (mirrors, photodiodes, laser diodes, beam splitters, fibre optic strands) and trims the _precision-grade_ resistors, capacitors, inductors and servos.",
    cond="When turned from below (_%d SU_ per RPM)" % T.machine("photonics_bench")["stress"],
    beh="Feed it glass, silicon wafers, gold wire and industrial-grade parts in its _four input slots_. Set the _filter_ on top to pick the part.",
    adv_title="Light Work", adv_desc="Place a Photonics Bench. Glass, silicon and a steady beam",
    info=PB_INFO % (batches("photonics_bench"), T.machine("photonics_bench")["stress"]))

ADV = {
    "root": ("Small Parts, Big Machines", "Obtain a component or a component machine"),
    "passive_set": ("Passive Income", "Obtain every passive part: resistor, capacitor, inductor coil, ferrite magnet, fuse and bare PCB"),
    "servo_motor": ("Servo Drive", "Obtain a Servo Motor: a circuit board, a gearbox, coils and magnets in one small motor"),
    "fluid_set": ("Fluid Handling", "Obtain every fluid and heat part: check valve, diaphragm, nozzle tip, impeller, filter element, heating element and pressure sensor"),
    "optical_set": ("Let There Be Light", "Obtain every optical part: mirror, photodiode, laser diode, beam splitter and fibre optic strand"),
    "sensor_suite": ("Sense of Direction", "Obtain every sensor: hall sensor, radio antenna, accelerometer, thermopile, crystal resonator and gyroscope"),
    "precision_servo": ("Exactly Where It Points", "Obtain a Precision Servo: a servo with a gyroscope and a logic chip"),
    "multimeter": ("Reading Between the Lines", "Obtain a Multimeter: a circuit board that tells you what a block is doing"),
    "one_way_valve": ("No Backflow", "Obtain a One-Way Valve: a check valve and a diaphragm in a pipe-end block"),
    "governor_kit": ("Under Control", "Obtain a Servo Kit and a Governor Kit: tune a machine's minimum and maximum speed"),
    "circuit_board": ("Populated", "Obtain a Circuit Board: a bare PCB with resistors, capacitors and transistors on it"),
}


def main():
    kv = []
    for part in T.PARTS:
        kv.append(("item.%s.%s" % (M, part["id"]), part["name"]))
        kv.append(("item.%s.%s.tooltip.summary" % (M, part["id"]), part["blurb"]))
    for machine in T.MACHINES:
        mid, t = machine["id"], MACHINE_TEXT[machine["id"]]
        kv += [("block.%s.%s" % (M, mid), machine["name"]),
               ("block.%s.%s.tooltip.summary" % (M, mid), t["summary"]),
               ("block.%s.%s.tooltip.condition1" % (M, mid), t["cond"]),
               ("block.%s.%s.tooltip.behaviour1" % (M, mid), t["beh"]),
               ("%s.recipe.%s" % (M, machine["type"]), machine["name"]),
               ("%s.info.components.%s" % (M, mid), t["info"]),
               ("advancements.%s.components.%s.title" % (M, mid), t["adv_title"]),
               ("advancements.%s.components.%s.description" % (M, mid), t["adv_desc"])]
    for aid, (title, desc) in ADV.items():
        kv += [("advancements.%s.components.%s.title" % (M, aid), title),
               ("advancements.%s.components.%s.description" % (M, aid), desc)]
    kv += [("%s.components.made_in" % M, "Made in a %s"),
           ("%s.recipe.component_catalog" % M, "Component Catalog"),
           ("%s.components.catalog.passive" % M, "Passive parts"),
           ("%s.components.catalog.active" % M, "Active parts"),
           ("%s.components.catalog.mechanical" % M, "Mechanical parts"),
           ("%s.components.catalog.drive" % M, "Drive parts"),
           ("%s.components.catalog.fluid" % M, "Fluid and heat parts"),
           ("%s.components.catalog.optical" % M, "Optical parts"),
           ("%s.components.catalog.sensor" % M, "Sensors"),
           ("%s.components.catalog.industrial" % M, "Industrial grade"),
           ("%s.components.catalog.precision" % M, "Precision grade")]
    cmd = [sys.executable, str(ROOT / "tools/lang_add.py")] + ["%s=%s" % (k, v) for k, v in kv]
    out = subprocess.run(cmd, capture_output=True, text=True)
    print(out.stdout.strip().splitlines()[-1] if out.stdout.strip() else out.stderr.strip())
    return out.returncode


if __name__ == "__main__":
    sys.exit(main())
