# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Users
Tek kullanıcı: BrainScroll'un yapımcısı (bağımsız geliştirici). Kendi bilgisayarında, localhost'ta (`tools/reels-tracker/baslat.bat`, http://localhost:5177) açar. Videoları Instagram, TikTok ve YouTube Shorts'a elle yükler; yüklemeyi bazen telefondan, bazen bilgisayardan yapar. Arayüz Türkçe.

## Product Purpose
BrainScroll bulmaca uygulamasının tanıtım reellerini (38+ oyun, oyun başına 3 hook, her biri Instagram + TikTok + YouTube) planlamak, yayınlamak ve ölçmek için yerel araç. Başarı: günlük yayın birkaç dakikada hatasız biter (doğru dosya, doğru kapak, doğru metin kopyalanır), sonuçlar girilir ve hangi hook/oyun/platformun iyi gittiği görülür.

## Operating Context
Günlük akış: o günün gönderileri açılır, başlık, açıklama, ilk yorum kopyalanır, video dosyası ve kapak bulunur, yayınlandı işaretlenir (link ve zaman kaydedilir). Sonraki günlerde izlenme, beğeni vb. sayılar girilir. Analiz: hook ailesi, gövde kalıbı, platform ve oyuna göre medyan izlenme; kazanan/öldür kararı. Veri `tools/reels-tracker/data/data.json` içinde, sunucu `server.mjs` (Node, bağımlılık yok).

## Capabilities and Constraints
- Tek `index.html`, derleme yok, harici paket yok; Türkçe arayüz; `data.json` yapısı korunur.
- Masaüstü tarayıcı öncelikli. Bugünün gönderileri, takvim (gün gün geçiş), yayınlananlar, sonuçlar/analiz, oyun ve hook düzenleme, ayarlar, Excel dışa aktarma.
- Her alan düzenlenebilir olmalı (başlık, açıklama, ilk yorum, hook, dosya yolu, kapak) ve tek tuşla kopyalanabilmeli.
- Yayınlanmış (`yayınlandı`) satırlar yanlışlıkla değişmemeli.

## Evidence on Hand
Gerçek veri: 250 video satırı, 42 oyun, 4 yayınlanmış satır. Kapaklar `tools/reels/covers/`, videolar `tools/reels/out/`. Sonuç metrikleri henüz boş.

## Product Principles
1. Günlük yayın akışı en kısa yol olmalı: bugün ne yayınlanacağı ve ne kopyalanacağı bir bakışta belli.
2. Her bilgi nerede olduğu belli bir yerde durur (dosya yolu, kapak, metin, durum); aramaya gerek kalmaz.
3. Düzenle ve kopyala aynı yerde, tek tıkla.
4. Analiz, veri girmeyi zorlaştırmadan kararı gösterir.

## Brand Commitments
Kullanıcı açıkça yasakladı: "AI slop" renkler (mor/mavi gradyan, neon, parlayan kenarlar) kullanılmaz.
