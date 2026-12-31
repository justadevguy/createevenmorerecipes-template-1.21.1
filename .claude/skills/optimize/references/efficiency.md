# Efficiency audit (area E of /optimize)

Read this only when the triage says the area needs work. The common steps (triage, report order, close out) are in `../SKILL.md`.

## Audit

Read at most 2 copies per cluster, by range; `diff <(sed -n A,Bp x) <(sed -n C,Dp y)` against one other copy. Classify:
- **Extract** (shared base class or helper): identical logic differing in a class name, BE type or constant. Homes: an abstract `...Block` superclass taking the type via an abstract getter, a static helper, a generic helper taking a `Supplier`/lambda.
- **Soft-code** (data or generator): copies differ only in a list of ids, textures, numbers, recipes. Prefer for per-metal/per-tier families (casing clients, decor sets).
- **Leave alone**, always (say so in the report so the user can overrule): separate `BlockEntityType`s per Create subclass (the distinct type is the point: share logic through a helper, never merge types); mixin bodies (`mixin/`: no helper classes there, `remap = false`); Ponder scenes written for timing and renderers/Flywheel visuals that only look alike; code in `tools/`-generated files (fix the generator, `guide/generated-files.md`); copies that already diverge on numbers, gates or balance (Thermal, Blazesteel, pre-Bronze): flag, do not merge.

Blast radius for each Extract/Soft-code candidate: `python3 tools/reg_find.py <class>` or `grep -rn "extends <Class>" src/main/java | wc -l`. Clusters of one family overlap (same files, different slices): merge them into one candidate.

## Report table

`| # | Cluster (family, copies x lines) | Verdict | Proposed home | Net lines saved | Risk | Check after |` Risk: `low` (compiles = correct), `medium` (needs `check_boot.py` or a game test), `high` (client rendering or Sable: "NOT verified by eye").

## Apply

**E (refactor).** One cluster family per commit-sized step. Main agent; subagents only for 2+ independent families of 10+ files each (`sonnet`; the brief names the cluster ranges and the target helper). After each step `python3 tools/build_quiet.py`. Registry ids, block/item names, lang keys and recipe JSON stay byte-identical. Update the guide section of every touched system.

Close out: re-run `python3 tools/dup_find.py -n 25 --min-files 2` and quote the "~N duplicated lines" header before and after. Every cluster you validated and left alone (Rec. no, or not picked for a lasting reason) gets added to the "Looked at and left" line of `guide/architecture.md` "Shared bases and kits", with the reason, so the next run skips it.
