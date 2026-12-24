# Chloris
# woldan wno91x xafterman xaeonn
# Copyright 2026. All rights reserved.
"""Names, recipes, drops, tags, models and sounds of crops, dishes and effects.

In: the lines of core/Crop.java and core/Dish.java. Out: the same kinds of tables as floradata, for the newest version.
INVARIANT: the ingredients here are the only place that says how a dish is made.
INVARIANT: every dish has one recipe, and no two recipes ask for the same things.
INVARIANT: a recipe takes exactly the cups, bottles and bowls that come back after the meal, bottles of ingredients come back at once.
"""
CUPS, WATER, HONEY, EGG = "chloris:tea_cup", "minecraft:water_bucket", "minecraft:honey_bottle", "minecraft:egg"
MILK, SUGAR, WHEAT, BREAD, BOWL = "minecraft:milk_bucket", "minecraft:sugar", "minecraft:wheat", "minecraft:bread", "minecraft:bowl"
BOTTLE, NECTAR, RESIN, DEW, VANILLA = "minecraft:glass_bottle", "chloris:pitcher_nectar", "chloris:sticky_dew_resin", "chloris:fresh_dew", "chloris:vanilla_pod"
GLASS, ONION, MINT, PEPPER, TOMATO = "chloris:tea_glass", "chloris:onion", "chloris:fresh_mint", "chloris:red_pepper", "chloris:sun_tomato"
BEEF = "minecraft:beef"
# English and Turkish name, how many come out, what goes in
DISHES = {
    "lavender_petals": ("Lavender Petals", "Lavanta Yaprakları", 3, ["chloris:lavender"] * 2),
    "rose_petals": ("Rose Petals", "Gül Yaprakları", 3, ["chloris:black_rose"] * 2),
    "violet_petals": ("Violet Petals", "Menekşe Yaprakları", 3, ["chloris:woodland_violet"] * 2),
    "lavender_calming_tea": ("Lavender Calming Tea", "Sakinleştirici Lavanta Çayı", 2, [CUPS, CUPS, WATER, "chloris:lavender_petals", "chloris:lavender_petals"]),
    "hibiscus_ruby_tea": ("Hibiscus Ruby Tea", "Yakut Hibiskus Çayı", 2, [CUPS, CUPS, WATER, "chloris:hibiscus", "chloris:hibiscus"]),
    "chamomile_honey_tea": ("Chamomile Honey Tea", "Ballı Papatya Çayı", 2, [CUPS, CUPS, WATER, "chloris:wild_chamomile", "chloris:wild_chamomile", HONEY]),
    "jasmine_green_tea": ("Jasmine Green Tea", "Yaseminli Yeşil Çay", 2, [CUPS, CUPS, WATER, "chloris:jasmine", "minecraft:fern"]),
    "cinder_spice_chai": ("Cinder Spice Chai", "Kor Baharatlı Çay", 2, [CUPS, CUPS, MILK, "chloris:cinder_bloom", VANILLA, SUGAR]),
    "moonbloom_night_elixir": ("Moonbloom Night Elixir", "Ay Çiçeği Gece İksiri", 1, [BOTTLE, DEW, "chloris:moonbloom", "chloris:lavender_petals", NECTAR]),
    "starlight_dew_tonic": ("Starlight Dew Tonic", "Yıldız Çiyi Toniği", 1, [BOTTLE, DEW, "chloris:starlight_dewdrop", "chloris:frost_petal", NECTAR]),
    "berry_smoothie": ("Berry Smoothie", "Orman Meyveli Smoothie", 2, [BOTTLE, BOTTLE, MILK, "chloris:strawberry", "chloris:blueberry", "chloris:blackberry"]),
    "starfruit_cooler": ("Starfruit Cooler", "Yıldız Meyveli Serinletici", 2, [BOTTLE, BOTTLE, DEW, "chloris:starfruit", "minecraft:snowball", SUGAR]),
    "strawberry_cream_tart": ("Strawberry Cream Tart", "Çilekli Kremalı Tart", 2, ["chloris:strawberry", "chloris:strawberry", "chloris:strawberry", MILK, WHEAT, WHEAT, EGG]),
    "blueberry_pancake_stack": ("Blueberry Pancake Stack", "Yaban Mersinli Pankek", 1, ["chloris:blueberry", "chloris:blueberry", WHEAT, WHEAT, EGG, NECTAR]),
    "rose_petal_jam_toast": ("Rose Petal Jam Toast", "Gül Reçelli Tost", 1, ["chloris:rose_petals", "chloris:rose_petals", SUGAR, BREAD]),
    "candied_violets": ("Candied Violets", "Şekerli Menekşe", 3, ["chloris:violet_petals", "chloris:violet_petals", "chloris:violet_petals", RESIN, SUGAR]),
    "floral_macaron_box": ("Floral Macaron Box", "Çiçekli Makaron Kutusu", 2, ["chloris:rose_petals", "chloris:lavender_petals", "chloris:violet_petals", EGG, SUGAR, "minecraft:paper"]),
    "vanilla_bean_brioche": ("Vanilla Bean Brioche", "Vanilyalı Brioş", 2, [VANILLA, WHEAT, WHEAT, WHEAT, EGG, SUGAR]),
    "honeyed_fig_cake": ("Honeyed Fig Cake", "Ballı İncir Keki", 2, ["chloris:sweet_fig", "chloris:sweet_fig", HONEY, WHEAT, WHEAT, EGG]),
    "sun_tomato_bruschetta": ("Sun-Tomato Bruschetta", "Güneş Domatesli Bruschetta", 1, ["chloris:sun_tomato", "chloris:sun_tomato", BREAD]),
    "dragonfruit_sorbet": ("Dragonfruit Sorbet", "Ejder Meyveli Sorbe", 1, ["chloris:dragonfruit", "minecraft:snowball", "minecraft:snowball", SUGAR, BOWL]),
    "starfruit_tartlet": ("Starfruit Tartlet", "Yıldız Meyveli Tartölet", 2, ["chloris:starfruit", "chloris:starfruit", WHEAT, WHEAT, EGG, SUGAR]),
    "blackberry_crumble": ("Blackberry Crumble", "Böğürtlenli Crumble", 2, ["chloris:blackberry", "chloris:blackberry", "chloris:blackberry", WHEAT, WHEAT, SUGAR]),
    "vanilla_custard": ("Vanilla Custard", "Vanilyalı Muhallebi", 1, [VANILLA, MILK, EGG, SUGAR, BOWL]),
    "honey_glazed_figs": ("Honey-Glazed Figs", "Bal Glazeli İncir", 2, ["chloris:sweet_fig", "chloris:sweet_fig", HONEY, RESIN]),
    "violet_shortbread": ("Violet Shortbread", "Menekşeli Kurabiye", 3, ["chloris:violet_petals", WHEAT, WHEAT, SUGAR]),
    "lotus_truffle_soup": ("Lotus Root & Truffle Soup", "Lotus Kökü ve Trüf Çorbası", 1, ["chloris:lotus_root", "chloris:lotus_root", "chloris:garden_truffle", BOWL]),
    "botanical_garden_salad": ("Botanical Garden Salad", "Botanik Bahçe Salatası", 1, ["chloris:sun_tomato", "chloris:rose_petals", "chloris:violet_petals", "minecraft:carrot", BOWL]),
    "wild_herb_stew": ("Wild Herb & Mushroom Stew", "Yabani Otlu Mantar Yahnisi", 1, ["minecraft:brown_mushroom", "minecraft:red_mushroom", "chloris:fern_blossom", "minecraft:baked_potato", BOWL]),
    "sun_tomato_soup": ("Sun-Tomato Soup", "Güneş Domatesi Çorbası", 1, ["chloris:sun_tomato", "chloris:sun_tomato", "chloris:sun_tomato", BOWL]),
    "nectar_glazed_roast": ("Nectar-Glazed Roast", "Nektar Glazeli Rosto", 1, ["minecraft:cooked_beef", NECTAR, RESIN, "chloris:wild_chamomile"]),
    "stuffed_fig_platter": ("Stuffed Fig & Berry Platter", "İncir Dolması ve Meyve Tabağı", 1, ["chloris:sweet_fig", "chloris:sweet_fig", "chloris:strawberry", "chloris:blueberry", "chloris:blackberry", BOWL]),
    "lotus_root_chips": ("Lotus Root Chips", "Lotus Kökü Cipsi", 1, "chloris:lotus_root"),
    "truffle_toast": ("Truffle Toast", "Trüflü Tost", 1, ["chloris:garden_truffle", BREAD, "chloris:wild_chamomile"]),
    "lentil_soup": ("Lentil Soup", "Mercimek Çorbası", 1, ["chloris:lentils", "chloris:lentils", ONION, MINT, BOWL]),
    "menemen": ("Menemen", "Menemen", 1, [TOMATO, TOMATO, PEPPER, EGG, BOWL]),
    "manti": ("Mantı", "Mantı", 2, [WHEAT, WHEAT, BEEF, ONION, MILK, MINT, BOWL, BOWL]),
    "bulgur_pilaf": ("Bulgur Pilaf with Chickpeas", "Nohutlu Bulgur Pilavı", 2, [WHEAT, WHEAT, "chloris:chickpeas", "chloris:chickpeas", ONION, BOWL, BOWL]),
    "stuffed_peppers": ("Stuffed Peppers", "Biber Dolması", 2, [PEPPER, PEPPER, WHEAT, ONION, TOMATO, MINT]),
    "lahmacun": ("Lahmacun", "Lahmacun", 1, "chloris:raw_lahmacun"),
    "simit": ("Simit", "Simit", 1, "chloris:raw_simit"),
    "baklava": ("Baklava", "Baklava", 1, "chloris:raw_baklava"),
    "kunefe": ("Künefe", "Künefe", 1, "chloris:raw_kunefe"),
    "turkish_tea": ("Turkish Tea", "Demli Çay", 2, [GLASS, GLASS, WATER, "chloris:tea_leaves", "chloris:tea_leaves"]),
    "turkish_coffee": ("Turkish Coffee", "Türk Kahvesi", 2, [CUPS, CUPS, WATER, "chloris:roasted_coffee", SUGAR]),
    "ayran": ("Ayran", "Ayran", 2, [BOTTLE, BOTTLE, MILK, MINT]),
}
# What waits for the oven. raw_ and the name of the dish, block/StoneOvenBlock and any furnace turn one into the other
RAW = {
    "raw_simit": ("Raw Simit", "Çiğ Simit", 2, [WHEAT, WHEAT, "chloris:sesame", NECTAR]),
    "raw_lahmacun": ("Raw Lahmacun", "Çiğ Lahmacun", 2, [WHEAT, WHEAT, BEEF, ONION, PEPPER]),
    "raw_baklava": ("Raw Baklava", "Çiğ Baklava", 4, [WHEAT, WHEAT, WHEAT, "chloris:pistachio", "chloris:pistachio", HONEY]),
    "raw_kunefe": ("Raw Künefe", "Çiğ Künefe", 2, [WHEAT, WHEAT, MILK, SUGAR, "chloris:pistachio"]),
}
MORE_PETALS = {"minecraft:rose_bush": 3, "minecraft:poppy": 1}
# Block and fruit of a crop
CROPS = {
    "strawberry_plant": ("Strawberry Plant", "Çilek Fidesi"), "blueberry_bush": ("Blueberry Bush", "Yaban Mersini Çalısı"),
    "blackberry_bush": ("Blackberry Bush", "Böğürtlen Çalısı"), "fig_bush": ("Fig Bush", "İncir Çalısı"),
    "sun_tomato_vine": ("Sun-Tomato Vine", "Güneş Domatesi Asması"), "lotus_root_crop": ("Lotus Root Plant", "Lotus Kökü Bitkisi"),
    "vanilla_vine": ("Vanilla Vine", "Vanilya Sarmaşığı"), "dragonfruit_cactus": ("Dragonfruit Cactus", "Ejder Meyvesi Kaktüsü"),
    "starfruit_bush": ("Starfruit Bush", "Yıldız Meyvesi Çalısı"),
    "lentil_plant": ("Lentil Plant", "Mercimek Bitkisi"), "chickpea_plant": ("Chickpea Plant", "Nohut Bitkisi"),
    "pepper_plant": ("Pepper Plant", "Biber Fidesi"), "onion_plant": ("Onion Plant", "Soğan Bitkisi"),
    "mint_plant": ("Mint Plant", "Nane Bitkisi"), "sesame_plant": ("Sesame Plant", "Susam Bitkisi"),
    "tea_bush": ("Tea Bush", "Çay Çalısı"), "coffee_bush": ("Coffee Bush", "Kahve Çalısı"),
    "pistachio_bush": ("Pistachio Bush", "Antep Fıstığı Çalısı"),
}
FRUITS = {
    "strawberry": ("Strawberry", "Çilek"), "blueberry": ("Blueberries", "Yaban Mersini"), "blackberry": ("Blackberries", "Böğürtlen"),
    "sweet_fig": ("Sweet Fig", "Tatlı İncir"), "sun_tomato": ("Sun-Tomato", "Güneş Domatesi"), "lotus_root": ("Lotus Root", "Lotus Kökü"),
    "vanilla_pod": ("Vanilla Pod", "Vanilya Çubuğu"), "dragonfruit": ("Dragonfruit", "Ejder Meyvesi"), "starfruit": ("Starfruit", "Yıldız Meyvesi"),
    "lentils": ("Lentils", "Mercimek"), "chickpeas": ("Chickpeas", "Nohut"), "red_pepper": ("Red Pepper", "Kırmızı Biber"),
    "onion": ("Onion", "Soğan"), "fresh_mint": ("Fresh Mint", "Taze Nane"), "sesame": ("Sesame", "Susam"),
    "tea_leaves": ("Tea Leaves", "Çay Yaprağı"), "coffee_beans": ("Coffee Beans", "Kahve Çekirdeği"), "pistachio": ("Pistachios", "Antep Fıstığı"),
}
# These are cooked with and never eaten raw, as in core/Crop.java
SPICES = ("vanilla_pod", "lentils", "chickpeas", "sesame", "tea_leaves", "coffee_beans")
SEEDS = {
    "sweet_fig_seeds": ("Fig Seeds", "İncir Tohumu"), "sun_tomato_seeds": ("Sun-Tomato Seeds", "Güneş Domatesi Tohumu"),
    "dragonfruit_seeds": ("Dragonfruit Seeds", "Ejder Meyvesi Tohumu"), "starfruit_seeds": ("Starfruit Seeds", "Yıldız Meyvesi Tohumu"),
    "red_pepper_seeds": ("Pepper Seeds", "Biber Tohumu"),
}
EFFECTS = {
    "botanical_vitality": ("Botanical Vitality", "Bitkisel Canlılık"), "soothing_calm": ("Soothing Calm", "Huzur"),
    "green_thumb": ("Green Thumb", "Yeşil Parmak"), "warming_comfort": ("Warming Comfort", "İç Isıtan Rahatlık"),
    "cooling_comfort": ("Cooling Comfort", "Serin Rahatlık"),
    "shared_table": ("Blessing of the Table", "Sofra Bereketi"),
}
SOUNDS = {
    "food.crunchy_solid": ("Something crunches", "Bir şey kıtırdar", [("entity.generic.eat", 1.0, 1.05), ("block.sweet_berry_bush.break", 0.5, 1.4)]),
    "food.soft_pastry": ("Soft bite", "Yumuşak ısırık", [("entity.generic.eat", 0.7, 0.8), ("block.wool.step", 0.9, 1.2)]),
    "food.juicy_fruit": ("Juicy bite", "Sulu ısırık", [("entity.generic.eat", 0.9, 1.25), ("block.honey_block.step", 0.6, 1.6)]),
    "food.hot_drink_tea": ("Sipping", "Yudumlama", [("entity.generic.drink", 0.8, 0.95), ("entity.generic.drink", 0.7, 1.1)]),
    "food.soup_bowl": ("Slurping", "Kaşıklama", [("entity.generic.drink", 0.8, 0.75), ("item.honey_bottle.drink", 0.5, 1.1)]),
    "food.clink": ("Cup clinks", "Fincan tıkırdar", [("block.decorated_pot.step", 0.8, 1.7), ("block.glass.hit", 0.6, 1.8)]),
    "food.swallow": ("Swallowing", "Yutma", [("entity.generic.drink", 0.6, 0.6)]),
    "kitchen.plate": ("Plate is put down", "Tabak konur", [("block.decorated_pot.place", 0.6, 1.5), ("block.wood.hit", 0.5, 1.2)]),
    "kitchen.pour": ("Something is poured", "Bir şey dökülür", [("item.bottle.fill", 0.8, 1.1)]),
    "kitchen.boil": ("Samovar hums", "Semaver fokurdar", [("block.brewing_stand.brew", 0.6, 0.8), ("block.lava.pop", 0.3, 1.6)]),
    "kitchen.foam": ("Coffee foams", "Kahve köpürür", [("block.bubble_column.upwards_ambient", 0.5, 1.5), ("block.brewing_stand.brew", 0.4, 1.4)]),
    "kitchen.fire": ("Oven crackles", "Fırın çıtırdar", [("block.campfire.crackle", 0.9, 0.9)]),
    "kitchen.baked": ("Something is baked", "Bir şey pişti", [("block.candle.extinguish", 0.8, 0.8), ("block.decorated_pot.hit", 0.6, 1.4)]),
    "kitchen.company": ("The table is shared", "Sofra paylaşılır", [("block.amethyst_block.chime", 0.9, 1.0), ("block.bell.use", 0.12, 1.8)]),
}
# How food of the game is eaten when its name says too little
EATING = {
    "crunchy_solid": ["minecraft:bread", "minecraft:apple", "minecraft:golden_apple", "minecraft:carrot", "minecraft:cookie", "minecraft:cooked_beef"],
    "soft_pastry": ["minecraft:pumpkin_pie"], "juicy_fruit": ["minecraft:melon_slice", "minecraft:sweet_berries", "minecraft:glow_berries", "minecraft:chorus_fruit"],
    "hot_drink_tea": ["minecraft:milk_bucket", "minecraft:honey_bottle", "minecraft:potion"],
    "soup_bowl": ["minecraft:mushroom_stew", "minecraft:rabbit_stew", "minecraft:beetroot_soup", "minecraft:suspicious_stew"],
}
SHARED = {"crunchy_solid": ["#c:foods/bread", "#c:foods/cookie"], "soft_pastry": ["#c:foods/pie"], "juicy_fruit": ["#c:foods/berry", "#c:foods/fruit"],
          "hot_drink_tea": ["#c:drinks"], "soup_bowl": ["#c:foods/soup"]}

