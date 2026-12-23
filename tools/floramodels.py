# Chloris
# woldan wno91x xafterman xaeonn
# Copyright 2026. All rights reserved.
"""The shapes of the plants: block models, block states and item models.

In: the lines of core/Flora.java as (path, kind, soil). Out: models(plants), path below assets/chloris and JSON.
INVARIANT: element rotations are only -45, -22.5, 0, 22.5 or 45 degrees around one axis, older versions refuse others.
INVARIANT: every model names its particle texture and its render_type, Forge and NeoForge read the latter.
INVARIANT: a block state names every value of the properties the block class has.
"""
# tripwire blends like glass, but leaves out empty pixels. translucent would cut holes into the clouds behind.
CUTOUT, GLASSY = "minecraft:cutout", "minecraft:tripwire"
BUSHY = ("camellia", "jasmine", "prism_hydrangea")
# The flat picture that stands for the plant in the inventory and in a pot, when it is not simply its name
ICONS = {"lavender": "lavender_1", "foxglove": "foxglove_top", "cattail": "cattail_top", "moonbloom": "moonbloom_open",
         "prickly_pear": "prickly_pear_0", "sundew": "sundew_3", "purple_wisteria": "purple_wisteria_tip",
         "white_wisteria": "white_wisteria_tip", "pink_wisteria": "pink_wisteria_tip"}
SIDES = {"north": ("z", -1), "south": ("z", 1), "west": ("x", -1), "east": ("x", 1)}


def icon(path):
    return "chloris:block/" + ICONS.get(path, path)


def layer(path):
    return GLASSY if path == "ghost_orchid" else CUTOUT


def element(low, high, faces, turn=None, shade=True):
    """faces: side to (texture, u0, v0, u1, v1). turn: origin, axis, angle."""
    data = {"from": [round(v, 3) for v in low], "to": [round(v, 3) for v in high]}
    if turn and turn[2]:
        data["rotation"] = {"origin": [round(v, 3) for v in turn[0]], "axis": turn[1], "angle": turn[2]}
    if not shade:
        data["shade"] = False
    data["faces"] = {side: {"uv": list(face[1:]), "texture": "#" + face[0]} for side, face in faces.items()}
    return data


def sheet(low, high, front, back=None, turn=None):
    """An upright plane, thin along x or z. Both sides carry a picture."""
    sides = ("north", "south") if low[2] == high[2] else ("west", "east")
    return element(low, high, dict(zip(sides, (front, back or front))), turn, False)


def flat(low, high, top, turn=None):
    under = (top[0], top[1], top[4], top[3], top[2])
    return element(low, high, {"up": top, "down": under}, turn, False)


def box(low, high, side, top=None, bottom=None, turn=None):
    faces = {name: side for name in SIDES}
    faces["up"], faces["down"] = top or side, bottom or top or side
    return element(low, high, faces, turn)


def model(textures, elements, path=""):
    names = {key: "chloris:block/" + value for key, value in textures.items()}
    names["particle"] = next(iter(names.values()))
    return {"ambientocclusion": False, "render_type": layer(path), "textures": names, "elements": elements}


def around(make):
    """Calls make for the four sides with the axis across, the direction and a function that builds a point."""
    result = []
    for axis, sign in SIDES.values():
        across = "x" if axis == "z" else "z"

        def point(side, y, out, axis=axis, sign=sign):
            """side: along the edge from the middle, out: away from the middle."""
            return [8 + side, y, 8 + sign * out] if axis == "z" else [8 + sign * out, y, 8 + side]
        # A positive turn leans to +z around x and to -x around z
        result += make(across, sign if axis == "z" else -sign, point)
    return result


def ordered(a, b):
    return [min(p, q) for p, q in zip(a, b)], [max(p, q) for p, q in zip(a, b)]


def petals(texture, uv, wide, tall, y, out, angle):
    def make(across, sign, point):
        low, high = ordered(point(-wide / 2, y, out), point(wide / 2, y + tall, out))
        return [sheet(low, high, (texture, *uv), turn=(point(0, y, out), across, sign * angle))]
    return around(make)


def cross(texture="cross", low=0.8, high=15.2, bottom=0, top=16):
    uv = (texture, 0, 16 - top, 16, 16 - bottom)
    return [{**sheet([low, bottom, 8], [high, top, 8], uv), "rotation": {"origin": [8, 8, 8], "axis": "y", "angle": angle, "rescale": True}}
            for angle in (45, -45)]


