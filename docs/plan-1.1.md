# BrainScroll 1.1 planı

Yazıldı: 26 Kasım 2026, kararlarla güncellendi (aynı gün). 1.0 şu an App Review'a gidiyor; 1.1 onun üstüne yapılır. Bu belge `docs/plan.md` gibi işaretlenerek (`- [ ]`) yürütülür. **Çok dillilik ve mağazanın çok dile uyarlanması 1.2'de: [plan-1.2.md](plan-1.2.md).**

**Kapsam: A, B, C, F, G.** Küçük ve birbirinden bağımsız işler, hızlı çıkar. G mağaza görsellerinin ana başlığını değiştirir (uygulama kodu değişmez).

**Alınan kararlar**
- Sürüm bölündü: 1.1 = A kullanıcı adları, B arkadaş kartı, C seri penceresi, F seriye göre simge, G yeni ana başlık (mağaza görselleri). 1.2 = diller (D) ve çok dilli mağaza (E).
- Kullanıcı adı **16 karakterde kalır**. **Ayrılmış isimler (`brainscroll`, `admin`, `support` ...) yapılacak.**
- Arkadaş kartı: yalnız **seçenek 1 (profilde kart) ve 4 (yerel paylaşım menüsü)**. Sıralamada ada dokununca arkadaş ekleme, QR ve sekmede bildirim noktası yapılmaz.
- C'deki seri penceresi metni senin cümlelerinle kesinleşti; "kazanman şart değil" gibi bir ek yok (günlük bulmacada kaybetme yok).
- F: davranış, durumlar ve eşikler (5, 14, 30 gün, tehlikede, bozuldu) onaylandı. **Otomatik değişim iki platformda varsayılan açık**, ilk değişimden önce açıklama ekranı (F'de ayrıntılı). Simgeler **en iyi seriye göre kalıcı açılır**, **uygulamanın Ayarlar'ından** seçilir. 60 ve 100 gün simgeleri 1.2'ye (yok).
- Her F simgesi ve açıklama ekranı **tek tek senin onayına sunulur**, onaylanmadan koda bağlanmaz.
- Yeni dillerle ilgili sorular (kelime dili, klavye, hukuki sayfalar) 1.2 planına geçti.

**Sıra:** C seri penceresi, A kullanıcı adları, B arkadaş kartı, F seriye göre simge (önce cihazda deneme, sonra simge ve açıklama ekranı tasarımı ve onay). F'nin tasarım onayı diğerleriyle paralel yürüyebilir, ama F'nin kodu için cihaz denemesi bitmiş olmalı.

---

## A) Kullanıcı adları

### Bugünkü durum (kodda doğrulandı)
- İsim istemcide üretiliyor: `shared/.../social/RandomUsername.kt`. 22 renk x 24 hayvan x 000-999 = **528.000 kombinasyon** ("redpanda051").
- Atama, oyuncu üye olunca `SocialViewModel.assignRandomUsername()` ile: sunucudaki `set_username(...)` çağrılır, dolu (PT409) ya da yasak (PT422) ise **en fazla 6 kez** başka isim denenir (`RANDOM_NAME_TRIES`). 6 deneme de tutmazsa oyuncu isimsiz kalır (Sıralama sekmesi elle seçtirir).
- **Benzersizlik zaten sunucuda garantili:** `profile` tablosunda `create unique index profile_username_lower on profile (lower(username))`. İki kişi aynı ismi (büyük/küçük harf farkı dahil) alamaz. Aynı anda iki istek gelirse biri `unique_violation` alır, `PT409 username taken` döner.
- Biçim kuralı (tablo `check` + `isValidUsername`): 3-16 karakter, yalnız `A-Z a-z 0-9 _`. **16'da kalıyor.**

### Sorun
Dolu isimlerin oranı N/528.000 ile artıyor. 100 bin kullanıcıda ilk deneme %19 dolu, 6 denemenin hepsinin dolu çıkma olasılığı ~%0,005 (sorun yok). 300 bin kullanıcıda ilk deneme %57 dolu, **hepsi dolu olasılığı ~%3,4** (isimsiz kalan oyuncu). Bugün sorun yok, ölçek büyüyünce başlıyor; ayrıca isimler hep "renk+hayvan+üç hane" olduğundan sıkıcı ve birbirine benziyor. Her denemede bir sunucu turu da harcanıyor.

### Çözüm
1. **İsmi sunucuda üret.** Yeni SQL fonksiyonu `assign_random_username()`: tek çağrıda, sunucu içinde döngüyle boş ve yasak olmayan bir isim bulur, kaydeder, döner. İstemcide deneme-yanılma ve `RANDOM_NAME_TRIES` kalkar; yarış durumu tek yerde çözülür.
2. **Kelime havuzu bir tabloda olsun** (`name_word(kind, word)`, kind = `adjective` ya da `noun`). `blocked_word` gibi panelden eklenir, uygulama güncellemesi gerekmez. Havuz hayvan ve renkle sınırlı değil: sıfatlar (swift, calm, lucky, bold ...) ve isimler (hayvan, yiyecek, doğa, uzay, bulmaca ve oyun kelimeleri: panda, mango, comet, tile, rook ...).
3. **Boyut hedefi:** en az ~300 sıfat x ~500 isim x 4 haneli sayı = **1,5 x 10^9** kombinasyon (bugünün ~2.800 katı). Kelimeler ASCII, sıfat en çok 5, isim en çok 6 harf, 4 hane: toplam en çok 15 karakter, 16 sınırının içinde.
4. **Üretilen isim yasak kelime süzgecinden geçer** (aşağıda `username_blocked`): iki masum kelimenin birleşiminde yasak bir parça çıkarsa döngü başka isim seçer.
5. **Eski sürümler bozulmaz:** 1.0 istemcileri `set_username` ile eskisi gibi çalışır, yeni fonksiyon eklenir, hiçbir şey silinmez.
6. İsimler İngilizce kalır (ASCII zorunlu); yeni dillerde çevrilmez.

### Yasak kelime listesini sunucudan genişletmek
**Evet, uygulama güncellemesi olmadan sunucudan genişletilebiliyor** (bugün de). `public.blocked_word` tablosu sunucuda, `username_blocked()` her çağrıda tabloyu okuyor. İstemci tabloya hiç dokunmuyor (`revoke all`).

- **Panelden:** Supabase > Table Editor > `blocked_word` > Insert row > `word` (küçük harf, ASCII, Türkçe harf yok: `ı` yerine `i`, `ş` yerine `s`).
- **SQL ile:** `insert into public.blocked_word (word) values ('kelime') on conflict (word) do nothing;`
- **Eşleşme kuralı:** küçük harfe çevrilir, `_` silinir, rakam hileleri çözülür (0>o, 1>i, 3>e, 4>a, 5>s, 7>t, 8>b), sonra **parça olarak** aranır. "ass" gibi kısa bir kelime "class"ı da engeller: yalnız ayırt edici kelimeleri ekle.
- **Geriye dönük değil:** yeni kelime yalnız yeni ya da değişen isimleri etkiler. Alınmış isimleri bulmak için: `select user_id, username from public.profile p where public.username_blocked(p.username);`.
- **Test:** `select public.username_blocked('aday_isim');`

### Yapılacaklar
- **Durum (26 Kasım): kod ve testler hazır, canlıya itilmedi.** Migration `20261126090000_random_usernames.sql` (havuz 334 sıfat x 545 isim = 182.030 çift, ayrılmış isimler `support/official/helpdesk/staff/sysop` eklendi), istemci tek çağrı (`assignRandomUsername`), `RandomUsername.kt` silindi, `supabase/tests/verify_usernames.mjs` (1 milyon oyuncuyla bile isim bulunuyor), `docs/moderasyon.md` ve `supabase/tools/`. İsim biçimi artık "SwiftPanda4821". Kullanıcının yapacağı: migration'ı itmek (aşağıdaki kontrolle birlikte), cihazda yeni hesapla denemek.
- [x] Canlı sunucuda kontrol edildi (26 Kasım): `20261125120000_more_blocked_words.sql` itilmiş (`supabase migration list --remote`), `select count(*) from public.blocked_word;` = **72** (33 ilk liste + 39 ikinci liste; plandaki eski "90'ın üstü" eşiği yanlıştı). Yeni migration eklenince 77 olmalı (5 ayrılmış isim).
- [ ] Migration: `name_word` tablosu (RLS açık, istemciye kapalı), ~300 sıfat ve ~500 isim tohumu, `assign_random_username()`.
- [ ] Ayrılmış isimler (`brainscroll`, `admin`, `support`, `moderator`, `official` ... elle seçilemez): önerim **evet**, ucuz. İstemezsen söyle. Benzer görünen isim engeli (`paul`/`pau1`): **şimdilik yok**, ileride gerekirse.
- [ ] Kelime havuzunu elle gözden geçir: yalnız masum, kısa, uluslararası okunur kelimeler. Betik: havuzdaki **tüm** sıfat x isim çiftlerini (150.000) `username_blocked`'a sokar, yasak çıkanı raporlar.
- [ ] İstemci: `RandomUsername` kalkar, `assignRandomUsername()` yeni RPC'yi bir kez çağırır; hata olursa Sıralama'daki elle seçme yolu aynen kalır. 1.0 sözleşmesi (`set_username`) değişmez.
- [ ] Testler (`supabase/tests`, PGlite düzeni): iki eşzamanlı çağrı aynı ismi alamaz; üretilen isim 3-16 karakter ve `^[A-Za-z0-9_]+$`; yasak parça içeren isim hiç üretilmez; 1 milyon isim yüklüyken hâlâ isim bulunur.
- [ ] **Moderasyon yardımcıları:** `docs/moderasyon.md` (yasak kelime ekleme, taratma, bir ismi elle değiştirme SQL'leri) ve `supabase/tools/` altında hazır sorgular.
- [ ] İsteğe bağlı: uygulama içi "kullanıcı adı bildir" düğmesi (`report_username`, tabloya yazar). Bugün e-posta açılıyor, şimdilik yeterli.

---

## B) Profilde arkadaş kartı

### Bugünkü durum
- Profil sekmesi yukarıdan aşağıya: başlık ve mağaza düğmesi, kimlik kartı, (misafirse oturum açma kartı), iki seri kutusu, üç sayılık özet, "Etkinliğin" grubu, **"Sosyal ve ayarlar" grubu** (Arkadaşlar, Ayarlar). Arkadaşlar, küçük telefonlarda kaydırmadan görünmeyen yerde.
- Arkadaş sayfasında davet kodu, "Davet mesajını kopyala" (panoya kopyalar), kodla ya da isimle ekleme, gelen/giden istekler, liste var.
- **Uygulamada yerel paylaşım menüsü yok.** Davet bağlantısı (`playbrainscroll.com/invite?code=…`) var ve `applyPendingInvite` ile çalışıyor.

### Kapsam (karar: seçenek 1 + 4)
- **Profil üstünde "Arkadaşlar" kartı**, kimlik kartının hemen altında. Arkadaşı yoksa: "Birlikte oynamak daha eğlenceli" ve büyük **"Arkadaşını davet et"** düğmesi, yanında "Kullanıcı adıyla ekle". Arkadaşı varsa: avatar şeridi (en çok 4, kalanı "+N") ve "+ Ekle". Kartta bekleyen istek varsa sayısı görünür. Dokununca mevcut Arkadaşlar sayfası açılır.
- **Misafir** için kart "Arkadaşlarla oynamak için giriş yap" der ve oturum açma sayfasını açar: oturum açma kartı ile arkadaş kartı **tek kartta birleşir**, ekran büyümez.
- **Ayarlar** en altta kalır. "Sosyal ve ayarlar" grubundan Arkadaşlar satırı kalkar (kart yerine geçer).
- **Yerel paylaşım menüsü:** davet mesajı (bağlantı + kod) WhatsApp, Mesajlar vb. ile doğrudan gider. Panoya kopyalama yedek olarak kalır.
- **Yapılmayacak (karar):** sıralamada ada dokununca arkadaş ekleme, QR kod, alt çubukta bildirim noktası.

### Yapılacaklar
- [x] `ProfileScreen`: arkadaş kartı (`FriendsCard`: boş, dolu, bilinmiyor halleri; misafirde oturum açma kartı arkadaşlığı da anlatır: "Oyunlarını yedekle, arkadaşlarınla oyna"). Arkadaşlar satırı kalktı, grup etiketi "UYGULAMA / APP".
- [x] Yerel paylaşım: `ui/share/ShareText.kt` (`TextSharer`, `LocalShareText`, `expect rememberPlatformShare`), Android `ACTION_SEND` chooser, iOS `UIActivityViewController` (**iOS tarafı Windows'ta derlenemedi, Mac'te derleme ve cihaz denemesi gerekli**), masaüstünde yok (düğme çizilmez). Arkadaş sayfasında "Daveti paylaş" düğmesi, karttaki "Arkadaşını davet et" aynı menüyü açar.
- [x] Testler (`FriendsCardUiTest`): 360x640'ta kart kaydırmadan görünür (boş, dolu, istekli, misafir), paylaşım mesajı kod ve bağlantı içerir, paylaşım menüsü yokken Arkadaşlar sayfasına düşer, büyük yazı 1.6x.
- [ ] Mağaza görselleri: 7. görsel (profil) yeni karta göre yeniden üretilir.

---

## C) Seri bilgi penceresi

Ana sayfada seriye dokununca açılan pencere (`StreakInfoSheet`) ve metinleri (`streak_daily_*`).

### Bugünkü durum
Metinler: "Finish today's puzzle every day… Winning or losing doesn't matter", "If you miss a day, it starts again from zero.", "Every 15 days in a row earns a streak freeze… You can keep one at a time." (Pro: 7 günde bir, en çok üç). **Seri dondurma hakkı** altta küçük, sönük bir "0" olarak duruyor.

### Yeni metin (senin dilinle, aynı yapıda üç madde)
Ücretsiz:
1. **Her günün bulmacasını bitir, serin devam etsin.** (Günlük bulmacada kaybetme yok: oynamamak dışında seriyi bozan bir şey olmadığı için "kazanman şart değil" gibi bir ek cümle yazılmaz.)
2. **Bir günü kaçırırsan seri sıfırdan başlar.**
3. **Üst üste her 15 günde bir seri dondurma hakkı kazanırsın. Kaçırdığın günü kendiliğinden kapatır. En fazla 1 tane tutulur.**

Pro: 3. madde "Üst üste her **7** günde bir … En fazla **3** tane tutulur." (kural kodda: `FreezeRule.FREE = 15 gün / 1`, `FreezeRule.PRO = 7 gün / 3`). Pencere ücretsiz oyuncuya Pro ipucu ve düğmesini göstermeye devam eder.

### Seri dondurma göstergesi
- Pencerenin **sağ üstünde belirgin bir rozet**: kendi çizdiğimiz **seri dondurma simgesi** (buz/kar tanesi, uygulamanın çizgi simgesi diliyle, mavi) ve yanında sayı ("1"). Yanında küçük etiket: **"Seri dondurma hakkı"** (simge tek başına anlaşılmayabilir).
- 0 iken simge sönük gri, 1 ve üstünde mavi ve hafif parlak. Alt satırdaki eski "0" kalkar.
- Aynı simge ana sayfadaki "Freeze ready" rozetinde ve profildeki "Streak freezes: N" satırında da kullanılır (tutarlılık).

### Yapılacaklar
- [x] Kendi simgemiz: `FreezeIcon` (`ui/streak/FreezeIcon.kt`), Canvas ile çizilmiş kar tanesi, mavi+parlak ve sönük gri hali; ana sayfa rozetinde ve profil satırında da kullanıldı.
- [x] `StreakInfoSheet`: yeni üç madde, Pro'ya göre 3. madde (15/1 ya da 7/3), sağ üst rozet ve etiketi, eski alt satırın kaldırılması. Büyük yazıda rozet başlığın altına iner.
- [x] Metinler: `streak_daily_1..3` ve `streak_daily_3_pro` yeniden yazıldı (TR ve EN), `streak_freeze_label` eklendi; diğer dillere 1.2'de çevrilir.
- [x] Testler (`StreakInfoSheetUiTest`): ücretsiz ve Pro metni, 0 ve 1 hakla rozet, küçük ekran, büyük yazı.
- [ ] Mağaza görselleri bu pencereyi göstermiyor, yeniden üretim gerekmez.

---

## F) Seriye göre değişen uygulama simgesi

**Fikir:** ana ekrandaki uygulama simgesi (bugün tek: maskot) günlük seriye göre değişir. Seri uzadıkça maskot daha heyecanlı, motivasyonlu, güçlü olur; seri tehlikedeyken ya da bozulunca endişeli ya da kızgın bir yüz gösterir.

### Durumlar ve eşikler (onaylandı)
| Durum | Ne zaman | Simge |
|---|---|---|
| Varsayılan | seri 0-4 gün | Bugünkü maskot |
| Heyecanlı | seri 5 gün ve üstü | Heyecanlı yüz |
| Motivasyonlu | seri 14 gün ve üstü | Kararlı, enerjik poz |
| Güçlü | seri 30 gün (bir ay) ve üstü | Sabit, güçlü, çok havalı duruş |
| Tehlikede | serisi olan oyuncu bugünün bulmacasını henüz bitirmedi (akşam) | Endişeli yüz |
| Bozuldu | bir gün kaçırıldı ve seri dondurma hakkı kapatmadı | Kızgın (ya da kırgın) yüz, yeniden bir bulmaca bitirince eski seriye göre döner |

Seri **dondurma hakkı** bir günü kapattıysa seri bozulmamış sayılır: kızgın simge çıkmaz. Kural kodda zaten var (`DayStreaks`, `FreezeRule`: ücretsiz 15 gün / 1 hak, Pro 7 gün / 3 hak), simge ona bakar. Gün sınırı **İstanbul saatine göre** (günlük bulmaca herkes için aynı), cihazın yerel saatine göre değil: "akşam" ve "gün bitti" bu sınırla hesaplanır.

### Platform gerçekleri (kodda ve Apple/Android kurallarında bildiklerim; **cihazda doğrulanacak**)
- **iOS:** simge yalnız uygulama **ön plandayken** değiştirilebilir (`setAlternateIconName`). Her değişimde sistem, kullanıcıya "BrainScroll simgesini değiştirdiniz" uyarısını gösterir, bunu uygulama kapatamaz. Yani oyuncu **dokunmadan, gece yarısı kendiliğinden kızgın simge çıkmaz**: uygulamayı açmadığı günün simgesi ancak uygulama bir sonraki açılışta değişir (bu da seriyi zaten gösteren an). Arka plan görevleriyle (BGTaskScheduler, sessiz bildirim) denemek gerekir; çalışmayabilir.
- **Android:** `activity-alias` ile simge değiştirilebilir ve **arka planda** yapılabilir (WorkManager ile akşam ve gece yarısı). Uyarı yok. Bazı başlatıcılar (launcher) değişikliği geç gösterir ya da kısa süre titretir.
- **Simgelerin hepsi uygulamanın içinde gelir:** yeni simge eklemek yeni sürüm demek (mağazadan sonradan eklenemez). 1.1 ile gelen simgeler 1.1'in simgeleridir.
- Simge değişimi **Apple incelemesinde** sorun değildir (standart özellik), ama her değişimde çıkan sistem uyarısı yüzünden **istemeden sık değişim kötü deneyim** olur.

### Önerilen davranış
- **Ayarlarda "Uygulama simgesi"** ekranı (uygulamanın kendi Ayarlar'ında): "Serime göre otomatik" anahtarı (**iki platformda varsayılan açık**) ve elle seçim. Otomatikte simgeler yalnız **yukarı doğru eşiklerde** (5, 14, 30 gün) ve **uyarı durumlarında** değişir, sürekli değil. Elle bir simge seçince otomatik kapanır (tek dokunuşla yeniden açılır).
- **Koleksiyon:** aynı ekranda tüm simgeler görünür. Bir simge, oyuncunun **en iyi serisi** o eşiği geçince **kalıcı açılır** (30 günü bir kez geçen, seri bozulsa da güçlü simgeyi elle seçebilir). Açılmamış olanlar kilitli, seçilemez ve "14 gün seriyle aç" der. Otomatik mod ise **şu anki seriye** bakar.
- **iOS'ta ilk düzen:** otomatik değişim uygulama açılışında ve bir günün bulmacası bitince; uyarı simgeleri (tehlikede/bozuldu) cihazda **deneme sonucuna** göre. Deneme (spike) başarısızsa iOS'ta "tehlikede/bozuldu" simgeleri uygulama açılınca gösterilir (yani seri kaybı anında, geç ama doğru).
- **Android'de tam sürüm:** akşam ve gece yarısı kontrolü WorkManager ile, "tehlikede" ve "bozuldu" simgeleri arka planda.
- **Ton:** kızgın simge oyuncuyu suçlamasın, oyunbaz olsun (kızgın/kırgın maskot ama göz kırpan, çok sert olmayan bir yüz). Onay sürecinde bu senin elinde.
- Bildirim (günlük hatırlatma) **bu planın dışında**: simgeyi tamamlayan en doğal özellik olsa da izin ve metin işi var, istenirse ayrı madde olur.

### Açıklama ekranı: nerede, ne zaman görünür
Otomatik değişim açık geldiği için oyuncu simgenin değişeceğini **önceden** bilmeli. İki yerde anlatılır:

1. **İlk değişimden hemen önce, uygulamanın içinde, bir alt sayfa (bottom sheet).** Uygulama simgeyi ilk kez değiştirecekken (örneğin oyuncu 5 günü geçince, ya da 1.1'e güncelleyen biri açılışta zaten 5+ seriliyse) önce bu sayfa çıkar, **ardından** simge değişir. Bir kez gösterilir (bayrak kaydedilir).
   - Başlık: **"Simgen serine göre değişir"**
   - Gövde (iOS): "Serin uzadıkça BrainScroll simgesinde maskot da heyecanlanır. Simge her değiştiğinde iOS sana kısa bir bildirim gösterir, bu normal." Gövde (Android): aynı ilk cümle, iOS cümlesi yok.
   - Düğmeler: **"Tamam"** (devam, simge değişir) ve **"Kapat"** (otomatik değişim kapanır, hiçbir şey değişmez). Altında küçük: "İstediğin zaman Ayarlar > Uygulama simgesi'nden değiştirebilirsin."
   - Gösterilmeyeceği anlar: açılış turu, oyun sırasında, başka bir pencere açıkken. Ana sayfa sakinken ya da bir bulmaca bitince gösterilir.
2. **Ayarlar > Uygulama simgesi** ekranında, anahtarın altında kalıcı bir satır: "Serine göre otomatik değişir. iOS her değişimde sana bildirim gösterir." (yalnız iOS'ta ikinci cümle).

Sonra **iOS'un kendi sistem uyarısı** ("BrainScroll simgesini [ad] olarak değiştirdiniz") çıkar. Bu uyarıyı uygulama değiştiremez ya da kapatamaz, yalnız biz önceden anlatırız.

### Simge tasarım ve onay süreci (senin şartın)
1. Her durum için maskotun yüz ve poz taslağını (1024 x 1024, bugünkü simgenin çizgi ve renk diliyle) **tek tek** sana gösteririm, her biri için ayrı onay istenir. Onaylanmayan simge değiştirilir ya da kaldırılır.
2. Her simge için 2-3 alternatif sunabilirim, sen birini seçersin.
3. Onaylanan her simge `docs/store-assets/` benzeri bir klasörde (`docs/app-icons/`) saklanır, hangi durumda çıktığı yazılır.
4. **Hiçbir simge tümü onaylanmadan koda ve build'e bağlanmaz.** Onay listesi bu plandaki tablo: her satır ayrı kutu.
- [x] Simge: Varsayılan (mevcut maskot, değişmez) ✔ zaten var
- [x] Simge: Heyecanlı (5 gün ve üstü) **onaylı** (C2), `docs/app-icons/approved/excited_5plus.png`
- [x] Simge: Motivasyonlu (14 gün ve üstü) **onaylı** (A, bandana)
- [x] Simge: Güçlü (30 gün ve üstü) **onaylı** (B, güneş gözlüğü + yıldızlar)
- [x] Simge: Tehlikede (bugün henüz oynamadı) **onaylı** (C, endişeli yüz + çalar saat)
- [x] Simge: Bozuldu (seri bozuldu) **onaylı** (B, kırmızı gövde + buhar)
- [x] Açıklama ekranı: tasarım onaylı (ortalı, uygulamanın sayfalarıyla uyumlu). **Metin bekliyor:** iOS cümlesi "Simge değişirken iOS küçük bir onay kutusu gösterebilir. Tamam'a dokunman yeterli." (kullanıcının onayı kalan)
- [x] Ayarlar > Uygulama simgesi ekranı: tasarım onaylı (gruplar ve satırlar diğer ayar sayfalarıyla aynı; altında açıklama notu yok; anahtarın altı "Serin uzadıkça maskot da heyecanlanır.")
(60 ve 100 gün simgeleri 1.2'de.)

**Bekleyen gözlem (27 Kasım):** kullanıcı Duolingo'yu iPhone'una indirdi; seri bozulmaya yaklaşırken simge kendiliğinden değişiyor mu ve iOS kutusu nasıl görünüyor, yaklaşık 28 Kasım gecesi bakacak. Web araması Duolingo'da simgenin kullanıcı seçimiyle (Streak Society, Super) ya da güncellemeyle değiştiğini, seriye göre otomatik değişmediğini düşündürüyor (doğrulanmadı). Bekleyen fikir: iOS'ta sessiz otomatik değişim yerine tek dokunuşluk "Uygula" önerisi (sistem kutusu kullanıcının kendi dokunuşunun ardından gelir), Android otomatik kalır. iOS tarafı bu gözleme ve cihaz denemesine (spike) kadar bekler; ortak ve Android kısımları sürer.

### Yapılacaklar
- [ ] **İlk iş, cihazda deneme (spike):** iOS'ta `setAlternateIconName`'in arka planda (BGAppRefreshTask / sessiz bildirim) çalışıp çalışmadığı ve uyarının görünüşü; Android'de `activity-alias` değişiminin TestFlight / iç test cihazında nasıl göründüğü. Sonuç bu bölümü netleştirir.
- [x] Saf kural fonksiyonu: `StreakIcon.forState/forPlayer` (`stats/StreakIcon.kt`, `StreakIconTest`): eşikler, dondurma hakkı, İstanbul günü ve 18:00 akşamı, bozuldu 3 gün ve en az 3 günlük seri sonrası.
- [x] Ortak karar mantığı: `ui/appicon/AppIconController.kt` (`AppIconSwitcher`, `AppIconStore`, ilk otomatik değişim açıklama sayfası beklenir, "Tamam" sürdürür, "Kapat" otomatiği kapatır, elle seçim tek dokunuş ve otomatiği kapatır, en iyi seri kalıcı açar, tehlikede/bozuldu seçilemez), `AppIconControllerTest` 9 test geçti. **Henüz bağlı değil:** ayar deposu (GameRepository), platform `AppIconSwitcher`, Ayarlar satırı, sayfa gösterimi.
- [x] **Android bağlandı (27 Kasım):** 5 `activity-alias` (`IconDefault`, `IconExcited`, `IconMotivated`, `IconStrong`, `IconAtRisk`, `IconBroken`; LAUNCHER yalnız aliaslarda, MainActivity'de bağlantı filtreleri duruyor), her simge için uyarlanabilir ön plan (`drawable-nodpi/ic_launcher_fg_*`) + eski mipmap'ler, `AndroidAppIconSwitcher` (yeni alias önce açılır, `DONT_KILL_APP`), ayar deposu (`GameRepository.appIcon*`), `App.kt`'de denetleyici, Ayarlar'da "Uygulama simgesi" satırı + sayfa + açıklama sayfası (yalnız ana sayfa sekmesinde, sayfa/satın alma/oyun açık değilken), uygulama açıkken 5 dakikada bir kontrol. `AppIconWiringUiTest` geçti, `:androidApp:assembleDebug` derlendi, birleşik manifest doğru. **Eklendi (27 Kasım, ikinci tur):** `AppIconWorker` (WorkManager, saatlik, uygulama kapalıyken `AppIconController.refresh`; ilk değişim yine açıklama sayfasını bekler), `scheduleAppIconWork` MainActivity'de, gizli **Simge deneme paneli** (`IconTestPanel`, Ayarlar'ın en altı: seri 0/3/5/14/30, bugün oynandı, dün kaçırıldı, akşam, "Uygula", "Gerçek veriye dön", "Açıklama sayfasını yeniden göster", "Arka plan işini şimdi çalıştır"). Yalnız debug derlemede ya da `-PiconTestPanel=true` ile yapılan test derlemesinde açılır, mağaza sürümünde kapalı. **Cihaz denemesi (27 Kasım, Samsung SM-G991B, Android 15, debug derleme, adb ile):** Ayarlar'da satır ve sayfa doğru; ilk değişimden önce launcher girişi `IconDefault` kaldı (açıklama sayfası bekletiyor); "Tamam"dan sonra `IconExcited`, çekmecede Heyecanlı simge görüldü; panelden Bozuldu, Motivasyonlu, Tehlikede ve "gerçek veri" (Normal) sırayla uygulandı; davet ve giriş bağlantıları hâlâ `MainActivity`'ye çözülüyor. **Kalan elle kontrol:** Google ile giriş akışı, WorkManager'in kapalı uygulamada çalışması, başka launcher'lar. iOS: panel ve değiştirici henüz yok (Duolingo gözlemi ve spike sonrası).
- [ ] iOS: `Info.plist` / varlık kataloğunda alternatif simgeler (`CFBundleAlternateIcons` ya da "Alternate App Icons" seti), `expect/actual AppIconSwitcher` (Kotlin/Native'den `UIApplication.setAlternateIconName`).
- [ ] Android: her simge için `activity-alias` (MAIN/LAUNCHER yalnız o an etkin olan aliasta), `PackageManager.setComponentEnabledSetting(..., DONT_KILL_APP)`, uyarlanabilir simge (ön plan + arka plan + tek renkli "themed" sürüm), WorkManager işi. Uygulama bağlantıları (`assetlinks.json`, davet bağlantısı) ve Google ile giriş etkinlik akışı **bozulmadığı** kontrol edilir.
- [ ] Ayarlar: "Uygulama simgesi" ekranı, otomatik anahtarı, koleksiyon (en iyi seriye göre kalıcı açılan simgeler; en iyi seri zaten `DayStreak.best` ile tutuluyor).
- [ ] Açıklama ekranı (alt sayfa), bir kez gösterme bayrağı, "Kapat" ile otomatik değişimin kapanması.
- [ ] **TestFlight ve debug'a özel gizli "Simge deneme" paneli** (Ayarlar'ın altında, mağaza sürümünde derlenmez): seri sayısını, "bugün oynandı/oynanmadı"yı ve "dün kaçırıldı"yı **elle ayarlayıp** simgeyi hemen uygulatır, "açıklama ekranını yeniden göster" ve (Android) "arka plan işini şimdi çalıştır" düğmeleri. Bu olmadan 14 ya da 30 günlük seriyi cihazda denemek için o kadar gün beklemek gerekir.
- [ ] Metinler: ayar ekranı, açıklama ekranı ve kilitli simge açıklamaları **TR ve EN** (diğer diller 1.2'de).
- [ ] Mağaza: ürün sayfası simgesi (varsayılan) değişmez; yeni simgeleri anlatan "Yenilikler" cümlesi.

### Nasıl test edeceksin
**Otomatik testler (ben yazarım, sen yalnız çalıştırıp sonucu görürsün):** `./gradlew :shared:jvmTest`
- Kural fonksiyonu: seri 4 / 5 / 13 / 14 / 29 / 30 günde doğru simge; dondurma hakkı bir günü kapattıysa "bozuldu" çıkmaz; İstanbul günü sınırı (gece 23:59 / 00:01); "tehlikede" yalnızca akşam saatinde ve yalnız serisi olan oyuncuda; Pro ve ücretsiz kural.
- Arayüz testleri: açıklama ekranı metni (iOS ve Android), "Tamam" ve "Kapat" sonuçları, bir kez gösterme; Ayarlar ekranının kilitli, açık ve seçili halleri; küçük ekran ve büyük yazı.

**Cihazda elle test (TestFlight ve Android iç test; gizli "Simge deneme" paneliyle):**
1. *Açıklama ekranı:* yeni kurulum, panelden seri = 5 yap, ana sayfaya dön. Beklenen: alt sayfa "Simgen serine göre değişir" çıkar, iOS'ta metinde sistem uyarısını anlatan cümle var. "Tamam"a bas: simge değişir, iOS'ta sistem uyarısı da çıkar. Ekran görüntüsünü al.
2. *Kapat yolu:* panelden "açıklamayı yeniden göster", seri = 14. "Kapat"a bas. Beklenen: simge değişmez, Ayarlar > Uygulama simgesi'nde anahtar kapalı.
3. *Ayarlar:* anahtarı aç, seri = 30 yap: güçlü simge. Elle başka simge seç: anahtar kendiliğinden kapanır. Kilitli bir simgeye dokun: seçilmez, "seriyle aç" yazar.
4. *Kalıcı açılma:* panelden seri = 30, sonra seri = 0 ("bozuldu"). Beklenen: otomatik modda kızgın simge; Ayarlar'da güçlü simge hâlâ seçilebilir (en iyi seri 30).
5. *Dondurma hakkı:* seri = 20, dün kaçırıldı, 1 hak var. Beklenen: kızgın simge **çıkmaz**, hak kullanılmış sayılır.
6. *Tehlikede:* seri = 8, bugün oynanmadı, panelde saat = akşam. Beklenen: endişeli simge. Bulmacayı bitir: simge seriye göre geri döner.
7. *iOS arka plan denemesi (spike):* uygulamayı kapat, gece yarısını (panelle "dün kaçırıldı" ayarı + arka plan görevi) bekle; simge değişiyor mu? Değişmiyorsa uygulama açılınca değişir (beklenen ve kabul edilen davranış).
8. *Android:* panelden "arka plan işini şimdi çalıştır" ve uygulamayı kapalı tutarken launcher'daki simgeyi izle. Uygulama bağlantısı (davet bağlantısı) ve Google ile giriş hâlâ çalışıyor mu kontrol et.
9. *Eski kullanıcı güncellemesi:* 1.0'dan 1.1'e güncelle (TestFlight'ta eski sürümün üstüne). Seri 5+ ise ilk uygun anda açıklama ekranı çıkar, simge ondan sonra değişir.

---

## G) Yeni ana başlık: "Less doomscroll, more brainscroll."

**Karar:** mağaza görsellerinin ve videoların ana başlığı **"Doomscroll less. Brainscroll more."** yerine **"Less doomscroll, more brainscroll."** olur (iki satır: "Less doomscroll," / "more brainscroll."). Her yerde değişir.

**Türkçe (karar):** paralel yapı, **"Daha az doomscroll, daha çok brainscroll."** İki satır: "Daha az doomscroll," / "daha çok brainscroll." (İngilizce kelimeleri aynen tutar, markayla ve İngilizce başlıkla aynı kalıpta.) Eski Türkçe başlık "Boşuna kaydırma. Beynini kaydır." kalkar. Not: "daha çok brainscroll" satırı eskisinden biraz uzun, ekran görüntüsünde ve headerda sığma kontrolü yapılır (gerekirse yazı boyutu otomatik küçülür).

### Nerelerde geçiyor (kodda tarandı)
Uygulama kodunda, mağaza metinlerinde (`store-listing.md`) ve sitede bu cümle **geçmiyor**; yalnız mağaza görseli üreten üç dosyada:
- `shared/src/jvmTest/.../StoreScreenshotsTest.kt` (1. ekran görüntüsü, EN ve TR)
- `docs/store-assets/tools/build_video.py` (`HEAD`: app preview ve 3:2 kart videosunun 1. sahnesi)
- `docs/store-assets/tools/make_header.py` (`LINES`: header görselleri)

### Yapılacaklar
- [x] Üç dosyada İngilizce ve Türkçe başlığı değiştirildi (`headlines`, `HEAD`, `LINES`) (27 Kasım).
- [x] Ekran görüntüleri yeniden üretildi: `StoreScreenshotsTest.en1/tr1` ve `en7/tr7` (7. görsel yeni arkadaş kartıyla, 5 arkadaş), `make_screenshots_popout.py` (7. görselde seri kutusu pop-out'u yeni konuma taşındı). Başlık iki satıra sığıyor ve maskotla çakışmıyor (TR "daha çok brainscroll." sığdı).
- [x] Videolar yeniden üretildi: `build_video.py en` ve `tr` (app preview ve 3:2 kart; 2. saniye poster karesi yeni başlığı gösteriyor).
- [x] Header görselleri yeniden üretildi (`make_header.py en` ve `tr`, iki boyut).
- [x] Eski yedek video `ESKI-baslik_...` diye yeniden adlandırıldı (silinmedi).
- [ ] App Store Connect'te görselleri, videoları ve header'ı **1.1 sürümüyle birlikte** yükle (kullanıcı). 1.0 incelemedeyken görseller kilitli; 1.0 yayına çıkana kadar eski başlıklı görseller mağazada kalır, kabul edildi.
- [x] `docs/store-assets/README.md` başlık notları güncellendi.

## Riskler
| Risk | Önlem |
|---|---|
| iOS simgeyi arka planda ve sessizce değiştirmeyebilir | İlk iş cihazda deneme; olmazsa simge uygulama açılınca değişir (kabul edilen davranış) |
| iOS'un her simge değişiminde sistem uyarısı çıkması | Açıklama ekranı önceden anlatır, yalnız eşiklerde değişir, tek dokunuşla kapatılır |
| Android launcher'larda simge geç ya da titreyerek değişir | Birkaç launcher'da deneme, `DONT_KILL_APP`, aliasların doğru kurulumu |
| Alias kurulumu uygulama bağlantısını ya da Google girişini bozar | Her alias için bağlantı ve giriş akışı kontrolü (Android iç test) |
| Yeni kullanıcı adı fonksiyonu yarış durumu | Veritabanı benzersiz indeksi son söz; eşzamanlı çağrı testi |
| Kelime havuzunda yasak parça içeren çift | Tüm çiftler yasak kelime süzgecinden geçirilir, üretim de süzgeçten geçer |