KITCHEN = {"tea_cup": ("Tea Cup", "Çay Fincanı"), "tea_glass": ("Tea Glass", "Çay Bardağı"), "roasted_coffee": ("Roasted Coffee", "Kavrulmuş Kahve")}


VESSELS = {"CUP": CUPS, "GLASS": GLASS, "BOTTLE": BOTTLE, "BOWL": BOWL}


def wrong(dishes):
    """Dishes that make or lose a cup, a bottle or a bowl, and recipes nobody could tell apart. dishes: (path, style, vessel)."""
    seen = {}
    for path, _, vessel in dishes:
        _, _, count, parts = DISHES[path]
        for kind, item in VESSELS.items():
            if (parts.count(item) if isinstance(parts, list) else 0) != (count if kind == vessel else 0):
                yield f"{path}: {item}"
        other = seen.setdefault(str(sorted(parts)), path)
        if other != path:
            yield f"{path} and {other}"


def names():
    for path, both in CROPS.items():
        yield f"block.chloris.{path}", both
    for table in (FRUITS, SEEDS):
        for path, both in table.items():
            yield f"item.chloris.{path}", both
    for path, line in DISHES.items():
        yield f"item.chloris.{path}", line[:2]
    for path, line in RAW.items():
        yield f"item.chloris.{path}", line[:2]
    for path, both in KITCHEN.items():
        yield f"item.chloris.{path}", both
    for path, both in EFFECTS.items():
        yield f"effect.chloris.{path}", both


