# 1.1 mağaza yükleme rehberi

**Durum: HAZIR (29 Kasım 2026).** 1.1 derlemesi TestFlight'ta, paylaşım menüsü iPhone'da denendi. Kod tarafı bitti: tüm test paketi 2131 test, 0 hata; iOS metadata, Android, masaüstü derlemeleri başarılı. Görsel dosyaları hazır; metinler `docs/store-whats-new-1.1.md` içinde.

## Göndermeden önce (kalanlar)

- [x] Test paketi (29 Kasım): tam çalıştırmadaki toplu hatanın kökü `StoreScreenshotsTest`'in JVM dilini değiştirip geri koymamasıydı; üretici artık yalnız `GENERATE_STORE_SHOTS=1` ile çalışıyor. Son tam çalıştırma 2131 testten 1 hata (`ColorSeqUiTest`, eskiden beri rastgele: aynı ışık üst üste gelince örnekleme kaçırıyordu), test sağlamlaştırıldı, tek başına 6/6 geçti. Son tam çalıştırma da yapıldı (29 Kasım): 2131 test, 0 hata.
- [ ] Kararımız: 1.1'de **iOS'ta uygulama simgesi yok** (Android'de var). Bu değişirse iOS sürüm notu ve "Yenilikler" güncellenir.
- [x] iOS paylaşım menüsü TestFlight'ta iPhone'da denendi, çalışıyor (29 Kasım). 1.1 derlemesi TestFlight'ta.
- [x] Sürüm notu onaylandı (29 Kasım).
- [x] iOS açıklama cümlesi 1.1'de gerekmiyor (iOS'ta simge yok). İOS simgesi yapılırken seçilecek; seçenekler konuşuldu (gerçek iOS mesajını tanıtan cümle ya da "Simgemi güncelle" düğmesiyle kullanıcının başlattığı akış).

## 1) Hangi görseller değişir

Yalnız **iki ekran görüntüsü**, **iki video** ve **header** değişir. Diğer her şey 1.0 ile aynı kalır.

| Ne | Değişir mi | Dosya (`docs/store-assets/`) | Neden |
|---|---|---|---|
| Ekran görüntüsü 1 (hero) | **Evet** | `screenshots/en/01_hero.png`, `screenshots/tr/01_hero.png` | Yeni ana başlık |
| Ekran görüntüsü 7 (profil) | **Evet** | `screenshots/en/07_streak.png`, `screenshots/tr/07_streak.png` | Yeni arkadaş kartı |
| Ekran görüntüleri 2-6 | Hayır | | Aynı |
| App preview videosu | **Evet** | `video/app-preview/brainscroll_app-preview_en_886x1920.mp4` ve `_tr_` | 1. sahnenin başlığı yeni. Poster karesi: **2. saniye** |
| Header (iOS 27+, isteğe bağlı) | **Evet** | `header/brainscroll_header_<dil>_3840x1646.png` ve `brainscroll_header-universal_<dil>_5244x2950.png` | Yeni başlık |
| Arama kartı videosu (iOS 27+, isteğe bağlı) | **Evet** | `video/search-card/brainscroll_search-card_<dil>_1920x1280.mp4` | Yeni başlık |
| Ürün simgeleri (Pro, ipucu paketleri) | Hayır | `product-icons/` | Aynı |
| Mağaza uygulama simgesi | Hayır | | Varsayılan simge aynı |

- Yalnızca **EN ve TR** dosyaları üretildi. 1.0'da başka diller için görsel yüklediysen (örneğin İngilizceyi kopyalayarak), aynı yerleri aynı dosyalarla (İngilizce) güncelle.
- Eski başlıklı yedek video `video/alt/ESKI-baslik_...` yüklenmez.

## 2) Ek mağaza bilgisi (App Store Connect)

- **Yeni sürüm oluştur:** 1.1. Derleme (build) numarasını CI üretiyor (çalıştırma sayısı); TestFlight'a yükleyip işlendikten sonra sürümde bu derlemeyi seç.
- **Yenilikler (What's New):** `docs/store-whats-new-1.1.md` içindeki **App Store (iOS)** metni, her dil için (TR, EN; diğer diller İngilizce ya da boş).
- **Tanıtım metni, açıklama, anahtar kelimeler, alt başlık:** değişmez. İstersen tanıtım metnine (170 karakter, incelemesiz değişir) kısa bir 1.1 notu yazabilirsin; zorunlu değil.
- **Sürüm yayını:** "Elle yayınla" seç; 1.0'da olduğu gibi onay sonrası sen yayınla. "Reset ratings" (puanları sıfırla) **seçme**.
- **App Review notları (`docs/app-review-notes.md`):** giriş bilgisi değişmedi. Yeni bir not gerekmiyor. İstersen şunu ekle: "Version 1.1 adds a Friends card on the profile (native share sheet for invites) and friendlier random usernames made on the server. No new permissions."
- **Gizlilik etiketleri ve yaş derecelendirmesi:** değişmez (yeni veri toplama yok, paylaşım menüsü sistemin).
- **Uygulama simgesi (iOS):** 1.1'de alternatif simge yok, mağaza simgesi aynı.

## 3) Google Play

- Yeni sürüm: `versionName 1.1`, `versionCode 3` (zaten ayarlı). Yeni imzalı AAB yükle.
- **Sürüm notları:** `docs/store-whats-new-1.1.md` içindeki **Google Play (Android)** metni (TR, EN). Android notunda uygulama simgesi satırı var.
- **Ekran görüntüleri:** 1. ve 7. görseller aynı şekilde yenilenir (1.0'da Play için hangi dosyaları kullandıysan).
- **Veri güvenliği (Data safety):** değişmez.

## 4) Sıra

1. Kodu GitHub'a gönder; CI'ın "Build for simulator" işi yeşil mi bak (iOS kodunun derlendiğini gösterir).
2. İOS: `v1.1` etiketi ya da elle "Run workflow" ile TestFlight'a yükle. iPhone'da dene: Profil > "Arkadaşını davet et" paylaşım menüsünü açıyor mu.
3. Android: imzalı AAB'yi iç test kanalında dene (alias ile simge, davet bağlantısı, Google girişi).
4. App Store Connect'te 1.1 sürümünü aç: görselleri, videoları, Yenilikler'i gir, derlemeyi seç, incelemeye gönder.
5. Play Console'da sürümü yayına al.
