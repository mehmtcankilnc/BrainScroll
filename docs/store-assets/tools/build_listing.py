"""Writes docs/store-listing.md: the store texts (App Store and Google Play) of every language, with the character count of each field.

    python build_listing.py

Edit the texts here, run it, then paste from the file. A field over its limit is marked in the file and listed at the end of the run.
"""
import os

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(os.path.dirname(os.path.dirname(os.path.dirname(HERE))), 'docs', 'store-listing.md')

EN_LINKS = ('https://playbrainscroll.com/en/terms', 'https://playbrainscroll.com/en/privacy')
TR_LINKS = ('https://playbrainscroll.com/terms', 'https://playbrainscroll.com/privacy')
SUPPORT = 'support@playbrainscroll.com'

# name, code of the App Store Connect list, code of the Google Play list, text of "sign in with ..." on iOS and on Android
L = {}

L['tr'] = dict(
    name='Türkçe (TR)', asc='Turkish', play='tr-TR', ios='Apple veya Google', android='Google', links=TR_LINKS, links_label=('Kullanım Koşulları', 'Gizlilik Politikası'),
    ad='Zeka Oyunları: Brain Scroll', altbaslik='Bulmaca, Kelime, Mantık, Sayı',
    anahtar='sudoku,oyunu,çevrimdışı,günlük,beyin,akıl,hafıza,matematik,mini,bilmece,renk,seri,sakin,puzzle,quiz',
    tanitim='Kaydır, çöz, sıradakine geç. 47 kısa zeka oyunu, her gün yeni bir bulmaca, sana göre şekillenen akış, nedenini de anlatan ipuçları ve arkadaşlarınla yarış. Reklam yok.',
    kisa='Sana göre şekillenen sonsuz akışta kısa zeka oyunları. Kaydır, çöz, tekrarla.',
    yenilikler="BrainScroll 1.3 geldi!\n\n• 10 yeni oyun: Harf Takası, Kelime Merdiveni, Açı Tahmini, Kaç Tane?, Doluluk, Kelime Avı, Nereye Çıkacak, Ülkeyi Bul, Hangi Ülke ve Başkenti Bul. Toplam 47 oyun.\n• Sana göre şekillenen akış: oynadığın oyunlara göre akış sana uyum sağlar. Açılışta günlük bulmaca şeridi seni karşılar.\n• Seviye, XP ve rozetler: çözdükçe seviye atla, rozetleri maskotuna giydir.\n• Günlük hatırlatıcı (isteğe bağlı): saati Ayarlar'dan seç.\n• Yenilenen profil sayfası.\n• Küçük iyileştirmeler ve hata düzeltmeleri.",
    aciklama='''BrainScroll, kısa ve akıllı bulmacalardan oluşan sonsuz bir akış. Parmağını kaydır, bir sonraki oyun gelsin: saniyeler içinde başlar, birkaç dakikada biter.

47 OYUN, TEK AKIŞ
Sudoku ve nonogram gibi klasiklerden kelime, hafıza, mantık ve sayı oyunlarına, haritada ülke ve başkent bulmaya kadar onlarca farklı zeka oyunu. Her oyunun zorluğunu Kolay, Orta ya da Zor olarak ayarla.

SANA GÖRE ŞEKİLLENEN AKIŞ
Akışını sen kur: hangi oyunların geleceğini seç. Akış, oynadığın ve geçtiğin oyunlara göre zamanla sana uyum sağlar. İstersen seçmediğin oyunlardan arada öneriler de gelir, istersen bunu kapatırsın.

HER GÜN YENİ BİR BULMACA
Günün bulmacası herkes için aynı. Çöz, süreni arkadaşlarınla ve diğer oyuncularla karşılaştır, gün serini büyüt. İstersen günlük hatırlatıcıyı aç, serin tehlikedeyse haber verelim.

SEVİYE, XP VE ROZETLER
Çözdükçe XP kazan, seviye atla, rozet topla. Rozetleri maskotuna giydir. Serin uzadıkça uygulama simgesindeki maskot da heyecanlanır.

TAKILDIĞINDA İPUCU
İpucu sadece cevabı göstermez, neden öyle olduğunu da anlatır. Her gün ücretsiz ipucu hakkın var. Nasıl oynanır kartlarıyla her oyuna hızlıca başlarsın.

SERİ, SIRALAMA, ARKADAŞLAR
Seri tut, günlük sıralamada yerini gör, arkadaşlarını davet et. Giriş yapmak isteğe bağlı: misafir olarak hemen başla, istersen {signin} ile giriş yapıp ilerlemeni yedekle.

7 DİLDE
Türkçe, İngilizce, İspanyolca, Fransızca, Portekizce, Almanca ve İtalyanca. Kelime oyunları her dilde o dilin kelimeleriyle oynanır.

SADE VE DÜRÜST
Reklam yok. Oyunların çoğu internetsiz oynanır (günlük bulmaca ve sıralamalar için bağlantı gerekir). Hiçbir oyun kilitli değil.

BRAINSCROLL PRO (isteğe bağlı, tek seferlik ödeme, abonelik değil)
• Sınırsız ipucu
• Daha fazla seri koruma hakkı
• Profilinde Pro rozeti
İstersen ipucu paketleri de alabilirsin (tek seferlik).

{support}''',
)

