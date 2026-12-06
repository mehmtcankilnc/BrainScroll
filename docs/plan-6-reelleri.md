# Plan 6 oyunlarının reel sahneleri: üretim planı

Yazıldı: 5 Aralık 2026. Taslak, onay bekliyor (kod ya da video yazılmadı). Genel strateji, hook aileleri, ses ve yerleşim kuralları [oyun-reelleri-plan.md](oyun-reelleri-plan.md), adım adım üretim [reels-uretim-rehberi.md](reels-uretim-rehberi.md) içinde; burası yalnızca **9 yeni oyunun** işini ve sırasını söyler.

## 1. Kapsam

`play.mjs` içindeki `HOOKED` listesinde bugün 41 sahne var (38 oyun planı + tanıtım ve iki "rage" varyantı). Plan 6'nın dokuz oyunu listede **yok**:

| # | Oyun | Kimlik | Sonuç türü | Görsel olarak ne var |
|---|---|---|---|---|
| 1 | Nereye Çıkacak | `exitpath` | puan (500 üzerinden) | zıplayan top, eğik çubuklar, deliklere düşüş |
| 2 | Ülkeyi Bul | `findcountry` | puan | harita, isimli ülkeyi bulup dokunma |
| 3 | Hangi Ülke | `whichcountry` | puan | tek başına şekil, dört şık, ipucuyla eleme |
| 4 | Harf Takası | `letterswap` | süre (takas sayılır) | 5x5 harf ızgarası, takaslarla kelimeler yeşillenir |
| 5 | Kelime Merdiveni | `wordladder` | süre (adım sayılır) | tek harf değişen kelime zinciri |
| 6 | Kelime Avı | `wordhunt` | süre | harf ızgarasında parmakla kelime çizme |
| 7 | Açı Tahmini | `anglesense` | puan | çizgiyle açı tahmini, gerçek açı açılır |
| 8 | Doluluk | `fillratio` | puan | kaydırıcıyla yüzde tahmini (çubuk, bardak, pasta, 100 hücre) |
| 9 | Kaç Tane? | `dotcount` | puan | kısa görünen noktaları sayma, sayı tuşları |
| 10 | Başkenti Bul | `findcapital` | puan | tek başına şekil, dört başkent adı, doğru şık yeşile döner (2026-12-06 eklendi, hook sahnesi yazılmadı) |

İş büyüklüğü: 9 oyun x 3 hook = **27 video konusu**. Her konu 4 çıktı demek (EN uzun, EN kısa, TR uzun, TR kısa) = **108 render**, 18 kapak (EN ve TR), tracker'a 27 satır.

## 2. Önce karar: tahtalar nereden gelecek

Eski sahneler çözücüyü ve üreticiyi JavaScript'e taşıyarak kuruldu. Bu dokuz oyunda taşımak pahalı ve hataya açık: kelime oyunları 7 dil için listelere, harita oyunları 320 KB'lık `world.txt` ve Lambert projeksiyonuna, açı ve doluluk puanları uygulamanın puan formülüne bağlı.

