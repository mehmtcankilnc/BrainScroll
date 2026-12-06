# Kelime listesi kaynakları ve lisans araştırması

Tarih: 2026-10-04 (ilk araştırma), son güncelleme 2026-12-03 | Kapsam: 5 harfli kelime listeleri, yedi dil (EN, TR, ES, FR, PT, DE, IT). İlk araştırma TR ve EN içindi; diğer diller aşağıda ayrı bölümde.
Bu belge hukuki danışmanlık değildir. Aşağıdaki bilgiler 4 Ekim 2026'da yapılan web araştırmasına dayanır. **Doğrulandı** işaretli maddeler ilgili sayfadan okundu, **Doğrulanmadı** işaretliler okunamadı ya da kaynak belirsiz. Bir listeyi projeye almadan önce lisans dosyasını ve kaynağını yeniden kontrol et.

## Neye ihtiyacımız var

| Liste | Ne için | Nerede durur |
|---|---|---|
| **Geçerli tahmin sözlüğü** (5 harfli tüm geçerli kelimeler, çekimli biçimler dahil) | Oyuncunun yazdığı kelimenin geçerli olup olmadığını denetlemek | Uygulama içinde gömülü (derlenen pakete girer), repoda da görünür |
| **Cevap havuzu (sonsuz akış)** | Yerelde üretilen oyunlar için cevap seçmek | Uygulama içinde gömülü, tanınan/yaygın kelimeler |

Not: **günlük bulmaca kelime bulmacası değil**, Tek Çizgi'dir (çizgi çizme oyunu) ve hiç kelime kullanmaz. Bu yüzden sunucuda saklanan bir günlük cevap listesi yoktur ve yeni bir kelime dili eklenirken günlük bulmaca için cevap hazırlamak gerekmez.

Önemli sonuç: iki liste de uygulama paketine girer, bu yüzden **lisansın ikili (derlenmiş) dağıtıma izin vermesi** şart.

## İngilizce