def bush():
    """Four planes instead of two, a plant that looks full from every side."""
    return cross() + [sheet([0.8, 0, 8.01], [15.2, 16, 8.01], ("cross", 0, 0, 16, 16)),
                      sheet([8.01, 0, 0.8], [8.01, 16, 15.2], ("cross", 0, 0, 16, 16))]


def lotus(path):
    pad = [flat([2, 0.25, 2], [14, 0.25, 14], ("pad", 2, 2, 14, 14)),
           # The rim curls up on all four sides
           flat([0, 0.25, 2], [2, 0.25, 14], ("pad", 0, 2, 2, 14), ([2, 0.25, 8], "z", -22.5)),
           flat([14, 0.25, 2], [16, 0.25, 14], ("pad", 14, 2, 16, 14), ([14, 0.25, 8], "z", 22.5)),
           flat([2, 0.25, 0], [14, 0.25, 2], ("pad", 2, 0, 14, 2), ([8, 0.25, 2], "x", 22.5)),
           flat([2, 0.25, 14], [14, 0.25, 16], ("pad", 2, 14, 14, 16), ([8, 0.25, 14], "x", -22.5))]
    bloom = petals("petal", (0, 0, 8, 8), 6, 6, 0.5, 1.4, 45) + petals("petal", (0, 0, 8, 8), 5, 6, 0.6, 1.0, 22.5)
    for angle in (45, -45):
        bloom.append(sheet([4.4, 0.6, 8], [11.6, 5.6, 8], ("petal", 8, 0, 16, 5.5), turn=([8, 0.6, 8], "y", angle)))
    core = box([7, 0.6, 7], [9, 2.8, 9], ("petal", 9, 9, 13, 13))
    return model({"pad": path + "_pad", "petal": path + "_petal"}, pad + bloom + [core])


def heliconia():
    parts = cross("stem")
    for i in range(6):
        y = 9.5 - i * 1.9
        size = 5.4 + i * 0.3
        axis, sign = (("x", 1), ("x", -1), ("z", 1), ("z", -1))[(i * 3) % 4 if i % 2 else i % 4]
        far = 8 + sign * (size + 1)
        for lean in (22.5, -22.5):
            uv = ("bract", 0, 0, 16, 16) if (sign > 0) == (axis == "x") else ("bract", 16, 0, 0, 16)
            other = ("bract", uv[3], 0, uv[1], 16)
            if axis == "x":
                low, high = ordered([8.3 * 1, y, 8], [far, y + 5, 8])
                parts.append(sheet(low, high, other, uv, ([8, y, 8], "x", lean)))
            else:
                low, high = ordered([8, y, 8.3], [8, y + 5, far])
                parts.append(sheet(low, high, other, uv, ([8, y, 8], "z", lean)))
    return model({"stem": "sunburst_heliconia_top", "bract": "sunburst_heliconia_bract"}, parts)


def flytrap(jaws):
    """jaws: 0 wide open, 1 half shut, 2 shut, 3 shut around a meal."""
    parts = [flat([0.5, 0.6, 0.5], [15.5, 0.6, 15.5], ("leaves", 0, 0, 16, 16)),
             flat([2.5, 1.5, 2.5], [13.5, 1.5, 13.5], ("leaves", 16, 16, 0, 0))]
    inside, outside = ("jaw", 0, 0, 8, 8), ("jaw", 8, 0, 16, 8)
    for x, z, height, wide, axis in ((8.2, 7.8, 6.0, 7.0, "x"), (3.6, 4.2, 3.2, 5.0, "z"), (12.2, 12.2, 3.8, 5.2, "z"), (12.4, 3.6, 2.4, 4.4, "x")):
        tall = wide * 0.8
        parts.append(box([x - 0.5, 0.5, z - 0.5], [x + 0.5, height, z + 0.5], ("jaw", 2, 9, 4, 16)))
        angle = (45, 22.5, 0, 0)[jaws]
        gap = (0.15, 0.3, 0.6, wide * 0.24)[jaws]
        if jaws == 3:
            belly = ("jaw", 9, 3, 15, 7)
            if axis == "x":
                parts.append(box([x - wide * 0.38, height, z - gap], [x + wide * 0.38, height + tall * 0.6, z + gap], belly))
            else:
                parts.append(box([x - gap, height, z - wide * 0.38], [x + gap, height + tall * 0.6, z + wide * 0.38], belly))
        for sign in (-1, 1):
            if axis == "x":
                low, high = [x - wide / 2, height, z + sign * gap], [x + wide / 2, height + tall, z + sign * gap]
                faces = (outside, inside) if sign < 0 else (inside, outside)
                parts.append(sheet(low, high, *faces, ([x, height, z + sign * gap], "x", sign * angle)))
            else:
                low, high = [x + sign * gap, height, z - wide / 2], [x + sign * gap, height + tall, z + wide / 2]
                faces = (outside, inside) if sign < 0 else (inside, outside)
                parts.append(sheet(low, high, *faces, ([x + sign * gap, height, z], "z", -sign * angle)))
    return model({"leaves": "venus_flytrap_leaves", "jaw": "venus_flytrap_jaw"}, parts)


