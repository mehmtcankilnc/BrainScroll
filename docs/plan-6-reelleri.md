# Plan 6 oyunlarının reel sahneleri: üretim planı ve son durum

Yazıldı: 5 Aralık 2026. 15 Aralık 2026'da Başkenti Bul eklenerek **10 oyuna** güncellendi (1.3'te uygulamada 47 akış oyunu + günün bulmacası = 48). **16 Aralık 2026'da üretim bitti**: on oyunun hepsi için videolar, kapaklar ve tracker satırları hazır; yayın 1.3 iki mağazada da çıkana kadar bekliyor (bölüm 6). Genel strateji, hook aileleri, ses ve yerleşim kuralları [oyun-reelleri-plan.md](oyun-reelleri-plan.md), adım adım üretim [reels-uretim-rehberi.md](reels-uretim-rehberi.md) içinde; burası yalnızca **10 yeni oyunun** işini, kararlarını ve bitmiş durumunu söyler.

## 1. Kapsam ve son durum

| # | Oyun | Kimlik | Sonuç türü | Seviye ve seçilen tahta | Tracker günleri |
|---|---|---|---|---|---|
| 1 | Nereye Çıkacak | `exitpath` | puan (500 üzerinden) | Zor, seed 7 | 126 / 136 / 146 |
| 2 | Ülkeyi Bul | `findcountry` | puan | Orta, seed 16178: Guatemala, Vietnam, Iraq, Egypt, Germany (20 bin tohum taranıp seçildi: 5 ülkenin hepsinin 2+ kara komşusu var, yalnız ada yok) | 127 / 137 / 147 |
| 3 | Hangi Ülke | `whichcountry` | puan | Orta, seed 1128: Croatia, Portugal, Bangladesh, Nepal, Greece | 128 / 138 / 148 |
| 4 | Başkenti Bul | `findcapital` | puan | Orta, seed 1059: New Zealand, Greece, Croatia, Austria, United Kingdom | 129 / 139 / 149 |
| 5 | Harf Takası | `letterswap` | süre | Kolay, EN seed 55 (SHEET, ABUSE, PULSE, SWAMP, EQUAL, THEME), TR seed 36 (KASIM, YATAY, TENİS, KAYIT, SÜTUN, MAYIS), 7 takas | 130 / 140 / 150 |
| 6 | Kelime Merdiveni | `wordladder` | süre | Orta, 4 adım: EN seed 18 (FLOOR > FLOOD > BLOOD > BLOND > BLIND), TR seed 210 (ÇİÇEK > ÇİLEK > BİLEK > BİLET > JİLET) | 131 / 141 / 151 |
| 7 | Kelime Avı | `wordhunt` | süre | Orta, 4 kelime: EN seed 13 (Planets: VENUS, SATURN, JUPITER, MERCURY), TR seed 14 (Tatlılar: BAKLAVA, SÜTLAÇ, KADAYIF, LOKUM) | 132 / 142 / 152 |
| 8 | Açı Tahmini | `anglesense` | puan | Orta, seed 13: 21°, 48°, 84°, 123°, 68°; tahmin farkları 5-2-9-0-4 = 433 / 500 | 133 / 143 / 153 |
| 9 | Doluluk | `fillratio` | puan | Orta, seed 0: çubuk 26, pasta 69, bardak 29, çubuk 77, bardak 33; tahmin farkları 3-1-6-0-2 = 400 / 500 | 134 / 144 / 154 |
| 10 | Kaç Tane? | `dotcount` | puan | Orta, seed 4: 37, 29, 34, 26, 39 nokta; tahminler 34, 31, 34, 22, 36 = 406 / 500 | 135 / 145 / 155 |

Üretilenler: **30 video konusu**, her biri EN uzun, EN kısa, TR uzun, TR kısa (120 video), 20 kapak (EN ve TR), tracker turu 5'te **60 satır** (her oyun 3 hook x Instagram + TikTok), 20 sesli İngilizce uzun kesim.

Yeniden üretim: `node play.mjs <kimlik> --hook=N --cut=long|short [--lang=tr] [--sound=S2]`. Seed, `play.mjs` içindeki oyun bloğunda varsayılandır; `--seed=` ile değiştirilir.

## 2. Tahtalar uygulamanın kendi kodundan dökülür