L['en'] = dict(
    name='İngilizce (US)', asc='English (U.S.)', play='en-US', ios='Apple or Google', android='Google', links=EN_LINKS, links_label=('Terms of Use', 'Privacy Policy'),
    ad='Puzzle Games: Brain Scroll', altbaslik='Word, Math, Logic & Memory',
    anahtar='sudoku,offline,search,minesweeper,trivia,quiz,nonogram,daily,mini,calm,relaxing,color,number,streak',
    tanitim='Swipe, solve, move on. 47 quick puzzle games, a new daily puzzle, a feed that adapts to you, hints that explain the why, and friends to race against. No ads.',
    kisa='Quick puzzle games in an endless feed that adapts to you. Swipe, solve, repeat.',
    yenilikler='BrainScroll 1.3 is here!\n\n• 10 new games: Letter Swap, Word Ladder, Angle Sense, How Many?, How Full?, Word Hunt, Which Exit?, Find the Country, Which Country and Find the Capital. 47 games in total.\n• A feed that adapts to you: it learns from the games you play. A daily puzzle strip greets you when you open the app.\n• Levels, XP and badges: level up as you solve and dress your mascot in your badges.\n• Daily reminder (optional): pick the time in Settings.\n• A redesigned profile page.\n• Small improvements and bug fixes.',
    aciklama='''BrainScroll is an endless feed of short, smart puzzles. Swipe and the next game appears: it starts in seconds and is done in a few minutes.

47 GAMES, ONE FEED
From classics like sudoku and nonograms to word, memory, logic and number games, and even finding countries and capitals on a map. Set each game to Easy, Medium or Hard.

A FEED THAT ADAPTS TO YOU
Build your own feed: choose which games show up. Over time the feed learns from the games you play and the ones you skip. If you like, it also mixes in a game you did not pick now and then, and you can turn that off.

A NEW PUZZLE EVERY DAY
The daily puzzle is the same for everyone. Solve it, compare your time with friends and other players, and grow your daily streak. Turn on the daily reminder and we will tell you when your streak is at risk.

LEVELS, XP AND BADGES
Earn XP as you solve, level up and collect badges. Dress your mascot in them. As your streak grows, the mascot on your app icon gets more excited.

A HINT WHEN YOU GET STUCK
A hint does not just show the answer, it tells you why. You get free hints every day. Quick how-to-play cards get you into any game fast.

STREAKS, RANKINGS, FRIENDS
Keep a streak, see where you stand on the daily ranking, invite friends. Signing in is optional: start right away as a guest, and sign in with {signin} whenever you want to back up your progress.

IN 7 LANGUAGES
Turkish, English, Spanish, French, Portuguese, German and Italian. Word games are played with that language's own words.

SIMPLE AND HONEST
No ads. Most games work offline (the daily puzzle and rankings need a connection). No game is locked.

BRAINSCROLL PRO (optional, one-time payment, not a subscription)
• Unlimited hints
• More streak protection
• A Pro badge on your profile
You can also buy hint packs (one-time).

{support}''',
)

