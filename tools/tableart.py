# Chloris
# woldan wno91x xafterman xaeonn
# Copyright 2026. All rights reserved.
"""The sheet that plates, bowls, glasses, cutlery and dishes are covered with, in the manner of old Iznik tiles.

In: the lines of core/Tile.java, which say where every picture lies. Out: pictures(), the one sheet entity/table.
Tulips, carnations and leaves are drawn as stamps of letters, every letter is one color of a glaze. The same stamps are
used on white and on cobalt ground, only the colors change.
INVARIANT: every tile of Tile.java has a drawing here with the same name in small letters and the same size.
INVARIANT: tiles that go around a vessel fit together at their left and right edge.
INVARIANT: no random numbers without a fixed seed, every run gives the same bytes.
"""
import math
import random
import re

CLEAR = bytes(4)


def rgb(color, alpha=255):
    return bytes(int(color[i:i + 2], 16) for i in (0, 2, 4)) + bytes((alpha,))


def shade(pixel, by):
    return bytes(min(255, max(0, round(c * by))) for c in pixel[:3]) + pixel[3:]


def mix(one, two, share):
    return bytes(round(a * (1 - share) + b * share) for a, b in zip(one, two))


# B b c cobalt from dark to light, T t u turquoise, R r p coral, G g green, y gold, a dot is the ground and a comma its shadow
WHITE = {".": "f5f2ea", ",": "e6e3dc", "B": "1c367f", "b": "2f58b6", "c": "86a3de", "T": "1a7580", "t": "2ea5ad", "u": "8ad2d0",
         "R": "9a2a1c", "r": "d4472e", "p": "f09478", "G": "236440", "g": "439663", "y": "e2b14c"}
COBALT = {".": "24489e", ",": "1d3b88", "B": "f3f0e8", "b": "c3d3f3", "c": "7fa2e6", "T": "d9f3ee", "t": "58c6c6", "u": "a5e4df",
          "R": "f8e4da", "r": "e65a3e", "p": "f8b09a", "G": "d8f0e0", "g": "74cba0", "y": "f0c868"}


class Sheet:
    """A picture of one tile, dots outside of it are left out or come back in on the other side."""

    def __init__(self, wide, high, fill=CLEAR):
        self.wide, self.high = wide, high
        self.rows = [[fill] * wide for _ in range(high)]

    def dot(self, x, y, pixel, around=True):
        if around:
            x %= self.wide
        if 0 <= x < self.wide and 0 <= y < self.high and pixel is not None:
            self.rows[y][x] = pixel
        return self

    def stamp(self, drawing, x, y, colors, turn=0, flip=False, skip=" "):
        """turn counts quarters to the right."""
        rows = [line for line in drawing.strip("\n").split("\n")]
        left = min(len(r) - len(r.lstrip()) for r in rows)
        rows = [r[left:] for r in rows]
        wide = max(map(len, rows))
        rows = [r.ljust(wide, skip) for r in rows]
        if flip:
            rows = [r[::-1] for r in rows]
        for _ in range(turn % 4):
            rows = ["".join(column) for column in zip(*rows[::-1])]
        for j, line in enumerate(rows):
            for i, letter in enumerate(line):
                if letter != skip:
                    self.dot(x + i, y + j, colors[letter])
        return self

    def line(self, y, letters, colors):
        for x in range(self.wide):
            self.dot(x, y, colors[letters[x % len(letters)]])
        return self


def glaze(colors):
    return {letter: rgb(color) for letter, color in colors.items()}


