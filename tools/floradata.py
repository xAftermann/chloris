# Chloris
# woldan wno91x xafterman xaeonn
# Copyright 2026. All rights reserved.
"""Names, sounds, tags, drops, recipes and world generation of the plants.

In: the lines of core/Flora.java as (path, kind, soil). Out: names(), sounds() and data(), JSON for the newest version.
INVARIANT: written for the newest version only. tools/buildmod.py changes folders and formats for the older ones.
INVARIANT: blocks, items and biomes that only some versions or loaders have are optional entries.
"""
import fooddata
import guidedata
import kitchenart

# English and Turkish name, dye and how many of it
PLANTS = {
    "lavender": ("Lavender", "Lavanta", "purple", 1),
    "bluebell": ("Bluebell", "Çan Sümbülü", "blue", 1),
    "bleeding_heart": ("Bleeding Heart", "Kanayan Kalp", "pink", 1),
    "blue_hydrangea": ("Blue Hydrangea", "Mavi Ortanca", "light_blue", 2),
    "pink_hydrangea": ("Pink Hydrangea", "Pembe Ortanca", "pink", 2),
    "white_hydrangea": ("White Hydrangea", "Beyaz Ortanca", "white", 2),
    "foxglove": ("Foxglove", "Yüksük Otu", "magenta", 2),
    "hibiscus": ("Hibiscus", "Hibiskus", "red", 1),
    "camellia": ("Camellia", "Kamelya", "pink", 1),
    "crimson_dahlia": ("Crimson Dahlia", "Kızıl Yıldız Çiçeği", "red", 1),
    "golden_dahlia": ("Golden Dahlia", "Altın Yıldız Çiçeği", "yellow", 1),
    "marigold": ("Marigold", "Kadife Çiçeği", "orange", 1),
    "wild_chamomile": ("Wild Chamomile", "Yabani Papatya", "white", 1),
    "four_leaf_clover": ("Four-Leaf Clover Patch", "Dört Yapraklı Yonca", "lime", 1),
    "jasmine": ("Jasmine", "Yasemin", "white", 1),
    "lily_of_the_shadow": ("Lily of the Shadow", "Gölge Zambağı", "gray", 1),
    "black_rose": ("Black Rose", "Kara Gül", "black", 1),
    "woodland_violet": ("Woodland Violet", "Orman Menekşesi", "purple", 1),
    "autumn_heather": ("Autumn Heather", "Güz Fundası", "magenta", 1),
    "fern_blossom": ("Fern Blossom", "Eğrelti Çiçeği", "yellow", 1),
    "edelweiss": ("Edelweiss", "Edelvays", "white", 1),
    "alpine_gentian": ("Alpine Gentian", "Alp Centiyanası", "blue", 1),
    "snowdrop": ("Snowdrop", "Kardelen", "light_gray", 1),
    "prickly_pear": ("Prickly Pear", "Dikenli İncir", "green", 1),
    "desert_rose": ("Desert Rose", "Çöl Gülü", "pink", 1),
    "sun_marigold": ("Sun Marigold", "Güneş Kadifesi", "yellow", 1),
    "savanna_flame_lily": ("Savanna Flame Lily", "Savan Alev Zambağı", "red", 1),
    "golden_lotus": ("Golden Lotus", "Altın Nilüfer", "yellow", 1),
    "pink_water_lily": ("Pink Water Lily", "Pembe Nilüfer", "pink", 1),
    "cattail": ("Cattail", "Su Kamışı", "brown", 1),
    "marsh_iris": ("Marsh Iris", "Bataklık Süseni", "purple", 1),
    "sea_thrift": ("Sea Thrift", "Deniz Çimi", "pink", 1),
    "purple_wisteria": ("Purple Wisteria", "Mor Salkım", "purple", 1),
    "white_wisteria": ("White Wisteria", "Beyaz Salkım", "white", 1),
    "pink_wisteria": ("Pink Wisteria", "Pembe Salkım", "pink", 1),
    "flowering_ivy": ("Flowering Ivy", "Çiçekli Sarmaşık", "green", 1),
    "moonbloom": ("Moonbloom", "Ay Çiçeği", "cyan", 1),
    "ghost_orchid": ("Ghost Orchid", "Hayalet Orkide", "light_gray", 1),
    "sunburst_heliconia": ("Sunburst Heliconia", "Güneş Helikonyası", "orange", 2),
    "amber_lantern": ("Amber Lantern Flower", "Kehribar Fener Çiçeği", "orange", 1),
    "frost_petal": ("Frost Petal", "Buz Yaprağı", "light_blue", 1),
    "starlight_dewdrop": ("Starlight Dewdrop", "Yıldız Çiyi", "white", 1),
    "abyssal_blossom": ("Abyssal Blossom", "Uçurum Çiçeği", "purple", 1),
    "void_orchid": ("Void Orchid", "Boşluk Orkidesi", "magenta", 1),
    "cinder_bloom": ("Cinder Bloom", "Kor Çiçeği", "orange", 1),
    "royal_indigo_rose": ("Royal Indigo Rose", "Kraliyet Çivit Gülü", "blue", 2),
    "solaris_orchid": ("Solaris Orchid", "Solaris Orkidesi", "yellow", 2),
    "prism_hydrangea": ("Prism Hydrangea", "Prizma Ortancası", "magenta", 3),
    "gilded_lotus": ("Gilded Lotus", "Yaldızlı Nilüfer", "yellow", 3),
    "venus_flytrap": ("Venus Flytrap", "Venüs Sinek Kapanı", "red", 1),
    "pitcher_plant": ("Hanging Pitcher Plant", "Asılı İbrik Otu", "red", 1),
    "sundew": ("Sundew", "Güneş Gülü", "red", 1),
    "giant_snap_bloom": ("Giant Snap Bloom", "Dev Kapan Çiçeği", "magenta", 3),
    "touch_me_not": ("Touch-Me-Not", "Küstüm Otu", "pink", 1),
    "pollen_puff": ("Pollen Puff", "Polen Topu", "yellow", 1),
    "dew_bell": ("Dew Bell", "Çiy Çanı", "light_blue", 1),
}
ITEMS = {
    "sticky_dew_resin": ("Sticky Dew Resin", "Yapışkan Çiy Reçinesi"),
    "nutrient_dew": ("Nutrient Dew", "Besleyici Çiy"),
    "pitcher_nectar": ("Pitcher Nectar", "İbrik Nektarı"),
    "fresh_dew": ("Fresh Dew", "Taze Çiy"),
    "prickly_pear_fruit": ("Prickly Pear Fruit", "Dikenli İncir Meyvesi"),
    "earthworm": ("Earthworm", "Solucan"),
    "garden_truffle": ("Garden Truffle", "Bahçe Trüfü"),
    "bug_net": ("Bug Net", "Böcek Ağı"),
}
INSECTS = {
    "fly": ("Fly", "Sinek"),
    "monarch_butterfly": ("Monarch Butterfly", "Kral Kelebeği"),
    "blue_morpho": ("Blue Morpho", "Mavi Morfo"),
    "swallowtail": ("Swallowtail", "Kırlangıçkuyruk"),
    "cabbage_white": ("Cabbage White", "Lahana Kelebeği"),
    "brimstone_butterfly": ("Brimstone Butterfly", "Limon Kelebeği"),
    "peacock_butterfly": ("Peacock Butterfly", "Tavus Kelebeği"),
    "red_admiral": ("Red Admiral", "Kızıl Amiral"),
    "malachite_butterfly": ("Malachite Butterfly", "Malakit Kelebeği"),
    "sunset_butterfly": ("Sunset Butterfly", "Günbatımı Kelebeği"),
    "luna_moth": ("Luna Moth", "Ay Güvesi"),
    "ember_moth": ("Ember Moth", "Kor Güvesi"),
    "starry_moth": ("Starry Moth", "Yıldız Güvesi"),
}
ENTITIES = {
    "fly": ("Fly", "Sinek"), "butterfly": ("Butterfly", "Kelebek"), "moth": ("Lunar Moth", "Gece Güvesi"),
    "earthworm": ("Earthworm", "Solucan"), "thrown_earthworm": ("Thrown Earthworm", "Fırlatılan Solucan"), "soil_mark": ("Worm Soil", "Solucanlı Toprak"),
    "laid_table": ("Laid Table", "Kurulu Sofra"),
}
# Event of Chloris: subtitle and (event of the game, volume, pitch)
SOUNDS = {
    "plant.flytrap.snap": ("Flytrap snaps", "Sinek kapanı kapanır", [("entity.fox.bite", 0.8, 0.8), ("block.big_dripleaf.tilt_down", 1.0, 1.3)]),
    "plant.flytrap.open": ("Flytrap opens", "Sinek kapanı açılır", [("block.big_dripleaf.tilt_up", 1.0, 0.8)]),
    "plant.rustle": ("Leaves rustle", "Yapraklar hışırdar", [("block.azalea_leaves.step", 1.0, 1.2), ("block.moss_carpet.step", 1.0, 1.3)]),
    "plant.pitcher.drip": ("Nectar drips", "Nektar damlar", [("block.pointed_dripstone.drip_water", 1.0, 0.8)]),
    "plant.sundew.squelch": ("Sundew squelches", "Güneş gülü yapışır", [("block.honey_block.step", 1.0, 1.1), ("block.slime_block.step", 0.7, 1.3)]),
    "plant.snap_bloom.feast": ("Snap bloom chews", "Kapan çiçeği çiğner", [("entity.generic.eat", 1.0, 0.7)]),
    "plant.snap_bloom.bloom": ("Snap bloom unfolds", "Kapan çiçeği açılır", [("block.flowering_azalea.place", 1.0, 0.7), ("block.big_dripleaf.tilt_up", 1.0, 0.6)]),
    "plant.mimosa.fold": ("Leaves fold", "Yapraklar katlanır", [("block.big_dripleaf.tilt_down", 0.7, 1.6)]),
    "plant.puff.burst": ("Pollen bursts", "Polen saçılır", [("block.wool.break", 1.0, 1.4), ("block.moss.break", 0.8, 1.5)]),
    "plant.hybrid.bloom": ("Rare flower sprouts", "Nadir çiçek filizlenir", [("block.flowering_azalea.place", 1.0, 1.2), ("block.amethyst_block.chime", 1.0, 1.4)]),
    "insect.fly.buzz": ("Fly buzzes", "Sinek vızıldar", [("entity.bee.loop", 0.5, 1.7)]),
    "item.net.swing": ("Net swishes", "Ağ savrulur", [("entity.player.attack.sweep", 0.5, 1.5)]),
    "item.net.catch": ("Insect flutters", "Böcek çırpınır", [("entity.bat.takeoff", 0.3, 1.9)]),
    "item.jar.close": ("Jar closes", "Kavanoz kapanır", [("block.glass.place", 0.7, 1.4)]),
    "item.jar.open": ("Jar opens", "Kavanoz açılır", [("item.bottle.empty", 0.8, 1.2)]),
    "worm.burrow": ("Earthworm burrows", "Solucan toprağa girer", [("block.rooted_dirt.place", 0.7, 1.2), ("block.mud.step", 0.8, 1.3)]),
    "worm.pick": ("Earthworm wriggles", "Solucan kıvrılır", [("block.mud.hit", 0.8, 1.5)]),
    "worm.throw": ("Earthworm flies", "Solucan uçar", [("entity.egg.throw", 0.6, 0.9)]),
    "plant.bell.chime": ("Dew bell chimes", "Çiy çanı çınlar", [("block.amethyst_block.chime", 1.0, 1.0), ("block.amethyst_cluster.step", 0.8, 1.2)]),
}
SOILS = {
    "ground": ["#minecraft:dirt", "minecraft:farmland", "minecraft:clay"],
    "alpine": ["#minecraft:dirt", "minecraft:farmland", "minecraft:snow_block", "minecraft:stone", "minecraft:gravel", "minecraft:calcite",
               "minecraft:packed_ice"],
    "arid": ["#minecraft:dirt", "minecraft:farmland", "#minecraft:sand", "#minecraft:terracotta"],
    "shore": ["#minecraft:dirt", "minecraft:farmland", "#minecraft:sand", "minecraft:clay", "minecraft:gravel"],
    "cave": ["#minecraft:dirt", "minecraft:farmland", "minecraft:clay", "minecraft:stone", "minecraft:deepslate", "minecraft:tuff", "minecraft:sculk"],
    "nether": ["#minecraft:nylium", "minecraft:netherrack", "minecraft:soul_soil", "minecraft:blackstone", "#minecraft:dirt"],
    "end": ["minecraft:end_stone", "#minecraft:dirt", "minecraft:farmland"],
}
ACIDIC = ["minecraft:podzol", "minecraft:mycelium", "minecraft:coarse_dirt", "#minecraft:logs", "minecraft:moss_block", "minecraft:mud"]
ALKALINE = ["minecraft:calcite", "minecraft:bone_block", "minecraft:diorite", "minecraft:polished_diorite", "minecraft:dripstone_block",
            "minecraft:clay", "minecraft:quartz_block"]