L['es'] = dict(
    name='Español (España)', asc='Spanish (Spain)', play='es-ES', ios='Apple o Google', android='Google', links=EN_LINKS, links_label=('Condiciones de uso (en inglés)', 'Política de privacidad (en inglés)'),
    ad='Juegos de Puzzle: Brain Scroll', altbaslik='Palabras, Lógica, Memoria',
    anahtar='sudoku,rompecabezas,nonograma,offline,internet,sin,racha,relajante,mentales,cerebro,sopa,letras',
    tanitim='Desliza, resuelve y pasa al siguiente. 47 juegos de ingenio, un puzzle diario, un flujo que se adapta a ti, pistas que explican el porqué y amigos con quienes competir.',
    kisa='Juegos de ingenio en un flujo infinito que se adapta a ti. Desliza, resuelve.',
    yenilikler='¡BrainScroll 1.3 ya está aquí!\n\n• 10 juegos nuevos: Cambio de letras, Escalera de Palabras, Sentido del ángulo, ¿Cuántos?, Llenado, Caza de palabras, ¿Por dónde sale?, Encuentra el País, ¿Qué País? y Encuentra la Capital. 47 juegos en total.\n• Un flujo que se adapta a ti: aprende de los juegos que juegas. Al abrir la app te recibe una franja con el puzzle del día.\n• Niveles, XP e insignias: sube de nivel al resolver y viste a tu mascota con tus insignias.\n• Recordatorio diario (opcional): elige la hora en Ajustes.\n• Perfil renovado.\n• Pequeñas mejoras y corrección de errores.',
    aciklama='''BrainScroll es un flujo infinito de puzzles cortos e ingeniosos. Desliza y aparece el siguiente juego: empieza en segundos y termina en pocos minutos.

47 JUEGOS, UN SOLO FLUJO
Desde clásicos como el sudoku y el nonograma hasta juegos de palabras, memoria, lógica y números, e incluso encontrar países y capitales en un mapa. Ajusta la dificultad de cada juego en Fácil, Medio o Difícil.

UN FLUJO QUE SE ADAPTA A TI
Crea tu propio flujo: elige qué juegos aparecen. Con el tiempo, el flujo aprende de los juegos que juegas y de los que saltas. Si quieres, de vez en cuando también mezcla un juego que no elegiste, y puedes desactivarlo.

UN PUZZLE NUEVO CADA DÍA
El puzzle del día es el mismo para todos. Resuélvelo, compara tu tiempo con tus amigos y con otros jugadores, y alarga tu racha diaria. Activa el recordatorio diario y te avisamos si tu racha está en peligro.

NIVELES, XP E INSIGNIAS
Gana XP al resolver, sube de nivel y colecciona insignias. Vístelas a tu mascota. Cuanto más crece tu racha, más se emociona la mascota del icono de la app.

UNA PISTA CUANDO TE ATASCAS
La pista no solo muestra la respuesta, también explica el porqué. Cada día tienes pistas gratis. Con las tarjetas de cómo se juega entras en cualquier juego enseguida.

RACHAS, CLASIFICACIONES, AMIGOS
Mantén tu racha, mira tu puesto en la clasificación diaria e invita a tus amigos. Iniciar sesión es opcional: empieza ya como invitado y, cuando quieras guardar tu progreso, entra con {signin}.

EN 7 IDIOMAS
Turco, inglés, español, francés, portugués, alemán e italiano. Los juegos de palabras se juegan con las palabras de cada idioma.

SIMPLE Y HONESTO
Sin anuncios. La mayoría de los juegos funcionan sin conexión (el puzzle diario y las clasificaciones necesitan internet). Ningún juego está bloqueado.

BRAINSCROLL PRO (opcional, pago único, no es una suscripción)
• Pistas ilimitadas
• Más protección de racha
• Insignia Pro en tu perfil
También puedes comprar paquetes de pistas (pago único).

Dudas y sugerencias: {support}''',
)

L['es_mx'] = dict(
    name='Español (México)', asc='Spanish (Mexico)', play='es-419', ios='Apple o Google', android='Google', links=EN_LINKS, links_label=('Condiciones de uso (en inglés)', 'Política de privacidad (en inglés)'),
    ad='Juegos de Puzzle: Brain Scroll', altbaslik='Palabras, Lógica, Memoria',
    anahtar='sudoku,rompecabezas,mentales,internet,offline,sin,sopa,letras,nonograma,racha,relajante,cerebro',
    tanitim='Desliza, resuelve y pasa al siguiente. 47 juegos de ingenio, un puzzle diario, un flujo que se adapta a ti, pistas que explican el porqué y amigos con quienes competir.',
    kisa='Juegos de ingenio en un flujo infinito que se adapta a ti. Desliza, resuelve.',
    yenilikler='¡BrainScroll 1.3 ya está aquí!\n\n• 10 juegos nuevos: Cambio de letras, Escalera de Palabras, Sentido del ángulo, ¿Cuántos?, Llenado, Caza de palabras, ¿Por dónde sale?, Encuentra el País, ¿Qué País? y Encuentra la Capital. 47 juegos en total.\n• Un flujo que se adapta a ti: aprende de los juegos que juegas. Al abrir la app te recibe una franja con el puzzle del día.\n• Niveles, XP e insignias: sube de nivel al resolver y viste a tu mascota con tus insignias.\n• Recordatorio diario (opcional): elige la hora en Ajustes.\n• Perfil renovado.\n• Pequeñas mejoras y corrección de errores.',
    aciklama=None,  # same as Spanish (Spain)
)

