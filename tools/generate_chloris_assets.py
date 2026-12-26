# Chloris
# woldan wno91x xafterman xaeonn
# Copyright 2026. All rights reserved.
"""Writes every texture, model, sound list, tag, drop, recipe and language file of Chloris into common/src/main/resources.

In: the lists in core/Flora.java, core/Insect.java and core/Tile.java, floraart.py and insectart.py for pictures, floramodels.py for shapes, floradata.py for the rest.
Out: PNG and JSON files and the list for Neptune Shader, byte for byte the same on every run. Generated files that are no longer needed are removed.
INVARIANT: only the standard library, no Pillow, so GitHub Actions needs nothing installed.
INVARIANT: generated files are never edited by hand, the next run would undo it.
Shadows lean to a colder hue and lights to a warmer one, the light comes from the upper left as in the game.

    python tools/generate_chloris_assets.py          writes the files
    python tools/generate_chloris_assets.py --check  only says whether they are up to date
"""
import json
import re
import struct
import sys
import zlib
from pathlib import Path

import floraart
import floradata
import floramodels
import foodart
import fooddata
import insectart
import kitchenart
import tableart

ROOT = Path(__file__).resolve().parent.parent
MAIN = ROOT / "common" / "src" / "main"
RESOURCES = MAIN / "resources"
FLORA = MAIN / "java" / "woldan" / "chloris" / "core" / "Flora.java"
INSECT, CROP, DISH, TILE = (FLORA.with_name(name + ".java") for name in ("Insect", "Crop", "Dish", "Tile"))

# One letter is one pixel, a dot is empty
PALETTES = {
    "resin": {"o": "4a1c2e", "d": "7a2f22", "m": "b4531c", "a": "e0861f", "l": "f7b53a", "y": "ffde76", "w": "fff8dc",
              "g": "2f5a35", "h": "5c8f3c", "r": "c23a4e", "p": "ee7a78"},
    "icon": {"o": "3b1230", "d": "7d1f43", "m": "b8324f", "a": "e35b5d", "l": "f79a83", "g": "16382f", "h": "2c6338",
             "i": "559440", "j": "93c353", "t": "d9ea8c", "y": "ffd75e", "w": "fff6d2"},
}
DRAWINGS = {
    # A drop of resin that runs down from two sundew tentacles
    "item/sticky_dew_resin": ("resin", """
        ................
        ...rp.....rp....
        ...rr.....rr....
        ....g....gh.....
        ....hg...g......
        .....hoooho.....
        ....oallmaao....
        ...oalywlamdo...
        ..oalywwylamdo..
        ..oalyyyllamdo..
        ..oaallllaamdo..
        ..odaallaammdo..
        ...odmaammddo...
        ....oddmddoo.y..
        .....ooooo..yam.
        ............mdd.
        """),
    # An open flytrap, the sign of the mod
    "icon": ("icon", """
        ................
        ..t..t....t..t..
        ..j.t.t..t.t.j..
        .ojjj.t..t.jjjo.
        .odaljjttjjlado.
        .odmalljjllamdo.
        .odmaalyylaamdo.
        ..odmaawwaamdg..
        ..godmmaammdog..
        ...ggoddddogg...
        .....gghigg.....
        .......hi.......
        ..jj...hi..jjj..
        .hiijj.hi.jiih..
        ..ghiiihiiihg...
        ....gghhhhg.....
        """),
}


def insects():
    """Path and order of every line in Insect.java, in the order of the jar."""
    found = re.findall(r'^    [A-Z_]+\("([a-z_]+)", Order\.([A-Z]+)\)', INSECT.read_text(encoding="utf-8"), re.M)
    if {path for path, _ in found} != set(floradata.INSECTS):
        raise ValueError("Insect.java and floradata.py differ")
    return found


def plants():
    """Path, kind and soil of every line in Flora.java."""
    found = re.findall(r'^    [A-Z_]+\("([a-z_]+)", Kind\.([A-Z_]+), Soil\.([A-Z]+)', FLORA.read_text(encoding="utf-8"), re.M)
    if {path for path, _, _ in found} != set(floradata.PLANTS):
        raise ValueError(f"Flora.java and floradata.py differ: {sorted({p for p, _, _ in found} ^ set(floradata.PLANTS))}")
    return found


def crops():
    """Block, kind, fruit and seed of every line in Crop.java."""
    found = re.findall(r'^    [A-Z_]+\("([a-z_]+)", Kind\.([A-Z]+), "([a-z_]+)", "([a-z_]+)"', CROP.read_text(encoding="utf-8"), re.M)
    if {c[0] for c in found} != set(fooddata.CROPS) or {c[2] for c in found} != set(fooddata.FRUITS) or \
            {c[3] for c in found} - {c[2] for c in found} != set(fooddata.SEEDS):
        raise ValueError("Crop.java and fooddata.py differ")
    return found


def dishes():
    """Path, style and vessel of every line in Dish.java."""
    found = re.findall(r'^    [A-Z_]+\("([a-z_]+)", BiteStyle\.([A-Z_]+), \d+, [\d.]+F, Vessel\.([A-Z]+)', DISH.read_text(encoding="utf-8"), re.M)
    if {path for path, _, _ in found} != set(fooddata.DISHES):
        raise ValueError(f"Dish.java and fooddata.py differ: {sorted({p for p, _, _ in found} ^ set(fooddata.DISHES))}")
    if list(fooddata.wrong(found)):
        raise ValueError(f"wrong recipes: {list(fooddata.wrong(found))}")
    return found


