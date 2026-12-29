# Chloris, devir kaydı

Chloris, woldan wno91x xafterman xaeonn. Copyright 2026. All rights reserved.

Önce `CHLORIS_STATE.md` okunur. Burada kararlar, bulunan hatalar ve devam talimatı durur, yenisi alta eklenir.

## 2026-12-22, Aşama 1

### Kararlar

- **Stonecutter yerine kendi aracımız.** NeptuneAudio ve NeptuneWater `tools/buildmod.py` ile derlenir (`//? if >=1.21.2` satırları). Chloris aynı söz dizimini kullanır. Dosya onların kopyası değildir: burada `common` ve yükleyici klasörleri, sunucu tarafı ve Quilt var. O iki moddaki kopya bununla değiştirilmez, tersi de yapılmaz.
- **Ana hedef 1.21.11.** Kaynak onun için yazılır, eskiler yorum satırında durur.
- **Quilt jar'ı** Fabric jar'ının aynısıdır, yalnızca bilgi dosyası değişir. Quilt'in kendi API'si (QFAPI) 1.20.4'te bitti, 1.21.x için sürümü yok. Quilt oyuncusu orada Fabric API kurar.
- **Fabric API gerekli.** NeptuneAudio onsuz çalışır, çünkü yalnızca istemcidedir. Blok ve eşya ekleyen modda sunucu ile istemcinin kayıt numaralarını Fabric API eşitler, sekmeleri sayfalara o böler.
- **NeoForge 1.20.1 yok.** O sürümde NeoForge, Forge ile aynı yapıdaydı, oraya Forge jar'ı düşünülür (denenmedi).
- **Dil dosyaları** `en_us.json` ve `tr_tr.json` adını taşır. Oyun büyük harfli adı (`en_US.json`) yüklemez.
- **Tek eşya kaydedildi** (`sticky_dew_resin`), kayıt çekirdeği ve sekme gerçekten denensin diye. Bunun için varlık üreticisi de şimdiden başladı, Aşama 5 onu büyütür.
- **Ayar dosyası** eksik satırı tamamlar, tanımadığı satırı saklar, bozuk dosyayı `.broken.json` adıyla kenara koyar.

### Bulunan ve düzeltilen hatalar

- Quilt Loader lisansı SPDX kimliği ister, `LicenseRef-...` metnini reddedip oyunu çökertiyordu. Lisans artık ad ve adres taşıyan nesne.
- 1.21.9 ve sonrasında kaynak biçiminden veri biçimine uzanan aralık (75 - 94) veri tarafında reddediliyordu. Yalnızca veri biçimi yazılıyor, NeoForge ve Forge da kendi dosyalarında böyle yapıyor.
- Aynı dosya Fabric istemcisinde paketi "incompatible" gösteriyordu. Fabric ve Quilt jar'ında `pack.mcmeta` yok, o yükleyiciler ikisine de uyanı kendileri üretir.
- NeoForge'un geliştirme sunucusu EULA sorusunu atlar ve gerçekten açılır. `smoke.py` bu yüzden yalnızca 127.0.0.1'e bağlanır, boş bir kapı seçer ve sunucuyu açılır açılmaz kapatır.
- Forge EULA'yı modlardan önce sorar, `smoke.py` orada `runGameTestServer` kullanır. Forge 1.20.4 ve sonrasının geliştirme ortamı sınıf ve kaynakları tek klasörde ister, `buildmod.py` bunu üretilen derlemeye yazar.
- Derleme sürerken `buildmod.py` veya bilgi dosyaları değiştirilirse çalışan süreç yarı eski yarı yeni okur ve düşer.

### Bilinenler

- `ChlorisRegistry.block` ve `blockItem` derlendi ama henüz bir blok kaydetmedi, ilk kullanan Aşama 2 olacak.
- 1.21'den eski sürümlerde veri klasörlerinin adı (`loot_tables`, `recipes`, `tags/blocks`) ve tarif biçimi farklıdır. `buildmod.py` bunu henüz çevirmiyor, ilk veri dosyasıyla birlikte eklenmeli.
- `build/` altındaki derlemeler aynı anda en çok iki aile olarak çalıştırılır, fazlası belleği doldurur.