L['fr'] = dict(
    name='Français (France)', asc='French', play='fr-FR', ios='Apple ou Google', android='Google', links=EN_LINKS, links_label=("Conditions d'utilisation (en anglais)", 'Politique de confidentialité (en anglais)'),
    ad='Jeux de Puzzle: Brain Scroll', altbaslik='Mots, Logique, Mémoire, Maths',
    anahtar='sudoku,casse-tete,reflexion,quiz,nonogramme,hors ligne,sans,wifi,quotidien,serie,detente,cerveau',
    tanitim="Défile, résous, passe au suivant. 47 jeux de réflexion, un nouveau puzzle par jour, un flux qui s'adapte à toi, des indices qui expliquent pourquoi et des amis à défier.",
    kisa="Jeux de réflexion dans un flux infini qui s'adapte à toi. Glisse, résous.",
    yenilikler="BrainScroll 1.3 est là !\n\n• 10 nouveaux jeux : Échange de lettres, Échelle de Mots, Sens de l’angle, Combien ?, Remplissage, Chasse aux mots, Quelle sortie ?, Trouve le Pays, Quel Pays et Trouve la Capitale. 47 jeux au total.\n• Un flux qui s'adapte à toi : il apprend des jeux auxquels tu joues. Un bandeau avec le puzzle du jour t'accueille à l'ouverture.\n• Niveaux, XP et badges : monte de niveau en résolvant et habille ta mascotte avec tes badges.\n• Rappel quotidien (facultatif) : choisis l'heure dans les Réglages.\n• Page de profil repensée.\n• Petites améliorations et corrections de bugs.",
    aciklama='''BrainScroll est un flux infini de petits casse-tête malins. Il suffit de faire défiler : le jeu suivant démarre en quelques secondes et se termine en quelques minutes.

47 JEUX, UN SEUL FLUX
Des classiques comme le sudoku et le nonogramme aux jeux de mots, de mémoire, de logique et de chiffres, jusqu'à trouver pays et capitales sur une carte. Règle la difficulté de chaque jeu sur Facile, Moyen ou Difficile.

UN FLUX QUI S'ADAPTE À TOI
Compose ton propre flux : choisis les jeux qui apparaissent. Avec le temps, le flux apprend des jeux auxquels tu joues et de ceux que tu passes. Si tu veux, il glisse aussi de temps en temps un jeu que tu n'as pas choisi, et tu peux désactiver cela.

UN NOUVEAU PUZZLE CHAQUE JOUR
Le puzzle du jour est le même pour tout le monde. Résous-le, compare ton temps avec tes amis et les autres joueurs, et allonge ta série quotidienne. Active le rappel quotidien et on te prévient quand ta série est en danger.

NIVEAUX, XP ET BADGES
Gagne de l'XP en résolvant, monte de niveau et collectionne des badges. Habille ta mascotte avec. Plus ta série grandit, plus la mascotte de l'icône de l'app s'enthousiasme.

UN INDICE QUAND TU BLOQUES
L'indice ne montre pas seulement la réponse, il explique pourquoi. Tu as des indices gratuits chaque jour. Les cartes « comment jouer » te permettent d'entrer vite dans n'importe quel jeu.

SÉRIES, CLASSEMENTS, AMIS
Garde ta série, vois ta place dans le classement du jour, invite tes amis. La connexion est facultative : commence tout de suite en invité et, quand tu veux sauvegarder ta progression, connecte-toi avec {signin}.

EN 7 LANGUES
Turc, anglais, espagnol, français, portugais, allemand et italien. Les jeux de mots se jouent avec les mots de chaque langue.

SIMPLE ET HONNÊTE
Pas de publicité. La plupart des jeux fonctionnent hors ligne (le puzzle du jour et les classements demandent une connexion). Aucun jeu n'est verrouillé.

BRAINSCROLL PRO (facultatif, paiement unique, pas d'abonnement)
• Indices illimités
• Plus de protection de série
• Un badge Pro sur ton profil
Tu peux aussi acheter des packs d'indices (achat unique).

Questions et idées : {support}''',
)

L['de'] = dict(
    name='Deutsch (Deutschland)', asc='German', play='de-DE', ios='Apple oder Google', android='Google', links=EN_LINKS, links_label=('Nutzungsbedingungen (auf Englisch)', 'Datenschutz (auf Englisch)'),
    ad='Puzzle Spiele: Brain Scroll', altbaslik='Wörter, Logik, Gedächtnis',
    anahtar='sudoku,rätsel,nonogramm,gehirntraining,mathe,offline,ohne,internet,täglich,serie,quiz,entspannung',
    tanitim='Wischen, lösen, weiter. 47 Denkspiele, jeden Tag ein neues Rätsel, ein Feed, der sich dir anpasst, Tipps, die das Warum erklären, und Freunde zum Messen. Keine Werbung.',
    kisa='Kurze Denkspiele im Endlos-Feed, der sich dir anpasst. Wischen, lösen, weiter.',
    yenilikler='BrainScroll 1.3 ist da!\n\n• 10 neue Spiele: Buchstabentausch, Wortleiter, Winkelgefühl, Wie viele?, Füllstand, Wortjagd, Welcher Ausgang?, Finde das Land, Welches Land und Finde die Hauptstadt. Insgesamt 47 Spiele.\n• Ein Feed, der sich dir anpasst: Er lernt aus den Spielen, die du spielst. Beim Öffnen begrüßt dich ein Streifen mit dem Tagesrätsel.\n• Level, XP und Abzeichen: Steige beim Lösen auf und zieh deinem Maskottchen deine Abzeichen an.\n• Tägliche Erinnerung (optional): Wähle die Uhrzeit in den Einstellungen.\n• Überarbeitete Profilseite.\n• Kleine Verbesserungen und Fehlerbehebungen.',
    aciklama='''BrainScroll ist ein endloser Feed aus kurzen, klugen Rätseln. Einfach wischen, und das nächste Spiel erscheint: Es startet in Sekunden und ist in wenigen Minuten gelöst.

47 SPIELE, EIN FEED
Von Klassikern wie Sudoku und Nonogramm bis zu Wort-, Gedächtnis-, Logik- und Zahlenspielen, sogar Länder und Hauptstädte auf der Karte finden. Stelle den Schwierigkeitsgrad jedes Spiels auf Leicht, Mittel oder Schwer.

EIN FEED, DER SICH DIR ANPASST
Stell dir deinen eigenen Feed zusammen: Wähle, welche Spiele erscheinen. Mit der Zeit lernt der Feed aus den Spielen, die du spielst und überspringst. Wenn du magst, mischt er ab und zu auch ein Spiel dazu, das du nicht gewählt hast, und du kannst das ausschalten.

JEDEN TAG EIN NEUES RÄTSEL
Das Tagesrätsel ist für alle gleich. Löse es, vergleiche deine Zeit mit Freunden und anderen Spielern und baue deine Tagesserie aus. Schalte die tägliche Erinnerung ein, und wir sagen dir Bescheid, wenn deine Serie in Gefahr ist.

LEVEL, XP UND ABZEICHEN
Sammle XP beim Lösen, steige im Level auf und sammle Abzeichen. Zieh sie deinem Maskottchen an. Je länger deine Serie wird, desto aufgeregter wird das Maskottchen auf dem App-Symbol.

EIN TIPP, WENN DU FESTSITZT
Ein Tipp zeigt nicht nur die Lösung, sondern erklärt auch, warum. Jeden Tag gibt es kostenlose Tipps. Mit den kurzen Spielanleitungen kommst du in jedes Spiel schnell hinein.

SERIEN, RANGLISTEN, FREUNDE
Halte deine Serie, sieh deinen Platz in der Tagesrangliste, lade Freunde ein. Die Anmeldung ist optional: Starte sofort als Gast und melde dich mit {signin} an, wann immer du deinen Fortschritt sichern willst.

IN 7 SPRACHEN
Türkisch, Englisch, Spanisch, Französisch, Portugiesisch, Deutsch und Italienisch. Wortspiele werden mit den Wörtern der jeweiligen Sprache gespielt.

EINFACH UND EHRLICH
Keine Werbung. Die meisten Spiele funktionieren offline (für das Tagesrätsel und die Ranglisten brauchst du eine Verbindung). Kein Spiel ist gesperrt.

BRAINSCROLL PRO (optional, Einmalzahlung, kein Abo)
• Unbegrenzte Tipps
• Mehr Serienschutz
• Ein Pro-Abzeichen in deinem Profil
Du kannst auch Tipp-Pakete kaufen (einmalig).

Fragen und Ideen: {support}''',
)

