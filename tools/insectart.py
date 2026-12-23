# Chloris
# woldan wno91x xafterman xaeonn
# Copyright 2026. All rights reserved.
"""The pictures of insects, earthworms, the net, the jar and worm soil, and the shape of the jar.

In: the lines of core/Insect.java as (path, order). Out: pictures(insects), name with frames of 16x16 pixels, and jar(insects), models.
A wing is drawn once with its body to the right and its front at the top. Entity, item and jar all use the same wing.
INVARIANT: the places in an entity picture are those of client/InsectRenderer, both change together.
INVARIANT: no random numbers without a fixed seed, every run gives the same bytes.
"""
import math
import random

from floraart import CLEAR, ramp
from floramodels import CUTOUT, box, sheet

# o rim, d m l main color from shadow to light, s second color, v vein in the color of the rim
WINGS = {
    "wide": """
        .ooo....
        ossmoo..
        omllmmo.
        osllmvmo
        ommlvmmo
        .odmvmdo
        ..oodmdo
        .odmmmdo
        odmllmdo
        osmlmdo.
        .osmdo..
        ..ooo...""",
    "eyes": """
        ..oo....
        .ommoo..
        omssmmo.
        omsolmdo
        ommlmmdo
        .odmmmdo
        ..oddmdo
        .odmlmdo
        odsslmdo
        odsommo.
        .oddmo..
        ..ooo...""",
    "tail": """
        oo......
        omooo...
        omllmo..
        .omllmo.
        .osmlmdo
        ..odmmdo
        .odmlmdo
        odmllmo.
        ossmmo..
        .oodo...
        ..oo....
        ..o.....""",
    "round": """
        ..ooo...
        .osmmoo.
        omlllmdo
        omlsllmo
        .omllmdo
        ..odmmdo
        .odmlmdo
        odmllmdo
        odlsmdo.
        .odmdo..
        ..ooo...
        ........""",
    "band": """
        ..ooo...
        .osmmoo.
        osmmsdmo
        ommssdmo
        .ossmmdo
        ..odmmdo
        .odmmmdo
        odmmmmdo
        osssmdo.
        .osssd..
        ..ooo...
        ........""",
}
# Shape, rim, main and second color
LOOKS = {
    "monarch_butterfly": ("wide", "2a1410", "e87a1e", "fff4dc"),
    "blue_morpho": ("wide", "14142e", "2c7ae8", "cfeaff"),
    "swallowtail": ("tail", "1c1a18", "f0d04c", "4a78d8"),
    "cabbage_white": ("round", "9a988a", "efeddc", "4a4a48"),
    "brimstone_butterfly": ("round", "98962c", "e4dc38", "e8862a"),
    "peacock_butterfly": ("eyes", "3a1a1a", "b83a28", "6ab4f0"),
    "red_admiral": ("band", "17121a", "4a3434", "f0562a"),
    "malachite_butterfly": ("wide", "241a14", "54b862", "e0f6a4"),
    "sunset_butterfly": ("tail", "3a1436", "ee5288", "ffc04a"),
    "luna_moth": ("tail", "7a4a6a", "98e4ac", "f8e48a"),
    "ember_moth": ("eyes", "4a1c14", "ee8c34", "ffe49a"),
    "starry_moth": ("round", "1e1a4a", "4e4cb4", "f2f4ff"),
}
FLY = """
    ................
    .....rr..rr.....
    ....rRRddRRr....
    .....rrddrr.....
    ..k...dggd...k..
    ...k.dgGGgd.k...
    ....kdgGGgdk....
    ..wwwdggggdwww..
    .wWWWwdggdwWWWw.
    .wWwWwdggdwWwWw.
    wWWwWwdggdwWwWWw
    wWwWw.dggd.wWwWw
    .www.k.dd.k.www.
    ....k......k....
    ...k........k...
    ................"""