## 2026-12-22, Aşama 2

### Kararlar

- **Tek tablo.** 55 bitki `core/Flora.java` içinde birer satır. Java blokları, Python dokuları ve verileri aynı satırlardan çıkarır, ikisi ayrılırsa üretici hata verir.
- **BlockEntity yok.** İstek "BlockEntities/Blocks" diyordu. Yedi bitkinin bütün bilgisi blok durumuna sığıyor, süreyi oyunun zamanlanmış tikleri tutuyor. Böylece boşta sunucuya yük binmiyor, paket ve NBT farkı da çıkmıyor.
- **Tek dünya özelliği.** Her bitki için ayrı özellik yerine `wild_flora` parça başına bir kez tabloyu dolaşır. Veri paketleri sırayı bozamaz, ayardaki ağırlık bir sonraki parçada geçerli olur.
- **Böcek yalnızca etiketle.** `chloris:insects` şu an arı, gümüşçün ve endermite. Aşama 3'ün sinekleri etikete eklenir, kod değişmez. Arılar etobur bitkileri çiçek saymaz.
- **Hediyeler etiketten.** Dev kapan çiçeği şimdilik nadir çiçek verir. Ejder meyvesi, yıldız meyvesi ve tohumlar Aşama 4'te `snap_bloom_gifts` etiketine girer.
- **Sesler** oyunun seslerinden kurulur, telif sorunu ve ogg dosyası yok.
- **Shader deposuna dokunulmadı**, orada kaydedilmemiş 1.3.0 işi var. `python tools/shadercompat.py ../.. --write` eşlemeyi oraya ekler.
- `bee_growables` etiketi ekinleri ister, Aşama 4'te gelir.

### Bulunan ve düzeltilen hatalar

- Forge 1.20.1'de `FireBlock.setFlammable` özeldir, orada SRG adıyla yansıma kullanılır.
- Hayalet orkide 1.20.1'de arkasındaki bulutu siliyordu, katmanı `tripwire` oldu.
- `render_type` adı NeoForge ve Forge'un kendi dosyasında arandı, 1.20.1'den 1.21.11'e var.

### Bilinenler

- Komşu parça, bitki dikildikten sonra çimi kuma çevirebilir, o bitki ilk güncellemede düşer. Oyunun kendi çiçekleri de böyledir (49 parçada 1 bitki görüldü).
- Eski Forge sürümleri "Loaded 7 recipes" yazar, bu tarif türü sayısıdır.
- `--probe` kaynağı `build/targets` içine kopyalar ve sonunda temizler. Jar'lar her zaman `buildmod.py` ile derlenir.
- `build/clienttest` (1.21.11) ve `build/clientold` (1.20.1) istemci denemesidir, git'e girmez. `bash go.sh tr_tr`, sonra `python sheet.py`.

## 2026-12-22, Aşama 3

### Kararlar

- **Solucanlı toprak ayrı blok değil.** Tarla, toprak, çim, podzol, köklü toprak ve çamur kendi bloğu olarak kalır, bilgi `chloris_worms.dat` içindedir. Mod silinirse dünyada bozuk blok kalmaz.
- **Leke bir canlıyla taşınır.** Ağ paketi yazmamak için her parçada kaydedilmeyen bir `SoilMark` durur ve toprakları metin olarak taşır. Kaybolursa sunucu yenisini koyar.
- **Büyüme istatistikle.** Her toprağı her tik dolaşmak yerine saniyede bir, oyunun rastgele tik hızına göre düşen sayı kadar toprak seçilir.
- **Her böcek ayrı eşya.** NBT ve bileşen farkı sürümler arasında çıkmasın diye. Yumurta (spawn egg) yok, böcek eşyası aynı işi görür.
- **Böcekler `MISC` sınıfındadır**, oyunun canavar ve hayvan sınırlarını yemez, sayıyı `InsectLife` tutar.
- **İlk mixin'ler bu aşamada.** Yükleyici olayları yerine mixin seçildi, çünkü aynı kod dört yükleyicide de çalışır.

