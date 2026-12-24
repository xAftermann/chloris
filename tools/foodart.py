# Chloris
# woldan wno91x xafterman xaeonn
# Copyright 2026. All rights reserved.
"""The pictures of the kitchen: crops in four steps, fruit, seeds, dishes, drinks and the icons of the effects.

In: nothing. Out: pictures(), the name of every texture with its frames of RGBA pixels and the ticks per frame.
Drawn in the tones of floraart: 0 to 4 is the main color from shadow to light, a to e the second one, s to w the third.
INVARIANT: every item gets its rim from outlined, darker and colder than the color beside it, so all of them fit together.
INVARIANT: drawings stay within 14 of 16 pixels, the rim needs the rest.
"""
from floraart import CLEAR, Picture, ramp


def outlined(dots):
    """A dark rim around the drawing, taken from the color it touches."""
    high, wide = len(dots), len(dots[0])
    result = [list(row) for row in dots]
    for y in range(high):
        for x in range(wide):
            if dots[y][x][3]:
                continue
            near = [dots[j][i] for i, j in ((x, y - 1), (x - 1, y), (x + 1, y), (x, y + 1)) if 0 <= i < wide and 0 <= j < high and dots[j][i][3] > 200]
            if near:
                r, g, b = (sum(p[k] for p in near) / len(near) for k in range(3))
                result[y][x] = bytes((round(r * 0.34 + 8), round(g * 0.28 + 4), round(b * 0.36 + 16), 255))
    return result


class Plate(Picture):
    """A picture made of layers, each with its own colors."""

    def draw(self, drawing, main=None, second=None, third=None, x=0, y=0):
        self.colors(main, second, third)
        for j, line in enumerate(line.strip() for line in drawing.strip().splitlines()):
            for i, letter in enumerate(line):
                self.dot(x + i, y + j, letter)
        return self

    def spots(self, color, tones, *places):
        """Single pixels, tones is used in turn."""
        self.colors(color)
        for n, (x, y) in enumerate(places):
            self.dot(x, y, tones[n % len(tones)])
        return self

    def bloom(self, color, x, y, heart="ffe27a"):
        """A blossom of five pixels."""
        self.colors(color, heart)
        for dx, dy, tone in ((0, -1, "4"), (-1, 0, "3"), (1, 0, "3"), (0, 1, "2"), (0, 0, "d")):
            self.dot(x + dx, y + dy, tone)
        return self

    def berry(self, color, x, y):
        self.colors(color)
        for dx, dy, tone in ((0, 0, "4"), (1, 0, "3"), (0, 1, "2"), (1, 1, "1")):
            self.dot(x + dx, y + dy, tone)
        return self

    def done(self):
        return outlined(self.dots)


CUP = """
    ................
    ................
    ................
    ................
    ..eeeeeeeee.....
    .e233444332dc...
    .ed2233332dcbdc.
    .eedddddddccb.c.
    .eeddddddccba.c.
    .eeddddddccbacb.
    ..eeddddccbbb...
    ..eeddddccba....
    ...ddddccba.....
    ..eeddddccccba..
    ...ccbbbbbbba...
    ................"""
GLASS = """
    ................
    ................
    ...eddddddde....
    ...d3444432c....
    ...d3443322c....
    ...d3433322c....
    ...d3433222c....
    ...d3433222c....
    ....c33222b.....
    ....c33222b.....
    ....c32221b.....
    ....c22211b.....
    ....b22111b.....
    ....bbaaaab.....
    ................
    ................"""
FLASK = """
    ................
    ......vuts......
    ......vuts......
    .....eddccb.....
    ......edcb......
    ......edcb......
    .....e33c2b.....
    ....e334322b....
    ...e34443322b...
    ...d34433222b...
    ...d33433221b...
    ...c33332221b...
    ....c222211b....
    .....bbaaab.....
    ................
    ................"""
VIAL = """
    ................
    .......vut......
    .......uts......
    ......eddcb.....
    .......edb......
    ......e43cb.....
    ......d432b.....
    ......d433b.....
    .....e44332b....
    .....d43332b....
    .....d43322b....
    .....c33221b....
    ......bbaab.....
    ................
    ................
    ................"""
BOWL = """
    ................
    ................
    ................
    ................
    ....34444433....
    ..e3344433322c..
    .ed2333332221cb.
    .eedd222211ccbb.
    .eeeddddddccbba.
    ..eedddddccbba..
    ..deedddccbbba..
    ...deddccbbba...
    ....dcccbbba....
    .....bbbbaa.....
    ................
    ................"""
TULIP = """
    ................
    ................
    ....vwwwwwv.....
    ....d43332c.....
    ....d43322c.....
    .....d332c......
    .....d322c......
    ....d43322c.....
    ....d43322c.....
    ....d33221c.....
    .....d221c......
    ..eeedddddccc...
    .eddddccccccbb..
    ...bbbbbbbbb....
    ................
    ................"""
RING = """
    ................
    .....33443......
    ...344433332....
    ..34333223332...
    ..4332....2331..
    .4332......3321.
    .333........331.
    .332........321.
    .333........321.
    .2332......3221.
    ..2332....3221..
    ..23333233321...
    ...22333221.....
    .....21221......
    ................
    ................"""
DISC = """
    ................
    ................
    ....eeeeeeee....
    ..ee44343344dd..
    .e443343334332d.
    .d433433343332c.
    ed343334333323dc
    ed433343334332cc
    dd334333433323cb
    .d333433333232c.
    .c332333323322b.
    ..cc2332232bbb..
    ....ccccbbbb....
    ................
    ................
    ................"""
TART = """
    ................
    ................
    ................
    ................
    ....33444433....
    ..33443333322...
    .e3333333322221.
    .deedccccccbbca.
    .cdedcdcbcbcbba.
    ..cddcdcbcbcba..
    ..bcdcdcbcbcba..
    ...bcccbbbbaa...
    ................
    ................
    ................
    ................"""
TOAST = """
    ................
    ................
    ...eeeedddd.....
    ..e444433333d...
    .e44433333322c..
    .e44333333222c..
    .ed4333322222c..
    ..d433332222c...
    ..d433332222c...
    ..d433322222c...
    ..d333322221c...
    ..c333222211b...
    ..ccccbbbbbbb...
    ...bbbbaaaaa....
    ................
    ................"""