def lotus(step):
    """The stems under water, a leaf on it and at last the flower above it. The water ends at 14.2."""
    half = (3, 4.5, 6, 7)[step]
    def cross(low, high, wide, texture):
        for turn in (45, -45):
            faces = {side: {"uv": [0, 0, 16, 16], "texture": texture} for side in ("north", "south")}
            yield {"from": [8 - wide, low, 8], "to": [8 + wide, high, 8], "shade": False,
                   "rotation": {"origin": [8, 8, 8], "axis": "y", "angle": turn}, "faces": faces}
    parts = [*cross(0, 14, 7, "#stem"), {"from": [8 - half, 14.6, 8 - half], "to": [8 + half, 14.6, 8 + half], "shade": False,
             "faces": {side: {"uv": [0, 0, 16, 16], "texture": "#pad"} for side in ("up", "down")}}]
    if step == 3:
        parts += cross(14, 24, 5, "#bloom")
    return {"ambientocclusion": False, "render_type": "minecraft:cutout", "elements": parts, "textures": {
        "stem": f"chloris:block/lotus_root_crop_{step}", "pad": "chloris:block/lotus_root_pad", "particle": "chloris:block/lotus_root_pad",
        **({"bloom": "chloris:block/lotus_root_bloom"} if step == 3 else {})}}


