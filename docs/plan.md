# BrainScroll - Faz Planı

Kararlar için bkz. [decisions.md](decisions.md). Kutucukları ilerledikçe işaretle.
**TestFlight kapısı:** Her faz sonunda iOS CI yeşil olmalı, büyük özellik fazlarında (3, 5, 6, 7) ayrıca TestFlight'ta telefonda doğrulama yapılır.

---

## Faz 0 - Hesaplar ve hazırlık
Amaç: Kod yazmadan önce dış bağımlılıkları sıraya koymak (onay süreleri uzun olabilir).
- [x] GitHub public repo, MIT lisansı, `README`, `.gitignore`
- [x] Apple Developer: App ID `com.mehmtcan.brainscroll`, Sign in with Apple yeteneği, App Store Connect'te uygulama kaydı
- [x] App Store Connect API anahtarı (BrainScroll CI, App Manager). İmzalama sertifikası Faz 1'de (öneri: API anahtarıyla bulut yönetimli imzalama)
- [x] Google Cloud: OAuth onay ekranı + **web** istemcisi, Supabase'de Google sağlayıcısı (2026-10-05). Android/iOS istemcisi ve imza parmak izi **gerekmedi**: Google girişi tarayıcı OAuth'uyla yapılıyor (Faz 5)
- [x] Supabase projesi (Frankfurt), Anonymous girişi, manuel bağlama ve Apple sağlayıcısı (yalnızca native iOS, Client ID = bundle ID). Google Faz 5'te
- [x] `playbrainscroll.com`: basit açılış sayfası, gizlilik politikası (Cloudflare Workers statik varlıklar, `site/`), destek e-postası yönlendirmesi
- [x] Kelime listesi kaynakları: bkz. [word-lists.md](word-lists.md). **EN: SCOWL v2. TR: hunspell-tr (MPL-2.0, değiştirilmeden) geçerli tahminler için + kendi derlediğimiz cevap havuzu**
**Çıkış:** Tüm hesaplar ve anahtarlar hazır, sırlar GitHub Secrets'a girmeye hazır.

## Faz 1 - İskelet ve CI
Amaç: Boş uygulama üç hedefte derlensin, iOS CI + TestFlight hattı çalışsın.
- [x] KMP + Compose Multiplatform proje iskeleti (Android, iOS, Desktop), Gradle sürüm kataloğu
- [x] Klasör yapısı, paket adı `com.mehmtcan.brainscroll`
- [x] Temel tema (tokenlar, `BrainScrollTheme`, ilk bileşen `LetterTile`), TR/EN string altyapısı (Compose resources), Nunito fontu. Desktop'ta doğrulandı, iOS/Android ekranı TestFlight/emülatörde kontrol edilecek
- [x] GitHub Actions: Android + Desktop derleme ve birim testleri (`ci.yml`). Lint henüz yok
- [x] GitHub Actions: iOS derleme (macOS runner), imzalama, TestFlight'a yükleme (`ios.yml`, `xcodebuild` + API anahtarı)

> CI notları: iOS imzalama için Apple'ın bulut imzalaması kullanılıyor. **API anahtarı Admin rolünde olmalı** (App Manager yetmiyor, "Cloud signing permission error" veriyor). Archive imzasız alınır, imzalama export adımında yapılır (geliştirme profili için kayıtlı cihaz gerekmesin diye). Admin anahtarının secret'ları yalnızca `testflight` GitHub Environment'ında tutulur.
**Çıkış:** Telefonumda TestFlight'tan açılan "Merhaba BrainScroll" uygulaması. **Tamamlandı (2026-10-05):** Desktop, Android emülatörü ve iPhone'da (TestFlight) doğrulandı.

## Faz 2 - Wordle çekirdeği (saf Kotlin)
Amaç: UI'dan bağımsız, test edilebilir oyun mantığı.
- [x] Ortak `Game` arayüzü (yeni oyunlar eklemeye açık)
- [x] Wordle motoru: tahmin değerlendirme (tekrarlı harf kuralları dahil), kazanma/kaybetme durumu
- [x] TR harf kuralları (`ç ğ ı ö ş ü`, `İ/I` büyük-küçük harf tuzağı), EN kuralları
- [x] Kelime listesi yükleme (geçerli tahmin sözlüğü + sonsuz akış için cevap havuzu). Üretim betikleri ve TR cevap havuzu inceleme süreci için bkz. [word-lists.md](word-lists.md), `THIRD_PARTY_NOTICES.md` ile birlikte
- [x] Birim testleri (kenar durumlar: çift harf, TR harfleri)
**Çıkış:** Testleri geçen, platformdan bağımsız Wordle motoru. **Tamamlandı (2026-10-05).** EN listeleri SCOWL v2'den (`build_en.py`), TR geçerli tahmin listesi hunspell-tr'den (`build_tr.py`), TR cevap havuzu elle seçilip gözden geçirildi (1.102 kelime).

## Faz 3 - Arayüz ve kaydırma akışı
Amaç: İlk oynanabilir sürüm (sadece yerel).
- [x] `VerticalPager` akışı, yalnızca mevcut + sonraki sayfa canlı
- [x] Wordle arayüzü: ızgara, ekran klavyesi (TR/EN düzeni), harf çevirme animasyonları
- [x] Sonsuz akış üreteci (yerel)
- [x] Yarım kalan oyunun korunması (kaydırıp geri dönünce devam)
- [x] Atlama hakkı (akış başına 1) ve doğru cevap serisi mantığı
- [x] TR + EN yerelleştirme
> Faz 3 notları (2026-10-05): Kod ve başsız UI testleri (`FeedScreenTest`, ekran görüntüleri `shared/build/screenshots`) tamam, Android debug derlemesi başarılı. **Android emülatöründe doğrulandı (2026-10-05):** klavyede dikey sürükleme sayfayı kaydırmıyor, harf çevirme akıcı, İ/I tuşları çalışıyor. Sonradan düzeltilenler: hak bitince ileri kaydırma baştan engellenir, dil akış başlayınca kilitlenir, hata sonrası sonraki satır sallanmaz. **iPhone'da (TestFlight) doğrulanacak.** Henüz yapılmayanlar: "hareketi azalt" ayarı, ekran okuyucu etiketleri (Faz 8), kazanma kutlaması, 30 dk hareketsizlikte akışın sıfırlanması (şimdilik akış = uygulama oturumu), yarım oyunun uygulama kapanınca korunması (Faz 4, SQLDelight).
**Çıkış:** Android/Desktop'ta tam oynanabilir akış. **TestFlight doğrulaması bekliyor.**

