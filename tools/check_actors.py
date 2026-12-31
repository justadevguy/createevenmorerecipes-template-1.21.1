#!/usr/bin/env python3
"""Checks the contraption actors (blocks with a MovementBehaviour) and Super Glue lookups, standard library only.

Usage (repo root):  python3 tools/check_actors.py [--only s] [--changed] [--no-warn]

Written after reviews of the Fastener Deployer and the older sprayers found bugs that all had a mechanical signature.
An "actor" is a block registered with `MovementBehaviour.REGISTRY.register(<holder>.get(), new <Behaviour>(...))` whose block class
(found from the holder's `DeferredBlock<T>` / `Machine<T, ...>` field) has a facing (`FACING`, a directional superclass). Create's
own behaviours (a behaviour class not in this repo, e.g. `DeployerMovementBehaviour`) and Create's attached-actor classes are
exempt: Create already handles them.

Errors:
  actor-unsupportive  an actor whose behaviour works on the block in front of its face (it reads FACING or sets a
                      `getActiveAreaOffset`) but that no `BlockMovementChecks.registerNotSupportiveCheck` names. Create's contraption
                      assembly (`Contraption.moveBlock`) pulls the block in front of the working face into the contraption when a
                      piston pushes toward it, so the actor never meets it. Register a check like `SteelActors` does for its drill
                      and saw. Actors that only work on AIR (the Foam Sprayer) are a deliberate exception: allow them with the reason.
  actor-placement     inside `getStateForPlacement`, `getNearestLookingDirection()` without `.getOpposite()` (and without
                      `getClickedFace()`): the working face points INTO the clicked block, the opposite of Create's actors. Deliberate
                      for actors that act on what you click (a Painter placed against a wall): allow them with the reason.
  actor-rotation      a behaviour that combines the block's FACING with `context.position` but never `context.rotation` /
                      `ActorFacing`: after the contraption turns (a train at a corner, a bearing) it works on the wrong side.
  actor-no-rotate     an actor block with a facing that has no `rotate(` override (and no Create/directional superclass that has one):
                      the facing stays put when a bearing disassembles at 90 degrees or a schematic is rotated.
  glue-lookup-range   `getEntitiesOfClass(SuperGlueEntity.class, ...)` with a box not inflated by at least 16: an entity is
                      found through the chunk section of its position, so a big glue box whose centre is further away is missed
                      (`SuperGlueEntity.isGlued` inflates by 16 for this reason; prefer calling it).
Warnings:
  actor-state         a repo behaviour that writes `context.data` for an actor block with no block entity: that data is gone when
                      the contraption disassembles (Create's Deployer keeps its inventory in the block entity data).
  actor-unparsed      a registration whose holder or block class this script cannot resolve (a loop, a tier table): not checked.
"""

import re
import sys

from _check_common import cli

NAME = "check_actors"
PREFIXES = ("actor-", "glue-")

# the first argument of REGISTER up to its top-level comma, then the behaviour's class name
REGISTER = re.compile(r"MovementBehaviour\.REGISTRY\.register\(\s*([^;]*?)\s*,\s*(?:new\s+(\w+)\s*\(|(\w+))")
HOLDER_FIELD = re.compile(r"(?:DeferredBlock|Machine|DeferredHolder)<\s*(\w+)[^>]*>+\s+(\w+)\s*(?:=|;)")
FACING_CLASS = re.compile(r"\bFACING\b|extends\s+(?:\w*Directional\w*)\b|DirectionalBlock")
# Create's own attached-actor classes: its `isNotSupported` fallback already covers every subclass; its Deployer is left
# uncovered by Create itself, so subclasses of it follow Create.
CREATE_ACTOR = re.compile(r"extends\s+(?:AttachedActorBlock|PloughBlock|HarvesterBlock|DeployerBlock)\b")
# superclasses that bring their own rotate/mirror (Create's kinetic blocks, horizontal / pillar ones)
HAS_ROTATE_SUPER = re.compile(r"extends\s+(?:\w*Kinetic\w*|\w*Horizontal\w*|\w*Pillar\w*|ProcessingMachineBlock|\w*Rotated\w*)\b")
ENTITY_BLOCK = re.compile(r"\bIBE<|EntityBlock|getBlockEntityType|newBlockEntity")


def by_class(files):
    """{simple class name: (path, text)}."""
    return {path.rsplit("/", 1)[-1][:-5]: (path, text) for path, text in files.items()}


def method_body(text, name):
    """The text of the first method called `name` (brace matched), or ''."""
    m = re.search(r"\b%s\s*\(" % re.escape(name), text)
    if not m:
        return ""
    start = text.find("{", m.end())
    if start < 0:
        return ""
    depth = 0
    for i in range(start, len(text)):
        if text[i] == "{":
            depth += 1
        elif text[i] == "}":
            depth -= 1
            if depth == 0:
                return text[start:i + 1]
    return text[start:]


def holder_of(expr):
    """The holder field named by a registration's first argument (`X.get()`, `Cls.X.get()`, `X.block().get()`), as (class, name)."""
    expr = expr.strip()
    m = re.fullmatch(r"(?:(\w+)\.)?([A-Z][A-Z0-9_]*)(?:\.block\(\))?(?:\.get\(\))?", expr)
    return (m.group(1), m.group(2)) if m else None