def ground(wide, high, colors, seed):
    """Glaze is never quite even: soft clouds, a hair darker than the rest."""
    dice = random.Random(seed)
    sheet = Sheet(wide, high, colors["."])
    for _ in range(wide * high // 40):
        x, y = dice.randrange(wide), dice.randrange(high)
        for i in range(dice.choice((2, 3))):
            for j in range(dice.choice((1, 2))):
                sheet.dot(x + i, y + j, shade(colors["."], 0.975))
    return sheet


# ---------------------------------------------------------------- stamps, a space is empty

TULIP = """
       B
  B   BrB   B
 BrB  BrB  BrB
 BrrB BpB BrrB
 BrprBBpBBrprB
 BrpprBpBrpprB
  BrpprBrpprB
  BrrpprpprrB
   BrrrprrrB
    BBrrrBB
      BgB
"""
CARNATION = """
   B B B B B
  BbBbBbBbBbB
 BbcbbcbcbbcbB
 BbccbcbcbccbB
  BbcucbcucbB
  BbbcubucbbB
   BBbcucbBB
     BrrrB
     BrprB
      BgB
"""
# A long serrated leaf that bends away from the stem
LEAF = """
 BB
BttB
BtutB
 BtutB
 BttuB
  BtutB
  BttuB
   BttB
   BttB
    BtB
     BB
"""
SPRIG = """
BB
BtB
 BtB
 BuB
  BB
"""
SMALLTULIP = """
B   B   B
rB BrB Br
rrBBpBBrr
BrprBrprB
 BrppprB
  BrrrB
   BgB
"""
SMALLCARNATION = """
 B B B B
BbBbBbBbB
BbcbcbcbB
 BcucucB
 BbcucbB
  BrrrB
   BgB
"""
SMALLLEAF = """
BB
BtB
BtuB
 BtB
  BB
"""
# A blossom from above
ROSETTE = """
   BBB
 BBcccBB
 BccbccB
BcBbbbBcB
BccbrbccB
BcBbbbBcB
 BccbccB
 BBcccBB
   BBB
"""
STAR = """
 r
ryr
 r
"""


# ---------------------------------------------------------------- vessels

def rim(colors, seed):
    """The edge of a plate, its outer side on top."""
    c = glaze(colors)
    s = ground(32, 14, c, seed)
    s.line(0, "B", c).line(1, "b", c).line(12, "c", c)
    s.stamp(SMALLTULIP, 3, 3, c).stamp(SMALLCARNATION, 19, 3, c)
    for x in (0, 16):
        # Two leaves that lean to the flowers and a berry between them
        s.stamp("""
BB   BB
BuB BuB
 BtBtB
  BtB
""", x + 12, 7, c)
        s.dot(x + 15, 5, c["r"]).dot(x + 15, 4, c["r"]).dot(x + 14, 5, c["R"]) if x else s.dot(x + 15, 5, c["b"]).dot(x + 15, 4, c["b"]).dot(x + 14, 5, c["B"])
        for k in range(16):
            if k not in (15, 14, 0):
                s.dot(x + k, 11 if 3 < k < 12 else 10, c["g"])
        s.dot(x + 7, 10, c["g"])
    return s


def well(colors, seed):
    """The middle of a plate from above: a blossom, four tulips on leaves and four carnations, closed by a ring."""
    c = glaze(colors)
    s = ground(47, 47, c, seed)
    for y in range(47):
        for x in range(47):
            r = math.hypot(x - 23, y - 23)
            if r > 22.4:
                s.dot(x, y, c["b"])
            elif 20.4 < r <= 21.3:
                s.dot(x, y, c["c"])
    for quarter in range(4):
        part = Sheet(47, 47, None)
        part.stamp(SMALLTULIP, 19, 4, c)
        for y in range(11, 18):
            part.dot(23, y, c["g"])
        part.stamp(SMALLLEAF, 19, 12, c).stamp(SMALLLEAF, 24, 12, c, flip=True)
        # The corner between two tulips
        for k in range(6, 11):
            part.dot(23 + k, 23 - k, c["g"])
        part.stamp("""
 BbB
BbcbB
bcrcbB
BbcbbB
 BbBB
""", 32, 9, c)
        for y in range(47):
            for x in range(47):
                a, b = x - 23, y - 23
                for _ in range(quarter):
                    a, b = b, -a
                if part.rows[b + 23][a + 23] is not None:
                    s.dot(x, y, part.rows[b + 23][a + 23])
    return s.stamp(ROSETTE, 19, 19, c)


def bowl(colors, seed):
    """The outside of a bowl, its brim on top."""
    c = glaze(colors)
    s = ground(32, 32, c, seed)
    s.line(0, "B", c).line(1, "b", c).line(3, "tt..rr..", c).line(5, "c", c)
    s.line(28, "c", c).line(30, "b", c).line(31, "B", c)
    for x, flower, wide in ((8, TULIP, 13), (24, CARNATION, 13)):
        high = 7
        s.stamp(flower, x - wide // 2, high, c)
        for y in range(high + 10, 28):
            s.dot(x, y, c["g"])
        s.stamp(LEAF, x - 7, 16, c).stamp(LEAF, x + 2, 16, c, flip=True)
    return s


def inner():
    """The inside of a bowl, a garland below the brim and one blossom here and there."""
    c = glaze(WHITE)
    s = ground(32, 24, c, 7)
    s.line(0, "B", c).line(1, "b", c).line(7, "c", c)
    for x in (0, 8, 16, 24):
        s.stamp("""
b b
BbB
 r
""" if x % 16 else """
r r
RrR
 b
""", x + 2, 3, c).dot(x + 6, 4, c["t"]).dot(x + 7, 3, c["t"]).dot(x + 7, 5, c["T"]) if True else None
    s.stamp(STAR, 6, 13, c).stamp("""
 b
bcb
 b
""", 22, 17, c)
    return s


def medal(size, colors, seed, ring):
    """A blossom from above in the middle of a circle."""
    c = glaze(colors)
    half = size // 2
    s = ground(size, size, c, seed)
    for y in range(size):
        for x in range(size):
            r = math.hypot(x - half, y - half)
            if half - 1.6 < r:
                s.dot(x, y, c["c"])
            elif ring - 0.5 < r <= ring + 0.5:
                s.dot(x, y, c["b"])
    for k in range(8):
        angle = math.pi / 4 * k + math.pi / 8
        x, y = round(half + 6.4 * math.cos(angle)), round(half + 6.4 * math.sin(angle))
        s.dot(x, y, c["t"]).dot(x + 1, y, c["t"]).dot(x, y + 1, c["T"])
    return s.stamp(ROSETTE, half - 4, half - 4, c)


def brim():
    """The edge of a saucer."""
    c = glaze(WHITE)
    s = ground(24, 10, c, 8)
    s.line(0, "B", c).line(1, "b", c).line(9, "c", c)
    s.stamp("""
r r r
rpRpr
 rpr
  r
  g
""", 3, 3, c).stamp("""
b b b
bcBcb
 bcb
  b
  g
""", 15, 3, c)
    for x in (10, 22):
        s.stamp("""
t t
tut
 t
""", x - 1, 5, c)
    return s


def cup():
    """A coffee cup, the brim on top."""
    c = glaze(WHITE)
    s = ground(24, 20, c, 9)
    s.line(0, "y", c).line(1, "B", c).line(3, "r.tt.r..", c).line(5, "c", c).line(17, "c", c).line(18, "b", c).line(19, "B", c)
    s.stamp(SMALLTULIP, 2, 7, c).stamp(SMALLCARNATION, 14, 7, c)
    for x in (6, 18):
        for y in range(14, 17):
            s.dot(x, y, c["g"])
        s.stamp("""
t
ut
 t
""", x - 3, 13, c).stamp("""
t
ut
 t
""", x + 2, 13, c, flip=True)
    return s


def plain():
    return ground(16, 16, glaze(WHITE), 10)


# ---------------------------------------------------------------- metal

def tones(color, *steps):
    return [shade(rgb(color), step) for step in steps]


def copper():
    """Beaten by hand: small dents side by side, each one bright at its lower right edge. Fits together on all sides."""
    dice = random.Random(11)
    ramp = tones("e2965e", 0.80, 0.90, 1.0, 1.08, 1.16)
    seeds = [((i * 4 + (j % 2) * 2 + dice.uniform(-0.8, 0.8)) % 32, j * 4 + 2 + dice.uniform(-0.8, 0.8)) for i in range(8) for j in range(8)]
    s = Sheet(32, 32)
    for y in range(32):
        for x in range(32):
            near = []
            for a, b in seeds:
                dx, dy = (x + 0.5 - a + 16) % 32 - 16, (y + 0.5 - b + 16) % 32 - 16
                near.append((math.hypot(dx, dy), dx, dy))
            far, dx, dy = min(near)
            s.dot(x, y, ramp[max(0, min(4, 2 + round((dx + dy) * 0.36)))])
    return s


def engraved():
    """A band of rings cut into copper."""
    ramp = tones("cf8250", 0.58, 0.92, 1.10, 1.30)
    s = Sheet(32, 8, ramp[1])
    for x in range(0, 32, 8):
        s.stamp("""
33333333
0.2..2.0
.2.33.2.
2.3003.2
2.3003.2
.2.33.2.
0.2..2.0
00000000
""", x, 0, {**{str(i): ramp[i] for i in range(4)}, ".": ramp[1]})
    return s


def tin():
    """The ground of a copper pot is covered with tin, polished in circles. Light lies on it in two rays."""
    dice = random.Random(12)
    s = Sheet(32, 32)
    ring = [dice.uniform(-0.03, 0.03) for _ in range(24)]
    for y in range(32):
        for x in range(32):
            a, b = x - 15.5, y - 15.5
            r = math.hypot(a, b)
            light = 0.93 + 0.09 * math.cos(2 * (math.atan2(b, a) - 0.7)) * min(1, r / 6) + ring[int(r)] - (0.08 if r > 14.6 else 0)
            s.dot(x, y, shade(rgb("dcdfe4"), round(light * 25) / 25))
    return s


def steel():
    s = Sheet(16, 16)
    for y in range(16):
        for x in range(16):
            s.dot(x, y, shade(rgb("cfd4db"), (1.10, 1.18, 1.06, 0.98, 0.94, 0.98, 1.02, 0.96)[x % 8] * (1.0 if y % 5 else 0.98)))
    return s


def gold():
    return Sheet(16, 4).line(0, "a", {"a": rgb("ffe9a0")}).line(1, "a", {"a": rgb("eec65a")}).line(2, "a", {"a": rgb("d9a63c")}).line(3, "a", {"a": rgb("b67f28")})


# ---------------------------------------------------------------- glass, tea and coffee. The middle of the tile looks to the player

def look(x, wide):
    """The angle of a column, 0 in front, 90 where the glass bends away from the eye."""
    return (x + 0.5) / wide * 360 - 180


def lines():
    """Clear glass is drawn by what shines on it: both outlines, two streaks and a thick ground."""
    s = Sheet(56, 36)
    white, light, blue, dim = rgb("ffffff"), rgb("e6f3f7"), rgb("bcd3dd"), rgb("93b0bf")
    for y in range(36):
        for x, pixel in ((13, light), (14, blue), (41, dim), (42, blue)):
            s.dot(x, y, pixel)
        if 4 <= y <= 26 and y not in (19, 20):
            s.dot(20, y, white)
            if 7 <= y <= 17:
                s.dot(21, y, light)
        if 8 <= y <= 15 or y in (18, 19):
            s.dot(36, y, light)
        # The far wall, seen through the near one
        if 3 <= y <= 11:
            s.dot(4, y, blue)
        if 5 <= y <= 8:
            s.dot(50, y, light)
    for x in range(56):
        s.dot(x, 1, light if x % 9 else white)
        for y, pixel in ((33, blue), (34, light), (35, dim)):
            s.dot(x, y, pixel if (x + y) % 7 else white)
    return s


def clear():
    """The same glass for games that can see through it, thicker to the eye where it bends away."""
    s = Sheet(56, 36)
    drawn = lines()
    for y in range(36):
        for x in range(56):
            turn = abs(look(x, 56))
            edge = math.sin(math.radians(min(90, turn))) ** 7 if turn <= 90 else 0.10
            alpha = round(30 + 150 * edge)
            pixel = rgb("dff1f6", alpha // 12 * 12)
            own = drawn.rows[y][x]
            if own[3]:
                pixel = own[:3] + bytes((150 if y >= 33 else 215 if turn <= 90 else 120,))
            s.dot(x, y, pixel)
    return s


def tea():
    """Light and shadow in a glass of tea, the color comes from the drink. Light gathers on the side across from the sun."""
    s = Sheet(56, 32)
    for y in range(32):
        for x in range(56):
            turn = look(x, 56)
            round_ = max(0.0, math.cos(math.radians(turn)))
            value = 0.50 + 0.34 * round_ + 0.16 * math.exp(-((turn - 34) / 15) ** 2) + 0.10 * (1 - y / 31) - 0.10 * math.exp(-((turn + 52) / 14) ** 2)
            # No steps here, a shader pack would carve lines out of them
            value = max(0.42, min(1.0, value))
            s.dot(x, y, bytes((round(255 * value),) * 3) + b"\xff")
    return s


def teatop():
    """The surface of a drink: a bright edge where it climbs the glass and one reflection."""
    s = Sheet(24, 24)
    for y in range(24):
        for x in range(24):
            r = math.hypot(x - 11.5, y - 11.5)
            value = 1.0 if r > 10.4 else 0.92 if r > 9.2 else 0.80
            if 5.6 < r < 7.4 and -2.6 < math.atan2(y - 11.5, x - 11.5) < -1.7:
                value = 1.0
            s.dot(x, y, bytes((round(255 * value),) * 3) + b"\xff")
    return s


def coffee():
    """Turkish coffee: dark in the middle, light foam at the edge, drawn into a turn."""
    dice = random.Random(13)
    dark, brown, foam, light = rgb("4a2513"), rgb("6d3d20"), rgb("a56c3e"), rgb("cf9c66")
    s = Sheet(24, 24)
    for y in range(24):
        for x in range(24):
            a, b = x - 11.5, y - 11.5
            r = math.hypot(a, b)
            turn = r * 0.62 + math.atan2(b, a) * 1.0
            value = r / 12 + 0.22 * math.sin(turn * 2) + dice.uniform(-0.06, 0.06)
            s.dot(x, y, light if value > 1.02 else foam if value > 0.72 else brown if value > 0.42 else dark)
    for _ in range(9):
        angle, r = dice.uniform(0, 6.28), dice.uniform(5, 10)
        s.dot(round(11.5 + r * math.cos(angle)), round(11.5 + r * math.sin(angle)), rgb("e8c08c"))
    return s


def foam():
    """The froth on ayran."""
    dice = random.Random(14)
    s = Sheet(24, 24, rgb("fbfbf8"))
    for _ in range(26):
        x, y, size = dice.randrange(24), dice.randrange(24), dice.choice((1, 1, 2))
        for a, b in ((0, 0), (1, 0), (0, 1), (1, 1))[:1 if size == 1 else 4]:
            s.dot(x + a, y + b, rgb("e3e8ec"))
        s.dot(x, y, rgb("cfd8e0"))
    return s


# ---------------------------------------------------------------- bread

# The outline of a slice, the same corners as in Tableware.slice
SLICE = ((-2.4, 1.6), (2.4, 1.6), (2.75, 0.8), (2.7, -0.3), (2.2, -1.2), (1.2, -1.75), (0.0, -1.95), (-1.2, -1.75), (-2.2, -1.2), (-2.7, -0.3), (-2.75, 0.8))


def edge(points, x, y):
    """How far a point lies from the closed line through points."""
    best = 99.0
    for (ax, ay), (bx, by) in zip(points, points[1:] + points[:1]):
        dx, dy = bx - ax, by - ay
        t = max(0.0, min(1.0, ((x - ax) * dx + (y - ay) * dy) / (dx * dx + dy * dy)))
        best = min(best, math.hypot(x - ax - t * dx, y - ay - t * dy))
    return best


def crumb():
    """A slice of white bread with its brown edge and pores of different sizes."""
    dice = random.Random(21)
    s = Sheet(24, 24, rgb("f2dfb4"))
    for y in range(24):
        for x in range(24):
            if dice.random() < 0.20:
                s.dot(x, y, rgb("f8ebca"))
    for _ in range(15):
        x, y, wide = dice.randrange(3, 20), dice.randrange(3, 21), dice.choice((1, 2, 2, 3))
        for i in range(wide):
            s.dot(x + i, y, rgb("dcc18c"))
            s.dot(x + i, y + 1, rgb("e8d2a0"))
    for y in range(24):
        for x in range(24):
            far = edge(SLICE, (x + 0.5) / 24 * 5.5 - 2.75, (y + 0.5) / 24 * 3.55 - 1.95)
            if far < 0.17:
                s.dot(x, y, rgb("b87434"))
            elif far < 0.34:
                s.dot(x, y, rgb("dcab64" if dice.random() < 0.7 else "e8c488"))
    return s


def crust():
    dice = random.Random(22)
    s = Sheet(24, 8)
    for y in range(8):
        for x in range(24):
            s.dot(x, y, rgb(("dca75a", "cf9148", "c4823c", "bf7a36", "b87232", "b87232", "c4823c", "d29a50")[y] if dice.random() > 0.16 else "a9652a"))
    return s


def dough():
    """Thin dough from a stone oven, pale with brown blisters."""
    dice = random.Random(23)
    s = Sheet(24, 24, rgb("ecc78c"))
    for _ in range(40):
        x, y = dice.randrange(24), dice.randrange(24)
        for i in range(dice.choice((2, 3))):
            s.dot(x + i, y, rgb("f3d6a4"))
    for _ in range(13):
        x, y, size = dice.randrange(24), dice.randrange(24), dice.choice((1.0, 1.4, 2.0))
        for b in range(-2, 3):
            for a in range(-2, 3):
                far = math.hypot(a, b)
                if far <= size:
                    s.dot(x + a, (y + b) % 24, rgb("a9642c" if far < size - 1 else "cb8f50"))
    return s


def sesame():
    """The crust of a simit. The tile goes once around it, its top lies at both ends of the height."""
    dice = random.Random(24)
    s = Sheet(32, 28)
    tone = ("d9903f", "d58c3e", "cf8439", "c67a34", "bd702f", "b4672b", "ab5f27", "a25824", "9b5222", "954e20", "914b1f", "8e491e", "8c481d", "8c481d")
    for y in range(28):
        for x in range(32):
            s.dot(x, y, shade(rgb(tone[min(y, 27 - y)]), dice.choice((0.95, 1.0, 1.0, 1.05))))
    for _ in range(64):
        x, y = dice.randrange(32), round(dice.gauss(0, 6.5)) % 28
        seed, flat = rgb(dice.choice(("f6e6bc", "fbf0d0", "ecd49c"))), dice.random() < 0.55
        s.dot(x + (0 if flat else 1), (y + 1) % 28, rgb("8a4a1c"))
        s.dot(x, y, seed).dot(x + (1 if flat else 0), y if flat else (y + 1) % 28, shade(seed, 0.92))
    return s


# ---------------------------------------------------------------- soup and all that is soft

def gray(value):
    return bytes((round(255 * max(0.0, min(1.0, value))),) * 3) + b"\xff"


def clouds(wide, high, seed, size, low, top, steps):
    """Soft clouds in a few tones that fit together on all sides."""
    dice = random.Random(seed)
    waves = [(dice.randrange(1, size + 1) * dice.choice((-1, 1)), dice.randrange(0, size + 1), dice.uniform(0, 6.28), dice.uniform(0.5, 1.0)) for _ in range(9)]
    total = sum(w[3] for w in waves) * 0.55
    rows = []
    for y in range(high):
        row = []
        for x in range(wide):
            value = sum(a * math.sin(2 * math.pi * (i * x / wide + j * y / high) + p) for i, j, p, a in waves) / total
            row.append(low + (top - low) * round(max(0.0, min(1.0, value / 2 + 0.5)) * steps) / steps)
        rows.append(row)
    return rows


def broth():
    """The surface of a soup, with a few round eyes of fat."""
    dice = random.Random(31)
    s = Sheet(24, 24)
    for y, row in enumerate(clouds(24, 24, 32, 3, 0.84, 0.96, 4)):
        for x, value in enumerate(row):
            s.dot(x, y, gray(value))
    for _ in range(7):
        x, y = dice.randrange(3, 20), dice.randrange(3, 20)
        s.dot(x, y, gray(1.0)).dot(x + 1, y, gray(0.98)).dot(x, y + 1, gray(0.98))
    return s


def swirl():
    """Red butter, poured over in a turn, with dried mint. Nothing in between."""
    dice = random.Random(33)
    s = Sheet(32, 32)
    red, deep, gold = rgb("d23a14"), rgb("a82a0e"), rgb("ef8a3a")
    for k in range(520):
        t = k / 520
        angle, r = 0.6 + t * 10.4, 1.6 + 11.2 * t
        r += 0.5 * math.sin(angle * 3)
        x, y = 15.5 + r * math.cos(angle), 15.5 + r * math.sin(angle)
        # The line gets thinner and breaks into drops at its end
        if t > 0.72 and math.sin(k * 0.21) < 0:
            continue
        s.dot(round(x), round(y), red, False)
        if t < 0.72:
            s.dot(round(x + 0.7 * math.cos(angle)), round(y + 0.7 * math.sin(angle)), gold if k % 9 else deep, False)
    for _ in range(11):
        angle, r = dice.uniform(0, 6.28), dice.uniform(6, 14)
        x, y = round(15.5 + r * math.cos(angle)), round(15.5 + r * math.sin(angle))
        s.dot(x, y, red, False).dot(x + 1, y, gold, False).dot(x, y + 1, deep, False)
    for _ in range(26):
        angle, r = dice.uniform(0, 6.28), dice.uniform(0, 12.5)
        x, y = round(15.5 + r * math.cos(angle)), round(15.5 + r * math.sin(angle))
        s.dot(x, y, rgb(dice.choice(("3f6b33", "527f3c", "2f5528"))), False)
        if dice.random() < 0.5:
            s.dot(x + 1, y, rgb("3f6b33"), False)
    return s


def yoghurt():
    s = Sheet(24, 24)
    tones_ = ("ebe5d8", "f3eee3", "faf6ed", "fffdf8")
    for y, row in enumerate(clouds(24, 24, 34, 2, 0, 3, 3)):
        for x, value in enumerate(row):
            s.dot(x, y, rgb(tones_[round(value)]))
    return s


def grains():
    """Rice or bulgur: plump grains that lie as they fell, dark gaps between them."""
    dice = random.Random(35)
    s = Sheet(64, 64, gray(0.71))
    laid = []
    for _ in range(9000):
        x, y = dice.uniform(0, 64), dice.uniform(0, 64)
        if all(math.hypot((x - a + 32) % 64 - 32, (y - b + 32) % 64 - 32) > 2.7 for a, b in laid):
            laid.append((x, y))
    for x, y in laid:
        tone, way = dice.choice((0.84, 0.89, 0.94, 0.99)), dice.randrange(4)
        shape = (((0, 0), (1, 0), (2, 0), (0, 1), (1, 1)), ((0, 0), (1, 0), (0, 1), (1, 1), (1, 2)), ((0, 0), (1, 0), (1, 1), (2, 1)), ((1, 0), (0, 1), (1, 1), (0, 2)))[way]
        for a, b in shape:
            s.dot(round(x) + a, (round(y) + b) % 64, gray(tone * (1.02 if b == 0 else 0.91)))
    return s


def blobs(s, dice, count, sizes, colors, high):
    """Soft lumps with a light upper left and a dark lower right side."""
    for _ in range(count):
        x, y, size = dice.randrange(s.wide), dice.randrange(high), dice.choice(sizes)
        stretch = dice.uniform(0.7, 1.4)
        reach = math.ceil(size * 1.5) + 1
        for b in range(-reach, reach + 1):
            for a in range(-reach, reach + 1):
                far = math.hypot(a / stretch, b * stretch) + dice.uniform(-0.25, 0.25)
                if far <= size:
                    lit = (a + b) / (size * 2)
                    s.dot(x + a, (y + b) % high, colors[0] if lit < -0.22 else colors[1] if lit < 0.35 else colors[2])


def eggs():
    """Menemen: tomatoes that fell apart, soft egg in yellow and white, green peppers. As large as the pan."""
    dice = random.Random(36)
    s = Sheet(64, 64)
    for y, row in enumerate(clouds(64, 64, 37, 8, 0, 3, 3)):
        for x, value in enumerate(row):
            s.dot(x, y, rgb(("b8361a", "cc4820", "de5a28", "ea7236")[round(value)]))
    blobs(s, dice, 46, (2.0, 2.6, 3.4), [rgb(c) for c in ("ffe27c", "f9cf4e", "e3a930")], 64)
    blobs(s, dice, 32, (1.2, 1.8, 2.5), [rgb(c) for c in ("fffaf0", "fbeed2", "ecd6a4")], 64)
    blobs(s, dice, 30, (1.0, 1.3), [rgb(c) for c in ("8cc454", "5f9f38", "417a2a")], 64)
    blobs(s, dice, 22, (1.0, 1.4, 1.8), [rgb(c) for c in ("f0603a", "d63a20", "a82812")], 64)
    return s


def skin():
    """The shining skin of a pepper, one bright streak in the middle of the tile."""
    dice = random.Random(38)
    s = Sheet(24, 16)
    for y in range(16):
        for x in range(24):
            value = 0.74 + 0.12 * math.cos((x - 11.5) / 12 * math.pi)
            if 9 <= x <= 10 and 2 <= y <= 9 or x == 11 and 3 <= y <= 6:
                value = 1.0
            elif 8 <= x <= 12 and 1 <= y <= 11:
                value = 0.92
            elif x == 17 and 5 <= y <= 11:
                value = 0.90
            s.dot(x, y, gray(value + dice.choice((-0.02, 0, 0, 0.02))))
    return s


def pita():
    """Lahmacun from above: a brown blistered edge around minced meat, parsley and red pepper."""
    dice = random.Random(39)
    s = Sheet(40, 40, rgb("e0b070"))
    meat = clouds(40, 40, 40, 6, 0, 4, 4)
    for y in range(40):
        for x in range(40):
            r = math.hypot(x - 19.5, y - 19.5)
            wave = 0.7 * math.sin(math.atan2(y - 19.5, x - 19.5) * 7 + 1) + 0.5 * math.sin(math.atan2(y - 19.5, x - 19.5) * 12)
            if r + wave > 16.6:
                s.dot(x, y, rgb("cf9450" if r > 18.6 else dice.choice(("e6bb7c", "eec88e", "e6bb7c", "d9a662"))))
            else:
                s.dot(x, y, rgb(("8e3219", "a53f20", "b84c28", "c65c34", "d2713f")[round(meat[y][x])]))
    for _ in range(12):
        angle = dice.uniform(0, 6.28)
        x, y = round(19.5 + 18.2 * math.cos(angle)), round(19.5 + 18.2 * math.sin(angle))
        for a, b in ((0, 0), (1, 0), (0, 1)):
            s.dot(x + a, y + b, rgb("9c5a28"), False)
    for color, count in (("4f9a3a", 26), ("6cb84c", 14), ("e8402a", 18), ("f4d8a8", 16), ("f0924e", 14)):
        for _ in range(count):
            angle, r = dice.uniform(0, 6.28), 15.4 * math.sqrt(dice.random())
            x, y = round(19.5 + r * math.cos(angle)), round(19.5 + r * math.sin(angle))
            s.dot(x, y, rgb(color), False)
            if dice.random() < 0.55:
                s.dot(x + 1, y, shade(rgb(color), 0.88), False)
    return s


def roll():
    """The end of a rolled lahmacun."""
    dice = random.Random(41)
    s = Sheet(18, 18)
    for y in range(18):
        for x in range(18):
            a, b = x - 8.5, y - 8.5
            r, turn = math.hypot(a, b), math.atan2(b, a) / (2 * math.pi)
            part = (r / 3.0 + turn) % 1.0
            color = "c98e4c" if r > 8.2 else "f0d2a0" if part < 0.30 else "dcae70" if part < 0.42 else dice.choice(("b04a28", "c25a32", "9a3a1e", "b04a28", "5a9a3c"))
            s.dot(x, y, rgb(color))
    return s


def threads(colors, seed, count):
    """Fine threads on top of each other, for shredded dough and for noodles. They run in loose waves, the last ones are the lightest."""
    dice = random.Random(seed)
    s = Sheet(48, 48, colors[0])
    for n in range(count):
        x, y, angle, bend = dice.uniform(0, 48), dice.uniform(0, 48), dice.gauss(0.5, 0.75), dice.uniform(-0.09, 0.09)
        tone = colors[1 + min(len(colors) - 2, max(0, int(n / count * (len(colors) - 1) + dice.uniform(-0.8, 0.8))))]
        dark = mix(tone, colors[0], 0.75)
        for _ in range(dice.randrange(14, 30)):
            s.dot(round(x), (round(y) + 1) % 48, dark)
            s.dot(round(x), round(y) % 48, tone)
            x, y, angle = x + math.cos(angle) * 0.9, y + math.sin(angle) * 0.9, angle + bend + dice.uniform(-0.05, 0.05)
    return s


def melt():
    """Where a künefe is cut: molten cheese between two layers of threads."""
    dice = random.Random(44)
    s = Sheet(24, 10)
    rows = ("e6952e", "d6821f", "e6952e", "fff3d8", "fffaf0", "fdeecb", "fff3d8", "d6821f", "e08c28", "b86a18")
    for x in range(24):
        sag = dice.choice((0, 0, 1))
        for y in range(10):
            color = rows[max(0, min(9, y - (sag if 2 < y < 8 else 0)))]
            s.dot(x, y, shade(rgb(color), dice.choice((0.94, 1.0, 1.0, 1.05))))
    return s


def flaky():
    """The uppermost sheet of baklava, brown at the edges and wet with syrup."""
    dice = random.Random(45)
    s = Sheet(16, 16)
    for y in range(16):
        for x in range(16):
            far = min(x, y, 15 - x, 15 - y)
            wave = math.sin((x + y * 0.6) * 0.9 + math.sin(y * 0.7)) * 0.5
            value = wave + dice.uniform(-0.25, 0.25) + min(far, 4) * 0.16
            s.dot(x, y, rgb("c47a26" if value < -0.05 else "d9942f" if value < 0.35 else "eab04a" if value < 0.80 else "f8cf74"))
    return s


def layers():
    """Its side: thin sheets, a green band of nuts, thin sheets again, syrup at the ground."""
    dice = random.Random(46)
    s = Sheet(24, 10)
    for y, tone in enumerate(("e9b356", "c98330", "f2c46c", "c07628", "6f9c34", "8bb648", "5c8a2a", "e0a044", "b86c22", "a65c1a")):
        for x in range(24):
            color = dice.choice(("6f9c34", "8bb648", "a6cc62", "547f26", "c9a048")) if 4 <= y <= 6 else tone
            s.dot(x, y, shade(rgb(color), dice.choice((0.92, 1.0, 1.0, 1.07))))
    return s


def nuts():
    """Ground pistachios."""
    dice = random.Random(47)
    s = Sheet(16, 16, rgb("4f7a22"))
    for _ in range(64):
        x, y = dice.randrange(16), dice.randrange(16)
        color = rgb(dice.choice(("7ba63a", "93bd50", "b4d474", "6c9632", "cfdf9c")))
        s.dot(x, y, color).dot(x + 1, y, shade(color, 0.88)).dot(x, (y + 1) % 16, shade(color, 0.70))
    return s


def sprinkle():
    """The same nuts thrown over something, thick in the middle."""
    dice = random.Random(48)
    s = Sheet(24, 24)
    for _ in range(120):
        r, angle = abs(dice.gauss(0, 4.6)), dice.uniform(0, 6.28)
        x, y = round(11.5 + r * math.cos(angle)), round(11.5 + r * math.sin(angle))
        color = rgb(dice.choice(("7ba63a", "93bd50", "aed06c", "6c9632")))
        s.dot(x, y, color, False)
        if dice.random() < 0.6:
            s.dot(x, y + 1, shade(color, 0.72), False)
    return s


def pulp():
    """Fine grain for everything that only has its own colors."""
    dice = random.Random(51)
    s = Sheet(24, 24)
    for y, row in enumerate(clouds(24, 24, 52, 5, 0.91, 1.0, 3)):
        for x, value in enumerate(row):
            s.dot(x, y, gray(value + dice.choice((-0.03, 0, 0, 0.02))))
    return s


def fibre():
    """Meat: long fibers with fat between them."""
    dice = random.Random(53)
    s = Sheet(24, 24)
    for y in range(24):
        tone, left = 0.9, 0
        for x in range(24):
            if left == 0:
                tone, left = dice.choice((0.78, 0.86, 0.92, 0.96, 1.0)), dice.randrange(4, 10)
            left -= 1
            s.dot(x, y, gray(tone))
    return s


def cut():
    """The inside of a food where it was bitten off, full of pores."""
    dice = random.Random(54)
    s = Sheet(24, 16)
    for y in range(16):
        for x in range(24):
            s.dot(x, y, gray(dice.choice((0.94, 0.97, 1.0, 1.0))))
    for _ in range(30):
        x, y = dice.randrange(24), dice.randrange(16)
        s.dot(x, y, gray(0.76)).dot(x + 1, y, gray(0.84)).dot(x, (y + 1) % 16, gray(0.90))
    return s


def leaf():
    """A leaf of parsley."""
    c = {"a": rgb("2f6a28"), "b": rgb("458a34"), "c": rgb("62ab46"), "d": rgb("86c860")}
    return Sheet(11, 11).stamp("""
    ab
 ab bcb ab
abcbbdbbcb
 bdcbcbcdb
abbdccccbba
bcdcdcdcdcb
 bbcdcdcbb
   bcccb
    bcb
     a
     a
""", 0, 0, c)


def lemon():
    """Half a lemon from the side of the cut."""
    s = Sheet(15, 15)
    for y in range(15):
        for x in range(15):
            a, b = x - 7, y - 7
            r, turn = math.hypot(a, b), math.atan2(b, a) / (2 * math.pi) * 8
            if r > 7.4:
                continue
            part = abs(turn - round(turn))
            color = "eec62c" if r > 6.5 else "fff8dc" if r > 5.4 or r < 1.1 or part < 0.09 + 0.25 / max(r, 1) else "f9e366" if (x + y) % 3 else "f3d748"
            s.dot(x, y, rgb(color))
    return s


def sugar():
    dice = random.Random(55)
    s = Sheet(8, 8)
    for y in range(8):
        for x in range(8):
            s.dot(x, y, rgb(dice.choice(("ffffff", "f6f6fa", "eceef4", "ffffff"))))
    return s


GOLDEN = [rgb(c) for c in ("b06a20", "cc7e26", "dc9030", "eaa640", "f4bc5e")]


def tile(name, make, wide, high):
    s = make()
    if (s.wide, s.high) != (wide, high):
        raise ValueError(f"{name} is {s.wide} by {s.high}, Tile.java says {wide} by {high}")
    return s


DRAWINGS = {
    "white": lambda: Sheet(4, 4, b"\xff\xff\xff\xff"),
    "rim": lambda: rim(WHITE, 1), "rimblue": lambda: rim(COBALT, 2),
    "well": lambda: well(WHITE, 3), "wellblue": lambda: well(COBALT, 4),
    "bowl": lambda: bowl(WHITE, 5), "bowlblue": lambda: bowl(COBALT, 6),
    "inner": inner, "ground": lambda: medal(31, WHITE, 15, 12), "brim": brim, "saucer": lambda: medal(27, WHITE, 16, 10), "cup": cup, "glaze": plain,
    "copper": copper, "engraved": engraved, "tin": tin, "steel": steel, "gold": gold,
    "crumb": crumb, "crust": crust, "dough": dough, "sesame": sesame, "broth": broth, "swirl": swirl, "yoghurt": yoghurt, "grains": grains, "eggs": eggs,
    "skin": skin, "pita": pita, "roll": roll, "threads": lambda: threads(GOLDEN, 42, 230), "noodles": lambda: threads([gray(v) for v in (0.66, 0.84, 0.92, 1.0)], 43, 95),
    "melt": melt, "flaky": flaky, "layers": layers, "nuts": nuts, "sprinkle": sprinkle, "pulp": pulp, "fibre": fibre, "cut": cut, "leaf": leaf, "lemon": lemon,
    "sugar": sugar,
    "lines": lines, "clear": clear, "tea": tea, "teatop": teatop, "coffee": coffee, "foam": foam,
}


def pictures(java):
    """java is the text of Tile.java."""
    size = int(re.search(r"SHEET = (\d+);", java).group(1))
    rows = [[CLEAR] * size for _ in range(size)]
    for name, x, y, wide, high in re.findall(r"^    ([A-Z]+)\((\d+), (\d+), (\d+), (\d+)(?:, true)?\)[,;]", java, re.M):
        x, y, wide, high = (int(v) for v in (x, y, wide, high))
        if name == "ALL":
            continue
        s = tile(name, DRAWINGS[name.lower()], wide, high)
        for j, row in enumerate(s.rows):
            rows[y + j][x:x + wide] = row
    yield "entity/table", [rows], 0