L['pt'] = dict(
    name='Português (Brasil)', asc='Portuguese (Brazil)', play='pt-BR', ios='Apple ou Google', android='Google', links=EN_LINKS, links_label=('Termos de uso (em inglês)', 'Política de privacidade (em inglês)'),
    ad='Jogos de Lógica: Brain Scroll', altbaslik='Palavras, Números, Memória',
    anahtar='sudoku,quebra-cabeca,puzzle,offline,internet,sem,raciocinio,diario,sequencia,relaxante,cerebro,quiz',
    tanitim='Deslize, resolva, passe para o próximo. 47 jogos de raciocínio, um desafio por dia, um feed que se adapta a você, dicas que explicam o porquê e amigos para competir.',
    kisa='Jogos de raciocínio em um feed infinito que se adapta a você. Deslize, resolva.',
    yenilikler='O BrainScroll 1.3 chegou!\n\n• 10 jogos novos: Troca de letras, Escada de Palavras, Senso de ângulo, Quantos?, Preenchimento, Caça às palavras, Qual saída?, Ache o País, Qual País e Ache a Capital. 47 jogos no total.\n• Um feed que se adapta a você: ele aprende com os jogos que você joga. Ao abrir o app, uma faixa com o desafio do dia recebe você.\n• Níveis, XP e selos: suba de nível ao resolver e vista seu mascote com seus selos.\n• Lembrete diário (opcional): escolha o horário em Ajustes.\n• Página de perfil renovada.\n• Pequenas melhorias e correções de erros.',
    aciklama='''BrainScroll é um feed infinito de quebra-cabeças curtos e inteligentes. Deslize e o próximo jogo aparece: começa em segundos e termina em poucos minutos.

47 JOGOS, UM SÓ FEED
De clássicos como sudoku e nonograma a jogos de palavras, memória, lógica e números, e até achar países e capitais no mapa. Ajuste a dificuldade de cada jogo em Fácil, Médio ou Difícil.

UM FEED QUE SE ADAPTA A VOCÊ
Monte seu próprio feed: escolha quais jogos aparecem. Com o tempo, o feed aprende com os jogos que você joga e os que você pula. Se quiser, ele também mistura de vez em quando um jogo que você não escolheu, e você pode desativar isso.

UM DESAFIO NOVO TODO DIA
O quebra-cabeça do dia é igual para todo mundo. Resolva, compare seu tempo com amigos e outros jogadores e aumente sua sequência diária. Ative o lembrete diário e avisamos quando sua sequência estiver em risco.

NÍVEIS, XP E SELOS
Ganhe XP ao resolver, suba de nível e colecione selos. Vista seu mascote com eles. Quanto mais sua sequência cresce, mais o mascote do ícone do app fica animado.

UMA DICA QUANDO VOCÊ TRAVAR
A dica não mostra só a resposta, ela explica o porquê. Você ganha dicas grátis todo dia. Os cartões de como jogar levam você rápido para qualquer jogo.

SEQUÊNCIAS, RANKINGS, AMIGOS
Mantenha sua sequência, veja sua posição no ranking diário e convide amigos. Entrar é opcional: comece agora como convidado e, quando quiser guardar seu progresso, entre com {signin}.

EM 7 IDIOMAS
Turco, inglês, espanhol, francês, português, alemão e italiano. Os jogos de palavras usam as palavras de cada idioma.

SIMPLES E HONESTO
Sem anúncios. A maioria dos jogos funciona offline (o desafio diário e os rankings precisam de conexão). Nenhum jogo é bloqueado.

BRAINSCROLL PRO (opcional, pagamento único, não é assinatura)
• Dicas ilimitadas
• Mais proteção de sequência
• Um selo Pro no seu perfil
Você também pode comprar pacotes de dicas (compra única).

Dúvidas e ideias: {support}''',
)

