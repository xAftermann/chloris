# Changelog

Chloris, woldan wno91x xafterman xaeonn. Copyright 2026. All rights reserved.

Bir sürümün bölümü olduğu gibi GitHub, Modrinth ve CurseForge sürüm notu olur. Önce İngilizce, altında Türkçe yazılır.

## 0.4.1

- Fixed: on Fabric and Quilt a saved world could stop with `Index -1 out of bounds` as soon as new land was made after opening it again. New worlds were safe until they were opened a second time, and nothing in the world was damaged
- Wild plants grow in flat worlds that are opened again too

**Türkçe**

- Düzeltildi: Fabric ve Quilt'te kayıtlı bir dünya yeniden açılıp yeni araziye gidilince oyun `Index -1 out of bounds` hatasıyla duruyordu. Yeni dünya ikinci açılışa kadar sorunsuzdu, dünyaların içindeki hiçbir şey bozulmadı
- Yeniden açılan düz dünyalarda da yabani bitkiler yetişiyor

## 0.4.0

- The whole table is drawn anew. Plates and bowls carry real Iznik patterns with tulips and carnations, on white or on cobalt glaze
- The slim waisted tea glass is really round and you can see through it, with a gold line around its brim. With a shader pack only its lines and lights are drawn
- Every dish has its own shape: künefe with cheese that pulls strings, baklava in layers, menemen in a copper pan, manti in yogurt, stuffed peppers, a rolled lahmacun, a twisted simit with sesame, soups, tarts, pancakes and more
- Food of the game and of other mods is smooth instead of made of blocks, a bitten apple is white inside and leaves the marks of teeth
- Bread lies beside the plate, two cubes of sugar beside the tea and a piece of lokum beside the coffee
- Sofra, samovar and cezve are round: an engraved tray on an inlaid stand, a samovar with tap, handles and a porcelain teapot
- Plates no longer hang over the edge of the sofra
- Menemen is eaten from the pan with bread, manti with a spoon
- Other players are seen with real plates, forks and glasses too: they carry the dish on their hand and hold it before the chest while they eat. So do you in the outside view
- An advancement tab with 36 entries leads through flowers, hybrids, insects, the garden and the kitchen
- Items tell what they are for: which two flowers give a hybrid, where a plant grows wild, what the earthworm does, what a meal gives
- Look at samovar, cezve, stone oven, sofra or Giant Snap Bloom and the next step stands above the hotbar
- A settings screen in the options of the game, and behind the config button of the mod list on Forge and NeoForge. Every setting can be changed there
- Fixed: `table.sharedBlessing` was missing in `chloris_common.json`, and `ambience.particleDensity` had no effect on pollen and on the steam of the table

**Türkçe**

- Bütün sofra yeniden çizildi. Tabak ve kâselerde beyaz ya da kobalt üstüne lale ve karanfilli gerçek çini desenleri var
- İnce belli bardak gerçekten yuvarlak ve içi görünüyor, ağzında altın çizgi var. Shader açıkken yalnızca çizgileri ve parıltısı çizilir
- Her yemeğin kendi şekli var: peyniri uzayan künefe, kat kat baklava, bakır sahanda menemen, yoğurtlu mantı, biber dolması, dürüm lahmacun, burgulu susamlı simit, çorbalar, turtalar, pankek ve diğerleri
- Oyunun ve başka modların yemekleri de küp küp değil, pürüzsüz. Isırılan elmanın içi beyaz, diş izi kalır
- Tabağın yanında ekmek, çayın yanında iki küp şeker, kahvenin yanında lokum durur
- Sofra, semaver ve cezve yuvarlak: oymalı sini ve sedef kakmalı ayak, musluklu, kulplu, üstünde porselen demlikli semaver
- Tabaklar artık sofradan taşmıyor
- Menemen sahandan ekmekle, mantı kaşıkla yenir
- Öteki oyuncular da gerçek tabak, çatal ve bardakla görünüyor: tabağı elinde taşıyor, yerken göğsünün önünde tutuyor. Dışarıdan bakınca sen de öyle
- 36 gelişimlik yeni sekme çiçekler, melezler, böcekler, bahçe ve mutfak boyunca yol gösteriyor
- Eşyalar ne işe yaradığını söylüyor: hangi iki çiçek melez verir, bitki doğada nerede yetişir, solucan ne yapar, yemek ne kazandırır
- Semavere, cezveye, taş fırına, sofraya ya da Dev Kapan Çiçeği'ne bakınca sıradaki adım eşya çubuğunun üstünde yazıyor
- Oyunun seçeneklerinde ayar ekranı var, Forge ve NeoForge'da mod listesindeki ayar düğmesi de onu açar. Bütün ayarlar orada
- Düzeltildi: `table.sharedBlessing` ayarı `chloris_common.json` içinde yoktu, `ambience.particleDensity` polene ve sofranın buharına etki etmiyordu

## 0.3.1

- Food is a solid dish in the hand too, not only while you eat: the bowl, plate, tea glass or bread you hold is the one that comes to the middle
- The fork or the spoon already leans in the food, and a meal you stop goes back to the hand instead of vanishing
- `eating.carriedDish` in `chloris_client.json` brings the flat picture back

**Türkçe**

- Yemek yalnızca yerken değil, elde tutarken de 3 boyutlu: elindeki kâse, tabak, çay bardağı ya da ekmek yemeye başlayınca öne gelenin aynısı
- Çatal ya da kaşık baştan yemeğin içinde durur, yarıda bıraktığın yemek kaybolmaz, ele geri döner
- `chloris_client.json` içindeki `eating.carriedDish` düz resmi geri getirir

