# 1.3 anahtar kelime alanları (App Store, ONAYLANDI ve build_listing.py'ye işlendi 2026-12-15)

Hazırlandı: 2026-12-15, yerel ASO aracıyla (yalnız okuma; veritabanına, `save_listing`'e ya da mağazaya hiçbir şey yazılmadı).

**Güven notu:** Popülerlik Apple'ın ülke bazlı haftalık tablosundan (2026-11-08 haftası; İtalya 11-15), göreli 1-100 skor, arama sayısı değil. Tabloda olmayan terim eşiğin altındadır (US 48, TR 44, ES 46, MX 44, FR 46, DE 45, BR 41, IT 47). Apple başlık, alt başlık ve anahtar alanını birleştirir; bu yüzden "jeux sans wifi" gibi bir ifade, kelimeler farklı alanlarda olsa da aday olur.

## Asıl bulgu

Yeni oyunların (harita, ülke, başkent, kelime merdiveni) kelimeleri **hiçbir pazarda tabloya girmiyor**: `geography`, `capitals`, `countries`, `coğrafya`, `başkentler`, `geografía`, `hauptstädte`, `capitais`... hepsi eşiğin altında. Bu yüzden onlara karakter harcamıyorum. Asıl kazanç başka yerde:

| Pazar | Terim | Popülerlik | Durum |
|---|---|---|---|
| MX | juegos sin internet | **81** (GAMES sırası 6) | alanda `sin` yoktu, eklendi |
| ES | juegos sin internet | 59 | aynı |
| FR | jeux sans wifi | **71** (sıra 18) | alanda yoktu, `sans,wifi` eklendi |
| TR | kelime oyunu | **70** (sıra 36) | `oyunu` eklendi (başlıkta "Oyunları", alt başlıkta "Kelime" var) |
| BR | jogos offline | 72 (sıra 17) | zaten kapsanıyor; `jogos sem internet` 56 için `sem` eklendi |
| IT | giochi offline | 70 | zaten kapsanıyor; `giochi senza internet` 51 için `senza` eklendi |
| DE | spiele ohne internet | 61 | alanda yoktu, `ohne,internet` eklendi |
| US | offline games / word search / minesweeper / trivia | 70 / 65 / 56 / 60 | offline vardı; `search`, `minesweeper`, `trivia` eklendi |

## Önerilen alanlar (her biri ≤100, başlık ve alt başlıktaki kelimeler tekrarlanmıyor)

| Dil / ülke | Şimdiki | Önerilen | Karakter |
|---|---|---|---|
| EN (US) | sudoku,arrow,offline,nonogram,mini,daily,teaser,calm,relaxing,color,number,lights,tents,streak,flow | `sudoku,offline,search,minesweeper,trivia,quiz,nonogram,daily,mini,calm,relaxing,color,number,streak` | 99/100 |
| TR | sudoku,eğlenceli,çevrimdışı,günlük,beyin,akıl,hafıza,matematik,mini,bilmece,renk,seri,sakin,puzzle | `sudoku,oyunu,çevrimdışı,günlük,beyin,akıl,hafıza,matematik,mini,bilmece,renk,seri,sakin,puzzle,quiz` | 99/100 |
| ES (España) | sudoku,rompecabezas,nonograma,acertijos,offline,internet,racha,relajante,mentales,cerebro,numeros | `sudoku,rompecabezas,nonograma,offline,internet,sin,racha,relajante,mentales,cerebro,sopa,letras` | 95/100 |
| ES (México) | sudoku,rompecabezas,mentales,internet,offline,nonograma,acertijos,racha,relajante,cerebro,numeros | `sudoku,rompecabezas,mentales,internet,offline,sin,sopa,letras,nonograma,racha,relajante,cerebro` | 95/100 |
| FR | sudoku,casse-tete,reflexion,enigmes,nonogramme,hors ligne,internet,quotidien,serie,detente,cerveau | `sudoku,casse-tete,reflexion,quiz,nonogramme,hors ligne,sans,wifi,quotidien,serie,detente,cerveau` | 96/100 |
| DE | sudoku,rätsel,knobeln,nonogramm,gehirntraining,mathe,zahlen,offline,täglich,serie,entspannung,mini | `sudoku,rätsel,nonogramm,gehirntraining,mathe,offline,ohne,internet,täglich,serie,quiz,entspannung` | 97/100 |
| PT-BR | sudoku,quebra-cabeca,puzzle,offline,internet,raciocinio,desafio,diario,sequencia,relaxante,cerebro | `sudoku,quebra-cabeca,puzzle,offline,internet,sem,raciocinio,diario,sequencia,relaxante,cerebro,quiz` | 99/100 |
| IT | sudoku,rompicapo,enigmi,nonogramma,offline,internet,giornaliero,serie,rilassante,cervello,numeri | `sudoku,rompicapo,enigmi,nonogramma,offline,internet,senza,giornaliero,serie,rilassante,cervello,quiz` | 100/100 |

## Neyin yerine ne, ve neden

- **US:** `arrow,lights,tents,flow,teaser` çıktı (ayrı ayrı tabloda yok, `lights out` ve `brain teaser` eşiğin altında). Yerine `search` ("word search" 65, alt başlıkta `word` var), `minesweeper` (56, uygulamada Mayın Tarlası var), `trivia` (60) ve `quiz` (ülke ve başkent oyunları için) geldi.
- **TR:** `eğlenceli` çıktı (genel, tabloda yok). `oyunu` ile "kelime oyunu" (70) aday oluyor, `quiz` harita oyunlarına dönük. Dikkat: bu alanda `kelime oyunları` (çoğul) eşiğin altında, tekil `oyunu` ise 70, yani Türkçe'de tekil biçim kazandırıyor.
- **ES / MX:** `acertijos` ve `numeros` çıktı (eşiğin altında). `sin` ("juegos sin internet": MX 81, ES 59). `sopa,letras`: "sopa de letras" ES 57, MX 59 (`de` başlıkta var).
- **FR:** `enigmes` çıktı, `internet` çıktı ("jeux sans internet" eşiğin altında, "jeux sans wifi" 71). `quiz` (53).
- **DE:** `knobeln`, `zahlen`, `mini` çıktı. "spiele ohne internet" 61 için `ohne,internet`. `quiz` (56).
- **PT-BR / IT:** `desafio` (PT) ve `numeri` (IT) çıktı; `sem` / `senza` ve `quiz` eklendi.

## Karar gerektiren iki nokta

1. **`sopa,letras` (ES/MX) ve `search` (US):** Kelime Avı klasik kelime bulmaca (word search) değil, harfler arasında yol çizerek kelime bulma oyunu. Aramalar benzer ihtiyacı karşılıyor ama birebir aynı oyun değil. İstersen bu üçünü çıkarırım (yerine ES/MX'e `trivial`, US'ye `logic` düşünülebilir).
2. **Başlık ve alt başlık değişmedi.** Türkçe başlıkta "Zeka Oyunları" zaten güçlü (62). İngilizce alt başlık "Word, Math, Logic & Memory" yeni oyunları anlatmıyor ama ülke/harita kelimeleri tabloda olmadığı için değiştirmeye değer bir kazanç görmedim.

## Ölçüm

Yayından sonra `get_traffic` ile (App Store Connect CSV'sini içe aktarırsan) gösterim ve indirme değişimine bakılabilir. Sonuç korelasyondur: sürüm, sürüm notu ve görsel değişimleri de aynı döneme denk gelecek.