**Öneri: tahtayı uygulamanın kendi kodundan dök.** `shared/src/jvmTest/.../ReelDumpTest.kt` (yalnızca `GENERATE_REEL_DATA=1` ile çalışır, `ThumbnailPngTest` gibi) seçilen tohumun tahtasını, çözümünü ve puanlarını `tools/reels/data/<oyun>_<en|tr>.json` yazar. JS sahnesi bu dosyayı **oynatır**. Sonuç:
- Gerçeklik kuralı kendiliğinden sağlanır: tahta, çözüm, puan ve süre uygulamanın gerçek çıktısıdır (hook'taki sayılar da buradan okunur).
- Türkçe videoda tahta da Türkçedir (kelime oyunlarında TR kelime listesi, harita oyunlarında TR ülke adları). Sahne dili `--lang=tr` ile dosyayı seçer.
- JS tarafı yalnızca çizim ve zamanlamadır; yeni kural taşımaz.

Dökülecekler:

| Oyun | JSON içeriği |
|---|---|
| exitpath | 5 kutu: çubuklar, yol noktaları, doğru delik (hareket yolu hazır, JS yalnızca oynatır) |
| findcountry | 5 soru: ülke adı (EN/TR), pencere, **ekrana yansıtılmış poligonlar** (ülkeler ve komşular), dokunulan nokta |
| whichcountry | 5 soru: yansıtılmış tek ülke çizimi, dört ad, doğru şık, ipucu zinciri sırası |
| findcapital | whichcountry ile aynı döküm, dört şık ülke adı yerine başkent adı (`WhichPuzzle.label`) |
| letterswap | başlangıç ızgarası, çözüm takasları (par), hedef kelimeler |
| wordladder | başlangıç, hedef, en kısa zincir |
| wordhunt | ızgara, bulunacak kelimeler, her kelimenin yol hücreleri |
| anglesense | 5 turun gerçek açısı, oyuncu tahmini, uygulama formülüyle puan |
| fillratio | 5 resim: şekil türü, gerçek oran, tahmin, puan |
| dotcount | 5 tur: nokta konumları, sayı, tahmin, puan |

## 3. Sabit kararlar (rehberden, yeniden tartışılmaz)

- Seviye: **Zor** (haritada aşağıdaki not). Düz kartlar, oyunun kendi dünya rengi, 1080x1920, 30 fps, ortak güvenli yerleşim (`play.html` `:root`).
- Ses: **yalnız S0** (oyunun gerçek efektleri, `sfx-pack.json`). Yeni ElevenLabs konuşması **üretilmez** (`ELEVENLABS_CACHE_ONLY=1`).
- Dil: Instagram EN, TikTok TR (`--lang=tr`), YouTube Shorts = Instagram'ın EN videosu.
- Her hook için `short` ve `long` kesim, her video için EN ve TR **kapak** (`covers-all.mjs`).
- Hook en çok 8 kelime, sessiz izlenince anlaşılır, kanıtsız oran ("yalnızca %1 bulur") yok. Hook'taki her sayı gerçek çözümle aynı.
- Yayınlanmış (`yayınlandı`) tracker satırlarına dokunulmaz; her tracker yazımından önce `data/data.json` yedeği.

**Harita oyunlarında seviye notu.** Zor seviyede ülkeler küçük adalar; mobilde 9:16 çerçevede okunması zayıf olabilir. Önerim: ilk karede **Orta** düzeyi (komşuları görünen bölge) denemek, `stills` ile bakıp karar vermek. Karar kullanıcıdadır (bölüm 7).

## 4. Hook önerileri (ilk taslak, 2 haftalık veriyle yeniden yazılır)

Aile harfleri: C meydan okuma, T tatmin, K kimlik, I imkânsız/wait, P pov, S sayı. Sayılar yer tutucudur (`{n}`), videoda dökümden okunur.

| Oyun | Hook 1 | Hook 2 | Hook 3 |
|---|---|---|---|
| Nereye Çıkacak | T: Which hole will it leave from? | C: Follow the ball. Pick the hole. | I: One bounce changes everything. |
| Ülkeyi Bul | C: Find {country}. No hints. | K: Think you know your map? | T: Tap. Green. Next country. |
| Hangi Ülke | C: Name it from its shape alone. | I: Four names. One is right. | K: Geography nerds, this is yours. |
| Harf Takası | T: Swap letters. Six words appear. | C: Solve it in {n} swaps. | I: Wait, those are all words? |
| Kelime Merdiveni | C: Change one letter at a time. | T: Watch the ladder build. | K: Word ladder fans. |
| Kelime Avı | T: Trace the hidden words. | C: Find all {n} words. | I: They are all in this grid. |
| Açı Tahmini | C: Guess the angle. No protractor. | K: How good is your eye? | I: Is it 60 degrees? Check. |
| Doluluk | C: How full is it? Guess. | K: Trust your eye. | I: Off by only {n} percent. |
| Kaç Tane? | C: Count the dots. 2 seconds. | K: How fast is your eye? | I: Wait, how many were there? |

Kural: hook 2 ve 3 hook 1'den farklı aileden; aynı oyunun üç hook'u aynı gün gitmez.

## 5. Üretim sırası (öneri) ve her oyunun işi

Sıra: önce **dökümü kolay ve görsel olarak güçlü** olanlar. Kullanıcı kuralı korunur: **bir oyun, bitince dur, stills'e bak, "devam" de.**

1. Nereye Çıkacak (animasyon hazır, en tatmin edici)
2. Ülkeyi Bul
3. Hangi Ülke
4. Harf Takası
5. Kelime Merdiveni
6. Kelime Avı
7. Açı Tahmini
8. Doluluk
9. Kaç Tane?

**Önce altyapı (bir kez):** `ReelDumpTest` iskeleti ve JSON biçimi, `play.mjs` içinde dosyadan oynatan ortak yükleyici, `play.html` içinde yeni sahnelerin kayıt yeri (`sceneMap`, `HOOKED`). Bu adım tek oyunla (Nereye Çıkacak) birlikte kurulur ve sonra diğerleri yeniden kullanır.

**Her oyun için kontrol listesi** (rehber bölüm A, kısaltılmış):
1. Döküm testi (EN ve TR dosyası) ve tohum seçimi: hook'taki sayıyı kuran, görsel olarak temiz bir tahta; kayıtlı seçim `docs/oyun-reelleri-plan.md` notlarına.
2. `play.html` sahnesi: uygulamanın gerçek ölçüleri, renkleri, animasyonları, sonuç kartı (`resultCardC`).
3. `play.mjs`: `HOOKED` ve `sceneMap` kaydı, 3 hook metni ve altyazı satırları.
4. `tr-caps.mjs`: Türkçe `hooks` ve `rest` dizileri (satır sayısı EN ile aynı), gerekirse `gen-tr-strings.mjs`.
5. `play.mjs <oyun> stills --hook=1` (EN ve TR): taşma, güvenli bant, Türkçe harfler; sonra gerçek render, ffprobe.
6. Kapaklar: `covers-all.mjs <oyun>`.
7. Tracker: `games.mjs` (3 hook, `ask`, `caption`), `tr-tracker-data.mjs` (Türkçe ad, etiket, soru, 3 açıklama), `apply-tr.mjs` önce deneme, sonra `--write`.

## 6. Yayın bağımlılığı (önemli)

Bu dokuz oyun **mağazadaki 1.2'de yok**. iOS 1.2 bu oyunlar olmadan incelemeye gönderildi; Android 1.2 AAB'si ise çalışma klasöründen üretildiği için bu oyunları içeriyor. Reeller App Store sayfasına "Get" diye yönlendirdiği için bu videolar **oyunları içeren sürüm iki mağazada da yayınlanana kadar yayınlanmaz**. Üretim bundan bağımsız ilerleyebilir; takvim satırları "bekliyor" kalır.

## 7. Açık kararlar (kullanıcıya)

1. **Takvim:** yeni 27 video mevcut takvime araya mı serpiştirilsin (her turda eskilerle karışık), yoksa ayrı bir tur olarak sona mı eklensin? Önerim: sona ayrı tur (eski sıra bozulmaz), yayın günü yeni sürümün çıkışına göre.
2. **Harita oyunları seviyesi:** Zor (küçük adalar) mı, Orta mı? Önerim: ikisini de `stills` ile çizip birlikte bakalım.
3. **Dökümden gelen tohumlar:** her oyun için 2-3 aday tahta sunup seçimi sana mı bırakayım (önerim evet; "hangisi güzel" kararı görsel).
4. **Başlangıç oyunu:** Nereye Çıkacak ile başlayalım mı (altyapı onunla kurulur)?