| Kaynak | Lisans | Durum | Uygunluk |
|---|---|---|---|
| **SCOWL v2** ([en-wl/wordlist](https://github.com/en-wl/wordlist)) | MIT benzeri. Birçok kaynaktan, BSD uyumlu lisanslarla derlenmiş | Doğrulandı | **Uygun, önerilen.** Boyut seviyeleri (35 küçük ... 85 nadir) yaygınlığı verir: cevap havuzu için küçük bir seviye, geçerli tahminler için büyük bir seviye seçilir. |
| **ENABLE** | Kamu malı (SCOWL'ün kaynaklarından biri, orada belgeli) | Doğrulandı | **Uygun**, çapraz kontrol ve geçerli tahmin sözlüğü için. |
| Moby Words, 12dicts | Kamu malı (SCOWL kaynak listesinde) | Doğrulandı | Uygun, ama gerek yok. |
| NYT Wordle'ın orijinal listeleri | Telifli (The New York Times) | Doğrulandı (marka/telif gerçeği) | **Kullanma.** |
| Collins Scrabble Words, TWL | Telifli | Doğrulanmadı | **Kullanma.** |

**SCOWL'ün şartları:** Telif bildirimleri korunmalı. Debian'ın SCOWL telif dosyasına göre bazı kaynaklar ek bildirim ister (WordNet için Princeton telif ve lisans metni, UKACD için bildirim metni birebir, Ispell için BSD tarzı bildirim). Bu yüzden repoda bir `THIRD_PARTY_NOTICES.md` tutup SCOWL'ün `Copyright` dosyasındaki ilgili metinleri eksiksiz eklemeliyiz.

**Öneri:** SCOWL v2'yi kaynak al. Cevap havuzu için 5 harfli, düşük boyut seviyeli, uygunsuz kelime filtresinden geçmiş bir alt küme. Geçerli tahmin sözlüğü için 5 harfli, daha yüksek seviyeli bir küme. ENABLE ile çapraz kontrol et.

## Türkçe (açık nokta)

Türkçe tarafı İngilizceden çok daha belirsiz.

| Kaynak | Lisans | Durum | Uygunluk |
|---|---|---|---|
| **hunspell-tr** ([tdd-ai/hunspell-tr](https://github.com/tdd-ai/hunspell-tr)) | **MPL-2.0** (repodaki LICENSE dosyası). Arama özetleri MIT diyordu, repo dosyası MPL-2.0 gösteriyor, **dosyaya güven** | Doğrulandı (lisans). Kaynak belirsiz | **Güçlü aday.** Kaynağı "Türkçe metin derlemleri ve sözlüklerden çıkarılmış kelime listeleri" diye geçiyor, hangi sözlüklerden (ör. TDK) olduğu belirtilmemiş. |
| **Zemberek-NLP** ([ahmetaa/zemberek-nlp](https://github.com/ahmetaa/zemberek-nlp)) | Kod Apache-2.0. **Sözlük (lexicon) verisinin ayrı lisansı** okuduğum sayfada belirtilmemiş | Kod lisansı doğrulandı, **veri lisansı doğrulanmadı** | Kullanmadan önce depodaki veri dosyalarının lisansını ve kaynağını doğrudan kontrol et. |
| **FrequencyWords** ([hermitdave/FrequencyWords](https://github.com/hermitdave/FrequencyWords)) | Veri **CC BY-SA 4.0**, kod MIT. OpenSubtitles'tan türetilmiş | Doğrulandı (lisans). Türkçe liste bulunduğu **doğrulanmadı** | Yaygınlık sıralaması için faydalı, ama **share-alike** şartı var. Uygulama paketine gömülecek veride bu şartın nasıl işleyeceği net değil, **kaçınmak daha güvenli**. |
| **TDK Güncel Türkçe Sözlük** | TDK'ya ait, açık lisans yok | Doğrulanmadı | **Kopyalama.** Türkçe Wordle uygulamalarının kelimeleri TDK'dan aldığı basında geçiyor, bu o listelerin kullanılabileceği anlamına gelmez. |
| **Hugo0/wordle** (MIT) | Depo MIT. Listeler çoğunlukla `wooorm/dictionaries` (Hunspell tabanlı) ve FrequencyWords kaynaklı. Türkçe için ayrı lisans belirtilmemiş | Doğrulandı (depo lisansı). Türkçe listenin lisansı **doğrulanmadı** | Depo lisansı listeyi kapsamıyor olabilir. **Kullanma**, kaynağı oradan izle. |
| TS Corpus kelime listesi (~3,2 milyon benzersiz kelime) | Doğrulanmadı | Doğrulanmadı | Çok geniş, ham derlem kelimesi, oyun için uygun değil. |

**Teknik not:** Hunspell sözlükleri çekimli biçimleri değil **kökleri ve ek kurallarını** tutar. Geçerli tahmin sözlüğü için "evler", "gözün" gibi çekimli 5 harfli biçimleri de içermesi gerekir. Bu yüzden kökleri ek kurallarıyla açan (`unmunch` benzeri) bir adım gerekir. Bu aşama Faz 2'nin içine girer.

**Öneri (geçici):**
1. **Geçerli tahmin sözlüğü** için hunspell-tr'yi aday al. MPL-2.0, dosya düzeyinde copyleft'tir: verilen dosyayı **değiştirmeden** kullanırsan MIT'li kodla bir arada dağıtmak sorun olmaz, ama sözlük dosyası MPL-2.0 olarak kalır, lisans metni ve kaynağa bağlantı bildirimde yer alır. Dosyayı değiştirip dağıtırsan değişiklikleri MPL-2.0 altında paylaşmak zorundasın.
2. **Cevap havuzu** için ayrıca **kendi elle derlediğin liste** en güvenli yol: hunspell-tr'den 5 harfli kökleri çıkar, sen (anadil konuşuru olarak) yaygın ve tanınan olanları işaretle. Bu hem kalite kontrolü (zor, nadir ya da uygunsuz kelimeleri ayıklamak) hem de listeyi kendi eserin yapmak için iyi. Birkaç bin kelimelik bir inceleme, tek seferlik bir iş.
3. **Kaynak belirsizliğini kapat:** hunspell-tr deposunda kaynağını sormak için bir issue aç ya da yazarlara ulaş (hangi sözlükler ve derlemler kullanıldı, TDK verisi var mı).

## Karar (2026-10-04)

**Türkçe: seçenek A + kendi cevap havuzumuz.**
- **Geçerli tahmin sözlüğü:** hunspell-tr (MPL-2.0), dosya **değiştirilmeden** kullanılır, lisans metni ve kaynak bağlantısı `THIRD_PARTY_NOTICES.md` içinde yer alır.
- **Cevap havuzu:** Kendi derlememiz. Betik hunspell-tr'den 5 harfli kökleri çıkarır, Claude adayları sınıflandırır (yaygın/nadir/özel isim/uygunsuz/ek), Mehmetcan örneklem kontrolü yapar ve itirazları düzeltir.
- **Kaynak belirsizliği kabul edildi:** hunspell-tr'nin hangi sözlüklerden türetildiği (TDK verisi olup olmadığı) doğrulanmayacak, hukuki kesinlik aranmıyor. Bu bilinçli bir risk kabulüdür. Risk istenirse sonradan B/C seçeneğine dönülerek ya da hunspell-tr deposuna kaynağı soran bir issue açılarak azaltılabilir.

## Hangi oyun hangi listeyi kullanır (2026-12-03)

| Oyun | Geçerli liste | Cevap havuzu |
|---|---|---|
| Kelime Bulmacası | Oyuncunun yazdığı tahmini denetler | Gizli kelimeyi seçer |
| Harf Takası | Tahtadaki altı kelimenin hepsi geçerli listede olmalı | Çözüm kelimeleri buradan seçilir (tek çözüm denetimi de bu havuza göre) |
| Kelime Merdiveni | Her dilin kendi merdiven listesi (`<dil>_ladder.txt`, sıklık süzgeçli) | Merdiven listesinde olan cevaplar uç olur |
| Konu Grupları | Kullanmaz (kendi içerik kataloğu var) | Kullanmaz |

Günlük bulmaca (Tek Çizgi) hiçbir listeyi kullanmaz.

## Bilinen sorun: ara kelimelerin kalitesi (2026-12-03)

Geçerli liste "tahmini kabul et" için yazıldı, yani geniş ve gürültülü. Kelime Merdiveni ara kelimeleri de bu listeden aldığı için oyuncunun tanımadığı kelimeler zincire girebiliyor. Ölçülen örnek (TR): `fosil` kelimesinin tek komşusu `fobil`; `fosil -> dilek` en kısa yolu 8 adım ve hepsi cevap havuzu dışı kelimelerden geçiyor: fosil, fobil, fobin, bobin, bibin, dibin, dilin, dilen, dilek.

Şu an sıklık verisi (kelimenin ne kadar yaygın olduğu) yalnızca Almanca ve İtalyanca cevap havuzlarında kullanıldı (Leipzig haber derlemi, CC BY 4.0). TR, EN, ES, FR, PT cevap havuzları elle ya da boyut seviyesiyle süzüldü.

**Aday çözümler (karar bekliyor):**
- Ara kelimeleri de süzülmüş sıklık listesiyle sınırla: geçerli liste ∩ sıklıkta ilk N kelime. Kaynak adayları: Leipzig Corpora (CC BY 4.0, TR dahil), FrequencyWords (CC BY-SA 4.0, share-alike şartı yüzünden dikkat), wordfreq. Lisansı kullanmadan önce depodan yeniden kontrol et.
- Üreteç yalnızca tanıdık kelimelerden geçen yolu olan çiftleri seçer, `par` bu yolun uzunluğu olur. Önce her dilde bağlı çift sayısı ölçülmeli (cevap havuzları küçük, çiftler az çıkabilir).

## Açık kararlar

- **Veri dosyaları repoda mı olacak:** Public repoda tutmak şeffaf ama lisans yükümlülüklerini görünür kılar. Alternatif: dosyaları repoda tutmayıp derleme sırasında indiren bir betik kullanmak. Uygulama paketinin içindeki dağıtım yine lisansa tabidir.
- **Uygunsuz kelime filtresi:** Cevap havuzundan küfür ve hassas kelimeleri ayıklamak için hem TR hem EN için bir filtre listesi gerekir.
- **Hukuki gözden geçirme:** Mağaza yayınından önce lisans bildirimlerini (THIRD_PARTY_NOTICES.md) bir kez daha gözden geçirmek.

## Sonraki adımlar

- [x] `THIRD_PARTY_NOTICES.md`: SCOWL bildirimi eklendi (hunspell-tr bildirimi TR listesiyle gelecek).
- [ ] ~~hunspell-tr kaynağı hakkında depoya issue aç~~ (isteğe bağlı, risk kabul edildi, yapılmayacak).
- [x] SCOWL'den 5 harfli alt kümeleri üreten betik: `tools/wordlists/build_en.py` (Faz 2). Geçerli tahmin: boyut ≤80 (8813 kelime). Cevap havuzu: boyut ≤35, çekim/romen rakamı/engel listesi ayıklanmış (1986 kelime). Elle engel listesi: `tools/wordlists/blocklist_en.txt`.
- [x] hunspell-tr'yi açan betik ve 5 harf süzgeci: `tools/wordlists/build_tr.py` (Faz 2). Her son ek bayrağı tek bir ekle eşleştiği için yalnızca 5 harfli biçimler üretilir: 25.160 kelime. Bu liste hunspell-tr'den türetildiği için MPL-2.0 olarak kalır, `THIRD_PARTY_NOTICES.md`'de belirtildi. Not: sözlük gürültülü (ör. `ojcik`), bu bilinçli kabul edilen riskin parçası.
- [x] Türkçe cevap havuzu: 6 parçada okunan 10.663 aday kökten 1.102 kelime kaldı (2026-10-05: Mehmetcan tamamını 100'erli parçalarla gözden geçirdi, onaylandı; emir kipleri ve `depre` çıkarıldı. Kural: emir kipi cevap olmaz) (`tools/wordlists/tr_answers_curated.txt`). Sonradan itiraz çıkarsa kelime bu dosyadan silinip betik yeniden çalıştırılır.

## Spanish, French, Portuguese (2026-11-30)

Sources, all hunspell dictionaries used unmodified as the input of `tools/wordlists/build_hunspell.py`:
- **Spanish:** RLA-ES es_ES 2.8 (npm `dictionary-es` 4.0.0). GPL-3 / LGPL-3 / MPL-1.1 to choose from: used under the MPL. Done:
  `es_valid.txt` (8.774 forms), `es_answers.txt` (971 words, chosen by hand from 3.449 candidate stems: common words, no names, no vulgar words).
- **French:** Dicollecte / Grammalecte 7.5 (npm `dictionary-fr` 3.0.0), MPL-2.0. Done (2026-12-01): `fr_valid.txt` (7.008 forms), `fr_answers.txt` (1.204 words, picked by hand).
- **Portuguese (Brazil):** VERO pt_BR 3.2 (npm `dictionary-pt` 4.0.0), LGPL-3 and MPL: used under the MPL. Done (2026-12-01): `pt_valid.txt` (18.215 forms), `pt_answers.txt` (1.280 words, picked by hand).
- **German:** igerman98 (hunspell de_DE) is GPL-2 or later or the OASIS terms, **not usable**. Done (2026-12-01): built from the Leipzig Corpora Collection (CC BY 4.0, news 2021 tagged + 2022) by `tools/wordlists/build_corpus_lists.py`: `de_valid.txt` (3.216 words), `de_answers.txt` (1.000 frequent base-form words without umlauts, drop list `de_answers_drop.txt`). The valid list is smaller than the other languages (news text only, no inflected rare words): a rare word may be refused. If players complain, add a bigger Leipzig corpus (the 1M news file is about 300 MB).
- **Italian:** dict-it is GPL-3, **not usable**. Done (2026-12-01): `it_valid.txt` (4.887 forms) from Morph-it! 0.48 (CC BY-SA 2.0 / LGPL, used under the LGPL); `it_answers.txt` (1.300 most frequent nouns, adjectives and base forms of the Leipzig Italian news corpus, drop list `it_answers_drop.txt`).

Letter rules: accents are removed in the lists and on the keyboard; Spanish keeps `ñ` as a letter (an extra key on the second row).
The daily puzzle is One Line and has no words; the server's per-language checks (results, boards) know a language from migration `20261201090000_spanish.sql`
(it rewrites every check and function that named `('EN', 'TR')`); French and Portuguese came with `20261201100000_french_portuguese.sql` (same rewrite, then `('EN', 'TR', 'ES')` gets FR and PT); German and Italian came with `20261201110000_german_italian.sql` (same rewrite, no answers inserted). The next language is the same kind of file. German is plain A-Z (ä ö ü become a o u, ß becomes ss); the keyboard is QWERTZ.

## Turkish ladder list (`tr_ladder.txt`, 2026-12-03)

- File: `shared/src/commonMain/composeResources/files/words/tr_ladder.txt` (2,081 words, lowercase, `#` lines are comments). Only Kelime Merdiveni reads the ladder lists (`LADDER_LANGUAGES` in `WordListLoader.kt`, now all seven languages).
- Source: the TDK dictionary headwords from the Kaggle dataset "tdk-turkish-words" (erogluegemen, labelled CC0). Generated by `tools/wordlists/build_tr_ladder.py <path to tdk_word_data_all.csv>`: five letters, Turkish alphabet only, proper nouns (`ozel_mi = 1`) dropped, and so is every word seen fewer than **5 times** in the Leipzig Turkish news corpora 2020 + 2022 (300K sentences each, CC BY 4.0, <https://wortschatz.uni-leipzig.de/>; only lowercase spellings are counted). This removes sürre, sütre, setre and similar words players do not know. Measured: 5,268 -> 2,081 words, 1,009 of them are answers (ladder ends); pairs per level Easy 929, Medium 3,334, Hard 8,058. **The CSV and the corpora is not in the repo**, only the derived list.
- Licence caveat: the dictionary text belongs to TDK; the CC0 label on Kaggle may not match the real rights. We keep only a list of five-letter headwords (facts, no definitions). Recorded in THIRD_PARTY_NOTICES.md. If this ever becomes a problem, fall back to the hunspell valid list.
- Result: obscure words are gone from the chains; answers without neighbours in this list are never picked by the generator. Trade-off: a common word that news rarely uses (serçe: 3 hits) is dropped too; lower the threshold in one argument if needed.

## Ladder lists of the other six languages (`<lang>_ladder.txt`, 2026-12-03)

- Files: `shared/src/commonMain/composeResources/files/words/{en,es,fr,pt,de,it}_ladder.txt`. Generated by `tools/wordlists/build_ladder.py <lang> 5 <corpus words files>`.
- Rule: a word of the language's valid or answer list stays if its folded spelling occurs **at least 5 times** in two Leipzig news corpora together (300K sentences each, CC BY 4.0). Corpora used: en 2020+2023, es 2020+2022, fr 2020+2022, pt 2020+2022, de 2021+2022, it 2020+2022. Only lowercase tokens count (German: all tokens, since nouns are capitalised). The corpora are not in the repo.
- Result (words / answers kept as ladder ends): en 2,687 / 1,563; es 2,565 / 851; fr 2,122 / 1,048; pt 2,460 / 1,058; de 2,485 / 845; it 2,209 / 1,269. Pt dropped from 18,215 words: most were rare inflected forms.
- Known limit: frequent inflected forms stay (a lemma list would be needed to drop them), and a few rare words still pass at 5 (es `dista`, de `hurde`, pt `lanco`, it `pozza`). Raise the threshold per language if the device test shows too much noise.