## 0.3.0

- The sofra, a low table with a copper tray: put up to four plates on it, food of the game and of other mods too, and eat from it with an empty hand
- Who eats at the same table within a minute gets the blessing of the table: three minutes with less hunger. A villager next to it counts as a guest
- Stone oven for four pieces at once, copper samovar with six glasses of tea, copper cezve for two cups of coffee on magma, a burning furnace or hot sand
- 12 Turkish dishes and drinks: lentil soup, menemen, manti, bulgur pilaf, stuffed peppers, lahmacun, simit, baklava, künefe, tea, Turkish coffee and ayran
- 9 new crops: lentils, chickpeas, red pepper, onion, mint, sesame, tea, coffee and pistachio. They also grow wild
- Soups and stews look calmer in the bowl, and the bites on the fork have no dark edges any more
- `table.sharedBlessing` in `chloris_common.json` turns the blessing off

**Türkçe**

- Sofra: bakır sinili alçak masa. Üstüne dört tabağa kadar yemek koy, oyunun ve başka modların yemekleri de olur, boş elle ye
- Aynı sofrada bir dakika içinde birlikte yiyenler Sofra Bereketi alır: üç dakika daha az acıkırsın. Yandaki köylü de misafir sayılır
- Aynı anda dört parça pişiren taş fırın, altı bardak çay veren semaver, magma, yanan ocak ya da kızgın kumda iki fincan kahve yapan bakır cezve
- 12 Türk yemeği ve içeceği: mercimek çorbası, menemen, mantı, nohutlu bulgur pilavı, biber dolması, lahmacun, simit, baklava, künefe, demli çay, Türk kahvesi ve ayran
- 9 yeni ekin: mercimek, nohut, kırmızı biber, soğan, nane, susam, çay, kahve ve antep fıstığı. Doğada da yetişirler
- Çorba ve sulu yemekler kâsede daha sade görünür, çataldaki lokmada koyu kenar kalmadı
- `chloris_common.json` içindeki `table.sharedBlessing` bereketi kapatır

## 0.2.0

- Eating is set like a Turkish table: a big solid dish stands in front of you, both arms are there, and it gets smaller with every bite
- Meat, fish, pies and cakes come on a tile patterned plate with a fork and a piece of bread, soups and stews in a deep bowl with a spoon. Bread, fruit and cookies are eaten by hand
- Hot tea comes in the slim waisted glass on its saucer
- Works with the food of the game and of other mods, the shapes and colors come from the picture of each food
- `eating.turkishTable` in `chloris_client.json` turns it off

**Türkçe**

- Yeme artık Türk sofrası gibi: önünde büyük, 3 boyutlu bir tabak durur, iki kolun da görünür ve yemek her lokmada eksilir
- Et, balık, börek ve pasta çini desenli tabakta, çatal ve bir parça ekmekle gelir, çorba ve güveç derin kâsede kaşıkla. Ekmek, meyve ve kurabiye elle yenir
- Sıcak çay, tabağıyla ince belli bardakta gelir
- Oyunun ve başka modların yiyecekleriyle de çalışır, biçim ve renk her yiyeceğin kendi resminden çıkar
- `chloris_client.json` içindeki `eating.turkishTable` bunu kapatır

## 0.1.1

- Fabric and Quilt no longer need Fabric API. It can stay installed, for example for other mods
- Without Fabric API the Chloris tab sits at the left side of the creative inventory

**Türkçe**

- Fabric ve Quilt artık Fabric API istemez. Başka modlar için kurulu kalabilir
- Fabric API yokken Chloris sekmesi yaratıcı envanterin solunda durur

## 0.1.0

First release for Fabric, Quilt, NeoForge and Forge, Minecraft 1.20 to 1.21.11.

- 56 plants that grow wild in their own biomes, four of them only by cross-breeding
- Carnivorous plants: Venus flytrap, hanging pitcher plant, sundew and the giant snap bloom catch insects and give something back
- Flies, nine butterflies, three moths, a bug net and a glass jar that glows
- Earthworms: find them, put them into the soil, and crops grow faster and give more
- 9 crops, 31 dishes and drinks, 5 gentle effects, two drinks from the brewing stand
- Eating and drinking with bites, crumbs, steam and sounds of their own, also on servers without Chloris
- Two settings files, `chloris_common.json` and `chloris_client.json`

**Türkçe**

Fabric, Quilt, NeoForge ve Forge için ilk sürüm, Minecraft 1.20 - 1.21.11.

- Kendi biyomlarında yetişen 56 bitki, dördü yalnızca melezleme ile çıkar
- Etobur bitkiler: sinek kapan, asılı ibrik otu, güneş gülü ve dev kapan çiçeği böcek yakalar, karşılığında bir şey verir
- Sinekler, dokuz kelebek, üç güve, böcek ağı ve ışık veren cam kavanoz
- Solucanlar: bul, toprağa bırak, ekinler hızlı büyür ve fazla ürün verir
- 9 ekin, 31 yiyecek ve içecek, 5 hafif etki, demleme standından iki içecek
- Isırıklı, kırıntılı, buharlı ve sesli yeme ve içme, Chloris olmayan sunucularda da çalışır
- İki ayar dosyası, `chloris_common.json` ve `chloris_client.json`
