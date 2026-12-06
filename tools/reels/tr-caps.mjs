// Turkish captions (--lang=tr) for the games that have no TR branch of their own in play.mjs.
// A cap is [hook, ...rest] in the order of timeline.caps. Numbers/times of the English cap are read from it:
//   {0} {1} ... = the numeric tokens of the ENGLISH cap in order (digits, 0:07 times, number words two..twenty as digits)
//   {W0} {W1} ... = the same token written as a Turkish word (yedi)
// restByHook: a different rest for one hook. Written as natural Turkish (not a literal translation).
const WORDS = { two: 2, three: 3, four: 4, five: 5, six: 6, seven: 7, eight: 8, nine: 9, ten: 10, eleven: 11, twelve: 12, thirteen: 13, fourteen: 14, fifteen: 15, sixteen: 16, seventeen: 17, eighteen: 18, nineteen: 19, twenty: 20 };
const TRW = ['sıfır', 'bir', 'iki', 'üç', 'dört', 'beş', 'altı', 'yedi', 'sekiz', 'dokuz', 'on', 'on bir', 'on iki', 'on üç', 'on dört', 'on beş', 'on altı', 'on yedi', 'on sekiz', 'on dokuz', 'yirmi'];
const tokens = (html) => [...html.replace(/<[^>]+>/g, ' ').matchAll(/\d+:\d\d|\d+|\b(?:two|three|four|five|six|seven|eight|nine|ten|eleven|twelve|thirteen|fourteen|fifteen|sixteen|seventeen|eighteen|nineteen|twenty)\b/gi)].map((m) => (/^[a-z]/i.test(m[0]) ? String(WORDS[m[0].toLowerCase()]) : m[0]));
const fill = (tpl, en) => { const t = tokens(en); return tpl.replace(/\{(W?)(\d)\}/g, (_, w, i) => { const v = t[+i]; if (v == null) throw new Error(`cap template needs token ${i}: ${tpl} <- ${en}`); return w ? TRW[+v] ?? v : v; }); };

