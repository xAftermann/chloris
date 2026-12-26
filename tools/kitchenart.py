# Chloris
# woldan wno91x xafterman xaeonn
# Copyright 2026. All rights reserved.
"""The things of a Turkish kitchen that stand in the world: the low table, the stone oven, the samovar and the cezve.

In: nothing. Out: pictures(), models(), names(), recipes() and data(), the same kinds of tables as fooddata.
INVARIANT: the numbers of the states are those of block/SamovarBlock and block/CezveBlock, both change together.
INVARIANT: the front of a model looks to the north, the block states turn it.
INVARIANT: the table ends at 6 and the floor of the oven at 4, entity/LaidTable puts the plates there.
INVARIANT: round things have sixteen sides. Their pictures are 64 wide and go around once, four pixels for every side, so that
light and engraving run on from side to side. The lowest quarter of such a picture is for what is seen from above.
"""
import math
import random

from floraart import ramp
from floramodels import CUTOUT, SIDES, element
from tableart import WHITE, Sheet, glaze, rgb, shade

BLOCKS = {"sofra": ("Copper Tray Table", "Sofra"), "stone_oven": ("Stone Oven", "Taş Fırın"), "samovar": ("Samovar", "Semaver"),
          "cezve": ("Cezve", "Bakır Cezve")}
TURNS = {"north": 0, "east": 90, "south": 180, "west": 270}


def canvas(make, seed=0):
    """A full 16x16 picture, make(x, y, noise) gives the pixel."""
    dice = random.Random(seed)
    noise = [[dice.random() for _ in range(16)] for _ in range(16)]
    return [[make(x, y, noise[y][x]) for x in range(16)] for y in range(16)]


# ---------------------------------------------------------------- pictures that go around

def sheen(x):
    """How metal shines at a place around a pot: a broad light beside a narrow one, on the far side again."""
    turn = (x % 32) / 32
    return 0.80 + 0.34 * math.exp(-((turn - 0.36) / 0.10) ** 2) + 0.14 * math.exp(-((turn - 0.74) / 0.05) ** 2) - 0.10 * math.exp(-((turn - 0.56) / 0.07) ** 2)


def lid(sheet, color, edge):
    """The lowest quarter: lighter at both ends, which lie at the brim, darker towards the middle."""
    for y in range(48, 64):
        far = min(y - 48, 63 - y)
        for x in range(sheet.wide):
            sheet.dot(x, y, edge if far == 0 else shade(color, (1.02, 0.98, 0.94, 0.90, 0.87, 0.85, 0.84, 0.84)[far]))


def tray():
    """Beaten copper from above: an engraved star in the middle, a rosette of petals around it and a border of arcs."""
    base, dark, light = rgb("c87c4c"), rgb("99552f"), rgb("ecb07e")
    s = Sheet(64, 64)
    for y in range(64):
        for x in range(64):
            a, b = x - 31.5, y - 31.5
            r = math.hypot(a, b)
            if r > 32.2:
                continue
            # Turned on a wheel: rings of light that end in two broad shines
            color = shade(base, 1.0 + 0.10 * math.cos(2 * math.atan2(b, a) + 0.9) + (0.025 if int(r) % 2 else -0.015))
            turn = math.atan2(min(abs(a), abs(b)), max(abs(a), abs(b)))
            star = 7.6 + 3.6 * math.cos(8 * turn)
            petal = 17.0 + 8.0 * abs(math.cos(4 * turn)) ** 0.6
            if r > 30.4 or abs(r - 13.6) < 0.55 or abs(r - 27.4) < 0.55:
                color = dark
            elif 28.0 < r:
                color = light if abs(math.degrees(turn) % 15 - 7.5) < 4.0 else color
            elif abs(r - star) < 0.6 or abs(r - 2.0) < 0.6:
                color = dark
            elif 2.6 < r < star:
                color = shade(color, 1.14)
            elif r > 14 and abs(r - petal) < 0.65:
                color = dark
            elif 14.2 < r < petal:
                # A tear in every petal
                out = r * math.sin(min(turn, abs(math.pi / 4 - turn)))
                wide = 2.2 * math.sin(math.pi * min(1.0, max(0.0, (r - 15.5) / 7.5)) ** 0.8)
                color = light if out < wide - 0.6 else dark if out < wide + 0.4 and wide > 0.4 else shade(color, 1.10)
            s.dot(x, y, color, False)
    return s.rows


