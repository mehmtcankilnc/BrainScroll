# BrainScroll 1.2 planı

Yazıldı: 26 Kasım 2026. 1.1'den ayrıldı (1.1 kararları artık `docs/decisions.md` içinde, "BrainScroll 1.1: kararlar"): 1.1 küçük özellikler (kullanıcı adı, arkadaş kartı, seri penceresi, seriye göre simge), 1.2 **çok dillilik**. Her dil kendi başına çıkabilir: bir dil bitince yayınlanır, diğerlerini beklemez.

## Durum (1 Aralık 2026)
Beş dil de **kodda ve testlerde bitti** (ES, FR, PT, DE, IT): arayüz yazıları, dil seçimi alt sayfası, kelime oyunu listeleri ve klavyeleri, bayraklar, "nasıl oynanır" demoları, küçük resimler, Konu Grupları (41 konu her dilde), sunucu migration'ları (canlıda uygulandı, sıralamalar açılıyor), `Info.plist` dil listesi, lisans bildirimleri. Kararların özeti ve sayılar: `decisions.md` "BrainScroll 1.2: diller". Tüm test paketi geçiyor.
- [ ] **Cihazda gözden geçirme:** özellikle Almanca ve İtalyanca cevap kelimeleri, Konu Grupları içeriği ve yazıların doğallığı. Almanca geçerli liste küçük (3.216), nadir kelime reddedilirse büyütülür.
- [ ] **Geri çeviri belgeleri** (`docs/ceviri/<dil>.md`) ve çeviri sözlüğü: yapılmadı, kullanıcı çeviriyi cihazda gezerek gözden geçiriyor. Gerekirse yazılır.
- [x] **E) Çok dilli mağaza girişi** (2 Aralık 2026): App Store Connect ve Play Console'a yeni dillerin metinleri ve görselleri girildi: Fransızca (Fransa ve Kanada), Almanca, İtalyanca, Portekizce (Brezilya ve Portekiz), İspanyolca (İspanya ve Meksika). EN/TR için 03 ve 04 numaralı ekran görüntüleri yenilendi.
- [x] **iOS uygulama simgesi:** kodlandı ve **TestFlight'ta cihazda denendi (2 Aralık 2026)**: simgeler ana ekranda kesilmeden görünüyor, sistem kutusu her değişimde çıkıyor. Kararı `decisions.md` "F, iOS kararı": kullanıcının açtığı ayar, kapalı başlar, Profil > Uygulama simgesi. Gizli "Simge deneme" paneli iOS'ta yalnız elle başlatılan, `icon_test_panel` kutusu işaretli TestFlight derlemesinde açılır, mağaza derlemesinde kapalı. Eski ayrıntılı tasarım: `git show 2b40e40:docs/plan-1.1.md`.
- [x] **iOS 1.2 incelemeye gönderildi (2 Aralık 2026)**, panelsiz derleme (ana dal, `icon_test_panel` kapalı). **Android 1.2 yayınlanmadı:** Play kapalı testi 1.1 ile bitince (12 test kullanıcısı x 14 gün) 1.2 sürümü yayınlanacak, `versionCode` 1.1'inkinden büyük olmalı. Sürüm notları: `docs/store-whats-new-1.2.md`.
- [ ] İnceleme sonucu: Apple'ın çizili "Apple ile giriş" düğmesini kabul edip etmediğine bak. Reddederse sistem düğmesine dönülür (metin telefonun dilinde kalır).
- [ ] Sürüm 1.2 incelemeye giderken `HomeUiTest` CI'da kırmızıydı (giriş yapmamış oyuncuda "en hızlılar" yerine giriş kartı çıkıyor); test düzeltildi, push bekliyor.

**Alınan kararlar**
- Diller, sırayla: **İspanyolca, Almanca, Fransızca, Brezilya Portekizcesi, İtalyanca**. Japonca ve Korece 1.2'den sonra.
- **Kelime oyunu bu beş dilde de açık olacak**: her dil için kelime listesi hazırlanır.
- Çeviriyi sen gözden geçiriyorsun; ücretli çevirmen yok. Gözden geçirmeyi kolaylaştıran bir düzen kuruyoruz (D'de).
- Dil seçimi: uzayan liste yerine **alt sayfa**.
- 1.1'den buraya devreden: seri penceresi, simge ayarları ve diğer 1.1 metinlerinin yeni dillere çevirisi (D'nin çeviri işine girer).