Eski sahneler çözücüyü ve üreticiyi JavaScript'e taşıyarak kuruldu. Bu on oyunda taşımak pahalı ve hataya açık olduğu için **tahta uygulamanın gerçek kodundan dökülür**: `shared/src/jvmTest/kotlin/com/mehmtcan/brainscroll/reels/ReelDumpTest.kt` (yalnızca `GENERATE_REEL_DATA=1` ile çalışır) seçilen tohumun tahtasını `tools/reels/data/` altına yazar, JS sahnesi bunu **oynatır**. Tahta, çözüm ve puan uygulamanın gerçek çıktısıdır; JS yalnızca çizim ve zamanlamadır.

Çalıştırma: `GENERATE_REEL_DATA=1 <ORTAM> ./gradlew :shared:jvmTest --rerun --tests "*ReelDumpTest.<işlev>" -q` (`--rerun` şart, yoksa test önbellekten atlanır).

| Oyun | Döküm işlevi (ortam değişkenleri) | Dosya | Sahne (`play.html`) |
|---|---|---|---|
| exitpath | `exitPath` | `exitpath.json` | `exitScene` |
| findcountry | `findCountry`, `findCountryScan` | `findcountry.json` | `findScene` |
| whichcountry, findcapital | `whichCountry`, `whichCountryScan` (`WHICH_CAPITAL=1` başkent) | `whichcountry.json`, `whichcapital.json` | `whichScene` (findcapital aynı sahneyi `capital` bayrağıyla kullanır) |
| letterswap | `letterSwap` (`LS_LANGS`, `LS_LEVELS`, `LS_SEEDS`, `LS_SCAN`, `LS_OUT`) | `letterswap-en.json`, `-tr.json` | `swapScene` |
| wordladder | `wordLadder` (`WL_*`) | `wordladder-en.json`, `-tr.json` | `ladderScene` |
| wordhunt | `wordHunt` (`WH_*`) | `wordhunt-en.json`, `-tr.json` | `huntScene` |
| anglesense | `angleSense` (`AN_LEVELS`, `AN_SEEDS`, `AN_SCAN`, `AN_OUT`) | `anglesense.json` | `angleScene` |
| fillratio | `fillRatio` (`FR_*`) | `fillratio.json` | `fillScene` |
| dotcount | `dotCount` (`DC_*`) | `dotcount.json` | `dotScene` |

Kelime oyunlarında (Harf Takası, Kelime Merdiveni, Kelime Avı) Türkçe videoda tahta da Türkçedir, çünkü uygulama tahtayı dile göre üretir. Harita ve sayı oyunlarında tahta dilden bağımsızdır, yalnız metinler çevrilir.

**Tahmin edilen oyunlarda (Açı Tahmini, Doluluk, Kaç Tane?)** tahta uygulamanın gerçek dökümüdür, ama oyuncunun tahmini videoya özel yazılmış bir değerdir (kullanıcının seçtiği sapmalarla); puanı uygulamanın formülüyle hesaplanır (`AngleScore`, `FillScore`, `DotScore`), yani gösterilen puan oyunun gerçek puanıdır.

## 3. Sabit kararlar (son hâli)

