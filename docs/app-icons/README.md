# Seriye göre uygulama simgeleri (BrainScroll 1.1, decisions.md "BrainScroll 1.1" F)

`approved/`: kullanıcının onayladığı simgeler (1024 x 1024, koyu zemin). Onaylanmayan hiçbir simge koda bağlanmaz.
`drafts/`: taslaklar. Taslaklar `AppIconDraftsTest` ile çizilir (`shared/build/app-icon-drafts/`).

| Durum | Ne zaman | Dosya | Onay |
|---|---|---|---|
| Varsayılan | seri 0-4 | `iosApp/.../app-icon-1024.png` (mevcut) | var |
| Heyecanlı | seri 5+ | `approved/excited_5plus.png` (+ `_android_foreground.png`: Android adaptif ön plan, maskotu %70'e küçültülmüş) | **onaylı** (C2, 26 Kasım) |
| Motivasyonlu | seri 14+ | `approved/motivated_14plus.png` (+ `_android_foreground.png`) | **onaylı** (A, kırmızı bandana, 26 Kasım) |
| Güçlü | seri 30+ | `approved/strong_30plus.png` (+ `_android_foreground.png`) | **onaylı** (B, güneş gözlüğü + altın yıldızlar, 26 Kasım) |
| Tehlikede | serisi var, bugün oynamadı, akşam | `approved/atrisk.png` (+ `_android_foreground.png`) | **onaylı** (C, endişeli yüz + çalar saat, 26 Kasım) |
| Bozuldu | seri bozuldu (3 gün) | `approved/broken.png` (+ `_android_foreground.png`) | **onaylı** (B, kırmızı gövde + buhar, 26 Kasım) |

Kural: her simge iOS yuvarlak karesinde ve Android adaptif simgenin 72/108 dp'lik daire maskesinde **kesilmemeli**. `AppIconDraftsTest.checkNothingIsCut` bunu piksel piksel doğrular (Android için resim %70'e küçültülür).