def tag(text, required=True):
    return text if required else {"id": text, "required": False}


# Biomes of the game, then (behind the bar) tags of loaders and biomes of newer versions
HABITATS = {
    "meadow": "plains sunflower_plains meadow flower_forest cherry_grove | #c:is_plains #forge:is_plains #c:is_floral",
    "forest": "forest birch_forest old_growth_birch_forest flower_forest windswept_forest | #c:is_deciduous_tree",
    "taiga": "taiga old_growth_pine_taiga old_growth_spruce_taiga snowy_taiga | #c:is_coniferous_tree",
    "dark_forest": "dark_forest | pale_garden",
    "alpine": "grove snowy_slopes windswept_hills windswept_gravelly_hills snowy_plains snowy_taiga stony_peaks meadow |",
    "desert": "desert badlands eroded_badlands wooded_badlands | #c:is_desert #forge:is_desert",
    "savanna": "savanna savanna_plateau windswept_savanna | #c:is_savanna #forge:is_savanna",
    "wetland": "swamp mangrove_swamp river jungle sparse_jungle | #c:is_swamp #forge:is_swamp",
    "swamp": "swamp mangrove_swamp | #c:is_swamp #forge:is_swamp",
    "beach": "beach stony_shore | #c:is_beach #forge:is_beach",
    "jungle": "jungle sparse_jungle bamboo_jungle | #c:is_jungle",
    "canopy": "forest flower_forest birch_forest old_growth_birch_forest dark_forest cherry_grove jungle sparse_jungle swamp | pale_garden",
    "lush_caves": "lush_caves |",
    "deep_dark": "deep_dark |",
    "nether_forest": "crimson_forest warped_forest |",
    "end": "end_highlands end_midlands small_end_islands |",
}


