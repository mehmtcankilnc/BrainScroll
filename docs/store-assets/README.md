# Mağaza görselleri ve videoları (App Store, Google Play)

Hazırlandı: 26 Kasım 2026, ana başlık ve 7. görsel 27 Kasım'da yenilendi (1.1). Kurallar Apple'ın sayfalarından okundu (App Store Connect Help: Screenshot specifications, App preview specifications, Creative assets specifications; developer.apple.com/app-store/asset-best-practices). Mağaza metinleri: `docs/store-listing.md`.

## Klasörler

```
store-assets/
  screenshots/
    en/01_hero.png ... 07_streak.png      7 ekran görüntüsü, İngilizce (1206 x 2622, PNG, alfasız)
    tr/01_hero.png ... 07_streak.png      aynıları, Türkçe
  header/
    brainscroll_header_<dil>_3840x1646.png            ürün sayfası başlığı, 21:9 (PNG, alfasız)
    brainscroll_header-universal_<dil>_5244x2950.png  evrensel 16:9 (başlık ve arama sonucu için tek görsel)
  video/
    app-preview/
      brainscroll_app-preview_en_886x1920.mp4   App Store app preview (dikey), İngilizce
      brainscroll_app-preview_tr_886x1920.mp4   aynısı Türkçe
    search-card/
      brainscroll_search-card_en_1920x1280.mp4  3:2 kart: ürün sayfası başlığı / arama sonucu (iOS 27+, isteğe bağlı)
      brainscroll_search-card_tr_1920x1280.mp4
    alt/                                        yedekler ve ara dosyalar
      brainscroll_rough-cut_<dil>.mp4           yazısız kaba kurgu (iki videonun da kaynağı)
      ESKI-baslik_brainscroll_app-preview-fullscreen_en_886x1920.mp4   ESKİ başlıklı ("Doomscroll less...") yedek; betiği artık yok, kullanma
  video-raw/
    en/ ve tr/                                  telefondan alınmış ekran kayıtları, sahne sırasıyla:
                                                01_feed, 02_games, 03_daily, 04_hint, 05_level, 06_ranks
  play/                                         Google Play: app-icon_512x512.png (profile-photo-1024.png'den), feature-graphic_<dil>_1024x500.png (header ile aynı tasarım)
  youtube/                                      YouTube kanal banner'ı youtube-banner_<dil>_2048x1152.png (görünen güvenli şerit ortada 1235 x 338, içerik onun içinde)
  product-icons/                                brainscroll_pro, brainscroll_hints_20, brainscroll_hints_75 (1024 x 1024, alfasız)
  tools/                                        yeniden üretme betikleri (aşağıda) ve maskot resimleri
```

## Yüklerken

- **Ekran görüntüleri:** App Store Connect'te 6,1" / 6,3" iPhone için 1206 x 2622 (diğer kabul edilenler: 1179 x 2556, 2556 x 1179, 2622 x 1206). Her dil kendi klasöründen, sırayla 01'den 07'ye.
- **App preview:** dil başına bir dosya. Poster kare için 2. saniye (birinci sahnenin başlığı tam görünür). 15-30 sn, 886 x 1920, H.264, 30 fps.
- **Header görseli (isteğe bağlı, iOS 27+):** `header/` altındaki PNG'ler; ASC Asset Library'de 3840 x 1646 ya da 5244 x 2950 kabul ediliyor. Evrensel olan hem başlık hem arama sonucu için kullanılabilir.
- **Header / arama sonucu videosu (isteğe bağlı):** `search-card` dosyaları. ASC "Creative assets"te önizleme aracıyla güvenli alana bak.

## Apple kuralları (özet)

Ekran görüntüsü:
- En fazla 10 görsel, .jpeg / .jpg / .png. **Görseller alfa kanalı ya da şeffaflık içeremez.**
- iPhone için en az bir görsel gerekir. Uygulama yalnızca iPhone olduğu için iPad görseli gerekmez.

