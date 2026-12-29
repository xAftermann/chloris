# CHLORIS, canlı durum

Chloris, woldan wno91x xafterman xaeonn. Copyright 2026. All rights reserved.

Bu dosya şu anki gerçeği anlatır. Neden böyle olduğu ve nasıl devam edileceği `HANDOFF_LOG.md` içindedir.

- **Hazır, gönderilmedi:** 0.4.1, Fabric ve Quilt 1.21 - 1.21.11 çökmesini düzeltir (kayıtlı dünya yeniden açılıp yeni araziye gidilince `Index -1`). 0.1.0 - 0.4.0 arası bütün Fabric ve Quilt dosyaları etkilenir. `dist` içinde yalnızca 16 Fabric ve Quilt jar'ı var, commit yok, yayın kullanıcının kararını bekler
- **Sürüm:** 0.4.0 (sofranın yeni görünüşü, dışarıdan görünen tabaklar, gelişimler, eşya açıklamaları, ayar ekranı) 2026-12-26'da GitHub'a (`v0.4.0` etiketi ve sürüm sayfasıyla) ve 31'er dosyayla Modrinth ile CurseForge'a gitti (CurseForge'un son üç Quilt dosyası 2026-12-28'de). İki sayfanın metni yenilendi ve galerisine 8 yeni resim eklendi: 31 jar, `checkmod.py`, 31 sunucu ve 15 `--probe` temiz, istemci Fabric 1.20.1, 1.21.1, 1.21.11, Quilt 1.21.1, NeoForge 1.21.11 ve Forge 1.20.1 üzerinde görüldü. 0.3.1 (elde de 3 boyutlu tabak) 2026-12-24'te GitHub'a (ilk etiket ve sürüm sayfası `v0.3.1`) ve 31'er dosyayla Modrinth ile CurseForge'a gitti. 0.3.0 (Türk mutfağı ve gerçek sofra) 2026-12-24'te GitHub'a ve 31'er dosyayla Modrinth ile CurseForge'a gitti, iki sayfanın metni de yenilendi. 0.2.0 (Türk sofrası) 2026-12-23'te GitHub'a ve 31'er dosyayla Modrinth ile CurseForge'a gitti. 0.1.1 (Fabric API gerekmez) 2026-12-23'te GitHub'a, 16 Fabric ve Quilt dosyasıyla Modrinth ve CurseForge'a gitti. İki mağazada 171'er dosya var. CurseForge projesi 2026-12-28'de onaylandı, son üç dosyası incelemede. Modrinth hâlâ "Under review", girişsiz açılmaz, onaydan sonra liste dışı
- **Biten aşama:** 6 / 6, plan tamamlandı
- **Sıradaki:** mağaza onayları, sonra yeni sürüm (Yayın bölümü), kullanıcının kararını bekler. Sonraki sürümlere kalanlar: JEI, 26.x ve gerçek çok oyunculu deneme

## Aşamalar

| Aşama | İçerik | Durum |
|---|---|---|
| 1 | derleme, dört yükleyici, köprüler, ayarlar, kayıt çekirdeği, sekme | bitti |
| 2 | 45+ bitki, dünya üretimi, etobur ve etkileşimli bitkiler, `compat/neptune_shader/chloris_block.properties` | bitti |
| 3 | sinekler, kelebekler, güveler, ağ, kavanoz, solucan ve verimli toprak, tozlaşma ve melezler | bitti |
| 4 | ekinler, 30+ yiyecek, etkiler, yeme ve içme animasyonu, ses, NeptuneAudio ve NeptuneWater köprüleri | bitti |
| 5 | bütün çizimler ve modeller, diller, bütün JUnit testleri, varlık denetçisi, demleme tarifleri | bitti |
| 6 | CI, yayın, güncelleme denetleyicisi, mağaza metni, son denetim | bitti |

## Klasörler

