# Chloris
# woldan wno91x xafterman xaeonn
# Copyright 2026. All rights reserved.
"""The things of a Turkish kitchen that stand in the world: the low table, the stone oven, the samovar and the cezve.

In: nothing. Out: pictures(), models(), names(), recipes() and data(), the same kinds of tables as fooddata.
INVARIANT: the numbers of the states are those of block/SamovarBlock and block/CezveBlock, both change together.
INVARIANT: the front of a model looks to the north, the block states turn it.
INVARIANT: the table ends at 6 and the floor of the oven at 4, entity/LaidTable puts the plates there.
"""
import math
import random

from floraart import ramp
from floramodels import SIDES, box, element

BLOCKS = {"sofra": ("Copper Tray Table", "Sofra"), "stone_oven": ("Stone Oven", "Taş Fırın"), "samovar": ("Samovar", "Semaver"),
          "cezve": ("Cezve", "Bakır Cezve")}
TURNS = {"north": 0, "east": 90, "south": 180, "west": 270}


def canvas(make, seed=0):
    """A full 16x16 picture, make(x, y, noise) gives the pixel."""
    dice = random.Random(seed)
    noise = [[dice.random() for _ in range(16)] for _ in range(16)]
    return [[make(x, y, noise[y][x]) for x in range(16)] for y in range(16)]


def tray():
    """Beaten copper from above with an engraved star and a border of small arcs."""
    copper, line = ramp("c67a4a", spread=0.5), ramp("e8aa74", spread=0.5)

    def pixel(x, y, noise):
        a, b = x - 7.5, y - 7.5
        r, turn = math.hypot(a, b), math.atan2(b, a)
        star = 3.4 + 1.6 * math.cos(8 * turn)
        if r > 6.8:
            return line[3 if a + b < 0 else 1]
        if 5.3 < r < 6.2:
            return line[1] if math.cos(12 * turn) > 0 else copper[1]
        if abs(r - star) < 0.5 or r < 1.0:
            return line[2]
        return copper[3 if a + b < -4 else 2 if noise > 0.15 else 3]
    return canvas(pixel, 3)


def copper():
    """The wall of a beaten copper pot: soft dents, a light band on top and an engraved one below."""
    main, line = ramp("bc7044", spread=0.5), ramp("e8a870", spread=0.5)

    def pixel(x, y, noise):
        if y in (0, 15):
            return line[2 if y else 3]
        if y == 11:
            return line[1] if x % 4 in (0, 1) else main[0]
        # Round pots are lighter in the middle
        light = 3 if 5 <= x <= 8 else 1 if x in (0, 1, 14, 15) else 2
        return main[light - 1 if (x + y * 3) % 7 == 0 and noise > 0.4 else light]
    return canvas(pixel, 5)


