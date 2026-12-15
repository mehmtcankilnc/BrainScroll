# App Store inceleme notu ve gönderim kontrol listesi

Hazırlandı: 26 Kasım 2026. App Store Connect > Sürüm > "App Review Information" > Notes alanına yapıştırılacak metin aşağıda (İngilizce, 4000 karakter sınırının çok altında). Oturum açma gerekmediği için "Sign-in required" kutusunu **işaretleme**, demo hesap yok.

## Notes (yapıştırılacak metin)

```
BrainScroll is a feed of short puzzle games (47 games, for example sudoku, nonograms, memory, word and logic games) plus one daily puzzle that is the same for every player. The app is available in English, Turkish, Spanish, French, German, Portuguese and Italian.

NO ACCOUNT NEEDED
Everything can be reviewed without signing in: the app starts as a guest and every game is unlocked. Signing in is optional (Sign in with Apple) and only backs up progress and joins the daily rankings and friends. There is no demo account.

HOW TO REACH THE MAIN PARTS
- Home tab: today's puzzle ("Play today's puzzle"), the feed, the daily streak.
- Feed tab: swipe up for the next puzzle. The lightbulb gives a hint that explains the reason, not only the answer. A "?" opens a short how-to-play card for each game.
- Home > Edit (your feed): choose games and the difficulty level (Easy, Medium, Hard).
- Ranks tab: daily rankings. Profile tab: stats, streak, settings, friends.
- Account deletion: Profile > Settings > Delete account (shown when signed in). It removes the account and its data on our server and revokes the Sign in with Apple token.

IN-APP PURCHASES (all optional, nothing is locked behind them)
1. BrainScroll Pro (brainscroll_pro): non-consumable, one-time payment, not a subscription. Unlimited hints, more streak protection, a Pro badge.
2. Hint pack of 20 (brainscroll_hints_20) and hint pack of 75 (brainscroll_hints_75): consumable.
The store opens from the store icon in the game header, or from the hint button when the free daily hints are used up. "Restore purchase" is in the same sheet. Purchases are handled with RevenueCat; hints bought are credited to the store account.

USER NAMES (Guideline 1.2)
Players have a username on the rankings and the friends list. There is no chat, no free text and no photos. Names pass a server-side blocked-word filter when they are created. Under the rankings and the friends list there is a link "See an inappropriate username? Report it" that opens an email to support@playbrainscroll.com, which we answer.

NETWORK
Most games work offline. The daily puzzle, rankings and friends need a connection (Supabase backend).

CONTENT AND LICENSES
All game mechanics are classic puzzles; the game names, pictures and the mascot are our own. The word lists are SCOWL (English) and hunspell-tr (Turkish, MPL-2.0); notices are in THIRD_PARTY_NOTICES.md of our public repository. No ads. The app does not use the camera, location or contacts.

Contact: support@playbrainscroll.com
```

Karakter sayısı: 2.468 (sınır 4000).

## Gönderimden önce yapılacaklar

- [ ] 3 uygulama içi ürünü sürüme bağla (Sürüm sayfası > "In-App Purchases and Subscriptions" > +): `brainscroll_pro`, `brainscroll_hints_20`, `brainscroll_hints_75`. Her ürünün kendi sayfasında ekran görüntüsü (inceleme için, ürün başına bir tane: ödeme sayfası) ve inceleme notu alanı da dolu olmalı; durum "Ready to Submit" olmalı.
- [ ] İnceleme notunu yukarıdaki metinle doldur. İletişim bilgileri (ad, telefon, e-posta) doğru olsun. "Sign-in required" işaretli olmasın.
- [ ] Metinler (ad, alt başlık, anahtar kelimeler, açıklama, "yenilikler") ve destek / pazarlama / gizlilik adresleri: `docs/store-listing.md`. Copyright: `2026 Mehmetcan Kılınç`.
- [ ] Ekran görüntüleri ve videolar: `docs/store-assets/` (README'deki "Yüklerken").
- [ ] Gizlilik etiketleri, yaş sınıfı, içerik hakları, DSA (Avrupa) satıcı bilgisi: tamamlanmış olduğunu son kez kontrol et.
- [ ] Sunucu tarafı: kullanıcı adı yasak kelime migration'ı canlıda mı (`20261125120000_more_blocked_words.sql`, plan.md'de "henüz itilmedi" yazıyor) ve `apple-token` fonksiyonu yayında mı (hesap silme testi geçti).
- [ ] Yayın şekli: manuel yayın ("Manually release") önerilir, onaydan sonra sen basarsın.

## Notta dikkat edilmesi gerekenler

- **"Sign in with Apple" ve Google:** iOS'ta üçüncü taraf giriş sunuyorsak Apple ile giriş de sunulmalı (Kural 4.8). Uygulamada Apple düğmesi sistem düğmesi olarak duruyor, bu şart karşılanmış.
- **Hesap silme (5.1.1(v)):** uygulama içinde var, token iptali sunucuda yapılıyor ve test edildi.
- **Metindeki "Profile > Settings > Delete account" yolu** ve "store icon in the game header" tarifi uygulamadaki yerlerden tahmindir. Göndermeden önce telefonda bir kez izleyip tarifin doğru olduğunu kontrol et.
