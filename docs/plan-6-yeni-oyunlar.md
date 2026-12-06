# Plan 6: yeni oyunlar (TikTok/Instagram fikirleri ve Perceptle)

Yazıldı: 3 Aralık 2026. Kaynak: kullanıcının TikTok ve Instagram hashtag aramalarında gördüğü oyunlar. Rapor ve eleme kararları bu belgenin sonunda ("Elenenler"). Her oyun [yeni-oyun-ekleme-rehberi.md](yeni-oyun-ekleme-rehberi.md) sırasıyla eklenir: tek oyun, bitince dur, cihazda dene, "devam" de. Commit'e dokunulmaz.

## Sıra (kullanıcı onayladı)

| # | Oyun (önerilen ad, **onay bekliyor**) | Kimlik | İlham (yalnız arama kelimesi) | Büyüklük | Yeni altyapı |
|---|---|---|---|---|---|
| 1 | Harf Takası | `letterswap` | Waffle | M | yok |
| 2 | Kelime Merdiveni | `wordladder` | Crossclimb, Poople | M | yok |
| 3 | Açı Tahmini | `anglesense` | Perceptle | S + altyapı | **puan sonucu** |
| 4 | Kaç Tane? | `dotcount` | Perceptle | S | puan sonucu (hazır) |
| 5 | Ortak Konu | `commontopic` | Pinpoint | S-M | yok |
| 6 | Doluluk | `fillratio` | Perceptle | S | puan sonucu (hazır) |
| sonra | Kelime Yılanı (Kelime Avı oldu), Nereye Çıkacak (kodlandı), Harita Avı | | Strands, Perceptle, MapTap | L | harita varlığı (Harita Avı) |

Adlar Türkçe ve özgün olmalı (plan 4 kuralı); kullanıcı onaylamadan koda girmez. İngilizce adlar da gerekir (`GameNames.kt`).

## Her oyunda geçerli ortak kararlar

- **7 dil, ilk günden.** Kelime oyunları (1, 2, 5) EN TR ES FR PT DE IT için kurulur ve testler dile göre koşar. Almanca geçerli liste küçük (3.216 kelime): üretim oranı ve bağlantı her dilde **ölçülür**, tutmayan dil için havuz ya da boyut ayrı kararlaştırılır, o dil sessizce atlanmaz.
- **3 seviye** (Kolay/Orta/Zor), `GameLevels`.
- **Rehber kontrol listesi** (bölüm 9) aynen: ilk kare, kazanma efekti son animasyondan sonra, titreşim, erişilebilirlik, 360x600 + 1,5x yazı, TR ve EN test, arka planda üretim, süre/sayfa kuralı, nasıl oynanır 5-7 kart (oyunun gerçek görünümüyle), PNG, arama kelimeleri, istatistik satırı, `decisions.md` notu, hafıza notu.
- **Reel:** her oyunda kapak (EN, TR) + TR video, `docs/oyun-reelleri-plan.md`'ye sahne.
- **Hafıza gerektiren sayfada otomatik başlama yok** (3, 4: Başla düğmesi; bölüm 8).

## 1. Harf Takası (`letterswap`)

**Oyun.** 5x5 ızgara, köşegen ortalar boş: 21 harf, 3 yatay + 3 dikey kelime (satır 0-2-4, sütun 0-2-4). Harfler karışık; iki harfe dokunup yer değiştiriyorsun. Yeşil = doğru yerde, sarı = harf satırın/sütunun kelimesinde var ama yeri yanlış, gri = yok.

**Kararlar (öneri).**
- **Kaybetme yok, hamle sayılır.** Hamle sınırı yok; sonuç = takas sayısı (az iyi), "par" = en az takas. Geri al var. Sıralama türü `guesses` gibi (az iyi). Sınır koymak oyunu kaybedilir yapıyor (bölüm 0, madde 3).
- **Tek çözüm.** Üretici cevap havuzundan 6 kelimeyi kesişimleri tutacak şekilde seçer; çözücü aynı 21 harften **geçerli listeyle** kurulabilen tüm yerleşimleri sayar, birden fazlaysa tahtayı reddeder (ya da ek harfi yeşil kilitler: açılışta bazı harfler zaten yerinde ve kilitli).
- **Par** = karışımdan çözüme en az takas (tekrarlı harfler için döngü ayrışımı; test: kaba kuvvet BFS ile küçük tahtalarda aynı sonuç).
- **Karıştırma** = çözümden 10-15 takasla geri gitmek değil, rastgele permütasyon + par ≥ seviye alt sınırı (Kolay ≥ 6, Orta ≥ 9, Zor ≥ 12).
- **İpucu (ne + neden):** "Buraya X getir." Neden: "Bu satırdaki kelime _ _ A _ E; X eksik." Dayanak halkası: kelimenin yerindeki yeşiller. Çözücü hangi takasın kesin doğru olduğunu "bu hücrenin harfi başka seçenek bırakmıyor" diye döndürür; rastgele kısmi atamayla sınanır (`GuideReasonsTest`).
- **Dil:** harf alfabesi `Language.alphabet`; TR'de i/İ ve ı/I ayrı harf.

