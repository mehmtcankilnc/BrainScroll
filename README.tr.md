# BrainScroll

[English](README.md) · **Türkçe**

Kaydırılabilir bir akışta kısa zeka oyunları. Bir oyunu çöz, parmağını kaydır, sıradakine geç. Her gün yeni bir bulmaca, seri, istatistik, arkadaşlarınla sıralama.

**47 oyun** · **7 arayüz dili** · Android ve iOS · Reklam yok

Web sitesi: [playbrainscroll.com](https://playbrainscroll.com)

## Neler var

**Akış.** Oyunlar sonsuz bir dikey akışta gelir. Her sayfa tek bir bulmaca; bitirince ya da geçince bir sonraki açılır. Yarım kalan oyun kaydedilir, sayfaya dönünce kaldığın yerden devam eder.

**Oyunlar.** Her oyunun üretici ve çözücüsü uygulamanın içindedir: tahtalar tek çözümlüdür, tahmin gerektirmez. Üretim `seed`, seviye ve dilden saf biçimde çıkar, arka planda koşar; aynı tahta aynı seed ile her cihazda aynıdır.

| Aile | Oyunlar |
|---|---|
| Kelime | Kelime bulmacası, Kelime Merdiveni, Harf Takası, Kelime Avı, Tema Grupları |
| Mantık ve ızgara | Sudoku, Jigsaw Sudoku, Vezirler, Çadırlar, Mini Nonogram, Ampuller, Çitler, Sıfır-Bir, Yalnız Sayı, Büyük-Küçük, Çapraz Toplam, Eksen Toplamı, Dikdörtgenler |
| Yol ve fizik | Boru bağla, Renk Akışı, Kayan Top, Renk tüpleri, Hanoi Kuleleri, Lazer Aynalar, Düğüm Çöz, Nereye Çıkacak, Ok Kaçışı, Ayna, Blok Çıkışı, Kayan bulmaca, Işıkları söndür |
| Sayı ve işlem | Hedef sayı, Kibrit Çöpü, Meyve Denklemi, Doluluk |
| Görsel ve hafıza | Hafıza eşleştirme, Flaş Izgara, Renk Dizisi, Farklı Olanı Bul, Kaç Tane?, Açı Tahmini, Küp Katlama, Kod Kırıcı, Mayın tarlası |
| Harita | Ülkeyi Bul, Hangi Ülke |
| Günlük | Tek Çizgi (herkes için aynı bulmaca, günlük sıralama) |

**Oyuncu tarafı.**
- Seri (streak), seri koruma, rozetler, oyun başına istatistik
- Favoriler ve oyun arama (Türkçe ve İngilizce anahtar kelimelerle)
- Arkadaş ekleme, davet bağlantısı, oyun başına ve günlük sıralama
- Kullanıcı şikayeti ve engelli kelime denetimi
- Her oyun için çok kartlı "nasıl oynanır", gerçek oyun görüntüsüyle
- Pro: sınırsız ipucu, daha çok seri koruma, rozet. Uygulama içi satın alma (iOS ve Android)
- Titreşim, ekran okuyucu etiketleri, hareketi azalt desteği, küçük ekran düzeni
- Seçilebilir uygulama simgesi

**Diller.** Arayüz: Türkçe, İngilizce, Almanca, İspanyolca, Fransızca, İtalyanca, Brezilya Portekizcesi. Kelime oyunları bu yedi dilin hepsinde kendi kelime listesiyle çalışır (`shared/src/commonMain/composeResources/files/words`). Günlük bulmaca kelimeye dayanmaz, bu yüzden dil bağımsızdır.

## Teknoloji

- **Kotlin Multiplatform + Compose Multiplatform**: arayüz ve oyun mantığı tek kod tabanında (Android, iOS, Desktop)
- **Supabase** (Postgres, anonim giriş + Apple/Google hesap bağlama, Row Level Security, Edge Functions): sıralama, arkadaşlar, günlük bulmaca, şikayet, hesap silme
- Gradle sürüm kataloğu: `gradle/libs.versions.toml`
- CI: GitHub Actions (`.github/workflows/ci.yml` testler, `ios.yml` iOS derlemesi)

## Proje yapısı

```
shared/        Android, iOS ve Desktop'ın paylaştığı Kotlin ve Compose kodu
  commonMain     oyunlar (game/), ekranlar (ui/), istatistik, sosyal katman, metinler
  androidMain, iosMain, jvmMain    platforma özel parçalar
androidApp/    Android giriş noktası
iosApp/        iOS giriş noktası (Xcode projesi)
desktopApp/    Desktop (JVM) giriş noktası, geliştirme için
supabase/      migration'lar, Edge Functions, SQL testleri
site/          playbrainscroll.com statik sitesi
tools/         üretim araçları (aşağıya bak)
docs/          kararlar, planlar, mağaza metinleri
```

Her oyun `shared/src/commonMain/kotlin/com/mehmtcan/brainscroll/game/<oyun>/` altında kendi modeli, üreticisi, çözücüsü ve `...Round` sınıfıyla durur; ekranı `ui/<oyun>/`, nasıl oynanır kartı `ui/howto/` içindedir.

## Çalıştırma

```powershell
./gradlew :desktopApp:run                  # Desktop (en hızlı geliştirme döngüsü)
./gradlew :desktopApp:hotRun --auto        # sıcak yenilemeyle
./gradlew :androidApp:assembleDebug        # Android debug APK
./gradlew :shared:jvmTest                  # ortak testler
./gradlew :shared:testAndroidHostTest      # Android host testleri
```

iOS yalnızca macOS'ta Xcode ile derlenir (`iosApp/`); bizde CI üzerinden gider.

Supabase migration'ları ve SQL testleri için: [supabase/README.md](supabase/README.md).

## Araçlar (`tools/`)

| Klasör | Ne işe yarar |
|---|---|
| `wordlists/` | Yedi dil için cevap, geçerli kelime ve merdiven listelerini üretir |
| `maps/` | Natural Earth verisinden harita oyunlarının `world.txt` dosyasını üretir |
| `nonogram/` | Nonogram bulmaca kütüphanesi |
| `icons/` | Uygulama simgeleri |
| `reels/` | Tanıtım videoları: gerçek oyun görüntüsünden Reels, TikTok ve Shorts videoları ve kapaklar |
| `supabase/` | Sunucu tarafı yardımcı betikler |

## Belgeler

- [Kararlar](docs/decisions.md)
- [Yeni oyun ekleme rehberi](docs/yeni-oyun-ekleme-rehberi.md): bir oyunun uygulamaya girmesi için dokunulacak her yer
- [Tasarım ve tokenlar](docs/design.md)
- [Kelime listeleri](docs/word-lists.md)
- [Pro planı](docs/pro-plan.md) · [Sıralama planı](docs/siralama-plani.md) · [Moderasyon](docs/moderasyon.md)
- [Mağaza metinleri](docs/store-listing.md) · [1.2 sürüm notları](docs/store-whats-new-1.2.md)
- [Reels üretim rehberi](docs/reels-uretim-rehberi.md)
- [Üçüncü taraf bildirimleri](THIRD_PARTY_NOTICES.md)

## Sürüm

Güncel sürüm 1.2 (Android `versionCode` 4). 1.3 ile yeni oyunlar ve yeni diller mağazalara çıkacak.

## Lisans

Özel yazılım, tüm hakları saklıdır, bkz. [LICENSE](LICENSE). Üçüncü taraf bileşenler kendi lisanslarını korur, bkz. [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