FLYCOLORS = {"r": "7a1420", "R": "d83a34", "d": "14161e", "g": "2a3440", "G": "4a6a70", "k": "1a1a1e", "w": "9ab0bc", "W": "d4e6ec"}
NET = """
    .........oooo...
    .......oowwwwoo.
    ......owwxwxwwbo
    .....owxwwwwxwbo
    ....owwwxwxwwwbo
    ....owxwwwwxwwbo
    ....owwxwxwwxbo.
    ....owwwwwwwbbo.
    .....owxwxbbbo..
    .....obbbbboo...
    ....obho.oo.....
    ...obho.........
    ..obho..........
    .obho...........
    obho............
    .oo............."""
NETCOLORS = {"o": "3a2414", "b": "7a4e26", "h": "b07a3c", "w": "e8ece4", "x": "a8b8b4"}
TRUFFLE = """
    ................
    ................
    ................
    .....oooo.......
    ...oohmmmooo....
    ..ohlhmmdmmmo...
    ..ohhmdmmmdmmo..
    .ohmmmmmhmmmdo..
    .omdmmhmmmmdddo.
    .ommmmmmdmmmddo.
    .odmmdmmmmddddo.
    ..oddmmmddddeo..
    ...ooddddeeoo...
    .....oooooo.....
    ................
    ................"""
TRUFFLECOLORS = {"o": "1e1218", "e": "2e1a20", "d": "40282a", "m": "5c3c34", "h": "7e5844", "l": "a88460"}


def paint(drawing, colors):
    table = {letter: bytes.fromhex(color) + b"\xff" for letter, color in colors.items()}
    table["."] = CLEAR
    return [[table[letter] for letter in line.strip()] for line in drawing.strip().splitlines()]


def wing(path):
    shape, rim, main, second = LOOKS[path]
    tones = [t[:3].hex() for t in ramp(main)]
    return paint(WINGS[shape], {"o": rim, "v": rim, "d": tones[1], "m": tones[2], "l": tones[3], "s": second})


def blank():
    return [[CLEAR] * 16 for _ in range(16)]


def put(picture, part, x, y):
    for j, row in enumerate(part):
        for i, dot in enumerate(row):
            if dot[3]:
                picture[y + j][x + i] = dot


def entity(path):
    """The unfolded picture for client/InsectRenderer."""
    picture = blank()
    if path == "fly":
        body, eyes, glass = ramp("33424c"), ramp("d83a34"), ramp("bcd2dc")
        for y in range(4):
            for x in range(6):
                picture[y][8 + x] = body[(1, 3, 2, 1)[y] if x % 2 else (1, 2, 1, 0)[y]]
        for y in range(4):
            for x in range(4):
                picture[8 + y][8 + x] = eyes[(3, 2, 1, 1)[y] if x != 1 else 1]
        for y in range(8):
            for x in range(4):
                if (x, y) not in ((0, 0), (0, 1), (0, 7), (3, 7), (0, 2)):
                    picture[y][3 + x] = glass[1 if x in (0, 3) or y == 4 or y == 7 else 3]
        for y in (10, 12, 14):
            for x in range(6):
                picture[y][x] = body[0]
        return picture
    put(picture, wing(path), 0, 0)
    rim = ramp(LOOKS[path][1], spread=0.8)
    for y in range(3):
        for x in range(8):
            picture[6 + y][8 + x] = rim[(3, 2, 1)[y] if x % 2 else (2, 1, 1)[y]]
    for x, y in ((0, 0), (1, 1), (1, 2), (2, 3), (4, 0), (3, 1), (3, 2)):
        picture[y][11 + x] = rim[2]
    return picture