def dew(spots, size=0.9, texture="venus_flytrap_jaw", uv=(7, 11, 10, 14)):
    return model({"dew": texture}, [box([x - size / 2, y, z - size / 2], [x + size / 2, y + size, z + size / 2], ("dew", *uv)) for x, y, z in spots])


def pad(x, y, z, wide, tall, turn=None):
    """One segment of a prickly pear, flat and with round corners."""
    r = wide / 2
    front, edge = ("pad", 8 - wide, 0, 8 + wide, min(16, tall * 2)), ("pad", 0, 8, 2, 16)
    faces = {"north": front, "south": front, "west": edge, "east": edge, "up": edge, "down": edge}
    return [element([x - r + 0.9, y, z - 0.9], [x + r - 0.9, y + tall, z + 0.9], faces, turn),
            element([x - r, y + 1.1, z - 0.8], [x + r, y + tall - 1.1, z + 0.8], faces, turn)]


def pear(fruit):
    """fruit: 0 in bloom, 1 with buds, 2 with ripe fruit."""
    u, v, tall = ((0, 0, 1.6), (8, 0, 1.3), (0, 8, 2.4))[fruit]
    left, right, back = ([5.4, 5.6, 8], "z", 22.5), ([10.6, 5.2, 8], "z", -22.5), ([8, 0, 10], "y", 45)
    parts = pad(8, 0, 8, 7.4, 7) + pad(5.2, 5.4, 8.3, 5.4, 6, left) + pad(11, 5, 7.6, 5, 5.4, right) + pad(9, 0, 11.4, 5, 5.4, back)
    for x, y, z, turn in ((3.9, 11.4, 8.3, left), (6.2, 11.4, 8.3, left), (10.2, 10.4, 7.6, right), (12, 10.4, 7.6, right),
                          (8.1, 7, 8, None), (9, 5.4, 11.4, back)):
        r = 1.0 if fruit == 0 else 0.8
        parts.append(box([x - r, y, z - r], [x + r, y + tall, z + r], ("tip", u, v, u + 8, v + 8), turn=turn))
    return model({"pad": "prickly_pear_pad", "tip": "prickly_pear_tip"}, parts)


def sundew(resin):
    """Tentacles that lean out to all sides around the upright ones."""
    return model({"cross": f"sundew_{resin}"}, cross(low=2.6, high=13.4) + petals("cross", (0, 0, 16, 16), 9, 9, 0.2, 1.2, 45))


CUPS = ((3.6, 8.0, 5.0, 4.4, 7.0), (12.0, 4.4, 2.0, 4.8, 7.6), (9.6, 12.6, 6.5, 3.8, 6.0))


# Lower and upper end of every piece of a cup, how wide it is and how far it bends towards the stalk
BENDS = ((0.52, 1.0, 1.0, 0.0), (0.24, 0.56, 0.78, 0.7), (0.0, 0.29, 0.5, 1.6))