def copper():
    """The wall of a beaten pot: 28 rows of soft dents, ten rows engraved, six rows of a bead."""
    base, dark, light = rgb("c4764a"), rgb("8a4a2a"), rgb("f2bd8e")
    dice = random.Random(5)
    s = Sheet(64, 64)
    for y in range(48):
        for x in range(64):
            s.dot(x, y, shade(base, sheen(x)))
    for row in range(7):
        for column in range(16):
            # Every blow of the hammer leaves a light upper and a dark lower edge
            x, y = column * 4 + (row % 2) * 2 + dice.choice((0, 0, 1)), row * 4 + dice.choice((0, 0, 1))
            for i in range(2):
                s.dot(x + i, y, shade(base, sheen(x) * 1.12))
                if y + 2 < 28:
                    s.dot(x + i + 1, y + 2, shade(base, sheen(x) * 0.88))
    for x in range(64):
        by = sheen(x)
        for y in range(28, 38):
            s.dot(x, y, shade(base, by * 0.94))
        for y in (28, 37):
            s.dot(x, y, shade(dark, by))
        # A row of pointed leaves
        k = abs(x % 8 - 3.5)
        for y in range(30, 36):
            if abs(k - (y - 29) * 0.62) < 0.6:
                s.dot(x, y, shade(dark, by))
            elif k < (y - 29) * 0.62 - 0.6:
                s.dot(x, y, shade(light, by * 0.92))
        for y, tone in zip(range(38, 44), (0.78, 1.14, 1.30, 1.12, 0.94, 0.72)):
            s.dot(x, y, shade(base, by * tone))
        for y in range(44, 48):
            s.dot(x, y, shade(dark, by * (0.95 if y % 2 else 0.85)))
    lid(s, base, light)
    return s.rows


