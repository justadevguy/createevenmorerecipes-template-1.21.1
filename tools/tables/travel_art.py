"""The look of a travel_table.py or travel gear entry: a copy of an existing sibling's blockstate, models and textures in
another colour, plus every tag the sibling is in. Used by gen_travel.py and gen_gear.py."""

import json

from PIL import Image

from tables_common import g

OURS = g.MOD + ":"


def _ramp(rgb):
    return [(0.0, g.shade(rgb, 0.3)), (0.5, rgb), (1.0, g.shade(rgb, 1.5))]


def _paint(owned, source, target, rgb):
    image = Image.open(source).convert("RGBA")
    g.save_png(target, g.recolour(image, _ramp(rgb)) if image.getbbox() else image)  # an empty armour layer stays empty
    owned.file(target)


class _Clone:
    def __init__(self, owned, base, uid, rgb):
        self.owned, self.base, self.uid, self.rgb = owned, base, uid, rgb
        self.models, self.textures = {}, {}

    def renamed(self, path):
        folder, _, name = path.rpartition("/")
        name = name.replace(self.base, self.uid) if self.base in name else "%s_%s" % (self.uid, name)
        return "%s/%s" % (folder, name) if folder else name

    def texture(self, ref):
        if not ref.startswith(OURS):
            return ref
        path = ref[len(OURS):]
        if path not in self.textures:
            self.textures[path] = self.renamed(path)
            source = g.ASSETS / ("textures/%s.png" % path)
            target = g.ASSETS / ("textures/%s.png" % self.textures[path])
            _paint(self.owned, source, target, self.rgb)
            meta = source.with_name(source.name + ".mcmeta")
            if meta.exists():
                copy = target.with_name(target.name + ".mcmeta")
                copy.write_bytes(meta.read_bytes())
                self.owned.file(copy)
        return OURS + self.textures[path]

    def model(self, ref):
        if not ref.startswith(OURS):
            return ref
        path = ref[len(OURS):]
        if path not in self.models:
            self.models[path] = self.renamed(path)
            data = json.loads((g.ASSETS / ("models/%s.json" % path)).read_text(encoding="utf-8"))
            self.write(data, g.ASSETS / ("models/%s.json" % self.models[path]))
        return OURS + self.models[path]

    def walk(self, node, key=None):
        if isinstance(node, dict):
            if key == "textures":
                return {k: v if v.startswith("#") else self.texture(v) for k, v in node.items()}
            return {k: self.walk(v, k) for k, v in node.items()}
        if isinstance(node, list):
            return [self.walk(v) for v in node]
        return self.model(node) if key in ("model", "parent") else node

    def write(self, data, target):
        g.write_json(target, self.walk(data))
        self.owned.file(target)


def clone(owned, base, uid, rgb, block):
    """Blockstate (blocks only), models and textures of `base` for `uid`, and `uid` added to the tags of `base`."""
    art = _Clone(owned, base, uid, rgb)
    if block:
        source = g.ASSETS / ("blockstates/%s.json" % base)
        art.write(json.loads(source.read_text(encoding="utf-8")), g.ASSETS / ("blockstates/%s.json" % uid))
        g.loot(uid)
        owned.file(g.DATA / ("loot_table/blocks/%s.json" % uid))
    item = json.loads((g.ASSETS / ("models/item/%s.json" % base)).read_text(encoding="utf-8"))
    art.write(item, g.ASSETS / ("models/item/%s.json" % uid))
    copy_tags(owned, base, uid, ("item", "block") if block else ("item",))
    return art


def sheet(owned, folder, base, uid, rgb, suffix=""):
    """A texture no model names (a glider in flight, armour layers): textures/<folder>/<base><suffix>.png."""
    source = g.ASSETS / ("textures/%s/%s%s.png" % (folder, base, suffix))
    _paint(owned, source, g.ASSETS / ("textures/%s/%s%s.png" % (folder, uid, suffix)), rgb)


def copy_tags(owned, base, uid, kinds):
    for namespace in sorted(p for p in g.RES_DATA.iterdir() if p.is_dir()):
        for kind in kinds:
            root = namespace / "tags" / kind
            for path in sorted(root.rglob("*.json")):
                if OURS + base not in json.loads(path.read_text(encoding="utf-8")).get("values", []):
                    continue
                tag = "%s:%s/%s" % (namespace.name, kind, path.relative_to(root).with_suffix("").as_posix())
                g.tag(tag, [uid])
                owned.tag(tag, OURS + uid)