L['it'] = dict(
    name='Italiano', asc='Italian', play='it-IT', ios='Apple o Google', android='Google', links=EN_LINKS, links_label=("Condizioni d'uso (in inglese)", 'Informativa sulla privacy (in inglese)'),
    ad='Giochi di Puzzle: Brain Scroll', altbaslik='Parole, Logica, Memoria',
    anahtar='sudoku,rompicapo,enigmi,nonogramma,offline,internet,senza,giornaliero,serie,rilassante,cervello,quiz',
    tanitim='Scorri, risolvi, passa al prossimo. 47 giochi di logica, un nuovo puzzle ogni giorno, un flusso che si adatta a te, indizi che spiegano il perché e amici da sfidare.',
    kisa='Giochi di logica in un flusso infinito che si adatta a te. Scorri, risolvi.',
    yenilikler="BrainScroll 1.3 è arrivato!\n\n• 10 nuovi giochi: Scambio di lettere, Scala di Parole, Senso dell’angolo, Quanti?, Riempimento, Caccia alle parole, Da dove esce?, Trova il Paese, Quale Paese e Trova la Capitale. 47 giochi in totale.\n• Un flusso che si adatta a te: impara dai giochi a cui giochi. All'apertura trovi una striscia con il puzzle del giorno.\n• Livelli, XP e badge: sali di livello risolvendo e fai indossare i badge alla tua mascotte.\n• Promemoria giornaliero (facoltativo): scegli l'orario nelle Impostazioni.\n• Pagina del profilo rinnovata.\n• Piccoli miglioramenti e correzioni di bug.",
    aciklama='''BrainScroll è un flusso infinito di rompicapo brevi e intelligenti. Scorri e arriva il gioco successivo: parte in pochi secondi e finisce in pochi minuti.

47 GIOCHI, UN UNICO FLUSSO
Dai classici come sudoku e nonogramma ai giochi di parole, memoria, logica e numeri, fino a trovare paesi e capitali sulla mappa. Imposta la difficoltà di ogni gioco su Facile, Media o Difficile.

UN FLUSSO CHE SI ADATTA A TE
Crea il tuo flusso: scegli quali giochi compaiono. Col tempo il flusso impara dai giochi a cui giochi e da quelli che salti. Se vuoi, ogni tanto mescola anche un gioco che non hai scelto, e puoi disattivarlo.

UN NUOVO PUZZLE OGNI GIORNO
Il puzzle del giorno è lo stesso per tutti. Risolvilo, confronta il tuo tempo con gli amici e con gli altri giocatori e allunga la tua serie giornaliera. Attiva il promemoria giornaliero e ti avvisiamo quando la tua serie è in pericolo.

LIVELLI, XP E BADGE
Guadagna XP risolvendo, sali di livello e colleziona badge. Fai indossare i badge alla tua mascotte. Più cresce la tua serie, più si emoziona la mascotte sull'icona dell'app.

UN INDIZIO QUANDO TI BLOCCHI
L'indizio non mostra solo la risposta, spiega anche il perché. Ogni giorno hai indizi gratuiti. Con le schede «come si gioca» entri subito in qualsiasi gioco.

SERIE, CLASSIFICHE, AMICI
Mantieni la tua serie, guarda la tua posizione nella classifica del giorno, invita gli amici. L'accesso è facoltativo: inizia subito come ospite e, quando vuoi salvare i progressi, accedi con {signin}.

IN 7 LINGUE
Turco, inglese, spagnolo, francese, portoghese, tedesco e italiano. I giochi di parole si giocano con le parole di ciascuna lingua.

SEMPLICE E ONESTO
Niente pubblicità. La maggior parte dei giochi funziona offline (il puzzle del giorno e le classifiche richiedono una connessione). Nessun gioco è bloccato.

BRAINSCROLL PRO (facoltativo, pagamento una tantum, non è un abbonamento)
• Indizi illimitati
• Più protezione della serie
• Un badge Pro sul tuo profilo
Puoi anche acquistare pacchetti di indizi (una tantum).

Domande e idee: {support}''',
)