CAKE = """
    ................
    ................
    ................
    .....444433.....
    ...4444433333...
    ..444433333322..
    ..dd3333322bb...
    ..eddddccccbba..
    ..eeddccccbbba..
    ..3333222222111.
    ..eeddddcccbba..
    ..eeddddccbbba..
    ..ddddccccbbaa..
    ...ccbbbbbaaa...
    ................
    ................"""


def tea(liquid, cup, *flowers):
    p = Plate().draw(CUP, liquid, cup)
    for color, x, y in flowers:
        p.bloom(color, x, y) if y > 5 else p.spots(color, "43", (x, y), (x + 1, y))
    return p


def steaming(dots, spots):
    """Four frames of two wisps that wander up and fade."""
    frames = []
    for n in range(4):
        frame = [list(row) for row in dots]
        for x, high in spots:
            for i in range(4):
                y = high - (n + i * 2) % 5
                sway = (0, 1, 1, 0, -1)[(n + i * 2) % 5]
                alpha = (210, 170, 130, 90, 50)[(n + i * 2) % 5]
                if 0 <= y < 16 and not frame[y][x + sway][3]:
                    frame[y][x + sway] = bytes((250, 250, 252, alpha))
        frames.append(frame)
    return frames


def drinks():
    white, mint, clay, blue = "e8e6ee", "c8e0d0", "c87850", "a8c0e0"
    for name, p in (
            ("lavender_calming_tea", tea("b48ad8", white, ("8f6ad0", 4, 5), ("8f6ad0", 7, 6), ("8a5cd0", 5, 10))),
            ("hibiscus_ruby_tea", tea("cc1f48", "f0dcd8", ("f05a70", 5, 5), ("e83a5a", 5, 10))),
            ("chamomile_honey_tea", tea("eab030", mint, ("ffffff", 4, 5), ("fafafa", 7, 6), ("f8f8f0", 5, 10))),
            ("jasmine_green_tea", tea("a4bc48", blue, ("f8f8f0", 5, 5), ("f4f4ea", 5, 10))),
            ("cinder_spice_chai", tea("b86a34", clay, ("f0d0a0", 4, 5), ("ff8a3c", 5, 10)))):
        yield name, steaming(p.done(), ((4, 3), (8, 3))), 5
    p = Plate().draw(FLASK, "6a98e8", "c8dcf0", "8a6a48").spots("eafcff", "43", (6, 8), (8, 10), (5, 10), (9, 8), (7, 11))
    lit = [Plate().draw(FLASK, "6a98e8", "c8dcf0", "8a6a48").spots("eafcff", "43", *places).done() for places in (
        ((6, 8), (8, 10), (5, 11)), ((6, 7), (8, 9), (9, 11)), ((7, 7), (9, 9), (6, 11)), ((8, 7), (5, 9), (7, 11)))]
    yield "moonbloom_night_elixir", lit, 8
    lit = [Plate().draw(VIAL, "f0dc88", "e0eaf4", "a88454").spots("ffffff", "4", *places).done() for places in (
        ((7, 6), (6, 9)), ((8, 7), (7, 10)), ((7, 8), (8, 11)), ((8, 9), (6, 10)))]
    yield "starlight_dew_tonic", lit, 6
    p = Plate().draw(GLASS, "b04a98", "dce8f0").draw("4\n3\n4\n3\n4", "f4f4f4", x=9, y=0).berry("4458c8", 4, 1).berry("e8384c", 6, 1)
    yield "berry_smoothie", [p.done()], 0
    p = Plate().draw(GLASS, "f4d448", "dceef4").draw("..4..\n.343.\n34343\n.232.\n2...1", "f8c828", x=2, y=0).spots("ffffff", "4", (6, 6), (8, 9), (5, 9))
    yield "starfruit_cooler", [p.done()], 0
    p = Plate().draw(TULIP, "c8400f", "dce8f0", "e8c35a").spots("ffb060", "43", (6, 4), (6, 8), (7, 9))
    yield "turkish_tea", steaming(p.done(), ((6, 1), (9, 1))), 5
    p = Plate().draw(CUP, "8a5a34", "f0ece4").draw("..44433..\n.4b33b332\n..33332..", "c89a68", "a87848", x=2, y=5)
    p.spots("2f5cb0", "2", (3, 9), (5, 11), (7, 9), (9, 11), (6, 13), (4, 13), (8, 13)).spots("d0382c", "3", (4, 10), (6, 10), (8, 10))
    yield "turkish_coffee", steaming(p.done(), ((4, 3), (8, 3))), 5
    p = Plate().draw(GLASS, "f2f2ee", "c8dcec").draw("..444..\n.44343.\n4434434", "ffffff", x=4, y=0)
    yield "ayran", [leafy(p, (8, 1), (7, 0)).done()], 0


def leafy(p, *places):
    p.colors(green="4f9a3a")
    for x, y in places:
        p.dot(x, y, "w").dot(x + 1, y, "u")
    return p


