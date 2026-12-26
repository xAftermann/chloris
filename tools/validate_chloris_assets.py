# Chloris
# woldan wno91x xafterman xaeonn
# Copyright 2026. All rights reserved.
"""Looks for anything the mod registers but does not bring along: textures, models, block states, drops, tags, recipes, names.

In: the tables and registry classes in common/src/main/java, the files in common/src/main/resources.
Out: one line per problem and exit code 1, or a short count.
INVARIANT: reads what is registered from the Java code and never from the generator, so a mistake of the generator is found.
INVARIANT: only the standard library, and nothing is written into the project.

    python tools/validate_chloris_assets.py             checks the resources
    python tools/validate_chloris_assets.py --selftest  breaks a copy in many ways and expects a complaint for each
"""
import itertools
import json
import re
import shutil
import struct
import sys
import tempfile
import zlib
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
JAVA = ROOT / "common" / "src" / "main" / "java" / "woldan" / "chloris"
RESOURCES = ROOT / "common" / "src" / "main" / "resources"
COMPAT = ROOT / "compat" / "neptune_shader" / "chloris_block.properties"
LANGUAGES = ("en_us", "tr_tr")
SIDES = {"north", "south", "west", "east", "up", "down"}
# Parents of the game and the textures they ask for
PARENTS = {"minecraft:block/block": set(), "minecraft:block/cross": {"cross"}, "minecraft:block/crop": {"crop"}, "minecraft:block/flower_pot_cross": {"plant"},
           "minecraft:item/generated": {"layer0"}, "minecraft:item/handheld": {"layer0"}}
# Tags the design names, each must hold something of ours
WANTED_TAGS = ("minecraft/tags/block/flowers", "minecraft/tags/block/small_flowers", "minecraft/tags/block/tall_flowers",
               "minecraft/tags/block/bee_growables", "minecraft/tags/block/crops", "minecraft/tags/block/flower_pots",
               "minecraft/tags/item/flowers", "c/tags/item/foods/berry", "c/tags/item/foods/fruit", "c/tags/item/foods/vegetable",
               "c/tags/item/foods/soup", "c/tags/item/drinks")


GARDEN = "data/chloris/advancement/garden/"
# Triggers that read the same in every version Chloris is made for
TRIGGERS = {"minecraft:" + name for name in ("tick", "impossible", "inventory_changed", "consume_item", "placed_block", "effects_changed")}

# Blocks that are no plants, the shader treats them like any other block
HOUSE = {"insect_jar", "sofra", "stone_oven", "samovar", "cezve"}