**Riskler.** Türkçe ve Almanca'da 6 kelimenin kesişimi bulma oranı; üretim süresi (Zor ≤ 1-2 sn). İlk iş: bu iki dilde oran ve süreyi ölçen bir prototip testi.

**Bitti sayılır:** 7 dilde üretim testi, tek çözüm testi, par doğrulaması, sayfa + nasıl oynanır + PNG, cihaz denemesi TR ve EN.

## 2. Kelime Merdiveni (`wordladder`)

**Oyun.** Başlangıç kelimesinden hedef kelimeye, her adımda **tek harf değiştirerek**, her ara kelime geçerli olacak şekilde ulaş. Crossclimb'in ipucu metinleri veri istediği için **ipucusuz merdiven** (Poople gibi).

**Kararlar (öneri).**
- Seviye: Kolay 4 harf, en kısa yol 3; Orta 4-5 harf, 4-5; Zor 5 harf, 6-8.
- **Çoklu çözüm serbest;** sonuç = kullanılan adım (az iyi), par = BFS en kısa yol. Kaybetme yok, geri al var. Sıralama `guesses` türü.
- Ara kelimeler **geçerli liste**den, ama başlangıç ve hedef **cevap havuzu**ndan (oyuncunun tanıdığı kelimeler). Çözücü ve grafik geçerli liste üzerinde BFS.
- **Girdi:** bir harfe dokun, alfabe şeridinden yeni harfi seç (tam klavye değil: yalnız tek harf değişir, yanlış yazma yok). Geçersiz kelime = reddedilen hamle titreşimi, adıma sayılmaz.
- **İpucu:** en kısa yolun sonraki kelimesi. Neden: "Bu kelime hedefe 2 adım uzak; değiştirdiğin harf hedefle aynı yerde." (`GuideStep` sınıflandırması: doğru yerde hedef harfini koymak / ara basamak.)
- Üretici: başlangıçtan BFS ile mesafesi tam seviye aralığında olan hedefleri bulur, `seed` ile seçer; aynı bileşende olma garantisi.

**Riskler.** Seyrek diller (DE, Türkçe 5 harf) grafikte kopuk olabilir: dil başına bileşen boyutu ve mesafe dağılımı ölçülür; yetmeyen dilde seviye aralığı daraltılır.

## 3. Açı Tahmini (`anglesense`) + puan sonucu altyapısı

**Önce altyapı (bu oyunla birlikte, 4 ve 6 yeniden kullanır).**
- `ScoredSeriesRound`: N tur (5), her turun puanı 0-100, sonuç = toplam. Seri kuralı Flaş Izgara gibi bir sayfa = bir seri, ama **kaybetme yok**; her tur puan verir.
- Sonuç ekranı: toplam / 500 ve tur başına hata ("3 derece fark"). Reel için paylaşılabilir kart.
- **Sıralama:** puan yüksek iyi. **Önce bak:** `get_game_leaderboard` (migration `20261124090000_endless_boards.sql`) "rounds" gibi yüksek-iyi türü zaten destekliyorsa puan o türle saklanır ve sunucu değişikliği olmaz; desteklemiyorsa küçük bir migration gerekir (kullanıcı uygulamalı).
- Kayıt: tur cevapları `guesses`/`answer` sınırına (256 karakter) sığmalı.

**Oyun.** Bir açı gösterilir (iki ışın, tepe noktası); kullanıcı ikinci bir boş tepede kolu döndürüp aynı açıyı kurar. Puan = hata derecesine bağlı sürekli fonksiyon (ör. `100 * max(0, 1 - hata/30)`, cihazda ayarlanır).
- Kolay: açı 15 derecenin katı, hedef görünür kalır. Orta: serbest açı, 2 sn gösterilir. Zor: 0,7 sn gösterilir, kaybolur.
- Hafıza gerektirdiği için **Başla düğmesi**, desen oyundan kayıp dönünce yeniden gösterilmez.
- **İpucu yok (bilerek karar):** çözücü yok, "neden" anlatılacak bir çıkarım yok. Rehberdeki "neden anlatılamayan oyun" maddesi gibi `decisions.md`'ye yazılır. Nasıl oynanır'da bir kart "90 derece ve 45 derece ile kıyasla" tekniğini öğretir.
- Erişilebilirlik: kolu klavye/ekran okuyucuyla 1 derece adımla ayarlama, canlı bölgede açı değeri.