def dishes():
    crust, wood, bread, cream = "d8964a", "8a5a34", "d89a54", "fff2d8"
    p = Plate().draw(TART, cream, crust)
    for x, y in ((4, 4), (8, 3), (11, 5), (6, 6)):
        p.berry("e42a40", x, y)
    yield "strawberry_cream_tart", leafy(p, (4, 3), (8, 2))
    p = Plate()
    for y in (10, 7, 4):
        p.draw("..eeeedddddd..\n.e44433333322c\n.d33332222221b\n..cccbbbbbba..", "e8b060", "b87434", x=1, y=y)
    p.draw("..4433..\n.443322.\n...32...\n...2....", "f8d860", x=4, y=3)
    for x, y in ((5, 2), (8, 2), (10, 6), (3, 9)):
        p.berry("4458c8", x, y)
    yield "blueberry_pancake_stack", p
    p = Plate().draw(TOAST, "e8b874", bread).draw(".43333.\n4433332\n4333322\n4333222\n.332222\n.33222.\n..222..", "d42a50", x=3, y=4)
    yield "rose_petal_jam_toast", p.spots("ffb0c0", "43", (5, 5), (8, 7), (6, 9))
    p = Plate()
    for x, y in ((3, 4), (9, 3), (6, 8), (11, 9), (2, 11)):
        p.draw(".34.\n34e4\n2d33\n.21.", "8a5cd8", "f8f4ff", x=x - 1, y=y - 1)
    yield "candied_violets", p.spots("ffffff", "4", (3, 3), (9, 2), (6, 7), (11, 8), (2, 10))
    p = Plate().draw("eeeeeeeeeeeeee\neddddddddddddb\nedbbbbbbbbbbdb", second="e8d0b0", x=1, y=9).draw(
        "eddddddddddccb\neddddddddddccb\ncccccccbbbbbba", second="e8c8c0", x=1, y=11)
    for x, color in ((1, "f08cb0"), (5, "a8d080"), (9, "b494e8")):
        p.draw(".444.\n43332\neeeed\n43322\n.221.", color, "fff8f0", x=x + 0, y=5)
    p.draw(".444.\n43332\neeeed\n43322\n.221.", "f8d070", "fff8f0", x=3, y=1).draw(".444.\n43332\neeeed\n43322\n.221.", "88c8e8", "fff8f0", x=8, y=1)
    yield "floral_macaron_box", p
    p = Plate().draw("""
        ......44........
        .....4433.......
        .....4332.......
        ...4443332233...
        ..444333233322..
        .44433332333221.
        .43333322332221.
        .3333322233221..
        ..dcdcbcbcbca...
        ..edcdcbcbcba...
        ..edcdcbcbca....
        ...dcbcbbba.....""", "dc8c34", "b46a30", x=1, y=2).spots("4a2c1c", "21", (7, 6), (9, 7), (5, 8), (11, 7))
    yield "vanilla_bean_brioche", p
    p = Plate().draw(CAKE, "f0a83c", "c88448").draw(".34.\n3d42\n2dd1\n.21.", "7a3a6e", "f08a90", x=5, y=1).draw("34\n21", "7a3a6e", x=10, y=3)
    yield "honeyed_fig_cake", p.spots("ffd870", "43", (3, 7), (6, 8), (9, 7), (11, 8))
    p = Plate().draw(TOAST, "ecc484", bread)
    for x, y in ((3, 4), (7, 4), (5, 8), (9, 8)):
        p.draw("443\n432\n321", "ee6a20", x=x, y=y).spots("ffd070", "4", (x + 1, y + 1))
    yield "sun_tomato_bruschetta", leafy(p, (6, 6), (9, 7), (4, 10))
    p = Plate().draw(BOWL, "f8d8e8", "a8c8d8").draw(".44433.\n4443332\n4433322\n4333222\n3332222", "f060a8", x=2, y=1).draw(
        ".4443.\n444332\n443322\n433222", "fff0f6", x=8, y=2)
    yield "dragonfruit_sorbet", p.spots("3a2030", "10", (9, 4), (11, 3), (12, 5), (10, 5), (4, 3), (6, 4))
    p = Plate().draw(TART, "fff0c0", crust).draw("...4...\n..444..\n4443432\n.43332.\n..332..\n.43.21.", "f8cc28", x=5, y=2)
    yield "starfruit_tartlet", p.spots("fffce0", "4", (8, 4), (7, 5))
    p = Plate().draw("""
        ..eeeeeeeeee....
        .e4d3e4d3e42c...
        ed3e4d3d4e3d2c..
        e33d3e3d3d2d2c..
        d222222222221b..
        d211121112111b..
        ceeddddddcccba..
        ceeddddddcccba..
        .cccccbbbbbaa...""", "e0ac68", "c8ccd8", x=1, y=4).draw("22222222222\n21112111211", "5a2468", x=2, y=8)
    yield "blackberry_crumble", p.berry("6a2c78", 5, 3).berry("6a2c78", 9, 4)
    p = Plate().draw(BOWL, "f8e088", "d8d4e0").draw("..3322..\n.332221.\n..2211..", "b86c24", x=4, y=4)
    yield "vanilla_custard", p.spots("4a2c1c", "21", (4, 6), (11, 6), (9, 7)).spots("ffe8a8", "4", (6, 4))
    p = Plate()
    for x, y in ((1, 5), (8, 3), (5, 9)):
        p.draw("..32..\n.4332.\n43ed32\n3edd22\n3dcc21\n.3221.", "8a3c70", "f48890", x=x, y=y)
    p.draw("43\n3.\n2", "f8b838", x=3, y=6).draw("443\n.32\n..2", "f8b838", x=9, y=4).draw("43\n33\n.2", "f8b838", x=7, y=10)
    yield "honey_glazed_figs", p
    p = Plate().draw("""
        .4.44.44.44.4..
        444333333333332
        .43333333333321
        443333333333322
        .43333333333321
        433333333333222
        .33333333332221
        333222222222211
        .2.22.22.22.1..""", "ecca84", x=0, y=4)
    yield "violet_shortbread", p.bloom("8a5cd0", 4, 7).bloom("a070e0", 10, 8).spots("ffffff", "4", (7, 6), (7, 10), (12, 6))
    soup = Plate().draw(BOWL, "c89a64", wood).draw(".eee.\needee\nedede\n.eee.", second="f0dcbc", x=3, y=3).draw("eee\nede\neee", second="f0dcbc", x=9, y=5)
    yield "lotus_truffle_soup", leafy(soup.spots("4a3028", "321", (8, 4), (9, 4), (7, 6), (12, 5), (5, 7)), (6, 7))
    p = Plate().draw(BOWL, "6cb040", wood).draw("..44..33...4\n.4433443.443\n443233223322\n332212232211", "7cc04a", x=2, y=2)
    p.berry("ee6a20", 5, 4).berry("e8384c", 10, 4).bloom("a070e0", 8, 4).spots("f8e070", "43", (3, 5), (12, 6), (7, 6))
    yield "botanical_garden_salad", p
    p = Plate().draw(BOWL, "a86c38", wood).draw(".433.\n43332\n.edc.\n.edc.", "b8584a", "f0dcc0", x=3, y=2).draw("443\n332\n.d.", "c89868", "f0dcc0", x=9, y=4)
    yield "wild_herb_stew", leafy(p, (7, 5), (5, 7), (11, 7), (8, 3))
    p = Plate().draw(BOWL, "ea6420", "d8d4e0").draw(".444..\n4..44.\n.44...", "ffe8c0", x=5, y=5)
    yield "sun_tomato_soup", leafy(p, (8, 5), (10, 6))
    p = Plate().draw("""
        .......4443.....
        .....44433322...
        ...4443333322...
        ..44333e333221..
        .4433e33333221..
        .433e333333221..
        .433333333221...
        .33333333221....
        ..3332222211....
        ..e2222111......
        .ee.111.........
        eed.............
        .e..............""", "a44c28", "f8ecd8", x=2, y=1).spots("ffb840", "433", (8, 2), (6, 4), (9, 4), (5, 7), (10, 6), (7, 6), (7, 8))
    yield "nectar_glazed_roast", leafy(p, (10, 11), (12, 10), (9, 12))
    p = Plate().draw("..eeeeeeeeeeee..\n.eddddddddddddc.\n.cddddddddddccb.\n..bbbbbbbbbbba..", second="d4dce8", x=0, y=10)
    for x, y in ((1, 6), (9, 6), (5, 4)):
        p.draw(".343.\n4eed2\n3edd2\n33221\n.221.", "7a3a6e", "f8ecd0", x=x, y=y)
    yield "stuffed_fig_platter", leafy(p.berry("e42a40", 7, 10).berry("4458c8", 3, 11).berry("6a2c78", 11, 11), (5, 11), (9, 11))
    p = Plate()
    for x, y in ((1, 1), (8, 2), (4, 8), (10, 9)):
        p.draw(".444.\n43a32\n3a4a2\n43a32\n.221.", "f0cc84", "a86c34", x=x, y=y)
    yield "lotus_root_chips", p
    copper, dough = "c8713c", "f2e2bc"
    p = Plate().draw(BOWL, "e08c28", "d8d4e0").draw("..444..\n.4...4.\n4..44..\n.4.....", "f0b050", x=3, y=4).draw(".33.\n3223\n..2.", "c42e1a", x=8, y=4)
    yield "lentil_soup", leafy(p, (5, 6), (9, 7))
    p = Plate().draw(BOWL, "e4562a", copper).draw(".444.\n4ee44\n4ed44\n.444.", "fff6e4", "f8c838", x=3, y=3).draw(".44.\n4ee4\n.44.", "fff6e4", "f8c838", x=9, y=4)
    p.spots("4f9a3a", "432", (8, 4), (8, 7), (5, 7), (11, 7), (12, 5)).spots("c4321e", "2", (4, 7), (8, 5), (7, 7))
    yield "menemen", p
    p = Plate().draw(BOWL, "f8f4ea", "7a9cc8")
    for x, y in ((3, 5), (7, 4), (10, 6), (5, 7), (8, 7), (11, 4)):
        p.draw(".4.\n343\n.2.", "e8cc94", x=x - 1, y=y - 1)
    yield "manti", leafy(p.spots("d8401a", "4323", (5, 5), (6, 6), (9, 5), (9, 6), (4, 6), (12, 5), (7, 6), (6, 4)), (7, 7))
    p = Plate().draw(BOWL, "dca84c", "d8d4e0").draw("""
        ....4443...
        ..44343332.
        .4434333432
        44343433332
        .3433343332""", "e0ac50", x=2, y=2)
    for x, y in ((5, 3), (9, 4), (6, 5), (4, 6), (10, 6)):
        p.berry("f4dca0", x, y)
    yield "bulgur_pilaf", leafy(p.spots("d8401a", "3", (8, 3), (8, 6), (11, 5)), (7, 4))
    p = Plate().draw("..eeeeeeeeeeee..\n.eddddddddddddc.\n.cddddddddddccb.\n..bbbbbbbbbbba..", second="d4dce8", x=0, y=11)
    pepper = "..eded..\n.eddede.\n34444332\n44333332\n43333322\n43332321\n.3332221\n.332221.\n..2221.."
    p.draw(pepper, "5e9c34", dough, x=1, y=4).draw(pepper, "d03a22", dough, x=8, y=3).spots("4f9a3a", "4", (4, 5), (11, 4)).spots("d8401a", "3", (3, 4), (12, 5))
    yield "stuffed_peppers", p
    p = Plate().draw(DISC, "b8482a", "e4b878").spots("e87850", "4", (5, 4), (9, 5), (4, 8), (11, 8), (7, 10)).spots("6a2418", "2", (7, 5), (10, 7), (5, 9), (9, 9))
    p.draw("..w.\n.wvu\nwvut\n.ut.", third="e8d840", x=11, y=9)
    yield "lahmacun", leafy(p, (4, 5), (8, 7), (6, 8), (10, 4))
    yield "simit", ring("c4772c", "f8e8c0")
    p = Plate()
    for x, y in ((1, 7), (8, 8), (5, 2)):
        p.draw("""
            ..433..
            .443332
            4443322
            eccccdb
            ebcbccb
            eccccda
            .bbbba.""", "e4a43c", "c87c2c", x=x, y=y).spots("74a834", "432", (x + 3, y), (x + 2, y + 1), (x + 4, y + 1), (x + 3, y + 2), (x + 3, y + 1))
    yield "baklava", p
    p = Plate().draw(DISC, "e8862a", "ccd4e0").spots("f8b860", "43", (4, 4), (8, 4), (11, 6), (3, 8), (6, 9), (10, 10), (5, 6), (12, 8))
    p.draw("..43..\n.4332.\n433232\n.3322.\n..22..", "78ac38", x=5, y=5).draw("44\n43\n33\n.3", "fff6e0", x=12, y=9)
    yield "kunefe", p
    p = Plate().draw(TOAST, "ecc080", bread).draw(".4433.\n443332\n433e32\n3e3322\n.2221.", "5c3c34", "b89068", x=2, y=4).draw(
        ".433.\n43e32\n33322\n.221.", "5c3c34", "b89068", x=7, y=7)
    yield "truffle_toast", leafy(p, (8, 5), (5, 10))
    p = Plate().draw("""
        ................
        ................
        ................
        ................
        ..eeeeeeeee.....
        .ecbbbbbbbdc....
        .edcbbbbbdcbdc..
        .eedddddddccb.c.
        .eeddddddccba.c.
        .eeddddddccbacb.
        ..eeddddccbbb...
        ..eeddddccba....
        ...ddddccba.....
        ....cbbbba......""", second="e8e6ee")
    yield "tea_cup", p.bloom("7aa0d8", 5, 9)