- **Seviye:** Nereye Çıkacak Zor; harita oyunları, Kelime Merdiveni, Kelime Avı, Açı Tahmini, Doluluk ve Kaç Tane? **Orta**; Harf Takası **Kolay**. (İlk taslakta hepsi Zor yazıyordu; Zor haritada ülkeler küçük adalara düşüyor, 9:16 çerçevede okunmuyor, okunurluk `stills` ile bakılarak seçildi.)
- Düz kartlar, oyunun kendi dünya rengi, 1080x1920, 30 fps, ortak güvenli yerleşim (`play.html` `:root`).
- **Ses:** İlk taslakta "yalnız S0" yazıyordu, **16 Aralık kararıyla değişti**: Instagram/YouTube uzun kesimin Hook 1 ve Hook 2'si **sesli (S2)**, Hook 3, bütün kısa kesimler ve bütün Türkçe videolar **sessiz** (bölüm 8).
- Dil: Instagram EN, TikTok TR (`--lang=tr`), YouTube Shorts = Instagram'ın EN videosu.
- Her hook için `short` ve `long` kesim, her oyun için EN ve TR **kapak** (`covers-all.mjs`).
- Hook en çok 8 kelime, sessiz izlenince anlaşılır, kanıtsız oran yok. Hook'taki her sayı gerçek tahtayla aynı.
- **Cevap, dokunuştan önce sızmaz:** bir soru cevabı önceden vermemeli (Ülkeyi Bul'da yalnız ada cevabı, seed 7, bu yüzden reddedildi); Açı Tahmini'nde hedef açı, kol çevrilirken gizli.
- Yayınlanmış (`yayınlandı`) tracker satırlarına dokunulmaz; her tracker yazımından önce `data/data.json` yedeği (`data.before-plan6-*.json`).

## 4. Hook'lar (uygulanan hâli)

Aile harfleri: C meydan okuma, T tatmin, I imkânsız/wait, S sayı. Hook 1 hep C (somut sayı ya da süre); aynı oyunun üç hook'u aynı gün gitmez. Genel K hook'ları (veri zayıf çıktığı için) bu on oyunda kullanılmadı; veri notu `oyun-reelleri-plan.md` içinde.

| Oyun | Hook 1 | Hook 2 | Hook 3 |
|---|---|---|---|
| Nereye Çıkacak | C: Follow the ball. Pick 1 of 5 holes. | T: Which hole will it leave from? | I: One bounce changes everything. |
| Ülkeyi Bul | C: Find 5 countries. No hints. | T: Tap. Green. Next country. | S: 5 countries. Can you find all? |
| Hangi Ülke | C: Name it from its shape alone. | T: Watch the hints remove names. | S: 4 names. Only 1 is right. |
| Başkenti Bul | C: Name its capital. Shape only. | T: A hint names the country. | S: 4 capitals. Only 1 fits. |
| Harf Takası | C: Solve it in 7 swaps. | T: Swap letters. Six words appear. | I: Wait, those are all words? |
| Kelime Merdiveni | C: Reach it in 4 steps. | T: Watch the ladder build. | I: Change one letter at a time. |
| Kelime Avı | C: Find all 4 words. | T: Trace the hidden words. | I: They are all in this grid. |
| Açı Tahmini | C: Guess 5 angles. No protractor. | I: Is it 30 degrees? Check. (*) | T: Watch the real angle open up. |
| Doluluk | C: 5 pictures. How full is each? | I: Off by only 3 percent. | T: Watch it fill. Was your guess right? |
| Kaç Tane? | C: Count the dots. 1.5 seconds. | I: Wait, how many were there? | T: Count. Then see the real number. |

(*) Taslakta "Is it 60 degrees? Check." idi; seçilen seride 60° yok, ilk açı 21° olduğu için "30 degrees" yazıldı (ilk turun sonunda gerçek 21° görünüyor). Hook'taki `{n}` sayıları dökümden okundu: Harf Takası 7 takas, Kelime Merdiveni 4 adım, Kelime Avı 4 kelime, Doluluk ilk resmin 3 puan farkı, Kaç Tane? gösterim süresi 1,5 sn.

Türkçe hook'lar `tr-caps.mjs` içinde, doğal Türkçe yazıldı (ör. Açı Tahmini "iletki yok", "hepsi kelime mi", ayrı TR altyazı akışları). Kelime oyunları ve sayı oyunları kendi TR altyazısını `timeline.lang = lang` ile kurar.

## 5. Üretim akışı (uygulanan)

Sıra: Nereye Çıkacak, Ülkeyi Bul, Hangi Ülke, Başkenti Bul, Harf Takası, Kelime Merdiveni, Kelime Avı, Açı Tahmini, Doluluk, Kaç Tane? Her oyun için aynı akış, **her adım kullanıcı onayından geçti:**

1. Adaylar: tahtalar dökülür, 5-6 aday görselle sunulur, kullanıcı seed'i (ve tahmin oyunlarında sapmaları) seçer.
2. Sahne (`play.html`), 3 hook'lu `play.mjs` bloğu, `tr-caps.mjs`, `HOOKED` listesi ve `sceneMap` kaydı. İlk teslim: Hook 1 EN uzun, EN kısa, TR kısa ve Hook 2 EN uzun.
3. Onay sonrası Hook 3 ve TR uzun yan dosyalar.
4. **Sesli sürümler için ikinci onay** (karakter sayısı ve tahmini kredi gösterilir), sonra Hook 1 ve Hook 2 sesli uzun kesim ve yalnız ses mp3'leri.
5. Kapaklar: `REELS_DUMP=1 node play.mjs <oyun> stills --hook=1 --cut=long`, sonra `CIDX=2 node covers-all.mjs <oyun> --force` (önizleme `out/cv/preview_<oyun>_en|tr.png`).
6. Tracker satırları metin olarak gösterilir, "Yaz" denince `cd tools/reels-tracker && node add-plan6.mjs --write` (varsayılan kuru çalıştırma, `SHOW=1` metni basar; her yazımda yedek; mevcut kimliklere dokunmaz). Oyunlar `games.mjs` içinde `PLAN6_GAMES`, Türkçe metinler `tr-tracker-data.mjs`. Yazımdan sonra tracker (`baslat.bat`) yeniden başlatılır.
7. Proje hafıza notuna ilerleme satırı.

Render ortamı (bash): `export CHROMIUM_PATH="C:/Users/mehmt/AppData/Local/ms-playwright/chromium_headless_shell-1248/chrome-headless-shell-win64/chrome-headless-shell.exe" ELEVENLABS_CACHE_ONLY=1`. `CACHE_ONLY` ses önbelleğinde olmayan cümlede `CACHE_MISS` fırlatır; yalnızca ikinci onaydan sonra `unset ELEVENLABS_CACHE_ONLY` yapılır.

## 6. Yayın bağımlılığı (önemli)

Bu on oyun **1.3 ile çıkıyor**, mağazadaki 1.2'de yok. 1.3 iOS ve Android'de aynı gün yayınlanacak. Reeller App Store sayfasına "Get" diye yönlendirdiği için bu videolar **1.3 iki mağazada da yayınlanana kadar yayınlanmaz**. Tracker satırları (tur 5, günler 126-155) "hazır" durumda; yayın günü 1.3'ün iki mağazada çıktığı güne göre belirlenir, eski takvim sırası bozulmaz.

## 7. Kararlar (2026-12-15 ve 2026-12-16, kullanıcı)

1. **Takvim:** yeni 30 video **sonda ayrı bir tur** (tur 5). Eski sıra bozulmaz.
2. **Harita oyunları seviyesi:** Orta (komşuları görünen bölge, `stills`'e bakılarak).
3. **Tohumlar:** her oyun için adaylar görselle sunuldu, seçimi kullanıcı yaptı (bölüm 1).
4. **Başlangıç oyunu:** Nereye Çıkacak; ortak altyapı onunla kuruldu.
5. **Kesim kuralı:** çoklu-tur oyunlarda kısa kesim (TikTok) **ilk 3 soruyu** sorar ve uygulamanın sonuç kartı olmadan biter ("N points. 3 ... down. Can you ...?"); uzun kesim (Instagram) 5 soruyu ve uygulamanın sonuç kartını gösterir. Tek tahtalı oyunlarda (Harf Takası, Kelime Merdiveni, Kelime Avı) tahta bütünüyle oynanır, kısa kesim yalnızca %15 hızlıdır (yaklaşık 17-21 sn).
6. **Süre:** kısa kesimler 17-23 sn, uzun kesimler 20-39 sn (sesli sürümler hook ve sonuç sesi kadar uzun). Açı Tahmini ve Kaç Tane? uzun kesimleri plan aralığının (22-30) üstünde (35-39 sn), kullanıcı kabul etti.
7. **Nereye Çıkacak son altyazı düzeltmesi (2026-12-16):** uzun kesimlerin son altyazısı "Beat my time." yazıyordu, oyun puan oyunu ve ses "score" diyordu; "N points. Out of 500. Beat my score." (TR: "N puan. 500 üzerinden. Puanımı geç.") yapıldı, sekiz video yeniden çizildi (EN sesli uzun Hook 1 ve 2, EN sessiz uzun Hook 1, 2 ve 3, TR uzun Hook 1, 2 ve 3).
8. **Tracker'a elle izlenme girişi:** Pipes, Fruit ve Hanoi TikTok izlenmeleri girilmeyecek (kullanıcı kararı).

## 8. Sesli (S2) sürümler (karar 2026-12-16, uygulanmış hâli)

Yalnızca **İngilizce, Instagram/YouTube uzun kesim**; Türkçe (TikTok) hep sessiz. **Her oyunun Hook 1 ve Hook 2'si sesli, Hook 3 sessiz** (20 sesli video). İlk taslak "Hook 1 + T hook" diyordu; hook sırası değiştiği için Hook 1 (C) ve Hook 2 sesli yapıldı.

- **Ses:** Jessica (`cgSgspJ2msm6clMCkdW9`, `eleven_multilingual_v2`), ikinci ElevenLabs hesabı (Starter). Anahtar yalnızca `tools/reels/.elevenlabs-key` içinde (gitignore'da); sohbette, komutta ya da commit'te asla yazılmaz.
- **Sonuç cümlesi** iki ortak cümle, önbellekten yeniden kullanılır ve `slowVoiceLine` ile %82 yavaşlatılır (ücretsiz, ffmpeg): süre oyunlarında (Harf Takası, Kelime Merdiveni, Kelime Avı) "I bet you can't beat my time.", diğer 7 oyunda "I bet you can't beat my score." Kapanış cümlesi "BrainScroll. Brain games of every kind. One feed." önbellekte.
- **Her üretimden önce** karakter sayısı ve tahmini kredi gösterilir, kullanıcının **ikinci açık onayı** alınır; önbellekte olan cümle yeniden üretilmez. Sayaç gönderilen karakterin yaklaşık %40-45'ini düşer.
- **Kredi:** 2026-12-16 itibarıyla **1.420 kredi kaldı**, 6 Ocak 2027'de yenilenir (başlangıç 1.662, bu on oyunun sesleri yaklaşık 240 kredi harcadı).
- **Ses bilgisi:** ElevenLabs "its" kelimesinin "s"sini "sh/c" önünde yutuyor; metne `<break time="0.15s" />` konup önbellekteki wav 0,06 sn duraklamaya kırpıldı (Hangi Ülke ve Başkenti Bul Hook 1; yedek `out/voice-cache-backup`).
- **Yan dosyalar:** sesli videoların yanında `hook.wav`, `result.wav`, `end.wav`, `durations.json`; hook cümleleri ayrıca mp3 olarak kullanıcıya gönderilir (`out/audition5`).

## 9. Açık işler ve notlar

- **Yayın:** 1.3 iki mağazada yayınlanana kadar hiçbir tur 5 videosu paylaşılmaz (bölüm 6); yayından önce kullanıcı iOS ve Android 1.3'ün çıktığını teyit eder.
- Kullanıcı kuralları (değişmedi): her varlık (tahta, sahne, video, kapak, tracker satırı, ses üretimi) tek tek onaylanır; commit/push yok (yalnız kullanıcı isterse); TikTok Türkçe, Instagram İngilizce; mağaza görselleri tasarımcı işi gibi, tek metin rengi, yapay "pill" yok; doğal Türkçe, birebir çeviri yok.

## 10. Yayın sırası ve Play Store kartı (2026-12-17)

- **Sıra (kullanıcı kurdu):** `tools/reels-tracker/siralama.html` sayfasından 37 öğe sıralandı: 1 promo, 2 Hangi Ülke, 3 Asansör hikâyesi (yapay zeka), 4 Kelime Merdiveni, 5 Açı Tahmini, 6 Başkenti Bul, 7 Harf Takası, 8 Doluluk, 9 Ülkeyi Bul, 10 Nereye Çıkacak, 11 Kelime Avı, 12 Kaç Tane?, 13-37 eski oyunlar (Word puzzle, Mirror, Target number, Rectangles, Code Breaker, Sudoku, Fences, Minesweeper bulabilir miydin, Memory match, Tents, Sliding puzzle, Block Out, Lamps, Flash Grid, Jigsaw Sudoku, Zeros & Ones, Minesweeper, Color Sequence, Odd One Out, Greater/Less, Lone Number, Lights Out, Cube Fold, Cross Sum, Axis Sum).
- **Uygulama:** `tools/reels-tracker/apply-order.mjs` (yedek `data/data.before-order-1217.json`). Tur k = sıradaki her oyunun k. açık gönderisi; yayınlanmış 15 oyun yayın sayısını geçen turda tur sonunda gelir. 140 açık gönderi, **gün 16-155**, günde bir gönderi (Instagram + TikTok aynı gün); tur başına 37 / 51 / 51 / 1. Tanıtım gönderileri her turun başında. Yayınlanmış 30 satır yerinde.
- **Kapanış kartı:** iki pill, "Download on the App Store" ve "Get it on Google Play" (TR: "App Store'dan indir", "Google Play'den indir"), `play.html` ve `gary.html`. Tanıtım: "Search BrainScroll on the App Store" + "and on Google Play"; sesli kapanış cümlesi "BrainScroll. Search it on the App Store and Google Play." yeniden üretildi (57 karakter). Yayınlanmamış tüm videolar yeniden çiziliyor (`rebuild-all.mjs`), tracker başlık/açıklama/yorumlarında "App Store'da" yerine "App Store ve Google Play'de" (yedek `data/data.before-stores-1217.json`).
- **Tanıtım Hook 3 (2026-12-17):** ses ve yazı "Thirty-seven" / "37" idi, uygulamada 47 oyun var; "Forty-seven puzzle games. One feed. Swipe." / "47" yapıldı (yeni ses üretildi, ~44 karakter).