def cactus(step):
    """Ribbed columns that branch, with a flower and then a fruit at every end."""
    ends = ((8, 0, 8, 5),), ((8, 0, 8, 9), (4.4, 4, 8, 5)), ((8, 0, 8, 12), (4.2, 5, 8, 6), (11.8, 7, 8, 5)), ((8, 0, 8, 12), (4.2, 5, 8, 6), (11.8, 7, 8, 5))
    parts = []

    def block(low, high, key, uv):
        parts.append({"from": [round(v, 2) for v in low], "to": [round(v, 2) for v in high],
                      "faces": {side: {"uv": list(uv), "texture": key} for side in ("north", "south", "west", "east", "up", "down")}})
    for n, (x, y, z, tall) in enumerate(ends[step]):
        r = 1.6 if n == 0 else 1.3
        block((x - r, y, z - r), (x + r, y + tall, z + r), "#stem", (0, 0, 8, min(16, tall * 1.5)))
        if n:
            # The arm that carries a branch
            block((min(x, 8), y + 0.4, z - 0.9), (max(x, 8), y + 2.4, z + 0.9), "#stem", (0, 4, 8, 8))
        if step == 2:
            block((x - 1.2, y + tall, z - 1.2), (x + 1.2, y + tall + 1.8, z + 1.2), "#fruit", (8, 0, 16, 8))
        if step == 3:
            block((x - 1.8, y + tall - 0.4, z - 1.8), (x + 1.8, y + tall + 3.2, z + 1.8), "#fruit", (0, 0, 8, 8))
            block((x - 0.7, y + tall + 3.2, z - 0.7), (x + 0.7, y + tall + 4, z + 0.7), "#stem", (0, 0, 4, 4))
    return {"ambientocclusion": False, "render_type": "minecraft:cutout", "elements": parts, "textures": {
        "stem": "chloris:block/dragonfruit_cactus_stem", "fruit": "chloris:block/dragonfruit_cactus_fruit",
        "particle": "chloris:block/dragonfruit_cactus_stem"}}