def wood():
    """Walnut with inlaid work: 32 rows of arches with stars, 16 rows of a border, both set in mother of pearl."""
    base, dark, pearl, gold = rgb("744526"), rgb("4a2a18"), rgb("eee2c8"), rgb("c08a48")
    dice = random.Random(7)
    grain = [dice.uniform(0.90, 1.08) for _ in range(64)]
    s = Sheet(64, 64)
    for y in range(64):
        for x in range(64):
            s.dot(x, y, shade(base, grain[(x + y // 9 * 5) % 64] * (0.98 + 0.04 * ((x * 7 + y * 3) % 5) / 4)))
    for x in range(64):
        k = abs(x % 16 - 7.5)
        # The opening of an arch, pointed above
        for y in range(4, 32):
            top = 4 + k * k / 5.2 if k < 6 else 99
            if y > top + 1 and k < 5.4:
                s.dot(x, y, shade(dark, 0.80 + 0.012 * y))
            elif abs(y - top) < 1.3 and k < 6.6 or 5.4 < k < 6.4 and y > 9:
                s.dot(x, y, pearl if y % 4 else gold)
        for y in range(3):
            s.dot(x, y, pearl if y == 1 and x % 4 < 2 else gold if y == 1 else dark)
        for y in range(32, 48):
            m = abs(x % 8 - 3.5) + abs(y - 39.5) * 0.9
            s.dot(x, y, pearl if m < 1.6 else gold if m < 2.6 else pearl if 4.2 < m < 5.0 else None)
        for y in (32, 47):
            s.dot(x, y, dark)
        for y in (33, 46):
            s.dot(x, y, gold)
    for y in range(48, 64):
        for x in range(64):
            s.dot(x, y, shade(base, (0.96 + 0.08 * ((x + y) % 3 == 0)) * grain[(x * 3 + y) % 64]))
    return s.rows


BLOOM = """
b   b
bbrbb
 brb
 brb
  g
 ggg
"""


def porcelain():
    """The white teapot on the samovar: small tulips between cobalt lines, 32 rows in all."""
    colors = glaze(WHITE)
    s = Sheet(64, 64, colors["."])
    for y in range(64):
        for x in range(64):
            s.dot(x, y, shade(colors["."], 0.90 + 0.10 * sheen(x)))
    for i in range(8):
        s.stamp(BLOOM, i * 8 + 1, 5, colors)
    for x in range(64):
        for y in (1, 2, 13):
            s.dot(x, y, colors["B" if y == 1 else "b"])
        s.dot(x, 14, colors["t"] if x % 4 < 2 else None)
        for y in range(16, 24):
            s.dot(x, y, shade(colors["b"], (0.80, 0.95, 1.10, 1.0, 0.92, 0.86, 0.8, 0.7)[y - 16] * (0.6 + 0.5 * sheen(x))))
        s.dot(x, 28, colors["b"])
    lid(s, colors["."], colors["b"])
    return s.rows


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


def liquid(color, foam=None):
    """The top of what is in the cezve."""
    main, bubbles = ramp(color), ramp(foam or color)

    def pixel(x, y, noise):
        if foam and noise > 0.2:
            return bubbles[3 if noise > 0.80 else 2]
        return bubbles[1] if foam else main[3 if noise > 0.92 else 2 if noise > 0.4 else 1]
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


def around(sides):
    """The angle of an element, whether it lies across, and the number of the side it shows, for every pair of sides."""
    for angle in (0, 22.5, 45, -22.5) if sides == 16 else (0, 45):
        for across in (False, True):
            yield angle, across


def strip(angle, side):
    """Where a side begins in a picture that goes around, in sixteenths. From side to side it runs on."""
    bearing = {"north": 0, "east": 90, "south": 180, "west": 270}[side] - angle
    return round(-bearing / 22.5) % 16


def ring(low, high, radius, texture, band, cap=None, floor=None, sides=16, inner=0.0, inside=None):
    """A round disc or, with inner, a pipe. band is the part of the picture from top to bottom, cap and floor name the textures above and below.
    inside is texture and band of the inner wall."""
    half = radius * math.tan(math.pi / sides)
    parts = []
    for number, (angle, across) in enumerate(around(sides)):
        # Tops that lie in each other differ by a hair, so none of them flickers
        top = high + number * 0.004
        wide = 1 if sides == 16 else 2
        for ends in ((-1, 1),) if not inner else ((-1,), (1,)):
            near, far = (-radius, radius) if not inner else (-radius, -inner) if ends[0] < 0 else (inner, radius)
            faces = {}
            for end in ends:
                side = ("west" if end < 0 else "east") if across else ("north" if end < 0 else "south")
                at = strip(angle, side)
                faces[side] = (texture, at, band[0], at + wide if at + wide <= 16 else 16, band[1])
                if inner and inside:
                    other = {"north": "south", "south": "north", "west": "east", "east": "west"}[side]
                    faces[other] = (inside[0], at, inside[1], at + wide if at + wide <= 16 else 16, inside[2])
            for face, name in (("up", cap), ("down", floor)):
                if name:
                    # The brim is where the picture ends, a pipe only shows that end
                    at = number * 2
                    v = (12, 16) if not inner else (12, 12.5)
                    faces[face] = (name, at, v[0], at + 1, v[1])
            low3 = [near, low, -half] if across else [-half, low, near]
            high3 = [far, top, half] if across else [half, top, far]
            part = element([low3[0] + 8, low3[1], low3[2] + 8], [high3[0] + 8, high3[1], high3[2] + 8], faces, ([8, 8, 8], "y", angle), False)
            if across:
                # The picture of a top runs along the element
                for face in ("up", "down"):
                    if face in part["faces"]:
                        part["faces"][face]["rotation"] = 90
            parts.append(part)
    return parts


def stub(low, high, texture, uv, turn=None):
    """A small box, handles and taps, all sides from the same part of the picture."""
    return element(low, high, {side: (texture, *uv) for side in (*SIDES, "up", "down")}, turn, False)


BODY, ENGRAVED, BEAD, DARK = (0, 7), (7, 9.5), (9.5, 11), (11, 12)
LIGHT = (5, 1, 7, 3)


def sofra():
    """A round copper tray with a raised brim on an inlaid stand."""
    parts = ring(0, 0.9, 5.2, "wood", (8, 9), "wood") + ring(0.9, 4.4, 4.6, "wood", (0, 8)) + ring(4.4, 5.4, 5.4, "wood", (8, 12), "wood", "wood")
    parts += ring(5.4, 6.35, 7.9, "copper", BEAD, "copper", "copper", inner=7.45, inside=("copper", 9.5, 10))
    parts.append(element([0.3, 5.98, 0.3], [15.7, 5.98, 15.7], {"up": ("tray", 0, 0, 16, 16)}))
    parts.append(element([0.3, 5.5, 0.3], [15.7, 5.5, 15.7], {"down": ("tray", 0, 0, 16, 16)}))
    return {**model({"copper": "beaten_copper", "tray": "sofra_tray", "wood": "sofra_wood"}, parts), "render_type": CUTOUT}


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
    """The belly on its foot with the fire in it, two handles, the tap in the north, the teapot on top."""
    parts = [stub([x, 0, z], [x + 1.4, 0.7, z + 1.4], "copper", (3, 9.5, 5, 10.5)) for x in (4.2, 10.4) for z in (4.2, 10.4)]
    parts += ring(0.6, 1.3, 4.6, "copper", BEAD, "copper", "copper") + ring(1.3, 1.8, 3.6, "copper", DARK, "copper")
    if hot:
        parts += ring(1.8, 3.0, 2.7, "fire", (4, 8))
    else:
        parts += ring(1.8, 3.0, 2.7, "copper", DARK)
    for low, high, radius, band in ((3.0, 3.5, 3.4, BEAD), (3.5, 4.2, 4.1, (5, 7)), (4.2, 5.2, 4.6, (3, 5)), (5.2, 7.4, 4.8, (0, 4.6)), (7.4, 8.8, 4.7, ENGRAVED),
                                    (8.8, 9.4, 4.4, (0, 2)), (9.4, 9.9, 4.9, BEAD), (9.9, 10.4, 3.6, (2, 3)), (10.4, 11.0, 2.4, BEAD)):
        parts += ring(low, high, radius, "copper", band, "copper", "copper")
    # The tap with its key, the water leaves at the lower end
    parts += [stub([7.45, 4.7, 1.5], [8.55, 5.6, 3.6], "copper", LIGHT), stub([7.6, 3.5, 1.5], [8.4, 4.7, 2.3], "copper", (0, 1, 2, 3)),
              stub([7.75, 5.6, 1.9], [8.25, 6.5, 2.4], "copper", LIGHT), stub([7.1, 6.5, 1.85], [8.9, 7.0, 2.45], "wood", (0, 12, 4, 13))]
    for x, away in ((3.4, -1), (12.6, 1)):
        for y in (5.7, 8.0):
            low, high = sorted((x, x + away * 1.9))
            parts.append(stub([low, y, 7.6], [high, y + 0.6, 8.4], "copper", LIGHT))
        low, high = sorted((x + away * 1.3, x + away * 2.2))
        parts.append(stub([low, 5.5, 7.4], [high, 8.8, 8.6], "wood", (0, 12, 2, 15)))
    # The pot keeps warm above the fire
    for low, high, radius, band in ((11.0, 11.4, 1.7, (4, 5)), (11.4, 11.9, 2.3, (3, 3.75)), (11.9, 13.5, 2.6, (0.25, 3.75)), (13.5, 13.9, 2.2, (6.5, 7.25)), (13.9, 14.3, 1.5, (4, 5))):
        parts += ring(low, high, radius, "pot", band, "pot", "pot")
    parts += ring(14.3, 15.0, 0.5, "pot", (4, 6), "pot", sides=8)
    parts += [stub([7.6, 12.2, 3.6], [8.4, 13.0, 5.9], "pot", (4, 4, 6, 6), ([8, 12.6, 5.9], "x", -22.5)), stub([7.6, 12.9, 10.4], [8.4, 13.4, 12.0], "pot", (4, 4, 6, 5)),
              stub([7.6, 11.9, 11.5], [8.4, 12.9, 12.0], "pot", (4, 4, 5, 6)), stub([7.6, 11.5, 10.3], [8.4, 11.9, 12.0], "pot", (4, 4, 6, 5))]
    return model({"copper": "beaten_copper", "pot": "samovar_teapot", "wood": "sofra_wood", **({"fire": "oven_embers"} if hot else {})}, parts)


def cezve(inside, high):
    """Wide below and narrow at the neck, the long wooden handle points to the north."""
    parts = ring(0, 0.6, 2.9, "copper", BEAD, "dark", "copper")
    inner = 2.4
    for low, tall, radius, hollow, band in ((0.6, 1.2, 3.3, 2.9, (5, 7)), (1.2, 2.4, 3.5, 3.1, (0, 4)), (2.4, 3.1, 3.2, 2.8, (3, 5)), (3.1, 3.7, 2.8, 2.4, ENGRAVED),
                                            (3.7, 4.5, 2.55, 2.15, ENGRAVED), (4.5, 5.2, 2.7, 2.3, (0, 2)), (5.2, 5.8, 3.0, 2.6, BEAD)):
        parts += ring(low, tall, radius, "copper", band, "copper", "copper", inner=hollow, inside=("copper", 11, 12))
        if low < high <= tall + 0.01:
            inner = hollow
    if high > 0.7:
        # What is in it, one round face made of overlapping strips
        half = inner * math.tan(math.pi / 16)
        for number, (angle, across) in enumerate(around(16)):
            y = high + number * 0.004
            size = ([-inner, -half], [inner, half]) if across else ([-half, -inner], [half, inner])
            face = {"up": ("inside", 8 + size[0][0] * 1.6, 8 + size[0][1] * 1.6, 8 + size[1][0] * 1.6, 8 + size[1][1] * 1.6)}
            parts.append(element([8 + size[0][0], y, 8 + size[0][1]], [8 + size[1][0], y, 8 + size[1][1]], face, ([8, 8, 8], "y", angle), False))
    hinge = ([8, 4.9, 5.4], "x", 22.5)
    parts += [stub([7.5, 4.5, 3.2], [8.5, 5.4, 5.6], "copper", LIGHT, hinge), stub([7.35, 4.4, -2.0], [8.65, 5.5, 3.2], "wood", (0, 12, 5, 14), hinge),
              stub([7.6, 4.6, -2.5], [8.4, 5.3, -2.0], "copper", LIGHT, hinge)]
    return model({"copper": "beaten_copper", "dark": "cezve_empty", "inside": inside, "wood": "sofra_wood"}, parts)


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
