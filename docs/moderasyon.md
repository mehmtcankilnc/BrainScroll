# Moderasyon: kullanıcı adları

Hepsi Supabase panelinde **SQL Editor**'den çalışır (hazır dosyalar: `supabase/tools/`). Uygulama güncellemesi gerekmez.

## Yasak kelime eklemek
`username_blocked()` her çağrıda `blocked_word` tablosunu okur. Kelime **küçük harf, ASCII** olmalı (`ı` yerine `i`, `ş` yerine `s`).

```sql
insert into public.blocked_word (word) values ('kelime') on conflict (word) do nothing;
```
- Eşleşme: isim küçük harfe çevrilir, `_` silinir, rakam hileleri çözülür (0>o, 1>i, 3>e, 4>a, 5>s, 7>t, 8>b), sonra **parça olarak** aranır. Kısa kelime başka kelimeleri de keser ("ass" > "class"), yalnız ayırt edici kelime ekle.
- **Geriye dönük değil:** yalnız yeni ya da değişen isimleri etkiler. Eski isimleri taramak için aşağıya bak.
- Rastgele isim havuzu da bu süzgeçten geçer; yeni yasak kelime bir sıfat+isim çiftini keserse çift sessizce atlanır. Yine de tüm çiftleri denetlemek için `supabase/tests/verify_usernames.mjs` çalıştırılır (`node verify_usernames.mjs`).

## Bir ismi test etmek
```sql
select public.username_blocked('aday_isim');
```

## Alınmış isimleri taramak (yeni yasak kelimeden sonra)
`supabase/tools/scan_usernames.sql`:
```sql
select user_id, username from public.profile p where public.username_blocked(p.username);
```

## Bir oyuncunun ismini elle değiştirmek
Önce kim olduğunu bul (`username` büyük/küçük harf fark etmez), sonra yeni boş bir isim ver. Benzersiz indeks çakışmayı engeller (hata verirse isim dolu).
```sql
select user_id, username from public.profile where lower(username) = lower('eskiisim');
update public.profile set username = 'YeniIsim4821' where user_id = '<user_id>';
```
Oyuncunun telefonu ismi bir sonraki profil yenilemesinde görür. Arkadaş ilişkileri ve davet kodu user_id'ye bağlıdır, değişmez.

## Rastgele isim havuzu
Rastgele isimler **Sıfat + İsim + 4 hane** biçimindedir ("SwiftPanda4821"), kelimeler `name_word` tablosundan gelir.
- Kural: yalnız `a-z`, sıfat en çok **5**, isim en çok **6** harf (toplam 16 karakter sınırı içinde kalır). Tablo bunu `check` ile zorlar.
- Kelime eklemek: `insert into public.name_word (kind, word) values ('noun', 'otter') on conflict do nothing;` (`kind` = `adjective` ya da `noun`).
- Kelime çıkarmak: `delete from public.name_word where kind = 'noun' and word = 'kelime';` Mevcut isimler değişmez.
- Yalnız masum, kısa, uluslararası okunur kelime. Eklemeden önce yasak parça oluşturup oluşturmadığına bak: `supabase/tools/check_name_word.sql`.

## Ayrılmış isimler
`brainscroll`, `moderator`, `admin`, `support`, `official`, `helpdesk`, `staff`, `sysop` yasak kelime listesindedir; içinde geçen hiçbir isim elle seçilemez ya da rastgele çıkmaz. Yenisini eklemek için yukarıdaki "yasak kelime eklemek".
