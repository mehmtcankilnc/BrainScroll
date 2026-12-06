# Reel planı v2: günde 1 video, her oyun için hook varyantları

Önceki sürüm (25 oyun, haftada 4 video, "Coming soon", tek hook) 2026-11-27'de yedi Twitter makalesine göre baştan yazıldı. Kaynaklar: Victor In Public (Trial Reels + hook testi), Eglitis (Trial Reels + faceless format, US hedefleme), Nicholas Calez (CTA, retention, TikTok vs Instagram), Gian (yayın öncesi dağıtım), Prajwal (ilk uygulama rehberi). ASO ve ekran görüntüsü makaleleri bu plana girmedi (mağaza sayfası işi, `docs/store-assets`).

Üretim araçları: `tools/reels/` (README orada). Yeni oyun ekleme: [yeni-oyun-ekleme-rehberi.md](yeni-oyun-ekleme-rehberi.md).

## 1. Makalelerden aldığım ana fikirler

1. **Fikir değil, hook sorun.** Victor aynı gövde, aynı metin, aynı CTA ile yalnızca ilk 2-3 saniyeyi değiştirdi: 30K izlenme ile 435K izlenme (14 kat fark). Sonuç: her oyun için tek video değil, **1 gövde + 3-5 hook**.
2. **Trial Reels (yalnızca Instagram).** Takipçi olmayanlara gösterilir, profilde görünmez, kötü video zarar vermez. Açmak için profesyonel hesapta en az 200 takipçi gerekir. Her trial yaklaşık 48 saat izlenir, kazananlar sonra ana hesaba çıkar.
3. **Uygulama ekranda ilk 3-5 saniyede olmalı** ve "uygulama içeriğin kendisi" olmalı (Eglitis: uygulamayı çıkarırsan video kalmıyorsa doğru). Bizde zaten öyle: tüm videolar gerçek oyun ekranı. Bu planın en güçlü tarafı.
4. **CTA videoyu bölmemeli.** Nicholas: CTA videonun içinde kalıcı ve küçük, kapanışta App Store sayfasının üstünü gösteren bir ekran görüntüsü. En çok iş yapan CTA yorumda ("hangi uygulama?" sorusu ve cevabı).
5. **Önce eğlendir, sonra değer ver.** İyi ses efekti, temiz kesim, enerji. TikTok daha kısa ve hızlı, Instagram daha uzun ve düzgün.
6. **Retention grafiğine bak.** Nicholas'ın iyi örneği 26 sn, kötü örneği 1 dk 1 sn. Düşüş CTA'nın olduğu saniyede başlıyorsa CTA'yı taşı ya da kısalt.
7. **Hacim ve düzen:** aynı fikrin varyantları arka arkaya yayınlanmaz, turlar halinde gider (Victor: 1.1, 2.1, 3.1, sonra 1.2, 2.2...). Başlangıç: günde 2-3 trial + 1 TikTok. Çok artırınca izlenme düşer, tatlı nokta denenerek bulunur.
8. **Karar eşikleri (Victor):** birkaç binin altında kal = fikir öldü, 15K üstü = çalışıyor, daha fazla varyasyon. Kazanan ana profile çıkar, kaybeden veri olur. Bizim hesap küçük başlayacağı için eşikleri ilk 2 haftanın medyanına göre ayarlarız (bölüm 6).
9. **Üretimi toplu yap.** Victor bir öğleden sonra 25 video, Eglitis 2-4 haftalık parti. Bizde gövdeyi bir kez render edip hook'u değiştiririz.

### Bilerek almadıklarım
- **Takipçi satın almak, fabrika ayarlı ikinci telefon, ABD proxy, çoklu hesap:** platform kurallarına aykırı ve hesabı riske atar. Yapmayacağız. Trial Reels açılmazsa 200 takipçiyi normal reellerle organik kazanırız.
- **Başka hesapla "hangi uygulama?" yorumu attırmak:** sahte etkileşim. Yerine kendi hesabımızdan sabitlenmiş yorum yazarız ("App Store'da: BrainScroll").
- **Ünlü kullanıp yüz değiştirmek, "kopya" formatlar:** bizim uygulamayla ilgisi yok.
- **Rakamlar yazarların kendi beyanı.** Eglitis'in alıntılanan bir yorumunda bile "100K izlenme = ~300 indirme" var. Oyun uygulamasında dönüşümün düşük olabileceğini varsayıyoruz, ilk ölçüm bizim verimiz olacak.