def ring(crust, seeds):
    p = Plate().draw(RING, crust)
    return p.spots(seeds, "434", (5, 2), (8, 1), (10, 3), (12, 4), (13, 7), (12, 10), (10, 12), (7, 13), (4, 11), (2, 9), (1, 6), (3, 3), (3, 6), (12, 6), (6, 11), (9, 2))


def raw():
    """What waits for the oven, paler than what comes out of it, and the small things of the kitchen."""
    dough = "f0dcb4"
    yield "raw_simit", ring("ecd2a0", "fffaea")
    yield "raw_lahmacun", Plate().draw(DISC, "d87864", dough).spots("e42a1c", "3", (5, 4), (9, 5), (4, 8), (11, 8), (7, 10)).spots("4f9a3a", "4", (7, 5), (10, 7), (5, 9), (8, 8))
    p = Plate()
    for x, y in ((1, 7), (8, 8), (5, 2)):
        p.draw("..433..\n.443332\n4443322\neccccdb\nebcbccb\neccccda\n.bbbba.", "f6e6c4", "dcc090", x=x, y=y).spots("90b858", "43", (x + 3, y + 1), (x + 2, y + 1))
    yield "raw_baklava", p
    yield "raw_kunefe", Plate().draw(DISC, "f4e2b8", "ccd4e0").spots("ffffff", "4", (4, 4), (8, 4), (11, 6), (3, 8), (6, 9), (10, 10), (5, 6), (12, 8)).spots("dcc48c", "2", (6, 5), (9, 7), (5, 8), (8, 9))
    yield "tea_glass", Plate().draw("""
        ................
        ................
        ....vwwwwwv.....
        ....d.e...c.....
        ....d.e...c.....
        .....d.e.c......
        .....d.e.c......
        ....d.e...c.....
        ....d.e...c.....
        ....d.....c.....
        .....dcccc......
        ..eeedddddccc...
        .eddddccccccbb..
        ...bbbbbbbbb....""", second="c4dce8", third="e8c35a")
    p = Plate()
    for x, y in ((2, 3), (8, 2), (5, 7), (11, 7), (2, 10), (8, 11)):
        p.draw(".433.\n43133\n31332\n.221.", "6a3c20", x=x - 1, y=y - 1)
    yield "roasted_coffee", p