def models(crops):
    """crops: (block, kind, fruit, seed)."""
    for block, kind, fruit, seed in crops:
        # Rows of leaves in a field, a full shape for bushes
        for step in range(4):
            name = f"{block}_{step}"
            texture = f"chloris:block/{name}"
            yield f"models/block/{name}.json", lotus(step) if kind == "WATER" else cactus(step) if kind == "DESERT" else {"parent": "minecraft:block/crop", "render_type": "minecraft:cutout", "textures": {"crop": texture}} \
                if kind == "FIELD" else {"parent": "chloris:block/shape/bush", "render_type": "minecraft:cutout", "textures": {"cross": texture}}
        whole = {str(step): {"model": f"chloris:block/{block}_{step}"} for step in range(4)}
        yield f"blockstates/{block}.json", {"variants": {f"age={step}": model for step, model in whole.items()}}
    for item in (*FRUITS, *SEEDS, *DISHES, *RAW, *KITCHEN):
        yield f"models/item/{item}.json", {"parent": "minecraft:item/" + ("handheld" if item == "nectar_glazed_roast" else "generated"),
                                           "textures": {"layer0": f"chloris:item/{item}"}}
        yield f"items/{item}.json", {"model": {"type": "minecraft:model", "model": f"chloris:item/{item}"}}