def spread(path, open_=1.0):
    """The insect from above with both wings, open_ squeezes them towards the body."""
    if path == "fly":
        picture = paint(FLY, FLYCOLORS)
        if open_ < 1:
            for row in picture[7:13]:
                row[0:5], row[11:16] = [CLEAR, CLEAR, *row[0:3]], [*row[13:16], CLEAR, CLEAR]
        return picture
    picture, left = blank(), wing(path)
    for y, row in enumerate(left):
        for x in range(8):
            source = 7 - int((7 - x) / open_)
            if source >= 0 and row[source][3]:
                picture[y + 3][x] = picture[y + 3][15 - x] = row[source]
    rim = ramp(LOOKS[path][1], spread=0.8)
    for y in range(4, 13):
        picture[y][7], picture[y][8] = rim[3 if y % 2 else 2], rim[1]
    for x, y in ((7, 3), (6, 2), (5, 1), (4, 1)):
        picture[y][x] = picture[y][15 - x] = rim[2]
    return picture


def worm(phase):
    """A wriggling worm for the inventory."""
    picture, skin = blank(), ramp("d07a72")
    saddle, dark = ramp("e8a08c"), bytes.fromhex("5a2430") + b"\xff"
    dots = {}
    for step in range(53):
        x = 2 + step * 0.22
        y = 7.5 + math.sin(x * 0.75 + phase * math.pi / 2) * 2.6
        for part in (0, 1):
            dots[round(x), round(y) + part] = (saddle if 4.5 < x < 6.6 else skin)[3 - part * 2 if round(x) % 2 else 2 - part]
    for x, y in dots:
        for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            if (x + i, y + j) not in dots:
                picture[y + j][x + i] = dark
    for (x, y), tone in dots.items():
        picture[y][x] = tone
    return picture


def rings():
    """The picture of the worm entity, seven rings of two pixels."""
    picture, skin, saddle = blank(), ramp("cf776e"), ramp("eaa58f")
    for i in range(7):
        tones = saddle if i == 2 else skin
        for y in range(4):
            picture[y][i * 2] = tones[(3, 2, 1, 1)[y]]
            picture[y][i * 2 + 1] = tones[(2, 1, 1, 0)[y]]
    return picture


def soil():
    """Dark loose earth with crumbs and small holes, open at the edges so the block below shows."""
    dice, picture, earth = random.Random(91), blank(), ramp("4a3022")
    for y in range(16):
        for x in range(16):
            edge = min(x, y, 15 - x, 15 - y)
            if dice.random() < (0.42, 0.72, 0.9)[min(edge, 2)]:
                picture[y][x] = earth[dice.choice((0, 1, 1, 1, 2))]
    for _ in range(9):
        x, y = dice.randrange(1, 14), dice.randrange(1, 14)
        picture[y][x], picture[y][x + 1] = earth[3], earth[2]
        picture[y + 1][x], picture[y + 1][x + 1] = earth[1], earth[0]
    for x, y in ((4, 5), (11, 9), (6, 12)):
        # A burrow with the crumbs that were pushed out
        picture[y][x] = bytes.fromhex("160c0e") + b"\xff"
        picture[y - 1][x], picture[y][x - 1] = earth[3], earth[2]
    return picture


def glass():
    picture = blank()
    rim, shine = bytes.fromhex("a8ccd0") + b"\xff", bytes.fromhex("f0fcff") + b"\xff"
    for i in range(3, 13):
        picture[4][i] = picture[15][i] = rim
    for i in range(4, 16):
        picture[i][3] = picture[i][12] = rim
    for x, y in ((5, 9), (5, 8), (5, 7), (6, 6), (7, 5), (6, 7), (10, 12), (10, 13)):
        picture[y][x] = shine
    # The neck
    for i in range(5, 11):
        picture[0][i] = picture[2][i] = rim
    picture[1][5] = picture[1][10] = rim
    picture[1][6] = shine
    return picture