| Yer | Görev |
|---|---|
| `common/src/main/java/woldan/chloris/core` | oyunu bilmeyen saf mantık: `Flora` (bitki tablosu), `WildFlora` (nerede, ne sıklıkta), `TrapPhase`, `PlantRules`, `Insect` (böcek tablosu), `Pollination`, `WormRules`, `WormLedger`, `SoilCode`, `Crop` (ekin tablosu), `Dish` (yiyecek tablosu), `Comfort` (etkiler), `BiteStyle` ve `EatingCurve` (yeme eğrileri), `Serving` (hangi yiyecek çatal, kaşık, ekmek, el, çay bardağı, bakır tas), `KitchenRules` (sofra, fırın, semaver ve cezvenin sayıları), `MealCurve` (çatalın yolu), `Mesh` (bir kez kurulan katı çizim), `Tile` (`entity/table` resminde neyin nerede durduğu), `Tableware` (tabak, kâse, bardak, çatal), `Dishes` (43 yiyeceğin kendi şekli), `SoftFood` (başka her yiyeceğin resminden yumuşak gövde), `Portion` (bir yiyeceğin tabakta, elde, çatalda ve uzaktaki hâli), `Tone` (renkler), `TableArms` (dışarıdan görünen oyuncunun kolları ve tabağı), `Guide` (hangi eşyaya ve bloğa hangi açıklama), `Dial` (ayar ekranındaki sürgü), `ChlorisUpdateChecker`, ayarlar |
| `common/src/main/java/woldan/chloris/block` | bitki sınıfları ve ortak efektleri, mutfak: `KitchenBlock`, `SofraBlock`, `StoneOvenBlock`, `SamovarBlock`, `CezveBlock` |
| `common/src/main/java/woldan/chloris/world` | `WildFloraFeature` (yabani bitkiler), `WormSoil`, `PollinationWork`, `InsectLife`, hepsini `ChlorisWorld.tick` çalıştırır. `Brewing` demleme standının tarifleri |
| `common/src/main/java/woldan/chloris/entity`, `item` | böcekler, solucan, toprak işareti, `LaidTable` (sofradaki ve fırındaki dört tabak); ağ, böcek ve solucan eşyaları |
| `common/src/main/java/woldan/chloris/mixin` | oyuna 8 küçük kanca: dünya tiki, tarla nemi, blok kırma, çapa, kompost, düşen eşya, arı, demleme. `mixin/client` 9 kanca: el, sofra, model, modelin elindeki eşya, bakış, kırıntı, istemci tiki, eşya açıklaması, seçenekler ekranı |
| `common/src/main/java/woldan/chloris/platform` | `ChlorisPlatform` (yükleyici farkı), `ChlorisVersionBridge`, `PlantBlock`, `InsectBase`, `WormStore`, `WorldRules` (sürüm farkı), `client/Pen` ve `client/SmallRenderer` (çizim farkı), `client/ChatLine` (sohbet satırı), `client/SettingsScreen` (ayar ekranı), `GardenTab` (gelişim verme) |
| `common/src/main/java/woldan/chloris/registry` | kayıt çekirdeği, bloklar, eşyalar, sesler, etiketler, sekme |
| `common/src/main/java/woldan/chloris/client` | yalnızca istemci: `EatingEngine` (ısırık anı, kırıntı, su, buhar, ses), `EatingHand` (el, kol ve bakış), `MealTable` (sofra ne zaman görünür, hangi yiyecek), `MealScene` (tabak, çatal, bardak ve kolların yeri, oyunu tanımaz), `OutsideMeal` (öteki oyuncuların elindeki tabak), `GuideLines` (eşya adının altındaki satırlar), `KitchenHint` (mutfakta sıradaki adım), `LaidTableRenderer` (yerdeki sofranın tabakları), `UpdateNotice` (yeni sürüm satırı) |
| `common/src/main/java/woldan/chloris/compat` | `Neighbors`: NeptuneAudio ve NeptuneWater var mı, shader paketi açık mı |
| `common/src/main/resources` | `generate_chloris_assets.py` üretir, elle değiştirilmez |
| `fabric`, `neoforge`, `forge` | giriş sınıfı, platform sınıfı, yükleyicinin bilgi dosyası. `fabric` ayrıca `FabricPack` (jar'daki dosyalar), `FabricBiomes` (yabani bitkiler) ve 10 mixin |
| `quilt` | yalnızca `quilt.mod.json`, kod Fabric'inkidir |
| `compat/neptune_shader` | bitkilerin shader numaraları, üretilir |
| `tools` | aşağıdaki tablo |
| `.github/workflows` | `ci.yml` her gönderimde denetler ve derler, `release.yml` `v*` etiketiyle yayınlar |
| `docs/STORE_DESCRIPTION.md`, `CHANGELOG.md` | mağaza metni ve sürüm notları |
| `build/targets` | üretilen Gradle derlemeleri, silinebilir |
| `dist` | jar'lar |

| Araç | Görev |
|---|---|
| `tools/buildmod.py [hedef...]` | jar'ları derler, `--check` kaynağı denetler, `--groups` CI için gruplar |
| `tools/checkmod.py [hedef...]` | jar'ın dokunduğu her sınıf ve metot, desteklediği her sürümde var mı |
| `tools/smoke.py [hedef...]` | her hedefte sunucuyu açar, kaydı günlükten okur |
| `tools/smoke.py --probe [hedef...]` | NeoForge ve Forge sunucusunda `Probe.java`, `LifeProbe.java`, `FoodProbe.java` ve `TableProbe.java` ile bitkileri, böcekleri, solucanı, ekinleri, yiyecekleri, etkileri ve mutfağı dener |
| `tools/smoke.py --wild neoforge-...` | aynısı, ayrıca 16 yaşam alanında yeni bölge ürettirip bitkileri sayar |
| `tools/generate_chloris_assets.py [--check]` | bütün kaynaklar: `floraart.py` ve `insectart.py` çizimler, `floramodels.py` modeller, `floradata.py` adlar, etiketler, tarifler, ganimet, dünya. Yiyecek ve tarla için `foodart.py` ve `fooddata.py`, gelişimler, açıklamalar ve ayar adları için `guidedata.py`, mutfak blokları için `kitchenart.py`, sofranın çini, maden ve yiyecek dokuları için `tableart.py` |
| `tools/validate_chloris_assets.py [--selftest]` | kaydı Java kodundan okur; çizim, model, blok durumu, ganimet, etiket, tarif, ses veya çevirisi eksik olan her şeyi yazar ve hata koduyla çıkar. `--selftest` bir kopyayı 35 yerinden bozup hepsinin yakalandığını gösterir |
| `tools/shadercompat.py <shader klasörü> [--write]` | eşlemeyi shader'ın `block.properties` dosyasına ekler |
| `tools/publish_release.py [--publish]` | varsayılanı deneme çalışması, hiçbir şey göndermez. `--build` önce derler ve denetler, `--check --tag v0.1.0` sürümü karşılaştırır |
| `gradlew test` | birim testleri |
| `gradlew jars -Ptargets=fabric-1.21.11` | `buildmod.py` için kısayol |

## Sürüm matrisi

Her satırda aynı kaynak derlenir. `target.` satırları `version.properties` içindedir, 31 jar.

| Minecraft | Fabric | Quilt | NeoForge | Forge | Java |
|---|---|---|---|---|---|
| 1.21.11 (ana hedef) | 0.141.7 | aynı | 21.11.48 | 61.2.6 | 21 |
| 1.21.9 - 1.21.10 | 0.138.4 | aynı | 21.10.64 | 60.1.18 | 21 |
| 1.21.6 - 1.21.8 | 0.136.1 | aynı | 21.8.57 | 58.1.26 | 21 |
| 1.21.5 | 0.128.2 | aynı | 21.5.101 | 55.1.18 | 21 |
| 1.21.4 | 0.119.4 | aynı | 21.4.161 | 54.1.22 | 21 |
| 1.21 - 1.21.1 | 0.116.19 | aynı | 21.1.268 | 52.1.22 | 21 |
| 1.20.3 - 1.20.4 | 0.97.3 | aynı | 20.4.253 | 49.2.13 | 17 |
| 1.20 - 1.20.1 | 0.92.13 | aynı | yok, Forge jar'ı | 47.4.32 | 17 |

Fabric ve Quilt sütunu, yan yana denenen Fabric API sürümüdür, jar onu istemez. Fabric Loader 0.20.1, denemede Quilt Loader 0.30.2. 1.21.2 - 1.21.3, 1.20.2 ve 1.20.5 - 1.20.6 istenmedi, 26.x de istenmedi.

## Kayıtlar

| Kayıt | Kimlik | Not |
|---|---|---|
| blok | `core/Flora.java` içindeki 56 bitki | 45 ve üstü istenmişti, 4'ü melez (yalnızca tozlaşmayla) |
| blok | `chloris:potted_<bitki>` | 46 saksı, su, tavan, duvar bitkileri, yonca ve dev kapan hariç |
| eşya | her bitkinin kendisi | |
| eşya | `sticky_dew_resin`, `nutrient_dew`, `pitcher_nectar`, `fresh_dew`, `prickly_pear_fruit` | besleyici çiy kemik tozu gibi çalışır |
| blok | `insect_jar` | `insect` 0-13, dolu olan ışık verir |
| eşya | `earthworm`, `bug_net`, `garden_truffle` | ağ 160 kullanımlık. Mantar çiğ de yenir |
| eşya | `core/Insect.java` içindeki 13 böcek | 1 sinek, 9 kelebek, 3 güve, her biri ayrı eşya |
| canlı | `fly`, `butterfly`, `moth`, `earthworm`, `thrown_earthworm`, `soil_mark` | son ikisi eşya değildir, `soil_mark` kaydedilmez |
| ses | `plant.*` 10, böcek, ağ, kavanoz ve solucan 9 | oyunun kendi sesleriyle kurulur, ogg yok |
| özellik | `chloris:wild_flora` | parça başına bir kez çalışır |
| blok | `core/Crop.java` içindeki 18 ekin | 4 büyüme adımı (`age` 0-3) |
| eşya | 18 ürün, 5 tohum | kalan 13 ürün kendisi ekilir |
| blok | `sofra`, `stone_oven`, `samovar`, `cezve` | mutfak, blok varlığı yok |
| canlı | `laid_table` | sofranın ve fırının dört tabağı, kaydedilir |
| eşya | `core/Dish.java` içindeki 43 yiyecek ve 3 taç yaprağı, `tea_cup`, `tea_glass`, `roasted_coffee`, 4 çiğ hamur (`raw_...`) | |
| etki | `botanical_vitality`, `soothing_calm`, `green_thumb`, `warming_comfort`, `cooling_comfort`, `shared_table` | |
| ses | `food.*` 7, `kitchen.*` 7 | ısırık, yudum, kaşık, fincan, yutma; tabak, dökme, kaynama, köpük, ateş, pişti, birlikte yeme |
| sekme | `chloris:garden` | kaydedilen her eşya kendiliğinden girer |

## Etkileşimli bitkiler

| Bitki | Durum | Davranış |
|---|---|---|
| Venüs sinek kapanı | `phase` 0-10, `dew` | böcekte 6 tikte kapanır, 60-90 sn sindirir, çiy bırakır, 3x3 çevresini besler. Oyuncuyu yalnızca iter, can almaz |
| Asılı ibrik otu | `fluid` 0-3 | yağmur, zaman ve böcekle dolar, doluyken şişeyle nektar |
| Güneş gülü | `resin` 0-3 | küçük canlıları yavaşlatır, böceği yutar, doluyken reçine |
| Dev kapan çiçeği | `stage` 0-4 | üç öğün et, sonra açar ve `chloris:snap_bloom_gifts` etiketinden bir hediye verir |
| Küstüm otu | `folded` | dokununca kapanır, 7 sn sonra açılır |
| Polen topu | `loaded` | patlar, çevrede 6 bitkiye fazladan büyüme |
| Çiy çanı | `water` 0-2, `ringing` | sabah ve yağmurda dolar, tarlayı sular, geçince çalar, şişeyle taze çiy |

## Böcekler, tozlaşma ve solucan

- **Böcek sayısı:** oyuncu başına en çok `insects.maxPerPlayer` (10), 32 blok içinde. Kelebek gündüz, güve gece, yağmurda çıkmazlar. Kendi gelen yanlış saatte kaybolur, ağdan bırakılan kalır
- **Sinek** açık kapana yönelir ve yakalanır. Bataklık, kompost, solucanlı toprak ve etobur bitki çevresinde çıkar
- **Tozlaşma:** kelebek, güve ve arı aynı `PollinationWork.visit` yolunu kullanır. Yayılma %10, melez %5, 4 blok içinde aynı çiçekten 6 olunca yayılma durur

| Melez | Ebeveynler (en çok 2 blok arayla) |
|---|---|
| `royal_indigo_rose` | `black_rose` + `bluebell` |
| `solaris_orchid` | `ghost_orchid` + `sun_marigold` |
| `prism_hydrangea` | `blue_hydrangea` + `pink_hydrangea` |
| `gilded_lotus` | `golden_lotus` + `pink_water_lily` |

- **Solucan bulma:** çapa %12 (yağmurda 2 kat, Servet ile artar), çamur, podzol ve köklü toprak kırma, dolu kompost (kesin), yağmurda elle toplama
- **Verimli toprak:** solucan atılır veya Q ile bırakılır. Biri 20 dakika, üst sınır 60. Büyüme 2,5 kat, tarla kurutan tiklerin %75'ini yok sayar, olgun ekin %15 fazla ürün ve %1 bahçe mantarı verir
- **Büyüme** toprağın üstündeki bitkiye fazladan rastgele tik vererek hızlanır, bu yüzden başka modların bitkilerinde de çalışır. Bitki olmayan blok (bakır gibi) etkilenmez

## Tarla ve mutfak

| Ekin | Ekilen | Yer |
|---|---|---|
| çilek, yaban mersini, böğürtlen, vanilya | ürünün kendisi | tarla, toprak, çim |
| tatlı incir, güneş domatesi, yıldız meyvesi | tohum (üründen çıkar) | tarla, toprak, çim |
| ejder meyvesi | tohum | kum ve kurak toprak da olur |
| mercimek, nohut, soğan, nane, susam, çay, kahve, antep fıstığı | ürünün kendisi | tarla, toprak, çim |
| kırmızı biber | tohum | tarla, toprak, çim |
| lotus kökü | kökün kendisi | tek blok durgun su, altında çamur, toprak, kil veya kum |

- Olgun ekin sağ tıkla toplanır, bitki kalır. Çalılar 1. adıma, tarla ekinleri 0'a döner. Yabani olanlar olgun çıkar (`worldgen.crops`)
- Islak tarlada rastgele tiklerin 5'te 1'i, başka toprakta 10'da 1'i büyütür. Işık en az 9 olmalı
- Demleme standı: su şişesi ve `moonbloom` iksiri, su şişesi ve `starlight_dewdrop` toniği verir. Tezgâh tarifleri de durur
- Çaylar ikişer yapılır, fincan geri gelir. Yenme süresi oyununkidir (32 tik)

| Etki | Ne yapar |
|---|---|
| `botanical_vitality` | 4 saniyede yarım kalp |
| `soothing_calm` | bulantı ve karanlığı siler, uykusuzluk sayacını sıfırlar (fantom gelmez) |
| `green_thumb` | yakındaki bir bitkiyi 3 saniyede bir büyütür, olgun hasatta %25 fazladan ürün |
| `warming_comfort` | donmayı siler |
| `cooling_comfort` | ateş iki kat hızlı söner |
| `shared_table` | 2 saniyede bir yorgunluğu azaltır, daha geç acıkılır |

## Mutfak blokları

| Blok | Nasıl çalışır |
|---|---|
| Sofra | yenebilir her eşya konur, en yakın boş tabağa gider. Boş elle basılı tutunca yenir (4 lokma), eğilip boş elle tıklayınca dokunulmamış tabak geri alınır. Yarım tabak 5 saniye başlayanı bekler |
| Birlikte yeme | aynı sofrada 60 saniye içinde iki oyuncu yerse ya da 4 blok içinde köylü veya gezgin tüccar varsa (`chloris:guests`) 3 dakika `shared_table`. `table.sharedBlessing` kapatır |
| Taş fırın | odun, tahta veya kömürle 2 dakika yanar. Çiğ simit, lahmacun, baklava, künefe ve patates, dördü birden 10 saniyede pişer |
| Semaver | su kovası, kömür, çay yaprağı, 10 saniye dem, altı `tea_glass` |
| Cezve | su, `roasted_coffee`, sonra `chloris:hot_plates` (magma, yanan ocaklar) ya da onun üstündeki kum. Köpürünce iki `tea_cup` |

Yiyen oyuncuya tokluk, etki ve geri kalan kap sunucuda verilir. Oyunun ve başka modların yemeği kendi `finishUsingItem` yolundan geçer.

## Yeme ve içme animasyonu

- **Sofra (0.2.0):** birinci şahısta `HandTableMixin` oyunun eli yerine `MealTable` çizer. Tabak ya da kâse, yiyeceğin resminden şişirilen gövde (`Lump`), çatal, kaşık, ekmek, ince belli bardak ve oyuncunun iki kolu. Yalnızca görüntü, sunucu bilmez. `eating.turkishTable` kapatır
- **Elde tabak (0.3.1):** `MealTable.carry` aynı sahneyi yemeden önce elin yerinde çizer, `MealCurve.Move` değerleri 0 olduğu için yemeye başlayınca sıçrama olmaz. Yarıda bırakılan yemek 0,25 saniyede ele döner. Ekilen ya da konan yiyecekler (patates gibi) tabakla gösterilmez, havuç gibi elle yenenler gösterilir. `eating.carriedDish` kapatır
- **Dışarıdan (0.4.0):** `HumanoidModelMixin` kolları `OutsideMeal.pose` ile yerleştirir, `ItemInHandLayerMixin` düz resmin yerine tabağı çizer. İkisi de aynı `TableArms.Stance` değerini kullanır, bu yüzden el tabaktan ayrılmaz. Kol bükülmez, el omuzdan hep 10 piksel ötededir. 12 bloğa kadar ayrıntılı, 48 bloğa kadar sade şekil, daha uzakta oyunun resmi. Yüzen, süzülen ve uyuyan oyuncuda, yay ya da dürbün kullanırken oyunun pozu kalır. `eating.outsideDish` kapatır
- **Kural:** `Serving` yalnızca addan karar verir, son bilinen sözcük kazanır. Şişe, iksir ve süt eski görünümünde kalır
- **Seçim:** Chloris yiyeceği tablodan, diğerleri `chloris:eating/<biçim>` etiketinden, etiket yoksa adından (`BiteStyle.guess`). Sunucuda Chloris olmasa da çalışır
- **Kâsedeki Chloris yemeği** resminden değil, `Dish` içindeki iki renginden boyanır, çünkü kâselerin sırı çok renkli. Soğuk içecekler (`ayran`, `kefir`, `limonata`) bakır tasta gelir
- **Beş biçim:** `CRUNCHY_SOLID` 4 ısırık, `SOFT_PASTRY` 3, `JUICY_FRUIT` 5, `HOT_DRINK_TEA` 3 yudum, `SOUP_BOWL` 3 kaşık
- **Eğri:** kol sönümlü yay, ısırık kısa geri çekilme ve hızla sönen itiş. Yer ve hız sıçramaz, testi var
- **Yalnızca istemci:** süre, paket ve sunucu davranışı oyununkidir. Oyunun kendi kırıntı ve çiğneme sesi aynı yiyecek için istemcide çıkmaz
- Bakış oynaması görüş sallanması veya ekran bozulması kapalıyken durur

## Sözleşmeler

- Yeni ekin: `Crop.java`'ya satır, `foodart.py`'ye 4 adım ve ürün, `fooddata.py`'ye adlar. Yeni yiyecek: `Dish.java`'ya satır, `foodart.py`'ye çizim, `fooddata.py`'ye ad ve malzeme

- Yeni böcek: `Insect.java`'ya bir satır, `insectart.py`'ye çizim, `floradata.py`'ye ad. Kavanozun durum sayısı tablodan gelir
- `WormSoil`: `fertile`, `left`, `accepts`, `feed`, `forget`, `grow`. Gerçek bilgi `WormStore` içindedir (`chloris_worms.dat`), ekrandaki leke `SoilMark` canlısının metnidir

- Yeni bitki: `Flora.java`'ya bir satır, `floraart.py`'ye çizim, `floradata.py`'ye ad ve boya, yabaniyse `WildFlora.java`'ya satır. Python tabloyu düzenli ifadeyle okur
- `Flora.Soil` adı `chloris:grows_on/<ad>` blok etiketidir, `Habitat` adı `chloris:habitat/<ad>` biyom etiketi
- `Chloris.finish()`: kayıtlar dolunca yükleyici bir kez çağırır (saksı, yanma, kompost)

- `Chloris.start(ChlorisPlatform)`: yükleyicinin ortak girişi, bir kez çağrılır. `ChlorisClient.start()`: yalnızca istemci
- `ChlorisRegistry.item(yol, kurucu)`, `.block(yol, özellikler, kurucu)`, `.blockItem(blok)`, `.add(kayıt, yol, kurucu)` bir `Entry<T>` verir. `Entry.get()` kayıttan önce hata atar
- `ChlorisRegistry.flush(kayıt, alıcı)`: yalnızca yükleyici klasörleri çağırır
- `ChlorisVersionBridge`: `key`, `path`, `registry`, `item`, `blockItem`, `block`, `tag`, `sound`, `dust`, `entity`, `covers`, `plant`, `food`, `waterBottle`, `isWaterBottle`, `hasDays`, `offset`
- `PlantBlock`: bitkiler `brushed`, `touched`, `reshaped`, `canGrow`, `grow` kancalarını doldurur
- `ChlorisPlatform`: `name`, `configDir`, `isLoaded`, `isClient`, `tab`, `pot`, `burns`, `compost`
- `ChlorisConfig.COMMON` ve `CLIENT`: gruplar `Worldgen`, `Worms`, `Carnivorous`, `Breeding`, `Insects`, `Table`, `Eating`, `Ambience`, `Hints`, `Updates`. Ayar ekranı `ConfigFile.groups()` listesinden kurulur, yeni ayar için yalnızca `tools/guidedata.py` içine ad ve açıklama gerekir. Birbirine bağlı sayılar `digestTicks` ve `fertileTicks` ile okunur

`Worldgen`, `Worms`, `Carnivorous`, `Breeding`, `Insects`, `Eating`, `Ambience` ve `Updates` gruplarının hepsi çalışır.

## Yol gösterme (0.4.0)

- **Gelişimler:** `data/chloris/advancement/garden`, 36 kayıt, `tools/guidedata.py` üretir. Oyunun tetikleyicisi olmayanları (`minecraft:impossible`) `GardenTab.done` verir. Eski sürümlerin biçimine `buildmod.older()` çevirir
- **Eşya satırları:** `Guide.about` hangi satırların geldiğini söyler, `GuideLines` 200 piksele böler ve saklar. Melezler `Pollination`, yetişme yeri `WildFlora` tablosundan çıkar. `guide.itemLines` kapatır
- **Mutfak ipuçları:** bakış 8 tik sabit kalınca eşya çubuğunun üstünde yazar, aynı adım bir oturumda en çok 4 kez. `guide.nextStep` kapatır
- **Ayar ekranı:** oyunun seçeneklerinde sağ üstte, Forge ve NeoForge'da ayrıca mod listesinde. Dünya ayarları kendi dünyanda geçerlidir, sunucuda sunucunun dosyası karar verir

## Güncelleme denetleyicisi

- İstemci açılışında bir kez Modrinth'e, o yanıt vermezse GitHub'a sorar. Her soru en çok 3 saniye sürer, oyun beklemez, hata sessizce geçer
- Yalnızca kendi yükleyicisi ve oyun sürümü için jar'ı olan tam sürümü sayar. Dünyaya girince yalnızca oyuncuya tek satır yazar
- `updates.enableUpdateChecker` kapalıysa istek gitmez. Sunucu hiç sormaz
- Adresler sabittir: Modrinth `chloris`, GitHub `xAftermann/chloris`. İkisi de 2026-12-23'te boştu, sayfa başka adla açılırsa sınıf da değişir

## Yayın

1. Depo: https://github.com/xAftermann/chloris, açık, Actions yeşil
2. Modrinth: https://modrinth.com/mod/chloris (liste dışı, yapay zekâ bildirimi açık). CurseForge: proje numarası 1897389, başka uygulamalara dağıtım kapalı. 0.1.0'dan 0.4.0'a bütün dosyalar ikisine de elle, sitelerin formuyla yüklendi. GitHub Releases sayfası 0.3.1 ile başladı (`publish_release.py --platform github --publish`). Sürüm notlarının altına `version.properties` içindeki `discord` adresi eklenir
3. Depo ayarlarında Secrets: `MODRINTH_TOKEN`, `CURSEFORGE_TOKEN`, `MODRINTH_CHLORIS_ID`, `CURSEFORGE_CHLORIS_ID`. `GITHUB_TOKEN` kendiliğinden vardır. Anahtarları yalnızca kullanıcı oluşturur ve girer
4. Sonraki sürümde `version.properties` ve `CHANGELOG.md` aynı sürümü yazar, sonra `v0.4.1` gibi bir etiket gönderilir. Denetimlerden biri düşerse hiçbir şey yayınlanmaz
5. Yarıda kalan yayın yeniden başlatılabilir, çıkmış dosyalar atlanır. Actions elle başlatılırsa yalnızca deneme çalışması yapar

## Değişmez kurallar

1. Ortak kodda sürüm satırı (`//?`) yalnızca `platform` paketinde ve mixin sınıflarında durur
2. Açık satırlar 1.21.11 içindir, `buildmod.py --check` bunu denetler
3. `core` altındaki sınıf oyundan hiçbir şey içe aktarmaz, yoksa `gradlew test` derlenmez
4. Oyunu etkileyen her şeye sunucu karar verir ve `COMMON` yalnızca sunucuda okunur. `CLIENT` paket yollamaz
5. İstemci sınıfları yalnızca `client` klasöründe, adları yalnızca istemci girişinde geçer. Mixin'de istemci olanlar `mixin/client` altına girer
6. Bloklar ve eşyalar `flush` içinde kurulur, daha önce kurulursa Forge ve NeoForge çöker
7. Fabric klasöründe yalnızca Fabric Loader kullanılır, Fabric API ve QSL kullanılmaz. Aynı kod Quilt'te de çalışır. Fabric API'nin yaptığı işler `fabric/.../mixin` içindedir ve onun ilgili parçası (`fabric-registry-sync-v0`, `fabric-resource-loader-v0`) kuruluysa kenara çekilir
8. `pack.mcmeta` yalnızca NeoForge ve Forge jar'ında bulunur, 1.21.9'dan beri yalnızca veri biçimini (88, 94.1) yazar
9. Hiçbir bloğun blok varlığı (BlockEntity) yoktur, bilgi blok durumunda, süre oyunun kaydettiği zamanlanmış tiklerde durur. Sofra ve fırındaki yemekler `LaidTable` canlısındadır
10. Veri dosyaları en yeni sürüm için yazılır, `buildmod.py` eskilere çevirir (klasör adları, tarif, ganimet)
11. Yarı saydam bitki `tripwire` katmanındadır. `translucent` 1.20.1'de arkasındaki bulutu siler
12. Kendi ağ paketimiz yoktur. İstemciye giden her şey blok durumu veya canlı verisidir
13. Solucanlı toprağın işi saniyede bir adımdır ve toprak sayısıyla değil, düşen büyüme sayısıyla artar
14. `Pen` köşeleri dışarıdan bakınca saat yönünün tersine dizer, yoksa yüz görünmez
15. Bir hedef `buildmod`, `checkmod` ve `smoke` üçünden de geçmeden bitmiş sayılmaz
16. Yayın aracı `--publish` olmadan hiçbir şey göndermez, anahtar hiçbir dosyaya ve günlüğe yazılmaz
17. Yiyecek tarifi yemekten sonra kalan kadar fincan, şişe ve kâse ister, üretici bunu denetler
18. Fabric'te biyoma özellik eklenince her boyutun özellik sırası yeniden kurulur (`FabricBiomes.sort`). 1.21'den beri oyun kayıtlı dünyayı açarken sırayı sunucudan önce kurup saklar

## Doğrulama

2026-12-29, 0.4.1 (yeniden açılan dünyada çökme):

- 16 Fabric ve Quilt jar'ı derlendi, `checkmod.py` temiz, sunucu 16 / 16. 15 NeoForge ve Forge jar'ı da derlendi, sunucu 15 / 15, `--probe` 15 / 15 (forge-1.20.3 ilk turda kelebek sayımında düştü, iki yinelemede temiz). Birim testleri 266, varlık denetçisi temiz
- Hata düzeltmesiz kodla Fabric 1.21.1 (yalnızca Chloris) ve 1.21.11'de yeniden üretildi
- Düzeltmeyle yeni dünya kurma, kapatma, yeniden açma ve uzağa gitme, normal ve düz dünyada: Fabric 1.21.1, 1.21.4, 1.21.5, 1.21.11 temiz, dördünde de yeni arazide yabani bitki var
- NeptuneWorld 0.3.0 ile Fabric 1.21.1: oyuncunun dünyasının kopyasında 3, yeni kurulup yeniden açılan dünyada 2 temiz tur
- NeoForge ve Forge 1.21.1 (0.4.0 jar'ı, NeptuneWorld ile): yeniden açılışta çökme yok, bitkiler var
- Denenmedi: istemcide Quilt, 1.21.8, 1.21.10 (kod aynı) ve 1.20.x'te yeniden açma

2026-12-26, 0.4.0 (yol gösterme ve dışarıdan görünüş, çalışma ağacı `ChlorisGuide` içinde):

- 31 / 31 jar derlendi, `checkmod.py` temiz, birim testleri (266), varlık denetçisi ve `--selftest` 35 / 35 temiz
- Gerçek istemci, gizli masaüstünde: dışarıdan görünen tabak 8 Fabric derlemesinin hepsinde ve Quilt 1.20.1'de. Ayar ekranı, gelişimler, eşya satırları ve ipuçları Fabric 1.21.11 ve 1.20.1'de
- Birleşmiş kaynaktan son derleme: 31 jar, `checkmod.py` temiz, sunucu 31 / 31, `--probe` 15 / 15. İlk sunucu turunda 6 Fabric hedefi düştü (iki sürümlük deneme derlemesi diğer Fabric projelerini Gradle'dan çıkarmıştı), tam Fabric derlemesinden sonra 8 / 8
- Ayar düğmesi NeoForge 1.21.11 ve Forge 1.20.1 istemcisinde de açılıyor. Dışarıdan görünüş Neptune Shader ile Fabric 1.21.1'de görüldü
- Galeri resimleri: `build/galeri` (8 adet, 1920 x 1080, hepsi 1 MB altında)
- Denenmedi: gerçek iki oyuncu, 1.21.11 ve 1.20.1 dışındaki NeoForge ve Forge istemcileri

2026-12-24, 0.3.1 (elde de 3 boyutlu tabak):

- 31 / 31 jar, `checkmod.py`, birim testleri (171) ve varlık denetçisi temiz
- Gerçek istemci: Fabric 1.21.1 (sade, ayrıca oyuncunun modları, Iris ve Neptune Shader ile), Fabric 1.21.11, Quilt 1.20.1 solak
- Denenmedi: NeoForge ve Forge istemcisi, ikinci elde tabak
- `smoke.py` 31 / 31, `smoke.py --probe` 15 / 15 temiz

2026-12-24, 0.3.0 (Türk mutfağı ve gerçek sofra):

- 31 / 31 jar, hiçbirinde deneme kodu yok. `checkmod.py` 54 / 54, birim testleri 171 / 171, varlık denetçisi temiz, `--selftest` 26 / 26
- `smoke.py fabric quilt` 16 / 16, `smoke.py --probe` 15 / 15 NeoForge ve Forge hedefi (`TableProbe` ile sofra, fırın, semaver, cezve, birlikte yeme, kayıt ve yükleme)
- Gerçek istemci: Fabric 1.21.11 ve 1.21.1, Quilt 1.20.1, NeoForge 1.21.11 ve 1.21.1, Forge 1.21.11 ve 1.20.1. Sofrada yeme, Sofra Bereketi ve fırında pişme oyunda denendi
- Elde yeme (yeni 12 yemek) yalnızca Fabric 1.21.11'de görüldü
- Denenmedi: gerçek iki oyuncuyla aynı sofra, 0.3.0'ın Neptune Shader, Iris ve Sodium ile görüntüsü, yeni seslerin kulakla kontrolü, başka modların yemekleri

2026-12-23, 0.2.0 (Türk sofrası):

- 31 / 31 jar, `checkmod.py` 54 / 54, birim testleri (`MealTest` yeni) ve varlık denetçisi temiz
- `smoke.py fabric quilt` 16 / 16
- Gerçek istemci: Fabric 1.21.11 ve 1.21.1, Quilt 1.20.1 (solak), 1.21.1'de Iris, Sodium, NeptuneAudio, NeptuneWater ve Neptune Shader ile
- Denenmedi: NeoForge ve Forge'da sofranın gerçek istemcide görünüşü, ince kollu görünüm, ikinci elle yeme, başka modların yemekleri

2026-12-23, 0.1.1 (Fabric API çıkarıldı):

- 31 / 31 jar, `checkmod.py` 54 / 54, birim testleri ve varlık denetçisi temiz
- `smoke.py fabric quilt`: Fabric API olmadan 16 / 16, `smoke.py --api` ile Quilt 1.21.11 ve 1.20 temiz
- Gerçek istemci, Fabric API olmadan: 8 Fabric derlemesinin hepsi, Quilt 1.21.1 ve 1.20.1, ayrıca 1.21.1'de Sodium, Iris, NeptuneAudio ve NeptuneWater ile. Fabric API ile: 1.21.11, 1.21.1, 1.20.1. Doku, ses, tarif, sekme, böcekler ve doğada yetişen bitkiler denendi
- Blok ve eşya numaraları Fabric API varken ve yokken aynı çıktı
- Denenmedi: gerçek çok oyunculu bağlantı, blok ekleyen başka modlarla Fabric API'siz çalışma

2026-12-23, Aşama 6'nın son hâli:

- `gradlew test`: 121 / 121, 18'i `ChlorisUpdateCheckerTest`
- `validate_chloris_assets.py`: eksik yok. `--selftest` 26 bozukluğun hepsini yakaladı
- `buildmod.py`: 31 / 31 jar, hiçbirinde deneme kodu yok
- `checkmod.py`: 54 jar ve sürüm çifti, hepsi temiz
- `smoke.py fabric quilt forge`: 24 / 24 temiz
- `smoke.py --probe`: 15 / 15 NeoForge ve Forge hedefi, 0 hata
- İstemci, gerçek jar ile: Fabric 1.21.11 (866 deneme) ve 1.20.1 (877 deneme), 0 hata. Güncelleme satırı iki dilde görüldü, sayfa henüz olmadığı için gerçek soru sessizce bitti
- `publish_release.py`: deneme çalışması ve bu bilgisayardaki sahte mağaza ile, yarıda kalma ve devam dahil
- Denenmedi: yayın aracının gerçek mağazalara yüklemesi, NeoForge, Forge ve Quilt istemcisi, Neptune Shader ile birlikte görüntü, NeptuneAudio ve NeptuneWater ile birlikte çalışma, çok oyunculu yük, seslerin kulakla kontrolü