### Bulunan ve düzeltilen hatalar

- Böcekler karanlık ve titrek görünüyordu. Kanatların iki yüzü ayrı çizilir ve ışığı hep yukarıdan alır.
- Forge 1.21 ve sonrasının geliştirme sunucusu mixin dosyasını yüklemiyordu, çünkü adı jar'ın manifest'inde yazar ve orada jar yoktur. `buildmod.py` bunu çalıştırma ayarına ekler. Oyuncuya giden jar'da sorun yoktu, Forge 1.21.1'de gerçek jar ile denendi.
- `smoke.py`, Fabric günlüğündeki bazı hata satırlarını görmüyordu. Artık içinde chloris geçen her ERROR satırı hatadır.

### Bilinenler

- 1.21.1 ve öncesinde oyun, kaydedilen her mod canlısı için "No data fixer registered" yazar. Zararsızdır, `smoke.py` yalnızca bu satırı atlar.
- İstekte geçen "Chloris Planter Box" hiçbir aşamada tanımlanmamış ve yapılmadı. Yapılırsa bloğu `chloris:worm_soil` etiketine eklemek solucan için yeter, kullanıcıya sorulacak.
- Bahçe mantarı yalnızca eşyadır, yenmesi ve tarifleri Aşama 4'te gelir.

## 2026-12-22, Aşama 4

### Kararlar