## Faz 4 - Yerel veri
Amaç: Offline-first temeli.
- [x] SQLDelight şeması: oyun sonuçları, yarım oyunlar, favoriler, ayarlar
- [x] Seri ve istatistikleri kayıtlardan türetme (gün serisi, doğru cevap serisi, doğruluk, tamamlama)
- [x] İstatistik ve favoriler ekranları
- [x] Gün sınırı yardımcıları (Europe/Istanbul) + testler
- [x] Seri dondurma (yerel kural taslağı)
> Faz 4 notları (2026-10-05): Şema `shared/src/commonMain/sqldelight/` (game_result, in_progress_round, favorite, setting). Seri/istatistik kayıtlardan türetilir (`stats/`). Favori = bitmiş bulmaca (sonuç kartındaki kalp), Profil sekmesinde listelenir. Gün sınırı `IstanbulDay`. Seri dondurma yalnızca taslak (`DayStreaks`, her 7 günde 1 hak, en fazla 1), günlük bulmaca Faz 6'da gelince ekrana bağlanır, kesin kurallar o zaman. Uygulama yeniden başlayınca yarım oyunlar, seri ve dil geri yüklenir; atlama hakkı yeni oturumda yenilenir. Testler: 135 (JVM, gerçek SQLite bellekte + başsız UI). CI'a `compileIosMainKotlinMetadata` eklendi (commonMain'de JVM'e özgü API'yi yakalar). **Cihazda doğrulanacak:** Android'de uygulamayı kapatıp açınca yarım oyun/seri/favori, iPhone'da (NativeSqliteDriver derlemesi dahil, CI + TestFlight).
**Çıkış:** Uygulama kapanıp açılınca her şey yerinde, istatistikler doğru. **Cihaz doğrulaması bekliyor.**

## Faz 5 - Supabase, kimlik ve senkron
Amaç: Hesaplar ve outbox ile bulut yedek.
- [x] Veritabanı şeması + RLS politikaları (kullanıcı yalnızca kendi verisini yazar/okur) (`supabase/migrations/`, PGlite ile doğrulandı; projeye `npx supabase db push` ile uygulanacak)
- [x] Anonim oturum (ilk açılış), oturumun kalıcı saklanması (supabase-kt oturum yöneticisi)
- [x] Google (tarayıcı OAuth, PKCE) ve Apple (iOS yerel) ile giriş / anonim hesabı bağlama (Android'de Google girişi doğrulandı 2026-10-05; Apple iPhone'da doğrulanacak)
- [x] Var olan hesaba bağlamada ilerleme birleştirme (kimlik zaten varsa o hesaba giriş yapılır, yerel geçmiş o hesaba yüklenir)
- [x] Outbox senkron: yerel kayıtlar -> Supabase, yeniden deneme, çevrimdışı dayanıklılık (`SyncEngine`, `SyncCoordinator`)
- [x] Yeni cihazda geri yükleme (giriş sonrası ilk senkron buluttan çeker)
> Faz 5 notları (2026-10-05): Veritabanı v2 (`sync_queue`, migration `1.sqm`). Günlük (DAILY) sonuçlar istemciden yüklenmez, Faz 6'da sunucu yazar. Google girişi tarayıcıdan olduğu için Android SHA-1 / iOS Google istemcisi gerekmedi. Açık nokta: anonim hesap bir Google hesabına bağlanamazsa (kimlik başka kullanıcıda) o hesaba giriş yapılır, anonim hesaba sunucuda yazılmış DAILY sonuçlar yetim kalır (Faz 6'da birleştirme RPC'si düşünülmeli). Testler: 176 JVM testi (sahte bulut, PGlite ile SQL).
**Çıkış:** İki cihazda aynı hesapla veri tutarlı. **TestFlight doğrulaması** (Apple girişi gerçek cihazda) bekliyor.

## Faz 6 - Günlük bulmaca (sunucu doğrulamalı)
Amaç: Adil, hile korumalı günlük bulmaca.
- [x] Cevap tablosu (sadece sunucuda, istemciye RLS ile kapalı), günlük cevap zamanlaması (`daily_puzzle`: o günün ilk isteğinde veritabanı rastgele seçer, havuz bitmeden tekrar etmez, program repoda yok)
- [x] Postgres RPC: `start_daily`, `get_daily_state`, `submit_daily_guess` (renk geri bildirimi uygulamadaki `evaluateGuess` ile aynı kural), bitiş ve süre hesabı (sunucu saati) (`supabase/migrations/20261006090000_daily_puzzle.sql`, PGlite'ta 62 kontrolle doğrulandı)
- [x] İstemci: günlük oyun akışı (Günlük sekmesi), isteği animasyonla maskeleme (gönderilen satır nabız atar, cevap gelince çevrilir). `start` ön yüklemesi yerine **Başla düğmesi**: süre yanlışlıkla başlamasın diye sunucu saati düğmeye basınca başlar
- [x] Online-only davranışı ve çevrimdışı mesajı (tekrar dene düğmesiyle)
- [x] Gün serisi (günlük sonuç sunucuda yazılır, istemci kayıtlardan hesaplar), seri dondurma kesin kuralı: **7 günde 1 hak, otomatik, en fazla 1 birikir** (`DayStreaks`)
- [x] Kötüye kullanım testleri (tekrar gönderim, saat oynama, eşzamanlı oturum): tekrar gönderim, tekrar başlatma, istemci saatinin etkisizliği ve istemcinin günlük sonuç yazamaması test edildi. Canlı projede 10 eşzamanlı tahmin (tam 6'sı kabul edildi, tek sonuç satırı) ve 8 eşzamanlı başlatma (tek saat) denendi, hepsi geçti (2026-10-06).
> Faz 6 notları (2026-10-06): Günlük bulmaca dil başına ayrı (TR ve EN), ikisi de oynanabilir, gün serisi herhangi birini bitirmekle sayılır. Tahmin sözlüğü sunucuda denetlenmez, uygulama kendi listesiyle önce kontrol eder (yazım hatası tahmin hakkı yemez). Sonuç yerelde de hemen kaydedilir (seri anında güncellenir), sonra buluttan gelen aynı sonuç yok sayılır. Veritabanı v3 (`duration_ms`). Profil sekmesi günlük bulmacayı da gösterir (oynanan, kazanma, gün serisi, en iyi seri, seri dondurma hakkı, en iyi süre, tahmin dağılımı); günlük sonuç kartında favori kalbi vardır, favoriler listesi günlük olanları "Günlük bulmaca · süre" diye işaretler. 224 JVM testi.
**Çıkış:** Günlük bulmaca çalışıyor, süre ve skor sunucuda. **Migration'lar canlı projede, canlı doğrulama geçti. iPhone (TestFlight) doğrulaması bekliyor.**

## Faz 7 - Lider tabloları ve arkadaşlar
Amaç: Rekabet.
- [x] Kullanıcı adı seçimi (benzersiz, uygunsuz içerik filtresi): 3-16 karakter `A-Za-z0-9_`, büyük/küçük harfe duyarsız benzersiz, küçük yasaklı kelime listesi sunucuda (`blocked_word`)
- [x] Günlük hız tablosu (az tahmin, eşitlikte kısa süre) - genel, bugün ve tüm zamanlar, dil başına ayrı
- [x] Seri tabloları (güncel + en uzun) - genel; seri sunucuda `streak_stat` tablosunda tutulur (uygulamadaki `DayStreaks` kurallarının aynısı)
- [x] Arkadaş ekleme: davet kodu / bağlantı (`com.mehmtcan.brainscroll://invite?code=...`), kodla anında karşılıklı, kullanıcı adıyla istek + kabul, arkadaş listesi
- [x] Arkadaşlar arası tablolar
- [x] Önbellek: son görüntü offline'da gösterilir (hesap başına, `setting` tablosunda)
> Faz 7 notları (2026-10-06): Kararlar `docs/decisions.md` "Lider tabloları" bölümünde. Sunucu: `supabase/migrations/20261007090000_leaderboards_friends.sql` (tablolara RLS açık, politika yok, her şey fonksiyonlarla). Anonim hesaplar tabloları görür ama kullanıcı adı alamaz, tabloda ve arkadaş listesinde yer almaz (Google/Apple girişi şart). Seri tablosu dil bazlı değil çünkü seri iki dilden birini bitirmekle sayılır. Davet bağlantısı `https://playbrainscroll.com/invite?code=...` (2026-10-07): uygulama yüklüyse iOS universal link / Android app link ile açar, değilse `site/invite.html` kodu gösterir ("Uygulamada aç" ve "Kodu kopyala" düğmeleri). Doğrulama dosyaları `site/.well-known/`: `apple-app-site-association` (Team ID yazıldı, iOS'ta doğrulandı) ve `assetlinks.json` (şimdilik sadece debug imzası; Play imzası/release sertifikası eklenmeli). Özel şemalı link de çalışır (sayfadaki düğme kullanır). iOS'ta yeni `associated-domains` entitlement'ı için App ID'de Associated Domains yeteneği gerekir. Hesap birleştirme açığı (anonim hesap mevcut bir Google hesabına geçerse günlük sonuçlar yetim kalır) hâlâ açık: tablolar yalnızca girişli hesapları saydığı için etkisi sınırlı, ama merge RPC'si düşünülmeli. Testler: `supabase/tests/verify_leaderboards.mjs` (73 kontrol), canlı kontrol `live_social_check.py`, istemci `SocialViewModelTest` (16), `SocialJsonTest` (8), `SocialUiTest` (7).
**Çıkış:** Arkadaşınla günlük bulmacada yarışabiliyorsun. **Migration canlıda, canlı kontrol geçti (2026-10-07). TestFlight'ta kullanıcı adı, tablolar, arkadaşlık ve https davet linki (universal link) doğrulandı.**

## Faz 8 - Cilalama
Amaç: Uygulamayı hissettiren ve herkes için kullanılabilir hâle getirmek. **Mağaza yayını bu fazın dışında** (aşağıda "Yayın (ertelendi)").
- [x] Haptik (tasarım §6): `ui/haptics` (Android `performHapticFeedback`, iOS Taptic Engine, masaüstü sessiz). Tuş ve sekme/kalp = hafif, reddedilen tahmin ve kayıp = uyarı, kazanma = başarı; açılışta zaten bitmiş bulmaca sessiz. `HapticsUiTest` (7). "Orta" (doğru cevap/eşleşme) Sudoku ve Hafıza gelince kullanılacak. Haptiği kapatma ayarı yok, ayarlar ekranı gelince eklenir
- [x] Animasyon cilası: `ui/motion`. Harf "pop" (overshoot), seri chip'i artınca pop, sonuç kartı kayarak/solarak girer, günlük kazanmada ve her 7. gün serisinde konfeti (sabit tohumlu, testlenebilir). Sistem "hareketi azalt" ayarı (Android: animasyonları kaldır, iOS: Reduce Motion) çevirme, sarsma, pop, nabız ve konfetiyi kapatır. Zaten bitmiş bulmaca tekrar kutlanmaz. `MotionUiTest` (4), `ConfettiUiTest` (2). Bilinen küçük kusur: aynı gün ikinci dilde bitirince 7. gün kilometre taşı konfetisi tekrar çıkar
- [x] Erişilebilirlik (tasarım §9): ekran okuyucu etiketleri (karo "A harfi, doğru yerde", tuşlar, kalp, seri chip'leri, sekme "seçili", dil seçimi, bildirimler canlı bölge olarak okunur), 48 dp dokunma alanı (chip ve küçük düğmeler), büyük yazıda taşma düzeltmeleri (sekme çubuğu 1,3x ile sınırlı, filtre chip'leri alt satıra geçer, istatistik kutuları 2x2), yüksek kontrast (Android "high_text_contrast_enabled", iOS Increase Contrast: daha parlak ikincil metin, daha kalın çerçeve). `AccessibilityUiTest` (10, ekran görüntüleri 40-45). Gerçek ekran okuyucuyla (TalkBack, VoiceOver) cihazda denenmedi; Sudoku, Hafıza, Satranç etiketleri o oyunlarla gelecek
- [x] Çökme ve analitik raporlama (gizlilik uyumlu, üçüncü taraf SDK yok): Supabase'e kendi tablolarımıza yazılır (`20261009090000_telemetry.sql`: `app_event`, `crash_report`; kullanıcı/cihaz kimliği ve IP yok, uygulama sadece ekleyebilir, geri okuyamaz, 90 gün sonra `purge_telemetry()`). Olaylar sabit bir listeden: app_open, tab_viewed, daily_started/finished, endless_finished, signed_in, friend_added, account_deleted. Çökme: Kotlin'deki yakalanmamış hata yerelde saklanır, sonraki açılışta gönderilir (yerel/native çökmeler için App Store Connect ve Play Console). Profil'de "BrainScroll'u geliştirmeye yardım et" anahtarı (varsayılan açık, kapatınca bekleyenler de silinir, hesap silinse de seçim kalır). Gizlilik politikası TR/EN güncellendi. `verify_telemetry.mjs` (27), `TelemetryRecorderTest` (11), `TelemetryUiTest` (3). **Migration henüz canlıya itilmedi.** Çökme verisini okumak için Supabase SQL editörü: `select at, platform, app_version, kind, message from crash_report order by at desc`
- [x] Hesap silme akışı: sunucuda `delete_my_account()` (`20261008090000_delete_account.sql`, auth kullanıcısını siler, `on delete cascade` ile sonuçlar, favoriler, günlük oturumlar, kullanıcı adı, arkadaşlıklar ve seri de gider), uygulamada Profil > Hesabı sil (iki adımlı onay, yalnızca Google/Apple hesabında). Sunucu silinince cihazdaki veri de silinir (dil seçimi hariç), sonra yeni anonim hesap açılır; sunucuya ulaşılamazsa hiçbir şey silinmez. `verify_delete.mjs` (11), `DeleteAccountUiTest` (4), `GameRepositoryTest`. **Migration henüz canlıya itilmedi.** Apple ile girişte hesap silinirken Apple belirtecinin iptali (token revocation) yok: Apple'ın kuralı, bir Edge Function ve Apple özel anahtarı gerektirir, Yayın bölümüne taşındı
- [x] Bilinen eksikler:
  - Sonsuz akışta 30 dk hareketsizlik sonrası oturum sıfırlama: atlama hakkı geri gelir (`EndlessFeed.startNewSessionIfIdle`, akış ekranı açılınca, uygulama öne gelince ve dakikada bir kontrol eder). Seri ve atlanmış bulmacalar korunur. Dil kilidi oturumla açılmaz (yalnızca atlama hakkı sıfırlanır). `EndlessFeedSessionTest` (6)
  - Profil günlük istatistikleri dil bazlı: Günlük bölümünde İkisi / EN / TR seçimi; oynanan, kazanma oranı, en iyi süre ve tahmin dağılımı seçilen dile göre, gün serisi iki dilde birlikte (not düşülür). `ProfileLanguageUiTest`
  - Hesap birleştirme (`20261010090000_account_merge.sql`): anonim hesap mevcut bir Google/Apple hesabına geçince günlük sonuçlar yetim kalmaz. İki adım: anonimken tek kullanımlık bilet (30 dk, yalnızca özeti saklanır), girişten sonra bileti teslim edince sunucu sonuçları, günlük oturumları, favorileri taşır, seriyi baştan hesaplar ve anonim hesabı siler. Aynı gün ve dilde iki sonuç varsa girişli hesabınki kalır. İstemci: giriş düğmesine basınca bilet alınır ve cihazda saklanır (tarayıcı gidiş-dönüşü uygulamayı kapatabilir), hesap değişince teslim edilir, ulaşılamazsa sonraki açılışta yeniden denenir. `verify_merge.mjs` (24), `AccountMergeUiTest` (6). **Migration henüz canlıya itilmedi**
**Çıkış:** Cilalı, erişilebilir uygulama; hesabını silebiliyorsun.

## Yayın (ertelendi)
Faz 8'den çıkarıldı (2026-10-07), vakti gelince ayrı faz olarak ele alınır.
- [ ] Mağaza varlıkları: ikon, ekran görüntüleri, açıklamalar (TR/EN), gizlilik beyanı
- [ ] Supabase plan kararı (duraklatma riski), yedekleme
- [x] Android: `assetlinks.json` içine Play imza sertifikasının SHA-256 parmak izi eklendi (26 Kasım 2026, siteyi deploy etmek gerekir)
- [ ] Apple ile giriş yapmış hesap silinirken Apple belirtecini iptal et (Edge Function + Apple anahtarı; App Store kuralı)
- [x] App Store: 1.0 yayında (onaylandı), 1.1 incelemeye gönderildi (29 Kasım 2026)
- [ ] Google Play (29 Kasım 2026 durumu):
  - [x] Ürünler (Pro, 2 ipucu paketi), dahili test kanalı, "Uygulama içeriği" formları (gizlilik, reklam yok, derecelendirme, hedef kitle 13+, veri güvenliği, finans/sağlık hayır, tacirlik evet), imzalı AAB (1.1, versionCode 3), Play görselleri (`docs/store-assets/play/`: 512 simge, 1024x500 feature graphic) hazır.
  - [x] **Kapalı test** sürümü incelemeye gönderildi. İnceleme bekleniyor.
  - Play'e çıkacak sürüm artık **1.2** (`versionCode 4`, 2026-12-01). Android sürüm notu (1.1 metni + yeni diller), güncellenecek ekran görüntüleri (1 ve 7): `decisions.md` "BrainScroll 1.1: kararlar", "Google Play" maddesi. Eski 1.1 yükleme rehberi silindi.
  - [ ] Kapalı test yayına çıkınca: **12 test kullanıcısı** bul, davet et (Play hesabı e-postaları ya da Google grubu), hepsi kabul etsin; testi **kesintisiz en az 14 gün** sürdür (kullanıcı sayısı 12'nin altına düşmemeli). Henüz bir girişimde bulunulmadı.
  - [ ] 14 gün dolunca Play Console'dan **üretime başvur** (test geri bildirimi soruları cevaplanır), onay sonrası üretim sürümü yayınla.
  - [ ] Yayından sonra: ana sayfadaki "Yakında Google Play'de" rozetini gerçek bağlantıya çevir, Reels evre 2 (bkz. `oyun-reelleri-plan.md`).
**Çıkış:** Mağazalarda yayında v1.0.

### App Store hazırlık bulguları (25 Kasım 2026)
- [x] `iosApp/iosApp/PrivacyInfo.xcprivacy` eklendi (gizlilik bildirimi: izleme yok, toplanan veri türleri, kullanılan sistem API'leri). Eksikliği ITMS-91053 uyarısına ve reddedilmeye yol açıyordu. Gizlilik sayfası ve App Store Connect gizlilik cevaplarıyla birebir aynı kalmalı.
- [x] **Apple belirteci iptali** (Kural 5.1.1(v)) KODLANDI (25 Kasım 2026), canlıya itilmedi: iOS girişinden gelen yetki kodu `apple-token` Edge Function'ına gider (`supabase/functions/apple-token`: `apple.ts` Apple çağrıları ve ES256 istemci gizlisi, `handler.ts` kurallar, `index.ts` bağlantılar), kod refresh token'a çevrilip `apple_token` tablosunda (yalnızca servis rolü okur) saklanır; hesap silinirken önce Apple'a iptal edilir, Apple reddederse hesap SİLİNMEZ (kullanıcı tekrar dener). Eski Apple hesaplarında saklı belirteç yoktur: iptal edilecek bir şey yok sayılır. Test: `verify_apple_token.mjs` (24 kontrol, sahte Apple). **Gerçek Apple'a karşı denenmedi**: canlıya aldıktan sonra TestFlight'ta bir Apple hesabı açıp silmek gerekir. Kullanıcıdan gerekenler (yapılmadı): Apple Developer > Keys'te "Sign in with Apple" anahtarı (.p8), Key ID, Team ID; sonra `supabase secrets set APPLE_TEAM_ID=... APPLE_KEY_ID=... APPLE_PRIVATE_KEY="$(cat AuthKey_XXXX.p8)"`, `supabase db push`, `supabase functions deploy apple-token`.
- [x] **iPad ve yön** (25 Kasım 2026): proje yalnızca iPhone (`TARGETED_DEVICE_FAMILY = 1`) ve iPhone'da yalnızca dikey. iPad ekran görüntüsü gerekmez. Android'e dokunulmadı.
- [x] **Kullanıcı adı denetimi (Kural 1.2)** (25 Kasım 2026): sunucuda zaten yasaklı kelime filtresi vardı (`username_blocked`, rakam hilelerini de çözer); `20261125120000_more_blocked_words.sql` listeyi genişletti (`verify_blocked_words.mjs`), sıralama ve arkadaşlar sayfasının altına "Uygunsuz bir kullanıcı adı mı gördün? Bildir" bağlantısı eklendi (e-postaya açılır, `theRanksPageHasAWayToReportAUsername`). **Migration henüz canlıya itilmedi.**
- [ ] App Store Connect: ad, alt başlık, anahtar kelimeler, açıklama (TR/EN), ekran görüntüleri, yaş sınıfı, gizlilik etiketleri, destek/gizlilik/pazarlama adresleri, inceleme notu, üç uygulama içi ürünü sürüme bağlama, fiyat ve ülkeler, sürüm yayın şekli.
- [x] Geçici önizleme kodları kaldırıldı (`PREVIEW_STREAK_OFFER`, `PREVIEW_STORE_WITHOUT_KEY`, `ProController.previewSet`). Android'de anahtar yoksa mağaza hiç görünmez.

## Faz 9 - Hafıza eşleştirme ve karışık akış
Amaç: İkinci oyun ve akışın çok oyunlu hale gelmesi. Kararlar `docs/decisions.md` "Hafıza eşleştirme ve karışık akış".
- [x] 9a Alan mantığı: `GameKind`, `MemoryGame` (kurallar: 12 kart, 6 çift, 6. hatada kayıp), `MemoryRound` (süre = hamle araları toplamı, her aralık en fazla 10 sn; kayıt/geri yükleme), ortak `FeedRound`/`PageSnapshot`, `EndlessFeed` çok oyunlu (her sayfadan sonra `games` listesindeki sıradaki oyun; yeniden başlatmada sıra korunur), kalıcılık (mevcut `in_progress_round` ve `game_result` tabloları, `game` sütunu; şema değişikliği yok, hafıza için `answer` = kart dizilimi, `guesses` = açılan kartlar), senkron (bilinmeyen oyun satırları atlanır), istatistik (`computeStats(game=...)`, `computeMemoryStats`). Testler: `MemoryGameTest` (16), `MemoryRoundTest` (12), `MixedFeedTest` (19), `MemoryStatsTest` (6), `MemoryPersistenceTest` (7)
- [x] 9b Arayüz: `ui/memory` (`CardShapes` 8 şekil koddan çizilir, `MemoryCard` yatay eksende çevirme, `MemoryPage` tahta/sayaçlar/sonuç kartı), akış sayfası oyuna göre (`FeedScreen`), haptik (açma hafif, eşleşme orta, hata uyarı, bitiş), hareketi azalt, erişilebilirlik ("Kapalı kart, 7. konum", şekil adları TR/EN), yanlış çift ~1 sn görünür ya da sonraki dokunuşla kapanır. `MemoryUiTest` (7, ekran görüntüleri 80-85)
- [x] 9c Profil (Hafıza eşleştirme bölümü: oynanan, kazanma, en iyi süre, en az hamle), favori satırı, telemetri (`game`, `moves`), `docs/faz9-test-listesi.md`. Sunucu tarafı değişmedi (yeni migration yok). **Cihazda test bekliyor**
**Çıkış:** Akışta kelime ve hafıza dönüşümlü geliyor, ikisi de kaydediliyor ve TestFlight'ta doğrulandı.

## Faz 10 - Renk tüpleri
Amaç: Üçüncü oyun. Kararlar `docs/decisions.md` "Renk tüpleri". Sunucu tarafı değişmedi (yeni migration yok).
- [x] 10a Alan mantığı: `GameKind.Tubes`, `TubesGame` (kurallar: 5 renk x 4 birim, 7 tüp, 2 boş; dökme, geri al, yeniden başlat; her tahta çözülebilir, `canSolve` ile doğrulanır), `TubesRound` (süre = eylem araları toplamı, her aralık en fazla 15 sn; eylem günlüğüyle kayıt/geri yükleme), `EndlessFeed` (`pour`/`undo`/`restart`), sunucu sınırları için biten sonuçta `guesses` = yalnızca hamle sayısı, `FinishedRound.moveCount`, istatistik (`computeTubesStats`). Testler: `TubesGameTest`, `TubesRoundTest`, `TubesFeedTest`, `TubesStatsTest`, `TubesPersistenceTest`
- [x] 10b Arayüz: `ui/tubes/TubesPage` (tüpler, seçilen tüp yukarı kalkar, her renk dolgu + şekil, geri al / yeniden başlat, sonuç kartı), akış, Ana Sayfa ve kişiselleştirme çipleri, Profil istatistikleri ve favori satırı, haptik, erişilebilirlik (tüp içeriği alttan okunur), telemetri (`game=tubes`, `moves`). `TubesUiTest` (5, ekran görüntüleri 90-93)
- [ ] 10c Cihazda test (`docs/faz10-test-listesi.md`)
**Çıkış:** Akışta kelime, hafıza ve renk tüpleri dönüşümlü geliyor, üçü de kaydediliyor.

## Faz 11 - Mayın tarlası
Amaç: Dördüncü oyun. Kararlar `docs/decisions.md` "Mayın tarlası". Sunucu tarafı değişmedi (yeni migration yok).
- [x] 11a Alan mantığı: `GameKind.Mines`, `MinesGame` (8x8, 10 mayın; mayınlar ilk açışta yerleşir, ilk hücre ve komşuları mayınsız; açma, bayrak, chord, taşma açma), `MinesSolver` (saf mantık çözücü: tek sayı + altküme kuralı), tahta `seed` + ilk hücreden belirlenir ve **tahminsiz çözülebilir** (`solvableByLogic` ile doğrulanır), `MinesRound` (süre = eylem araları toplamı, her aralık en fazla 15 sn; eylem günlüğüyle kayıt/geri yükleme), `EndlessFeed` (`openCell`/`flagCell`/`chordCell`), istatistik (`computeMinesStats`). Testler: `MinesGameTest`, `MinesRoundTest`, `MinesFeedTest`, `MinesStatsTest`, `MinesPersistenceTest`
- [x] 11b Arayüz: `ui/mines/MinesPage` (hücreler, dokun = aç, uzun bas = bayrak, bayrak modu düğmesi, sayıya çift dokun = chord, sonuç kartı), ortak `RoundIconButton`, akış, Ana Sayfa ve kişiselleştirme çipleri, Profil istatistikleri ve favori satırı, haptik, erişilebilirlik (hücre konumu ve durumu okunur, tıklama ve uzun tıklama eylemleri), telemetri (`game=mines`, `moves`). `MinesUiTest` (7, ekran görüntüleri 100-106)
- [ ] 11c Cihazda test (`docs/faz11-test-listesi.md`)
**Çıkış:** Akışta kelime, hafıza, renk tüpleri ve mayın tarlası dönüşümlü geliyor, dördü de kaydediliyor.

## Faz 12 - Sudoku
Amaç: Beşinci oyun. Kararlar `docs/decisions.md` "Sudoku". Sunucu tarafı değişmedi (yeni migration yok). Zorluk seviyeleri sonra (üretici `clues` parametresini şimdiden alıyor).
- [x] 12a Oyun mantığı: `GameKind.Sudoku`, `SudokuGenerator` (tohumdan 9x9 tahta, 36 ipucu, yalnızca tekli kurallarla çözülebilir = tek çözüm), `SudokuGame` (yanlış sayı = hata, 3. hata kaybettirir, doğru sayı kalıcı, notlar ve kendiliğinden not temizleme, silgi), `SudokuRound` (süre = eylem araları toplamı, her aralık en fazla 30 sn; eylem günlüğüyle kayıt/geri yükleme), `EndlessFeed` (`placeDigit`/`toggleNote`/`eraseCell`), istatistik (`computeSudokuStats`). Testler: `SudokuGameTest`, `SudokuRoundTest`, `SudokuFeedTest`, `SudokuStatsTest`, `SudokuPersistenceTest`
- [x] 12b Arayüz: `ui/sudoku/SudokuPage` (tahta, hücre seçimi ve vurgular, sayı tuşları, silgi, notlar düğmesi, hata sayacı, sonuç kartı), akış, Ana Sayfa ve kişiselleştirme çipleri, Profil istatistikleri ve favori satırı, "Nasıl Oynanır?" metni, haptik (doğru orta, yanlış uyarı), erişilebilirlik (hücre konumu ve durumu okunur), telemetri (`game=sudoku`, `moves`). `SudokuUiTest` (6, ekran görüntüleri 120-124) ve `HowToPlayUiTest`
- [ ] 12c Cihazda test (`docs/faz12-test-listesi.md`)
- [ ] 12d Zorluk seviyeleri (sonra): ipucu sayısı ve gerekirse ileri teknikler, seviye seçimi

**Çıkış:** Akışta kelime, hafıza, renk tüpleri, mayın tarlası ve sudoku dönüşümlü geliyor, beşi de kaydediliyor.

## Faz 13 - Işıkları söndür
Amaç: Altıncı oyun. Kararlar `docs/decisions.md` "Işıkları söndür". Sunucu tarafı değişmedi (yeni migration yok).
- [x] 13a Oyun mantığı: `GameKind.Lights`, `LightsGame` (5x5, dokunma hücreyi ve 4 komşusunu çevirir; tahta sönük tahtadan 7 dokunuşla geriye doğru üretilir = her zaman çözülebilir; baştan başla), `LightsRound` (süre = eylem araları toplamı, her aralık en fazla 15 sn; eylem günlüğüyle kayıt/geri yükleme), `EndlessFeed` (`tapLight`/`restartLights`), istatistik (`computeLightsStats`). Testler: `LightsGameTest`, `LightsRoundTest`, `LightsFeedTest`, `LightsStatsTest`, `LightsPersistenceTest`
- [x] 13b Arayüz: `ui/lights/LightsPage` (ışık ızgarası, hamle ve "en çok" göstergesi, baştan başla düğmesi, sonuç kartı), akış, Ana Sayfa ve kişiselleştirme çipleri, Profil istatistikleri ve favori satırı, "Nasıl Oynanır?" metni, haptik, erişilebilirlik, telemetri (`game=lights`, `moves`). `LightsUiTest` (4, ekran görüntüleri 130-132) ve `HowToPlayUiTest`
- [ ] 13c Cihazda test (`docs/faz13-test-listesi.md`)
- [ ] 13d Zorluk seviyeleri (sonra): tahta boyu ve dokunuş sayısı

**Çıkış:** Akışta kelime, hafıza, renk tüpleri, mayın tarlası, sudoku ve ışıkları söndür dönüşümlü geliyor, altısı da kaydediliyor.

## Faz 14 - Kayan bulmaca
Amaç: Yedinci oyun. Kararlar `docs/decisions.md` "Kayan bulmaca". Sunucu tarafı değişmedi (yeni migration yok).
- [x] 14a Oyun mantığı: `GameKind.Slide`, `SlideGame` (3x4, 11 taş; boşlukla aynı hizadaki taşa dokunmak arada kalanlarla birlikte kaydırır = 1 hamle; tahta bitmiş resimden geçerli kaydırmalarla karıştırılır = her zaman çözülebilir; baştan başla), `SlideRound` (süre = eylem araları toplamı, her aralık en fazla 15 sn; eylem günlüğüyle kayıt/geri yükleme), `EndlessFeed` (`slideTile`/`restartSlide`), istatistik (`computeSlideStats`). Testler: `SlideGameTest` (gerçek bir IDA* çözücüyle çözülebilirlik), `SlideRoundTest`, `SlideFeedTest`, `SlideStatsTest`, `SlidePersistenceTest`
- [x] 14b Arayüz: `ui/slide/SlidePage` (kayarak giden taşlar, yerindeki taş yeşil, hamle sayacı, baştan başla düğmesi, sonuç kartı), akış, Ana Sayfa ve kişiselleştirme çipleri, Profil istatistikleri ve favori satırı, "Nasıl Oynanır?" metni, haptik, erişilebilirlik, telemetri (`game=slide`, `moves`). `SlideUiTest` (5, ekran görüntüleri 140-142) ve `HowToPlayUiTest`
- [ ] 14c Cihazda test (`docs/faz14-test-listesi.md`)
- [ ] 14d Zorluk seviyeleri (sonra): tahta boyu ve karıştırma

**Çıkış:** Akışta yedi oyun dönüşümlü geliyor, yedisi de kaydediliyor.

## Faz 15 - Hedef sayı
Amaç: Sekizinci oyun (kuralları oyun sahibinden). Kararlar `docs/decisions.md` "Hedef sayı". Sunucu tarafı değişmedi (yeni migration yok).
- [x] 15a Oyun mantığı: `GameKind.Target`, `Op` (dört işlem, yalnızca sıfırdan büyük tam sayı sonuç), `TargetGenerator` (tohumdan 4 sayı; geçerli hamlelerle yapılabilen her değeri ve en az işlem sayısını genişlik öncelikli aramayla bulur; hedef 10-99, başlangıç sayısı değil, en az 2 işlem; "en az" kesin en iyi), `TargetGame` (iki sayıyı işlemle birleştir, her sayı bir kez, geri al, baştan başla), `TargetRound` (tahta açıkça `2367>48` diye kaydedilir; süre = eylem araları toplamı, her aralık en fazla 15 sn; eylem günlüğüyle kayıt/geri yükleme), `EndlessFeed` (`combineNumbers`/`previewNumbers`/`undoNumbers`/`restartNumbers`), istatistik (`computeTargetStats`). Testler: `TargetGeneratorTest` (kaba kuvvet çapraz kontrol, en az işlem sayısının kesinliği, çözücüyle çözüm), `TargetGameTest`, `TargetRoundTest`, `TargetFeedTest`, `TargetStatsTest`, `TargetPersistenceTest`
- [x] 15b Arayüz: `ui/target/TargetPage` (hedef kartı, sayı taşları, son üç işlem, işlem tuşları, geri al ve baştan başla, sonuç kartı), akış, Ana Sayfa ve kişiselleştirme çipleri, Profil istatistikleri ve favori satırı, "Nasıl Oynanır?" metni, haptik, erişilebilirlik, telemetri (`game=target`, `moves`). `TargetUiTest` (5, ekran görüntüleri 150-153) ve `HowToPlayUiTest`
- [ ] 15c Cihazda test (`docs/faz15-test-listesi.md`)
- [ ] 15d Zorluk seviyeleri (sonra): en az işlem, hedef aralığı

**Çıkış:** Akışta sekiz oyun dönüşümlü geliyor, sekizi de kaydediliyor.

## Faz 16 - Boru bağla
Amaç: Dokuzuncu oyun. Kararlar `docs/decisions.md` "Boru bağla". Sunucu tarafı değişmedi (yeni migration yok).
- [x] 16a Oyun mantığı: `GameKind.Pipes`, `PipesGenerator` (rastgele Kruskal ile 5x5 ağaç, derece en çok 3; karıştırma; **kesin "en az"** için geri izleme; `minPar` 15), `PipesGame` (saat yönünde çeyrek dönüş, açık uç yoksa kazanç, baştan başla), `PipesRound` (tahta açıkça 25 onaltılık hane; süre = eylem araları toplamı, her aralık en fazla 15 sn; eylem günlüğüyle kayıt/geri yükleme), `EndlessFeed` (`turnPipe`/`restartPipes`), istatistik (`computePipesStats`). Testler: `PipesGeneratorTest` (ağaç özellikleri, 3x3 kaba kuvvet çapraz kontrol, "en az"ın gerçek çözüm olması), `PipesGameTest`, `PipesRoundTest`, `PipesFeedTest`, `PipesStatsTest`, `PipesPersistenceTest`
- [x] 16b Arayüz: `ui/pipes/PipesPage` (borular, yeşil/gri halkalı uçlar, dönüş animasyonu, hamle ve "en az" göstergesi, baştan başla düğmesi, sonuç kartı), akış, Ana Sayfa ve kişiselleştirme çipleri, Profil istatistikleri ve favori satırı, "Nasıl Oynanır?" metni, haptik, erişilebilirlik, telemetri (`game=pipes`, `moves`). `PipesUiTest` (4, ekran görüntüleri 160-162) ve `HowToPlayUiTest`
- [ ] 16c Cihazda test (`docs/faz16-test-listesi.md`)
- [ ] 16d Zorluk seviyeleri (sonra): tahta boyu ve en az eşiği

**Çıkış:** Akışta dokuz oyun dönüşümlü geliyor, dokuzu da kaydediliyor.

## Faz 17+ - Diğer oyunlar
**Fikirler:** renk doldur, ikili bulmaca (Takuzu), kelime avı, hanoi kuleleri, dizi hafızası, örüntü tamamla, araba çıkar, satranç bulmacası. (15 bulmaca benzeri, örn. 3x4; karıştırma yalnızca geçerli hamlelerle yapılır, yani çözülebilir; hamle ve süre skor). İkisi de Mayın tarlası/Sudoku kalıbıyla eklenir.

Her oyun `Game` arayüzünü ve `FeedRound`'u uygular; her biri için günlük + sonsuz mod kararı ayrıca alınır. Görsel tasarımlar [design.md](design.md) içinde tokenlarla tanımlıdır.

### Satranç bulmacası - teknik notlar

Dört oyun içinde teknik olarak en ağır olanı. Kendi alt fazı olarak (Faz 17c gibi) ele alınmalı.

**Bulmaca kaynağı**
- [ ] Lichess açık bulmaca veritabanı (CC0, CSV). Alanlar: `PuzzleId, FEN, Moves, Rating, RatingDeviation, Popularity, NbPlays, Themes, GameUrl, OpeningTags`. Lisans ve alan şemasını başlamadan resmi sayfadan doğrula.
- [ ] Veri formatı: `Moves` UCI notasyonunda ve **ilk hamle rakibindir**. `FEN` rakibin ilk hamlesinden önceki pozisyondur. Oyuncunun gördüğü pozisyon bu hamle uygulandıktan sonraki pozisyondur, çözüm ikinci hamleden başlar.
- [ ] Veritabanı milyonlarca bulmaca içerir, uygulamaya **seçilmiş bir alt küme** gömülür (puan aralığı ve temaya göre, ör. birkaç bin bulmaca). Yeni içerik Supabase üzerinden indirilebilir.
- [ ] Zorluk eşlemesi: bulmaca puanı -> Kolay/Orta/Zor bantları. Sonsuz akışta oyuncunun başarısına göre uyarlanabilir.

**Kural motoru (en büyük iş)**
- [ ] Hamle üretimi, hamle uygulama, şah çekme/mat/pat tespiti, rok, en passant, terfi, FEN okuma/yazma `commonMain` içinde yazılır.
- [ ] Doğrulanmış bir KMP satranç kütüphanesi bilinmiyor. JVM kütüphaneleri (`expect/actual` ile) iOS'ta çalışmaz. **Öneri: kendi motorumuzu yaz**, böylece her iki platformda aynı çalışır ve Kotlin öğrenmek için iyi bir alıştırma olur. Başlamadan önce güncel KMP seçeneklerini yeniden araştır.
- [ ] Doğrulama: **perft testleri** (bilinen pozisyonlarda hamle sayısı sabit olmalı) ve örnek bulmacaların tüm hamle dizisini oynatıp her adımın yasal, sonunun beklenen sonuç olduğunu kontrol eden testler.
- [ ] Sonuç kartındaki "Re8#" için SAN (cebirsel notasyon) üretimi gerekir: belirsizlik giderme ve şah/mat işaretleri dahil. İlk sürümde atlanıp yalnızca UCI ya da basit notasyon gösterilebilir.

**Çözüm doğrulama**
- [ ] Oyuncunun hamlesi bulmacanın çözüm hamlesiyle karşılaştırılır. Mat bulmacalarında Lichess gibi **alternatif matlar da doğru sayılır**. Çok hamleli bulmacada her doğru hamleden sonra rakibin karşılığı otomatik oynanır.
- [ ] Yanlış hamle: kısa uyarı animasyonu ve haptik, doğru cevap serisini bozar (karar: ilk yanlış bozar mı, bir deneme hakkı mı olur; Faz 17c başında netleştirilecek).
- [ ] İpucu: kaynak karesini vurgular. İpucu kullanılan çözüm sıralamaya girmez, seriyi bozmaz (öneri).

**Günlük bulmaca ve adalet**
- [ ] Lichess çözümleri **kamuya açık** olduğu için, günlük satranç bulmacasında cevabı gizlemek (Faz 6'daki gibi) hile koruması sağlamaz, ayrıca bir satranç motoru da bulmacayı çözer. **İlk sürümde satranç sıralamalı günlük bulmacaya girmez**, yalnızca sonsuz akışta ve istatistiklerde yer alır. Sıralamaya katma kararı ayrıca alınır.

**Arayüz**
- [ ] Taş seti: repoya (MIT) uygun, açık lisanslı bir set seç ve lisansı doğrula. Unicode satranç sembolleri platforma göre farklı çizildiği için kullanılmaz. Taşlar vektör (SVG/`ImageVector`) olarak gömülür.
- [ ] Tahta `Canvas` ile ya da 64 kareyi tek bir yerleşimde çizen bir bileşenle yapılır. Her hamlede yalnızca değişen kareler yeniden çizilsin.
- [ ] Etkileşim: dokun-dokun ve sürükle-bırak. Terfi seçimi için küçük bir seçici. Siyah oynuyorsa tahta çevrilir. Koordinat gösterimi ayarlardan açılıp kapanır.
- [ ] Kaydırma jesti çakışması: tahta üzerindeki sürükleme dikey sayfa kaydırmasını tetiklememeli (tahta bölgesi kaydırmayı yutar, oyun bitince serbest kalır).
- [ ] Erişilebilirlik: kare ve taş sesli okunur ("e1, beyaz kale"), hamle duyurulur.

**Test ve doğrulama**
- [ ] Kural motoru birim testleri `commonTest` içinde, Android/Desktop/iOS'ta aynı sonuçlar.
- [ ] Taş çizimi ve tahta çevirme iOS'ta TestFlight ile gözle doğrulanır.

---

## Riskler
| Risk | Önlem |
|---|---|
| Mac'siz iOS hata ayıklama zor | iOS CI ilk günden, her büyük özellikte TestFlight, günlük geliştirme Android/Desktop |
| macOS CI süresi/maliyeti | Public repo (ücretsiz), iOS işini yalnızca main ve etiketlerde çalıştır |
| Apple/Google giriş kurulumu uzun sürebilir | Hesap işleri Faz 0'da başlar |
| TR `İ/I` ve kelime listesi lisansı | Faz 2'de testli ele al, lisansı Faz 0'da doğrula |
| Supabase ücretsiz plan duraklaması | Yayından önce plan kararı (Yayın fazı) |