def pitcher():
    parts = cross("leaves")
    for x, z, y, wide, tall in CUPS:
        r = wide / 2
        # The cup gets narrow at the end and bends towards its stalk, every piece a bit further
        for low, high, part, bend in BENDS:
            q, m, y0, y1 = r * part, z + bend, y + tall * low, y + tall * high
            side = ("cup", 4 - 4 * part, 12 - 12 * high, 4 + 4 * part, 12 - 12 * low)
            for a, b in (([x - q, y0, m - q], [x + q, y1, m - q]), ([x - q, y0, m + q], [x + q, y1, m + q]),
                         ([x - q, y0, m - q], [x - q, y1, m + q]), ([x + q, y0, m - q], [x + q, y1, m + q])):
                parts.append(sheet(a, b, side))
            parts.append(flat([x - q, y0, m - q], [x + q, y0, m + q], ("cup", 2, 8, 6, 12)))
        # The rim stands out a little, the lid leans over the cup
        parts.append(flat([x - r - 0.4, y + tall, z + r - 0.4], [x + r + 0.4, y + tall, z + r + 0.6], ("cup", 0, 0, 8, 1)))
        parts.append(flat([x - r, y + tall + 0.6, z - r], [x + r, y + tall + 0.6, z + r], ("cup", 9, 1, 15, 6), ([x, y + tall + 0.6, z + r], "x", 22.5)))
        parts.append(element([x - 0.3, y + tall - 1, z + r], [x + 0.3, y + tall + 3, z + r + 0.6],
                             {s: ("cup", 9, 8, 11, 16) for s in SIDES}, ([x, y + tall - 1, z + r], "x", 22.5)))
    return model({"leaves": "pitcher_plant_leaves", "cup": "pitcher_plant_cup"}, parts)


def nectar(level):
    """The surface in every cup, as wide as the piece of the cup it stands in."""
    high = 0.16 + level * 0.23
    part, bend = next((part, bend) for low, _, part, bend in BENDS if high > low)
    parts = []
    for x, z, y, wide, tall in CUPS:
        r = wide / 2 * part - 0.02
        parts.append(flat([x - r, y + tall * high, z + bend - r], [x + r, y + tall * high, z + bend + r], ("fluid", 0, 0, 8, 8)))
    return model({"fluid": "pitcher_plant_fluid"}, parts)


def snapbloom(stage):
    angle = (45, 45, 22.5, 0, 45)[stage]
    inside, outside = ("inside", 1, 1, 15, 15), ("outside", 0, 0, 16, 6)
    hinge = ([8, 10, 13], "x", angle)
    parts = cross("leaves", top=10)
    parts.append(box([3, 8, 3], [13, 10, 13], outside, inside, ("outside", 0, 6, 16, 16)))
    parts.append(box([4.2, 6.6, 4.2], [11.8, 8, 11.8], ("outside", 2, 10, 14, 13), bottom=("outside", 2, 4, 14, 16)))
    parts.append(box([3, 10.05, 3], [13, 12.4, 13], outside, ("outside", 0, 0, 16, 16), inside, hinge))
    parts.append(box([4.4, 12.4, 4.4], [11.6, 13.6, 12.4], ("outside", 2, 0, 14, 3), ("outside", 2, 2, 14, 14), turn=hinge))
    up, down = ("teeth", 0, 10, 16, 16), ("teeth", 0, 16, 16, 10)
    for low, high in (([3, 0, 2.9], [13, 0, 2.9]), ([2.9, 0, 3], [2.9, 0, 13]), ([13.1, 0, 3], [13.1, 0, 13])):
        parts.append(sheet([low[0], 9.6, low[2]], [high[0], 11.8, high[2]], up))
        parts.append(sheet([low[0], 8.6, low[2]], [high[0], 10.8, high[2]], down, turn=hinge))
    if stage in (1, 2):
        parts.append(box([6.5, 10, 6], [9.5, 11 + stage * 0.6, 9], ("inside", 4, 6, 8, 10)))
    if stage == 4:
        parts += petals("petal", (3, 1, 13, 13), 9, 9, 8, 4.6, 45)
        parts.append(box([6, 10, 5.5], [10, 13, 9.5], ("petal", 6, 5, 9, 8)))
    return model({"outside": "giant_snap_bloom_outside", "inside": "giant_snap_bloom_inside", "teeth": "giant_snap_bloom_teeth",
                  "leaves": "giant_snap_bloom_leaves", "petal": "giant_snap_bloom_petal"}, parts)


BELLS = ((4.2, 1), (11.8, -1))