## 2. Sabit kurallar

- **Görünüm:** her videoda uygulamanın gerçek ekranı (`ui/<oyun>/*Page.kt` ölçüleri, renkleri, animasyonları), 1080x1920, 30 fps. Hepsi Hard seviyede (uygulama kodundaki Zor), düz kartlar, oyunun kendi dünya rengi. Yüz ve kamera gerekmez (faceless).
- **Gerçeklik:** çözüm gerçekten çözülmüş olur (uygulamanın çözücüsünün JS karşılığı), sonuç kartındaki süre çözüm kısmının oynatma süresi. Yanıltıcı iddia yok ("Only 1% find it." gibi kanıtsız oranlar yazılmaz, sayılar gerçek en kısa çözümdür).
- **Hook:** en çok 8 kelime, **sessiz izlenince de anlaşılır**, ilk 2 saniyede. Oyun ekranı ilk karede ya da hook'tan hemen sonra (≤3 sn) görünür.
- **Süre:** sabit kural yok, ama varsayılan 15-25 sn. Her oyunda **kısa (12-18 sn, TikTok)** ve **uzun (22-30 sn, Instagram)** kesim denenir. Sonuç kartı ≥2 sn. Retention'a göre ayarlanır.
- **Yerleşim (2026-12-04, tek ortak yerleşim):** altyazı y 236-396, zamanlayıcı y 400, telefon y 436 (ölçek 0,74); TikTok/Instagram/Shorts arayüzü bu bandı kapatmaz. Değerler `play.html` `:root` içinde. Ayrıntı: `docs/reels-uretim-rehberi.md`.
- **Ses:** üç seçenek, her oyun için hook testinde değişebilir:
  - **S0 sessiz:** yalnızca oyunun gerçek ses efektleri (`sfx-pack.json`, uygulamayla aynı).
  - **S1 müzik yatağı + sfx:** `synth.py` ile üretilmiş telifsiz yatak.
  - **S2 seslendirme:** bilgi taşıyan ve zor kavramlı oyunlarda (`tts.py`).
  - **Trend ses:** render edilmez. Videoyu S0 ya da çok kısık S1 ile çıkarırız, **trend sesi Instagram Edits ya da TikTok içinde kısık seviyede** ekleriz (telif ve ticari hesap uyarılarını o uygulamalar yönetir; ticari hesaplar için kütüphane kısıtlıdır, kontrol et).