L['ja'] = dict(
    name='日本語', asc='Japanese', play='ja-JP', ios='AppleまたはGoogle', android='Google', links=EN_LINKS, links_label=('利用規約(英語)', 'プライバシーポリシー(英語)'),
    ad='脳トレ パズルゲーム: Brain Scroll', altbaslik='ナンプレ・謎解き・暇つぶし・オフライン',
    anahtar='数独,ブロック,ミニゲーム,計算,論理,記憶,言葉,毎日,連続,リラックス,ひらめき,頭の体操',
    tanitim='スワイプして、解いて、次へ。ナンプレから記憶ゲームまで短い37のパズル、毎日の新しいパズル、理由まで教えてくれるヒント、友だちとの対戦。広告なし。',
    kisa='37の短いパズルと毎日の新パズル。スワイプして、解いて、競おう。',
    yenilikler='初回リリース。パズルをお楽しみください!',
    aciklama='''BrainScrollは、短くて頭を使うパズルが次々に出てくる無限のフィードです。スワイプすると次のゲームが現れ、数秒で始まり、数分で終わります。

37のゲーム、ひとつのフィード
ナンプレやノノグラムなどの定番から、言葉・記憶・論理・数字のゲームまで。出てくるゲームを自分で選び、ゲームごとに難易度をかんたん・ふつう・むずかしいから設定できます。

毎日、新しいパズル
今日のパズルは全員同じ。解いて、友だちや他のプレイヤーとタイムを比べ、連続記録をのばそう。

行き詰まったときのヒント
ヒントは答えを見せるだけでなく、なぜそうなるのかも教えてくれます。毎日の無料ヒント付き。遊び方カードで、どのゲームもすぐに始められます。

連続記録、ランキング、友だち
連続記録を守り、毎日のランキングで順位を確認し、友だちを招待しよう。ログインは任意です。まずはゲストで始めて、進行状況を保存したいときに{signin}でログインできます。

シンプルで正直
広告なし。ほとんどのゲームはオフラインで遊べます(今日のパズルとランキングには接続が必要です)。ロックされたゲームはありません。

BRAINSCROLL PRO(任意、買い切り、サブスクリプションではありません)
• ヒントが無制限
• 連続記録の保護が増える
• プロフィールにProバッジ
ヒントパックも購入できます(買い切り)。

ご質問・ご意見: {support}''',
)

L['ko'] = dict(
    name='한국어', asc='Korean', play='ko-KR', ios='Apple 또는 Google', android='Google', links=EN_LINKS, links_label=('이용약관(영어)', '개인정보 처리방침(영어)'),
    ad='스도쿠 퍼즐 게임: Brain Scroll', altbaslik='두뇌게임, 단어, 논리, 기억력',
    anahtar='퍼즐게임,두뇌,오프라인,숫자,수학,매일,연속,힐링,미니게임,블록,노노그램,집중력',
    tanitim='스와이프하고, 풀고, 다음으로. 스도쿠부터 기억력 게임까지 짧은 37개 퍼즐, 매일 새로운 퍼즐, 이유까지 알려 주는 힌트, 친구와의 경쟁. 광고 없음.',
    kisa='짧은 퍼즐 37개와 매일 새로운 퍼즐. 스와이프하고, 풀고, 겨뤄 보세요.',
    yenilikler='첫 버전입니다. 퍼즐을 즐겨 보세요!',
    aciklama='''BrainScroll은 짧고 똑똑한 퍼즐이 끝없이 이어지는 피드입니다. 스와이프하면 다음 게임이 나타나고, 몇 초 만에 시작해서 몇 분이면 끝납니다.

37개 게임, 하나의 피드
스도쿠와 노노그램 같은 클래식부터 단어, 기억력, 논리, 숫자 게임까지. 나만의 피드를 만들어 보세요. 나올 게임을 고르고, 게임마다 난이도를 쉬움, 보통, 어려움으로 정할 수 있습니다.

매일 새로운 퍼즐
오늘의 퍼즐은 모두에게 같습니다. 풀고, 친구와 다른 플레이어와 기록을 비교하고, 연속 기록을 늘려 보세요.

막혔을 때의 힌트
힌트는 정답만 보여 주지 않고 왜 그런지도 설명해 줍니다. 매일 무료 힌트가 있습니다. 게임 방법 카드로 어떤 게임이든 바로 시작할 수 있습니다.

연속 기록, 랭킹, 친구
연속 기록을 지키고, 오늘의 랭킹에서 내 순위를 확인하고, 친구를 초대하세요. 로그인은 선택입니다. 먼저 게스트로 시작하고, 진행 상황을 저장하고 싶을 때 {signin}으로 로그인하면 됩니다.

단순하고 정직하게
광고가 없습니다. 대부분의 게임은 오프라인으로 즐길 수 있습니다(오늘의 퍼즐과 랭킹은 인터넷 연결이 필요합니다). 잠긴 게임은 없습니다.

BRAINSCROLL PRO (선택, 1회 결제, 구독 아님)
• 무제한 힌트
• 더 많은 연속 기록 보호
• 프로필의 Pro 배지
힌트 팩도 구매할 수 있습니다(1회 결제).

문의와 의견: {support}''',
)
L['es_mx']['aciklama'] = L['es']['aciklama']