def ingredients():
    p = Plate()
    for n, (x, y) in enumerate(((2, 4), (6, 3), (10, 4), (4, 7), (8, 6), (12, 8), (2, 10), (6, 10), (10, 10), (7, 13), (4, 13), (11, 13))):
        p.draw("443\n321", ("dc7630", "e88c3c", "cc6428")[n % 3], x=x - 1, y=y - 1)
    yield "lentils", p
    p = Plate()
    for x, y in ((2, 3), (8, 2), (5, 7), (11, 6), (2, 10), (8, 11)):
        p.draw(".44.\n4433\n4322\n.21.\n..2.", "e6c67e", x=x, y=y - 1)
    yield "chickpeas", p
    p = Plate().draw("""
        ..........vw..
        .........vu...
        ......uvvu....
        ....34vuv32...
        ...3443443321.
        ..34433333321.
        ..4433333332..
        ..443333332...
        ..44333332....
        ..3433332.....
        ..333332......
        ...3322.......
        ...321........
        ..32..........""", "dc2a1c", third="4f8f34", x=1, y=1).spots("ffc0a0", "4", (5, 6), (4, 7), (4, 8))
    yield "red_pepper", p
    p = Plate().draw("""
        ......vw......
        .....vwv......
        ......vu......
        .....3432.....
        ...34434332...
        ..3443343332..
        .344334333322.
        .344334333321.
        .343334333321.
        .334333432321.
        ..3343343221..
        ...33343221...
        .....d.d......
        ....d.d.d.....""", "d08c3c", "e8d8b8", "8ab048", x=1, y=1)
    yield "onion", p
    p = Plate(green="3c9a48").stem((7, 14), (7, 9), (8, 4))
    leaf = "..vw..\n.wvvw.\nvwuvvu\n.vvut.\n..ut.."
    for x, y in ((4, 11), (11, 10), (4, 7), (11, 6), (8, 3)):
        p.stamp(leaf, x, y, x > 7)
    yield "fresh_mint", p
    p = Plate()
    for n, (x, y) in enumerate(((3, 3), (8, 2), (12, 5), (5, 7), (9, 7), (2, 10), (12, 10), (6, 12), (10, 13))):
        p.draw(".44\n443\n32." if n % 2 else "44.\n344\n.23", "f2dfae", x=x - 1, y=y - 1)
    yield "sesame", p
    p = Plate(green="6aa83c").stem((8, 14), (8, 9), (7, 5)).draw("""
        ......w.......
        .....wvv......
        .....wvu......
        ......vu...ww.
        .vw...v..wvvu.
        wvvvw.v.wvvut.
        vuvvvwvwvvut..
        .tuuvvvvuut...
        ...ttuvut.....""", third="78b444", x=1, y=1).draw("""
        ..vvw.....
        vvvuvw..ww
        .uuvvvwvvu
        ...tuvvut.""", third="4f8e34", x=3, y=9)
    yield "tea_leaves", p
    p = Plate()
    for x, y in ((2, 3), (8, 2), (5, 7), (11, 7), (2, 10), (8, 11)):
        p.draw(".433.\n43133\n31332\n.221.", "b4b878", x=x - 1, y=y - 1)
    yield "coffee_beans", p
    p = Plate()
    for x, y in ((1, 2), (9, 3), (4, 8), (10, 9)):
        p.draw("..33..\n.4ee2.\n44ed32\n43ed22\n.3dc2.\n..21..", "e4cca4", "86b444", x=x, y=y - 1)
    yield "pistachio", p
    for name, main, second in (("lavender_petals", "a07ae0", "e0ccff"), ("rose_petals", "dc4264", "ffc0cc"), ("violet_petals", "7040c0", "c8a8f4")):
        p = Plate()
        for x, y, flip in ((1, 3, 0), (8, 1, 1), (5, 6, 1), (10, 7, 0), (2, 10, 1), (8, 11, 0)):
            drawing = ".344\n3442\n332.\n.1.." if not flip else "443.\n2443\n.233\n..1."
            p.draw(drawing, main, x=x, y=y).colors(second).dot(x + 1 + flip, y + 1, "2")
        yield name, p
    p = Plate().draw("""
        ....vw.wv.......
        ...uvvwvvut.....
        ....uvuvut......
        ...3v4u43v2.....
        ..3444443332...
        ..44e443e332....
        ..4444433332...
        ..4e444e3332....
        ...444333e2.....
        ...44e43332.....
        ....443322......
        .....4e32.......
        ......32........""", "e42a40", "ffe08a", "4f9a3a", x=1, y=1)
    yield "strawberry", p
    p = Plate()
    for x, y in ((2, 6), (8, 5), (5, 9), (6, 2), (10, 9)):
        p.draw(".343.\n34a32\n3aba2\n23a21\n.121.", "4a60d0", "28305c", x=x - 1, y=y - 1)
    yield "blueberry", leafy(p, (4, 3), (3, 4), (11, 3), (12, 4))
    p = Plate().draw("""
        ....vw.wv....
        ...uvvwvut...
        ....uvvut....
        ...3423432...
        ..342342321..
        ..231231212..
        ..342342321..
        ..231231212..
        ...3423421...
        ...2312312...
        ....34232....
        .....121.....""", "6a2a80", third="4f9a3a", x=1, y=2)
    yield "blackberry", p
    p = Plate().draw("""
        ......vu......
        ......ut......
        .....332......
        ....34332.....
        ...3443322....
        ..344433322...
        .34443333221..
        .34433333221..
        .33433332221..
        .33333322211..
        ..332222211...
        ...2222111....""", "7a3a72", third="6a9a3a", x=1, y=2).spots("e890a0", "32", (5, 8), (9, 7), (7, 11))
    yield "sweet_fig", p
    p = Plate().draw("""
        .....v.w.v....
        ....vuvwvut...
        ...33.uvt32...
        ..344443332...
        .34444333332..
        .44443333322..
        .44433333322..
        .43433333221..
        .33333332221..
        ..333322221...
        ...2222211....""", "f28a1c", third="4f9a3a", x=1, y=2).spots("ffe890", "4", (4, 6), (5, 5), (4, 7))
    yield "sun_tomato", p
    p = Plate().draw("""
        ........443...
        ......4443322.
        ....444433322.
        ..3443333221..
        .344433222....
        344433221.....
        43a34321......
        3aba3321......
        34a4a321......
        33aba21.......
        .33a21........
        ..221.........""", "ecd4ae", "8a5c44", x=1, y=2)
    yield "lotus_root", p
    p = Plate().draw("""
        ..........43..
        .........432..
        .43.....432...
        ..43...432....
        ..432..32.43..
        ...432432432..
        ...43243232...
        ....432432....
        ....43232.....
        .....321......
        .....21.......""", "5c3622", x=1, y=2).bloom("fbeec0", 4, 10).bloom("fff6d8", 12, 11)
    yield "vanilla_pod", p
    p = Plate().draw("""
        ......v.w.v...
        ..w...vvwv....
        ...v344433.v..
        ..v34444332u..
        .v344eeee332..
        ..34eedeed32v.
        .v3edeeeded2..
        ..3eeedeeed2u.
        .v3deeedeed2..
        ..33eedeed22v.
        ...33eeed221..
        ..v.332221.u..
        ......21......""", "e83484", "fbf6f8", "7cbc4a", x=1, y=1).spots("2c1c2c", "10", (5, 6), (8, 6), (6, 8), (9, 8), (7, 10), (5, 9), (8, 11))
    yield "dragonfruit", p
    p = Plate().draw("""
        ......44......
        ......443.....
        .....4433.....
        .....4433.....
        4444443333322.
        .444443333222.
        ..4444e33222..
        ...444333222..
        ...443333322..
        ..4443322332..
        ..443321.2332.
        .443211...221.
        .32.........1.""", "f6cc2c", "fffad0", x=1, y=1).spots("8a5a1c", "2", (7, 6), (6, 8), (9, 8))
    yield "starfruit", p
    for name, main in (("sweet_fig_seeds", "d8b070"), ("sun_tomato_seeds", "f0dca0"), ("dragonfruit_seeds", "3c2c44"), ("starfruit_seeds", "a8642c"), ("red_pepper_seeds", "f4e4b4")):
        p = Plate()
        for n, (x, y) in enumerate(((3, 3), (8, 2), (12, 5), (5, 7), (9, 7), (2, 11), (7, 11), (12, 10))):
            p.draw("43\n32" if n % 2 else "43\n321\n.1", main, x=x - 1, y=y)
        yield name, p


