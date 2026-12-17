# Reels üretici (hedef sayı + tanıtım)

Hedef sayı oyunundan Instagram/TikTok/Shorts için dikey (1080x1920, 30 fps) deneme videoları üretir:
soru, geri sayım, adım adım çözüm, seslendirme ve uygulama kartı. Görünüm uygulamanın kendi tasarımıdır
(`docs/design.md` paleti, Nunito fontu, ekran görüntüsünden ölçülen karo ve hedef kutusu).

`samples/` içinde üç örnek video var (iki hedef sayı, bir tanıtım).

## Videolar

| | Sayılar | İşlem | Süre | Not |
|---|---|---|---|---|
| **A** | 4 | 3 | ~17,5 sn | Uygulamadaki oyunla aynı kurallar |
| **B** | 6 | 5 | ~26 sn | Yalnızca reel için 6 sayılı varyant. 4 sayıyla en fazla 3 işlem yapılabildiği için uygulamada yok. B'de 1 rakamına izin var (yoksa tam 5 işlem isteyen hedef çok nadir). |

Kurallar uygulamayla aynıdır (`shared/.../game/target/TargetGenerator.kt`): iki sayı ve bir işlem, sonuç sıfırdan büyük
tam sayı olmalı (çıkarmada soldaki büyük, bölmede kalan yok), hedef 10-99 ve başlangıç sayılarından biri değil, hedef
**tam olarak** 3 (A) ya da 5 (B) işlem gerektirir. Sayılar uygulamanın tohumlarından değil, buradaki kendi üreticiden gelir.

## Kurulum