def pixels(palette, drawing):
    colors = {letter: bytes.fromhex(value) + b"\xff" for letter, value in PALETTES[palette].items()}
    colors["."] = bytes(4)
    rows = [[colors[letter] for letter in line.strip()] for line in drawing.strip().splitlines()]
    if any(len(row) != len(rows[0]) for row in rows):
        raise ValueError(f"Uneven rows: {[len(row) for row in rows]}")
    return rows


def png(rows, scale=1):
    """The file of an RGBA picture, every pixel scale times as large."""
    raw = b"".join((b"\0" + b"".join(pixel * scale for pixel in row)) * scale for row in rows)
    size = struct.pack(">IIBBBBB", len(rows[0]) * scale, len(rows) * scale, 8, 6, 0, 0, 0)

    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data))
    return b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", size) + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")


def text(data):
    return (json.dumps(data, indent=2, ensure_ascii=False) + "\n").encode("utf-8")


def files():
    """Path below resources and content of every file."""
    flora, small = plants(), insects()
    for name, (palette, drawing) in DRAWINGS.items():
        rows = pixels(palette, drawing)
        yield f"assets/chloris/{'icon' if name == 'icon' else 'textures/' + name}.png", png(rows, 8 if name == "icon" else 1)
    for name, frames, ticks in floraart.pictures():
        yield f"assets/chloris/textures/{name}.png", png([row for frame in frames for row in frame])
        if ticks:
            yield f"assets/chloris/textures/{name}.png.mcmeta", text({"animation": {"frametime": ticks, "interpolate": True}})
    for name, frames, ticks in (*foodart.pictures(), *kitchenart.pictures(), *tableart.pictures(TILE.read_text(encoding="utf-8"))):
        yield f"assets/chloris/textures/{name}.png", png([row for frame in frames for row in frame])
        if ticks:
            yield f"assets/chloris/textures/{name}.png.mcmeta", text({"animation": {"frametime": ticks}})
    for name, data in (*fooddata.models(crops()), *kitchenart.models()):
        yield f"assets/chloris/{name}", text(data)
    for name, frames, ticks in insectart.pictures(small):
        yield f"assets/chloris/textures/{name}.png", png([row for frame in frames for row in frame])
        if ticks:
            yield f"assets/chloris/textures/{name}.png.mcmeta", text({"animation": {"frametime": ticks}})
    for name, data in insectart.jar(small):
        yield f"assets/chloris/{name}", text(data)
    for item in (*floradata.ITEMS, *floradata.INSECTS):
        yield f"assets/chloris/models/item/{item}.json", text({"parent": "minecraft:item/" + ("handheld" if item == "bug_net" else "generated"),
                                                                  "textures": {"layer0": f"chloris:item/{item}"}})
        # Since 1.21.4 the game asks here first, older versions do not look at it
        yield f"assets/chloris/items/{item}.json", text({"model": {"type": "minecraft:model", "model": f"chloris:item/{item}"}})
    for name, data in floramodels.models(flora):
        yield f"assets/chloris/{name}", text(data)
    names = sorted(floradata.names(flora, [path for path, _ in small], crops()).items())
    for i, language in enumerate(("en_us", "tr_tr")):
        yield f"assets/chloris/lang/{language}.json", text({key: both[i] for key, both in names})
    yield "assets/chloris/sounds.json", text(floradata.sounds())
    for name, data in floradata.data(flora, [path for path, _ in small], crops(), dishes()):
        yield f"data/{name}", text(data)


def plain(name, data):
    """What has to be equal: the pixels of a picture, whose packing differs from one zlib to the next, or the text."""
    if not name.endswith(".png"):
        return data.replace(b"\r\n", b"\n")
    start = data.index(b"IDAT") - 4
    size = struct.unpack(">I", data[start:start + 4])[0]
    return data[:start] + zlib.decompress(data[start + 8:start + 8 + size]) + data[start + 12 + size:]


def main():
    compat = ROOT / "compat" / "neptune_shader" / "chloris_block.properties"
    mapping = floradata.shader(plants(), crops())
    if "--check" in sys.argv:
        if not compat.is_file() or compat.read_text(encoding="utf-8") != mapping:
            sys.exit("Güncel değil: " + compat.name)
    else:
        compat.parent.mkdir(parents=True, exist_ok=True)
        compat.write_text(mapping, encoding="utf-8", newline="\n")
    wanted = {}
    for name, data in files():
        if name in wanted:
            raise ValueError(f"{name} is made twice")
        wanted[name] = data
    there = {path.relative_to(RESOURCES).as_posix() for path in RESOURCES.rglob("*") if path.is_file()}
    extra = sorted(there - set(wanted))
    if "--check" in sys.argv:
        old = [name for name, data in wanted.items() if name not in there
               or plain(name, (RESOURCES / name).read_bytes()) != plain(name, data)]
        if old or extra:
            sys.exit("Güncel değil: " + ", ".join((old + extra)[:20]))
    else:
        for name in extra:
            (RESOURCES / name).unlink()
        for name, data in wanted.items():
            path = RESOURCES / name
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_bytes(data)
    print(f"{len(wanted)} dosya {'güncel' if '--check' in sys.argv else 'yazıldı'}")


if __name__ == "__main__":
    main()