ORDER = ['tr', 'en', 'es', 'es_mx', 'fr', 'de', 'pt', 'it', 'ja', 'ko']
LIMITS = {'ad': 30, 'altbaslik': 30, 'anahtar': 100, 'tanitim': 170, 'kisa': 80, 'yenilikler': 4000, 'aciklama_ios': 4000, 'aciklama_android': 4000}
LABEL = {
    'ad': 'Uygulama adı (App Store, 30)', 'altbaslik': 'Alt başlık (App Store, 30)', 'anahtar': 'Anahtar kelimeler (App Store, 100)',
    'tanitim': 'Tanıtım metni (App Store, 170)', 'kisa': 'Kısa açıklama (Google Play, 80)', 'yenilikler': 'Yenilikler / Sürüm notu',
    'aciklama_ios': 'Açıklama (App Store, 4000)', 'aciklama_android': 'Tam açıklama (Google Play, 4000)',
}
FIELDS = ['ad', 'altbaslik', 'anahtar', 'tanitim', 'kisa', 'yenilikler', 'aciklama_ios', 'aciklama_android']

HEADER = '''# Mağaza metinleri (App Store ve Google Play)

Hazırlandı: 26 Kasım 2026. Karakter sayıları sınırlarla birlikte yazılı. Yalnızca bugün uygulamada olan şeyler vaat edilir (Pro: sınırsız ipucu, daha çok seri koruma, rozet; bkz. docs/pro-plan.md). Bu dosya `docs/store-assets/tools/build_listing.py` ile üretilir: metni orada değiştir, betiği çalıştır.

## Diller ve dikkat edilecekler

Uygulama 1.2'den beri 7 dilde: TR, EN, ES, FR, PT-BR, DE, IT (kelime bulmacası ve Konu Grupları her dil için ayrı). Bu yüzden mağaza metinleri yerel dilde yazılır ve uygulamayı açan kişi aynı dilde arayüz görür. JA ve KO uygulamada yok: bu iki dilin metinleri yalnızca taslak, **mağazaya girilmedi ve 1.3 için güncellenmedi** ("37" sayısı eski).

- Kullanım koşulları ve gizlilik sayfaları yalnızca TR/EN: diğer dillerde İngilizce sayfalara bağlanır ve metinde "(… dilinde)" yazar.
- 1.3 metinleri (47 oyun, sana göre akış, seviye/XP/rozet, hatırlatıcı) 2026-12-15'te yazıldı; onaylı taslak `docs/store-listing-1.3-taslak.md`.

Öncelik sırası (satın alma gücü ve bulmaca oyunu pazarı): 1) İspanyolca (İspanya ve Meksika ayrı: ASO uygulayıcıları Meksika İspanyolcasının ABD mağazasında da dizinlendiğini söylüyor, Apple bunu belgelemiyor, bu yüzden bonus sayma), 2) Almanca, 3) Fransızca, 4) Brezilya Portekizcesi, 5) İtalyanca, 6) Japonca, 7) Korece. **Japonca ve Korece metinler yerel bir okuyucuyla gözden geçirilmeli** (anahtar kelimeler Apple'ın tablosundan ama tonu ben doğrulayamıyorum). Hollandaca ileride eklenebilir.

Anahtar kelimeler Apple'ın ülke tablosuyla seçildi (8-15 Kasım 2026 haftaları; tabloda olmayan kelime eşiğin altında demektir). Başlık ve alt başlıktaki kelimeler anahtar alanında tekrarlanmaz (Apple kelimeleri alanlar arasında birleştirir). Alt başlıkta "ve" gibi bağlaç kullanılmaz (karakter israfı).

### App Store Connect ve Google Play dil adları
'''


def render():
    out = [HEADER]
    out.append('| Bölüm | App Store Connect dili | Google Play dili |')
    out.append('|---|---|---|')
    for key in ORDER:
        d = L[key]
        out.append(f"| {d['name']} | {d['asc']} | {d['play']} |")
    out.append('')
    bad = []
    for key in ORDER:
        d = L[key]
        out += ['## ' + d['name'], '']
        values = {}
        terms, privacy = d['links']
        tl, pl = d['links_label']
        tail = f"\n\n{tl}: {terms}\n{pl}: {privacy}"
        for f in ('ad', 'altbaslik', 'anahtar', 'tanitim', 'kisa', 'yenilikler'):
            values[f] = d[f]
        body = d['aciklama'].replace('{support}', SUPPORT)
        values['aciklama_ios'] = body.replace('{signin}', d['ios']) + tail
        values['aciklama_android'] = body.replace('{signin}', d['android']) + tail
        for f in FIELDS:
            v = values[f]
            n = len(v)
            flag = '' if n <= LIMITS[f] else '  **SINIR AŞILDI**'
            if n > LIMITS[f]:
                bad.append((key, f, n))
            out += [f'### {LABEL[f]}: {n}/{LIMITS[f]}{flag}', '', '```', v, '```', '']
    open(OUT, 'w', encoding='utf-8').write('\n'.join(out))
    return bad


if __name__ == '__main__':
    over = render()
    for key in ORDER:
        d = L[key]
        print(key, {f: len(d[f]) for f in ('ad', 'altbaslik', 'anahtar', 'tanitim', 'kisa')})
    print('over:', over)
