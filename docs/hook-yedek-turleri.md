# Yedek hook türleri (B planı)

Asıl plan 4 türle başlar: **Meydan okuma, Tatmin, Kimlik, İmkânsız / Wait** (Sayı türünden yalnızca 2 hook var, ondan bir şey öğrenilmez).
Takvim bu dört türü her turda eşit dağıtır ve günlerde dönüşümlü sıralar (tracker > Takvim > "Türleri dengele ve yeniden sırala").

Bu sayfa, bir tür tutmazsa onun yerine denenecek **yedek türleri** ve ne zaman devreye gireceklerini söyler.
Her yedek türde de aynı kural geçerli: **videoda gerçek olmayan hiçbir şey söylenmez** (sayı, süre, "çoğu kişi" gibi doğrulanamayan iddia yok).

## Ne zaman yedeğe geçilir

- Takvimde her tür için en az **8 yayınlanmış video** birikince karar ver. Daha azıyla karar verme: yeni bir hesapta bir video diğerinden kolayca 10 kat fazla izlenebilir.
- İlk 20 gönderiden sonra (her türden yaklaşık 5) yalnızca bak, karar verme.
- Kural, tracker'ın "öldür" çizgisiyle aynı: bir türün medyan izlenmesi tüm türlerin medyanının **yarısından azsa** o türü bırak, o türün kalan hook'larının yerine aşağıdaki yedeklerden birini koy.
- İzlenme kadar **"ilk 3 saniyeyi geçen yüzde"** de bak. Hook'un asıl işi ilk 3 saniyeyi geçirmek; toplam izlenme biraz da algoritmaya bağlı.

## Yedek türler (önerilen deneme sırasıyla)

| # | Tür | Ne yapar | Örnek (hepsi doğru kalacak şekilde) | Maliyet |
|---|---|---|---|---|
| 1 | **Ses açık** | "Sesi aç" der. Oyunların notaları ve bitiş sesi güzel; kaydırmayı durdurur. | "Sound on. Trust me." | Düşük: her oyunda aynı cümle, yalnızca açılış yazısı ve söz değişir |
| 2 | **Kurucu hikâyesi** | Uygulamayı yapanı öne çıkarır, samimi. | "I made 37 puzzle games and a daily one, in one app. This is one." (mağaza metnindeki sayı: 37 oyun + günlük bulmaca) | Düşük: her oyunda aynı cümle |
| 3 | **Süre baskısı** | İzleyiciye gerçek süreyi söyler. | "Can you beat 15 seconds?" (15 = videodaki gerçek süre) | Orta: her oyunun kendi gerçek süresi yazılır |
| 4 | **POV** | İzleyiciyi oyunun içine koyar. | "POV: one wrong pick ends it." (yalnızca yanlış seçimde biten oyunlarda) | Orta: oyuna göre uyarlanır |
| 5 | **Soru** | Yorum ister, izleyiciyi düşündürür. | "Which one would you tap first?" | Orta: oyuna göre uyarlanır |
| 6 | **Püf noktası** | Küçük bir ipucu verir. | "Start with the row that has the fewest gaps." (yalnızca oyunda gerçekten işe yarayan ipucu) | Yüksek: her ipucu elle doğrulanır |

## Yeni tür: "Sen bulabilir miydin?" (rage bait, bilerek yanlış)

Fikir: video bariz bir doğruyu bilerek kaçırır. İzleyici "ben bulurdum" der, kendine kanıtlamak için uygulamaya girer. Mobil oyun reklamlarında çok kullanılan bir yöntem.
İlk uygulaması **Odd One Out** oldu: 2 tur doğru (izleyiciye düşünmesi için zaman verilir), 3. turda ("çift sayılar arasında 9") uzun düşünüp bilerek yanlış tile'a basılır; uygulamanın gerçek "Wrong number" ekranı gösterilir.

Dürüstlük kuralları (bunlara uyulursa iddia gerçek kalır):
- Videoda yalnızca "yanlış seçtim" denir. "Göremedim" ya da "kandım" denmez; çünkü bilerek yaptık.
- Sonuç ekranı uygulamanın kendi kayıp/yanlış ekranıdır, uydurma değildir.
- "Kimse bulamaz", "çoğu kişi yanlış yapar" gibi doğrulanamayan iddia yok.
- İzleyiciyi beğeniye ya da yoruma zorlayan cümle (engagement bait) yok; soru "Sen bulabilir miydin?" düzeyinde kalır.