## 4. Kaç Tane? (`dotcount`)

Noktalar kısa süre görünür (Kolay 3 sn, 10-20 nokta; Zor 0,5 sn, 40-80), sonra kaybolur; sayı girilir (sayı seçme düzeni: numpad, bölüm 8). Puan = göreli hata (`|tahmin-gerçek|/gerçek`). 5 tur. Noktalar `seed`'ten, örtüşmesiz yerleşim. İpucu yok (karar notu). Başla düğmesi.

## 5. Ortak Konu (`commontopic`) — KALDIRILDI (2026-12-04)

Kodlandı, cihazda denendi ve kaldırıldı: katalogda her kelime tek konuda olduğu için ilk kelime cevabı veriyor, yanlış seçmenin anlamı kalmıyor. Yeniden yapılacaksa kelimelerin birden çok konuya uyabildiği yeni bir veri gerekir.

**Oyun.** Konu Grupları kataloğundan bir konunun kelimeleri **sırayla açılır** (1. kelime, 2. ...); hangi konu olduğunu çoktan seçmeli bul. Yanlış seçim seçeneği eler ve sonraki kelimeyi açar. Sonuç = açılan kelime sayısı (az iyi), kaybetme yok.

**Kararlar ve riskler.**
- Kaynak `TopicGroupsData` (her dilde 41 konu, ekleme-yalnız katalog). Seçenek sayısı 6.
- Kelimeler yanlış seçeneklerin konusuna da uyuyorsa belirsizlik: üretici, açılan kelimelerin **yalnız doğru konuya ait olduğunu** katalogdan doğrular. Çok konuya giren kelimeler elenir.
- 41 konu x kelime sırası sınırlı çeşitlilik verir. İlk ölçüm: konu başına kelime sayısı yeterli mi? Yetmezse konu eklenir (katalog append-only) ya da oyun ertelenir.
- İpucu: bir seçeneği ele, neden "bu konuyla ilgisiz kelime _ var" (Konu Grupları gibi kendi ipucunu açıklayan oyun sınıfı, ya da tek seçenek eleme).

## 6. Doluluk (`fillratio`) — KODLANDI (2026-12-04), cihaz denemesi bekliyor

Bir şeklin (çubuk, daire dilimi, kap) yüzde kaçının dolu olduğu kaydırıcıyla tahmin edilir. Seviyeye göre şekil çeşidi (Kolay çubuk, Zor ızgaradaki dağınık noktaların oranı). 5 tur, puan = yüzde puan hatası. İpucu yok. Başla düğmesi gerekmez (şekil ekranda kalır).

## 7. Kelime Avı (`wordhunt`, plandaki adı Kelime Yılanı) — KODLANDI (2026-12-04), cihaz denemesi bekliyor

**Yapılan (kullanıcı onayıyla, ölçüm seçeneği a):** küçük ızgaralar (Kolay 20/25, Orta 30/36, Zor 36/42 hücre; Zor = zor konular + en az 5 kelime), yanlış yollar görünmez "deneme" sayacında, ß ayrı harf, ad Kelime Avı. Süper kelime yapılmadı. Ayrıntı docs/decisions.md "Kelime Avı". Aşağıdaki metin özgün plandır.


