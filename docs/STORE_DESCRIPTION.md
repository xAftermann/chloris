# Mağaza metni

Chloris, woldan wno91x xafterman xaeonn. Copyright 2026. All rights reserved.

Modrinth, CurseForge ve GitHub sayfasının tek kaynağı budur. Önce burası değişir, sonra kopyalanır. Sürüm notları `CHANGELOG.md` dosyasından kendiliğinden gelir.

| Alan | Değer |
|---|---|
| Ad | Chloris |
| Adres (slug) | `chloris`, başka bir adres seçilirse `ChlorisUpdateChecker` içindeki adres de değişir |
| Özet (İngilizce) | Living flowers, carnivorous plants, earthworm farming, garden cooking and real eating animations. |
| Özet (Türkçe) | Canlı çiçekler, etobur bitkiler, solucanlı tarım, bahçe mutfağı ve gerçekçi yeme animasyonları. |
| Lisans | All Rights Reserved |
| Ortam | istemci ve sunucu |
| Yükleyiciler | Fabric, Quilt, NeoForge, Forge |
| Bağımlılık | yok, Fabric API de gerekmez |
| Kategoriler | bitki ve doğa, yiyecek, tarım, dekorasyon |
| Kaynak ve hata bildirimi | https://github.com/xAftermann/chloris |
| Discord | https://discord.gg/6dAdB9UCun |

## Sayfayı açmadan önce

- Modrinth, yapay zekâ ile yapılan içeriğin bildirilmesini ister. Kod, çizim ve metin için bildirim açılır, proje "unlisted" kalır. NeptuneAudio sayfası da böyledir
- Modrinth, yapay zekâ ile çizilmiş simge ve sayfa resmi kabul etmez. Simge ve galeri oyun içinden alınmış ekran görüntüsü olmalıdır, `icon.png` oraya yüklenmez
- Simge 256 KiB, CurseForge galeri resmi 2 MB altında olmalıdır
- Fiyat, indirme sayısı veya övgü uydurulmaz, buradaki her sayı koddan gelir

## İngilizce metin

**Chloris** makes gardens alive. Plants react to touch, rain and night, insects carry pollen from flower to flower, worms make the soil rich, and what you harvest ends up on the table.

### Plants

- 56 plants in the biomes they belong to, from alpine meadows to the End, 46 of them fit into a pot
- The Venus flytrap snaps shut, digests for about a minute and leaves nutrient dew. The pitcher plant fills with rain, the sundew holds small creatures, the giant snap bloom opens after three meals
- Touch-me-nots fold, pollen puffs burst, dew bells ring and water the field, moonblooms open at night
- Four hybrids that only butterflies, moths and bees can make

### Insects and worms

- Flies, nine butterflies and three moths. Catch them with the net, keep them in a glass jar that glows
- Dig up earthworms and give them to the soil: crops, also those of other mods, grow about 2.5 times as fast, farmland stays wet for longer and ripe crops give a little more

### Kitchen

- 18 crops, among them strawberries, dragon fruit, tea, coffee and lotus roots that grow in still water
- 43 dishes and drinks with gentle effects, twelve of them from the Turkish kitchen, from lentil soup and manti to baklava and ayran
- The sofra, a low table for four plates. Food of other mods fits on it too, and eating together makes you less hungry for three minutes
- A stone oven for four pieces at once, a samovar with six glasses of tea and a copper cezve for coffee on hot sand
- Teas give the cup back, two drinks come from the brewing stand
- Eating with real bites, sips and spoons, with crumbs, steam and sounds, for the food of the game and of other mods too. This part also works on servers without Chloris
- Other players are seen with real plates, forks and glasses as well

### Finding your way

- An advancement tab with 36 entries, from the first wild flower to a full table
- Items tell what they are for, and the kitchen tells the next step when you look at it. Both can be turned off

### Install

1. Pick the file for your loader and Minecraft version, the file name says both
2. Put it into the `mods` folder of the game, and of the server when you play on one
3. No other mod is needed. Fabric API may be there, but does not have to be

| Loader | Minecraft |
|---|---|
| Fabric, Quilt, Forge | 1.20, 1.20.1, 1.20.3, 1.20.4, 1.21, 1.21.1, 1.21.4 to 1.21.11 |
| NeoForge | 1.20.3, 1.20.4, 1.21, 1.21.1, 1.21.4 to 1.21.11 |