# ---------------------------------------------------------------- crops

def crop(name, step):
    """One of the four steps, 3 is ripe."""
    P = Picture
    if name == "strawberry_plant":
        p = P("e42a40", "fff6e8", "4a9438")
        p.stems(*[[(x, 15), (x + d, 15 - 2 - step * 2)] for x, d in ((3, -1), (8, 0), (13, 1))][: 3 if step else 3])
        for x, y in ((3, 13), (8, 12), (13, 13), (5, 10), (11, 10), (8, 8))[: (3, 5, 6, 6)[step]]:
            p.stamp(".wv.wv.\nwvuvvuv\nvuutuuv\n.ut.tu.", x, y)
        if step == 2:
            p.colors("f4f0ec", "f8d048").all("daisy5", (4, 9), (12, 10), (8, 6))
        if step == 3:
            p.all("uvwu\n3443\n4e32\n.32.", (4, 11), (12, 12), (8, 9), (2, 14), (14, 9))
        return p
    if name == "sun_tomato_vine":
        p = P("f28a1c", "ffe060", "4c8a34")
        top = (11, 7, 3, 1)[step]
        p.colors(green="8a6238").stem((8, 15), (8, top)).colors(green="4c8a34").stems([(7, 15), (6, 12), (9, 9), (7, top)], [(9, 15), (10, 12), (8, 8), (9, top + 1)])
        for x, y in ((5, 13), (11, 12), (4, 9), (12, 8), (5, 5), (11, 4), (8, 2))[: (2, 4, 6, 7)[step]]:
            p.stamp(".vw.v.\nvwvuvv\n.vutu.\nuv.ut.", x, y)
        if step == 2:
            p.all("e.e\n.d.\ne.e", (4, 7), (12, 6), (7, 4))
        if step == 3:
            p.all(".uv.\n3443\n4433\n3322\n.21.", (4, 11), (12, 10), (5, 6), (11, 5), (8, 13))
        return p
    if name == "lotus_root_crop":
        p = P("f0a0c4", "ffe070", "4a9a5a")
        ways = [[(8, 15), (7, 9 - step)], [(8, 15), (3, 11 - step * 2)], [(9, 15), (13, 12 - step * 2)], [(7, 15), (10, 6 - step)]][: (2, 3, 4, 4)[step]]
        p.stems(*ways)
        for way in ways:
            x, y = way[-1]
            p.stamp(".wvvvw.\nwvvuvvv\n.uuutu.", x, max(1, y))
        if step == 3:
            p.colors("ecd4ae", "8a5c44").all("344433\n4a4a42\n332221", (5, 14), (11, 14))
        return p
    if name in ROWS:
        return row(name, step)
    main, second, green, fruit = {
        "tea_bush": ("a4d850", "fffaf0", "3a7c34", "4.3\n343\n.3."), "coffee_bush": ("d02c24", "fffaf0", "2f7a3c", "34.\n2234\n.122"),
        "pistachio_bush": ("e8a088", "e8f0c0", "6a9848", ".4.4\n3433\n.3.2\n343.\n.2.."),
        "blueberry_bush": ("4a60d0", "f4f0ff", "3f8a4a", ".34\n343\n221"), "blackberry_bush": ("5a2470", "ffe4ee", "46783a", "343\n234\n343\n.2."),
        "fig_bush": ("7a3a72", "e8c0a0", "5a9040", ".v.\n343\n443\n332\n.2."), "vanilla_vine": ("5c3622", "fbeec0", "3f8f44", "4\n3\n4\n3\n2\n3\n1"),
        "starfruit_bush": ("f6cc2c", "f0a0d0", "4a8c3a", ".4.\n444\n.33\n3.2")}[name]
    p = P(main, second, green)
    top = (10, 6, 3, 2)[step]
    if name == "vanilla_vine":
        p.colors(green="8a6238").stem((8, 15), (8, (9, 5, 1, 0)[step])).colors(green=green).stem((7, 15), (9, 12), (7, 9), (9, 6) if step else (8, 10), (7, 3) if step > 1 else (8, 7))
    else:
        p.colors(green="7a5836").stems([(8, 15), (8, top + 3)], *([[(8, 13), (4, top + 4)], [(8, 12), (12, top + 4)]] if step else []))
        p.colors(green=green)
    spots = ((8, 10), (5, 12), (11, 12), (4, 8), (12, 8), (8, 6), (3, 5), (12, 4), (7, 3))
    for n, (x, y) in enumerate(spots[: (3, 6, 9, 9)[step]]):
        p.stamp("holly" if name == "blackberry_bush" else "oval6" if name in ("fig_bush", "vanilla_vine") else "oval", x, y + 1, x > 7)
    if step == 2:
        p.colors({"vanilla_vine": "f4ecb8", "fig_bush": "f0d8c0", "starfruit_bush": "e890c0"}.get(name, "f2eef6"), "f8d048")
        p.all("daisy5" if name != "vanilla_vine" else "star5", (4, 9), (12, 7), (8, 4))
    if step == 3:
        p.all(fruit, (4, 8), (11, 6), (8, 11), (6, 4), (13, 11), (3, 13))
    return p


