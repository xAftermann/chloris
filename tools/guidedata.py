# Chloris
# woldan wno91x xafterman xaeonn
# Copyright 2026. All rights reserved.
"""What the game itself tells about the mod: the advancement tab, the lines below item names, the hints in the kitchen and the settings.

In: the lines of the tables in core. Out: names() with both languages and data() with the advancements, for the newest version.
INVARIANT: a trigger called code() is set off by platform/GardenTab, tools/validate_chloris_assets.py looks for the call.
INVARIANT: only triggers and conditions that read the same from 1.20 on, tools/buildmod.py changes icon and background alone.
INVARIANT: a text never names a number that a server may change in its settings.
"""
FOLDER = "chloris/advancement/garden"
TRAPS = ("venus_flytrap", "pitcher_plant", "sundew", "giant_snap_bloom")
HYBRIDS = ("royal_indigo_rose", "solaris_orchid", "prism_hydrangea", "gilded_lotus")
TURKISH = ("lentil_soup", "menemen", "manti", "bulgur_pilaf", "stuffed_peppers", "lahmacun", "simit", "baklava", "kunefe", "turkish_tea",
           "turkish_coffee", "ayran")


# ---------------------------------------------------------------- what an entry waits for, name of the criterion to criterion

def carried(paths):
    return {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": ["chloris:" + path for path in paths]}]}}


def one(*paths):
    """Any of these in the inventory."""
    return {"has": carried(paths)}


def each(paths):
    """All of these, one after another."""
    return {path: carried([path]) for path in paths}


def eaten(paths):
    return {path: {"trigger": "minecraft:consume_item", "conditions": {"item": {"items": ["chloris:" + path]}}} for path in paths}


def code():
    return {"done": {"trigger": "minecraft:impossible"}}


def tree(plants, insects, crops):
    """Entry: parent, icon, frame, both titles, both descriptions, criteria. A parent stands above its children."""
    flowers = [path for path in plants if path not in TRAPS]
    fruits = list(dict.fromkeys(fruit for _, _, fruit, _ in crops))
    seeds = [seed for _, _, _, seed in crops if seed not in fruits]
    return {
        "root": (None, "chloris:bluebell", "task", "Chloris", "Chloris",
                 "Flowers, small animals and a laid table", "Çiçekler, küçük canlılar ve kurulu bir sofra",
                 {"here": {"trigger": "minecraft:tick"}}),

        "flower": ("root", "chloris:lavender", "task", "By the Wayside", "Yol Kenarından",
                   "Pick a flower of Chloris. Meadows, woods, deserts and swamps have their own",
                   "Bir Chloris çiçeği toplayın. Çayırın, ormanın, çölün ve bataklığın çiçekleri ayrıdır", one(*flowers)),
        "hybrids": ("flower", "chloris:monarch_butterfly", "task", "Matchmaker", "Çöpçatan",
                    "Plant two flowers that suit each other within two blocks and wait for a butterfly, a moth or a bee. Not every visit brings a new kind",
                    "Birbirine uyan iki çiçeği en fazla iki blok arayla ekin ve kelebek, güve ya da arı bekleyin. Her ziyaretten yeni bir tür çıkmaz",
                    {**code(), **one(*HYBRIDS)}),
        "indigorose": ("hybrids", "chloris:royal_indigo_rose", "task", "Ink and Thorns", "Mürekkep ve Diken",
                       "Grow a Royal Indigo Rose out of a black rose and a bluebell",
                       "Kara gül ile çan sümbülünden Kraliyet Çivit Gülü yetiştirin", one("royal_indigo_rose")),
        "solaris": ("hybrids", "chloris:solaris_orchid", "task", "A Ghost in the Sun", "Güneşe Çıkan Hayalet",
                    "Grow a Solaris Orchid out of a ghost orchid and a sun marigold",
                    "Hayalet orkide ile güneş kadifesinden Solaris Orkidesi yetiştirin", one("solaris_orchid")),
        "prism": ("hybrids", "chloris:prism_hydrangea", "task", "Every Color at Once", "Her Renkten Biraz",
                  "Grow a Prism Hydrangea out of a blue and a pink hydrangea",
                  "Mavi ortanca ile pembe ortancadan Prizma Ortancası yetiştirin", one("prism_hydrangea")),
        "gildedlotus": ("hybrids", "chloris:gilded_lotus", "task", "Gold on the Water", "Suyun Altını",
                        "Grow a Gilded Lotus out of a golden lotus and a pink water lily",
                        "Altın nilüfer ile pembe nilüferden Yaldızlı Nilüfer yetiştirin", one("gilded_lotus")),
        "gardener": ("hybrids", "minecraft:flowering_azalea", "challenge", "Master Gardener", "Usta Bahçıvan",
                     "Hold all four flowers that only insects can bring", "Yalnızca böceklerin getirebildiği dört çiçeği de elinize alın", each(HYBRIDS)),
        "hydrangeas": ("flower", "chloris:blue_hydrangea", "task", "The Soil Decides", "Rengi Toprak Verir",
                       "Hold a blue and a pink hydrangea. Podzol, mud or moss below a hydrangea turns it blue, clay or calcite turns it pink",
                       "Mavi ve pembe ortancayı elinize alın. Altındaki podzol, çamur ya da yosun ortancayı maviye, kil ya da kireç taşı pembeye çevirir",
                       each(("blue_hydrangea", "pink_hydrangea"))),
        "moonbloom": ("flower", "chloris:moonbloom", "task", "Night Shift", "Gece Nöbeti",
                      "Pick a moonbloom. It grows in meadows and only opens at night",
                      "Bir ay çiçeği toplayın. Çayırda yetişir, yalnızca gece açılır", one("moonbloom")),
        "dew": ("flower", "chloris:fresh_dew", "task", "Before Breakfast", "Gün Doğarken",
                "Hold a glass bottle to a dew bell. It collects dew at sunrise and rain at any hour",
                "Çiy çanına cam şişe tutun. Gün doğarken çiy, her saatte yağmur toplar", one("fresh_dew")),
        "herbarium": ("flower", "minecraft:writable_book", "challenge", "Pressed Between Pages", "Sayfalar Arasında",
                      "Hold every plant of Chloris at least once", "Chloris'in bütün bitkilerini en az bir kez elinize alın", each(plants)),

        "trap": ("root", "chloris:venus_flytrap", "task", "It Bites Back", "Isıran Çiçek",
                 "Dig up a plant that eats insects. They grow in swamps and jungles",
                 "Böcek yiyen bir bitkiyi yerinden sökün. Bataklıkta ve yağmur ormanında yetişirler", one(*TRAPS)),
        "leftovers": ("trap", "chloris:nutrient_dew", "task", "Leftovers", "Yemek Artığı",
                      "Feed a Venus flytrap an insect, a spider eye or rotten flesh, then take the dew it leaves. It works like bone meal",
                      "Venüs sinek kapanına böcek, örümcek gözü ya da çürük et verin, bıraktığı çiyi alın. Kemik tozu gibi iş görür", one("nutrient_dew")),
        "resin": ("trap", "chloris:sticky_dew_resin", "task", "Sticky Fingers", "Eli Yapışkan",
                  "Take the resin of a sundew once its drops shine. Sticky pistons and leads can be made with it",
                  "Damlaları parlayan güneş gülünden reçine alın. Yapışkan piston ve kayış yapımında kullanılır", one("sticky_dew_resin")),
        "nectar": ("trap", "chloris:pitcher_nectar", "task", "More Than Rain", "Yağmurdan Fazlası",
                   "Hold a glass bottle to a full pitcher plant. Rain and insects fill it",
                   "Dolu bir ibrik otuna cam şişe tutun. İbriği yağmur ve böcekler doldurur", one("pitcher_nectar")),
        "snapbloom": ("trap", "chloris:giant_snap_bloom", "goal", "Three Courses", "Üç Öğün",
                      "Feed a giant snap bloom three times with meat or insects and take the gift out of its open flower",
                      "Dev kapan çiçeğini et ya da böcekle üç kez doyurun, açılan çiçeğinden hediyesini alın", code()),

        "net": ("root", "chloris:bug_net", "task", "Gently Now", "İncitmeden",
                "Make a bug net from string and a stick", "İp ve çubuktan böcek ağı yapın", one("bug_net")),
        "insect": ("net", "chloris:blue_morpho", "task", "Caught in Flight", "Havada Yakalandı",
                   "Catch a fly, a butterfly or a moth with the net. Moths come out at night and like lanterns",
                   "Ağla bir sinek, kelebek ya da güve yakalayın. Güveler gece çıkar, feneri sever", one(*insects)),
        "jar": ("insect", "chloris:insect_jar", "task", "Living Lantern", "Canlı Fener",
                "Put an insect into an insect jar. Moths shine the brightest",
                "Böcek kavanozuna bir böcek koyun. En parlak ışığı güveler verir", code()),
        "fieldnotes": ("insect", "chloris:luna_moth", "challenge", "Field Notes", "Arazi Defteri",
                       "Catch every kind of insect", "Bütün böcek türlerini yakalayın", each(insects)),

        "crop": ("root", "chloris:strawberry", "task", "What You Sow", "Ne Ekersen Onu Biçersin",
                 "Pick a crop of Chloris that grows wild. One click is enough, the plant stays and bears again",
                 "Yabani bir Chloris ekinini toplayın. Tıklamak yeter, bitki kalır ve yeniden verir", one(*fruits, *seeds)),
        "earthworm": ("crop", "chloris:earthworm", "task", "Wriggling Treasure", "Kıpır Kıpır Hazine",
                      "Find an earthworm: till soil, dig mud or podzol or empty a full composter. Rain brings more of them",
                      "Solucan bulun: toprak çapalayın, çamur ya da podzol kazın veya dolu gübre varilini boşaltın. Yağmurda daha çok çıkar", one("earthworm")),
        "wormsoil": ("earthworm", "minecraft:farmland", "task", "Friend of the Field", "Tarlanın Dostu",
                     "Throw an earthworm onto soil. Plants grow much faster there for a while and the harvest is bigger",
                     "Toprağa solucan atın. Orada bitkiler bir süre çok daha hızlı büyür, hasat da bollaşır", code()),
        "truffle": ("wormsoil", "chloris:garden_truffle", "goal", "Black Gold", "Kara Elmas",
                    "Harvest ripe crops from farmland with worms until a garden truffle comes up",
                    "Solucanlı tarladan olgun ekin toplayın, er geç bahçe trüfü çıkar", one("garden_truffle")),
        "lotusroot": ("crop", "chloris:lotus_root", "task", "Wet Feet", "Ayakları Suda",
                      "Plant a lotus root in still water one block deep, above dirt, clay or sand",
                      "Lotus kökünü bir blok derinliğinde durgun suya, toprağın, kilin ya da kumun üstüne ekin",
                      {"planted": {"trigger": "minecraft:placed_block", "conditions": {"location": [
                          {"condition": "minecraft:block_state_property", "block": "chloris:lotus_root_crop"}]}}}),
        "baskets": ("crop", "chloris:dragonfruit", "challenge", "Full Baskets", "Sepetler Dolu",
                    "Harvest every crop of Chloris", "Chloris'in bütün ekinlerinden hasat edin", each(fruits)),

        "sofra": ("root", "chloris:sofra", "task", "Take a Seat", "Sofraya Buyurun",
                  "Make a copper tray table. Click with food to serve it, hold an empty hand on it to eat",
                  "Sofra yapın. Yemekle tıklayınca tabak konur, boş elle basılı tutunca yenir", one("sofra")),
        "oven": ("sofra", "chloris:stone_oven", "task", "Daily Bread", "Ekmek Teknesi",
                 "Build a stone oven and light it with logs, planks or coal", "Taş fırın kurun; odun, tahta ya da kömürle yakın", code()),
        "baked": ("oven", "chloris:simit", "task", "Hot from the Oven", "Fırından Yeni Çıktı",
                  "Put raw simit, lahmacun, baklava, künefe or a potato into the burning oven and take it out once it is done",
                  "Yanan fırına çiğ simit, lahmacun, baklava, künefe ya da patates koyun, pişince alın", code()),
        "samovar": ("sofra", "chloris:samovar", "task", "The Water Sings", "Semaver Kaynıyor",
                    "Set up a samovar: a bucket of water first, then coal, then tea leaves",
                    "Semaveri kurun: önce su kovası, sonra kömür, sonra çay yaprağı", code()),
        "tea": ("samovar", "chloris:turkish_tea", "task", "As Red as It Should Be", "Tavşan Kanı",
                "Fill a tea glass at the samovar. One brew is enough for six", "Semaverden çay bardağı doldurun. Bir demden altı bardak çıkar", code()),
        "cezve": ("sofra", "chloris:cezve", "task", "On Hot Sand", "Kumda Kahve",
                  "Put a cezve onto a burning furnace, a magma block or hot sand. First goes water, then roasted coffee",
                  "Cezveyi yanan ocağa, magma bloğuna ya da kızgın kuma koyun. Önce su, sonra kavrulmuş kahve", code()),
        "coffee": ("cezve", "chloris:turkish_coffee", "task", "Remembered for Forty Years", "Kırk Yıl Hatırı Var",
                   "Pour the coffee into a tea cup once it foams. The cezve holds two", "Kahve köpürünce çay fincanına dökün. Cezveden iki fincan çıkar", code()),
        "company": ("sofra", "chloris:baklava", "goal", "Room for One More", "Bir Tabak Daha",
                    "Eat at the table together with a friend, or with a villager close by",
                    "Sofrada bir arkadaşınızla ya da yakında bir köylü varken yemek yiyin",
                    {"shared": {"trigger": "minecraft:effects_changed", "conditions": {"effects": {"chloris:shared_table": {}}}}}),
        "feast": ("sofra", "chloris:lentil_soup", "challenge", "Nothing Left on the Plate", "Tabakta Bırakmak Yok",
                  "Eat and drink everything of the Turkish kitchen", "Türk mutfağındaki her şeyi yiyip için", eaten(TURKISH)),
    }


# ---------------------------------------------------------------- lines below the name of an item

LINES = {
    "parent": ("With a %s close by, insects may bring a %s", "Yakınında %s varsa böcekler %s getirebilir"),
    "hybrid": ("Insects bring it where a %s and a %s stand close together", "%s ile %s yan yanaysa böcekler getirir"),
    "wild": ("Grows wild: %s", "Yabani yetişir: %s"),
    "insect": ("Let it fly again, put it into a jar or feed it to a plant", "Yeniden uçurun, kavanoza koyun ya da bir bitkiye yedirin"),
    "raw": ("Bake it in a stone oven or a furnace", "Taş fırında ya da ocakta pişirin"),
    "sow.field": ("Grows on soil, twice as fast on wet farmland", "Toprağa ekilir, sulu tarlada iki kat hızlı büyür"),
    "sow.desert": ("Grows on sand and on soil", "Kuma ve toprağa ekilir"),
    "sow.water": ("Grows in still water one block deep", "Bir blok derinliğinde durgun suya ekilir"),
    "effect.botanical_vitality": ("Heals half a heart every four seconds", "Dört saniyede bir yarım kalp iyileştirir"),
    "effect.soothing_calm": ("Clears nausea and darkness, keeps phantoms away", "Bulantıyı ve karanlığı siler, kâbusları uzak tutar"),
    "effect.green_thumb": ("Plants around you grow, ripe crops may give more", "Çevrenizdeki bitkiler büyür, olgun ekin fazladan verebilir"),
    "effect.warming_comfort": ("You do not freeze in powder snow", "Tozlaşmış karda donmazsınız"),
    "effect.cooling_comfort": ("You stop burning twice as fast", "Üzerinizdeki ateş iki kat hızlı söner"),
}
HABITATS = {
    "meadow": ("meadows", "çayır"), "forest": ("forests", "orman"), "taiga": ("taigas", "tayga"), "dark_forest": ("dark forests", "kara orman"),
    "alpine": ("mountains and snow", "dağ ve karlı yerler"), "desert": ("deserts and badlands", "çöl ve kırgıbayır"), "savanna": ("savannas", "savan"),
    "wetland": ("swamps and rivers", "bataklık ve nehir"), "swamp": ("swamps", "bataklık"), "beach": ("beaches", "sahil"), "jungle": ("jungles", "yağmur ormanı"),
    "canopy": ("under forest leaves", "orman yapraklarının altı"), "lush_caves": ("lush caves", "yemyeşil mağaralar"),
    "deep_dark": ("deep dark", "karanlık derinlikler"), "nether_forest": ("crimson and warped forests", "kızıl ve çarpık orman"),
    "end": ("outer islands of the End", "End'in dış adaları"),
}
SOIL = ("Podzol, mud or moss below turns it blue, clay or calcite pink", "Altındaki podzol, çamur ya da yosun maviye, kil ya da kireç taşı pembeye çevirir")
HANGS = ("Hangs from leaves and ceilings", "Yapraklardan ve tavandan sarkar")
FLOATS = ("Floats on still water", "Durgun suda yüzer")
COOKED = ("Cook with it or plant it, nobody eats it raw", "Yemeğe katın ya da ekin, çiğ yenmez")
# The same paths as TOLD in core/Guide.java
ITEMS = {
    "blue_hydrangea": SOIL, "pink_hydrangea": SOIL, "white_hydrangea": SOIL,
    "purple_wisteria": HANGS, "white_wisteria": HANGS, "pink_wisteria": HANGS, "amber_lantern": HANGS,
    "golden_lotus": FLOATS, "pink_water_lily": FLOATS, "gilded_lotus": FLOATS,
    "cattail": ("Stands on wet ground and in one block of water", "Islak toprakta ve bir blok suda durur"),
    "four_leaf_clover": ("Broken by hand it sometimes hides gold", "Elle kırınca bazen altın çıkar"),
    "prickly_pear": ("Take the ripe fruit with shears, the plant has thorns", "Olgun meyvesini makasla alın, bitki dikenlidir"),
    "moonbloom": ("Opens at night and glows", "Gece açılır ve ışık verir"),
    "venus_flytrap": ("Give it insects, spider eyes or rotten flesh. It leaves nutrient dew", "Böcek, örümcek gözü ya da çürük et verin. Besleyici çiy bırakır"),
    "pitcher_plant": ("Rain and insects fill it. Take the nectar with a glass bottle", "Yağmur ve böceklerle dolar. Nektarı cam şişeyle alın"),
    "sundew": ("Holds small animals fast and gives sticky resin", "Küçük hayvanları tutar, yapışkan reçine verir"),
    "giant_snap_bloom": ("Gives a rare gift after three meals of meat or insects", "Üç öğün et ya da böcekten sonra nadir bir hediye verir"),
    "touch_me_not": ("Folds its leaves when it is touched", "Dokununca yapraklarını kapatır"),
    "pollen_puff": ("Bursts when it is touched and makes plants around it grow", "Dokununca patlar, çevresindeki bitkileri büyütür"),
    "dew_bell": ("Collects dew and rain, waters fields and fills glass bottles", "Çiy ve yağmur toplar, tarlayı sular, cam şişe doldurur"),
    "earthworm": ("Throw it onto soil: plants grow much faster there for a while", "Toprağa atın: orada bitkiler bir süre çok daha hızlı büyür"),
    "garden_truffle": ("Comes up when you harvest from farmland with worms", "Solucanlı tarlada hasat ederken çıkar"),
    "sticky_dew_resin": ("Holds sticky pistons and leads together", "Yapışkan pistonu ve kayışı tutturur"),
    "nutrient_dew": ("Works like bone meal", "Kemik tozu gibi iş görür"),
    "pitcher_nectar": ("Sweet as honey, for sugar and dough", "Bal gibi tatlıdır, şekere ve hamura girer"),
    "fresh_dew": ("For elixirs and cold drinks", "İksirlere ve soğuk içeceklere girer"),
    "bug_net": ("Swing it at flies, butterflies and moths", "Sinek, kelebek ve güvelere savurun"),
    "insect_jar": ("Holds one insect and glows", "Bir böcek alır ve ışık verir"),
    "sofra": ("Click with food to serve it, hold an empty hand on it to eat", "Yemekle tıklayınca tabak konur, boş elle basılı tutunca yenir"),
    "stone_oven": ("Burns logs, planks and coal, bakes four things at once", "Odun, tahta ve kömürle yanar, dört şeyi birden pişirir"),
    "samovar": ("Bucket of water, coal, tea leaves, then empty tea glasses", "Su kovası, kömür, çay yaprağı, sonra boş çay bardağı"),
    "cezve": ("Water, roasted coffee and something hot below it", "Su, kavrulmuş kahve ve altında sıcak bir şey"),
    "tea_glass": ("Is filled at a samovar", "Semaverden doldurulur"),
    "tea_cup": ("For flower teas and Turkish coffee", "Çiçek çayları ve Türk kahvesi için"),
    "coffee_beans": ("Plant them or roast them in a furnace", "Ekin ya da ocakta kavurun"),
    "roasted_coffee": ("Goes into a cezve", "Cezveye konur"),
    "tea_leaves": ("Plant them or put them into a samovar", "Ekin ya da semavere koyun"),
    "lentils": COOKED, "chickpeas": COOKED, "sesame": COOKED, "vanilla_pod": COOKED,
}

# ---------------------------------------------------------------- the next step, shown while somebody looks at a block

STEPS = {
    "samovar.water": ("Pour in a bucket of water", "Su kovası boşaltın"),
    "samovar.coal": ("Put in coal or charcoal", "Kömür ya da odun kömürü atın"),
    "samovar.leaves": ("Add tea leaves", "Çay yaprağı ekleyin"),
    "samovar.wait": ("The tea is drawing", "Çay demleniyor"),
    "samovar.pour": ("Fill a tea glass (%s left)", "Çay bardağı doldurun (%s bardak var)"),
    "cezve.water": ("Pour in water, a bottle is enough", "Su koyun, bir şişe yeter"),
    "cezve.coffee": ("Add roasted coffee", "Kavrulmuş kahve ekleyin"),
    "cezve.cold": ("Needs heat below: a burning furnace, magma block or hot sand", "Altı sıcak olmalı: yanan ocak, magma bloğu ya da kızgın kum"),
    "cezve.wait": ("Wait for the foam", "Köpürmesini bekleyin"),
    "cezve.pour": ("Pour it into a tea cup (%s left)", "Çay fincanına dökün (%s fincan var)"),
    "oven.light": ("Light it with logs, planks or coal", "Odun, tahta ya da kömürle yakın"),
    "oven.fill": ("Put in raw simit, lahmacun, baklava, künefe or a potato", "Çiğ simit, lahmacun, baklava, künefe ya da patates koyun"),
    "oven.wait": ("Baking", "Pişiyor"),
    "oven.take": ("Done, take it with an empty hand", "Pişti, boş elle alın"),
    "sofra.serve": ("Click with food to serve it", "Yemekle tıklayıp tabak koyun"),
    "sofra.eat": ("Hold an empty hand on it to eat, sneak and click to take it back", "Boş elle basılı tutup yiyin, eğilip tıklayınca tabak geri gelir"),
    "flytrap.take": ("Nutrient dew is ready, click to take it", "Besleyici çiy hazır, tıklayıp alın"),
    "sundew.take": ("The resin is ready, click to take it", "Reçine hazır, tıklayıp alın"),
    "pitcher.take": ("Full, use a glass bottle", "Dolu, cam şişe doldurun"),
    "snapbloom.feed": ("Give it meat or insects (%s more)", "Et ya da böcek verin (%s öğün kaldı)"),
    "snapbloom.take": ("A gift is waiting, click to take it", "Hediyesi hazır, tıklayıp alın"),
    "dewbell.take": ("Holds water, use a glass bottle", "Suyu var, cam şişe doldurun"),
    "pricklypear.take": ("Ripe, take the fruit with shears", "Meyvesi olgun, makasla alın"),
}

# ---------------------------------------------------------------- the settings, by group and name as in core/ChlorisConfig.java

DENSITY = ("How many grow in new land. 1 is normal, 0 is none", "Yeni keşfedilen yerlerde ne kadar yetişeceği. 1 olağan, 0 hiç")
ANIMATED = ("Whether it is eaten with the own animations", "Bu yiyeceklerin kendi canlandırmasıyla yenip yenmeyeceği")
SECONDS = ("Seconds until a trap opens again, somewhere between shortest and longest", "Kapanın yeniden açılmasına kadar geçen saniye, en kısa ile en uzun arasında")
SETTINGS = {
    "eating": ("Eating", "Yeme", {
        "enabled": ("Eating animations", "Yeme canlandırması", "Own movements, bites and sounds while you eat and drink", "Yerken ve içerken kendi hareketi, ısırığı ve sesi"),
        "intensity": ("Strength of the movement", "Hareketin şiddeti", "At 0 the arm stays still", "0 olunca kol hareketsiz kalır"),
        "turkishTable": ("Plate, fork and spoon", "Tabak, çatal ve kaşık", "Food lies on a plate or in a bowl in front of you while you eat",
                         "Yerken yiyecek önünüzde tabakta ya da kâsede durur"),
        "carriedDish": ("Dish in the hand", "Elde tabak", "Shows the same dish before the first bite as well", "Yemeye başlamadan önce de aynı tabağı gösterir"),
        "thirdPerson": ("Eating seen from outside", "Dışarıdan yeme hareketi", "The arm of other players, and your own in the outside view",
                        "Öteki oyuncuların kolu ve dışarıdan bakınca sizinki"),
        "outsideDish": ("Dish seen from outside", "Dışarıdan tabak", "Other players hold real plates, forks and glasses too. Needs the two table options above",
                        "Öteki oyuncular da gerçek tabak, çatal ve bardak tutar. Yukarıdaki iki tabak ayarı da açık olmalı"),
        "cameraNudge": ("View moves along", "Bakışın oynaması", "How far the view follows a bite. Stays still while view bobbing is off",
                        "Isırırken görüşün ne kadar oynadığı. Görüş sallanması kapalıyken durur"),
        "chlorisFood": ("Food of Chloris", "Chloris yiyecekleri", *ANIMATED),
        "vanillaFood": ("Food of Minecraft", "Minecraft yiyecekleri", *ANIMATED),
        "moddedFood": ("Food of other mods", "Başka modların yiyecekleri", *ANIMATED),
        "crunchySolid": ("Crunchy food", "Kıtır yiyecekler", "Bread, apples, cookies and roasts", "Ekmek, elma, kurabiye ve kızartma"),
        "softPastry": ("Soft pastry", "Yumuşak hamur işi", "Cakes, pies and puddings", "Kek, turta ve muhallebi"),
        "juicyFruit": ("Juicy fruit", "Sulu meyveler", "Berries, melons and figs", "Çilek, karpuz ve incir"),
        "hotDrinkTea": ("Drinks", "İçecekler", "Tea, coffee, milk and honey", "Çay, kahve, süt ve bal"),
        "soupBowl": ("Soups and stews", "Çorba ve yahni", "Whatever is eaten from a bowl", "Kâseden yenen her şey"),
    }),
    "ambience": ("Particles and sound", "Parçacık ve ses", {
        "particleDensity": ("Particles", "Parçacıklar", "Pollen, steam, crumbs and juice", "Polen, buhar, kırıntı ve meyve suyu"),
        "soundVolume": ("Eating sounds", "Yeme sesleri", "How loud bites and sips are", "Isırık ve yudum sesinin yüksekliği"),
    }),
    "guide": ("Hints", "İpuçları", {
        "itemLines": ("Lines below item names", "Eşya açıklamaları", "Where a plant grows, what a dish does and what a thing is for",
                      "Bitkinin yerini, yemeğin etkisini ve eşyanın ne işe yaradığını yazar"),
        "nextStep": ("Next step above the hotbar", "Sıradaki adım", "What to do next at a samovar, cezve, oven, table or carnivorous plant when you look at it",
                     "Semavere, cezveye, fırına, sofraya ya da etobur bitkiye bakınca ne yapılacağını yazar"),
    }),
    "updates": ("Updates", "Güncelleme", {
        "enableUpdateChecker": ("Tell about new versions", "Yeni sürümü haber ver", "Asks Modrinth and GitHub once when the game starts",
                                "Oyun açılırken bir kez Modrinth'e ve GitHub'a sorar"),
    }),
    "worldgen": ("Wild plants", "Yabani bitkiler", {
        "meadow": ("Meadow flowers", "Çayır çiçekleri", *DENSITY), "forest": ("Forest flowers", "Orman çiçekleri", *DENSITY),
        "alpine": ("Mountain flowers", "Dağ çiçekleri", *DENSITY), "arid": ("Desert flowers", "Çöl çiçekleri", *DENSITY),
        "aquatic": ("Water plants", "Su bitkileri", *DENSITY), "hanging": ("Hanging plants", "Sarkan bitkiler", *DENSITY),
        "exotic": ("Rare flowers", "Nadir çiçekler", *DENSITY), "carnivorous": ("Carnivorous plants", "Etobur bitkiler", *DENSITY),
        "crops": ("Wild crops", "Yabani ekinler", *DENSITY),
    }),
    "worms": ("Earthworms", "Solucanlar", {
        "enabled": ("Earthworms", "Solucanlar", "Worms can be found and make soil fertile", "Solucan bulunur ve toprağı verimli yapar"),
        "growthMultiplier": ("Growth on worm soil", "Solucanlı toprakta büyüme", "How many times faster plants grow there", "Bitkilerin orada kaç kat hızlı büyüdüğü"),
        "minutesPerWorm": ("Minutes per worm", "Solucan başına dakika", "How long one worm keeps the soil fertile", "Bir solucanın toprağı ne kadar verimli tuttuğu"),
        "maxMinutes": ("Most minutes", "En çok dakika", "However many worms there are, the soil does not stay fertile for longer", "Kaç solucan atılırsa atılsın toprak bundan uzun verimli kalmaz"),
        "bonusYieldChance": ("Bigger harvest", "Bol hasat", "Chance of one more piece from a ripe crop on worm soil", "Solucanlı topraktaki olgun ekinden bir ürün daha çıkma olasılığı"),
        "truffleChance": ("Garden truffle", "Bahçe trüfü", "Chance of a truffle for each harvest on farmland with worms", "Solucanlı tarlada her hasatta trüf çıkma olasılığı"),
        "tillingChance": ("Worm in the soil", "Topraktan solucan", "Chance of a worm when soil is tilled or dug, twice as high in the rain",
                          "Toprak çapalanınca ya da kazılınca solucan çıkma olasılığı, yağmurda iki katı"),
        "surfaceInRain": ("Worms come up in the rain", "Yağmurda yüzeye çıkma", "They crawl on the ground and can be picked up", "Yerde gezerler ve elle toplanırlar"),
    }),
    "carnivorous": ("Carnivorous plants", "Etobur bitkiler", {
        "digestSecondsFrom": ("Shortest digestion", "En kısa sindirim", *SECONDS),
        "digestSecondsTo": ("Longest digestion", "En uzun sindirim", *SECONDS),
        "restSeconds": ("Rest between two catches", "İki av arası", "Seconds an open trap waits before it snaps again", "Açılan kapanın yeniden kapanmadan önce beklediği saniye"),
        "nibblePlayers": ("Snaps at players", "Oyuncuya kapanır", "The flytrap pushes whoever steps into it, without any harm", "Sinek kapanı içine basanı iter, can götürmez"),
        "nibbleKnockback": ("Push of the snap", "Kapanın itmesi", "How far a player is pushed away", "Oyuncunun ne kadar itildiği"),
    }),
    "breeding": ("Flowers and insects", "Çiçekler ve böcekler", {
        "hybridChance": ("New kinds", "Yeni türler", "Chance that a visit between two matching flowers brings a hybrid", "Uyuşan iki çiçek arasındaki ziyaretten melez çıkma olasılığı"),
        "spreadChance": ("Flowers spread", "Çiçeklerin yayılması", "Chance that a visited flower sows another one", "Ziyaret edilen çiçeğin bir yenisini ekme olasılığı"),
    }),
    "insects": ("Insects", "Böcekler", {
        "enabled": ("Insects", "Böcekler", "Flies, butterflies and moths live around players", "Oyuncuların çevresinde sinek, kelebek ve güve yaşar"),
        "maxPerPlayer": ("Most per player", "Oyuncu başına en çok", "No more than this many live around one player", "Bir oyuncunun çevresinde bundan çoğu yaşamaz"),
    }),
    "table": ("Table", "Sofra", {
        "sharedBlessing": ("Blessing of the Table", "Sofra Bereketi", "Those who eat together get hungry more slowly", "Birlikte yiyenler daha geç acıkır"),
    }),
}
SCREEN = {
    "title": ("Chloris Settings", "Chloris Ayarları"),
    "button": ("Chloris...", "Chloris..."),
    "own": ("Only for you", "Yalnızca sizin için"),
    "world": ("For the world", "Dünya için"),
    "world.note": ("These count in your own worlds. On a server its own file decides", "Bunlar kendi dünyalarınızda geçerlidir. Sunucuda onun kendi dosyası karar verir"),
    "usual": ("Usual values", "Olağan değerler"),
}


# ---------------------------------------------------------------- what the generator takes

def names(plants, insects, crops):
    """Key and both texts of everything above."""
    for entry, (_, _, _, title, baslik, words, sozler, _) in tree(plants, insects, crops).items():
        yield f"advancements.chloris.{entry}.title", (title, baslik)
        yield f"advancements.chloris.{entry}.description", (words, sozler)
    for table, place in ((LINES, "guide.chloris"), (HABITATS, "guide.chloris.habitat"), (ITEMS, "guide.chloris.item"), (STEPS, "guide.chloris.step"),
                         (SCREEN, "options.chloris.screen")):
        for key, both in table.items():
            yield f"{place}.{key}", both
    for group, (english, turkish, entries) in SETTINGS.items():
        yield f"options.chloris.{group}", (english, turkish)
        for key, (name, ad, tip, ipucu) in entries.items():
            yield f"options.chloris.{group}.{key}", (name, ad)
            yield f"options.chloris.{group}.{key}.tip", (tip, ipucu)


def data(plants, insects, crops):
    """The advancements, path below data and JSON."""
    for entry, (parent, icon, frame, _, _, _, _, criteria) in tree(plants, insects, crops).items():
        display = {"icon": {"id": icon}, "title": {"translate": f"advancements.chloris.{entry}.title"},
                   "description": {"translate": f"advancements.chloris.{entry}.description"}, "frame": frame}
        if parent is None:
            display.update(background="minecraft:block/moss_block", show_toast=False, announce_to_chat=False)
        result = {} if parent is None else {"parent": f"chloris:garden/{parent}"}
        result.update(display=display, criteria=criteria)
        if "done" in criteria and len(criteria) > 1:
            # Seen or carried, one of both is enough
            result["requirements"] = [list(criteria)]
        if frame == "challenge":
            result["rewards"] = {"experience": 100}
        yield f"{FOLDER}/{entry}.json", result
