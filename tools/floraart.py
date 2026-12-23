# Chloris
# woldan wno91x xafterman xaeonn
# Copyright 2026. All rights reserved.
"""The pictures of the plants: small drawn stamps of blossoms and leaves, and how each plant is put together.

In: nothing. Out: pictures(), the name of every texture with its frames of 16x16 RGBA pixels.
A stamp is drawn in tones: 0 to 4 is the main color from shadow to light, a to e the second color, s to w the green.
INVARIANT: shadows turn towards blue and lights towards yellow, that is done in ramp and nowhere else.
INVARIANT: no random numbers without a fixed seed, every run gives the same bytes.
"""
import colorsys
import random

CLEAR = bytes(4)


def ramp(color, steps=5, spread=1.0):
    """Five tones around a color. The dark ones are colder and fuller, the light ones warmer and paler."""
    r, g, b = (int(color[i:i + 2], 16) / 255 for i in (0, 2, 4))
    h, s, v = colorsys.rgb_to_hsv(r, g, b)
    tones = []
    for i in range(steps):
        k = (i - 2) * spread
        goal = 0.70 if k < 0 else 0.14
        turn = (goal - h + 0.5) % 1 - 0.5
        hue = (h + max(-0.028, min(0.028, turn)) * abs(k)) % 1
        full = min(1, max(0, s * (1 + (0.10 * -k if k < 0 else -0.24 * k)) + (0.06 * -k if k < 0 and s > 0.02 else 0)))
        lit = min(1, max(0, v * (1 + 0.24 * k) if k < 0 else v + (1 - v) * 0.42 * k))
        tones.append(bytes(round(c * 255) for c in colorsys.hsv_to_rgb(hue, full, lit)) + b"\xff")
    return tones


GREEN = "4f8a3a"
LEANING = ("blade", "blade5", "fern", "oval", "oval6")
STAMPS = {
    # -------------------------------------------------- blossoms
    "daisy": """
        ..3.4..
        .43434.
        3.4e4.3
        .3edc4.
        2.3c3.3
        .23232.
        ..2.1..""",
    "daisy5": """
        .4.3.
        43e34
        .ecd.
        32c23
        .2.1.""",
    "rose": """
        ..2343..
        .234432.
        23431243
        12302132
        01231231
        .012321.
        ..0110..""",
    "rosebud": """
        .23.
        1342
        1231
        .01.""",
    "dahlia": """
        ...3.3...
        .3.343.3.
        ..34243..
        3343e3433
        .424e d24.
        3233d3323
        ..22322..
        .2.121.2.
        ...1.1...""".replace(" d", "d"),
    "pompon": """
        ..343..
        .34243.
        3423432
        2343231
        1232321
        .12121.
        ..010..""",
    "bell": """
        ..tu.
        .123.
        .234.
        12334
        12343
        1.2.3""",
    "bell3": """
        .t.
        123
        134
        2.3""",
    "heart": """
        .tt..
        12.23
        23344
        12343
        .123.
        ..e..
        ..d..""",
    "heart3": """
        .t.
        1.3
        234
        .3.
        .e.""",
    "violet": """
        .23.34.
        1234344
        .12d43.
        .23e34.
        1234233
        .1123..""",
    "gentian": """
        .3...4.
        2342344
        .23d43.
        .12e32.
        ..123..
        ..012..
        ...1...""",
    "star": """
        ...4...
        .3.4.3.
        ..343..
        2434e44
        ..2d3..
        .2.3.2.
        ...2...""",
    "star5": """
        ..4..
        .343.
        34e43
        .2d2.
        2...2""",
    "edelweiss": """
        ...4...
        .4.3.4.
        ..3e3..
        43edd34
        ..2c2..
        .3.2.3.
        ...2...""",
    "snowdrop": """
        .tu.
        .24.
        2344
        1343
        1v3v
        .2.3""",
    "iris": """
        ...3...
        .2.34..
        .1234.4
        3.123.3
        43e2e34
        321e123
        2..d..2
        ...2...""",
    "orchid": """
        ...34....
        .3.33.34.
        2343.3434
        .22343 32.
        ...ae d...
        ..2dce3..
        ..12c32..
        ...121...""".replace("343 3", "3433").replace("ae d", "aed"),
    "lily": """
        3.....4
        23.4.34
        .23434.
        ..2e3..
        ..1d2..
        .d.1.d.""",
    "flamelily": """
        4..4..4
        e3.e.3e
        .e3e3e.
        ..232..
        d.121.d
        .d.1.d.
        ...d...""",
    "starrose": """
        ..3.3..
        .24342.
        3344433
        .24e42.
        123d321
        .12.21.
        ..1.1..""",
    "flame": """
        ...e...
        ..e4e..
        .e.e4..
        .4343e.
        e34d43e
        234ed32
        .23232.
        ..121..""",
    "moonopen": """
        ....4....
        .4..34..4
        .34.4.43.
        ..343434.
        44.3ed3.4
        .3434d434
        ..23.4.2.
        .32..3.3.
        ....2....""",
    "moonbud": """
        ..3..
        .234.
        .134.
        .123.
        tt2uu
        .stu.""",
    "abyss": """
        .3.....4.
        .23.4.34.
        ..23434..
        3.12e43.4
        .223ee33.
        ..1ded2..
        .11.2.12.
        .1..1..1.""",
    "frost": """
        ...4...
        4..3..4
        .4.4.4.
        ..343..
        434e434
        ..343..
        .3.4.3.
        3..3..3
        ...3...""",
    "dewstar": """
        ...4...
        ...4...
        ..3e3..
        44eee44
        ..3e3..
        ...3...
        ...3...""",
    "heather": """
        .3.
        343
        232
        .3.
        341
        232
        .2.""",
    "thrift": """
        ..343..
        .34433.
        2343432
        1232321
        .1121..
        ..tu...""",
    "cluster": """
        .34.
        3443
        2e32
        .21.""",
    "clusterbig": """
        ..34.343..
        .3443e4432
        23e3234e31
        .1234312d.
        ..23e3321.
        .12.121.1.""",
    # -------------------------------------------------- leaves
    "blade": """
        ...v
        ..uv
        ..u.
        .tu.
        .t..
        st..
        s...""",
    "blade5": """
        ..v
        .uv
        .u.
        tu.
        s..""",
    "oval": """
        ..uv.
        .uvvw
        tuuv.
        .tt..""",
    "oval6": """
        ...uv.
        .uuvvw
        tuvuv.
        stttu.
        .ss...""",
    "round": """
        .uv.
        tuvw
        stuv
        .st.""",
    "strap": """
        .uvw.
        uv..v
        t...u
        t....
        s....""",
    "holly": """
        .v.v..
        uvwvv.
        tuuvuw
        .ttu..
        .s.s..""",
    "fern": """
        .....v
        .v.vu.
        ..uvv.
        .tuu.v
        tst.u.
        .st...
        s.....""",
    "sprig": """
        .v.
        u.v
        .u.
        t.u
        .t.""",
    "ground": """
        ...v..v...
        .v.uv.u.v.
        .uvtuvtuu.
        ..uttsuut.
        ...tsst...""",
    "silver": """
        ..w.
        .vw.
        uv..
        tu..
        .t..""",
}