def dewbell(ringing):
    parts = cross("leaves") + [box([3.8, 13.4, 7.7], [12.2, 14, 8.3], ("cup", 8, 1, 16, 3))]
    for x, sign in BELLS:
        turn = ([x, 13.4, 8], "z", 22.5 * sign if ringing else 0)
        glass = ("cup", 0, 0, 8, 8)
        parts.append(box([x - 1.2, 12, 6.8], [x + 1.2, 13.4, 9.2], ("cup", 9, 0, 15, 4), turn=turn))
        parts.append(box([x - 1.9, 8.6, 6.1], [x + 1.9, 12, 9.9], glass, turn=turn))
        parts.append(box([x - 2.5, 7.4, 5.5], [x + 2.5, 8.6, 10.5], ("cup", 0, 5, 8, 8), ("cup", 0, 1, 8, 7), turn=turn))
        parts.append(box([x - 0.4, 6.4, 7.6], [x + 0.4, 7.4, 8.4], ("cup", 12, 12, 14, 14), turn=turn))
    return model({"leaves": "dew_bell_leaves", "cup": "dew_bell_cup"}, parts)


def lantern():
    side, cap = ("bulb", 2, 3, 14, 14), ("bulb", 4, 13, 12, 16)
    return model({"vine": "amber_lantern_tip", "bulb": "amber_lantern_bulb"}, cross("vine") + [
        box([5.2, 4, 5.2], [10.8, 10, 10.8], side, cap), box([6.2, 10, 6.2], [9.8, 11.2, 9.8], cap), box([6.4, 3, 6.4], [9.6, 4, 9.6], cap)])


def leaf(path, name=None, parent="cross"):
    """A model that is only a picture on one of the shared shapes."""
    shape = "minecraft:block/cross" if parent == "cross" else "chloris:block/shape/" + parent
    return {"parent": shape, "render_type": layer(path), "textures": {"cross": "chloris:block/" + (name or path)}}


def models(plants):
    for name, parts in (("bush", bush()),
                        ("carpet", [flat([0, 0.8, 0], [16, 0.8, 16], ("cross", 0, 0, 16, 16)),
                                    flat([1, 2.2, 1], [15, 2.2, 15], ("cross", 15, 15, 1, 1))]),
                        ("climber", [sheet([0, 0, 0.8], [16, 16, 0.8], ("cross", 16, 0, 0, 16), ("cross", 0, 0, 16, 16))])):
        yield f"models/block/shape/{name}.json", {"ambientocclusion": False, "textures": {"particle": "#cross"}, "elements": parts}
    for path, kind, soil in plants:
        yield from plant(path, kind)
        yield f"models/item/{path}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": icon(path)}}
        yield f"items/{path}.json", {"model": {"type": "minecraft:model", "model": f"chloris:item/{path}"}}
        if soil not in ("WATER", "CEILING", "WALL") and kind not in ("SNAP_BLOOM", "CARPET"):
            yield f"models/block/potted_{path}.json", {"parent": "minecraft:block/flower_pot_cross", "render_type": layer(path),
                                                       "textures": {"plant": icon(path)}}
            yield f"blockstates/potted_{path}.json", {"variants": {"": {"model": f"chloris:block/potted_{path}"}}}