**Oyun (Strands'ten esinlenir, yalnız arama kelimesi).** Harf ızgarası (6x8 gibi) ve bir **tema ipucu** ("Meyveler" gibi). Temaya uyan gizli kelimeler ızgaraya **boşluk kalmadan** yerleştirilmiş: her kelime yan yana, üst alta ya da çapraz komşu harflerden geçen bir yol. Oyuncu parmağını harflerin üstünde sürükleyerek bir yol çizer; yol temaya uyan bir kelimeyi yazıyorsa kelime kalıcı renklenir, değilse geri sekmeyle kaybolur. Bütün kelimeler bulununca biter. İçlerinden biri **süper kelime** (tüm ızgarayı bir uçtan öbür uca kat eden uzun kelime) olabilir; bulmak isteğe bağlı kolaylık sağlar.

**Veri: yeni liste gerekmiyor, Konu Grupları kataloğu kullanılır.** Her dilde 41 konu zaten var (13 kolay, 18 orta, 10 zor; kelimeler en çok ~9 harf, o dilin kültürüne göre yazılmış, ekleme-yalnız katalog). Tema = konunun adı, kelimeler = konunun kelimeleri. Ortak Konu'nun düştüğü yer burası değil: orada tema gizliydi ve ilk kelime cevabı veriyordu; burada tema açıkça yazılı ve zorluk kelimeyi ızgarada **bulmakta**.

**Kararlar (öneri).**
- **Kabul kuralı:** yalnız temanın kelimeleri sayılır (geçerli-kelime listesi gerekmez). Kelime, ızgarada bulunduğu **herhangi bir yoldan** kabul edilir; yol üreticinin yerleştirdiğiyle aynı olmak zorunda değil. Bitiş = tüm tema kelimeleri bulundu (her hücrenin kullanılması şart değil; yoksa ikinci bir yolla yazılabilen kelime oyuncuyu kilitler).
- **Kaybetme yok, hamle sınırı yok.** Sonuç = süre (az iyi), "sayfa süresi" kuralıyla (`onShown/onHidden`); ipucu kullanımı `assisted` sayılır. Yanlış yol ceza değil, yalnız sayaçta görünmez bir "deneme" olarak tutulabilir (karar: tutulsun mu).
- **Üretici (saf, tohumdan):** konudan 5-8 kelime seçer (uzunlukların toplamı = ızgara hücre sayısı), kelimeleri **ızgarayı tam kaplayan** yollar olarak yerleştirir (rastgele yılan yerleştirme + geri izleme; takılırsa farklı sıra/kelime kümesi). Süper kelime = en uzun kelime, mümkünse iki karşı kenarı birleştirir. Üretim arka planda koşar, Zor ≤ 1-2 sn.
- **Seviye (`GameLevels`):** Kolay 5x5 ve 4-5 kelime (kolay konular), Orta 6x6 ve 5-6 kelime, Zor 6x8 ve 7-8 kelime (zor konular, daha uzun kelimeler, çok çapraz yol). Kesin boyut ve kelime sayıları ölçümden sonra.
- **Aynı harfli komşu kelimeler:** ızgarada temaya uyan ama üreticinin yerleştirmediği ikinci bir kelime kaza ile oluşabilir. Üretici bunu denetler: temanın katalogdaki her kelimesi için ızgarada başka bir yol var mı bakar; varsa ya kabul edilir ya (daha basit) o ızgara reddedilir. Böylece "bulunabilen ama yerleştirilmemiş kelime" belirsizliği kalmaz.
- **İpucu (ne + neden):** "Bu kelime _ harfiyle başlıyor ve temaya uyuyor" ya da ilk harfi yanıp söner; neden: "Bu harf başka hiçbir kelimenin yolu üstünde değil" (köşe/uç hücre ipucu) ya da "Şu harfler yalnız bu kelimeye yetiyor". Çözücü gerçekte ızgaranın bölümünü bildiği için ipucu kesin doğru olur; rastgele kısmi bulma durumlarıyla `GuideReasonsTest`'te sınanır.
- **Girdi ve erişilebilirlik:** parmakla sürükleme; her harf hücresi ekran okuyucuda tek tek seçilebilir ("harf, satır 2 sütun 3") ve dokunarak kelime kurma (sırayla hücreye dokun, Tamam) alternatifi şart. Hareketi azalt açıkken kelime bulununca renk geçişi sabit. Küçük ekran 360x600 + 1,5x yazıda 6x8 ızgara hücreleri en az 40 dp kalmalı (gerekirse Zor ızgara 6x7).
- **Kayıt:** yarım oyun = bulunan kelimelerin listesi (kelime sırası + yol, ya da yalnız kelime dizini, yol üretimden yeniden bulunur). `answer` tohum + seviye + dil + konu numarası (en çok 32 karakter sınırı).
- **Sıralama:** süre türü (az iyi), mevcut zaman tabloları; yeni migration gerekmeyebilir (ilk iş: `20261121090000_game_boards_all_games.sql` yeni kimlik kabul ediyor mu bak).
- **7 dil, ilk günden.** Her dilin katalog kelimeleri kendi alfabesinde; TR'de i/İ, ı/I ayrı harf (`Language.alphabet`). Almanca'da ß ve çift harfler ızgarada tek hücre olmalı mı kararı: öneri, ß tek hücre değil "SS" yazılmasın diye ızgarada ß ayrı harf kalsın.

**Riskler ve ilk iş (kod yazmadan önce ölçülür).**
1. Konu başına kelime sayısı ve uzunluk dağılımı: her dilde her konudan, toplam hücre sayısını tutturacak kelime kümesi çıkıyor mu? (Kısa ya da az kelimeli konular ızgarayı dolduramaz; o konular o seviyeden dışlanır, sessizce atlanmaz, sayı raporlanır.)
2. Boşluksuz yerleştirme başarı oranı ve süresi (7 dil, 3 seviye, 1000 tohum): geri izleme yeterli mi, Zor'da süre sınırı aşılıyor mu?
3. "Başka yol" kontrolünün reddetme oranı: çok ızgara reddediliyorsa kabul kuralı ya da üretici gevşetilir.
4. Parmakla 8 sütunluk ızgarada çapraz yol çizmek küçük ekranda zor; hücrelerin dokunma alanı ve sürüklemede komşu hücreye geçiş eşiği cihazda ayarlanır (cihaz denemesi şart).

**Ölçüm sonucu (2026-12-04, `WordSnakeFeasibilityTest`, çıktı `shared/build/wordsnake-measure.txt`).** Kod: tohumdan rastgele yılan yerleştirme + boş bölge boyu denetimi ile budama; her (dil, ızgara boyu, konu) için en çok 3 kelime kümesi denendi.
- **Yerleştirme sorun değil:** denenen 1.700'e yakın kümenin tamamı yerleşti; ortalama süre 0-26 ms, en kötü 68 ms. Riskli madde 2 kapandı.
- **Asıl sınır veri:** konularda yalnız **6-7 kelime** var (ortalama ~6 harf), yani bir konudan toplanabilecek en çok hücre ~38-42. Izgara alanını tam tutturan kelime kümesi bulunabilen konu sayısı (39-41 konudan, 7 dilde alt-üst aralık): 4x5 (20) 35-40; 5x5 (25) 28-38; 5x6 (30) 21-33; 6x6 (36) 11-22; 6x7 (42) 2-11; **6x8 (48) 1-4**. Plandaki **Zor 6x8 mümkün değil**; 6x6 ve 6x7 ancak dar bir konu havuzuyla.
- **Kabul edilmeyen kelimenin ızgarada kendiliğinden çıkması nadir:** yerleştirilmeyen konu kelimelerinin %0-3'ü (EN 6/291, ES 10/379, FR 3/376); ızgarayı reddetmek yeterli, ek mantık gerekmiyor. Risk 3 kapandı.
- **Risk 1 (veri) açık:** seçenekler (karar bekliyor): (a) Kolay 4x5/5x5, Orta 5x6, Zor 6x6/6x7 ile yetin; (b) hücre sayısını konunun alt kümesine göre değiştir, ızgara boyu seviye içinde değişsin (örn. Orta 5x6 ya da 6x5); (c) Zor için konulara ek kelime yazılır (katalog ekleme-yalnız, sona eklenir; 7 dilde elle yazım).
- Risk 4 (parmakla sürükleme) hâlâ cihazda denenecek.

**Bitti sayılır:** 7 dilde üretim ve boşluksuz yerleşim testi (seviye başına oran ve süre ölçümü belgelenir), başka-yol denetimi testi, kabul kuralı ve bitiş testi, kayıt/geri kurma testi, ipucu testi, sayfa + nasıl oynanır (oyunun kendi ızgarasıyla) + PNG, arama kelimeleri, istatistik satırı, `decisions.md` notu, cihaz denemesi TR ve EN, küçük ekran.

## 8. Nereye Çıkacak (`exitpath`) — KABUL EDİLDİ (2026-12-05), cihazda denendi

Plandaki "sonra" satırından. Biçim, dört biçimin yan yana denendiği bir HTML prototiple seçildi (sonra silindi): sekmeli engeller. Kurallar ve nedenler `decisions.md` "Nereye Çıkacak". Telefon bağlı değildi, kurulum yapılmadı.

## Elenenler ve nedenleri (3 Aralık 2026 raporu)

- **GeoGuessr:** sokak görüntüsü, Google şartları. **The Mini:** ipucu veritabanı; 16x16 bulmaca bilerek kaldırılmıştı. **Krillion ve Noillirk:** kalabalıktan toplanmış cevap verisi gerekiyor. **Factle ve Top5:** sıralama verisinin doğruluğu ve güncelliği, iki dilde içerik yükü. **Priceless:** tam eşleşme bulunamadı, fiyat ve görsel verisi. **The Letter Loop, Circuits, Orbits:** doğrulanamadı; kullanıcı tarif ederse yeniden bakılır.
- **Ritim (Perceptle):** cihaz ses gecikmesi puanı haksız yapar, sağır kullanıcı için ayrı çözüm gerekir; şimdilik yok.
- **Sonra:** Kelime Yılanı (ızgarayı boşluksuz doldurma zor), Nereye Çıkacak (animasyon + hareketi azalt alternatifi), Harita Avı (telifsiz harita + yer listesi gerekir).

## Yayın

1.2 şu an incelemede (iOS) ve Android Play kapalı testi bitince çıkacak. Bu oyunlar **1.3** olarak ayrı bir sürüme girer; sürümü oyunlar bittikçe değil, 3-4 oyun biriktiğinde çıkarmak öneri (karar kullanıcıda). Oyunlar bu belgedeki sırayla kodlanır; her biri cihazda denenip "devam" denmeden sonrakine geçilmez.

## Açık sorular

1. Önerilen adlar uygun mu (Harf Takası, Kelime Merdiveni, Açı Tahmini, Kaç Tane?, Ortak Konu, Doluluk)?
2. Harf Takası'nda kaybetme yok, takas sayısı sonuç: uygun mu (alternatif: Waffle gibi hamle sınırı)?
3. Perceptle oyunlarında ipucu olmaması uygun mu?
4. Sıralama: puan oyunları için ayrı bir sıralama türü kabul mü (sunucu desteği önce kontrol edilir)?

## 9. Harita oyunları: Ülkeyi Bul (`findcountry`) ve Hangi Ülke (`whichcountry`) — PLAN (2026-12-05)

Plandaki "Harita Avı" yerine iki ayrı oyun. Kullanıcı kararları: **doğru ya da yanlış, yakınlık puanı yok**; sorulan yerler tartışmalı sınırlar olmadan, tartışmalı yerler komşu olarak sade çizilir; seri = 5 soru, doğru 100 puan (puan sonucu, `RankKind.Points`).

**Veri (araştırıldı, kuruldu).** Natural Earth (kamu malı, [şartlar](https://www.naturalearthdata.com/about/terms-of-use/)): 1:50m ülkeler + küçük ülkeler (< 5000 km²) için 1:10m. `tools/maps/build_world.py` sadeleştirip tek metin dosyasına çevirir: `shared/src/commonMain/composeResources/files/map/world.txt` (~320 KB, 236 ülke, 22 bin nokta). Her ülke için 7 dilde ad (Wikidata CC0), kıta, alan, nüfus, sınır kutusu. 193 ülke sorulabilir (`P`), diğerleri yalnız komşu (`B`: Kosova, İsrail, Filistin, Batı Sahra, Tayvan, Kuzey Kıbrıs, Grönland, bağımlı bölgeler). 176'sı tek başına tanınan silüet (`S=1`): mikro devletler (Vatikan, Monako, San Marino...) ve dağınık atol ülkeleri (Kiribati, Maldivler, Marshall, Seyşeller...) Hangi Ülke'de sorulmaz. Uzak adalar (Fransız Guyanası, Svalbard, Galápagos, Kanarya, Hawaii) ayıklandı; tarih çizgisini aşan ülkeler (Rusya, Fiji) tek parça. Çizim: ülkenin merkezine göre Lambert eşit alan izdüşümü.

**Dünya tek ekranda çizilmez:** 360 dp genişlikte 1 derece ≈ 1 dp. Ülkeyi Bul **kıta penceresinde** oynanır; küçük ülkeler için soru sırasında hedefin çevresine otomatik yakınlaştırılmış pencere (kullanıcı yakınlaştırmaz).

**Ülkeyi Bul.** Ülke adı yazılır, haritadaki ülkeye dokunulur. Doğru ya da yanlış. Seviye boyuta ve yakınlığa göre: Kolay büyük ülkeler (≥ 100 bin km²) kıta haritasında; Orta orta boy; Zor küçükler, otomatik yakınlaştırılmış pencerede.

**Hangi Ülke.** Ekranda ülke tek başına (çevresinde hiçbir komşu yok), dört şık, "Bu hangi ülke?". Yanlış şıklar aynı kıtadan.

Sıra: önce Ülkeyi Bul (ortak harita altyapısıyla), cihazda denendikten sonra Hangi Ülke.