Played on Fabric 1.21.11, NeoForge 1.21.11 and Forge 1.20.1. The other files are built, checked against the game and started on a server.

### Settings

All of it can be changed in the game: options, then the Chloris button. On Forge and NeoForge the config button of the mod list opens the same screen.

`config/chloris_common.json` holds how often plants grow, how strong worms are, how long traps digest, how likely hybrids are and whether eating together has an effect. `config/chloris_client.json` holds the eating animations, particles and the update notice.

### Network

Once per start the game asks Modrinth, or GitHub when Modrinth does not answer, whether a newer version is out, and tells only you in the chat. It sends nothing about you and downloads nothing. `enableUpdateChecker` in `chloris_client.json` turns this off, then no request is made. A dedicated server never asks.

It goes well with [Neptune Shader](https://github.com/xAftermann/neptune-shader) and [NeptuneAudio](https://github.com/xAftermann/neptune-audio) and needs neither. Questions, bugs and ideas: https://discord.gg/6dAdB9UCun

## Türkçe metin

**Chloris** bahçeleri canlandırır. Bitkiler dokunuşa, yağmura ve geceye tepki verir, böcekler çiçekten çiçeğe polen taşır, solucanlar toprağı zenginleştirir, topladığın ürün sofraya gelir.

### Bitkiler

- Dağ çayırından End'e kadar kendi biyomunda yetişen 56 bitki, 46'sı saksıya girer
- Sinek kapan kapanır, yaklaşık bir dakika sindirir ve besleyici çiy bırakır. İbrik otu yağmurla dolar, güneş gülü küçük canlıları tutar, dev kapan çiçeği üç öğünden sonra açar
- Küstüm otu kapanır, polen topu patlar, çiy çanı çalar ve tarlayı sular, ay çiçeği gece açar
- Yalnızca kelebek, güve ve arıların yapabildiği dört melez

### Böcekler ve solucanlar

- Sinekler, dokuz kelebek ve üç güve. Ağla yakala, ışık veren cam kavanozda sakla
- Solucanları çıkar, toprağa ver: başka modlarınki de içinde olmak üzere ekinler yaklaşık 2,5 kat hızlı büyür, tarla daha uzun ıslak kalır, olgun ekin biraz fazla verir

### Mutfak

- Çilek, ejder meyvesi, çay, kahve ve durgun suda yetişen lotus kökü de içinde 18 ekin
- Hafif etkili 43 yiyecek ve içecek, on ikisi Türk mutfağından: mercimek çorbası ve mantıdan baklava ve ayrana
- Sofra: dört tabaklık alçak masa. Başka modların yemekleri de konur, birlikte yemek üç dakika daha az acıktırır
- Aynı anda dört parça pişiren taş fırın, altı bardak çay veren semaver ve kızgın kumda kahve yapan bakır cezve
- Çay fincanı geri verir, iki içecek demleme standından çıkar
- Gerçek ısırık, yudum ve kaşıkla yeme, kırıntı, buhar ve sesle birlikte. Oyunun ve başka modların yiyeceklerinde de, Chloris olmayan sunucularda da çalışır
- Öteki oyuncular da gerçek tabak, çatal ve bardakla görünür

### Yol gösterme

- İlk yabani çiçekten dolu sofraya 36 gelişimlik sekme
- Eşyalar ne işe yaradığını söyler, mutfağa bakınca sıradaki adım yazar. İkisi de kapatılabilir
- Bütün ayarlar oyunun içinde: seçenekler, sonra Chloris düğmesi

### Kurulum

1. Yükleyicine ve Minecraft sürümüne uyan dosyayı seç, ikisi de dosya adında yazar
2. Oyunun `mods` klasörüne koy, sunucuda oynuyorsan sunucununkine de
3. Başka mod gerekmez. Fabric API kurulu olabilir ama şart değil

### Ağ

Oyun her açılışta bir kez Modrinth'e, o yanıt vermezse GitHub'a yeni sürüm olup olmadığını sorar ve yalnızca sana sohbette söyler. Senin hakkında bir şey yollamaz, bir şey indirmez. `chloris_client.json` içindeki `enableUpdateChecker` bunu kapatır, o zaman hiç istek gitmez. Sunucu hiç sormaz.