def run(ctx):
    files = ctx.java_files()
    classes = by_class(files)
    java = "\n".join(files.values())
    not_supportive = "\n".join(
        text[m.start():m.start() + 800] for text in files.values() for m in re.finditer(r"registerNotSupportiveCheck", text))
    per_file = {p: {m.group(2): m.group(1) for m in HOLDER_FIELD.finditer(t)} for p, t in files.items()}
    global_types = {}
    for fields in per_file.values():
        for name, cls in fields.items():
            global_types.setdefault(name, set()).add(cls)

    seen = set()
    for path, text in files.items():
        for m in REGISTER.finditer(text):
            parsed = holder_of(m.group(1))
            if not parsed:
                if m.group(1) and "Fabrication" not in path:
                    ctx.warn("actor-unparsed", "registration `%s` is not a plain holder: not checked" % m.group(1)[:60],
                             file=path, key="%s:%s" % (path, m.group(1)[:40]))
                continue
            owner, holder = parsed
            fields = per_file.get(classes[owner][0], {}) if owner and owner in classes else {}
            block_class = fields.get(holder) or per_file[path].get(holder)
            if not block_class:
                candidates = global_types.get(holder, set())
                block_class = next(iter(candidates)) if len(candidates) == 1 else None
            if not block_class or block_class not in classes:
                ctx.warn("actor-unparsed", "%s: block class not found: not checked" % holder, file=path, key="%s:%s" % (path, holder))
                continue
            if (block_class, holder) in seen:
                continue
            seen.add((block_class, holder))
            block_path, block_text = classes[block_class]
            if not FACING_CLASS.search(block_text) or CREATE_ACTOR.search(block_text):
                continue
            behaviour = m.group(2) or m.group(3)
            if behaviour not in classes:       # one of Create's own behaviours: Create already handles its own actors
                continue
            bpath, btext = classes[behaviour]
            key = "%s.%s" % (block_class, holder)
            uses_facing = bool(re.search(r"\bFACING\b", btext)) or "getActiveAreaOffset" in btext
            if uses_facing and not re.search(r"\b%s\b" % re.escape(holder), not_supportive):
                ctx.error("actor-unsupportive",
                          "%s (%s) works on the block in front of its face but no registerNotSupportiveCheck names it: a piston "
                          "pushing along the face drags that block into the contraption" % (holder, block_class),
                          file=block_path, key=key)
            body = method_body(block_text, "getStateForPlacement")
            sneak = re.search(r"isShiftKeyDown\(\)\s*\?\s*([^:;]+?)\s*:\s*([^;]+);", body)
            default_branch = sneak.group(2) if sneak else body     # the non-sneaking placement is what a player gets
            if re.search(r"getNearestLookingDirection\(\)(?!\.getOpposite)", default_branch) and "getClickedFace" not in body:
                ctx.error("actor-placement",
                          "%s places its working face along the looking direction (INTO the clicked block): use "
                          "getNearestLookingDirection().getOpposite() or getClickedFace()" % block_class,
                          file=block_path, key="%s.placement" % block_class)
            if re.search(r"\bFACING\b", btext) and "context.position" in btext \
                    and "context.rotation" not in btext and "ActorFacing" not in btext:
                ctx.error("actor-rotation",
                          "%s reads the block's FACING next to context.position without context.rotation: it works on the wrong "
                          "side once the contraption has turned (use util.ActorFacing.world)" % behaviour,
                          file=bpath, key="%s.rotation" % behaviour)
            if "rotate(" not in block_text and not HAS_ROTATE_SUPER.search(block_text):
                ctx.error("actor-no-rotate",
                          "%s has a facing but no rotate/mirror override: it stays put when a bearing disassembles at 90 degrees "
                          "or a schematic is rotated" % block_class, file=block_path, key="%s.rotate" % block_class)
            if re.search(r"data\.put(?:Int|Long|Boolean|String|Double|Float)\(", btext) and "context.data" in btext \
                    and not ENTITY_BLOCK.search(block_text):
                ctx.warn("actor-state",
                         "%s keeps state in context.data, which is lost when the contraption disassembles (%s has no "
                         "block entity)" % (behaviour, block_class), file=bpath, key="%s.state" % behaviour)

    for path, text in files.items():
        for m in re.finditer(r"getEntitiesOfClass\(\s*SuperGlueEntity\.class\s*,([^;]*);", text):
            args = m.group(1)
            inflate = re.search(r"inflate\(\s*([0-9.]+)", args)
            if not inflate or float(inflate.group(1)) < 16:
                line = text.count("\n", 0, m.start()) + 1
                ctx.error("glue-lookup-range",
                          "getEntitiesOfClass(SuperGlueEntity...) with a search box inflated by less than 16 misses big glue "
                          "boxes: call SuperGlueEntity.isGlued or inflate(16)", file=path, key="%s:%d" % (path, line))


if __name__ == "__main__":
    sys.exit(cli(NAME, run))