def plant(path, kind):
    """Models and block states of one plant."""
    def ref(name="", **more):
        return {"model": f"chloris:block/{path}{name}", **more}

    def out(name, data):
        return f"models/block/{path}{name}.json", data

    def states(variants=None, parts=None):
        return f"blockstates/{path}.json", {"variants": variants} if variants else {"multipart": parts}

    if kind in ("FLOWER", "HYDRANGEA"):
        yield out("", leaf(path, parent="bush" if kind == "HYDRANGEA" or path in BUSHY else "cross"))
        yield states({"": ref()})
    elif kind == "CARPET":
        yield out("", leaf(path, parent="carpet"))
        yield states({"": [ref(), ref(y=90), ref(y=180), ref(y=270)]})
    elif kind == "STAGED":
        for age in (0, 1):
            yield out(f"_{age}", leaf(path, f"{path}_{age}"))
        yield states({f"age={age}": ref(f"_{age}") for age in (0, 1)})
    elif kind in ("TALL", "REED"):
        yield out("_bottom", leaf(path, path + "_bottom"))
        yield out("_top", heliconia() if path == "sunburst_heliconia" else leaf(path, path + "_top"))
        yield states({f"half={half}": ref(end) for half, end in (("lower", "_bottom"), ("upper", "_top"))})
    elif kind == "LOTUS":
        yield out("", lotus(path))
        yield states({"": [ref(), ref(y=90), ref(y=180), ref(y=270)]})
    elif kind == "CURTAIN":
        if path == "amber_lantern":
            yield out("", leaf(path, path + "_vine"))
            yield out("_tip", lantern())
        else:
            yield out("", leaf(path, parent="bush"))
            yield out("_tip", leaf(path, path + "_tip", "bush"))
        yield states({"tip=false": ref(), "tip=true": ref("_tip")})
    elif kind == "IVY":
        yield out("", leaf(path, parent="climber"))
        turns = {"north": {}, "east": {"y": 90}, "south": {"y": 180}, "west": {"y": 270}, "up": {"x": 270}}
        nothing = {side: "false" for side in turns}
        parts = []
        for side, turn in turns.items():
            apply = ref(**turn, **({"uvlock": True} if turn else {}))
            parts += [{"when": {side: "true"}, "apply": apply}, {"when": nothing, "apply": apply}]
        yield states(parts=parts)
    elif kind == "MOONBLOOM":
        for name in ("open", "closed"):
            yield out("_" + name, leaf(path, f"{path}_{name}"))
        yield states({"open=true": ref("_open"), "open=false": ref("_closed")})
    elif kind == "PRICKLY_PEAR":
        for fruit in range(3):
            yield out(f"_{fruit}", pear(fruit))
        yield states({f"age={fruit}": ref(f"_{fruit}") for fruit in range(3)})
    elif kind == "FLYTRAP":
        for jaws in range(4):
            yield out(f"_{jaws}", flytrap(jaws))
        yield out("_dew", dew(((8.2, 6.1, 7.8), (3.6, 3.3, 4.2), (12.2, 3.9, 12.2), (6.6, 6.6, 7.0)), 1.1))
        # The number of the jaws in core.TrapPhase, in the same order
        phases = (0, 1, 2, 3, 2, 3, 2, 1, 0, 1, 2)
        yield states(parts=[{"when": {"phase": "|".join(str(p) for p, j in enumerate(phases) if j == jaws)}, "apply": ref(f"_{jaws}")}
                            for jaws in range(4)] + [{"when": {"dew": "true"}, "apply": ref("_dew")}])
    elif kind == "PITCHER":
        yield out("", pitcher())
        for level in (1, 2, 3):
            yield out(f"_fluid_{level}", nectar(level))
        yield states(parts=[{"apply": ref()}] + [{"when": {"fluid": str(n)}, "apply": ref(f"_fluid_{n}")} for n in (1, 2, 3)])
    elif kind == "SUNDEW":
        for resin in range(4):
            yield out(f"_{resin}", sundew(resin))
        yield states({f"resin={resin}": ref(f"_{resin}") for resin in range(4)})
    elif kind == "SNAP_BLOOM":
        for stage in range(5):
            yield out(f"_{stage}", snapbloom(stage))
        yield states({f"stage={stage}": ref(f"_{stage}") for stage in range(5)})
    elif kind == "MIMOSA":
        yield out("", leaf(path, parent="bush"))
        yield out("_folded", leaf(path, path + "_folded", "bush"))
        yield states({"folded=false": ref(), "folded=true": ref("_folded")})
    elif kind == "PUFF":
        yield out("", leaf(path, parent="bush"))
        yield out("_empty", leaf(path, path + "_empty"))
        yield states({"loaded=true": ref(), "loaded=false": ref("_empty")})
    elif kind == "BELL":
        yield out("", dewbell(False))
        yield out("_ringing", dewbell(True))
        drops = [(x + dx, 6.9, 8 + dz) for x, _ in BELLS for dx, dz in ((-1.9, 1.4), (1.7, -1.6), (0.9, 2.0))]
        for water, spots in ((1, drops[::2]), (2, drops + [(5.6, 1.2, 10.2), (10.8, 1.0, 5.4)])):
            yield out(f"_water_{water}", dew(spots, 0.8, "dew_bell_cup", (1, 9, 5, 13)))
        yield states(parts=[{"when": {"ringing": "false"}, "apply": ref()}, {"when": {"ringing": "true"}, "apply": ref("_ringing")}]
                     + [{"when": {"water": str(n)}, "apply": ref(f"_water_{n}")} for n in (1, 2)])
    else:
        raise ValueError(f"No shape for {path}, kind {kind}")