Gerekenler: Node 20+, ffmpeg (PATH'te), Python 3.10+.

```
cd tools/reels
npm install
npx playwright install chromium
pip install kokoro-onnx soundfile
```

Seslendirme modeli (yerel, internet gerekmez; ~350 MB) `tools/reels/models/` içine konur:

- https://github.com/thewh1teagle/kokoro-onnx/releases/download/model-files-v1.0/kokoro-v1.0.onnx
- https://github.com/thewh1teagle/kokoro-onnx/releases/download/model-files-v1.0/voices-v1.0.bin

(`KOKORO_DIR` ortam değişkeniyle başka bir klasör verilebilir. Windows'ta Python için `python`, diğerlerinde `python3`
kullanılır, `PYTHON` ile değiştirilebilir.)

## Kullanım

```
node build.mjs A                 # tam video  -> out/A/brainscroll_target_A.mp4
node build.mjs B
node build.mjs A stills          # sadece birkaç sabit kare (yerleşime bakmak için)
node build.mjs B --seed=12       # başka bir soru -> out/B-seed12/
python verify.py out/A/puzzle.json   # çözümü ve "daha az işlemle yapılamaz" iddiasını bağımsız doğrular
node promo.mjs                   # tanıtım reeli -> out/promo/brainscroll_promo.mp4 (~31 sn)
node promo.mjs stills            # tanıtım için sabit kareler
```

Her çalıştırma `out/<ad>/` içine `puzzle.json` (soru ve çözüm), `voice.json`, `timeline.json`, ses dosyaları ve mp4 yazar.
Yayınlamadan önce `verify.py` çalıştırmak iyi olur.

## Tanıtım reeli

Başlık: "Are you tired of downloading countless apps for various brain games?". Akış: başlık ve genel uygulama
ikonları duvarı, "What if they all lived in one feed?", altı oyunun uygulama ekranında oynanışı (Target number,
Sudoku, Memory match, Color tubes, Block Out, Pipes), "And so on." ve kapanış kartı.

Oyun ekranları `promo.html` içinde uygulamanın kodundan (`ui/<oyun>/*Page.kt`, `ui/feed/Hud.kt`, `ui/motion/Motion.kt`)
elle çevrildi: 360x640 dp ekran 2,6 kat büyütülür; ölçüler, renkler, dokunma sırası ve animasyon süreleri koddaki gibi.
Oyunlar gerçekten çalıştırılmaz, her oyunun hamleleri `promo.mjs` içindeki `SCRIPT` ile zamanlanır (dokunuş zamanları,
kazanma anı, sahne süresi). Tahtalar elle kurulmuştur (Sudoku, Block Out, Pipes uygulamanın üreticisinden gelmez).
Uygulamada bir oyunun görünümü ya da animasyonu değişirse `promo.html` içindeki ilgili `…Game` fonksiyonu güncellenmeli.
Oyun adları ayrı ses kayıtlarıdır ve sahne başlarken söylenir, böylece ekrandaki oyunla aynı anda duyulur.

## Dosyalar

- `puzzle.mjs`: soru üretici ve çözücü (genişlik öncelikli arama, en kısa çözümler).
- `build.mjs`: sıra: soru, konuşma metni, TTS, zaman çizelgesi, ses efektleri, kareler, mp4. `CONFIG` içinde varsayılan
  tohumlar ve geri sayım süreleri (A 6 sn, B 12 sn) var.
- `lib.mjs`: ortak adımlar (TTS, ses efektleri, ses karışımı, kare çizimi ve mp4).
- `promo.mjs`, `promo.html`: tanıtım reeli (zamanlama ve sahneler).
- `page.html`: hedef sayı videosunun kendisi. Her kare `render(t)` ile çizilir. Fontlar ve maskot uygulamanın klasörlerinden okunur
  (`shared/.../font/nunito_*.ttf`, `docs/assets/logo-mascot-draft.svg`).
- `tts.py`: seslendirme (kokoro-onnx, ses `af_heart`, İngilizce).
- `verify.py`: bağımsız doğrulama.

## Bilinenler

- Ses İngilizce. Altyazı yok (soru ve işlemler zaten ekranda).
- Uç kart "Coming soon" diyor; uygulama yayınlanınca `page.html` ve `promo.html` içindeki `#endPill` metni değişmeli. Tanıtımdaki "15 brain games" oyun sayısı değişirse güncellenmeli.
- Maskot hâlâ `logo-mascot-draft.svg` taslağı.
- Tasarım ölçüleri tek bir ekran görüntüsünden alındı (karo 190x190 kare, köşe ~41 px, çerçeve ~4-5 px `#565656`).
  Uygulamanın tasarımı değişirse `page.html` içindeki `.tile` ve `#targetBox` değerleri güncellenmeli.

## Oyun reelleri (play.mjs): Laser Mirrors, Ball Slide, Mini Nonogram, Topic Groups

```
node play.mjs lasers --hook=1|2|3 --cut=long|short [--sound=S0|S1]   -> out/lasers/h<hook>-<cut>/brainscroll_lasers_h<hook>_<cut>.mp4
node play.mjs lasers stills --hook=2                                 # sabit kareler (yerleşim kontrolü)
node preview-lasers.mjs 91                                           # tahtayı ve her dönüşü metin olarak gösterir
```

- **Hook varyantları:** gövde aynı, ilk saniyelerin yazısı (`--hook`) değişir. `--cut=long` Instagram, `--cut=short` TikTok içindir.
- **Ses:** `S0` yalnızca oyunun kendi sesleri (dönüş tıkı, hedef çanı) + kazanma akoru. `S1` altına müzik yatağı ekler. Trend ses burada eklenmez, Instagram Edits ya da TikTok içinde kısık eklenir.
- **Tahta:** Laser Mirrors için uygulamanın zor seviyesi (7x7, 7 yol aynası, 3 yem, 4 hedef) JS'e çevrilmiş üreticiyle bulundu (`lasers.mjs`, tohum 91). Render başlarken en kısa çözümün tek ve tam `par` dönüş olduğu doğrulanır.
- **Chromium:** `npm install` yapıp tarayıcı indirmek istemezsen kurulu bir Chromium'u `CHROMIUM_PATH` ile göster (Windows'ta `chrome-headless-shell.exe` çalışır, tam `chrome.exe` sandbox hatası verebilir).
- Kapanış kartı (2026-12-17): iki pill, "Download on the App Store" ve "Get it on Google Play" (TR: "App Store'dan indir", "Google Play'den indir"). Tanıtım videosunda "Search BrainScroll on the App Store" + "and on Google Play". Gary hikâyesinde de aynı. Rendering: `CHROMIUM_PATH` ile `chrome-headless-shell`, toplu yeniden çizim `node rebuild-all.mjs` (play.html'den eski dosyaları yeniler).

### İnsan sesi (S2): ElevenLabs
`node play.mjs lasers --hook=2 --cut=short --sound=S2` -> `out/lasers/h2-short-voice/...`. Konuşma: hook cümlesi, sonuç cümlesi ("Five turns, seven seconds. Beat my time.") ve kapanış cümlesi. Video sözleri bekler (hook uzarsa ilk dokunuş kayar).
- Anahtar: `tools/reels/.elevenlabs-key` dosyasının ilk satırı (git'e girmez) ya da `ELEVENLABS_API_KEY` ortam değişkeni. Yalnızca konuşma metinleri ElevenLabs'a gider.
- Ses ve ayarlar: `eleven.json` (varsayılan Matilda, "sıcak ve samimi"). `node eleven-voices.mjs` hesabındaki sesleri listeler, beğendiğinin kimliğini `voiceId` yap.
- Her cümle metni ve ayarıyla `out/voice-cache/` içinde saklanır: aynı cümle için ikinci kez kredi harcanmaz.
- Anahtarsız zamanlama denemesi: `ELEVENLABS_MOCK=1` (sessiz sahte ses, yayınlanmaz).

### Temiz ses (2026-11-27)
- **Konfeti:** gürültü patlamaları yerine yalnızca yumuşak sinüs notaları (pop + parıltı). 6 kHz üstünde enerji yok.
- **Çan (chime):** 12 kHz üstü üst tonlar atlanır; yüksek notalarda örnekleme sınırını aşıp "alias" tıslaması yapıyordu.
- **Ses (ElevenLabs):** "s" sesleri sertti (sonuç cümlesinde enerjinin %7'si 9 kHz üstündeydi). Dönüşümde de-esser + 10 kHz alçak geçiren eklendi (`lib.mjs`). Önbellekte `.v2.wav`, mevcut mp3'ten yeniden üretilir, kredi harcamaz.
- **Yalnızca sesi yenilemek:** `node play.mjs <oyun> --hook=N --cut=long|short --sound=S0|S2 --audio-only` mevcut videonun görüntüsünü korur, sesi yenisiyle değiştirir (saniyeler sürer).

### Güvenli yerleşim, Türkçe sürüm ve kapaklar (2026-12-04)
- **Ortak yerleşim:** altyazı y 236-396, zamanlayıcı y 400, telefon y 436 (ölçek 0,74). TikTok/Instagram/Shorts arayüzü bu bandı kapatmaz. Değerler `play.html` `:root` içinde.
- `node safe-test.mjs`: yerleşim test klibi. `node rebuild-all.mjs`: tracker'daki tüm videoları yeniden çizer (ElevenLabs'a gitmez, yalnızca `out/voice-cache/`).
- **Türkçe (`--lang=tr`):** `node play.mjs <oyun> --hook=N --cut=short|long --lang=tr`. Sahne metinleri uygulamanın `values-tr/strings.xml` sözlüğünden gelir (`node gen-tr-strings.mjs` → `tr-strings.js`); altyazılar `tr-caps.mjs` tablosundadır. Çevrilmeyen metin `UNTRANSLATED` olarak loglanır. Toplu: `node tr-batch.mjs` (log `out/tr-batch.log`). TR videolar sessiz (S0).
- **Kapaklar:** `node covers-all.mjs [oyun ...] [--force]` → `covers/<oyun>_en.png` ve `_tr.png` (kanca başlığı + çözülmüş tahta, sonuç kartı yok). Kare seçimi `CIDX=<n>` ile değişir (sondan n. kare).
- **Tracker:** `tools/reels-tracker/apply-tr.mjs [--write]` + `tr-tracker-data.mjs` TikTok satırlarına Türkçe başlık/açıklama/yorum/dosya/kapak yazar (`yayınlandı` satırlarına dokunmaz).

Yeni oyun ya da yeni hook için adım adım: `docs/reels-uretim-rehberi.md`.
