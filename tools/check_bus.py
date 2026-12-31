#!/usr/bin/env python3
"""Checks that every DeferredRegister is attached to the mod event bus, and that the code which attaches it runs.

Usage (repo root, standard library only):  python3 tools/check_bus.py [--only s] [--changed] [--no-warn]

A DeferredRegister that never gets `register(modEventBus)` registers nothing: its entries stay unbound, and the
first `.get()` (a client renderer in RegisterRenderers, a creative tab, a recipe) throws "Trying to access
unbound value". A dedicated server boot (check_boot) can miss it when only client code reads the value.

Errors:
  bus-unattached  a `DeferredRegister` field with no `FIELD.register(<bus>)` call in its own class (or as
                  `Class.FIELD.register(<bus>)` anywhere), i.e. nothing it holds is ever registered
  bus-uncalled    a method that takes an `IEventBus` (the usual `static void register(IEventBus modEventBus)` of a
                  holder) that no code calls: the registers it attaches are never registered. This is the
                  "added the sub-holder, forgot the one-line hook" mistake (e.g. a stage missing from
                  `Homestead.register`)
  bus-hook-uncalled  a `static` hook method (`init`, `commonSetup`, `registerCapabilities`, `tabItems`,
                  `addCategories`, `registerRecipes`, `registerCatalysts`, `registerCategories`, `registerClient`,
                  `clientInit`, `registerRenderers`, `registerParticles`) that nothing calls: the stage's JEI
                  categories, setup, capabilities or tab items silently never happen. This is what a merge of two
                  update branches drops (4a25b8858, 770750a30, ea7fd6b4b: one-line hooks lost from FluidExpansion*).
                  A call counts through `Class.m(`, `Class::m`, an unqualified call in the same file, or a nested
                  class of the same file (`Block.BE.registerCapabilities(`)

An instance method (a shared kit such as FanProcessingKit) counts as called when a variable of its class calls it.
Not seen: a hook called only by reflection, or only through a same-named method of an unrelated class.

Deliberate exceptions: tools/check_allow.json (key `Class.field` for bus-unattached, `Class.method` for
bus-uncalled and bus-hook-uncalled).
"""

import re
import sys
from pathlib import Path

from _check_common import cli

NAME = "check_bus"
PREFIXES = ("bus-",)

# `[static final] DeferredRegister[.Sub][<...>] NAME =`   (generics may nest: DeferredRegister<EntityType<?>>)
FIELD_RE = re.compile(r"\bDeferredRegister(?:\.\w+)?\s*(?:<[^=;]*>)?\s+(\w+)\s*=")
HOOK_NAMES = ("init", "commonSetup", "registerCapabilities", "tabItems", "addCategories", "registerRecipes",
              "registerCatalysts", "registerCategories", "registerClient", "clientInit", "registerRenderers",
              "registerParticles")
HOOK_RE = re.compile(r"\bstatic\s+(?:<[^>]*>\s+)?[\w<>\[\]?,.]+\s+(%s)\s*\([^)]*\)\s*(?:throws [\w., ]+)?\{" % "|".join(HOOK_NAMES))
TYPE_RE = re.compile(r"\b(?:class|interface|enum|record)\s+(\w+)")
HEAD_RE = re.compile(r"[\w<>\[\]?,.]+\s+(\w+)\s*$")  # `<return type> name` just before the "("
BODY_RE = re.compile(r"\s*(?:throws [\w., ]+)?\{")  # a declaration's `) {` (a call has `);`)


def strip_comments(text):
    """Remove // and /* */ comments (a commented-out hook must not count as a call). Strings are kept."""
    text = re.sub(r"/\*.*?\*/", lambda m: "\n" * m.group(0).count("\n"), text, flags=re.S)
    return re.sub(r"(?m)(?<![:\"'])//.*$", "", text)


def bus_methods(text):
    """Names of the methods declared in `text` with an IEventBus parameter (found from each IEventBus mention, so the
    scan stays linear: no regex runs over the whole file)."""
    names = []
    for m in re.finditer(r"\bIEventBus\b", text):
        line_start = text.rfind("\n", 0, m.start()) + 1
        if text.startswith("import", line_start):
            continue
        open_paren = text.rfind("(", 0, m.start())
        close_paren = text.find(")", m.end())
        if open_paren < 0 or close_paren < 0 or ")" in text[open_paren:m.start()]:
            continue
        head = HEAD_RE.search(text[max(0, open_paren - 120):open_paren])
        if head and BODY_RE.match(text, close_paren + 1) and head.group(1) not in names:
            names.append(head.group(1))
    return names