def names(plants, insects, crops):
    """Both languages: key to (English, Turkish)."""
    result = {"itemGroup.chloris.garden": ("Chloris", "Chloris"),
              "chloris.update.available": ("A new version is out: %s", "Yeni sürüm çıktı: %s")}
    result.update({f"item.chloris.{path}": both for path, both in ITEMS.items()})
    result.update({f"item.chloris.{path}": both for path, both in INSECTS.items()})
    result.update({f"entity.chloris.{path}": both for path, both in ENTITIES.items()})
    result["block.chloris.insect_jar"] = ("Insect Jar", "Böcek Kavanozu")
    for path, kind, soil in plants:
        english, turkish = PLANTS[path][:2]
        result[f"block.chloris.{path}"] = (english, turkish)
        if potted(kind, soil):
            result[f"block.chloris.potted_{path}"] = (f"Potted {english}", f"Saksıda {turkish}")
    result.update(fooddata.names())
    result.update(kitchenart.names())
    result.update(guidedata.names([path for path, _, _ in plants], insects, crops))
    result.update({f"subtitles.chloris.{event}": (english, turkish) for event, (english, turkish, _) in (SOUNDS | fooddata.SOUNDS).items()})
    return result


def potted(kind, soil):
    """The same rule as Flora.potted."""
    return soil not in ("WATER", "CEILING", "WALL") and kind not in ("SNAP_BLOOM", "CARPET")