def wood():
    """Dark walnut with a carved row of diamonds."""
    main, light = ramp("7a4a2a"), ramp("c89858")

    def pixel(x, y, noise):
        if 5 <= y <= 9 and abs(x % 6 - 2.5) + abs(y - 7) < 2.2:
            return light[2 if y < 7 else 1]
        return main[1 if (y + (x // 7)) % 4 == 3 else 2 if noise > 0.3 else 3]
    return canvas(pixel, 7)


def bricks(main, joint, seed):
    """Rows of rough stones, every one with its own tone."""
    joints = ramp(joint, spread=0.5)
    dice = random.Random(seed)
    tones = {(i, j): dice.choice((0.94, 1.0, 1.0, 1.05)) for i in range(4) for j in range(4)}
    stones = ramp(main, spread=0.45)

    def pixel(x, y, noise):
        layer = y // 4
        along = (x + (layer % 2) * 4) % 16
        if y % 4 == 3 or along % 8 == 7:
            return joints[1 if noise > 0.4 else 2]
        tone = stones[3 if y % 4 == 0 else 2 if noise > 0.2 else 1]
        by = tones[along // 8, layer]
        return bytes(min(255, round(c * by)) for c in tone[:3]) + b"\xff"
    return canvas(pixel, seed)


def ember(step):
    """Glowing wood under a skin of ash, four pictures."""
    ash, glow = ramp("3c2c28"), ramp("f07818")

    def pixel(x, y, noise):
        heat = noise + 0.25 * math.sin(math.pi / 2 * step + x * 0.9 + y * 0.6)
        return glow[4] if heat > 1.02 else glow[3] if heat > 0.82 else glow[2] if heat > 0.62 else glow[1] if heat > 0.48 else ash[2 if noise > 0.2 else 1]
    return canvas(pixel, 11)


def porcelain():
    """The white teapot on the samovar with a tulip."""
    white, blue, red = ramp("f2eee6"), ramp("2f5cb0"), ramp("d0382c")

    def pixel(x, y, noise):
        if y in (0, 7, 8, 15):
            return blue[2]
        if x % 4 == 1 and y % 8 in (2, 3):
            return red[2 if y % 8 == 3 else 3]
        if x % 4 == 1 and y % 8 in (4, 5):
            return blue[3]
        return white[3 if noise > 0.3 else 2]
    return canvas(pixel, 13)


def liquid(color, foam=None):
    """The top of what is in the cezve."""
    main, bubbles = ramp(color), ramp(foam or color)

    def pixel(x, y, noise):
        if foam and noise > 0.2:
            return bubbles[4 if noise > 0.88 else 3 if noise > 0.6 else 2]
        return main[3 if noise > 0.92 else 2 if noise > 0.4 else 1]
    return canvas(pixel, 17)


def pictures():
    for name, rows in (("sofra_tray", tray()), ("beaten_copper", copper()), ("sofra_wood", wood()), ("oven_bricks", bricks("bca88c", "93806a", 21)),
                       ("oven_hearth", bricks("5e4a40", "2c2220", 23)), ("samovar_teapot", porcelain()), ("cezve_empty", liquid("5a2f1c")),
                       ("cezve_water", liquid("5a86b8")), ("cezve_coffee", liquid("3a2014")), ("cezve_foam", liquid("6a4024", "c49460"))):
        yield "block/" + name, [rows], 0
    yield "block/oven_embers", [ember(step) for step in range(4)], 8


# ---------------------------------------------------------------- shapes

def model(textures, parts):
    names = {key: "chloris:block/" + value for key, value in textures.items()}
    names["particle"] = next(iter(names.values()))
    return {"parent": "minecraft:block/block", "textures": names, "elements": parts}


def solid(low, high, texture, top=None):
    """A box that cuts its pictures out of the place where it stands."""
    (x0, y0, z0), (x1, y1, z1) = low, high

    def cut(a, b):
        return max(0, min(16, a)), max(0, min(16, b))
    faces = {}
    for side in ("north", "south", "west", "east"):
        a, b = (x0, x1) if side in ("north", "south") else (z0, z1)
        faces[side] = (texture, cut(a, 0)[0], 16 - cut(y1, 0)[0], cut(b, 0)[0], 16 - cut(y0, 0)[0])
    for side in ("up", "down"):
        faces[side] = (top or texture, cut(x0, 0)[0], cut(z0, 0)[0], cut(x1, 0)[0], cut(z1, 0)[0])
    return element(low, high, faces)


def sofra():
    """A round copper tray on a low wooden stand, no two boxes share a plane that can be seen."""
    parts = [solid([4, 0, 4], [12, 1, 12], "wood"), solid([5, 1, 5], [11, 4, 11], "wood")]
    parts += [solid([x, 0, z], [x + 2, 2, z + 2], "wood") for x in (3, 11) for z in (3, 11)]
    parts += [solid([3, 4, 3], [13, 5, 13], "wood")]
    # Rows of a circle
    for z0, z1, half in ((0, 1, 4), (1, 2, 6), (2, 4, 7), (4, 12, 8), (12, 14, 7), (14, 15, 6), (15, 16, 4)):
        parts.append(solid([8 - half, 5, z0], [8 + half, 6, z1], "copper", "tray"))
    return model({"tray": "sofra_tray", "wood": "sofra_wood", "copper": "beaten_copper"}, parts)


def oven(lit):
    """A stone block with a vaulted mouth in the north and a round roof."""
    parts = [solid([0, 0, 0], [16, 4, 16], "stone"), solid([0, 4, 0], [3, 12, 16], "stone"), solid([13, 4, 0], [16, 12, 16], "stone"),
             solid([3, 4, 14], [13, 12, 16], "stone"), solid([3, 11, 0], [13, 12, 14], "stone"),
             solid([3, 10, 0], [5, 11, 2], "stone"), solid([11, 10, 0], [13, 11, 2], "stone"),
             solid([1, 12, 1], [15, 14, 15], "stone"), solid([3, 14, 3], [13, 16, 13], "stone")]
    # Black walls inside, a hair in front of the stones
    parts += [element([3, 4, 0.1], [13, 4.02, 14], {"up": ("hearth", 3, 0, 13, 14)}), element([3, 4, 13.98], [13, 11, 13.98], {"north": ("hearth", 3, 5, 13, 12)}),
              element([3.02, 4, 0.1], [3.02, 11, 14], {"east": ("hearth", 0, 5, 14, 12)}), element([12.98, 4, 0.1], [12.98, 11, 14], {"west": ("hearth", 0, 5, 14, 12)}),
              element([3, 10.98, 0.1], [13, 10.98, 14], {"down": ("hearth", 3, 0, 13, 14)})]
    # Wood at the back, behind what is baked
    for x, z, high in ((3.5, 11.6, 1.6), (6.8, 12.0, 2.2), (10.0, 11.7, 1.8)):
        parts.append(solid([x, 4, z], [x + 2.8, 4 + high, 13.8], "embers"))
    return model({"stone": "oven_bricks", "hearth": "oven_hearth", "embers": "oven_embers" if lit else "oven_hearth"}, parts)


def samovar(hot):
    parts = [solid([4, 0, 4], [12, 1, 12], "copper"), solid([5.5, 1, 5.5], [10.5, 3, 10.5], "fire" if hot else "copper"),
             solid([4.5, 3, 4.5], [11.5, 4, 11.5], "copper"), solid([4, 4, 4], [12, 9, 12], "copper"), solid([5, 9, 5], [11, 10, 11], "copper"),
             solid([6.5, 10, 6.5], [9.5, 11, 9.5], "copper")]
    # The tap, two handles and the pot that keeps warm on top
    parts += [solid([7.4, 4.6, 2], [8.6, 5.6, 4], "copper"), solid([7.6, 3.6, 2], [8.4, 4.6, 2.8], "copper"), solid([7.7, 5.6, 2.5], [8.3, 6.8, 3.1], "copper")]
    for x in (2, 12):
        parts += [solid([x, 7.6, 7.3], [x + 2, 8.4, 8.7], "copper"), solid([x if x == 2 else 13.2, 5.6, 7.3], [2.8 if x == 2 else 14, 7.6, 8.7], "copper")]
    parts += [box([6, 11, 6], [10, 14.4, 10], ("pot", 0, 0, 8, 8), ("pot", 0, 9, 4, 13)), box([7.4, 14.4, 7.4], [8.6, 15.6, 8.6], ("pot", 0, 0, 2, 2)),
              box([7.5, 12.4, 4.4], [8.5, 13.4, 6], ("pot", 2, 4, 4, 6)), box([7.5, 11.8, 10], [8.5, 13.8, 11.2], ("pot", 2, 4, 4, 6))]
    return model({"copper": "beaten_copper", "pot": "samovar_teapot", **({"fire": "oven_embers"} if hot else {})}, parts)


def cezve(inside, high):
    """Wide below and narrow at the neck, the long wooden handle points to the north."""
    parts = [solid([5, 0, 5], [11, 0.6, 11], "copper"), solid([5, 0.6, 5], [11, 3, 6], "copper"), solid([5, 0.6, 10], [11, 3, 11], "copper"),
             solid([5, 0.6, 6], [6, 3, 10], "copper"), solid([10, 0.6, 6], [11, 3, 10], "copper")]
    for low, tall, a, b in ((3, 5, 5.6, 10.4), (5, 6, 5.2, 10.8)):
        parts += [solid([a, low, a], [b, tall, a + 0.8], "copper"), solid([a, low, b - 0.8], [b, tall, b], "copper"),
                  solid([a, low, a + 0.8], [a + 0.8, tall, b - 0.8], "copper"), solid([b - 0.8, low, a + 0.8], [b, tall, b - 0.8], "copper")]
    parts.append(element([6, high, 6], [10, high, 10], {"up": ("inside", 4, 4, 12, 12)}))
    parts.append(element([7.4, 4.6, -1.5], [8.6, 5.4, 5.3], {side: ("wood", 0, 0, 7 if side in ("west", "east", "up", "down") else 1, 1) for side in (*SIDES, "up", "down")},
                         ([8, 5, 5.3], "x", 22.5)))
    return model({"copper": "beaten_copper", "inside": inside, "wood": "sofra_wood"}, parts)


def turned(name, **state):
    """All four directions of one model."""
    for side, turn in TURNS.items():
        key = ",".join(f"{k}={v}" for k, v in sorted({"facing": side, **state}.items()))
        yield key, {"model": f"chloris:block/{name}", **({"y": turn} if turn else {})}


def models():
    shapes = {"sofra": sofra(), "stone_oven": oven(False), "stone_oven_lit": oven(True), "samovar": samovar(False), "samovar_hot": samovar(True),
              "cezve": cezve("cezve_empty", 0.7), "cezve_water": cezve("cezve_water", 3.6), "cezve_coffee": cezve("cezve_coffee", 3.8),
              "cezve_foam": cezve("cezve_foam", 5.4), "cezve_half": cezve("cezve_foam", 2.4)}
    for name, shape in shapes.items():
        yield f"models/block/{name}.json", shape
    states = {"sofra": {"": {"model": "chloris:block/sofra"}}, "stone_oven": {}, "samovar": {}, "cezve": {}}
    for lit in ("false", "true"):
        states["stone_oven"].update(turned("stone_oven_lit" if lit == "true" else "stone_oven", lit=lit))
    for fill in range(10):
        states["samovar"].update(turned("samovar_hot" if fill > 1 else "samovar", fill=fill))
    for fill, name in enumerate(("cezve", "cezve_water", "cezve_coffee", "cezve_foam", "cezve_half")):
        states["cezve"].update(turned(name, fill=fill))
    for name in BLOCKS:
        yield f"blockstates/{name}.json", {"variants": states[name]}
        yield f"models/item/{name}.json", {"parent": f"chloris:block/{name}"}
        yield f"items/{name}.json", {"model": {"type": "minecraft:model", "model": f"chloris:item/{name}"}}


# ---------------------------------------------------------------- words, recipes and drops

def names():
    for path, both in BLOCKS.items():
        yield f"block.chloris.{path}", both


def recipes(shaped):
    copper = "minecraft:copper_ingot"
    yield "sofra", shaped("chloris:sofra", 1, ["CCC", "P P"], C=copper, P="#minecraft:planks"), copper
    yield "samovar", shaped("chloris:samovar", 1, [" F ", "CBC", "C C"], C=copper, B="minecraft:bucket", F="minecraft:flower_pot"), copper
    yield "cezve", shaped("chloris:cezve", 1, ["CCS", "CC "], C=copper, S="minecraft:stick"), copper
    yield "stone_oven", shaped("chloris:stone_oven", 1, ["BBB", "B B", "SSS"], B="minecraft:bricks", S="minecraft:cobblestone"), "minecraft:bricks"


def data(tags, simple):
    """tags and simple, the loot of a block that drops itself, come from floradata."""
    yield tags("minecraft/tags/block/mineable/pickaxe", ["chloris:stone_oven", "chloris:samovar", "chloris:cezve"])
    yield tags("minecraft/tags/block/mineable/axe", ["chloris:sofra"])
    yield tags("chloris/tags/block/hot_plates", ["minecraft:magma_block", "minecraft:furnace", "minecraft:blast_furnace", "minecraft:smoker", "chloris:stone_oven"])
    yield tags("chloris/tags/block/hot_sand", ["#minecraft:sand"])
    yield tags("chloris/tags/item/oven_fuel", ["#minecraft:logs", "#minecraft:planks", "#minecraft:coals"])
    yield tags("chloris/tags/entity_type/guests", ["minecraft:villager", "minecraft:wandering_trader"])
    for path in BLOCKS:
        yield f"chloris/loot_table/blocks/{path}.json", simple(path)