App önizleme videosu (app preview):
- Cihaz başına, dil başına en fazla 3 video. 15 ile 30 saniye, en fazla 500 MB, .mov / .m4v / .mp4 (H.264), en fazla 30 fps, hedef bit hızı 10-12 Mbps.
- Çözünürlük: **886 x 1920 (dikey)** ya da **1920 x 886 (yatay)**. Ses: stereo, AAC 256 kbps, 44,1 ya da 48 kHz.
- Önizlemeler ürün sayfasında ve **arama sonuçlarında otomatik oynar**; kapak görseli videonun **poster karesi** (ASC'de seçilir).
- İçerik: cihazdan alınmış ekran kaydı, yalnızca uygulamanın içi (el, cihaz, parmak çekimi yok). Yazı katmanları, solma geçişleri serbest. Fiyat yazma. Satın almayla açılan özellik gösterilirse belirtilmeli. Her yaşa uygun olmalı.

Yaratıcı varlıklar (iOS 27+, ASC "Creative assets"):
- Ürün sayfası başlığı 21:9, 3840 x 1646 PNG. Arama sonucu 3:2, 1920 x 1280 ile 3840 x 2560 arası (güvenli alan ortada 2168 x 1030). Evrensel 16:9 5244 x 2950 PNG. Alfa yok.
- Video: 5-30 sn, 30 ya da 60 fps, .mov/.m4v/.mp4, sessiz başlar, döngüyle oynar. Kompozit (renkli zemin, çizim) serbest.

## Yeniden üretme

Ekran görüntüleri uygulamanın kendi ekranlarından çizilir (`shared/src/jvmTest/.../StoreScreenshotsTest.kt`). Her dil ayrı Gradle çalıştırmasıyla:

```
$env:GENERATE_STORE_SHOTS=1      # PowerShell; without it the generator does nothing (it would break the other tests in a full run)
./gradlew :shared:jvmTest --tests "*StoreScreenshotsTest.en*"
./gradlew :shared:jvmTest --tests "*StoreScreenshotsTest.tr*"
python docs/store-assets/tools/make_screenshots_popout.py
```

Çıktı önce `shared/build/store-shots/<dil>/` (1320 x 2868), betik büyütmeleri (popout) ekleyip 1206 x 2622'ye küçültür ve `screenshots/<dil>/` altına yazar.

Videolar (ffmpeg ve Pillow gerekir; kayıtlar `video-raw/<dil>/` içinde):

```
python docs/store-assets/tools/build_video.py en
python docs/store-assets/tools/build_video.py tr
```

Betik her dil için önce kaba kurguyu (kayıt kapsülü yerine temiz 9:41 durum çubuğu, hızlandırma, solma), sonra app preview'u ve 3:2 kartı üretir. Sahnelerin kesim noktaları ve hızları `SCENES` içinde, başlıklar `HEAD` içinde. Maskot resimleri `tools/mascot/` (kaynak: `StoreVideoArtTest.kt`).

Header görselleri: `python docs/store-assets/tools/make_header.py en` (ve `tr`). Oyun resimleri `tools/thumbs/` (960 x 768; kaynak: `StoreThumbsExportTest`, `GENERATE_STORE_THUMBS=1` ile çalışır).

Play görselleri ve YouTube banner'ı: `python docs/store-assets/tools/make_play_assets.py en` (ve `tr`); `play/` ve `youtube/` klasörlerine yazar. YouTube bannerı yalnız ortadaki 1235 x 338 şeritte garanti görünür, o yüzden maskot ve slogan yan yana o şeride sığdırılır.

Ürün simgeleri: `StoreIconExportTest` (çıktı `shared/build/store-icons/`), alfa kaldırılarak kopyalanır.

## Ana başlık (1.1)

**EN:** "Less doomscroll, / more brainscroll." **TR:** "Daha az doomscroll, / daha çok brainscroll." Yalnız üç yerde geçer: `StoreScreenshotsTest.kt` (`headlines`, 1. görsel), `tools/build_video.py` (`HEAD`, iki videonun 1. sahnesi), `tools/make_header.py` (`LINES`). Eski başlıklar ("Doomscroll less. Brainscroll more." ve "Boşuna kaydırma. Beynini kaydır.") kalktı.

**7. görsel (profil)** 1.1'de arkadaş kartıyla çizilir (5 arkadaş: dört yüz ve "+1", "+ Ekle"); büyütülen kutu seri kutuları (`make_screenshots_popout.py`, `7_streak.png` satırı). Yalnız 1. ve 7. görseller ile iki video ve header yenilendi; diğer görseller aynı.

## Yeni diller: ES, FR, PT, DE, IT (2026-12-01)

Ekran görüntüleri (7'şer), header (iki boyut) ve Play feature graphic beş dil için üretildi; videolar için ham kayıtlar bekleniyor (iPhone'dan, bkz. `video-raw/CEKIM-REHBERI.md`). Başlıkların hepsi o dil için yazıldı (çeviri değil, uygulamanın "sen" biçimine ve terimlerine uyumlu).

```
$env:GENERATE_STORE_SHOTS=1
./gradlew :shared:jvmTest --tests "*StoreScreenshotsTest.es*"   # fr, pt, de, it aynı biçimde; Gradle filtresi yalnız * destekler
python docs/store-assets/tools/make_screenshots_popout.py es fr pt de it   # argümansız çalışırsa yalnız en ve tr
$env:GENERATE_STORE_THUMBS=1; ./gradlew :shared:jvmTest --tests "*StoreThumbsExportTest*"   # tools/thumbs/thumb_word_<dil>.png için
python docs/store-assets/tools/make_header.py es                  # header, her dil için ayrı
python docs/store-assets/tools/make_play_assets.py es             # feature graphic (+ YouTube banner ve simge; banner istenmeyebilir)
python docs/store-assets/tools/build_video.py es                  # ham kayıtlar `video-raw/es/` içindeyken
```

- Üretici test dile göre yerel adlar ve sekme adlarıyla çizer (`otherLanguageLabels`, `names()`); başlıklar `headlines` içinde, header başlığı `make_header.py` `LINES`, video başlıkları `build_video.py` `HEAD`.
- **3. görsel** günün bulmacasını Tek Çizgi olarak çizer (günlük kart yıldızlı tabloyla); eskiden test varsayılanı olarak kelime bulmacası görünüyordu, EN ve TR yeniden üretilerek düzeltildi (2026-12-01). EN 4. görsel de bayat Türkçe cümleyi taşıyordu, yenilendi.
- **4. görsel** (ipucu): üç satırlık cümleler için büyütülmüş kartın kutusu uzatıldı (`make_screenshots_popout.py`, `en` ve `tr` dışında 1138'e kadar). Test, kutu boyunu bekleyen bir döngü içerir ama çok testli koşuda kartın kırpılması popout kutusundan gelir, test zamanlamasından değil.
- Rastgele tahtalar ve saat geri sayımı (1., 2., 5., 6. görsel) her üretimde değişir; yalnız gerçekten değişmesi gereken görselleri yeniden üret ve ötekileri git'te bırak.
- **Videolar:** `build_video.py` yeni diller için kesim noktalarını ham kaydın süresinden kendisi çıkarır (her sahne İngilizce sürümün süresine hızlandırılır, feed ve günlük sahnenin son saniyeleri normal hızda kalır); toplam 29 sn civarı. Deneme için `BS_RAW` (ham kayıt klasörü) ve `BS_OUT` (çıktı klasörü) ortam değişkenleri kullanılabilir, mağaza klasörlerine dokunmaz. Düzen, Almanca başlıklarla İngilizce kayıtlar üzerinden denendi: başlıklar sığıyor.

## Bilinen küçük noktalar

- Sıralama sahnesinde kayıttaki hesabın adı ve diğer oyuncu adları görünür (ekran görüntülerindeki gibi değiştirilmedi).
- Türkçe sıralama kaydında yaklaşık yarım saniyelik bir "Yükleniyor..." anı var.
