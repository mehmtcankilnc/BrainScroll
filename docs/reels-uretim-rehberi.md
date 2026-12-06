# Reels üretim rehberi: yeni oyun ve yeni hook

Bu sayfa tek giriş noktasıdır. Biri yeni bir oyunun reelini ya da var olan bir oyunun farklı bir hook'lu reelini üretecekse buradan başlar. Genel strateji, hook aileleri ve ses kararları `docs/oyun-reelleri-plan.md` içinde.

Her komut `tools/reels` içinde çalışır. Bu makinede önce:

```
$env:CHROMIUM_PATH = "C:/Users/mehmt/AppData/Local/ms-playwright/chromium_headless_shell-1248/chrome-headless-shell-win64/chrome-headless-shell.exe"
$env:ELEVENLABS_CACHE_ONLY = "1"   # ElevenLabs'a hiç gitme, yalnızca out/voice-cache/ kullan
```

## Her video için geçerli kurallar

- **Güvenli yerleşim (tek ortak yerleşim):** altyazı y 236-396, zamanlayıcı y 400, telefon y 436 (ölçek 0,74). TikTok, Instagram ve Shorts arayüzü bu bandı kapatmıyor. Değerler `play.html` içinde `:root` değişkenleridir (`--cap-top`, `--cap-h`, `--timer-top`, `--phone-top`, `--phone-scale`); yeni sahnede sabit piksel yazma, bunları kullan. Tanıtım için `promo.html`, Gary için `gary.html` kendi değerlerini taşır.
- **Dil:** Instagram İngilizce, TikTok Türkçe. TikTok videosu `--lang=tr` ile çizilir ve sessizdir (S0). İngilizce sürümün sesi yalnızca `out/voice-cache/` içindeki hazır kayıtlardan gelir; yeni konuşma metni kredi harcar, kullanıcıya sormadan üretme.
- **Kesim:** her hook için hem `short` (TikTok varsayılanı) hem `long` (Instagram) çizilir. TikTok satırı varsayılan olarak kısa dosyayı gösterir, uzun yol `notes` alanında durur.
- **Metin:** Türkçe metinler doğal Türkçe olur, İngilizcenin çevirisi gibi durmaz. Videoda ve açıklamada doğrulanamayan iddia, uydurma "yanlış yaptım" cümlesi, "yorumla/beğen" çağrısı yok.
- **Her video için kapak** (EN ve TR) ve takip aracında dosya yolu olur. Yayınlanmış (`yayınlandı`) satırlara dokunulmaz.

## A) Yeni oyunun reeli

1. Oyunun çözücüsünün ve ekranının JS karşılığını ve `play.html` sahnesini yaz (`docs/yeni-oyun-ekleme-rehberi.md` ve `docs/oyun-reelleri-plan.md` bölüm 2 kuralları: gerçek çözüm, gerçek süre, uygulamanın ölçüleri). Sahnenin sonuç kartını `resultCardC` ile çiz. Özel kart çiziyorsan `window.NOCARD` ise çizme (kapakta sonuç kartı olmaz).
2. `play.mjs` içinde oyunu `HOOKED` listesine ve `sceneMap`'e ekle, 3 hook'un İngilizce metnini ve altyazı satırlarını yaz.
3. **Türkçe:** `tr-caps.mjs` içine oyunun satırlarını ekle. `hooks` dizisi 3 hook, `rest` dizisi hook sonrası altyazılar; sayı yer tutucuları `{0}`, `{1}` (tahtadan gelen sayı ve süre). Satır sayısı İngilizcesiyle birebir aynı olmalı, yoksa render hata verir. Uygulamaya yeni metin eklendiyse `node gen-tr-strings.mjs` ile sözlüğü yenile.
4. **Çiz ve kontrol et:**
   ```
   node play.mjs <oyun> --hook=N --cut=short|long [--lang=tr]
   node play.mjs <oyun> stills --hook=1 [--lang=tr]     # sabit kareler: taşma, güvenli bant, Türkçe harfler
   ```
   TR çiziminde konsolda `UNTRANSLATED` satırı çıkarsa o metni sözlüğe ya da `tr()` ile `play.html`'e ekle. Başlık y 236-396 içinde kalmalı, telefon üstten başlıkla çakışmamalı.