def recipes(shapeless, shaped):
    """Name, recipe and the item that shows it in the recipe book."""
    def cooked(name, me, parts):
        for kind, ticks in (("smelting", 200), ("smoking", 100), ("campfire_cooking", 600)):
            yield name if kind == "smelting" else f"{name}_from_{kind}", {
                "type": f"minecraft:{kind}", "category": "food", "cookingtime": ticks, "experience": 0.35, "ingredient": parts, "result": {"id": me}}, parts
    for path, (_, _, count, parts) in (DISHES | RAW).items():
        me = "chloris:" + path
        if isinstance(parts, str):
            yield from cooked(path, me, parts)
        else:
            recipe = shapeless(me, count, *parts)
            # The most special part shows the recipe
            yield path, recipe, next((p for p in parts if p.startswith("chloris:") and p not in (CUPS, GLASS)), parts[0])
    for flower, count in MORE_PETALS.items():
        yield "rose_petals_from_" + flower.split(":")[1], shapeless("chloris:rose_petals", count + 1, *[flower] * 2, group="rose_petals"), flower
    yield "tea_cup", shaped("chloris:tea_cup", 4, ["C C", "CCC"], C="minecraft:clay_ball"), "minecraft:clay_ball"
    yield "tea_glass", shaped(GLASS, 4, ["G G", "G G"], G="minecraft:glass"), "minecraft:glass"
    yield from cooked("roasted_coffee", "chloris:roasted_coffee", "chloris:coffee_beans")
    for seed in SEEDS:
        fruit = "chloris:" + seed[:-len("_seeds")]
        yield seed, shapeless("chloris:" + seed, 1, fruit), fruit