**Açık sorular** (önerimle geçerli sayılır, itirazın yoksa)
1. **Kelime oyununun dili.** Öneri: varsayılan olarak uygulama dilini izlesin, Ayarlar'dan ayrıca değiştirilebilsin (İspanyolca arayüzde İngilizce kelime oynamak isteyen olabilir). Bugünkü ayrım (EN/TR) korunur.
2. **Kelime oyunu ekran klavyesi.** Öneri: her dilde aynı QWERTY tabanlı düzen, dile özgü harfler (`ñ`, `ä ö ü`, `ç`...) için ek tuşlar. Tek düzen daha az hata ve test.
3. **Kullanım koşulları ve gizlilik sayfaları** yeni dillerde İngilizce kalsın (hukuki metin çevirisi ayrı iş, çeviri hatası hukuki risk); mağaza metinlerinde "(… dilinde)" notu yeter. Öneri: evet, kalsın.
4. **60 ve 100 gün simgeleri** (1.1'de yok): 1.2'de ya da sonra, her biri tasarım ve onay turu ister.

---

## D) Uygulamayı çok dilli yapmak

**Hedef diller, sırayla:** İspanyolca, Almanca, Fransızca, Brezilya Portekizcesi, İtalyanca. Mevcut: Türkçe, İngilizce. (Mağaza metinleri hazır: `docs/store-listing.md`.)

### Kapsam ve gerçekler
- **Yazı kaynağı:** `shared/src/commonMain/composeResources/values/strings.xml` (şu an ~1.440 satır) ve `values-tr`. Her yeni dil için bir `values-<kod>` klasörü (`values-es`, `-de`, `-fr`, `-pt-rBR`, `-it`).
- **Dile bağlı oyun içeriği:** **Kelime bulmacası** (kelime listeleri) ve **Konu Grupları** (içerik listeleri). Günlük bulmaca Tek Çizgi, dilden bağımsız.
- **Yazı tipi:** gömülü Nunito Latin harflerini kapsar, bu beş dil için yeterli (Latin-genişletilmiş harfler: ñ, ä, ö, ü, ß, é, è, ç, ã, õ). Japonca ve Korece 1.2'de.
- **Platform ayarı:** iOS'ta `CFBundleLocalizations` (Info.plist) ve Android'de dil listesi şu an tanımlı değil; mağaza desteklenen dilleri buradan görür.
- **Uzun metinler:** Almanca ve Fransızca satırlar daha uzun: düğmeler, kartlar, "Nasıl oynanır" metinleri taşabilir; her dilde küçük ekran testi gerekir.
- **Çoğul ve sayı biçimi:** sayı içeren metinler ("%d gün", "%d ipucu") dil bilgisine göre değişir; kaynak dosyada çoğul biçimi kullanılıp kullanılmadığı denetlenecek.

### Dil seçimi: alt sayfa
Bugün `LanguageSection` ayarlarda satır satır açılan bir liste. Yedi seçenek (cihaz dili + TR, EN, ES, DE, FR, PT, IT) onu uzatır. Yeni düzen:
- Ayarlarda **tek satır**: "Uygulama dili" ve yanında o anki dil ("Español") ve ok.
- Dokununca **alt sayfa** açılır: "Cihaz dili" ve her dil **kendi adıyla** (Türkçe, English, Español, Deutsch, Français, Português, Italiano), seçili olanda onay işareti. Seçince sayfa kapanır, dil hemen değişir.
- Erişilebilirlik: her satır kendi dilinde okunur, seçili durum duyurulur; büyük yazıda liste kayar.
- Uygulamada zaten alt sayfa bileşenleri var (`StreakInfoSheet`, `SignInSheet`); biri örnek alınır.

### Kelime bulmacası listeleri (beş dilde de açık)
Her dil için iki liste gerekir: **geçerli tahminler** (oyuncunun yazabileceği 5 harfli kelimeler) ve **cevap havuzu** (günün yaygın, tanınan kelimeleri). EN ve TR'de yapılan düzen (`docs/word-lists.md`, `tools/wordlists/`) tekrar uygulanır:
- [ ] **Kaynak ve lisans araştırması her dil için, yazmadan önce.** Kabul: MPL, LGPL değişmeden, BSD/MIT, CC0, CC BY. **Dikkat:** GPL ve CC BY-SA (share-alike) uygulama ikili dosyasına gömülürken sorun çıkarabilir (App Store, MIT repo). Bu yüzden yaygın hunspell sözlüklerinin her birinin lisansı tek tek okunacak; lisansı uygun değilse Vikisözlük, açık derlemler gibi başka kaynak ya da elle derleme.
- [ ] **Harf kuralları dil başına karar:** İspanyolca `ñ` ayrı harf, aksanlı harfler (`á é í ó ú`) aksansız eşleşir mi; Almanca `ä ö ü` ayrı harf mi, `ß` nasıl; Fransızca aksan ve `ç`; Portekizce `ã õ ç`; İtalyanca aksan. Türkçedeki `İ/I` ayrımı gibi her dilin kendi harf eşlemesi testle sabitlenir.
- [ ] **Klavye:** oyunun ekran klavyesi dile göre (alfabetik ya da dilin düzeni, `ñ` ve `ä ö ü` tuşları) kararı.
- [ ] Cevap havuzu: betikle adaylar çıkarılır, ben sınıflandırırım (yaygın, nadir, özel isim, uygunsuz, çekim biçimi), sen örnekle kontrol edersin (EN/TR'de yapılan süreç).
- [ ] Yeni listeler `THIRD_PARTY_NOTICES.md`'ye eklenir, lisans ve kaynak bağlantısıyla.
- [ ] **Konu Grupları:** içerik kelime kelime çeviri olmaz, o dilin kültürüne uygun gruplar yazılır (katalog "yalnız eklenen" düzeninde kalır, bkz. bellek notu). Önce denetim: hangi gruplar dile bağlı, hangileri evrensel.

### Çeviri ve gözden geçirme (ücretli çevirmen yok)
Sen bu dillerin hepsini bilmiyorsan, gözden geçirme şu yollarla sağlam olsun:
- [ ] **Sözlük (glossary):** oyun adları, "ipucu", "seri", "sıralama", "dondurma hakkı", "Pro" gibi tekrar eden kelimeler her dilde bir kez kararlaştırılır, her yerde aynı kullanılır.
- [ ] **Geri çeviri belgesi:** her dil için `docs/ceviri/<dil>.md`: ekran ekran, her satırda İngilizce, çeviri ve **Türkçe geri çeviri**. Anlam kaymasını (yanlış anlamış ya da uydurmuş mu) bu geri çeviriyle sen yakalarsın. Üslup ve doğallık için ayrı bir bağımsız gözden geçirme turu yaparım (çeviriyi yazandan ayrı bir inceleme, hatalı kalıpları ve resmî/samimi tutarsızlığını arar).
- [ ] **Öncelik sırası:** önce satın alma, hesap silme, gizlilik gibi **hukuki ve para içeren metinler**, sonra oyun kuralları ve ipucu açıklamaları, en son küçük etiketler. Para ve hesap metinlerinde en çok titizlik.
- [ ] Kaynak dizeler değişirse çeviriler de değişir: bir **eksik/eski çeviri denetimi** (her anahtar her dilde var mı) test olarak eklenir.
- [ ] Tuhaf çeviri olasılığı yüksek yerler listesi: oyun adları (Vezirler, Çadırlar, Düğüm Çöz...), kısaltmalar, kelime oyunlarına gönderme.
- [ ] Çeviri **dil dil** yapılır ve her dilin sonunda TestFlight'ta o dille cihazda ekranlar gezilir.

### Test
- [ ] Her dilde `jvmTest` ile ana ekranlar: küçük ekran, büyük yazı, taşma denetimi (Almanca en uzun).
- [ ] Eksik dize testi (her anahtar her dilde var).
- [ ] Dil alt sayfası ve dil değiştirince ekranın yenilenmesi.
- [ ] Kelime bulmacası: her dilde harf eşleme ve liste testleri, örnek oyun akışı.

---

## E) Çok dilli mağaza girişi (D'den sonra)

- [ ] `docs/store-listing.md` (betik: `docs/store-assets/tools/build_listing.py`): App Store Connect ve Google Play'e ES, DE, FR, PT-BR, IT metinleri (hazır). Japonca ve Korece 1.2'ye ertelendi, betikte duruyor ama girilmeyecek.
- [ ] Ekran görüntüleri her dilde: `StoreScreenshotsTest` her dil için çalıştırılır (uygulamada dil varsa kendiliğinden çevrilir), başlıkların çevirisi `headlines` listesine, `make_screenshots_popout.py` her dil için.
- [ ] Videolar her dilde: ekran kayıtları o dilde alınır (`video-raw/<dil>/`), `build_video.py <dil>`, `HEAD` listesine başlıklar.
- [ ] Header görselleri: `make_header.py <dil>` (başlık metni dil başına).
- [ ] Kullanım koşulları ve gizlilik sayfaları: şu an yalnız TR/EN; yeni dillerde İngilizce sayfalara bağlanır (store-listing.md'deki not). İstenirse siteye diller eklenir.
- [ ] App Store Connect ve Play Console'da dilleri ekle, yaş sınıfı ve vergi gibi sorulara yeni bir şey çıkıp çıkmadığına bak.

---

## 1.2'den sonra
- Japonca ve Korece: mağaza metinleri hazır (anadili okuyucu şart). Yazı tipi denemesi (CJK yedek yazı tipi iki platformda), kelime bulmacası bu dillerde anlamlı değil (kapalı ya da İngilizce), çeviri gözden geçirmesi.
- Hollandaca gibi ek diller.

---


## Riskler
| Risk | Önlem |
|---|---|
| Kelime listesi lisansı (özellikle GPL ve CC BY-SA kaynaklar) | Her dil için yazmadan önce lisansı oku, uygun değilse başka kaynak ya da elle derleme |
| Çeviri kalitesi, ücretli çevirmen yok | Sözlük, geri çeviri belgesi, bağımsız gözden geçirme, para ve hukuk metinlerine öncelik |
| Uzun Almanca ve Fransızca metinler arayüzü taşırır | Her dilde küçük ekran ve büyük yazı testi |
| Kelime oyununda aksan/harf kuralları yanlış | Dil başına harf eşleme testi, EN/TR'de olduğu gibi |
