#!/usr/bin/env python3
"""Checks that a machine's filter slot is read as a filter, not as an item, standard library only.

Usage (repo root):  python3 tools/check_filter_items.py [--only s] [--changed] [--no-warn]

A Create filter slot (`FilteringBehaviour`) also takes a List, Attribute or Package Filter (or our Logistics Filter): the
stack in the slot is then a MATCHER, and Create's `filtering.test(stack)` / `FilterItemStack.of(filter).test(level, stack)`
answers "does this item pass". A machine that instead compares the slot's stack with `ItemStack.isSameItem(...)` /
`.is(...)` / `getItem() ==` treats the filter as the item to make: put a List Filter on the Assembly Station and it said
"No Sequenced Assembly makes List Filter" instead of using the filter's list.

Errors:
  filter-as-item   in a class that builds a `FilteringBehaviour`, an `isSameItem` / `isSameItemSameComponents` / `.is(` /
                   `getItem() ==` comparison whose arguments are the filter (`filter`, `getFilter()`, `filter()`,
                   `resultFilter(..)`) with no `FilterItemStack` / `instanceof FilterItem` in the 30 lines before it.
                   Test the filter with `filtering.test(stack)` or branch on `instanceof FilterItem` like
                   AssemblyStationBlockEntity.recipe.
Not seen: a filter copied into a differently named variable first, and machines whose filter is not a FilteringBehaviour
(Logistics Node, Smart Pump demand).
"""

import re
import sys

from _check_common import ROOT, cli

NAME = "check_filter_items"
PREFIXES = ("filter-",)

CREATES = re.compile(r"new\s+FilteringBehaviour\s*\(")
COMPARE = re.compile(r"(ItemStack\s*\.\s*isSameItem(?:SameComponents)?|\.is)\s*\(")
FILTER_WORD = re.compile(r"\bfilter\b|\bfilter\s*\(|getFilter\s*\(|resultFilter\s*\(|\bfilteringStack\b", re.IGNORECASE)
GETITEM_EQ = re.compile(r"(?:\bfilter|getFilter\s*\(\s*\)|\bfilter\s*\(\s*\))\s*\.\s*getItem\s*\(\s*\)\s*(?:==|!=)|(?:==|!=)\s*(?:\bfilter|getFilter\s*\(\s*\))\s*\.\s*getItem\s*\(\s*\)")
SAFE = re.compile(r"FilterItemStack|instanceof\s+FilterItem\b")
COMMENT = re.compile(r"//[^\n]*|/\*.*?\*/", re.DOTALL)


def strip_comments(text):
    # Replace by blanks of the same length (keeping newlines) so line numbers stay right.
    return COMMENT.sub(lambda m: re.sub(r"[^\n]", " ", m.group(0)), text)


def args_of(text, open_paren):
    depth = 0
    for i in range(open_paren, len(text)):
        if text[i] == "(":
            depth += 1
        elif text[i] == ")":
            depth -= 1
            if depth == 0:
                return text[open_paren + 1:i]
    return text[open_paren + 1:]


def both_filters(kind, subject):
    """True for a filter-against-filter comparison (a cache check such as `isSameItemSameComponents(lastFilter, filter)`)."""
    parts, depth, cur = [], 0, ""
    for c in subject:
        depth += c in "([{"
        depth -= c in ")]}"
        if c == "," and depth == 0:
            parts.append(cur)
            cur = ""
        else:
            cur += c
    parts.append(cur)
    return len(parts) >= 2 and all("filter" in p.lower() for p in parts[:2])


def run(ctx):
    for path, raw in ctx.java_files().items():
        if not CREATES.search(raw):
            continue
        text = strip_comments(raw)
        hits = []
        for m in COMPARE.finditer(text):
            args = args_of(text, m.end() - 1)
            # `x.is(...)` is a receiver call: its receiver is the text before the dot.
            subject = args
            if m.group(1) == ".is":
                subject = text[max(0, m.start() - 40):m.start()].split("\n")[-1].split("(")[-1] + " " + args
            if FILTER_WORD.search(subject) and "getHoverName" not in subject and not both_filters(m.group(1), subject):
                hits.append(m.start())
        hits += [m.start() for m in GETITEM_EQ.finditer(text)]
        for pos in sorted(set(hits)):
            line = text.count("\n", 0, pos) + 1
            before = "\n".join(text.split("\n")[max(0, line - 31):line])
            if SAFE.search(before):
                continue
            ctx.error("filter-as-item", "line %d compares the filter slot's stack as an item (a List / Attribute / Package Filter "
                      "would be taken as the item to make): use filtering.test(stack) or FilterItemStack.of(filter).test(level, stack)"
                      % line, file=ROOT / path, key=path)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))