Üretilenler: **Odd One Out**, **Minesweeper** (`node play.mjs minesrage`: mantıkla kanıtlı bir mayına basar, uygulamanın "You hit a mine" ekranı), **Word puzzle** (`node play.mjs wordrage`: 3 doğru tahminden sonra hard moda uyan iki yanlış kelime, 5 hak biter, "Not solved, The word was ARROW"). Çıktılar `out/minesrage` ve `out/wordrage`; normal Minesweeper ve Word videoları yerinde duruyor, tracker'a henüz eklenmedi.

Sıradaki adaylar (hepsinde yanlış hamle uygulamanın gerçek bir sonucu olmalı):

| Oyun | Bilerek yapılacak şey | Önce kontrol edilecek |
|---|---|---|
| Minesweeper | Mantıkla kesin güvenli hücre varken başka bir hücreye basmak | Uygulamada mayına basınca ne gösteriliyor? O ekran videoya girer |
| Word puzzle | Bariz harfleri atlayıp alakasız bir kelime yazmak | Uygulama kelimeyi reddedip tekrar denemeye izin veriyor mu? |
| Sudoku | Tek adayı olan hücreye yanlış rakam yazmak | Uygulamada yanlış rakam kırmızı görünüyor mu? |
| Cube Fold, Color Sequence, Flash Grid | Bir turda yanlış cevabı seçmek | Mevcut "kayıp" ekranları zaten var |

## Yeni içerik türü: uygulamanın kendi reklamı

Tek bir oyunu değil, uygulamayı anlatan 15-25 saniyelik videolar. Oyun videolarından farkı: ana karakter uygulama, oyunlar değil.

Hook örnekleri (hepsinin uygulamada karşılığı var):
- "Do you like puzzles? Then why haven't you downloaded this?"
- "Tired of ads in the middle of a simple puzzle?" Devamı: "No ads. Not one." Mağaza metni ve uygulama inceleme notu "No ads" diyor; bu iddia doğru.
- "37 puzzle games. One feed. Swipe." (37 sayısı mağaza metnindeki sayı)

Gövde: uygulamanın gerçek akışı kaydırılır, her oyundan 1,5-2 saniye gerçek oynanış (sahneler zaten var). Altta ya da sonda: "Search BrainScroll on the App Store." Yalnızca App Store; Google Play, "yakında" ya da sahte indirme sayısı yok.
Üretildi: `node play.mjs promo --hook=1..4 --cut=long|short --sound=S2|S0` (çıktı `out/promo`). Hook 4 eski tanıtımın yenisi ("Are you tired of downloading countless apps…" + uygulama duvarı + "What if they all lived in one feed?"). Sahneler: Word puzzle, Color Flow, Laser Mirrors, Block Out, Minesweeper, Mini Nonogram, Untangle, Lights Out (kısa kesimde ilk 6). Tracker'da "BrainScroll tanıtım" oyunu olarak 4 hook, 8 satır.
Not: uygulama içi tanıtım kartı ("Pro" kartı) 15-20 kaydırmada bir çıkacak. "No ads" iddiasıyla çelişmemesi için bu kartın reklam gibi değil kendi uygulama bilgisi olarak sunulduğundan emin olmalıyız.

## Nasıl üretilir (şimdi hazır değil, gerektiğinde yapılır)

Hook yazısı ve sesli söz videonun ilk 2-3 saniyesinde yanık olduğu için yeni bir hook yeni render ister.
Bir oyunun bir hook'u = 4 video (Instagram uzun ve TikTok kısa, ikisi de sesli ve sessiz), yaklaşık 4-5 dakika render.
Gerektiğinde `play.mjs`'e `--hooktext` ve `--hookvoice` seçenekleri eklenir; böylece herhangi bir oyunu herhangi bir yeni açılışla tek komutta üretiriz, oyun bloklarını tek tek düzenlemeden.
Yedeğe geçmeden önce render yapılmaz: hangi türün tutmadığı belli olmadan 38 oyun için yedek üretmek boşa emek olur.

## Karar günlüğü (doldurulacak)

| Tarih | Her türün medyanı | Karar |
|---|---|---|
| | | |