class Registered:
    """Names of everything the Java code registers."""

    def __init__(self):
        def source(path):
            return (JAVA / path).read_text(encoding="utf-8")

        def lines(name, rest=""):
            found = re.findall(r'^    ([A-Z_0-9]+)\("([a-z_0-9]+)"' + rest, source(f"core/{name}.java"), re.M)
            if len(found) < 5:
                raise ValueError(f"{name}.java cannot be read, only {len(found)} lines")
            return found
        flora = lines("Flora", r", Kind\.([A-Z_]+), Soil\.([A-Z]+)")
        crops = lines("Crop", r', Kind\.[A-Z]+, "([a-z_]+)", "([a-z_]+)"')
        self.plants = [path for _, path, _, _ in flora]
        self.crops = [path for _, path, _, _ in crops]
        self.dishes = [path for _, path in lines("Dish")]
        self.insects = [path for _, path in lines("Insect")]
        self.effects = [path for _, path in lines("Comfort")]
        registry = "".join(path.read_text(encoding="utf-8") for path in sorted((JAVA / "registry").glob("*.java")))
        potted = {path for _, path, kind, soil in flora if soil not in ("WATER", "CEILING", "WALL") and kind not in ("SNAP_BLOOM", "CARPET")}
        self.potted = {"potted_" + path for path in potted}
        plain = set(re.findall(r'ChlorisRegistry\.block\("([a-z_]+)",', registry))
        self.blocks = set(self.plants) | set(self.crops) | self.potted | plain
        self.items = (set(self.plants) | plain | set(self.dishes) | set(self.insects) | {c[2] for c in crops} | {c[3] for c in crops}
                      | set(re.findall(r'(?:ChlorisRegistry\.item|= bottle)\("([a-z_]+)"[,)]', registry)))
        self.sounds = set(re.findall(r'= sound\("([a-z_.]+)"\)', registry))
        entities = source("registry/ChlorisEntities.java")
        self.entities = set(re.findall(r'\badd\("([a-z_]+)",', entities))
        self.keys = set(re.findall(r'translatable\("([\w.]+)"', "".join(p.read_text(encoding="utf-8") for p in JAVA.rglob("*.java"))))
        self.keys |= self.told(source, crops)
        # Advancements the code hands out by itself
        self.given = set(re.findall(r'GardenTab\.done\([^;]*?"([a-z]+)"\)', "".join(p.read_text(encoding="utf-8") for p in JAVA.rglob("*.java"))))
        self.tags = set()
        for path in JAVA.rglob("*.java"):
            for kind, name in re.findall(r'\.tag\(Registries\.([A-Z_]+), "([a-z_/]+)"\)', path.read_text(encoding="utf-8")):
                folder = {"BLOCK": "block", "ITEM": "item", "ENTITY_TYPE": "entity_type", "BIOME": "worldgen/biome"}[kind]
                self.tags.add(f"{folder}/{name}")
        soils = {soil.lower() for _, _, _, soil in flora} - {"water", "ceiling", "wall"}
        self.tags |= {f"block/grows_on/{soil}" for soil in soils | {"paddy"}}
        self.tags |= {f"worldgen/biome/habitat/{h.lower()}" for h in re.findall(r"Habitat\.([A-Z_]+), Group", source("core/WildFlora.java"))}
        self.tags |= {f"item/eating/{name.lower()}" for name in re.findall(r"^    ([A-Z_]+)\([\d., ]+\)", source("core/BiteStyle.java"), re.M)}
        # A texture of an entity is named after its insect or stands as a word in the code that draws it
        words = set(re.findall(r'"([a-z_]+)"', "".join(p.read_text(encoding="utf-8") for f in ("client", "platform/client") for p in (JAVA / f).glob("*.java"))))
        self.entity_textures = set(self.insects) | (words & {"earthworm", "worm_soil", "table"})


    def told(self, source, crops):
        """The keys of the hints and the settings. Those that end in a dot are put together in core/Guide.java."""
        code = "".join(path.read_text(encoding="utf-8") for path in JAVA.rglob("*.java"))
        found = set(re.findall(r'"((?:guide|options)\.chloris\.[a-z.]*[a-z])"', code))
        block = re.search(r"TOLD = Set\.of\((.*?)\);", source("core/Guide.java"), re.S)
        self.told_items = set(re.findall(r'"([a-z_]+)"', block[1]))
        found |= {f"guide.chloris.item.{path}" for path in self.told_items}
        found |= {f"guide.chloris.sow.{kind}" for kind in ("field", "desert", "water")}
        found |= {f"guide.chloris.habitat.{h.lower()}" for h in re.findall(r"Habitat\.([A-Z_]+), Group", source("core/WildFlora.java"))}
        found |= {f"guide.chloris.effect.{c.lower()}" for c in re.findall(r", Comfort\.([A-Z_]+), ", source("core/Dish.java"))}
        for group, name in re.findall(r'\.(?:flag|number|whole)\("(\w+)\.(\w+)"', source("core/ChlorisConfig.java")) \
                + [("worldgen", name) for name in re.findall(r'= weight\("(\w+)"\)', source("core/ChlorisConfig.java"))]:
            found |= {f"options.chloris.{group}", f"options.chloris.{group}.{name}", f"options.chloris.{group}.{name}.tip"}
        return found