5. **Kapak:** `node covers-all.mjs <oyun>` (önce `REELS_DUMP=1` ile bir kez çizilmiş olmalı, `out/caps-dump` ve `out/<oyun>/h1-long-tr/timeline.json` gerekir). Çıktı `covers/<oyun>_en.png` ve `_tr.png`, önizleme `out/cv/preview_*.png`. Tahta boşalmış ya da sonuç kartı kalmışsa `CIDX=<n> node covers-all.mjs <oyun> --force` (sondan n. kare, varsayılan 3). Başlık ve tahta profil ızgarasının güvenli bandında (y 300-1620) olmalı.
6. **Tracker:** `tools/reels-tracker/games.mjs`'e oyunu (3 hook, `ask`, `caption`) ekle, takvimi yenile (`node seed.mjs` değil, Ayarlar ya da mevcut akış; veri kaybetme, önce `data/data.json` yedeği al). `tools/reels-tracker/tr-tracker-data.mjs`'e oyunun Türkçe adını (uygulamadaki ad), 2 etiketi, bir soruyu ve 3 açıklamayı ekle, sonra:
   ```
   node apply-tr.mjs          # deneme: ne değişecek
   node apply-tr.mjs --write  # yedek alır, yazar
   ```
   `baslat.bat`'ı yeniden başlat.
7. Yayından önce: dosya ve kapak yolları var mı (`apply-tr.mjs` raporu), TR video izlenmiş mi.

## B) Var olan oyuna yeni hook

Hook yalnızca ilk saniyelerin yazısıdır, gövde aynı kalır.

1. `play.mjs` içinde oyunun sahnesindeki `hook` nesnesine yeni numarayı ekle (`{ 1: ..., 2: ..., 3: ..., 4: ... }`) ve satır 58 civarındaki `[1, 2, 3]` kontrolünü yeni numarayı kabul edecek şekilde genişlet (tanıtım `promo` zaten 4'ü kabul ediyor, örnek orada).
2. **Türkçe:** `tr-caps.mjs` içinde oyunun `hooks` dizisine yeni Türkçe hook'u ekle. Altyazı sayısı hook'a göre değişiyorsa `restByHook: { N: [...] }` kullan (`ballslide` örneği).
3. **Çiz:** `node play.mjs <oyun> --hook=N --cut=short --lang=tr`, `--cut=long --lang=tr`, ve İngilizce için `--lang` olmadan (sessiz S0; sesli S2 yalnızca konuşma metni önbellekteyse).
4. **Kapak:** `covers-all.mjs` oyun başına tek kapak üretir ve 1. hook'u kullanır. Yeni hook'a ayrı kapak istenirse hook başlığını değiştirerek ayrı dosya adıyla (`<oyun>_h4_tr.png`) üretmek gerekir, bu henüz otomatik değil; yoksa oyunun mevcut kapağı kullanılır.
5. **Tracker:** `games.mjs` içinde oyunun hook listesine yeni hook'u ekle (en çok 8 kelime, aile harfi: C meydan okuma, T tatmin, K kimlik, I imkânsız/wait, P pov). `tr-tracker-data.mjs` içinde oyunun `d` dizisine yeni açıklamayı ekle (dizinin sırası hook numarasıdır). Satırı tracker'a ekle (Takvim ekranı ya da `data.json`), dosya yollarını ver, `node apply-tr.mjs --write` ile Türkçe alanları ve kapağı doldur.
6. Doğrulama: aynı yerleşim kontrolü (sabit kareler), hook sayıları gerçek çözümle aynı mı.

## Dosya haritası

| Dosya | Ne işe yarar |
|---|---|
| `tools/reels/play.html`, `play.mjs` | sahneler, hook'lar, render |
| `tools/reels/tr-caps.mjs`, `tr-strings.js` (üretilir: `gen-tr-strings.mjs`) | Türkçe altyazı tablosu ve uygulama metinleri |
| `tools/reels/tr-batch.mjs` | tüm oyunların TR videolarını toplu çizer |
| `tools/reels/rebuild-all.mjs` | tracker'daki tüm videoları yeniden çizer (yerleşim değişince) |
| `tools/reels/safe-test.mjs` | yerleşim test klibi |
| `tools/reels/covers-all.mjs` | EN/TR kapaklar (`covers.sh`: yalnızca Gary karakter kapağı için) |
| `tools/reels-tracker/games.mjs`, `tr-tracker-data.mjs`, `apply-tr.mjs` | hook listesi, Türkçe metinler, tracker'a yazma |