def data(crops, dishes, tags, loot):
    """crops as in models, dishes: (path, style, vessel). tags and loot come from floradata."""
    all_ = ["chloris:" + block for block, *_ in crops]
    dry = ["chloris:" + block for block, kind, *_ in crops if kind != "WATER"]
    yield tags("minecraft/tags/block/crops", all_)
    yield tags("minecraft/tags/block/bee_growables", all_)
    yield tags("minecraft/tags/block/maintains_farmland", dry)
    yield tags("chloris/tags/block/grows_on/paddy", ["#minecraft:dirt", "minecraft:clay", "#minecraft:sand", "minecraft:gravel"])
    foods = {"fruit": ["chloris:" + f for f in ("sweet_fig", "dragonfruit", "starfruit")], "berry": ["chloris:strawberry", "chloris:blueberry", "chloris:blackberry"],
             "vegetable": ["chloris:sun_tomato", "chloris:lotus_root", "chloris:red_pepper", "chloris:onion"]}
    foods["soup"] = ["chloris:" + p for p, style, vessel in dishes if p.endswith(("_soup", "_stew"))]
    foods["candy"] = ["chloris:candied_violets"]
    foods["bread"] = ["chloris:simit"]
    foods["cookie"] = ["chloris:violet_shortbread"]
    for name, values in foods.items():
        yield tags(f"c/tags/item/foods/{name}", values)
    drinks = ["chloris:" + p for p, style, _ in dishes if style == "HOT_DRINK_TEA"]
    yield tags("c/tags/item/drinks", drinks)
    yield tags("c/tags/item/foods", ["chloris:" + p for p, style, _ in dishes if style != "HOT_DRINK_TEA"] + [f"#c:foods/{name}" for name in foods])
    yield tags("c/tags/item/seeds", ["chloris:" + s for s in SEEDS])
    fruits = ["chloris:" + f for f in FRUITS if f not in SPICES]
    for style, values in EATING.items():
        yield tags(f"chloris/tags/item/eating/{style}", values + ["chloris:" + p for p, s, _ in dishes if s.lower() == style]
                   + (fruits if style == "juicy_fruit" else []) + [{"id": t, "required": False} for t in SHARED[style]])
    for block, kind, fruit, seed in crops:
        yield f"chloris/loot_table/blocks/{block}.json", loot(block, "chloris:" + fruit, "chloris:" + seed)
    chances = {p: 0.3 if p.endswith("_petals") else 0.85 for p, _, vessel in dishes if vessel == "NONE"}
    chances |= {f: 0.65 for f in FRUITS} | {s: 0.3 for s in SEEDS}
    yield "compost", chances