def picture(data):
    """Width, height and the alpha of every pixel of a PNG with 8 bit RGBA."""
    if data[:8] != b"\x89PNG\r\n\x1a\n":
        raise ValueError("is no PNG")
    at, packed, head = 8, b"", None
    while at < len(data):
        size, kind = struct.unpack(">I4s", data[at:at + 8])
        body = data[at + 8:at + 8 + size]
        if len(body) != size or zlib.crc32(kind + body) != struct.unpack(">I", data[at + 8 + size:at + 12 + size])[0]:
            raise ValueError("is damaged")
        head = struct.unpack(">IIBBBBB", body) if kind == b"IHDR" else head
        packed += body if kind == b"IDAT" else b""
        at += 12 + size
    if not head or head[2:4] != (8, 6):
        raise ValueError("is not RGBA with 8 bits")
    raw, (wide, high) = zlib.decompress(packed), head[:2]
    line, rows, before = wide * 4, [], bytes(wide * 4)
    if len(raw) != (line + 1) * high:
        raise ValueError("has the wrong length")
    for y in range(high):
        kind, row = raw[y * (line + 1)], bytearray(raw[y * (line + 1) + 1:(y + 1) * (line + 1)])
        for i in range(line):
            a, b, c = row[i - 4] if i > 3 else 0, before[i], before[i - 4] if i > 3 else 0
            if kind == 4:
                p = a + b - c
                a = min((a, b, c), key=lambda v: (abs(p - v), (a, b, c).index(v)))
            row[i] = (row[i] + (0, a, b, (a + b) // 2, a)[kind]) & 255
        rows.append(bytes(row))
        before = row
    return wide, high, rows


class Check:
    def __init__(self, resources, there):
        self.root, self.there, self.problems = resources, there, []
        self.files = {p.relative_to(resources).as_posix(): p for p in resources.rglob("*") if p.is_file()}
        self.json, self.models, self.textures = {}, set(), set()
        for name, path in self.files.items():
            if name.endswith((".json", ".mcmeta")):
                try:
                    self.json[name] = json.loads(path.read_text(encoding="utf-8"), object_pairs_hook=self.once(name))
                except (ValueError, UnicodeDecodeError) as error:
                    self.bad(name, f"cannot be read: {error}")
                    self.json[name] = {}

    def bad(self, where, what):
        self.problems.append(f"{where}: {what}")

    def once(self, name):
        def pairs(found):
            keys = [key for key, _ in found]
            for key in {key for key in keys if keys.count(key) > 1}:
                self.bad(name, f"has {key} twice")
            return dict(found)
        return pairs

    def need(self, name, why):
        """The JSON file with this name, with a complaint when it is missing."""
        if name not in self.files:
            self.bad(why, f"has no {name}")
            return None
        return self.json.get(name)

    def ours(self, what, name, where):
        """Complains about an id of Chloris nobody registers."""
        if isinstance(name, str) and name.startswith("chloris:") and name[8:] not in what:
            self.bad(where, f"names {name}, which does not exist")
        elif isinstance(name, str) and not re.fullmatch(r"[a-z0-9_.-]+:[a-z0-9_./-]+", name):
            self.bad(where, f"has a strange name {name!r}")

    # ------------------------------------------------------------ pictures and models

    def texture(self, name, where):
        if not name.startswith("chloris:"):
            return self.bad(where, f"uses the texture {name}, which is not ours")
        path = f"assets/chloris/textures/{name[8:]}.png"
        self.textures.add(path)
        if path not in self.files:
            self.bad(where, f"uses the missing texture {name}")

    def pictures(self):
        for name, path in self.files.items():
            if name.endswith(".mcmeta") and name[:-7] not in self.files:
                self.bad(name, "belongs to no picture")
            if not name.endswith(".png"):
                continue
            try:
                wide, high, rows = picture(path.read_bytes())
            except (ValueError, zlib.error, struct.error, IndexError) as error:
                self.bad(name, str(error))
                continue
            wanted = 18 if "/mob_effect/" in name else 16
            if name.endswith("/icon.png"):
                if wide != high or wide < 64:
                    self.bad(name, f"is {wide} by {high}")
            elif "/block/" in name and wide in (32, 64) and high == wide:
                pass  # Finer pictures that go around a round thing or lie on a tray
            elif "/entity/" not in name and (wide != wanted or high % wanted):
                self.bad(name, f"is {wide} by {high}")
            frames = high // wide if "/entity/" not in name else 1
            animated = name + ".mcmeta" in self.files
            if frames > 1 and not animated:
                self.bad(name, "has frames but no mcmeta")
            if animated:
                animation = self.json.get(name + ".mcmeta", {}).get("animation", {})
                if frames < 2 or not isinstance(animation.get("frametime"), int) or animation["frametime"] < 1:
                    self.bad(name, "does not move, its mcmeta is wrong")
            for frame in range(max(1, frames)):
                part = rows[frame * wide:(frame + 1) * wide] if frames > 1 else rows
                seen = [row[i:i + 4] for row in part for i in range(0, len(row), 4) if row[i + 3]]
                if len(seen) < 4 or len(set(seen)) < 2 and len(seen) < 16:
                    self.bad(name, f"is empty in frame {frame}")

    def model(self, name, where):
        """Walks up the parents and checks that every face has a picture."""
        textures, elements, chain = {}, None, []
        while name.startswith("chloris:"):
            if name in chain:
                return self.bad(where, f"goes round in circles at {name}")
            chain.append(name)
            path = f"assets/chloris/models/{name[8:]}.json"
            self.models.add(path)
            data = self.need(path, where)
            if not isinstance(data, dict):
                return None
            textures = {**data.get("textures", {}), **textures}
            elements = elements or data.get("elements")
            if "parent" not in data:
                break
            name = data["parent"]
        else:
            if name not in PARENTS:
                return self.bad(where, f"has the unknown parent {name}")
            for key in PARENTS[name] - set(textures):
                self.bad(where, f"has no texture {key} for {name}")

        def follow(key):
            for _ in range(8):
                value = textures.get(key)
                if value is None or not value.startswith("#"):
                    return value
                key = value[1:]
            return None
        for key in textures:
            if follow(key) is None:
                self.bad(where, f"has the texture {key} that leads nowhere")
            else:
                self.texture(follow(key), where)
        if elements is None:
            if name.startswith("chloris:"):
                self.bad(where, "has no shape")
            return None
        if "particle" not in textures:
            self.bad(where, "has no particle texture")
        for element in elements:
            if not all(-16 <= v <= 32 for v in element["from"] + element["to"]) or any(a > b for a, b in zip(element["from"], element["to"])):
                self.bad(where, f"has an element outside of the space or inside out: {element['from']} {element['to']}")
            if element.get("rotation", {}).get("angle", 0) not in (-45, -22.5, 0, 22.5, 45):
                self.bad(where, "has an angle older versions refuse")
            if not element["faces"] or set(element["faces"]) - SIDES:
                self.bad(where, "has an element without proper faces")
            for face in element["faces"].values():
                if not face["texture"].startswith("#") or follow(face["texture"][1:]) is None:
                    self.bad(where, f"has a face without the texture {face['texture']}")
                if not all(0 <= v <= 16 for v in face.get("uv", ())):
                    self.bad(where, f"cuts outside of the picture: {face['uv']}")
        return None

    def states(self, block):
        name = f"assets/chloris/blockstates/{block}.json"
        data = self.need(name, f"block {block}")
        if not data:
            return
        if "variants" in data:
            used = list(data["variants"].values())
            keys = [dict(part.split("=") for part in key.split(",") if part) for key in data["variants"]]
            values = {}
            for key in keys:
                for prop, value in key.items():
                    values.setdefault(prop, set()).add(value)
            for combination in itertools.product(*([(prop, v) for v in sorted(vs)] for prop, vs in sorted(values.items()))):
                if dict(combination) not in keys:
                    self.bad(name, f"has no variant for {dict(combination)}")
            for prop, vs in values.items():
                if vs & {"true", "false"} and vs != {"true", "false"}:
                    self.bad(name, f"knows only one side of {prop}")
                elif all(v.isdigit() for v in vs) and {int(v) for v in vs} != set(range(len(vs))):
                    self.bad(name, f"has a gap in {prop}")
        elif "multipart" in data:
            used = [part["apply"] for part in data["multipart"]]
        else:
            return self.bad(name, "has neither variants nor parts")
        if not used:
            self.bad(name, "shows nothing")
        for one in itertools.chain.from_iterable(u if isinstance(u, list) else [u] for u in used):
            self.model(one["model"], f"blockstate {block}")

    def looks(self):
        reg = self.there
        for block in sorted(reg.blocks):
            self.states(block)
        for item in sorted(reg.items):
            data = self.need(f"assets/chloris/items/{item}.json", f"item {item}")
            if data and data.get("model", {}).get("model") != f"chloris:item/{item}":
                self.bad(f"item {item}", "points at another model")
            self.model(f"chloris:item/{item}", f"item {item}")
        for effect in reg.effects:
            self.texture(f"chloris:mob_effect/{effect}", f"effect {effect}")
        for name in reg.entity_textures:
            self.texture(f"chloris:entity/{name}", f"entity texture {name}")
        for name in self.files:
            kind = name.split("/")[2] if name.startswith("assets/chloris/") and name.count("/") > 2 else ""
            if kind == "models" and name not in self.models or kind == "textures" and name.endswith(".png") and name not in self.textures:
                self.bad(name, "is used by nothing")
            stem = Path(name).stem
            if kind == "blockstates" and stem not in reg.blocks or kind == "items" and stem not in reg.items:
                self.bad(name, "belongs to nothing that is registered")

    # ------------------------------------------------------------ words and sounds

    def words(self):
        reg = self.there
        # A block that has an item of its own name shows the name of the block
        wanted = {f"block.chloris.{b}" for b in reg.blocks} | {f"item.chloris.{i}" for i in reg.items - reg.blocks}
        wanted |= {f"entity.chloris.{e}" for e in reg.entities} | {f"effect.chloris.{e}" for e in reg.effects} | reg.keys
        sounds = self.need("assets/chloris/sounds.json", "sounds") or {}
        for event in sorted(reg.sounds ^ set(sounds)):
            self.bad(f"sound {event}", "is only in the code" if event in reg.sounds else "is only in sounds.json")
        for event, data in sounds.items():
            if not data.get("sounds"):
                self.bad(f"sound {event}", "has nothing to play")
            for layer in data.get("sounds", ()):
                layer = layer if isinstance(layer, dict) else {"name": layer}
                if layer["name"].startswith("chloris:") and layer.get("type") != "event" \
                        and f"assets/chloris/sounds/{layer['name'][8:]}.ogg" not in self.files:
                    self.bad(f"sound {event}", f"plays the missing file {layer['name']}")
            wanted.add(data.get("subtitle", f"subtitles.chloris.{event}"))
        for name, data in self.json.items():
            if name.startswith(GARDEN):
                wanted |= {data.get("display", {}).get(part, {}).get("translate", f"{part} of {name}") for part in ("title", "description")}
        for path in sorted(reg.told_items - reg.items):
            self.bad("core/Guide.java", f"tells about {path}, which is no item")
        books = {}
        for language in LANGUAGES:
            books[language] = book = self.need(f"assets/chloris/lang/{language}.json", "languages") or {}
            for key in sorted(wanted - set(book)):
                self.bad(f"{language}", f"has no {key}")
            for key in sorted(set(book) - wanted):
                self.bad(f"{language}", f"names {key}, which nothing uses")
            for key, text in book.items():
                if not isinstance(text, str) or not text.strip() or text == key or text != text.strip():
                    self.bad(f"{language}", f"has no proper text for {key}")
            of_kind = {}
            for key, text in book.items():
                if key.split(".")[0] in ("block", "item"):
                    of_kind.setdefault(text, []).append(key)
            for text, keys in of_kind.items():
                if len(keys) > 1:
                    self.bad(f"{language}", f"calls {' and '.join(sorted(keys))} both {text}")
        same = [key for key in books["en_us"] if books["en_us"][key] == books["tr_tr"].get(key)]
        if len(same) > len(books["en_us"]) // 10:
            self.bad("tr_tr", f"is not translated, {len(same)} texts are the English ones")
        for key in books["en_us"]:
            marks = [sorted(re.findall(r"%(?:\d+\$)?[sd]", str(books[language].get(key, "")))) for language in LANGUAGES]
            if marks[0] != marks[1]:
                self.bad(key, "has other placeholders in Turkish")

    # ------------------------------------------------------------ data

    def tags(self):
        reg = self.there
        for name in sorted(reg.tags):
            self.need(f"data/chloris/tags/{name}.json", f"tag {name}")
        for name in WANTED_TAGS:
            data = self.need(f"data/{name}.json", f"tag {name}")
            if data and not any("chloris:" in str(v) for v in data.get("values", ())):
                self.bad(f"tag {name}", "holds nothing of ours")
        for name, data in self.json.items():
            found = re.fullmatch(r"data/([a-z_]+)/tags/(block|item|entity_type|worldgen/biome)/(.+)\.json", name)
            if not found:
                if "/tags/" in name:
                    self.bad(name, "lies in an unknown folder")
                continue
            values = data.get("values")
            if not values:
                self.bad(name, "is empty")
                continue
            names = [v["id"] if isinstance(v, dict) else v for v in values]
            if len(set(names)) != len(names):
                self.bad(name, "holds something twice")
            what = {"block": reg.blocks, "item": reg.items, "entity_type": reg.entities, "worldgen/biome": set()}[found[2]]
            for value in names:
                if not value.startswith("#"):
                    self.ours(what, value, name)
                elif value.startswith("#chloris:") and f"data/chloris/tags/{found[2]}/{value[9:]}.json" not in self.files:
                    self.bad(name, f"holds the missing tag {value}")

    def drops(self):
        reg = self.there
        for block in sorted(reg.blocks):
            data = self.need(f"data/chloris/loot_table/blocks/{block}.json", f"block {block}")
            if data is not None and '"minecraft:item"' not in json.dumps(data):
                self.bad(f"drops of {block}", "are empty")
        for name, data in self.json.items():
            if "/loot_table/" in name:
                if Path(name).stem not in reg.blocks:
                    self.bad(name, "belongs to no block")
                for entry in self.inside(data):
                    if entry.get("type") == "minecraft:item":
                        self.ours(reg.items, entry.get("name"), name)
                    if entry.get("condition") == "minecraft:block_state_property":
                        self.ours(reg.blocks, entry.get("block"), name)

    def inside(self, data):
        """Every object in a tree of JSON."""
        if isinstance(data, dict):
            yield data
            for value in data.values():
                yield from self.inside(value)
        elif isinstance(data, list):
            for value in data:
                yield from self.inside(value)

    def recipes(self):
        reg, made = self.there, set()
        for name, data in self.json.items():
            if not name.startswith("data/chloris/recipe/"):
                continue
            kind = data.get("type", "")
            if kind == "minecraft:crafting_shapeless":
                used = data.get("ingredients", [])
                if not 1 <= len(used) <= 9:
                    self.bad(name, f"asks for {len(used)} things")
            elif kind == "minecraft:crafting_shaped":
                letters = set("".join(data["pattern"])) - {" "}
                used = list(data["key"].values())
                if letters != set(data["key"]) or len({len(row) for row in data["pattern"]}) != 1 or len(data["pattern"]) > 3:
                    self.bad(name, "has a pattern that does not fit its key")
            elif kind in ("minecraft:smelting", "minecraft:smoking", "minecraft:campfire_cooking"):
                used = [data.get("ingredient")]
            else:
                self.bad(name, f"is of the unknown kind {kind!r}")
                continue
            for one in itertools.chain.from_iterable(u if isinstance(u, list) else [u] for u in used):
                if isinstance(one, str) and one.startswith("#"):
                    if one.startswith("#chloris:") and f"data/chloris/tags/item/{one[9:]}.json" not in self.files:
                        self.bad(name, f"asks for the missing tag {one}")
                else:
                    self.ours(reg.items, one, name)
            result = data.get("result", {}).get("id")
            if not result:
                self.bad(name, "makes nothing")
            self.ours(reg.items, result, name)
            made.add(result)
            if not any(name.split("/")[-1][:-5] in json.dumps(d) for n, d in self.json.items() if n.endswith(f"/advancement/recipes/{Path(name).name}")):
                self.bad(name, "is never shown in the recipe book")
        for dish in reg.dishes:
            if f"chloris:{dish}" not in made:
                self.bad(f"dish {dish}", "has no recipe")
        for name, data in self.json.items():
            if "/advancement/" in name:
                for recipe in data.get("rewards", {}).get("recipes", ()):
                    if f"data/chloris/recipe/{recipe.split(':')[1]}.json" not in self.files:
                        self.bad(name, f"unlocks the missing recipe {recipe}")

    def garden(self):
        """The advancement tab: one root, no loose ends, and nothing waits for a call that is not there."""
        reg = self.there
        entries = {name[len(GARDEN):-5]: data for name, data in self.json.items() if name.startswith(GARDEN)}
        roots, waiting = [entry for entry, data in entries.items() if "parent" not in data], set()
        if len(roots) != 1:
            self.bad(GARDEN, f"has {len(roots)} roots")
        for entry, data in entries.items():
            where, seen, at = GARDEN + entry, set(), entry
            while at in entries and at not in seen:
                seen.add(at)
                at = entries[at].get("parent", "").removeprefix("chloris:garden/")
            if at:
                self.bad(where, f"goes round in circles at {at}" if at in seen else f"hangs on the missing {at}")
            icon = data.get("display", {}).get("icon", {}).get("id")
            self.ours(reg.items, icon or "", where)
            criteria = data.get("criteria", {})
            if not criteria:
                self.bad(where, "waits for nothing")
            for need in data.get("requirements", [list(criteria)]):
                for name in need:
                    if name not in criteria:
                        self.bad(where, f"asks for the unknown criterion {name}")
            for name, rule in criteria.items():
                if rule.get("trigger") not in TRIGGERS:
                    self.bad(where, f"waits for the unknown trigger {rule.get('trigger')}")
                if rule.get("trigger") == "minecraft:impossible":
                    waiting.add(entry)
                    if name != "done":
                        self.bad(where, "waits for the code under another name than done")
                for part in self.inside(rule):
                    for item in part["items"] if isinstance(part.get("items"), list) else ():
                        if isinstance(item, str):
                            self.ours(reg.items, item, where)
                    if "block" in part:
                        self.ours(reg.blocks, part["block"], where)
                    for effect in part.get("effects", ()):
                        self.ours(reg.effects, effect, where)
        for entry in sorted(waiting ^ reg.given):
            self.bad(GARDEN + entry, "is never given by the code" if entry in waiting else "is given by the code but does not wait for it")

    def shader(self, text):
        listed = re.findall(r"chloris:([a-z_0-9]+)", text)
        for block in sorted(set(listed) - self.there.blocks):
            self.bad(COMPAT.name, f"names {block}, which is no block")
        for block in sorted(self.there.blocks - self.there.potted - HOUSE - set(listed)):
            self.bad(COMPAT.name, f"does not know {block}")

    def run(self, shader):
        for step in (self.pictures, self.looks, self.words, self.tags, self.drops, self.recipes, self.garden):
            step()
        self.shader(shader)
        return sorted(set(self.problems))


def selftest(there):
    """Every line breaks one thing in a copy and must be noticed. The words after it have to stand in the complaint."""
    assets, data = "assets/chloris/", "data/chloris/"
    empty = b"\x89PNG\r\n\x1a\n"

    def chunk(kind, body):
        return struct.pack(">I", len(body)) + kind + body + struct.pack(">I", zlib.crc32(kind + body))
    empty += chunk(b"IHDR", struct.pack(">IIBBBBB", 16, 16, 8, 6, 0, 0, 0)) + chunk(b"IDAT", zlib.compress(bytes(65 * 16))) + chunk(b"IEND", b"")

    def swap(old, new):
        def change(raw):
            text = raw.decode("utf-8")
            if old not in text:
                raise ValueError(f"The self test looks for {old!r}")
            return text.replace(old, new, 1).encode("utf-8")
        return change
    harms = (
        (assets + "textures/block/bluebell.png", None, "missing texture"),
        (assets + "textures/item/strawberry.png", lambda raw: empty, "is empty"),
        (assets + "textures/item/strawberry.png", lambda raw: raw[:-30], "strawberry.png"),
        (assets + "textures/block/sundew_1.png.mcmeta", None, "no mcmeta"),
        (assets + "textures/mob_effect/green_thumb.png", None, "effect green_thumb"),
        (assets + "textures/entity/fly.png", None, "entity texture fly"),
        (assets + "models/item/tea_cup.json", None, "item tea_cup"),
        (assets + "items/tea_cup.json", None, "item tea_cup"),
        (assets + "models/block/venus_flytrap_2.json", swap("#jaw", "#claw"), "#claw"),
        (assets + "models/block/bluebell.json", swap("minecraft:block/cross", "minecraft:block/cros"), "unknown parent"),
        (assets + "blockstates/fig_bush.json", None, "block fig_bush"),
        (assets + "blockstates/fig_bush.json", swap("age=2", "age=5"), "gap in age"),
        (assets + "blockstates/moonbloom.json", swap("open=true", "open=false"), "twice"),
        (assets + "lang/tr_tr.json", swap('"block.chloris.lavender"', '"block.chloris.lavander"'), "has no block.chloris.lavender"),
        (assets + "lang/en_us.json", swap('"Lavender"', '" "'), "no proper text"),
        (assets + "sounds.json", swap('"food.clink"', '"food.klink"'), "food.clink"),
        (data + "loot_table/blocks/lavender.json", None, "block lavender"),
        (data + "loot_table/blocks/lavender.json", swap("chloris:lavender", "chloris:lavander"), "chloris:lavander"),
        (data + "recipe/tea_cup.json", None, "missing recipe"),
        (data + "recipe/vanilla_custard.json", swap("chloris:vanilla_pod", "chloris:vanilla"), "chloris:vanilla,"),
        (data + "advancement/recipes/vanilla_custard.json", None, "recipe book"),
        (data + "tags/block/worm_soil.json", None, "tag block/worm_soil"),
        ("data/minecraft/tags/block/bee_growables.json", swap("chloris:fig_bush", "chloris:fig_tree"), "chloris:fig_tree"),
        ("data/c/tags/item/foods/berry.json", lambda raw: b'{"values": []}', "is empty"),
        (data + "tags/block/lures.json", lambda raw: raw[:20], "cannot be read"),
        (assets + "lang/tr_tr.json", swap('"guide.chloris.item.earthworm"', '"guide.chloris.item.worm"'), "has no guide.chloris.item.earthworm"),
        (assets + "lang/en_us.json", swap('"options.chloris.worms.enabled.tip"', '"options.chloris.worms.enabled.tips"'), "has no options.chloris.worms.enabled.tip"),
        (assets + "lang/en_us.json", swap('"advancements.chloris.tea.title"', '"advancements.chloris.tee.title"'), "has no advancements.chloris.tea.title"),
        (data + "advancement/garden/sofra.json", None, "hangs on the missing sofra"),
        (data + "advancement/garden/sofra.json", swap("garden/root", "garden/tea"), "goes round in circles"),
        (data + "advancement/garden/tea.json", swap("minecraft:impossible", "minecraft:tick"), "does not wait for it"),
        (data + "advancement/garden/moonbloom.json", swap("minecraft:inventory_changed", "minecraft:impossible"), "another name than done"),
        (data + "advancement/garden/gildedlotus.json", swap('"chloris:gilded_lotus"', '"chloris:gold_lotus"'), "chloris:gold_lotus"),
        (data + "advancement/garden/hybrids.json", swap('"has"\n', '"had"\n'), "unknown criterion had"),
    )
    shader, missed = COMPAT.read_text(encoding="utf-8"), []
    with tempfile.TemporaryDirectory() as folder:
        copy = Path(folder) / "resources"
        shutil.copytree(RESOURCES, copy)
        for name, change, sign in harms:
            path = copy / name
            before = path.read_bytes()
            if change is None:
                path.unlink()
            else:
                path.write_bytes(change(before))
            if not any(sign in line for line in Check(copy, there).run(shader)):
                missed.append(f"{name}: {sign}")
            path.write_bytes(before)
        if not any("bluebell" in line for line in Check(copy, there).run(shader.replace("chloris:bluebell", ""))):
            missed.append("shader list")
        left = Check(copy, there).run(shader)
    if missed or left:
        sys.exit("Denetçi görmedi: " + "; ".join(missed + left))
    print(f"Denetçi {len(harms) + 1} bozukluğun hepsini yakaladı")


def main():
    there = Registered()
    if "--selftest" in sys.argv:
        return selftest(there)
    check = Check(RESOURCES, there)
    problems = check.run(COMPAT.read_text(encoding="utf-8") if COMPAT.is_file() else "")
    for line in problems:
        print(line)
    if problems:
        sys.exit(f"{len(problems)} sorun")
    print(f"Eksik yok: {len(there.blocks)} blok, {len(there.items)} eşya, {len(there.entities)} canlı, {len(there.effects)} etki, "
          f"{len(there.sounds)} ses, {len(check.textures)} çizim, {len(check.models)} model, {len(check.files)} dosya")
    return None


if __name__ == "__main__":
    main()