- **Metin:** büyük, ortada, 8 kelimeyi geçmez, çeviri değil doğal İngilizce.
- **Dil (2026-12-02 kararı):** Instagram İngilizce, **TikTok Türkçe**. TikTok satırının videosu, başlığı, açıklaması, ilk yorumu ve kapağı Türkçe olur. Türkçe video: `node play.mjs <oyun> --hook=N --cut=short|long --lang=tr` (sessiz S0). 2026-12-04'ten beri **her oyunun** Türkçe dalı var: sahne metinleri uygulamanın `values-tr` sözlüğünden (`tr-strings.js`), altyazılar `tr-caps.mjs` tablosundan gelir. Yeni oyun ya da hook'ta Türkçe satırı eklemek zorunludur (`docs/reels-uretim-rehberi.md`). Chromium yolu gerekirse `CHROMIUM_PATH` ile verilir.
- **YouTube Shorts (2026-12-02 kararı):** her seferinde **Instagram'ın İngilizce videosu** YouTube'a da yüklenir. Başlık (en çok 100 karakter, sonu `#Shorts`), açıklama ve ilk yorum takip aracında Instagram satırından türetilir (Bugün kartı ve Yayınlananlar sekmesi, "YouTube Shorts" kutusu; Kopyala düğmeleri, "YouTube'a yüklendi" kutusu ve link alanı). "Link in bio" YouTube'da yok: açıklamada App Store bağlantısı (Ayarlar > App Store bağlantısı) ya da "Find BrainScroll on the App Store", yorumda "link in the description" yazar. Google Play yine geçmez.
- **Kapak (cover) resmi (2026-12-02 kararı):** **her videonun bir kapağı olur**, video yayına hazır sayılmadan önce üretilir. 1080x1920 PNG, `tools/reels/covers/` içine `<oyun>_<en|tr>.png` adıyla. Dil videonun diline uyar (Instagram EN, TikTok TR). **Güvenli bant:** Instagram ve TikTok profil ızgarası kapağın yalnızca ortadaki 3:4'ünü gösterir (1920 piksellik yüksekliğin y 240-1680 arası; ilk kapaklarda başlık y 170'teydi ve üstten kesildi). Başlık, tahta ve her yazı **y 300-1620 içinde** durur, yanlarda en az 90 piksel boşluk kalır. Kapaklar `node covers-all.mjs <oyun> [--force]` ile üretilir (2026-12-04'ten beri `covers.sh` yalnızca Gary karakter kapağı içindir).
  - **Oyun kapağı** (normal oyun reelleri): üstte iki satır başlık (beyaz + sarı, 1. hook'un kendisi), altta uygulamanın çözülmüş tahtası, sonuç kartı yok. Üretim: `node covers-all.mjs <oyun>` (EN ve TR birlikte, `covers/<oyun>_en|tr.png`). Kare seçimi `CIDX=<n>` ile değişir.
  - **Karakter kapağı** (Gary hikâye reelleri): AI klibinden bir kare ve altında üç satır yazı: `sh covers.sh char <saniye> '<s1>' '<s2>' '<sarı s3>' <ad>.png`. Gary reellerinde karakter kapağı seçildi (oyun kapağı da üretilir, yedek).
  - Kapak yolu takip aracında videonun **Kapak resmi** alanına yazılır (Düzenle). Alan boşsa Bugün kartında turuncu uyarı çıkar. Yükleme sırasında Instagram'da "Kapak > Galeriden ekle", TikTok'ta "Kapak seç > Galeri" ile bu PNG kullanılır.

## 3. Kapanış kartı ve CTA (evreli)

| Evre | Ne zaman | Kapanış kartı | Yorum / bio |
|---|---|---|---|
| ~~0. Yayın öncesi~~ | **İptal (2026-11-27, kullanıcı kararı):** onay tarihi belli değil, "Coming soon" videosu yok. Videolar App Store onayından sonra yayınlanır. | - | - |
| **1. Yayında** | App Store onayından itibaren | App Store sayfasının üstü (ikon, ad, "Get" düğmesi, gerçek ekran görüntüsü) ve "Download on the App Store", sayı yazılmaz | sabitlenmiş yorum: "App Store'da BrainScroll", bio'da link |
| **2. Google Play** | Üretim (production) yayınından sonra. Kapalı test 2026-11-29'da incelemeye gönderildi; 12 test kullanıcısıyla en az 14 gün sürecek, ardından üretime başvurulur (başvurunun incelemesi de ek süre alır) | App Store + Google Play birlikte | güncellenir |

Kurallar: **Google Play hiçbir kartta, yorumda ve bio'da geçmez** (evre 2'ye kadar). Videonun içindeki CTA bölmez: küçük bir "BrainScroll" imi + oyun adı ekranda kalıcı (Nicholas'ın "egzersiz adı" yöntemi), kapanış 2-3 sn. Videonun bir yerinde "link in bio" demek zorunda değiliz, yorum ve bio yeterli.

## 4. Hook ailesi (her oyun için 3 hook, her biri farklı aileden)

Victor'un "birbirinden olabildiğince farklı" kuralı: aynı gövdede iki hook benzer olursa test olmaz.

| Aile | Mekanizma | Örnek |
|---|---|---|
| **C - Meydan okuma** | zaman/hamle sınırı, geri sayım | "Solve this in 20 seconds." |
| **S - Sayı** | çarpıcı gerçek sayı (kanıtlanmış) | "15 moves. Five disks." |
| **K - Kimlik** | seni ayırıyor | "Only for people who hate guessing." |
| **T - Tatmin** | akışın kendisi hook | "Watch this fill itself." (metinsiz) |
| **I - İmkânsız / Wait** | "olamaz" hissi | "Wait, there's only one answer?" |
| **P - POV / kural** | absürt kural | "POV: your commute is one puzzle." |

Gövde bir kez çekilir; ilk 2-3 saniye hook'a göre yeniden üretilir.

## 5. Oyun listesi (38 oyun) ve hook setleri

Kod: oyun adı = uygulamadaki ad. Gövde kalıpları: **A** geri sayım + çözüm, **B** ne çıkacak, **C** dur ve çöz, **D** tatmin edici akış, **E** hile gibi hamle (ayrıntı için eski plan kalıpları geçerli, bölüm 7'de). Her satır üç hook (C/S/K/T/I/P harfleri aile). "Hazır" = daha önce kararlaştırılmış reel var.

| # | Oyun | Gövde | Hook 1 | Hook 2 | Hook 3 | Not |
|---|---|---|---|---|---|---|
| 1 | Word | C | C: Guess it in 4 tries. | I: Wait, that's the word? | K: Only for word nerds. | |
| 2 | Memory | A | C: Remember all 8 pairs. | I: How did they remember that? | T: Watch every pair match. | |
| 3 | Color tubes | D | T: Sort it without a mistake. | C: Stuck? Not this time. | K: For people who sort everything. | `tubes_pour` |
| 4 | Minesweeper | C | I: No guessing needed. | C: Clear it with zero guesses. | K: Logic only. No luck. | mayına basma yok |
| 5 | Sudoku | C | I: Only ONE number fits here. | C: Start with just 24 numbers. | K: Do you see it? | |
| 6 | Lights Out | D | T: Turn ALL of them off. | C: Can you do it in 7 taps? | I: One tap changes five. | sayı gerçek en kısa çözüm |
| 7 | Sliding puzzle | D | S: Can you do it in 24 moves? | T: Watch it slide into place. | C: Put 1 to 15 in order. | |
| 8 | Target number | A | C: Hit the target with these numbers. | I: Wait, that works? | K: Math brains, step forward. | |
| 9 | Pipes | D | T: Tap to turn. No open ends. | C: Connect it in 40 taps. | I: Can you connect every pipe? | |
| 10 | Tower of Hanoi | A | S: Five disks. Best: 15 moves. | C: Can you do it in 15 moves? | T: Hanoi, but the disks start scrambled. | |
| 11 | Queens | E | C: Seven queens. None may attack. | I: One queen is locked. Place six more. | K: Chess brain? | |
| 12 | Tents | E | I: Every tree needs a tent. | C: Find all 12 tents. | T: Watch the camp fill up. | |
| 13 | Jigsaw Sudoku | C | I: Sudoku with crooked boxes. | C: Can you spot the 7? | K: Sudoku was too easy? | |
| 14 | Block Out | E | C: Free the orange block. | T: Watch the way open up. | K: Clear it in 13 moves. | parmak izi gerekir |
| 15 | Arrow Escape | D | I: Tap the arrow that can escape. | T: Empty the whole grid. | C: Clear all 8 arrows. | |
| 16 | Mini Nonogram | B | I: What's hiding in these numbers? | T: Fill the numbers. A picture appears. | C: Solve it in 30 seconds. | Hazır: Roket |
| 17 | Axis Sum | A | I: Row and column sums are the only clue. | C: Solve it from sums alone. | K: Love numbers? | |
| 18 | Ball Slide | A | C: Paint every cell in 11 slides. | T: Watch the board fill. | K: Can you match my 11 slides? | Hazır |
| 19 | Color Flow | D | T: Connect every colour. | C: Fill the whole board. | I: One board. One solution. | |
| 20 | Topic Groups | C | C: 16 words. 4 hidden groups. | I: Find the link. | K: Your brain, tested. | Hazır, seslendirmeli |
| 21 | Matchsticks | E | I: Move ONE stick. Fix the sum. | C: You have 6 seconds. | K: Think you can spot it? | |
| 22 | Laser Mirrors | D | T: Light every target. | C: Fix it with 5 turns. | I: One mirror changes everything. | `lasers_*` sfx |
| 23 | Untangle | D | T: No lines may cross. | C: Untangle it in 9 seconds. | K: Can't stand tangles? | `untangle_*` sfx |
| 24 | Fruit Equations | C | C: Every fruit is a number. Solve the last line. | I: Wait, powers? | K: Math with fruit. | ek kısa: üs |
| 25 | Code Breaker | C | C: Crack it in 5 tries. | I: The last clue gives it away. | K: Mastermind fans. | |
| 26 | Rectangles | E | I: Every number is an area. | C: Cut it into 15 rectangles. | T: Watch the grid get cut. | |
| 27 | Flash Grid | A | C: Remember what flashed. | K: How many can you hold? | I: A few seconds to remember. | seri sonucu (tur sayısı) |
| 28 | Lone Number | E | C: Every number must stand alone. | I: Shade the repeats. | K: Hitori fans. | |
| 29 | Zeros & Ones | A | C: Never three alike. | I: Two 1s. What comes next? | T: Watch it fill with 0 and 1. | |
| 30 | Lamps | C | C: Light every cell. | T: Watch the light spread. | I: Two bulbs can't see each other. | |
| 31 | Greater / Less | E | I: Which one is bigger? | C: Fill 1 to 4. One solution. | K: Number logic. | |
| 32 | Fences | E | I: How many lines? | T: Watch the loop close. | C: One loop. No crossings. | |
| 33 | Mirror | D | T: Make both sides match. | I: Paint the other half. | C: Mirror it in 13 taps. | |
| 34 | Odd One Out | A | C: Which number does not belong? | K: How many rounds can you clear? | I: Four follow the rule. One does not. | seri (tur) |
| 35 | Cross Sum | C | C: Fill it so sums match. | I: One number fits. | K: Kakuro vibes. | |
| 36 | Color Sequence | A | C: Repeat the color sequence. | K: How long can you last? | T: Watch it get faster. | seri (tur) |
| 37 | Cube Fold | C | I: Which cube does this fold into? | C: Fold it in your head. | K: Spatial thinkers. | seri (tur) |
| 38 | One Line (günlük bulmaca) | A | C: Today's puzzle. Draw it in ONE line. | K: A new puzzle every day. The same for everyone. | I: Looks impossible. It is not. | sonuç: seri bilgisi |

Notlar: (a) "Only for ..." ve "K" kancaları yanıltıcı iddia taşımaz, kimliğe hitap eder. (b) Bu hook'lar **ilk taslak**, ilk 2 haftanın verisiyle yeniden yazılır (bölüm 6). (c) Kalıp harfleri üretimi kolaylaştırmak için, bire bir çözüm kuralı değildir.

## 6. Yayın, test ve ölçüm

**Hesap:** Instagram profesyonel (Creator) hesap + TikTok hesabı + YouTube kanalı (üçü de açıldı, 2026-11-29; kişi başı bir hesap, çoklu hesap yok). YouTube kanal açıklaması ve banner'ı hazır (`docs/store-assets/youtube/`). Instagram'da 200 takipçiyi organik kazanana kadar **günde 1-2 normal reel**. Trial Reels açılınca günde 2-3 trial + 1 TikTok.

**Başlangıç ritmi (2 hafta):** 1 oyun = 1 gün. O gün aynı oyunun 3 hook'u şu şekilde dağıtılır: Instagram trial (hook 1), Instagram trial (hook 2), TikTok (hook 3, TikTok için kısa kesim). Aynı oyunun varyantları **aynı gün arka arkaya** gitmez (araya başka bir oyun). Turlar halinde:
- Tur 1: her oyunun hook 1'i (38 gün, günde 1 video), Tur 2: hook 2, Tur 3: hook 3. Her video hem Instagram'a hem TikTok'a gider (Instagram uzun, TikTok kısa kesim). Takip aracındaki takvim bu sıradadır; veri geldikçe turların sırası ve hook'lar elle değiştirilir.
- Tur 2: hook 2, Tur 3: hook 3.
- Kural: üst üste iki aynı gövde ailesi (A/C/D...) yok, sessiz videolar arasında zaman zaman seslendirmeli bir video.

**Sıra:** önce çözücüsü hazır ve görsel olarak en tatmin edici oyunlar (Laser Mirrors, Untangle, Color tubes, Pipes, Ball Slide, Hanoi, Mini Nonogram), arkada kalan oyunlar sonra. Her kalıptan en az bir oyun ilk 10 günde çıksın ki hangi kalıp tutuyor görelim.

**Ölçüm (her videoda, 48 saat sonra):** izlenme, ortalama izlenme süresi, ilk 3 saniyeyi geçen %, paylaşım, kaydetme, yorum. App Store'da sayfa görüntüleme ve indirme (App Store Connect, kaynak "Web Referrer" yok sayılabilir, zamanlamayla eşleştir). Bir tabloya yazılır (`docs/reels-sonuclar.md` ya da sayfa).

**Karar:**
- İlk 2 haftanın medyan izlenmesini baz al. Medyanın 3 katı = **işe yarıyor**, o oyuna ve hook ailesine daha fazla varyant. Medyanın yarısının altında kalan = **öldür**, aynı hook ailesini o oyuna tekrar deneme (takip aracında bu eşikler Ayarlar'dan değişir; en az 5 yayınlanmış video olmadan karar verilmez).

**Takip aracı:** `tools/reels-tracker/` (`baslat.bat`, yerel web arayüzü, Excel dışa aktarımı). 228 gönderi hazır: başlık, açıklama, ilk yorum, platform, saat. Başlangıç günü App Store onayından sonra Ayarlar'dan girilir.
- Kazanan trial ana hesapta yayınlanır (Victor: yalnızca 50K+ gibi yüksek izlenenler, düşük izlenenler profili yorar).
- Her hafta sonu hook tablosunu gözden geçir: hangi **aile** kazanıyor, yeni hook'ları o aileye göre yaz.
- Retention'da düşüş belirli bir saniyedeyse (CTA ya da sonuç kartı) oraya müdahale.

**Hesap hijyeni:** her videonun açıklaması farklı yazılır (aynı metin kopyası yok), hashtag 3-4 tane niş (#puzzle #braintraining #logicgames #sudoku), açıklamanın ilk satırı hook'u devam ettirir.

## 7. Varyant üretimi (aynı gövde, farklı hook)

Eglitis'in beş yöntemi ve bizde karşılığı:

| Yöntem | Bizde |
|---|---|
| Ayna çevirme | **Kullanılmaz**: oyun ekranındaki yazılar ters çıkar. |
| Ses değiştirme | Evet: S0 / S1 / trend ses varyantı. |
| Hook'u kısaltma/değiştirme | Ana yöntem (bölüm 4-5). |
| Metin yeri/ifadesi | Evet: üst bant mı, ortada mı, hook metninin kendisi. |
| Hız/kırpma | 1.05-1.1x hız, hafif zoom. Oyun animasyonu bozulmayacak kadar (gerçek hız kuralı: sonuç kartındaki süre değişmez, 1x kesim ayrıca saklanır). |

Üretimde bunun karşılığı: `build.mjs` bir oyunun **gövdesini bir kez** render eder (hook sonrası bölüm + sonuç + kapanış), hook intro'ları ayrı küçük klipler olarak üretilir, ffmpeg ile birleştirilir. Böylece 3 hook = 1 gövde + 3 küçük klip.

## 8. Üretim hattı (yapılacaklar)

Mevcut: `tools/reels/` içinde hedef sayı (A, B), tanıtım (`promo`), Ball Slide, Mini Nonogram ve Topic Groups örnekleri. Eski plandaki `play.html` + `play.mjs` + `shared.js` tek hat tasarımı geçerli; üstüne eklenecekler:

1. **Hook modülü:** her oyun için `hooks.json` (3 hook: metin, aile, hook klibi süresi, ses seçeneği) ve render edilebilir hook intro'su (gövdenin 0-3. saniyesine oturur).
2. **Gövde/hook ayrımı:** render çıktıları `out/<oyun>/body.mp4` + `out/<oyun>/hook-N.mp4` + `out/<oyun>/final-N.mp4`.
3. **Kapanış kartı varyantları:** evre 0 ("Coming soon"), evre 1 (App Store sayfası üstü). App Store kartı gerçek ekran görüntüsüyle (`docs/store-assets`) yapılır, Google Play yok.
4. **Kısa/uzun kesim:** gövde 2 uzunlukta üretilebilir (ör. geri sayım 9 sn ya da 5 sn).
5. **Yayın dosyası (`docs/reels-takvim.md`):** hangi oyun, hangi hook, hangi platform, hangi tarih, sonuçlar.
6. **Kontrol:** her videoda sabit kareler (taşma, TikTok güvenli alan), çözüm doğrulaması, ses seviyesi, ffprobe.

Oyun başına işler sırası değişmedi: çözücü + tahta seçimi, gerçek ekran sahnesi, ses, hook'lar, kapanış, kontrol.

## 9. Hazır reeller (kararlaştırıldı)

Üç reel eski planda ayrıntılı kararlaştırıldı. Yeni planda bunlar **gövde** olarak kalır, hook varyantları üstüne eklenir.

### Ball Slide ~32 sn → hedef ~22-28 sn
- Tahta: zor, 6x6, 7 duvar, 29 hücre, en kısa çözüm 11 kaydırma, tohum 665.
- Akış: "Paint every cell." (kısa) → 9 sn geri sayım (3 sn'ye kısaltılabilir) → 11 kaydırma → "11 slides · 0:10" → kapanış.
- Ses: S0 ya da S1.

### Mini Nonogram 10x10 ~28 sn
- Resim: Roket (mavi). İpuçları: satırlar `2 · 4 · 6 · 6 · 2 2 · 1 6 1 · 8 · 2 4 2 · 1 4 1 · 1 1`.
- Akış: ipuçları → 24 sürükleme (çözücünün gerçek sırası) → mavi renk 400 ms → "A rocket!" → sonuç → kapanış. Ses: S0 (marimba ağırlıklı).

### Topic Groups ~38 sn, seslendirmeli (S2)
- Konular: Fruits, Vegetables, Gemstones, Composers. Seslendirme: "Sixteen words. Four hidden groups. Can you find them all?"
- Bu video için S2 hook testi yapılır (S0 ile karşılaştır).

## 10. Bilinen küçük bulgu
- `topicgroups_result` = "%1$d mistakes": 1 yanlışta "1 mistakes" çıkıyor. Uygulamada tekil/çoğul ayrımı eklenebilir (reel etkilenmez).

## 11. Kararlar (2026-11-27, kullanıcı)
- **Güncelleme (2026-11-29):** Instagram, TikTok ve **YouTube** hesapları açıldı (YouTube sonradan eklendi). YouTube'a hangi kesimin gideceği (TikTok'un kısa kesimi Shorts olarak mı) henüz karara bağlanmadı. Aşağıdaki "henüz yok" cümlesi eski karardır.
- Instagram ve TikTok hesapları henüz yok, **ikisi birlikte açılacak**. Instagram profesyonel (Creator) hesap olmalı. Trial Reels için 200 takipçi gerekiyor: açılana kadar Instagram'da "normal reel" paylaşılır (takip aracında ayar var).
- **"Coming soon" yok.** App Store onayı belirsiz (inceleme 2026-11-26'da gönderildi), Play Store için kapalı test başlamadı ve en az 2 hafta sürer. Tüm videolar App Store onayından sonra yayınlanır, Play Store hiç görünmez. (2026-11-29: App Store 1.0 yayında. Play kapalı testi incelemeye gönderildi, test kullanıcıları henüz alınmadı; Play yine görünmez, evre 2 üretim yayınından sonra.)
- Her oyun için **3 hook varyantı** (toplam 38 x 3 = 114 video).
- **Takip aracı:** `tools/reels-tracker/` (yerel web arayüzü, `baslat.bat` ile açılır) ve Excel dışa aktarımı. Tarihler "başlangıç gününe" göre hesaplanır, onay günü belli olunca tek yerden girilir.

## Güncelleme 2026-12-04: yerleşim ve dil
Tüm videolar tek ortak güvenli yerleşimle yeniden çizildi (altyazı y 236-396, telefon y 436). Her oyunun Türkçe uzun ve kısa sürümü, EN/TR kapağı var; TikTok satırları Türkçe dosya, kapak ve metinle güncellendi, Instagram satırları İngilizce kalır. Adım adım: `docs/reels-uretim-rehberi.md`.