def sounds():
    return {event: {"subtitle": f"subtitles.chloris.{event}",
                    "sounds": [{"name": f"minecraft:{name}", "type": "event", "volume": volume, "pitch": pitch} for name, volume, pitch in layers]}
            for event, (_, _, layers) in (SOUNDS | fooddata.SOUNDS).items()}


# ---------------------------------------------------------------- drops

SHEARS = {"condition": "minecraft:match_tool", "predicate": {"items": ["minecraft:shears"]}}
SILK = {"condition": "minecraft:match_tool", "predicate": {"predicates": {"minecraft:enchantments": [
    {"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}}
CAREFUL = {"condition": "minecraft:any_of", "terms": [SHEARS, SILK]}
SURVIVES = {"condition": "minecraft:survives_explosion"}


def drop(item, *conditions, count=None):
    entry = {"type": "minecraft:item", "name": item}
    if count:
        entry["functions"] = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": count[0], "max": count[1]}}]
    if conditions:
        entry["conditions"] = list(conditions)
    return entry


def pool(*entries, conditions=()):
    data = {"rolls": 1, "entries": list(entries)}
    if conditions:
        data["conditions"] = list(conditions)
    return data


def state(path, **properties):
    return {"condition": "minecraft:block_state_property", "block": f"chloris:{path}", "properties": properties}


def chance(value):
    return {"condition": "minecraft:random_chance", "chance": value}


def loot(path, kind):
    me = "chloris:" + path
    dye = f"minecraft:{PLANTS[path][2]}_dye"
    pools = [pool(drop(me), conditions=[SURVIVES])]
    if kind in ("TALL", "REED"):
        pools = [pool(drop(me), conditions=[SURVIVES, state(path, half="lower")])]
    elif kind == "STAGED":
        pools.append(pool(drop(me), conditions=[state(path, age="1")]))
    elif kind in ("CURTAIN", "IVY"):
        # By hand the blossoms tear, only a petal is left now and then
        pools = [pool({"type": "minecraft:alternatives", "children": [drop(me, CAREFUL), drop(dye, chance(0.2))]})]
    elif kind == "CARPET":
        pools.append(pool({"type": "minecraft:alternatives", "children": [drop("minecraft:emerald", chance(0.004)),
                                                                         drop("minecraft:gold_nugget", chance(0.05), count=(1, 3))]},
                          conditions=[{"condition": "minecraft:inverted", "term": CAREFUL}]))
    elif kind == "PRICKLY_PEAR":
        pools.append(pool(drop("chloris:prickly_pear_fruit", count=(1, 2)), conditions=[state(path, age="2")]))
    elif kind == "FLYTRAP":
        pools.append(pool(drop("chloris:nutrient_dew"), conditions=[state(path, dew="true")]))
    elif kind == "SUNDEW":
        pools.append(pool(drop("chloris:sticky_dew_resin", count=(1, 2)), conditions=[state(path, resin="3")]))
    return {"type": "minecraft:block", "pools": pools, "random_sequence": f"chloris:blocks/{path}"}


def harvest(path, fruit, seed):
    """An unripe crop gives back what was planted, a ripe one its fruit and a seed or two."""
    ripe = state(path, age="3")
    lucky = {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:binomial_with_bonus_count",
             "parameters": {"extra": 0, "probability": 0.5714286}}
    fruits = drop(fruit, count=(2, 3))
    fruits["functions"].append(lucky)
    pools = [pool({"type": "minecraft:alternatives", "children": [{**fruits, "conditions": [ripe]}, drop(seed)]})]
    if seed != fruit:
        pools.append(pool(drop(seed, count=(1, 2)), conditions=[ripe]))
    return {"type": "minecraft:block", "functions": [{"function": "minecraft:explosion_decay"}], "pools": pools, "random_sequence": f"chloris:blocks/{path}"}


# ---------------------------------------------------------------- recipes

def shapeless(result, count, *parts, group=None, category="misc"):
    data = {"type": "minecraft:crafting_shapeless", "category": category}
    if group:
        data["group"] = group
    return {**data, "ingredients": list(parts), "result": {"count": count, "id": result}}


def shaped(result, count, pattern, category="misc", **key):
    return {"type": "minecraft:crafting_shaped", "category": category, "key": key, "pattern": pattern, "result": {"count": count, "id": result}}


def recipes(plants):
    """Name, recipe and the item that shows it in the recipe book."""
    for path, kind, soil in plants:
        dye, count = PLANTS[path][2:]
        yield f"{dye}_dye_from_{path}", shapeless(f"minecraft:{dye}_dye", count, "chloris:" + path, group=dye + "_dye"), "chloris:" + path
    resin = "chloris:sticky_dew_resin"
    yield "sticky_piston_from_resin", shaped("minecraft:sticky_piston", 1, ["R", "P"], "redstone", R=resin, P="minecraft:piston"), resin
    yield "lead_from_resin", shaped("minecraft:lead", 2, ["SS ", "SR ", "  S"], S="minecraft:string", R=resin), resin
    yield "slime_ball_from_resin", shapeless("minecraft:slime_ball", 1, resin, resin), resin
    yield "sugar_from_pitcher_nectar", shapeless("minecraft:sugar", 3, "chloris:pitcher_nectar"), "chloris:pitcher_nectar"
    yield "bug_net", shaped("chloris:bug_net", 1, [" WW", " WW", "S  "], "equipment", W="minecraft:string", S="minecraft:stick"), "minecraft:string"
    yield "insect_jar", shaped("chloris:insect_jar", 2, [" C ", "G G", "GGG"], G="minecraft:glass", C="minecraft:honeycomb"), "minecraft:glass"
    yield from fooddata.recipes(shapeless, shaped)
    yield from kitchenart.recipes(shaped)
    yield "mud_from_fresh_dew", shapeless("minecraft:mud", 2, "chloris:fresh_dew", "minecraft:dirt", "minecraft:dirt", category="building"), "chloris:fresh_dew"


def unlock(name, item):
    return {"parent": "minecraft:recipes/root",
            "criteria": {"has_item": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": [item]}]}},
                         "has_the_recipe": {"trigger": "minecraft:recipe_unlocked", "conditions": {"recipe": name}}},
            "requirements": [["has_the_recipe", "has_item"]], "rewards": {"recipes": [name]}}


# ---------------------------------------------------------------- everything

def data(plants, insects, crops, dishes):
    """Path below data and JSON."""
    def tags(place, values):
        return f"{place}.json", {"values": values}

    ids = {kind: ["chloris:" + p for p, k, _ in plants if k == kind] for kind in {k for _, k, _ in plants}}
    trapping = ("FLYTRAP", "PITCHER", "SUNDEW", "SNAP_BLOOM")
    tall = ids["TALL"]
    # Bees keep away from what would eat them, and from plants without blossoms
    small = ["chloris:" + p for p, k, _ in plants if k not in trapping + ("TALL", "REED", "LOTUS", "CURTAIN", "IVY", "CARPET")]
    bees = small + tall + ids["LOTUS"] + ids["CURTAIN"] + ids["IVY"] + ids["CARPET"]
    for folder in ("block", "item"):
        yield tags(f"minecraft/tags/{folder}/small_flowers", small)
        yield tags(f"minecraft/tags/{folder}/tall_flowers", tall)
        yield tags(f"minecraft/tags/{folder}/flowers", bees)
    yield tags("minecraft/tags/block/bee_attractive", bees)
    yield tags("minecraft/tags/block/climbable", ids["IVY"])
    yield tags("minecraft/tags/block/flower_pots", [f"chloris:potted_{p}" for p, k, s in plants if potted(k, s)])
    yield tags("minecraft/tags/block/sword_efficient", ["chloris:" + p for p, _, _ in plants])
    yield tags("minecraft/tags/block/frog_prefer_jump_to", ids["LOTUS"])
    for soil, blocks in SOILS.items():
        yield tags(f"chloris/tags/block/grows_on/{soil}", blocks)
    yield tags("chloris/tags/block/acidic_soil", ACIDIC)
    yield tags("chloris/tags/block/alkaline_soil", ALKALINE)
    yield tags("chloris/tags/block/pollinated", ["chloris:" + p for p, k, _ in plants if k in ("STAGED", "PRICKLY_PEAR", "SUNDEW", "PITCHER")]
               + ["#minecraft:saplings", "minecraft:sweet_berry_bush"])
    yield tags("chloris/tags/entity_type/insects", ["chloris:fly", "chloris:butterfly", "chloris:moth", "minecraft:bee", "minecraft:silverfish",
                                                        "minecraft:endermite"])
    yield tags("chloris/tags/item/trap_food", ["#chloris:insects", "minecraft:spider_eye", "minecraft:fermented_spider_eye", "minecraft:rotten_flesh"])
    yield tags("chloris/tags/item/insects", ["chloris:" + path for path in insects])
    yield tags("minecraft/tags/item/enchantable/durability", ["chloris:bug_net"])
    yield tags("chloris/tags/item/snap_bloom_food", ["#chloris:trap_food", "chloris:earthworm", "minecraft:beef", "minecraft:porkchop", "minecraft:mutton",
                                                     "minecraft:chicken", "minecraft:rabbit"])
    yield tags("chloris/tags/item/snap_bloom_gifts", ["chloris:" + p for p in ("ghost_orchid", "starlight_dewdrop", "black_rose", "moonbloom",
                                                                              "void_orchid", "abyssal_blossom", "amber_lantern", "golden_lotus", "dragonfruit",
                                                                              "starfruit", "dragonfruit_seeds", "starfruit_seeds")])
    yield tags("chloris/tags/block/worm_soil", ["#minecraft:dirt", "minecraft:farmland"])
    yield tags("chloris/tags/block/worm_homes", ["minecraft:mud", "minecraft:podzol", "minecraft:rooted_dirt"])
    yield tags("chloris/tags/block/worm_fed", ["#minecraft:crops", "#minecraft:saplings", "#chloris:pollinated", "minecraft:sugar_cane", "minecraft:cactus",
                                               "minecraft:nether_wart", "minecraft:cocoa"])
    yield tags("chloris/tags/block/lures", ["chloris:" + p for p, k, _ in plants if k in trapping])
    yield tags("chloris/tags/block/fly_bait", ["minecraft:composter"])
    yield tags("chloris/tags/block/moth_lights", ["minecraft:lantern", "minecraft:soul_lantern", "minecraft:jack_o_lantern", "minecraft:campfire",
                                                  "minecraft:soul_campfire", "chloris:moonbloom", "chloris:amber_lantern", tag("#minecraft:lanterns", False)])
    yield tags("chloris/tags/worldgen/biome/flies", ["#chloris:habitat/swamp"])
    for habitat, text in HABITATS.items():
        sure, maybe = (part.split() for part in text.split("|"))
        yield tags(f"chloris/tags/worldgen/biome/habitat/{habitat}", [f"minecraft:{b}" for b in sure]
                   + [tag(b if b[0] == "#" else f"minecraft:{b}", False) for b in maybe])
    yield tags("chloris/tags/worldgen/biome/has_wild_flora", [f"#chloris:habitat/{h}" for h in HABITATS])
    for path, kind, soil in plants:
        yield f"chloris/loot_table/blocks/{path}.json", loot(path, kind)
        if potted(kind, soil):
            yield f"chloris/loot_table/blocks/potted_{path}.json", {
                "type": "minecraft:block", "pools": [pool(drop("minecraft:flower_pot"), conditions=[SURVIVES]),
                                                     pool(drop("chloris:" + path), conditions=[SURVIVES])],
                "random_sequence": f"chloris:blocks/potted_{path}"}
    yield "chloris/loot_table/blocks/insect_jar.json", {
        "type": "minecraft:block", "random_sequence": "chloris:blocks/insect_jar",
        "pools": [pool(drop("chloris:insect_jar"), conditions=[SURVIVES]),
                  pool({"type": "minecraft:alternatives", "children": [drop("chloris:" + path, state("insect_jar", insect=str(i)))
                                                                       for i, path in enumerate(insects, 1)]}, conditions=[SURVIVES])]}
    chances = {p: 0.65 for p, _, _ in plants}
    for place, value in fooddata.data(crops, dishes, tags, harvest):
        if place == "compost":
            chances |= value
        else:
            yield place, value
    yield from kitchenart.data(tags, lambda path: {"type": "minecraft:block", "pools": [pool(drop("chloris:" + path), conditions=[SURVIVES])],
                                                   "random_sequence": f"chloris:blocks/{path}"})
    for name, recipe, item in recipes(plants):
        yield f"chloris/recipe/{name}.json", recipe
        yield f"chloris/advancement/recipes/{name}.json", unlock("chloris:" + name, item)
    yield from guidedata.data([path for path, _, _ in plants], insects, crops)
    yield "chloris/worldgen/configured_feature/wild_flora.json", {"type": "chloris:wild_flora", "config": {}}
    yield "chloris/worldgen/placed_feature/wild_flora.json", {"feature": "chloris:wild_flora", "placement": []}
    for loader in ("neoforge", "forge"):
        yield f"chloris/{loader}/biome_modifier/wild_flora.json", {
            "type": f"{loader}:add_features", "biomes": "#chloris:has_wild_flora", "features": "chloris:wild_flora", "step": "vegetal_decoration"}
    yield "neoforge/data_maps/item/compostables.json", {"values": {f"chloris:{p}": {"chance": c} for p, c in chances.items()}}


# ---------------------------------------------------------------- Neptune Shader

# Numbers of shaders/block.properties and what they do there
SHADER = {
    101: "Flowers, bend in the wind and for the player", 102: "Crops, bend in the wind and for the player",
    103: "Lower half of the tall plants", 104: "Upper half of the tall plants",
    106: "Climbs on walls", 107: "Hangs from the ceiling", 112: "Floats on the waves", 113: "Lies flat, does not move", 114: "In a pot, does not move",
    116: "Stiff in the wind, but bends for the player", 130: "Hangs and glows warm",
    131: "Bends and glows where it is more red than green", 132: "Bends and glows in its light parts",
}
GLOW = {"frost_petal": 132, "starlight_dewdrop": 132, "solaris_orchid": 132, "ghost_orchid": 132, "abyssal_blossom": 131, "void_orchid": 131,
        "cinder_bloom": 131}


def shader(plants, crops):
    """The text of compat/neptune_shader/chloris_block.properties."""
    lines = {number: [] for number in SHADER}
    for path, kind, soil in plants:
        me = "chloris:" + path
        if kind in ("TALL", "REED"):
            lines[103].append(me + ":half=lower")
            lines[104].append(me + ":half=upper")
        elif path == "amber_lantern":
            lines[107].append(me + ":tip=false")
            lines[130].append(me + ":tip=true")
        elif kind == "MOONBLOOM":
            lines[101].append(me + ":open=false")
            lines[132].append(me + ":open=true")
        else:
            lines[GLOW.get(path) or {"IVY": 106, "CURTAIN": 107, "LOTUS": 112, "CARPET": 113, "FLYTRAP": 116, "PITCHER": 116, "SNAP_BLOOM": 116,
                                     "BELL": 116, "PRICKLY_PEAR": 116}.get(kind, 101)].append(me)
        if potted(kind, soil):
            lines[114].append("chloris:potted_" + path)
    lines[102] = ["chloris:" + block for block, *_ in crops]
    text = """# Chloris
# woldan wno91x xafterman xaeonn
# Copyright 2026. All rights reserved.

# What the plants of Chloris are for Neptune Shader. The numbers are those of its shaders/block.properties.
# A number may stand only once in that file, so these names go to the end of the line that is already there:
#     python tools/shadercompat.py <folder of the shader> --write
# Generated by tools/generate_chloris_assets.py, do not edit.
"""
    for number, names_ in lines.items():
        text += f"\n# {SHADER[number]}\nblock.{number}=" + " \\\n    ".join(" ".join(names_[i:i + 4]) for i in range(0, len(names_), 4)) + "\n"
    return text
