# Kelime Merdiveni liste incelemesi (2026-12-03)

Karar: **Şimdilik böyle kalıyor.** Listeler eşik 5 ile üretildi, kara liste ve ek kural sonra yapılacak. Bu doküman ölçümleri ve elle yapılan kelime incelemesini saklar.

## Yapılan

- Her dilin merdiven listesi (`<dil>_ladder.txt`) Leipzig haber derleminde (300 bin cümle, CC BY 4.0) iki yılda toplam **en az 5 kez** geçen kelimelerle sınırlandı. Betikler: `tools/wordlists/build_ladder.py` (EN, ES, FR, PT, DE, IT) ve `tools/wordlists/build_tr_ladder.py` (TR, TDK madde başları). Ayrıntı: `docs/word-lists.md`.
- Sonuç (kelime / uç olarak kalan cevap): EN 2.687 / 1.563, ES 2.565 / 851, FR 2.122 / 1.048, PT 2.460 / 1.058, DE 2.485 / 845, IT 2.209 / 1.269, TR 2.081 / 1.009.

## Benzersiz oyun sayıları (başlangıç-hedef çifti, yön sayılmadan)

Eşik 5'te seviye başına (Kolay 3 adım / Orta 4-5 / Zor 6-8). Tek derlem yılıyla ölçüldü, iki yılla biraz farklı olabilir. Yönler ayrı sayılırsa iki katı.

| Dil | Şimdiki liste öncesi (tam valid listesi) | Eşik 5 |
|---|---|---|
| EN | 14.557 / 89.271 / 494.040 | 2.395 / 7.696 / 20.254 |
| ES | 9.586 / 68.943 / 216.952 | 1.531 / 6.466 / 22.680 |
| FR | 14.364 / 113.005 / 297.242 | 3.458 / 17.488 / 55.818 |
| PT | 38.208 / 290.815 / 437.147 | 3.940 / 20.027 / 62.016 |
| DE | 4.598 / 19.627 / 36.453 | 1.572 / 5.358 / 10.491 |
| IT | 26.808 / 159.817 / 353.236 | 13.159 / 64.651 / 147.890 |
| TR (iki derlem, kesin) | 3.295 / 19.358 / 63.580 | 929 / 3.334 / 8.058 |

Eşik 3 / 10 / 20 için de ölçüm yapıldı: eşik yükseldikçe havuz hızla küçülüyor (TR eşik 10: Zor 1.393 çift, DE eşik 20: Zor 1.049). Eşik 5 her dilde her seviyede en az ~900 oyun bırakıyor.

## Elle inceleme: telefondan gelen zincirler

Kural: bir zincirdeki her kelime için yaygın / az yaygın / nadir yorumu, yanında haber derlemindeki geçiş sayısı (iki derlem toplamı). Gösterilen yol, bulunan tek en kısa yol; oyuncu başka bir en kısa yolu da seçebilir.

### Zor

| Zincir | Zayıf kelimeler |
|---|---|
| en: block → flier (7 adım) | blocs (8), flops (7), flier (8; `flyer`in alternatif yazımı, hedef olarak zayıf) |
| es: remar → talar (6) | remar (17), calar (10), talar (9) az yaygın; cagar (9) kaba |
| fr: digue → perdu (8) | aigue (64, aksansız `aiguë`), pille (21, `pillé`); aille ve perde çekim ekli ama yaygın |
| pt: molas → rumos (6) | yok (temiz) |
| de: tinte → kahle (6) | manne (15, özel isim/argo), mahle (5, fiil çekimi ve şirket adı), kahle (6, çekimli sıfat); mahne (14) belirsiz (`mähne` ya da fiil) |
| it: trono → genti (8) | vieti (6, vietare çekimi), genti (9, edebi çoğul) |
| tr: torun → topuk (8) | yok (temiz) |

### Orta

| Zincir | Zayıf kelimeler |
|---|---|
| en: sting → shove | swine (18) sınırda |
| tr: matem → radar | matem (10) edebi, kadem (12) az yaygın |
| es: dueña → busto | dueto (15), gueto (5) |
| fr: ferie → perle | ferre (7), perse (5); ferie aksansız `férié` |
| pt: caros → mesas | paras (7, parar çekimi), peras (5) |
| de: kluft → pause | sauft (6), saust (5), sause (6): üç nadir fiil çekimi, en zayıf Orta zinciri |
| it: cotto → solco | sorto (23), soldo (21, tekil seyrek) |

### Kolay

| Zincir | Zayıf kelimeler |
|---|---|
| en: hilly → milky | yok (hilly 8 ve milky 6 sayısı düşük ama yaygın) |
| tr: dalga → kalça | dalma (5) az yaygın |
| es: milla → bello | mella (24) az yaygın |
| fr: parer → perte | paree (10, aksansız `parée`), parte (20, Fransızca değil, yabancı metin sızması) |
| pt: chama → claro | clama (8) edebi |
| de: hirte → hacke | harke (5, fiil çekimi) |
| it: liste → ditta | yok (dista çekim ama haberlerde yaygın) |

## Bulgular

Sorunlar dört türde:

1. **Gerçekten nadir kelimeler** (remar, genti, kahle, matem).
2. **Aksan kaybıyla oluşan sahte biçimler** (FR aigue, paree, ferie; DE mahne): oyun aksanları kaldırdığı için `aiguë` gibi kelimeler aksansız yazılıyor.
3. **Özel isim ve şirket adı sayıyı şişirmesi** (DE manne, mahle). Almancada isimler büyük harfle yazıldığı için büyük/küçük harf ayrımı yapılamıyor.
4. **Nadir fiil çekimleri** (DE sauft, saust, sause, harke; PT paras; IT vieti). Özellikle DE ve FR'de.

Ayrıca sayı tek başına kesin ölçüt değil: düşük sayılı yaygın kelimeler (aigle 7, molas 8, rolos 10, hilly 8) ile yüksek sayılı yaygın olmayanlar (aigue 64) birbirine karışıyor. Eşiği yükseltmek ilk türü kısmen çözer, ikinci ve üçüncü türü çözmez.

Dil bazında durum: TR ve PT temiz, EN ve IT çok az sorun, ES orta, FR ve DE en çok sorunlu.

## Sonraki adım (yapılmadı, karar bekliyor)

- Dil başına küçük bir **kara liste** dosyası (`tools/wordlists/ladder_drop_<dil>.txt`, `build_ladder.py` okur); yukarıdaki "zayıf kelimeler" ilk aday listesi. Kaldırınca zincirin kopup kopmadığına (alternatif en kısa yol) bakılacak.
- Aksan kaybı olan biçimleri (FR/DE) ayıran bir kural: bir kelimenin sayımı yalnızca aksansız biçim gerçekten ayrı geçiyorsa sayılsın.
- Çekim ekli nadir fiil biçimleri için lemma listesi (hunspell kökleri) düşünülebilir.
- Telefonda oynarken yeni zayıf kelimeler görülürse bu dokümana eklenir.