def rows(drawing):
    lines = [line.strip().replace(" ", "") for line in drawing.strip().splitlines()]
    return lines


class Picture:
    """One 16x16 picture that is built from the back to the front."""

    def __init__(self, main="ffffff", second="f4c542", green=GREEN, width=16, height=16):
        self.width, self.height = width, height
        self.dots = [[CLEAR] * width for _ in range(height)]
        self.colors(main, second, green)

    def colors(self, main=None, second=None, green=None):
        if main:
            self.main = ramp(main)
        if second:
            self.second = ramp(second)
        if green:
            self.green = ramp(green)
        return self

    def tone(self, letter):
        if letter in "01234":
            return self.main[int(letter)]
        if letter in "abcde":
            return self.second["abcde".index(letter)]
        return self.green["stuvw".index(letter)]

    def dot(self, x, y, letter):
        if 0 <= x < self.width and 0 <= y < self.height and letter != ".":
            self.dots[y][x] = self.tone(letter)
        return self

    def stamp(self, name, x, y, flip=False, low=False):
        """x and y are the middle of the stamp, low hangs it upside down."""
        if name in LEANING:
            # Drawn with the root at the lower left. The left side of a plant gets the mirrored leaf.
            flip = not flip
            if name.startswith("blade") and x != 8:
                x += 1 if x < 8 else -1
        lines = rows(STAMPS[name] if name in STAMPS else name)
        wide = max(map(len, lines))
        lines = [line.ljust(wide, ".") for line in lines]
        if flip:
            lines = [line[::-1] for line in lines]
        if low:
            lines = lines[::-1]
        for j, line in enumerate(lines):
            for i, letter in enumerate(line):
                self.dot(x - wide // 2 + i, y - len(lines) // 2 + j, letter)
        return self

    def stem(self, *points, tones="tuut"):
        """A line through the points, its tone changes along the way so that it looks round."""
        n = 0
        for (x0, y0), (x1, y1) in zip(points, points[1:]):
            count = max(abs(x1 - x0), abs(y1 - y0), 1)
            for i in range(count + 1):
                self.dot(round(x0 + (x1 - x0) * i / count), round(y0 + (y1 - y0) * i / count), tones[n % len(tones)])
                n += 1
        return self

    def stems(self, *all_, tones="tuut"):
        for points in all_:
            self.stem(*points, tones=tones)
        return self

    def all(self, name, *places):
        for place in places:
            self.stamp(name, *place)
        return self

    def frames(self):
        return [self.dots]


def dimmed(dots, wanted, factor):
    """The same picture with the wanted colors brighter or darker, for glow and glistening."""
    return [[bytes(min(255, round(c * factor)) for c in p[:3]) + p[3:] if p in wanted else p for p in line] for line in dots]


def clear(dots, alpha):
    return [[p[:3] + bytes([alpha]) if p[3] else p for p in line] for line in dots]


def pulse(picture, tones, factors):
    return [dimmed(picture.dots, set(tones), f) for f in factors]


def flowers():
    """Plants with a single picture."""
    P = Picture
    yield "bluebell", P("5566d8", green="3f7f3c").all("blade", (3, 12), (12, 12, True), (6, 12, True)).stems(
        [(8, 15), (8, 5), (6, 2), (4, 2)], [(10, 15), (11, 9), (13, 7)]).all("bell", (4, 5), (9, 7, True)).all("bell3", (12, 9), (6, 10), (7, 3))
    yield "bleeding_heart", P("dc4a7a", "fff0f2", "4c8a45").all("oval6", (4, 12), (12, 13, True)).all("oval", (9, 10)).stem(
        (7, 15), (6, 8), (5, 4), (8, 2), (12, 3), (14, 5)).all("heart3", (6, 5), (13, 8)).stamp("heart", 10, 7)
    yield "camellia", P("e2577e", "f8d25c", "2f6b3a").stems([(8, 15), (8, 9)], [(8, 13), (4, 9)], [(8, 12), (12, 8)]).all(
        "holly", (3, 11), (12, 12, True), (8, 13)).all("oval", (13, 6), (2, 6, True), (8, 3)).all("rose", (6, 7), (11, 5)).stamp("rosebud", 4, 3)
    for name, main, second in (("crimson_dahlia", "c22846", "f2a03c"), ("golden_dahlia", "f0a828", "b8521e")):
        yield name, P(main, second, "437a38").stems([(8, 15), (8, 7)], [(8, 13), (12, 10)]).all("oval6", (4, 12), (12, 13, True)).stamp(
            "dahlia", 7, 5).stamp("rosebud", 13, 9)
    yield "hibiscus", P("e23a4e", "fbe07a", "3a7f3c").stems([(8, 15), (8, 8)], [(8, 13), (4, 9)], [(8, 12), (12, 10)]).all(
        "holly", (3, 12), (12, 13, True), (8, 14)).all("oval", (13, 7), (2, 7, True)).stamp(
        ".34.44.\n3344433\n3321443\n.21123.\n3320233\n3433342\n.32.32.", 8, 5).stamp("...e\n..dd\n.c..", 10, 4).stamp("rosebud", 4, 9).stamp("rosebud", 13, 10)
    yield "marigold", P("f08a1e", "7a3412", "4f8a34").stems([(8, 15), (7, 7)], [(8, 14), (12, 9)]).all("fern", (4, 12), (11, 13, True)).stamp(
        "pompon", 6, 5).stamp("cluster", 12, 8)
    yield "wild_chamomile", P("eef0f2", "f2b824", "5f9a44").stems([(7, 15), (5, 5)], [(8, 15), (11, 7)], [(7, 13), (8, 11)]).all(
        "fern", (3, 13), (12, 13, True)).stamp("daisy", 5, 4).stamp("daisy5", 11, 7).stamp("daisy5", 8, 11)
    yield "jasmine", P("f3f1ea", "f0d068", "3d7a40").stems([(8, 15), (7, 8), (4, 3)], [(8, 12), (12, 6)]).all(
        "oval", (4, 12), (12, 13, True), (10, 10), (5, 8, True), (13, 8, True), (8, 4)).all("star5", (4, 4), (11, 5), (8, 9), (3, 10), (13, 11))
    yield "lily_of_the_shadow", P("8a7fb8", "e8dcff", "2f5548").all("blade", (3, 11), (12, 11, True)).all("blade5", (6, 13), (10, 13, True)).stem(
        (8, 15), (8, 6), (6, 2), (3, 2)).all("bell3", (3, 4), (5, 7), (10, 6), (10, 10), (6, 3))
    yield "black_rose", P("4a2238", "8a2a4a", "2e4a34").stems([(8, 15), (8, 7)], [(8, 12), (12, 9)]).all("holly", (4, 11), (11, 13, True)).stamp(
        "rose", 8, 5).stamp("rosebud", 13, 8).all("a", (8, 9), (9, 13))
    yield "woodland_violet", P("7a4cc8", "f6d860", "3f7d3a").stems([(7, 15), (5, 8)], [(8, 15), (11, 9)]).all(
        "round", (3, 13), (12, 13, True), (8, 14)).stamp("violet", 5, 7).stamp("violet", 11, 9, True)
    yield "autumn_heather", P("c0609a", "e8a8c8", "5c6b3a").stems([(6, 15), (4, 4)], [(8, 15), (8, 2)], [(9, 15), (12, 5)]).all(
        "sprig", (4, 13), (11, 13, True), (8, 13)).all("heather", (4, 5), (8, 4), (12, 6), (6, 9), (10, 10))
    yield "fern_blossom", P("f4e6a0", "e8884a", "3f8a42").all("fern", (3, 11), (13, 11, True), (5, 6), (11, 6, True)).all(
        "blade", (7, 11), (9, 12, True)).stem((8, 15), (8, 5)).stamp("star", 8, 4).all("daisy5", (4, 9), (12, 10))
    yield "edelweiss", P("eceae0", "e6c65a", "8aa088").stems([(8, 15), (6, 7)], [(8, 14), (11, 9)]).all(
        "silver", (4, 13, True), (11, 13), (7, 12, True)).stamp("edelweiss", 6, 6).stamp("daisy5", 12, 9)
    yield "alpine_gentian", P("2f56d8", "f4f2c8", "3f7a48").stems([(7, 15), (5, 9)], [(8, 15), (11, 10)]).all(
        "oval", (4, 14), (12, 14, True), (8, 13)).stamp("gentian", 5, 7).stamp("gentian", 11, 9, True)
    yield "snowdrop", P("eef4f8", green="4c8f56").all("blade", (4, 12), (12, 12, True), (8, 13)).stems(
        [(7, 15), (6, 6), (4, 5)], [(9, 15), (10, 4), (12, 4)]).all("snowdrop", (4, 8), (12, 7, True))
    yield "desert_rose", P("ea5f86", "fbe3b0", "6a8a4a").stems([(7, 15), (5, 8)], [(8, 15), (9, 6)], [(9, 14), (12, 10)], [(8, 14), (7, 14)]).all(
        "oval", (4, 11), (12, 13, True), (7, 9)).all("starrose", (9, 5), (4, 8)).stamp("daisy5", 12, 10)
    yield "sun_marigold", P("f8c224", "8a4a1a", "7a8a3c").stems([(8, 15), (8, 7)], [(8, 13), (12, 10)]).all(
        "silver", (5, 13, True), (11, 14)).stamp("daisy", 8, 5).stamp("daisy5", 12, 10).stamp("daisy5", 4, 11)
    yield "savanna_flame_lily", P("e0402a", "f8c838", "5f8a38").all("blade", (4, 12), (12, 12, True)).stems(
        [(8, 15), (8, 7)], [(8, 13), (12, 9)]).stamp("flamelily", 7, 5).stamp("lily", 12, 8)
    yield "marsh_iris", P("6a58cc", "f6cf4a", "46803e").all("blade", (3, 11), (13, 11, True), (5, 12), (11, 12, True)).stem(
        (8, 15), (8, 6)).stamp("iris", 8, 5).stamp("rosebud", 11, 9)
    yield "sea_thrift", P("ee86b0", "fbd0de", "6a9a6a").all("ground", (7, 14)).stems([(6, 13), (4, 6)], [(8, 13), (10, 4)], [(9, 13), (13, 9)]).stamp(
        "thrift", 4, 6).stamp("thrift", 10, 4).stamp("cluster", 13, 9)
    yield "starlight_dewdrop", P("f6ecc0", "ffffff", "3a6a78").all("blade5", (4, 13), (12, 13, True)).stems(
        [(8, 15), (8, 6), (7, 4)], [(8, 13), (12, 10)], [(8, 14), (4, 10)]).stamp("dewstar", 7, 4).all("daisy5", (12, 9), (4, 9))
    yield "void_orchid", P("8a2fd0", "ff9cf4", "3c2f5a").all("blade", (4, 12), (12, 12, True)).stem((7, 15), (8, 9), (7, 5)).stamp(
        "orchid", 8, 5).stamp("bell3", 12, 10).stamp("bell3", 4, 10)
    yield "royal_indigo_rose", P("3b36b4", "f4d060", "2f6a44").stems([(8, 15), (8, 7)], [(8, 12), (12, 9)]).all(
        "holly", (4, 11), (11, 13, True)).stamp("rose", 8, 5).stamp("rosebud", 13, 8).all("d", (6, 3), (9, 5), (7, 6), (11, 4))
    yield "solaris_orchid", P("f59a22", "fff0a0", "5a8a30").all("blade", (4, 12), (12, 12, True)).stem((8, 15), (9, 9), (7, 5)).stamp(
        "orchid", 7, 5).stamp("daisy5", 12, 9).stamp("rosebud", 4, 10)


def animated():
    """Pictures that glow or glisten: name, frames and ticks per frame."""
    P = Picture
    slow = [1.0, 1.06, 1.14, 1.2, 1.14, 1.06]
    p = P("c8ddf2", "8ff0ff", "3f6a62").all("blade", (4, 12), (12, 12, True)).stem((8, 15), (8, 8)).stamp("moonopen", 8, 5)
    yield "moonbloom_open", pulse(p, p.second + p.main[3:], slow), 8
    p = P("e9e4f6", "f6c8e0", "7aa08a").all("round", (4, 14), (12, 14, True)).stem((7, 15), (9, 9), (7, 4)).stamp("orchid", 7, 5).stamp("daisy5", 12, 9)
    yield "ghost_orchid", [clear(f, 196) for f in pulse(p, p.main, [1.0, 1.02, 1.04, 1.02])], 12
    p = P("9fdcf4", "ffffff", "4a8a8a").all("blade5", (4, 13), (12, 13, True), (7, 13)).stems([(8, 15), (8, 7)], [(8, 13), (12, 11)]).stamp(
        "frost", 8, 5).stamp("daisy5", 12, 11)
    sparkle = []
    for spots in ((), ((8, 1),), ((4, 5), (12, 11)), ((8, 5),), ((11, 5), (8, 9)), ()):
        frame = [line[:] for line in p.dots]
        for x, y in spots:
            frame[y][x] = b"\xff\xff\xff\xff"
        sparkle.append(frame)
    yield "frost_petal", sparkle, 6
    p = P("5a2fa8", "e86cff", "24344e").all("blade", (4, 12), (12, 12, True)).stem((8, 15), (8, 8)).stamp("abyss", 8, 5).stamp("bell3", 12, 11)
    yield "abyssal_blossom", pulse(p, p.second + p.main[4:], slow), 7
    p = P("d8401e", "ffc03c", "5a2430").all("blade5", (4, 13), (12, 13, True)).stems([(8, 15), (8, 9)], [(8, 14), (12, 11)]).stamp(
        "flame", 8, 5).stamp("rosebud", 12, 10).all("d", (4, 11), (12, 13))
    yield "cinder_bloom", pulse(p, p.second, [1.0, 1.1, 0.96, 1.16, 1.04, 0.92]), 4
    # Sundew: the drops are the light tones of the second color, they glisten one after another
    for resin in range(4):
        p = P("c83a4a", "ff8fa4", "5c8a36")
        p.stem((8, 15), (8, 4), (10, 2)).all("ground", (8, 14))
        # Spoon shaped leaves with a drop on every hair around them
        tips = [(3, 8), (13, 7), (5, 3), (2, 13), (14, 12)]
        for x, y in tips:
            p.stem((8, 14), (x, y + 1), tones="tuuv").stamp("232\n343\n121", x, y)
        drops = [(x + dx, y + dy) for x, y in tips for dx, dy in ((-2, -2), (0, -2), (2, -1), (-2, 0), (2, 1), (-1, 2))]
        random.Random(7).shuffle(drops)
        drops = drops[:6 + resin * 8]
        for x, y in drops:
            p.dot(x, y, "d")
        p.stamp("daisy5", 10, 2)
        frames = []
        for i in range(4):
            frame = [line[:] for line in p.dots]
            for n, (x, y) in enumerate(drops):
                if n % 4 == i and 0 <= x < 16 and 0 <= y < 16:
                    frame[y][x] = b"\xff\xf4\xe8\xff"
            frames.append(frame)
        yield f"sundew_{resin}", frames, 5
    # The nectar in the pitchers, a slow swirl
    p = P("d99a2e", "ffe08a")
    frames = []
    for i in range(4):
        for y in range(16):
            for x in range(16):
                p.dot(x, y, "12321232"[(x + (y >> 1) + (y * y + i * 4) // 5 + i * 2) % 8])
        frames.append([line[:] for line in p.dots])
    yield "pitcher_plant_fluid", frames, 10
    # Lantern of the amber lantern flower: ribs and a warm core
    p = P("f0a030", "ffe88a", "5a7a2c")
    for y in range(16):
        for x in range(16):
            rib = x % 4 == 0
            core = abs(y - 9) < 5
            p.dot(x, y, ("1" if y > 13 or y < 3 else "2") if rib else ("e" if core and x % 4 == 2 else "d" if core else "3"))
    yield "amber_lantern_bulb", pulse(p, p.second, slow), 6


def staged():
    """Plants with several pictures, parts of models and the flat icons of the models."""
    P = Picture
    for age in range(2):
        p = P("8f6ad0", "c9a7f0", "6f9468").all("silver", (4, 13, True), (12, 13), (8, 13)).stems([(6, 15), (4, 9)], [(8, 15), (8, 8)], [(9, 15), (12, 9)])
        if age:
            p.all("heather", (4, 6), (8, 5), (12, 6)).all("3", (4, 1), (8, 0), (12, 1)).all("sprig", (6, 12), (10, 12))
        else:
            p.all("sprig", (4, 10), (8, 10), (12, 10))
        yield f"lavender_{age}", p
    for name, main in (("blue_hydrangea", "5f86e0"), ("pink_hydrangea", "ec7fae"), ("white_hydrangea", "e6ece6")):
        yield name, P(main, "f8f4d8", "3f7f42").stems([(8, 15), (8, 7)], [(8, 13), (4, 9)], [(8, 13), (12, 9)]).all(
            "oval6", (3, 13), (13, 13, True)).all("oval", (8, 12), (2, 9, True), (14, 9)).all("clusterbig", (8, 4), (4, 8), (11, 8)).stamp("cluster", 8, 9)
    # The prism hydrangea has every color in one head
    p = P("5f86e0", "fffbe0", "3f7f52").stems([(8, 15), (8, 7)], [(8, 13), (4, 9)], [(8, 13), (12, 9)]).all(
        "oval6", (3, 13), (13, 13, True)).all("oval", (8, 12), (2, 9, True), (14, 9))
    for color, places in (("6f7df0", [(4, 3), (9, 9)]), ("e070d0", [(11, 3), (3, 7)]), ("ff8a90", [(13, 7), (6, 10)]), ("ffc860", [(8, 2), (12, 10)]),
                          ("70dcb8", [(6, 6), (10, 6)])):
        p.colors(color).all("cluster", *places)
    yield "prism_hydrangea", p
    p = P("d070c0", "fbe0ee", "4c8a45").all("oval6", (4, 13), (12, 14, True), (4, 8), (12, 9, True)).stem((8, 15), (8, 0)).stamp("bell", 11, 3).stamp("bell", 5, 4, True)
    yield "foxglove_bottom", p
    p = P("d070c0", "fbe0ee", "4c8a45").stem((8, 15), (8, 2)).all("bell", (11, 13), (4, 11, True), (11, 8), (5, 6, True)).all(
        "bell3", (10, 4), (7, 3)).all("rosebud", (8, 1)).all("a", (11, 14), (5, 12), (11, 9))
    yield "foxglove_top", p
    p = P("7a4a26", "a8743c", "4c8440").all("blade", (3, 11), (13, 11, True), (5, 5), (11, 4, True)).stems([(4, 15), (3, 4), (4, 0)], [(8, 15), (8, 0)], [(12, 15), (12, 2)])
    yield "cattail_bottom", p
    p = P("7a4a26", "a8743c", "4c8440").stems([(8, 15), (8, 1)], [(4, 15), (5, 9)], [(12, 15), (11, 7)]).all("blade", (3, 12), (13, 12, True)).stamp(
        "123\n134\n123\n134\n123\n123\n012", 8, 6).stamp("12\n13\n12\n12\n01", 12, 9)
    yield "cattail_top", p
    p = P("e8efe4", green="4a9440")
    leaf4 = ".vw.vw.\nvwvuvwv\nuvutuvu\n.ututu.\nvutsuuv\nuvu.uvu\n.uv.uv."
    p.all(leaf4, (4, 4), (12, 5), (7, 11), (14, 13)).all(".vw.\nvuvw\nuttu\n.uu.", (1, 9), (9, 1), (3, 14), (12, 10), (8, 6), (0, 1))
    p.all("daisy5", (8, 6), (2, 10))
    yield "four_leaf_clover", p
    for name, main, second in (("purple_wisteria", "9a72dc", "d8c0ff"), ("white_wisteria", "ece9f4", "fbf4c8"), ("pink_wisteria", "ee94bc", "ffdce8")):
        for tip in (False, True):
            p = P(main, second, "5f9444")
            for n, (x, top, bottom) in enumerate(((3, 0, 15 if not tip else 8), (8, 0, 15 if not tip else 14), (13, 0, 15 if not tip else 11))):
                p.stem((x, top), (x, bottom), tones="stts")
                for y in range(top + (n % 2), bottom + 1):
                    # Whorls of petals, wide and narrow in turn, that taper towards the end of the bloom
                    left = bottom - y if tip else 9
                    wide = 0 if left < 2 else 1 if left < 5 or (y + n * 2) % 4 == 3 else 2
                    for dx in range(-wide, wide + 1):
                        if abs(dx) == 2 and (y + n) % 2:
                            continue
                        p.dot(x + dx, y, "43321"[dx + 2] if (y + n) % 4 else "3e210"[dx + 2])
            if not tip:
                p.all("oval", (5, 2), (11, 3, True), (14, 9), (1, 11, True), (10, 13))
            yield name + ("_tip" if tip else ""), p
    p = P("f6f2ee", "f2c84a", "3b7a3a")
    p.stems([(3, 0), (4, 6), (2, 15)], [(10, 0), (8, 8), (11, 15)], [(4, 6), (8, 8)], [(9, 4), (14, 9)])
    ivy = ".v.v.\nuvwvu\n.uvu.\n.tut.\n..s.."
    p.all(ivy, (3, 3), (10, 2), (7, 7), (13, 7), (3, 10), (10, 12), (14, 13), (6, 14), (14, 2)).all("star5", (6, 4), (12, 10), (4, 13))
    yield "flowering_ivy", p
    yield "moonbloom_closed", P("a9b8cc", "8ff0ff", "3f6a62").all("blade", (4, 12), (12, 12, True)).stem((8, 15), (8, 7)).stamp("moonbud", 8, 5).all("sprig", (6, 11))
    pad = "..tuut..\n.tvvvut.\ntvwvvuus\ntvvvvuus\ntvvvuuts\nsuvvuuts\n.suuuts.\n..stts.."
    small = ".tuut.\ntvwvus\ntvvvus\ntvvuts\nsuuuts\n.stts."
    p = P("f4c23a", "f4f0d8", "5a9a4e").stamp(pad, 8, 12).stamp(small, 12, 6).stamp(small, 4, 7, True)
    for x, y in ((6, 10), (9, 12), (7, 14), (10, 9), (3, 6), (5, 8), (11, 5), (13, 7)):
        p.dot(x, y, "e")
    p.all("4.3\n343\n.2.", (3, 3), (12, 2), (8, 7), (15, 4))
    yield "prickly_pear_0", p
    for folded in (False, True):
        p = P("ee8ac8", "fbd6f0", "58964a").stems([(8, 15), (8, 6)], [(8, 13), (3, 9)], [(8, 12), (13, 8)], [(8, 9), (4, 4)], [(8, 8), (12, 3)])
        if folded:
            p.all("v.\nuv\n.u\n.t", (3, 9), (4, 4)).all("v.\nuv\n.u\n.t", (13, 8, True), (12, 3, True)).stamp("rosebud", 8, 5)
        else:
            frond = ".v.v.v\nv.v.v.\n.tututu\nu.u.u.\n.u.u.u"
            p.all(frond, (3, 10, True), (4, 4, True), (13, 9), (12, 3)).stamp(".4.4.\n43e34\n3ede3\n4e3e4\n.3.3.", 8, 6)
        yield "touch_me_not" + ("_folded" if folded else ""), p
    for loaded in (True, False):
        p = P("ffc648", "ff9cc4", "568a40").all("oval6", (4, 13), (12, 14, True)).stem((8, 15), (8, 9))
        if loaded:
            ball = "..4.d.4..\n.434e343.\n43e34d434\n.3434343.\nd43d3e34d\n.2343233.\n32d2321d2\n.1232321.\n..1.c.1.."
            p.stamp(ball, 8, 5)
        else:
            p.stamp(".1.\n121\n010", 8, 7).all("2", (6, 5), (10, 5), (8, 4))
        yield "pollen_puff" + ("" if loaded else "_empty"), p
    # -------------------------------------------------- pieces of models
    # Skin of the prickly pear with its spines, light from the upper left
    p = P("f4c23a", "f4f0d8", "5a9a4e")
    for y in range(16):
        for x in range(16):
            light = x + y * 1.3 + (x * 5 + y * 3) % 4 * 0.8
            p.dot(x, y, "w" if light < 8 else "v" if light < 19 else "u" if light < 30 else "t")
    for y in range(2, 16, 4):
        for x in range(2 + y % 8 // 2, 16, 4):
            p.dot(x, y, "e").dot(x + 1, y + 1, "s")
    yield "prickly_pear_pad", p
    # Flower, bud and fruit on top of it, 8 by 8 each
    p = P()
    for x0, y0, main in ((0, 0, "f8c83c"), (8, 0, "86b84c"), (0, 8, "d8325a")):
        p.colors(main, "fff0c0")
        for y in range(8):
            for x in range(8):
                p.dot(x0 + x, y0 + y, "e" if y == 0 and x % 2 and x0 == 0 else "43332221"[min(7, (x + y) // 2 + (x * y) % 2)])
    yield "prickly_pear_tip", p
    for name, main, second in (("golden_lotus", "f6c33c", "fff2b0"), ("pink_water_lily", "f08cb4", "fbe27a"), ("gilded_lotus", "ffd76a", "ffffff")):
        p = P(main, second, "3f8a48" if name != "gilded_lotus" else "4a9a7a")
        for y in range(16):
            for x in range(16):
                dx, dy = x - 7.5, y - 7.5
                r = (dx * dx + dy * dy) ** 0.5
                notch = dx > 0 and abs(dy) < dx * 0.28
                if r < 7.9 and not notch:
                    vein = min(abs(dx), abs(dy), abs(abs(dx) - abs(dy))) < 0.6
                    p.dot(x, y, "s" if r > 7.2 and dx + dy > 0 else "t" if r > 7.0 else "w" if vein and dx + dy < 0 else "v" if vein or dx + dy < -5 else "u")
        yield name + "_pad", p
        p = P(main, second)
        p.stamp("...4....\n..343...\n.23443..\n.23434..\n1234343.\n1233432.\n.123321.\n..1221..", 4, 4)
        p.stamp("..4..\n.343.\n.234.\n12343\n.121.", 11, 3)
        for x in range(8, 16):
            for y in range(8, 16):
                p.dot(x, y, "ded" "cde"[(x * 3 + y * 5) % 3] if (x + y) % 3 else "e")
        yield name + "_petal", p
        yield name, P(main, second, "3f8a48").stamp(".tuuuuuuuut.\ntuvvvvvvvvut\n.sttuuuutts.", 8, 13).stamp(
            "......4......\n..3..343..4..\n.343.343.343.\n.234342343 43.\n3.23434434.4\n343.2ded34343\n.2343ede4343.\n..12343432..".replace(" ", ""), 8, 7)
    p = P("e2452c", "f8c832", "3f8a3c")
    for y in range(16):
        for x in range(16):
            edge = y - x * 0.5
            if 1 <= edge <= 8 - abs(x - 6) * 0.35 and x < 15:
                p.dot(x, y, "e" if edge < 2 else "d" if x > 12 else "4" if edge < 3 else "3" if edge < 5 else "2" if edge < 6.5 else "1")
    yield "sunburst_heliconia_bract", p
    yield "sunburst_heliconia_bottom", P("e2452c", "f8c832", "3f8a3c").stem((8, 15), (8, 0)).stem((9, 15), (9, 0), tones="sst").all(
        "..vw..\n.uvvw.\n.uvvw.\ntuvuvv\ntuvuvv\ntuuuvv\ntuvuvu\n.tuvu.\n.tuuu.\n..tu..\n..tt..\n...t..", (4, 7), (13, 9, True))
    yield "sunburst_heliconia_top", P("e2452c", "f8c832", "3f8a3c").stem((8, 15), (8, 0), tones="1212").stem((9, 15), (9, 3), tones="0101").stamp("3\n4\n3", 8, 1)
    yield "sunburst_heliconia", P("e2452c", "f8c832", "3f8a3c").stem((8, 15), (8, 1), tones="1212").all(
        "e4....\n.3444.\n.23343\n..123.", (11, 4), (12, 8), (11, 12)).all("e4....\n.3444.\n.23343\n..123.", (4, 2, True), (4, 6, True), (4, 10, True)).all("oval6", (4, 14), (12, 15, True))
    p = P("c22f4a", "f6d0a8", "5fa040")
    p.stems([(8, 8), (2, 2)], [(8, 8), (14, 3)], [(7, 8), (3, 14)], [(8, 8), (13, 13)], [(8, 8), (8, 1)], [(8, 8), (1, 8)], [(8, 8), (15, 9)], tones="uvvu")
    p.all("round", (3, 3), (13, 3, True), (3, 13), (13, 13, True), (8, 2), (2, 8), (14, 9, True), (8, 13)).stamp(".uv.\nuvwv\ntuvu\n.tt.", 8, 8)
    yield "venus_flytrap_leaves", p
    # Inside of a jaw above, outside below, both 8 by 5 with teeth at the top
    p = P("d23a50", "f7e4b8", "6aa83e")
    p.stamp("e.e.e.e.\nw.w.w.w.\nvwvwvwvw\n.334433.\n.233e32.\n.122321.\n.t1221t.\n..tttt..", 4, 4)
    p.stamp("e.e.e.e.\nw.w.w.w.\nvvwwwvvv\nuvvwwvvu\ntuvvvvut\ntuuvvuut\n.ttuutt.\n..stts..", 12, 4)
    p.stem((2, 15), (2, 9)).stem((3, 15), (3, 9), tones="stts")
    p.stamp(".3.\n4e3\n.2.", 8, 12)
    yield "venus_flytrap_jaw", p
    yield "venus_flytrap", P("d23a50", "f7e4b8", "6aa83e").all("ground", (8, 14)).stems([(8, 14), (4, 9)], [(8, 14), (12, 7)]).stamp(
        "e.e...e.e\n.w.e.e.w.\nvwv...vwv\nu33v.v33u\nu2343432u\n.t23e32t.\n..tt2tt..\n....t....", 11, 5).stamp("e.e.e\nw...w\nv3.3v\nt232t\n.ttt.", 4, 8)
    p = P("a83a34", "f0c070", "5c9840").all("blade", (4, 11), (12, 11, True), (6, 6), (11, 5, True)).all("oval6", (4, 14), (12, 14, True)).stem((8, 15), (8, 5), (6, 2), (3, 2))
    yield "pitcher_plant_leaves", p
    # Cup: sides 0 to 8, lid in the right upper corner
    p = P("b8443a", "f2cc78", "8fb04a")
    for y in range(12):
        for x in range(8):
            spot = (x * 5 + y * 3 + x * y) % 7 == 0
            p.dot(x, y, "e" if y == 0 else "c" if y == 1 else ("1" if spot else "wvvuuuts"[x]) if y > 6 else ("1" if spot else "43332221"[x]))
    p.stamp(".3343.\n234443\n233433\n123332\n.1121.", 12, 3)
    p.stem((9, 15), (9, 8), tones="uv").stem((10, 15), (10, 8), tones="tu")
    yield "pitcher_plant_cup", p
    yield "pitcher_plant", P("b8443a", "f2cc78", "5c9840").all("blade", (3, 11), (13, 12, True)).stems([(8, 15), (8, 3), (5, 2)], [(8, 9), (12, 6)]).stamp(
        ".334.\n34443\n..23.\nedede\n23432\n1343.\n1332.\n123.\n.12..", 5, 6).stamp(".34.\n3443\nedde\n2343\n1332\n.12.", 12, 9)
    p = P("d8486a", "ffe0a0", "4a8a3a")
    for y in range(16):
        for x in range(16):
            k = (x * 7 + y * 11 + x * y * 3) % 13
            p.dot(x, y, "w" if x in (0, 15) else "e" if k == 0 else "4" if y < 4 else "3" if (x + k) % 4 else "2")
    yield "giant_snap_bloom_inside", p
    p = P("d8486a", "ffe0a0", "4a8a3a")
    for y in range(16):
        for x in range(16):
            k = (x * 7 + y * 11 + x * y * 3) % 13
            p.dot(x, y, "2" if k == 1 else "1" if k == 2 else "w" if k == 3 else "v" if y < 6 else "u" if y < 11 else "t")
    yield "giant_snap_bloom_outside", p
    p = P("d8486a", "ffe8b8", "4a8a3a")
    for x in range(16):
        for y in range(6):
            if y >= (0, 2, 4, 2)[x % 4]:
                p.dot(x, 15 - (5 - y), "edcd"[x % 4])
    yield "giant_snap_bloom_teeth", p
    yield "giant_snap_bloom_leaves", P("d8486a", "ffe0a0", "4a8a3a").stem((7, 15), (7, 4), tones="tuvu").stem((8, 15), (8, 4), tones="uvut").stem((9, 15), (9, 5), tones="sttt").all(
        "...vw.\n..uvvw\n.uvvvv\ntuvuvv\ntuuvu.\n.ttuu.\n..st..", (4, 11), (12, 12, True)).all("holly", (4, 6), (12, 6, True))
    p = P("ff6fa8", "ffe27a").stamp("....34....\n...3443...\n..234343..\n.23434343.\n.12343433.\n1234e43432\n123de43332\n.12dd3321.\n.112d2221.\n..11c121..\n...1121...\n....11....", 8, 7)
    yield "giant_snap_bloom_petal", p
    yield "giant_snap_bloom", P("d8486a", "ffe8b8", "4a8a3a").stem((8, 15), (8, 9)).all("oval6", (4, 13), (12, 14, True)).stamp(
        "..vvwwwv...\n.vv3v2vwv..\nvv2vvvvvwv.\nuvvvv3vvvv.\ne.e.e.e.e.e\n3343443343.\n.2e.e.e.e2.\nuu3233232uu\n.tuuvuuuut.\n..ttuuutt..", 8, 6)
    yield "dew_bell_leaves", P("a8d8e8", "ffffff", "4c8a5c").all("blade", (4, 12), (12, 12, True)).all("oval", (6, 14), (11, 14, True)).stem((8, 15), (8, 6), (7, 2), (8, 1))
    p = P("8ccbe6", "f4fcff", "4c8a5c")
    for y in range(8):
        for x in range(8):
            p.dot(x, y, "e" if x == 1 and y < 6 else "4" if x < 3 else "3" if x < 5 else "2" if y < 7 else "1")
    for x in range(8, 16):
        for y in range(8):
            p.dot(x, y, "sttuuvvu"[(x + y) % 8])
    for x in range(8):
        for y in range(8, 16):
            p.dot(x, y, "e" if (x, y) in ((2, 10), (3, 10)) else "3" if (x + y) % 5 else "4")
    p.stamp("de\ncd", 12, 12)
    yield "dew_bell_cup", p
    yield "dew_bell", P("8ccbe6", "f4fcff", "4c8a5c").all("blade", (3, 12), (13, 12, True)).stem((8, 15), (7, 7), (8, 1), (11, 2)).stem((7, 9), (4, 7)).stamp(
        "..tu..\n.1234.\n.1e34.\n12e343\n12e343\n1.33.3\n..cd..", 11, 6).stamp(".t..\n1e3.\n1e34\n.dc.", 4, 9)
    yield "amber_lantern_vine", P("f0a030", "ffe88a", "5a7a2c").stem((8, 0), (7, 6), (8, 11), (8, 15)).all("oval", (5, 3), (11, 6, True), (5, 10), (11, 13, True))
    yield "amber_lantern_tip", P("f0a030", "ffe88a", "5a7a2c").stem((8, 0), (8, 5)).all("oval", (5, 2), (11, 3, True)).stamp("3.4.3\n.232.\n..2..", 8, 14)
    yield "amber_lantern", P("f0a030", "ffe88a", "5a7a2c").stem((8, 0), (8, 4)).all("oval", (5, 2), (11, 2, True)).stamp(
        "..tuut..\n.133431.\n13d43d31\n23ed4e32\n13ed4e31\n13ed4e31\n.13d43d1\n..1331..\n...21...\n..3.2.3.", 8, 9)


ITEMS = {
    "nutrient_dew": ("7fc24a", "f4ffd0", "3f7a34", """
        ................
        .......3........
        ......134.......
        ......234.......
        .....12344......
        .....123e4......
        ....1233e43.....
        ....123ee343....
        ...12333e3432...
        ...1223333432...
        ...1222333321...
        ...0122233321...
        ....01222221.uv.
        .....001110.tuvv
        .tu.........stu.
        tuuv............"""),
    "prickly_pear_fruit": ("d02f58", "ffd2c4", "6a9a44", """
        ................
        ........tvu.....
        .......tuvvu....
        ......123431....
        .....12344432...
        ....1234e34e3...
        ....123434432...
        ...1e33343431...
        ...1233e33432...
        ..12333333e21...
        ..1223333321....
        ..12e2333321....
        ..012223321.....
        ...0122211......
        ....00110.......
        ................"""),
}
BOTTLE = """
        ......cddc......
        ......abba......
        ......X..X......
        ......X..X......
        .....XX..XX.....
        ....X......X....
        ...Xw......vX...
        ..Xw3343433.vX..
        ..Xw4333333.uX..
        ..Xv3323332.uX..
        ..Xv3232322.uX..
        ..Xu2222221.uX..
        ..Xu1212111.tX..
        ...Xt11111.tX...
        ....XXtttXXX....
        ................"""


def items():
    for name, (main, second, green, drawing) in ITEMS.items():
        yield name, Picture(main, second, green).stamp(drawing, 8, 8)
    for name, main in (("pitcher_nectar", "e08a2a"), ("fresh_dew", "7fd0ee")):
        p = Picture(main, "b98a58", "b8ccd4").stamp(BOTTLE.replace("X", "u"), 8, 8)
        yield name, p


def pictures():
    """Name below textures, frames, ticks per frame (0 for a still picture)."""
    for name, picture in (*flowers(), *staged()):
        yield "block/" + name, picture.frames(), 0
    for name, frames, ticks in animated():
        yield "block/" + name, frames, ticks
    for name, picture in items():
        yield "item/" + name, picture.frames(), 0