const MS = '<span class="g">{0} hamle.</span> {1}.<br>Süremi geç.';   // "<N> moves. 0:09. Beat my time."
export const TR_CAPS = {
  arrows: { hooks: ['Kaçabilen oka<br><span class="y">dokun</span>.', 'Tahtayı<br><span class="y">boşalt</span>.', 'Tüm <span class="y">{0} oku</span> temizle.'],
    rest: ['Yalnızca <span class="y">bir</span> okun çıkışı var.', 'Sıra <span class="g">önemli</span>.', '<span class="g">{0} ok.</span> {1}.<br>Süremi geç.'] },
  axissum: { hooks: ['Tek ipucu satır ve<br>sütun <span class="y">toplamları</span>.', 'Yalnızca <span class="y">toplamlara</span><br>bakarak çöz.', '<span class="y">Sayıları</span> sever misin?'],
    rest: ['Her <span class="y">toplam</span> tutana kadar<br>sayıları sil.', 'En <span class="g">kesin</span> hücreyle başla.', '<span class="g">{0}.</span> {1} dokunuş.<br>Süremi geç.'] },
  ballslide: { hooks: ['Her hücreyi<br><span class="y">{0} kaydırmada</span> boya.', 'Tahtanın <span class="g">dolmasını</span> izle.', '<span class="y">{0} kaydırmayı</span><br>tutturabilir misin?'],
    rest: ['Yolu <span class="y">bulabilir</span> misin?', 'İşte <span class="g">bir yol</span>.', '<span class="g">{0} kaydırma.</span> {1}.<br>Süremi geç.'],
    restByHook: { 2: ['<span class="y">{0} kaydırmada</span><br>yapabilir misin?', 'İşte <span class="g">bir yol</span>.', '<span class="g">{0} kaydırma.</span> {1}.<br>Süremi geç.'] } },
  blockout: { hooks: ['<span class="y">Turuncu</span> bloğu<br>kurtar.', 'Yolun <span class="y">açılışını</span><br>izle.', '<span class="y">{0} hamlede</span> temizle.'],
    rest: ['Blokları kaydır. <span class="y">Yolu aç</span>.', 'Her seferinde <span class="g">bir kaydırma</span>.', MS] },
  codebreaker: { hooks: ['<span class="y">{0} denemede</span><br>kodu kır.', 'Son ipucu<br><span class="y">her şeyi ele veriyor</span>.', '<span class="y">Mastermind</span> sevenler.'],
    rest: ['Halkalar neyin <span class="y">yakın</span> olduğunu söyler.', 'Her ipucu işi <span class="g">daraltır</span>.', 'Geriye <span class="g">tek kod</span> kaldı.', '<span class="g">{0} deneme.</span> {1}.<br>Bunu geçebilir misin?'] },
  colorseq: { hooks: ['Renk dizisini<br><span class="y">tekrarla</span>.', 'Ne kadar<br><span class="y">dayanabilirsin</span>?', 'Dizinin <span class="y">uzamasını</span><br>izle.'],
    rest: ['Işıkları <span class="y">izle</span>.<br>Sonra tekrarla.', 'Her tur <span class="g">bir ışık</span> ekler.', 'Tek hata ve <span class="r">bitti</span>.', '<span class="y">{0} tur.</span> {1} ışık.<br>Bunu geç.'] },
  crosssum: { hooks: ['<span class="y">Toplamlar</span> tutacak<br>şekilde doldur.', 'Yalnızca <span class="y">bir sayı</span><br>uyuyor.', '<span class="y">Kakuro</span> havası.'],
    rest: ['Her blok, ipucundaki<br><span class="y">toplama</span> eşit olmalı.', 'Blokta tekrar yok.<br>Tek kombinasyon <span class="g">tutuyor</span>.', '<span class="g">{0}.</span> Her toplam tuttu.<br>Süremi geç.'] },
  cubefold: { hooks: ['Bu açılım hangi<br><span class="y">küp</span> olur?', '<span class="y">Katlamayı</span><br>kafanda yap.', '<span class="y">Uzamsal</span> düşünenler.<br>Bu tam sana göre.'],
    rest: ['Aç. <span class="y">Döndür</span>.<br>Eşleştir.', 'Altı soru.<br>Tek yanlış <span class="o">bitirir</span>.', '<span class="g">{0}.</span> Altı soru.<br>Süremi geç.'] },
  fences: { hooks: ['Kaç <span class="y">çizgi</span><br>gerekir?', 'Döngünün <span class="y">kapanışını</span><br>izle.', 'Tek döngü.<br><span class="y">Kesişme yok</span>.'],
    rest: ['Her <span class="y">sayı</span> kendi kenarlarını sayar.', 'Tek döngü. <span class="g">Her sayı</span> memnun.', '<span class="g">{0} çizgi.</span> {1}.<br>Süremi geç.'] },
  flashgrid: { hooks: ['Yanıp sönenleri<br><span class="y">aklında tut</span>.', 'Kaç tanesini<br><span class="y">aklında tutabilirsin</span>?', 'Hatırlamak için<br>birkaç <span class="y">saniye</span>.'],
    rest: ['Yanar, sonra <span class="y">kaybolur</span>.', 'Her tur <span class="g">zorlaşır</span>.', 'Her turda bir <span class="y">kare</span> daha.', '<span class="y">{0} tur.</span> {1} kare.<br>Bunu geç.'] },
  fruit: { hooks: ['Her <span class="y">meyve</span> bir sayı.<br><span class="g">Son satırı</span> çöz.', 'Dur,<br><span class="y">üs</span> mü?', '<span class="y">Meyveli</span> matematik.'],
    rest: ['🍎 <span class="y">= {0}</span>', '🍌 <span class="y">= {0}</span>', '🍇 <span class="y">= {0}</span>', '🍒 <span class="y">= {0}</span>', 'Şimdi <span class="g">son satır</span>.', '<span class="g">{0}.</span> {1}.<br>Süremi geç.'] },
  greaterless: { hooks: ['Hangisi <span class="y">büyük</span>?', '<span class="y">1 ile 4</span> arasını doldur.<br>Tek çözüm.', 'Sayı <span class="y">mantığı</span>.'],
    rest: ['İşaret <span class="y">küçük</span> olan hücreyi gösterir.', 'Satır ve sütunda<br>sayı <span class="g">tekrarlanmaz</span>.', '<span class="g">{0}.</span> Her işaret doğru.<br>Süremi geç.'] },
  hanoi: { hooks: ['Beş disk.<br>En iyisi: <span class="y">{1} hamle</span>.', '<span class="y">{0} hamlede</span> yapabilir misin?', 'Hanoi, ama diskler<br><span class="y">karışık başlıyor</span>.'],
    rest: ['Büyük disk <span class="g">küçüğün</span> üstüne gelmez.', MS] },
  jigsaw: { hooks: ['<span class="y">Çarpık</span> kutulu<br>Sudoku.', '<span class="y">7</span> nerede?<br>Bulabilir misin?', 'Sudoku sana<br><span class="y">kolay mı</span> geldi?'],
    rest: ['Tek hücre. <span class="y">Tek sayı</span>.', 'Kurallar aynı. Kutular <span class="g">çarpık</span>.', '<span class="g">Çözüldü.</span> {0}.<br>Süremi geç.'] },
  lamps: { hooks: ['<span class="y">Her</span> hücreyi<br>aydınlat.', '<span class="y">Işığın</span> yayılmasını<br>izle.', 'İki ampul birbirini<br><span class="y">görmemeli</span>.'],
    rest: ['Ampul <span class="y">satırını</span><br>ve <span class="y">sütununu</span> aydınlatır.', 'Birbirini gören iki ampul<br><span class="r">kırmızı</span> olur.', 'Sayılı duvarlar yanındaki<br><span class="y">ampulleri</span> sayar.', '<span class="g">{0}.</span> Her hücre aydınlandı.<br>Süremi geç.'] },
  lasers: { hooks: ['<span class="y">Her hedefi</span> aydınlat.', '<span class="y">{0} dönüşle</span><br>çöz.', 'Tek ayna<br><span class="y">her şeyi</span> değiştirir.'],
    rest: ['<span class="g">Işını</span> izle.', '<span class="g">{0} dönüş.</span> {1}.<br>Süremi geç.'] },
  lights: { hooks: ['<span class="y">Hepsini</span><br>söndür.', '<span class="y">{0} dokunuşta</span><br>yapabilir misin?', 'Tek dokunuş<br><span class="y">beşini</span> değiştirir.'],
    rest: ['Dokunuş <span class="y">komşuları</span><br>da çevirir.', 'En kısa yol <span class="g">{W0}</span> dokunuş.', '<span class="g">{0}.</span> Yedi hamle.<br>Süremi geç.'] },
  line: { hooks: ['Bugünün bulmacası.<br><span class="y">TEK çizgiyle</span> çiz.', 'Her gün <span class="y">yeni bulmaca</span>.<br><span class="g">Herkes</span> için aynı.', '<span class="y">İmkânsız</span> görünüyor.<br>Değil.'],
    rest: ['Bugünün bulmacası. <span class="g">Her kare.</span>', '<span class="g">{0}.</span> Süremi geç.<br>Her gün <span class="y">yeni bulmaca</span>.'] },
  lonenumber: { hooks: ['Her sayı<br><span class="y">tek başına</span> durmalı.', '<span class="y">Tekrar edenleri</span><br>karart.', '<span class="y">Hitori</span> severler.<br>Bu tam sana göre.'],
    rest: ['<span class="y">Tekrar edenleri</span> karart.<br>Kırmızı sayılar tekrar ediyor.', 'Kararan hücreler<br><span class="r">asla değmez</span>.', 'Geri kalanı<br><span class="g">tek parça</span> tut.', '<span class="g">{0}.</span> Her sayı tek.<br>Süremi geç.'] },
  matchsticks: { hooks: ['<span class="y">TEK</span> çöpü oynat.<br><span class="g">Toplamı</span> düzelt.', '<span class="y">{0} saniyen</span> var.', 'Hatayı <span class="y">bulabilir</span> misin?'],
    rest: ['Hangi çöp <span class="y">oynar</span>?', 'İşte <span class="g">hamle</span>.', '<span class="g">Tek çöp.</span> {0}.<br>Süremi geç.'] },
  memory: { hooks: ['<span class="y">{0} çifti</span> da<br>aklında tut.', 'Bunu nasıl<br><span class="y">hatırladılar</span>?', 'Her <span class="y">çiftin</span><br>eşleşmesini izle.'],
    rest: ['Bak. <span class="y">Aklında tut</span>. <span class="g">Eşleştir</span>.', '<span class="g">{0} çift.</span> {1} hamle. {2}.<br>Skorumu geç.'] },
  mines: { hooks: ['<span class="y">Tahmin</span><br>gerekmez.', '<span class="y">Sıfır tahminle</span><br>temizle.', 'Yalnızca mantık.<br><span class="y">Şans yok</span>.'],
    rest: ['Bir hücre açık. Gerisini <span class="y">mantık</span> halleder.', 'Her hamle <span class="g">kesin</span>.', '<span class="g">{0}.</span> Tahmin yok.<br>Süremi geç.'] },
  minesrage: { hooks: ['Hangi hücre<br><span class="y">güvenli</span>?', 'Mantık bir hücrenin<br><span class="y">güvenli</span> olduğunu söylüyor.', 'Tek dokunuş.<br>Mayına <span class="y">basma</span>.'],
    rest: ['Bir hücre açık. Gerisini <span class="y">mantık</span> halleder.', '<span class="g">Güvenli</span> hücreyi bul.<br>Acele etme.', 'Ben dokunmadan <span class="y">önce</span> bul.', '<span class="r">Yanlış dokunuş.</span>', '<span class="r">Mayın.</span> Yanlış hücreye dokundum.<br>Sen fark edebilir miydin?'] },
  mirror: { hooks: ['İki <span class="y">yarıyı</span><br>eşleştir.', '<span class="y">Öbür yarıyı</span><br>boya.', '<span class="y">{0} dokunuşta</span><br>yansıt.'],
    rest: ['Hazır yarı <span class="y">yolu gösterir</span>.', '<span class="g">Yansımasını</span> boya.', '<span class="g">{0} dokunuş.</span> {1}.<br>Süremi geç.'] },
  nonogram: { hooks: ['Bu sayıların arasında<br>ne <span class="y">saklı</span>?', 'Sayıları doldur.<br>Bir <span class="y">resim</span> çıkıyor.', '<span class="y">{0} saniyede</span> çöz.'],
    rest: ['Sayıları <span class="g">doldur</span>.', 'Bu bir <span class="b">roket</span>!'],
    restByHook: { 2: ['Her sayı bir <span class="y">ipucu</span>.', 'Bu bir <span class="b">roket</span>!'] } },
  oddone: { hooks: ['Hangi sayı<br>diğerlerine <span class="y">uymuyor</span>?', 'Kaç <span class="y">tur</span><br>geçebilirsin?', 'Dördü <span class="y">kurala</span> uyuyor.<br>Biri uymuyor.'],
    rest: ['Dördü bir <span class="y">kurala</span> uyuyor.<br>Biri <span class="y">uymuyor</span>.', 'Şimdilik kolay.<br><span class="y">Acele etme</span>.', 'Ben bulmadan <span class="y">önce</span> bul.', '<span class="r">Yanlış seçim.</span>', '<span class="o">{0} tur.</span> Bir yanlış seçim.<br>Sen fark edebilir miydin?'] },
  pipes: { hooks: ['Döndürmek için dokun.<br><span class="y">Açık uç</span> kalmasın.', '<span class="y">{0} dokunuşta</span> bağla.', '<span class="y">Her boruyu</span><br>bağlayabilir misin?'],
    rest: ['Her uç <span class="g">buluşmalı</span>.', '<span class="g">{0} dokunuş.</span> {1}.<br>Süremi geç.'] },
  promo: { hooks: ['<span class="y">Bulmacaları</span> sever misin?<br>Neden <span class="y">bunu</span> indirmiyorsun?', 'Basit bir bulmacada<br><span class="y">reklamdan</span> bıktın mı?', '<span class="y">{0}</span> bulmaca oyunu.<br>Tek akış. <span class="y">Kaydır.</span>', 'Onlarca uygulama indirmekten<br><span class="y">bıktın mı</span>?'],
    rest: ['Kaydır. Her seferinde<br>yeni bir <span class="y">bulmaca</span>.'], restByHook: { 2: ['<span class="y">Reklam</span> yok.<br><span class="y">Hiç.</span>'], 4: ['Ya hepsi <span class="g">tek akışta</span><br>olsaydı?', 'Kaydır. Her seferinde<br>yeni bir <span class="y">bulmaca</span>.'] } },
  queens: { hooks: ['Yedi vezir.<br><span class="y">Hiçbiri saldıramaz.</span>', 'Bir vezir kilitli.<br><span class="y">Altı tane</span> daha yerleştir.', '<span class="y">Satranç</span> beynin var mı?'],
    rest: ['Satır. Sütun. <span class="g">Çaprazlar</span>.', MS] },
  rectangles: { hooks: ['Her sayı bir<br><span class="y">alan</span>.', '<span class="y">{0} dikdörtgene</span><br>böl.', 'Izgaranın<br><span class="y">kesilişini</span> izle.'],
    rest: ['Her dikdörtgende <span class="y">tek sayı</span> olur.', '<span class="g">Yalnızca</span> dikdörtgen.', '<span class="g">{0} dikdörtgen.</span> {1}.<br>Süremi geç.'] },
  slide: { hooks: ['<span class="y">{0} hamlede</span><br>yapabilir misin?', 'Taşların yerine<br><span class="y">kaymasını</span> izle.', '<span class="y">1 ile 15</span> arasını<br>sıraya diz.'],
    rest: ['Taşa dokun. <span class="y">Kayar</span>.', 'Taşlar tek tek <span class="g">yerine oturur</span>.', MS] },
  sudoku: { hooks: ['Buraya yalnızca<br><span class="y">BİR sayı</span> uyuyor.', 'Yalnızca <span class="y">{0} sayıyla</span><br>başla.', '<span class="y">Görüyor</span> musun?'],
    rest: ['Satır, sütun ve kutu<br><span class="g">sekizini</span> eler.', 'Her seferinde <span class="g">bir hücre</span>.', '<span class="g">Çözüldü.</span> {0}.<br>Süremi geç.'] },
  target: { hooks: ['Bu sayılarla<br><span class="y">hedefi</span> vur.', 'Dur,<br>bu <span class="y">oluyor</span> mu?', 'Matematik beyinleri,<br><span class="y">öne çıkın</span>.'],
    rest: ['<span class="y">{0}</span> sayısına ulaş.', '<span class="y">{0}</span> sayısına <span class="g">{1}</span> hamlede ulaş.', '<span class="g">{0} hamle.</span> {1}.<br>Daha hızlı yapabilir misin?'] },
  tents: { hooks: ['Her ağaca bir<br><span class="y">çadır</span> lazım.', '<span class="y">{0} çadırın</span> hepsini bul.', '<span class="y">Kampın</span><br>dolmasını izle.'],
    rest: ['İki çadır <span class="y">değmez</span>.', '<span class="g">Sayılar</span> onları sayar.', '<span class="g">{0} çadır.</span> {1}.<br>Süremi geç.'] },
  topics: { hooks: ['16 kelime.<br><span class="g">4 gizli grup.</span>', '<span class="y">Bağlantıyı</span> bul.', 'Beynin<br><span class="y">sınanıyor</span>.'],
    rest: ['Hepsini<br><span class="y">bulabilir</span> misin?', 'İşte <span class="g">cevap</span>.', '<span class="g">{0} grup.</span> {1} hata.<br>{2}. Süremi geç.'] },
  tubes: { hooks: ['Hata yapmadan<br><span class="y">sırala</span>.', '<span class="y">Takıldın</span> mı?<br>Bu sefer hayır.', 'Her şeyi <span class="y">sıralayanlar</span><br>için.'],
    rest: ['Dök. <span class="g">Sırala</span>. Tekrarla.', MS] },
  untangle: { hooks: ['Hiçbir <span class="y">çizgi</span> kesişmesin.', '<span class="y">{0} saniyede</span><br>çöz.', '<span class="y">Karışıklığa</span><br>dayanamıyor musun?'],
    rest: ['<span class="g">Noktaları</span> sürükle.', MS] },
  word: { hooks: ['Kelimeyi<br><span class="y">{0} denemede</span> bul.', 'Dur, kelime<br><span class="y">bu mu</span>?', 'Kelime <span class="y">meraklılarına</span>.'],
    rest: ['Beş harf. <span class="y">Beş</span> hak.', 'Renkler seçenekleri <span class="g">daraltır</span>.', '<span class="g">{0} tahmin.</span><br>Bunu geç.'] },
  zerosones: { hooks: ['Üç tane <span class="y">aynı</span> olmaz.', 'İki tane <span class="y">1</span>.<br>Sırada ne var?', '<span class="y">0</span> ve <span class="y">1</span> ile<br>dolmasını izle.'],
    rest: ['İki <span class="y">1</span> varsa sırada <span class="y">0</span> gelir.', 'Üç <span class="g">aynı</span> yok.<br>0 ve 1 sayısı eşit.', '<span class="g">{0}.</span> Dengeli.<br>Süremi geç.'] },
};

// caps = the English timeline.caps ({from,to,html}); returns them with Turkish html
export function trCaps(kind, hook, caps) {
  const t = TR_CAPS[kind]; if (!t || !caps.length) return caps;
  const rest = (t.restByHook && t.restByHook[hook]) || t.rest, tpls = [t.hooks[hook - 1], ...rest];
  if (tpls.length !== caps.length || tpls.some((x) => x == null)) throw new Error(`${kind} h${hook}: ${caps.length} captions but ${tpls.length} Turkish ones`);
  return caps.map((c, i) => ({ ...c, html: fill(tpls[i], c.html) }));
}