ROWS = {"lentil_plant": ("b88848", "e8e4f8", "6aa04a"), "chickpea_plant": ("c8cc78", "f8f0f4", "5a9a58"), "pepper_plant": ("dc2a1c", "fffaf4", "3f8a3a"),
        "onion_plant": ("d08c3c", "f8f4ea", "5a9e54"), "mint_plant": ("b494e0", "e8d8f8", "3c9a48"), "sesame_plant": ("d8b878", "f8e4ee", "5c9640")}


def row(name, step):
    """Low plants of a field with three stems, each with leaves of its own shape."""
    p = Picture(*ROWS[name])
    tall = {"lentil_plant": (4, 7, 9, 10), "chickpea_plant": (4, 7, 10, 11), "pepper_plant": (4, 8, 11, 12), "onion_plant": (5, 8, 11, 12),
            "mint_plant": (3, 6, 9, 11), "sesame_plant": (4, 9, 13, 15)}[name][step]
    if name == "onion_plant":
        for x in (3, 8, 13):
            # Hollow leaves that fan out, each with one tone
            for lean, less, tone in ((-2, 3, "t"), (2, 2, "u"), (0, 0, "v"))[1 if step == 0 else 0:]:
                p.stem((x, 14), (x, 14 - tall // 3), (x + lean, 15 - tall + less), tones=tone)
                p.dot(x + lean, 15 - tall + less, "w")
            if step == 2:
                p.colors(second="f4f0fa").stamp(".e.\nede\n.e.", x, 15 - tall)
            if step == 3:
                p.stamp("dvd\n343\n433\n221", x, 14)
        return p
    for n, x in enumerate((3, 8, 13)):
        top = 15 - tall + (1, 0, 2)[n] * (tall > 5)
        lean = (-1, 0, 1)[n]
        p.stem((x, 15), (x, (15 + top) // 2), (x + lean, top))
        for k, y in enumerate(range(14, top, -2 if name != "sesame_plant" else -3)):
            side = 1 if (k + n) % 2 else -1
            if name in ("lentil_plant", "chickpea_plant"):
                # Feathers of tiny leaves on both sides
                p.dot(x - 1, y, "v").dot(x + 1, y, "u").dot(x - 2, y - 1, "w").dot(x + 2, y - 1, "v")
                if name == "chickpea_plant":
                    p.dot(x - 3 * side, y - 1, "v")
            elif name == "mint_plant":
                p.stamp("v...w\nuv.vv\n.tut." if k % 2 else ".w.v.\n.uvt.", x, y - 1)
            elif name == "pepper_plant":
                p.stamp(".vw\nvvu\nut.", x + 2 * side, y - 1, side < 0)
            else:
                p.stamp("..w\n.vu\nut.", x + 2 * side, y - 1, side < 0)
        if step == 0:
            p.stamp(".w.\nwvu", x + lean, top)
        elif step == 2:
            for y in range(top + 1, 12, 4):
                p.stamp({"mint_plant": "4\n3", "pepper_plant": ".e.\ned"}.get(name, "de\ne."), x + (1 if y % 8 < 4 else -1), y)
        elif step == 3:
            for k, y in enumerate(range(top + 2, 14, 3)):
                side = 2 if (k + n) % 2 else -2
                p.stamp({"lentil_plant": "43\n32", "chickpea_plant": "443\n332\n.2.", "pepper_plant": ".v.\n443\n433\n332\n.2.", "sesame_plant": "4\n3\n3\n2",
                         "mint_plant": "."}[name], x + side, y + 1)
            if name == "mint_plant":
                p.stamp(".4.\n343\n434\n343\n.3.", x + lean, top)
            if name == "pepper_plant":
                p.stamp("vwv\nuvu", x + lean, top)
    return p


def cactus():
    """The ribbed stem of the dragonfruit, then its fruit and its flower, 8 by 8 each."""
    p = Plate(green="4f9450")
    for y in range(16):
        for x in range(16):
            p.dot(x, y, "wvtu"[x % 4] if (x // 4 + y) % 5 else "u")
            if x % 4 == 0 and y % 4 == 1:
                p.colors(second="fff4c0").dot(x, y, "e")
    yield "dragonfruit_cactus_stem", p
    p = Plate(green="7cbc4a")
    for y in range(8):
        for x in range(8):
            p.colors("ec3888").dot(x, y, "4" if (x + y) < 4 else "32232"[(x * 2 + y) % 5])
            if (x + y * 3) % 7 == 0:
                p.dot(x, y, "w")
            p.colors("fff4d0", "f8d048").dot(x + 8, y, "e" if 2 < x < 5 and 2 < y < 5 else "4" if (x * 3 + y) % 4 else "3")
    yield "dragonfruit_cactus_fruit", p


def lotus():
    """What the lotus shows above the water: a round leaf from above and its flower."""
    p = Plate(green="4a9a5a").draw("""
        .....vwwwvv.....
        ...vwwvwvwvvu...
        ..vwvvwvwvvwvu..
        .vwvvvvwvvwvvvu.
        .wvvwvvwvwvvwvu.
        vwvvvwvvwvvwvvut
        wvwvvvwvwvwvvvut
        wvvwwvvwwvvvvuut
        vvvvvvwwwwvvwuut
        vvvwwvvwvvwvvvut
        vuwvvvwvwvvwvuut
        .uvvvwvvwvvvwut.
        .uuvwvvu.vwvvut.
        ..uuvvuu..uvut..
        ...tuuut...ut...
        .....tt.........""")
    yield "lotus_root_pad", p
    yield "lotus_root_bloom", Plate(green="4a9a5a").draw("""
        ................
        ......4..4......
        ...4.443443.4...
        ...4434443433...
        .4.3443ee3443.4.
        .443443ed344343.
        .343432e343433..
        ..344323323332..
        ...3322222322...
        ....22v2uv2.....
        ......vu........
        .......u........
        ......vu........
        ......vu........
        ......vu........
        ......vu........""", "f4a4c8", "ffe070")


def icons():
    """The pictures of the effects, 18 pixels wide."""
    leaf = "...4...\n..443..\n.44332.\n443e322\n43e3221\n.3e221.\n..e21..\n..d....\n..c...."
    def icon(*layers):
        p = Plate(width=18, height=18)
        for drawing, main, second, x, y in layers:
            p.draw(drawing, main, second, x=x, y=y)
        return p.done()
    heart = ".44...33.\n4443.3332\n444333322\n443333222\n.4333222.\n..33222..\n...322...\n....2...."
    yield "botanical_vitality", icon((heart, "e04a5c", None, 2, 6), (leaf, "6cc24a", "3a7a34", 9, 2))
    yield "soothing_calm", icon(("..444...\n.4443...\n4443....\n444.....\n443.....\n4433...2\n.4333322\n..33322.", "f0e4a8", None, 5, 2),
                                (".4..\n434.\n.4.4\n.t434\n.s.4.", "a07ae0", None, 9, 9), ("4\n3\n4", "c8b0ff", None, 3, 12))
    yield "green_thumb", icon(("...44....\n..443....\n..443....\n..443.333\n.44433332\n444333322\n443333332\n443333222\n.43332222\n..333222.", "e8b088", None, 2, 6),
                              (leaf, "4cae4c", "2e7a3c", 10, 1))
    yield "warming_comfort", icon(("....4....\n...443...\n..4433...\n..443.3..\n.443333..\n4443d3332\n443ded332\n43deeed32\n43deeed22\n.3ddedd2.\n..22222..", "f07a28", "ffe060", 4, 3))
    yield "shared_table", icon(("...eeeeeeeee...\n.eeddddddddddc.\neddddddddddddcc\n.ccddddddddccb.\n...bbbbbbbbb...\n....c.....b....\n...cc.....bb...", None, "d08040", 2, 9),
                               (".444.\n43332\n.222.", "f4f0e8", None, 4, 8), (".444.\n43332\n.222.", "f4f0e8", None, 10, 8), (heart, "e8503c", None, 5, 0))
    yield "cooling_comfort", icon((".....4.....\n..4.444.4..\n...4.4.4...\n.4..444..3.\n..4.434.3..\n44443e33322\n..3.332.2..\n.3..322..2.\n...3.2.2...\n..3.222.2..\n.....2.....", "68cdea", "ffffff", 3, 3))


CROPS = ("strawberry_plant", "blueberry_bush", "blackberry_bush", "fig_bush", "sun_tomato_vine", "lotus_root_crop", "vanilla_vine",
         "dragonfruit_cactus", "starfruit_bush", *ROWS, "tea_bush", "coffee_bush", "pistachio_bush")
HOT = {"lotus_truffle_soup": ((4, 2), (10, 3)), "wild_herb_stew": ((6, 1), (12, 3)), "sun_tomato_soup": ((5, 3), (10, 3)),
       "lentil_soup": ((5, 3), (10, 3)), "menemen": ((5, 2), (10, 3)), "manti": ((4, 3), (9, 3)), "bulgur_pilaf": ((5, 1), (10, 2))}


def pictures():
    """Name below textures, frames, ticks per frame (0 for a still picture)."""
    for name in CROPS:
        if name == "dragonfruit_cactus":
            continue
        for step in range(4):
            yield f"block/{name}_{step}", [crop(name, step).dots], 0
    for name, p in (*lotus(), *cactus()):
        yield f"block/{name}", [p.dots], 0
    for name, frames, ticks in drinks():
        yield "item/" + name, frames, ticks
    for name, p in (*dishes(), *raw(), *ingredients()):
        if name in HOT:
            yield "item/" + name, steaming(p.done(), HOT[name]), 5
        else:
            yield "item/" + name, [p.done()], 0
    for name, dots in icons():
        yield "mob_effect/" + name, [dots], 0