def stuff():
    """Cork, earth and a sprout for the jar."""
    dice, picture = random.Random(17), blank()
    cork, earth, green = ramp("b8864e"), ramp("5a3c28"), ramp("5a9a3c")
    for y in range(8):
        for x in range(8):
            picture[y][x] = cork[dice.choice((1, 2, 2, 3))]
    for y in range(8, 16):
        for x in range(16):
            picture[y][x] = green[dice.choice((1, 2, 3))] if y == 8 else earth[dice.choice((1, 1, 2, 3))]
    for x, y, tone in ((12, 7, 1), (12, 6, 1), (12, 5, 2), (11, 4, 3), (10, 4, 2), (13, 3, 3), (14, 2, 3), (14, 3, 2), (12, 4, 2), (12, 3, 1), (11, 2, 3),
                       (12, 2, 2)):
        picture[y][x] = green[tone]
    return picture


def pictures(insects):
    """Name, frames and ticks per frame, 0 for a still picture."""
    if {path for path, _ in insects} != set(LOOKS) | {"fly"}:
        raise ValueError("Insect.java and insectart.py differ")
    for path, order in insects:
        yield f"entity/{path}", [entity(path)], 0
        yield f"item/{path}", [spread(path)], 0
        beat = (1.0, 0.5) if path == "fly" else (1.0, 1.0, 0.8, 0.5, 0.3, 0.5, 0.8)
        yield f"block/jar_{path}", [spread(path, open_) for open_ in beat], 2 if path == "fly" else 3
    yield "entity/earthworm", [rings()], 0
    yield "entity/worm_soil", [soil()], 0
    # Plate, fork and food are colored by the code that draws them
    yield "entity/table", [[[b"\xff\xff\xff\xff"] * 16 for _ in range(16)]], 0
    yield "item/earthworm", [worm(phase) for phase in range(4)], 5
    yield "item/bug_net", [paint(NET, NETCOLORS)], 0
    yield "item/garden_truffle", [paint(TRUFFLE, TRUFFLECOLORS)], 0
    yield "block/insect_jar", [glass()], 0
    yield "block/insect_jar_inside", [stuff()], 0


def jar(insects):
    """Models and block states of the jar, 0 is the empty one."""
    side, top = ("glass", 3, 4, 13, 16), ("glass", 3, 4, 13, 14)
    neck, ring = ("glass", 5, 0, 11, 3), ("inside", 0, 0, 8, 8)
    base = [box([3, 0, 3], [13, 11, 13], side, top), box([5, 11, 5], [11, 13, 11], neck, neck),
            box([5.5, 12, 5.5], [10.5, 15, 10.5], ("inside", 1, 1, 6, 4), ring),
            box([3.2, 0.2, 3.2], [12.8, 2.2, 12.8], ("inside", 0, 8, 10, 10), ("inside", 0, 10, 10, 16))]
    base += [sheet([8, 2.2, 10.5], [13, 7.2, 10.5], ("inside", 9, 2, 15, 8), turn=([10.5, 2.2, 10.5], "y", angle)) for angle in (45, -45)]

    def model(extra, **more):
        return {"parent": "minecraft:block/block", "ambientocclusion": False, "render_type": CUTOUT,
                "textures": {"particle": "chloris:block/insect_jar", "glass": "chloris:block/insect_jar", "inside": "chloris:block/insect_jar_inside", **more},
                "elements": base + extra}
    yield "models/block/insect_jar.json", model([])
    variants = {"insect=0": {"model": "chloris:block/insect_jar"}}
    for i, (path, order) in enumerate(insects, 1):
        size, y = (4, 5) if path == "fly" else (7.4, 3.2)
        plane = sheet([8 - size / 2, y, 7.6], [8 + size / 2, y + size, 7.6], ("insect", 0, 0, 16, 16), turn=([8, y, 7.6], "x", -22.5))
        yield f"models/block/insect_jar_{path}.json", model([plane], insect=f"chloris:block/jar_{path}")
        variants[f"insect={i}"] = {"model": f"chloris:block/insect_jar_{path}"}
    yield "blockstates/insect_jar.json", {"variants": variants}
    yield "models/item/insect_jar.json", {"parent": "chloris:block/insect_jar"}
    yield "items/insect_jar.json", {"model": {"type": "minecraft:model", "model": "chloris:item/insect_jar"}}