def class_name(path):
    return Path(path).stem


def run(ctx):
    files = {p: strip_comments(t) for p, t in ctx.java_files().items()}
    all_text = "\n".join(files.values())
    # One pass over the whole source for every `A.b(` call, `A.b.register(` call and `A::b` reference (a regex per
    # field / method over 11 MB of source takes minutes).
    calls = {(m.group(1), m.group(2)) for m in re.finditer(r"(?<!\w)(\w+)\s*\.\s*(\w+)\s*\(", all_text)}
    refs = {(m.group(1), m.group(2)) for m in re.finditer(r"(?<!\w)(\w+)\s*::\s*(\w+)", all_text)}
    qualified_register = {(m.group(1), m.group(2)) for m in re.finditer(r"(?<!\w)(\w+)\s*\.\s*(\w+)\s*\.\s*register\s*\(\s*(?!\")[A-Za-z_]", all_text)}

    # 1. every DeferredRegister field is attached to a bus
    for path, text in files.items():
        cls = class_name(path)
        for m in FIELD_RE.finditer(text):
            field = m.group(1)
            own = re.search(r"\b%s\s*\.\s*register\s*\(\s*(?!\")[A-Za-z_]" % re.escape(field), text)
            outside = (cls, field) in qualified_register
            if not own and not outside:
                ctx.error("bus-unattached",
                          "%s.%s is a DeferredRegister that is never registered on the mod event bus (its entries stay unbound: "
                          "add `%s.register(modEventBus)` to the holder's register(IEventBus) and call that from the mod constructor)"
                          % (cls, field, field), file=path, key="%s.%s" % (cls, field))

    # 2. every method that takes an IEventBus is called from somewhere
    for path, text in files.items():
        cls = class_name(path)
        for name in bus_methods(text):
            if name == cls:
                continue  # a constructor (the @Mod entry point receives the bus from FML)
            called_outside = (cls, name) in calls
            if not called_outside:
                # an instance method (a shared "kit" object): called through a variable declared with this class's type
                inst = {m.group(1) for m in re.finditer(r"\b%s(?:<[^;=]*>)?\s+(\w+)\s*=" % re.escape(cls), all_text)}
                called_outside = any((v, name) in calls for v in inst)
            declared_here = len(re.findall(r"(?<![\w.])%s\s*\(" % re.escape(name), text))
            called_inside = declared_here > 1  # the declaration is the first hit
            # a method reference (`Class::name`) counts as a call
            by_reference = (cls, name) in refs or ("this", name) in refs
            if not (called_outside or called_inside or by_reference):
                ctx.error("bus-uncalled",
                          "%s.%s(IEventBus) is never called, so the registers it attaches are never registered "
                          "(add the one-line hook in the parent holder or the mod constructor)" % (cls, name),
                          file=path, key="%s.%s" % (cls, name))

    # 3. every static hook method (init, commonSetup, tabItems, addCategories, ...) is called from somewhere
    for path, text in files.items():
        cls = class_name(path)
        if "/mixin/" in str(path).replace("\\", "/"):
            continue
        bus = set(bus_methods(text))
        holders = {cls} | set(TYPE_RE.findall(text))  # the file's own class and its nested classes
        for m in HOOK_RE.finditer(text):
            name = m.group(1)
            if name in bus:
                continue  # bus-uncalled owns these
            called_outside = any((h, name) in calls or (h, name) in refs for h in holders)
            called_inside = len(re.findall(r"(?<![\w.])%s\s*\(" % name, text)) > 1 or ("this", name) in refs
            if not (called_outside or called_inside):
                ctx.error("bus-hook-uncalled",
                          "%s.%s(...) is never called: its registrations (JEI categories, setup, capabilities, tab items) "
                          "never happen (add the one-line hook in the parent holder, or delete the method)" % (cls, name),
                          file=path, key="%s.%s" % (cls, name))


if __name__ == "__main__":
    sys.exit(cli(NAME, run))