- **Hibiskus eklendi** (56. bitki), çünkü Yakut Hibiskus Çayı onu ister ve bitki listesinde yoktu.
- **Ekinler gerçek `CropBlock`.** Arı, köylü, tarla ve başka modlar onları buğday gibi görür.
- **Isırık anları tablodan.** `BiteStyle` içindeki her an bir ses ve bir kırıntı demektir. El, ses ve parçacık aynı sayıyı kullanır, birbirinden kayamaz.
- **Kırıntı** oyunun eşya parçacığıdır, rengi yiyeceğin çiziminden gelir.
- **NeptuneAudio köprüsü** adını sorar, sınıfına dokunmaz. O mod yeri olan her sesi kendisi işler, Chloris bütün seslerini konumlu çalar. Yoksa Chloris su altında kendi yemek sesini kısar.
- **NeptuneWater** yalnızca renk değiştirir, su yüzeyini değiştirmez. Lotus yaprağı yüzeyin üstünde durur, çakışma olmaz.
- **Demleme standı tarifi yok.** İksir ve tonik tezgâhta yapılır, çünkü demleme kaydı her yükleyicide ve sürümde ayrıdır. (Aşama 5'te eklendi.)

### Bulunan ve düzeltilen hatalar

- Üç içecek tarifi fazladan cam şişe veriyordu (malzemenin şişesi hemen, içeceğinki sonra dönüyordu). Üretici artık bunu denetler.
- Lotus kökü su altında görünmüyordu, yaprağı ve çiçeği suyun üstüne alındı.
- Kırıntılar birinci şahısta çok yakın ve iriydi, buhar griydi.

### Bilinenler

- `FoodProbe.eating` istemci denemesine sağ tuşu basılı tutturur. Tuş basılı değilse oyun yemeyi keser.
- `buildmod.py` tek hedefle çalışınca o ailenin Gradle listesi yalnızca o hedefi tutar. `--probe` öncesi ailenin hepsi derlenir, yoksa "Project not found" çıkar.
- Bir istemci denemesinde "no butterfly comes by itself" bir kez düştü, sonraki denemede geçti. Kelebek rastgele gelir. (Nedeni Aşama 5'te.)

## 2026-12-22, Aşama 5

### Kararlar

- **Demleme standı tarifi eklendi**, Aşama 4'teki karar değişti. Yükleyicilerin ayrı kayıtları yerine `PotionBrewing` sınıfına tek mixin girer, sürümler arasındaki tek fark metotların 1.20.4'e kadar statik olmasıdır. Yalnızca su şişesinden başlar, başka tarife karışmaz.
- **Üç boyutlu modeller:** ibrik otunun fincanları üç parçalı ve sapına doğru kıvrık, sıvı yüzeyi bulunduğu parçanın genişliğinde. Güneş gülünün dokunaçları yana açılır. Dikenli incir ve ejder kaktüsü gerçek gövdelidir. Meyve çalıları oyunun düz çaprazı yerine kendi çalı modelimizi kullanır.
- **Denetçi üreticiden bağımsız.** `validate_chloris_assets.py` kaydı Java'dan okur ve üreticiden hiçbir şey içe aktarmaz, yoksa üreticinin hatası denetçiye de geçerdi.
- **`FloraTest` dağıtıldı:** kapan, sıvı ve gece testleri `CarnivorousPlantStateTest`, liste testleri `FloraRegistryAndConfigTest` içinde.

### Bulunan ve düzeltilen hatalar

- Bitki ile meyvesinin İngilizce adı aynıydı ("Prickly Pear"), meyve "Prickly Pear Fruit" oldu. Denetçi buldu.
- "no butterfly comes by itself" denemesi modun hatası değildi: 12 çiçekle bir dakikada hiç kelebek gelmeme olasılığı %23 hesaplandı. Deneme artık sık bir bahçe kurar.
- "nothing is brewed" üç hedefte düştü (NeoForge 1.21.5 ve 1.21.6, Forge 1.20.1). Mod doğruydu: oyuncusuz dünya 300 tik sonra uyur ve blok varlıklarını (demleme standı gibi) işletmez. Deneme `resetEmptyTime()` ile dünyayı uyanık tutar.

## 2026-12-23, Aşama 6

### Kararlar

- **Yayın aracı ve iş akışları** NeptuneAudio'nunkilerle aynı düzendedir. Farklar: Quilt ayrı jar, mağazada Fabric API zorunlu bağımlılık, ortam istemci ve sunucu, anahtar adları `..._CHLORIS_ID`.
- **Güncelleme sorusu toplam 3 saniye.** Bağlantının kendi süre sınırı takılan bir ad sunucusunu kesmez, bu yüzden soru ayrı iş parçacığında sorulur ve süre dolunca bırakılır.
- **Bitki listesi, sürüm veya ad yollanmaz**, yalnızca hangi yükleyici ve oyun sürümü için liste istendiği gider.
- **Sürüm notları iki dilli**, çünkü `CHANGELOG.md` bölümü mağazalara olduğu gibi gider.
- **Sürüm 0.1.0 kaldı.** İlk yayının numarasına kullanıcı karar verir, `version.properties` ve `CHANGELOG.md` birlikte değişir.

### Bulunan ve düzeltilen hatalar

- `generate_chloris_assets.py --check` PNG dosyalarını bayt bayt karşılaştırıyordu. Başka bir zlib aynı resmi farklı paketler, GitHub'daki Linux'ta boş yere düşebilirdi. Artık pikseller karşılaştırılır.

### Bilinenler

- İş akışları GitHub'da henüz çalışmadı, çünkü depo yok. Adımları tek tek burada çalıştırıldı.
- Yayın aracı gerçek mağazaya karşı değil, bu bilgisayardaki sahte bir mağazaya karşı denendi: 31 + 31 yükleme, araya konan bir hatadan sonra kaldığı yerden devam, tekrar çalıştırınca sıfır yükleme.
- Modrinth yapay zekâ bildirimi ister ve çizilmiş simge kabul etmez, ayrıntısı `docs/STORE_DESCRIPTION.md` içinde.

## 2026-12-23, ilk gönderim

- 0.1.0 üç yere gitti: GitHub (açık depo), Modrinth ve CurseForge (31 / 31 dosya, onay bekliyor). Dosyalar anahtar gerekmesin diye araçla değil, sitelerin kendi formuyla yüklendi.
- Modrinth NeoForge 1.20.3-1.20.4 dosyasını Forge sandı, elle düzeltildi. Yayın aracı yükleyiciyi kendisi yazar, bu hata orada olmaz.
- CurseForge'da ana kategori Technology > Farming, ek olarak Food ve Cosmetic. Başka uygulamalara dağıtım LICENSE yeniden dağıtımı yasakladığı için kapalı, ayarlardan açılabilir.
- CurseForge açıklamasında kod, doku ve metinlerin yapay zekâ yardımıyla yapıldığını söyleyen bir cümle var.

## 2026-12-23, Fabric API çıkarıldı (0.1.1)

- Kullanıcı istedi. Aşama 1'deki "Fabric API gerekli" kararı ve Aşama 6'daki "zorunlu bağımlılık" artık geçersiz.
- Yerine 9 küçük mixin geldi: kayıt anı, jar'daki dosyalar, biyomlar, canlı özellikleri, çizim katmanı, çizici, ateş, 1.20.1 sekme arka planı.
- Kayıt, `BuiltInRegistries.freeze` içinde ilk `Registry.freeze` çağrısından hemen sonra yapılır. Daha önce kayıtların listesi okunamıyor (`Trying to access unbound value`), daha sonra bloklar kilitleniyor.
- Kural "Fabric API var mı" değil, "ilgili parçası var mı": Sodium 0.8.15 yalnızca `fabric-resource-loader-v0` taşır, o zaman dosyaları o yükler, kaydı biz yaparız.
- Sekme `-1` sütunundadır, pencerenin solunda çizilir. Oyunun 14 yeri dolu, sağ taraf dizi sınırını aşar. Fabric API varsa onu kendi sayfasına taşır.
- Çok oyunculuda numaralar eşitlenmez: iki tarafta aynı Chloris ve aynı içerik modları olmalı. Fabric API iki tarafta da varsa eşitlemeyi o yapar.
- 0.1.1 gönderildi: GitHub, Modrinth ve CurseForge (16'şar dosya). CurseForge kısa sürede yaklaşık 9 dosyadan sonra 429 verir, 10 dakika beklemek yetti.
- Günlükteki dört `No data fixer registered for chloris:...` satırı zararsızdır, oyun bunu her modun canlısı için yazar.

## 2026-12-23, Türk sofrası (0.2.0)

- Kullanıcı başka bir modun ekran görüntüsünü örnek verdi, istediği: önde büyük 3 boyutlu yemek, ama çatal ve kaşıkla, Türk usulü. Yalnızca fikir alındı, o modun koduna ve modellerine bakılmadı.
- Yiyeceğin modeli yok, 16x16 resmi okunup şişirilir. Bu yüzden her modun yiyeceği kendi renginde çıkar. Resimdeki kâse, oyunun boş kâsesinin renkleriyle ayıklanır.
- Kol, oyunun kendi `renderPlayerArm` yöntemidir. Yerleştirme adımları `HandScene.arm` içinde tersine çevrilir.
- `HandTableMixin` önceliği 900: Iris hangi geçişte olduğuna önce kendisi karar vermelidir.
- `buildmod.py --help` eskiden bütün hedefleri derleyip `dist` üzerine yazıyordu. Artık bilinmeyen seçenek derleme başlatmaz.
- 0.2.0 gönderildi: GitHub, Modrinth ve CurseForge (31'er dosya). CurseForge ilk 11 dosyadan sonra 429 verdi. Dosya başına yaklaşık 60 saniye ve ret gelince bir dakika sonra yeniden deneme ile hepsi gitti. Modrinth, NeoForge 1.20.3-1.20.4 dosyasını Forge sanır ve Quilt'i tanımaz, yükleyici elle seçilir.

## 2026-12-24, Türk mutfağı ve gerçek sofra (0.3.0)

- Kullanıcı önerilen planı "Başla" ile onayladı. Onay yalnızca yapmayı kapsar, commit ve yayın ayrıca sorulur.
- Blok varlığı kullanılmadı: tabaklar tek bir kayıtlı canlıda (`LaidTable`). Böylece sekiz sürümde tek çizici ve tek kayıt yolu var. Kayıt biçimi 1.21.6'da ve 1.20.5'te değişti, fark `QuietEntity` içindeki `keep` ve `recall` arkasındadır.
- Birlikte yiyenler `UUID` ile değil oyuncu nesnesiyle tutulur, yükleyicilerin yapma oyuncuları aynı kimliği paylaşıyor.
- `smoke.py --probe` sofrayı, fırını, semaveri ve cezveyi yapma oyuncularla dener. Süreler sunucu tikiyle ölçülür, saatle ölçünce yavaş bilgisayarda yanlış hata veriyordu.
- NeoForge ve Forge istemcisi ilk kez gerçekten açıldı: hazırlanan Gradle derlemesine geçici bir `client` çalıştırması ve deneme sınıfı eklenir, sonra kaynak yeniden temizlenir (`build/meal/loaders.py`, depoda değil).
- Kâsedeki yemeği resminden boyamak dama tahtası gibi duruyordu, artık `Dish` renklerinden boyanır. Resimlerin koyu dış çizgisi renk sayılmaz (`Lump.colors`).
- 0.3.0 gönderildi: GitHub, Modrinth ve CurseForge (31'er dosya). CurseForge bu kez üç hızlı dosyadan sonra 429 verdi, dosya başına bir dakika ile sürdü. Tarayıcı bölmesi dokunulmayınca sayfayı uyutur, bekleyen sıra da durur. Kaydedilen sayfa metni iki sitede de ilk yenilemede eski görünebilir, bir daha açınca yenisi gelir.

## 2026-12-24, elde de 3 boyutlu tabak (0.3.1)

- Kullanıcı ekran görüntüsüyle bildirdi: kâse yalnızca yemeye başlayınca 3 boyutluydu, elde düz resimdi.
- Tabak artık tek sahnedir: elde (köşede) başlar, yerken ortaya gelir, sonra geri döner. Ayrı bir el çizimi yazılmadı.
- `HandTableMixin` artık elin inme ve vurma payını da verir, `HandScene.follow` uygular.
- Deneme oyununda bakıldı: Fabric 1.21.1 (sade, ayrıca oyuncunun modları ve Neptune Shader ile), Fabric 1.21.11, Quilt 1.20.1 solak.
- Aynı gün GitHub'a (`v0.3.1` etiketi ve sürüm sayfasıyla, ilk kez), Modrinth'e ve CurseForge'a 31'er dosyayla gönderildi. Yayın aracı artık notların altına Discord adresini de yazar.

## 2026-12-26, sofranın yeni görünüşü (0.4.0)

- Kullanıcı "Görünüşle başla" dedi. Kapsam: saydam ince belli bardak, gerçek çini, yuvarlak kaplar, yemeklere özel şekil, sofraya sığan tabak.
- Küp sütunlar (`Lump`) kalktı. Her şekil `Mesh` olarak bir kez kurulur ve saklanır, `Pen.draw` köşe başına nesne üretmeden basar. Şekiller oyunu tanımaz, bu yüzden oyunsuz önizlenir ve `ShapeTest` ile denetlenir (sayılar, yön, resim sınırı, yüz sayısı).
- `Tile` satırlarını `tools/tableart.py` okur ve aynı adlı ressamı çağırır. Yeni parça iki yere birden yazılır.
- Saydam bardak yalnızca shader kapalıyken çizilir. Shader paketleri eli karıştırmadan (blend olmadan) bastığı için saydam yüz orada dolu görünür, o durumda bardağın yalnızca çizgileri çizilir. Soru Iris, Oculus ve OptiFine'a yansımayla sorulur (`Neighbors.shaders`).
- Oyunun saydam katmanı iki yüzü de çizer, `Pen.front` arka yüzleri kendisi atar.
- Yuvarlak blok modelleri 16 kenarlıdır: sekiz kutu 0, 22,5, 45 ve -22,5 derece döner. Üst üste gelen kapaklar 0,004 farkla durur, yoksa titrer. Dokular 64 pikseldir ve kabı bir kez dolanır, denetçi blok resimlerinde 32 ve 64 pikseli kabul eder.
- 1.20.1 kare olmayan ve hareketsiz resmin yalnızca ilk karesini alır, bu yüzden dokular karedir.
- Uzak sofralar (14 blok) birkaç yüzlük sade şekille çizilir.
- Neptune Shader 1.3.0 numarası olmayan eldeki her şeyi çıplak kol sayar ve yüz kenarlarını yuvarlar. Bardak ve tabakta bu yüzden dikey çizgiler çıkar. Düzeltme shader deposunun `shaders/program/objects.glsl` dosyasındadır, modda değil.
- Shader'lar parlaklık basamağından kabartma üretir, bu yüzden çayın dokusunda basamak yoktur.
- `buildmod.py` birkaç hedefle çağrılınca o yükleyicinin öteki hedefleri Gradle listesinden düşer. `smoke.py` sonra "Project not found" der, önce yükleyicinin tamamı yeniden derlenmelidir.

## 2026-12-26, yol gösterme ve dışarıdan görünen tabak (0.4.0)

- Kullanıcı önerilen iki işi ve küçük düzeltmeleri "Evet, başla" ile onayladı. İş iki oturuma bölündü: görünüş bir oturumda, gelişimler, açıklamalar, ayar ekranı ve dışarıdan görünüş öbüründe (`NeptuneMods/ChlorisGuide` çalışma ağacı). Commit ve yayın ayrıca sorulur.
- Metinlerin hepsi `tools/guidedata.py` içindedir. Java tarafı yalnızca anahtar üretir, denetçi ikisini karşılaştırır.
- `getTooltipLines` yaratıcı mod aramasında oyuncusuz çağrılır, o zaman satır eklenmez, yoksa arama açıklamaları da tarar.
- Seçenekler ekranı 1.21'den beri geri dönünce ve boyut değişince düğmelerini saklar. Düğme bu yüzden yalnızca `init` sonunda eklenir, `repositionElements` onu taşır.
- Dışarıdan görünüşte önce poz, sonra çizim gelir ve ikisi aynı hesabı kullanır. 1.21.2 öncesinde oyun kendi elini de aynı yöntemle (yaş 0) pozlar, orada hiçbir şey yapılmaz.
- Deneme oyunu gizli masaüstünde açılır. Fare kancası `chloris.mixins.json` içine elle yazılmalıdır, yoksa oyun kullanıcının faresini tutar (bir kez oldu, hemen bırakıldı).
- Bulunan eski hatalar: `table.sharedBlessing` ayar dosyasına hiç yazılmıyordu, `ambience.particleDensity` polene ve buhara etki etmiyordu.
- Çalışma ağacı `ChlorisGuide` birleştirildi ve kaldırıldı. Gizli deneme araçları `build/guide` içinde duruyor (git dışında), yolları o ağaca göre yazılı.
- 0.4.0 kullanıcının isteğiyle aynı gün gönderildi: GitHub (`826d15a`, `v0.4.0`), Modrinth ve CurseForge 31'er dosya (tarayıcı sekmesi uyuyunca CurseForge sırası 28'de durdu, son üçü 2026-12-28'de gitti), iki sayfada metin ve 8 galeri resmi. Yükleme iki oturuma bölündü.
- CurseForge sayfa metni artık biçimli (WYSIWYG) kipte açılır, Markdown yazı olduğu gibi kalır. Metin HTML'e çevrilip düzenleyiciye verilir. Resim seçici birkaç resmi birden alır, başlıklar sonra tek tek yazılır, ilk yenilemede eski ad görünebilir.

## 2026-12-29, yeniden açılan dünyada çökme (0.4.1)
- 2026-12-29: 0.4.1 (fabric-1.21-1.21.1) kullanıcı onayıyla oyun klasörüne kondu, önceki 0.3.1 `build/eski` içinde.
- 0.4.1 aynı gün kullanıcının isteğiyle yayınlandı: GitHub (`0aa2690`, `v0.4.1`, 31 dosyanın özeti yerel dosyalarla aynı), Modrinth ve CurseForge 31'er dosya, sitelerin formuyla.

- Belirti: `Biome decoration`, `Index -1 out of bounds`, `ChunkGenerator.applyBiomeDecoration`. NeptuneWorld ile birlikteyken bulundu, ama Chloris tek başına da çöküyor (0.4.0, yalnızca Chloris ile yeni kurulan dünya ikinci açılışta).
- Sebep: 1.21'den beri `WorldOpenFlows.openWorldLoadLevelStem` her boyutta `ChunkGenerator.validate()` çağırır, özellik sırası o anda kurulup saklanır. Chloris bitkiyi `MinecraftServer` kurulurken, yani sonra ekliyordu. Bitki sırada yok, numarası -1.
- Yeni dünya ilk açılışta sağlamdır, orada bu denetim yalnızca veri paketi değişince yapılır. İstemcisiz sunucuda denetim yok, orada çökmez. 1.20 - 1.20.4 oyununda `validate()` çağrısı yok.
- Çözüm: bitkiler eklendikten sonra her boyutun sırası yeniden kurulur. Düz dünya biyomun kendi kopyasını sakladığı için onun kopyası da yenilenir.
- NeoForge ve Forge 1.21 ve sonrası aynı sırayı kendileri yeniler (`refreshFeaturesPerStep`), kod orada değişmedi.
- Eski denemeler bunu görmedi, çünkü hepsi yeni dünya kuruyordu. Yayından önce bir dünya kapatılıp yeniden açılmalı ve uzağa gidilmeli.
- Deneme sürücüsünde fare kancası yine unutuldu ve kullanıcının faresi kilitlendi. `hidden.py` "another program took the mouse" derse önce kendi istemcimizden şüphelenilir, körlemesine yinelenmez.

## Soğuk başlangıç

1. `CHLORIS_STATE.md` ve bu dosya okunur, sonra `common/src/main/java/woldan/chloris/registry/ChlorisRegistry.java` ve `platform/ChlorisVersionBridge.java`.
2. Araçlar: Python 3.10+, JDK 25 ve 17, internet. `gradlew test`, `python tools/buildmod.py fabric-1.21.11`, `python tools/smoke.py fabric-1.21.11`.
3. Yeni sürüm farkı önce `ChlorisVersionBridge` içine girer. Her değişiklikten sonra `python tools/buildmod.py --check`.
4. Altı aşama da bitti. 0.1.0, 0.1.1, 0.2.0, 0.3.0, 0.3.1, 0.4.0 ve 0.4.1 gönderildi, mağaza onayı bekleniyor. Yeni sürüm `CHLORIS_STATE.md` içindeki Yayın adımlarıyla, kullanıcının isteğiyle çıkar. İstekteki "Planter Box" hiçbir yerde tanımlanmadığı için yapılmadı. Neptune Shader 1.3.0 eşlemeyi içerir, 0.3.0 ile gelen 9 ekin shader deposunun çalışma ağacında duruyor, sonraki sürümüyle çıkar (`tools/shadercompat.py`).
5. Her sürümden önce bütün hedefler derlenir, `validate_chloris_assets.py`, `checkmod.py`, `smoke.py` ve `smoke.py --probe` çalışır, iki dosya güncellenir.
6. Commit ve push yalnızca kullanıcı isteyince, yalnızca xAftermann adıyla, başka bir ad veya imza eklenmeden.
