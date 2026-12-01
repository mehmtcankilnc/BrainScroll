package com.mehmtcan.brainscroll.game.topicgroups

import com.mehmtcan.brainscroll.game.wordle.Language

/**
 * One topic of the word groups game: a name and the words that belong to it.
 *
 * [tier] says how obvious the topic is (0 plain, 1 a little less, 2 for the hard level). [family] names the kind of topic: two
 * topics of one family (fruits and vegetables) are easy to mix up, which is what the hard level wants.
 */
class TopicGroup(val title: String, val words: List<String>, val tier: Int, val family: String)

/**
 * Every topic of the game, per language. A puzzle is saved as the positions of its four topics in these lists, so the lists only
 * ever grow at the end: a topic or a word that is changed or moved would change a game that was saved. A word is in one topic of
 * a language only (a test checks it), and a topic holds only words that fit nothing else here, so a puzzle never has a word that
 * could go in two of its groups.
 *
 * The words are written as they are shown: in capitals, with the capitals of the language (Turkish has İ and I).
 */
object TopicGroupsData {
    fun topics(language: Language): List<TopicGroup> = when (language) {
        Language.EN -> english
        Language.TR -> turkish
        Language.ES -> spanish
        Language.FR -> french
        Language.PT -> portuguese
        Language.DE -> german
        Language.IT -> italian
    }

    private fun t(title: String, tier: Int, family: String, words: String) = TopicGroup(title, words.split(' '), tier, family)

    private val english = listOf(
        // Tier 0
        t("Fruits", 0, "food", "APPLE BANANA GRAPE LEMON PEACH MANGO CHERRY"),
        t("Farm animals", 0, "animals", "COW SHEEP GOAT HORSE PIG DONKEY"),
        t("Colors", 0, "colors", "RED BLUE GREEN PINK BROWN PURPLE GRAY"),
        t("Body parts", 0, "body", "ARM LEG KNEE ELBOW ANKLE WRIST SHOULDER"),
        t("Planets", 0, "space", "MARS VENUS SATURN JUPITER MERCURY NEPTUNE"),
        t("Musical instruments", 0, "music", "PIANO GUITAR VIOLIN FLUTE DRUM TRUMPET HARP"),
        t("Weather", 0, "nature", "RAIN SNOW FOG HAIL WIND THUNDER"),
        t("On the dinner table", 0, "home", "SPOON FORK PLATE KNIFE BOWL NAPKIN"),
        t("Clothes", 0, "clothes", "SHIRT SOCKS JACKET SCARF GLOVES DRESS SKIRT"),
        t("Vegetables", 0, "food", "CARROT ONION POTATO SPINACH CUCUMBER LETTUCE CELERY"),
        t("Wild animals", 0, "animals", "LION TIGER ZEBRA GIRAFFE WOLF ELEPHANT KANGAROO"),
        t("Sports", 0, "sports", "TENNIS GOLF RUGBY BOXING HOCKEY CRICKET SWIMMING"),
        t("Countries", 0, "geography", "FRANCE BRAZIL JAPAN EGYPT CANADA INDIA MEXICO"),
        // Tier 1
        t("Chess pieces", 1, "games", "ROOK BISHOP KNIGHT PAWN"),
        t("Playing cards", 1, "games", "ACE JACK QUEEN KING JOKER"),
        t("Gemstones", 1, "materials", "DIAMOND EMERALD SAPPHIRE OPAL TOPAZ PEARL"),
        t("Programming languages", 1, "tech", "PYTHON JAVA KOTLIN RUST SCALA HASKELL"),
        t("Birds", 1, "animals", "EAGLE OWL PARROT PENGUIN SPARROW FALCON FLAMINGO"),
        t("Capital cities", 1, "geography", "PARIS LONDON ROME MADRID BERLIN TOKYO CAIRO"),
        t("Seas and oceans", 1, "geography", "PACIFIC ATLANTIC ARCTIC BALTIC CARIBBEAN ADRIATIC"),
        t("Stationery", 1, "school", "PENCIL ERASER STAPLER MARKER SHARPENER NOTEBOOK"),
        t("Tools", 1, "tools", "HAMMER WRENCH PLIERS DRILL SAW CHISEL SHOVEL"),
        t("Dances", 1, "music", "WALTZ TANGO BALLET SAMBA POLKA RUMBA"),
        t("Breakfast", 1, "food", "TOAST OMELETTE PANCAKE CEREAL BAGEL WAFFLE"),
        t("Trees", 1, "nature", "OAK PINE MAPLE BIRCH WILLOW CEDAR ELM"),
        t("Sea creatures", 1, "animals", "SHARK WHALE DOLPHIN OCTOPUS JELLYFISH SEAHORSE LOBSTER"),
        t("Insects", 1, "animals", "ANT BEE BUTTERFLY BEETLE MOSQUITO DRAGONFLY LADYBUG"),
        t("Shapes", 1, "school", "CIRCLE SQUARE TRIANGLE OVAL RHOMBUS PENTAGON HEXAGON"),
        t("Drinks", 1, "drinks", "TEA COFFEE MILK JUICE SODA LEMONADE COCOA"),
        // Tier 2
        t("Car parts", 2, "transport", "ENGINE BRAKE CLUTCH BUMPER RADIATOR EXHAUST"),
        t("Greek gods", 2, "myth", "ZEUS HERA APOLLO ATHENA ARES HERMES POSEIDON"),
        t("Painters", 2, "art", "MONET PICASSO DALI REMBRANDT MATISSE WARHOL"),
        t("Composers", 2, "music", "MOZART BEETHOVEN BACH CHOPIN VIVALDI HANDEL"),
        t("Scientists", 2, "science", "NEWTON EINSTEIN DARWIN CURIE TESLA GALILEO"),
        t("Units of measure", 2, "science", "METER LITER GRAM INCH MILE OUNCE"),
        t("Punctuation", 2, "language", "COMMA PERIOD HYPHEN BRACKET SEMICOLON"),
        t("Cheeses", 2, "food", "CHEDDAR BRIE GOUDA RICOTTA PARMESAN FETA"),
        t("Pasta", 2, "food", "SPAGHETTI PENNE LASAGNA RAVIOLI MACARONI FUSILLI"),
        t("Spices", 2, "food", "CUMIN PAPRIKA CINNAMON NUTMEG TURMERIC SAFFRON CLOVE"),
    )

    private val turkish = listOf(
        // Tier 0
        t("Meyveler", 0, "food", "ELMA MUZ ÜZÜM KİRAZ ŞEFTALİ KARPUZ ÇİLEK"),
        t("Çiftlik hayvanları", 0, "animals", "İNEK KOYUN KEÇİ EŞEK MANDA BOĞA"),
        t("Renkler", 0, "colors", "KIRMIZI MAVİ YEŞİL PEMBE TURUNCU MOR GRİ"),
        t("Vücut parçaları", 0, "body", "KOL BACAK DİZ DİRSEK BİLEK OMUZ PARMAK"),
        t("Gezegenler", 0, "space", "MARS VENÜS SATÜRN JÜPİTER MERKÜR NEPTÜN URANÜS"),
        t("Müzik aletleri", 0, "music", "PİYANO GİTAR KEMAN FLÜT DAVUL SAZ NEY"),
        t("Hava olayları", 0, "nature", "YAĞMUR KAR SİS DOLU RÜZGAR FIRTINA ŞİMŞEK"),
        t("Mutfak eşyaları", 0, "home", "KAŞIK ÇATAL BIÇAK TABAK KASE TENCERE"),
        t("Giysiler", 0, "clothes", "GÖMLEK ÇORAP CEKET ATKI ELDİVEN ELBİSE ETEK"),
        t("Sebzeler", 0, "food", "HAVUÇ SOĞAN PATATES ISPANAK SALATALIK MARUL KEREVİZ"),
        t("Vahşi hayvanlar", 0, "animals", "ASLAN KAPLAN ZEBRA ZÜRAFA KURT AYI KANGURU"),
        t("Sporlar", 0, "sports", "TENİS GOLF RAGBİ BOKS HOKEY YÜZME GÜREŞ"),
        t("Ülkeler", 0, "geography", "FRANSA BREZİLYA JAPONYA MISIR KANADA HİNDİSTAN MEKSİKA"),
        // Tier 1
        t("Satranç taşları", 1, "games", "AT FİL KALE VEZİR ŞAH PİYON"),
        t("İskambil kartları", 1, "games", "AS PAPAZ KIZ VALE JOKER"),
        t("Değerli taşlar", 1, "materials", "ELMAS ZÜMRÜT YAKUT SAFİR İNCİ TOPAZ OPAL"),
        t("Programlama dilleri", 1, "tech", "PYTHON JAVA KOTLIN RUST SCALA HASKELL"),
        t("Kuşlar", 1, "animals", "KARTAL BAYKUŞ PAPAĞAN PENGUEN SERÇE ŞAHİN FLAMİNGO"),
        t("Başkentler", 1, "geography", "PARİS LONDRA ROMA MADRİD BERLİN TOKYO ATİNA"),
        t("Türkiye'nin şehirleri", 1, "geography", "İSTANBUL İZMİR BURSA ANTALYA ADANA KONYA TRABZON ANKARA"),
        t("Denizler", 1, "geography", "KARADENİZ AKDENİZ EGE MARMARA HAZAR BALTIK"),
        t("Kırtasiye", 1, "school", "KALEM SİLGİ CETVEL DEFTER KALEMTRAŞ ZIMBA MAKAS"),
        t("El aletleri", 1, "tools", "ÇEKİÇ ANAHTAR TORNAVİDA PENSE MATKAP TESTERE"),
        t("Danslar", 1, "music", "HALAY ZEYBEK HORON SAMBA TANGO VALS BALE"),
        t("Kahvaltılıklar", 1, "food", "ZEYTİN BAL REÇEL SİMİT OMLET MENEMEN PEYNİR TEREYAĞI"),
        t("Ağaçlar", 1, "nature", "MEŞE ÇAM ÇINAR KAVAK SÖĞÜT ARDIÇ KAYIN"),
        t("Deniz canlıları", 1, "animals", "BALİNA YUNUS AHTAPOT KARİDES MİDYE İSTAKOZ YENGEÇ"),
        t("Böcekler", 1, "animals", "KARINCA ARI KELEBEK SİNEK PİRE"),
        t("Şekiller", 1, "school", "DAİRE KARE ÜÇGEN OVAL ALTIGEN BEŞGEN"),
        t("İçecekler", 1, "drinks", "ÇAY KAHVE AYRAN ŞALGAM LİMONATA SALEP BOZA"),
        t("Yemekler", 1, "food", "KEBAP LAHMACUN MANTI PİDE DÖNER GÖZLEME"),
        // Tier 2
        t("Araba parçaları", 2, "transport", "MOTOR FREN DEBRİYAJ TAMPON RADYATÖR EGZOZ"),
        t("Yunan tanrıları", 2, "myth", "ZEUS HERA APOLLON ATHENA ARES HERMES POSEIDON"),
        t("Ressamlar", 2, "art", "MONET PICASSO DALİ REMBRANDT MATISSE WARHOL"),
        t("Besteciler", 2, "music", "MOZART BEETHOVEN BACH CHOPIN VİVALDİ HANDEL"),
        t("Bilim insanları", 2, "science", "NEWTON EINSTEIN DARWIN CURIE TESLA GALİLEO"),
        t("Ölçü birimleri", 2, "science", "METRE LİTRE GRAM SANTİM KİLO DÖNÜM"),
        t("Noktalama işaretleri", 2, "language", "NOKTA VİRGÜL TİRE ÜNLEM PARANTEZ TIRNAK"),
        t("Tatlılar", 2, "food", "BAKLAVA KÜNEFE SÜTLAÇ KADAYIF LOKUM REVANİ"),
        t("Baharatlar", 2, "food", "KİMYON KEKİK TARÇIN SUMAK KARANFİL ZENCEFİL"),
    )

    // Written for Spanish speakers, not translated: the cities, the dances and the dishes are Spanish ones. "Caballo" is a chess
    // piece only, and the deck is the Spanish one.
    private val spanish = listOf(
        // Tier 0
        t("Frutas", 0, "food", "MANZANA PLÁTANO UVA LIMÓN MELOCOTÓN SANDÍA FRESA"),
        t("Animales de granja", 0, "animals", "VACA OVEJA CABRA CERDO BURRO GALLINA PATO"),
        t("Colores", 0, "colors", "ROJO AZUL VERDE ROSA MARRÓN MORADO GRIS"),
        t("Partes del cuerpo", 0, "body", "BRAZO PIERNA RODILLA CODO TOBILLO MUÑECA HOMBRO"),
        t("Planetas", 0, "space", "MARTE VENUS SATURNO JÚPITER MERCURIO NEPTUNO URANO"),
        t("Instrumentos musicales", 0, "music", "PIANO GUITARRA VIOLÍN FLAUTA TAMBOR TROMPETA ARPA"),
        t("El tiempo", 0, "nature", "LLUVIA NIEVE NIEBLA GRANIZO VIENTO TRUENO TORMENTA"),
        t("En la mesa", 0, "home", "CUCHARA TENEDOR PLATO CUCHILLO VASO SERVILLETA"),
        t("Ropa", 0, "clothes", "CAMISA CALCETÍN CHAQUETA BUFANDA GUANTE VESTIDO FALDA"),
        t("Verduras", 0, "food", "ZANAHORIA CEBOLLA PATATA ESPINACA PEPINO LECHUGA APIO"),
        t("Animales salvajes", 0, "animals", "LEÓN TIGRE CEBRA JIRAFA LOBO ELEFANTE CANGURO"),
        t("Deportes", 0, "sports", "TENIS GOLF RUGBI BOXEO HOCKEY CRICKET NATACIÓN"),
        t("Países", 0, "geography", "FRANCIA BRASIL JAPÓN EGIPTO CANADÁ INDIA MÉXICO"),
        // Tier 1
        t("Piezas de ajedrez", 1, "games", "TORRE ALFIL CABALLO PEÓN DAMA REY"),
        t("Baraja española", 1, "games", "AS SOTA OROS COPAS ESPADAS BASTOS"),
        t("Piedras preciosas", 1, "materials", "DIAMANTE ESMERALDA ZAFIRO RUBÍ ÓPALO PERLA TOPACIO"),
        t("Lenguajes de programación", 1, "tech", "PYTHON JAVA KOTLIN RUST SCALA HASKELL"),
        t("Aves", 1, "animals", "ÁGUILA BÚHO LORO PINGÜINO GORRIÓN HALCÓN FLAMENCO"),
        t("Capitales", 1, "geography", "PARÍS LONDRES ROMA MADRID BERLÍN TOKIO LISBOA"),
        t("Ciudades de España", 1, "geography", "SEVILLA VALENCIA BILBAO MÁLAGA GRANADA TOLEDO ZARAGOZA"),
        t("Mares y océanos", 1, "geography", "PACÍFICO ATLÁNTICO ÁRTICO ÍNDICO CARIBE CANTÁBRICO"),
        t("Material escolar", 1, "school", "LÁPIZ GOMA REGLA CUADERNO TIJERAS ROTULADOR TIZA"),
        t("Herramientas", 1, "tools", "MARTILLO LLAVE ALICATES TALADRO SIERRA CINCEL PALA"),
        t("Bailes", 1, "music", "VALS TANGO BALLET SAMBA RUMBA SEVILLANAS JOTA"),
        t("Desayuno", 1, "food", "TOSTADA CEREALES CHURROS BOLLO CROISSANT MAGDALENA"),
        t("Árboles", 1, "nature", "ROBLE PINO ARCE ABEDUL SAUCE CEDRO OLMO"),
        t("Animales marinos", 1, "animals", "TIBURÓN BALLENA DELFÍN PULPO MEDUSA LANGOSTA CALAMAR"),
        t("Insectos", 1, "animals", "HORMIGA ABEJA MARIPOSA CIGARRA MOSQUITO LIBÉLULA"),
        t("Formas", 1, "school", "CÍRCULO CUADRADO TRIÁNGULO ÓVALO ROMBO PENTÁGONO HEXÁGONO"),
        t("Bebidas", 1, "drinks", "TÉ CAFÉ LECHE ZUMO REFRESCO LIMONADA CACAO"),
        t("Platos españoles", 1, "food", "PAELLA GAZPACHO CROQUETAS EMPANADA COCIDO POTAJE"),
        // Tier 2
        t("Partes del coche", 2, "transport", "MOTOR FRENO EMBRAGUE RADIADOR ESCAPE VOLANTE"),
        t("Dioses griegos", 2, "myth", "ZEUS HERA APOLO ATENEA ARES HERMES POSEIDÓN"),
        t("Pintores", 2, "art", "MONET PICASSO DALÍ GOYA VELÁZQUEZ REMBRANDT MIRÓ"),
        t("Compositores", 2, "music", "MOZART BEETHOVEN BACH CHOPIN VIVALDI FALLA"),
        t("Científicos", 2, "science", "NEWTON EINSTEIN DARWIN CURIE TESLA GALILEO"),
        t("Unidades de medida", 2, "science", "METRO LITRO GRAMO PULGADA MILLA ONZA"),
        t("Signos de puntuación", 2, "language", "COMA PUNTO GUION CORCHETE COMILLAS PARÉNTESIS"),
        t("Quesos", 2, "food", "MANCHEGO BRIE GOUDA RICOTA PARMESANO FETA CABRALES"),
        t("Pasta", 2, "food", "ESPAGUETI MACARRÓN LASAÑA RAVIOLI FIDEO PENNE"),
        t("Especias", 2, "food", "COMINO PIMENTÓN CANELA CÚRCUMA AZAFRÁN CLAVO"),
    )

    // Written for French speakers, not translated: the cities, the dances and the dishes are French ones.
    private val french = listOf(
        // Tier 0
        t("Fruits", 0, "food", "POMME BANANE RAISIN CITRON PÊCHE FRAISE POIRE"),
        t("Animaux de la ferme", 0, "animals", "VACHE MOUTON CHÈVRE COCHON ÂNE POULE CANARD"),
        t("Couleurs", 0, "colors", "ROUGE BLEU VERT JAUNE ROSE MARRON VIOLET"),
        t("Parties du corps", 0, "body", "BRAS JAMBE GENOU COUDE CHEVILLE POIGNET ÉPAULE"),
        t("Planètes", 0, "space", "MARS VÉNUS SATURNE JUPITER MERCURE NEPTUNE URANUS"),
        t("Instruments de musique", 0, "music", "PIANO GUITARE VIOLON FLÛTE TAMBOUR TROMPETTE HARPE"),
        t("La météo", 0, "nature", "PLUIE NEIGE BROUILLARD GRÊLE VENT TONNERRE ORAGE"),
        t("Sur la table", 0, "home", "CUILLÈRE BOL ASSIETTE COUTEAU VERRE SERVIETTE NAPPE"),
        t("Vêtements", 0, "clothes", "CHEMISE BOTTE VESTE ÉCHARPE GANT ROBE JUPE"),
        t("Légumes", 0, "food", "CAROTTE OIGNON CONCOMBRE ÉPINARD LAITUE CÉLERI POIREAU"),
        t("Animaux sauvages", 0, "animals", "LION TIGRE ZÈBRE GIRAFE LOUP ÉLÉPHANT PANDA"),
        t("Sports", 0, "sports", "TENNIS GOLF RUGBY BOXE HOCKEY NATATION ESCRIME"),
        t("Pays", 0, "geography", "FRANCE BRÉSIL JAPON ÉGYPTE CANADA INDE MEXIQUE"),
        // Tier 1
        t("Pièces d’échecs", 1, "games", "TOUR FOU CAVALIER PION DAME ROI"),
        t("Jeux", 1, "games", "DOMINOS PUZZLE BELOTE TAROT POKER LOTO"),
        t("Pierres précieuses", 1, "materials", "DIAMANT ÉMERAUDE SAPHIR RUBIS OPALE PERLE TOPAZE"),
        t("Langages de programmation", 1, "tech", "PYTHON JAVA KOTLIN RUST SCALA HASKELL"),
        t("Oiseaux", 1, "animals", "AIGLE HIBOU PERROQUET PINGOUIN MOINEAU FAUCON FLAMANT"),
        t("Capitales", 1, "geography", "PARIS LONDRES ROME MADRID BERLIN TOKYO LISBONNE"),
        t("Villes de France", 1, "geography", "LYON MARSEILLE BORDEAUX LILLE NANTES TOULOUSE RENNES"),
        t("Mers et océans", 1, "geography", "PACIFIQUE ATLANTIQUE ARCTIQUE BALTIQUE CARAÏBES ADRIATIQUE"),
        t("Fournitures scolaires", 1, "school", "CRAYON GOMME RÈGLE CAHIER CISEAUX FEUTRE TROUSSE COMPAS"),
        t("Outils", 1, "tools", "MARTEAU PINCE PERCEUSE SCIE TOURNEVIS PELLE RÂTEAU"),
        t("Danses", 1, "music", "VALSE TANGO BALLET SAMBA POLKA RUMBA CANCAN"),
        t("Petit-déjeuner", 1, "food", "TARTINE CÉRÉALES CROISSANT BRIOCHE CONFITURE YAOURT GALETTE"),
        t("Arbres", 1, "nature", "CHÊNE PIN ÉRABLE BOULEAU SAULE CÈDRE ORME"),
        t("Animaux marins", 1, "animals", "REQUIN BALEINE DAUPHIN POULPE MÉDUSE HOMARD CALMAR"),
        t("Insectes", 1, "animals", "FOURMI ABEILLE PAPILLON GUÊPE MOUSTIQUE LIBELLULE COCCINELLE"),
        t("Formes", 1, "school", "CERCLE CARRÉ TRIANGLE OVALE LOSANGE PENTAGONE HEXAGONE"),
        t("Boissons", 1, "drinks", "THÉ CAFÉ LAIT JUS LIMONADE CACAO SIROP"),
        t("Plats français", 1, "food", "FONDUE QUICHE RACLETTE CASSOULET CRÊPE"),
        // Tier 2
        t("Pièces de voiture", 2, "transport", "MOTEUR FREIN EMBRAYAGE RADIATEUR VOLANT CAPOT"),
        t("Dieux grecs", 2, "myth", "ZEUS HÉRA APOLLON ATHÉNA ARÈS HERMÈS POSÉIDON"),
        t("Peintres", 2, "art", "MONET MANET RENOIR CÉZANNE DEGAS MATISSE PICASSO"),
        t("Compositeurs", 2, "music", "MOZART BEETHOVEN BACH CHOPIN VIVALDI DEBUSSY RAVEL"),
        t("Scientifiques", 2, "science", "NEWTON EINSTEIN DARWIN CURIE PASTEUR GALILÉE TESLA"),
        t("Unités de mesure", 2, "science", "MÈTRE LITRE GRAMME POUCE MILLE ONCE"),
        t("Signes de ponctuation", 2, "language", "VIRGULE POINT TIRET CROCHET GUILLEMETS PARENTHÈSE"),
        t("Fromages", 2, "food", "CAMEMBERT BRIE ROQUEFORT COMTÉ MUNSTER EMMENTAL GRUYÈRE"),
        t("Pâtes", 2, "food", "SPAGHETTI MACARONI LASAGNE RAVIOLI NOUILLE PENNE"),
        t("Épices", 2, "food", "CUMIN PAPRIKA CANNELLE CURCUMA SAFRAN CLOU"),
    )

    // Written for Brazilian speakers: the cities, the dishes and the dances are Brazilian ones.
    private val portuguese = listOf(
        // Tier 0
        t("Frutas", 0, "food", "BANANA MAÇÃ UVA LIMÃO MORANGO MELANCIA ABACAXI"),
        t("Animais da fazenda", 0, "animals", "VACA OVELHA CABRA PORCO BURRO GALINHA PATO"),
        t("Cores", 0, "colors", "VERMELHO AZUL VERDE ROSA MARROM ROXO CINZA"),
        t("Partes do corpo", 0, "body", "BRAÇO PERNA JOELHO COTOVELO TORNOZELO PUNHO OMBRO"),
        t("Planetas", 0, "space", "MARTE VÊNUS SATURNO JÚPITER MERCÚRIO NETUNO URANO"),
        t("Instrumentos musicais", 0, "music", "PIANO VIOLÃO VIOLINO FLAUTA TAMBOR TROMPETE HARPA"),
        t("O tempo", 0, "nature", "CHUVA NEVE NEBLINA GRANIZO VENTO TROVÃO RAIO"),
        t("Na mesa", 0, "home", "COLHER GARFO PRATO FACA COPO TOALHA"),
        t("Roupas", 0, "clothes", "CAMISA MEIA JAQUETA CACHECOL LUVA VESTIDO SAIA"),
        t("Legumes e verduras", 0, "food", "CENOURA CEBOLA BATATA ESPINAFRE PEPINO ALFACE AIPO"),
        t("Animais selvagens", 0, "animals", "LEÃO TIGRE ZEBRA GIRAFA LOBO ELEFANTE CANGURU"),
        t("Esportes", 0, "sports", "TÊNIS GOLFE RÚGBI BOXE HÓQUEI CRÍQUETE NATAÇÃO"),
        t("Países", 0, "geography", "FRANÇA BRASIL JAPÃO EGITO CANADÁ ÍNDIA MÉXICO"),
        // Tier 1
        t("Peças de xadrez", 1, "games", "TORRE BISPO CAVALO PEÃO RAINHA REI"),
        t("Jogos", 1, "games", "DOMINÓ DAMAS TRUCO BINGO XADREZ"),
        t("Pedras preciosas", 1, "materials", "DIAMANTE ESMERALDA SAFIRA RUBI OPALA PÉROLA TOPÁZIO"),
        t("Linguagens de programação", 1, "tech", "PYTHON JAVA KOTLIN RUST SCALA HASKELL"),
        t("Aves", 1, "animals", "ÁGUIA CORUJA PAPAGAIO PINGUIM ARARA TUCANO FLAMINGO"),
        t("Capitais", 1, "geography", "PARIS LONDRES ROMA MADRI BERLIM TÓQUIO LISBOA"),
        t("Cidades do Brasil", 1, "geography", "RECIFE SALVADOR CURITIBA MANAUS BELÉM FORTALEZA BRASÍLIA"),
        t("Mares e oceanos", 1, "geography", "PACÍFICO ATLÂNTICO ÁRTICO ÍNDICO CARIBE ADRIÁTICO"),
        t("Material escolar", 1, "school", "LÁPIS BORRACHA RÉGUA CADERNO TESOURA CANETA APONTADOR"),
        t("Ferramentas", 1, "tools", "MARTELO ALICATE FURADEIRA SERRA FORMÃO PÁ CHAVE"),
        t("Danças", 1, "music", "VALSA TANGO BALÉ SAMBA POLCA FORRÓ FREVO"),
        t("Café da manhã", 1, "food", "PÃO TORRADA CEREAL BOLO TAPIOCA IOGURTE MANTEIGA"),
        t("Árvores", 1, "nature", "CARVALHO PINHEIRO SALGUEIRO CEDRO IPÊ PALMEIRA MANGUEIRA"),
        t("Animais marinhos", 1, "animals", "TUBARÃO BALEIA GOLFINHO POLVO MEDUSA LAGOSTA LULA"),
        t("Insetos", 1, "animals", "FORMIGA ABELHA BORBOLETA BESOURO MOSQUITO LIBÉLULA GRILO"),
        t("Formas", 1, "school", "CÍRCULO QUADRADO TRIÂNGULO OVAL LOSANGO PENTÁGONO HEXÁGONO"),
        t("Bebidas", 1, "drinks", "CHÁ CAFÉ LEITE SUCO MATE LIMONADA CACAU GUARANÁ"),
        t("Pratos brasileiros", 1, "food", "FEIJOADA MOQUECA COXINHA PASTEL ACARAJÉ FAROFA"),
        // Tier 2
        t("Peças do carro", 2, "transport", "MOTOR FREIO EMBREAGEM RADIADOR VOLANTE CAPÔ"),
        t("Deuses gregos", 2, "myth", "ZEUS HERA APOLO ATENA ARES HERMES POSEIDON"),
        t("Pintores", 2, "art", "MONET PICASSO DALÍ REMBRANDT PORTINARI TARSILA"),
        t("Compositores", 2, "music", "MOZART BEETHOVEN BACH CHOPIN VIVALDI JOBIM"),
        t("Cientistas", 2, "science", "NEWTON EINSTEIN DARWIN CURIE TESLA GALILEU"),
        t("Unidades de medida", 2, "science", "METRO LITRO GRAMA POLEGADA MILHA ONÇA"),
        t("Sinais de pontuação", 2, "language", "VÍRGULA PONTO TRAVESSÃO COLCHETE ASPAS PARÊNTESES"),
        t("Queijos", 2, "food", "MINAS COALHO PARMESÃO RICOTA GOUDA MUÇARELA CHEDDAR"),
        t("Massas", 2, "food", "ESPAGUETE MACARRÃO LASANHA RAVIÓLI NHOQUE PENNE"),
        t("Temperos", 2, "food", "COMINHO PÁPRICA CANELA AÇAFRÃO CRAVO ORÉGANO"),
    )

    // Written for German speakers, not translated: the cities, the dishes and the sayings are German ones. Umlauts stay in the topic
    // words (they are shown); only the word game keyboard has none.
    private val german = listOf(
        // Tier 0
        t("Obst", 0, "food", "APFEL BANANE TRAUBE ZITRONE PFIRSICH ERDBEERE BIRNE"),
        t("Tiere auf dem Bauernhof", 0, "animals", "KUH SCHAF ZIEGE PFERD SCHWEIN ESEL HUHN"),
        t("Farben", 0, "colors", "ROT BLAU GRÜN GELB ROSA BRAUN LILA"),
        t("Körperteile", 0, "body", "ARM BEIN KNIE ELLBOGEN KNÖCHEL SCHULTER"),
        t("Planeten", 0, "space", "MARS VENUS SATURN JUPITER MERKUR NEPTUN URANUS"),
        t("Musikinstrumente", 0, "music", "KLAVIER GITARRE GEIGE FLÖTE TROMMEL TROMPETE HARFE"),
        t("Wetter", 0, "nature", "REGEN SCHNEE NEBEL HAGEL WIND DONNER GEWITTER"),
        t("Auf dem Tisch", 0, "home", "LÖFFEL GABEL TELLER MESSER GLAS SERVIETTE TASSE"),
        t("Kleidung", 0, "clothes", "HEMD SOCKE JACKE SCHAL MÜTZE KLEID ROCK"),
        t("Gemüse", 0, "food", "KAROTTE ZWIEBEL KARTOFFEL SPINAT GURKE SALAT SELLERIE"),
        t("Wilde Tiere", 0, "animals", "LÖWE TIGER ZEBRA GIRAFFE WOLF ELEFANT KÄNGURU"),
        t("Sportarten", 0, "sports", "TENNIS GOLF RUGBY BOXEN HOCKEY HANDBALL"),
        t("Länder", 0, "geography", "ITALIEN SPANIEN JAPAN ÄGYPTEN KANADA INDIEN MEXIKO BRASILIEN"),
        // Tier 1
        t("Schachfiguren", 1, "games", "TURM LÄUFER SPRINGER BAUER DAME KÖNIG"),
        t("Spiele", 1, "games", "DOMINO MEMORY SKAT POKER MONOPOLY SCHACH"),
        t("Edelsteine", 1, "materials", "DIAMANT SMARAGD SAPHIR RUBIN OPAL TOPAS PERLE"),
        t("Programmiersprachen", 1, "tech", "PYTHON JAVA KOTLIN RUST SCALA HASKELL"),
        t("Vögel", 1, "animals", "ADLER EULE PAPAGEI PINGUIN SPATZ FALKE STORCH"),
        t("Hauptstädte", 1, "geography", "PARIS LONDON ROM MADRID BERLIN TOKIO LISSABON WIEN"),
        t("Deutsche Städte", 1, "geography", "HAMBURG MÜNCHEN KÖLN DRESDEN BREMEN LEIPZIG STUTTGART"),
        t("Meere", 1, "geography", "PAZIFIK ATLANTIK NORDSEE OSTSEE KARIBIK ADRIA"),
        t("Schulsachen", 1, "school", "BLEISTIFT RADIERER LINEAL HEFT SCHERE ZIRKEL FÜLLER"),
        t("Werkzeuge", 1, "tools", "HAMMER ZANGE BOHRER SÄGE SPATEN HARKE SCHAUFEL"),
        t("Tänze", 1, "music", "WALZER TANGO BALLETT SAMBA POLKA RUMBA"),
        t("Frühstück", 1, "food", "BRÖTCHEN MÜSLI BUTTER HONIG MARMELADE JOGHURT"),
        t("Bäume", 1, "nature", "EICHE BUCHE FICHTE BIRKE AHORN LINDE TANNE"),
        t("Meerestiere", 1, "animals", "HAI WAL DELFIN KRAKE QUALLE HUMMER KRABBE"),
        t("Insekten", 1, "animals", "AMEISE BIENE FLIEGE MÜCKE KÄFER WESPE LIBELLE"),
        t("Formen", 1, "school", "KREIS QUADRAT DREIECK OVAL RAUTE SECHSECK"),
        t("Getränke", 1, "drinks", "TEE KAFFEE MILCH SAFT LIMONADE KAKAO SCHORLE"),
        t("Deutsche Gerichte", 1, "food", "SCHNITZEL BRATWURST KNÖDEL BREZEL EISBEIN SPÄTZLE"),
        // Tier 2
        t("Autoteile", 2, "transport", "MOTOR BREMSE KUPPLUNG KÜHLER LENKRAD AUSPUFF"),
        t("Griechische Götter", 2, "myth", "ZEUS HERA APOLLON ATHENE ARES HERMES POSEIDON"),
        t("Maler", 2, "art", "MONET MANET RENOIR DÜRER PICASSO KLIMT"),
        t("Komponisten", 2, "music", "MOZART BEETHOVEN BACH CHOPIN VIVALDI BRAHMS"),
        t("Wissenschaftler", 2, "science", "NEWTON EINSTEIN DARWIN CURIE GALILEI TESLA"),
        t("Maßeinheiten", 2, "science", "METER LITER GRAMM ZOLL MEILE UNZE"),
        t("Satzzeichen", 2, "language", "KOMMA PUNKT APOSTROPH KLAMMER SEMIKOLON"),
        t("Käse", 2, "food", "GOUDA BRIE CAMEMBERT PARMESAN CHEDDAR TILSITER"),
        t("Nudeln", 2, "food", "SPAGHETTI LASAGNE RAVIOLI PENNE FUSILLI MAKKARONI"),
        t("Gewürze", 2, "food", "KÜMMEL PAPRIKA ZIMT KURKUMA SAFRAN MUSKAT"),
    )

    // Written for Italian speakers, not translated: the cities, the dishes and the games are Italian ones.
    private val italian = listOf(
        // Tier 0
        t("Frutta", 0, "food", "MELA BANANA UVA LIMONE PESCA FRAGOLA PERA"),
        t("Animali della fattoria", 0, "animals", "MUCCA PECORA CAPRA CAVALLO MAIALE ASINO GALLINA"),
        t("Colori", 0, "colors", "ROSSO BLU VERDE GIALLO ROSA MARRONE VIOLA"),
        t("Parti del corpo", 0, "body", "BRACCIO GAMBA GINOCCHIO GOMITO CAVIGLIA POLSO SPALLA"),
        t("Pianeti", 0, "space", "MARTE VENERE SATURNO GIOVE MERCURIO NETTUNO URANO"),
        t("Strumenti musicali", 0, "music", "CHITARRA VIOLINO FLAUTO TAMBURO TROMBA ARPA PIANO"),
        t("Il tempo", 0, "nature", "PIOGGIA NEVE NEBBIA GRANDINE VENTO TUONO TEMPORALE"),
        t("A tavola", 0, "home", "CUCCHIAIO FORCHETTA PIATTO COLTELLO BICCHIERE TOVAGLIA"),
        t("Vestiti", 0, "clothes", "CAMICIA CALZINO GIACCA SCIARPA GUANTO VESTITO GONNA"),
        t("Verdure", 0, "food", "CAROTA CIPOLLA PATATA SPINACI CETRIOLO LATTUGA SEDANO"),
        t("Animali selvatici", 0, "animals", "LEONE TIGRE ZEBRA GIRAFFA LUPO ELEFANTE CANGURO"),
        t("Sport", 0, "sports", "TENNIS GOLF RUGBY BOXE HOCKEY CALCIO NUOTO"),
        t("Paesi", 0, "geography", "FRANCIA BRASILE GIAPPONE EGITTO CANADA INDIA MESSICO"),
        // Tier 1
        t("Pezzi degli scacchi", 1, "games", "TORRE ALFIERE PEDONE REGINA"),
        t("Giochi", 1, "games", "DOMINO TRESSETTE BURRACO BRISCOLA TOMBOLA SCACCHI POKER"),
        t("Pietre preziose", 1, "materials", "DIAMANTE SMERALDO ZAFFIRO RUBINO OPALO PERLA TOPAZIO"),
        t("Linguaggi di programmazione", 1, "tech", "PYTHON JAVA KOTLIN RUST SCALA HASKELL"),
        t("Uccelli", 1, "animals", "AQUILA GUFO PAVONE PINGUINO PASSERO FALCO CIGNO"),
        t("Capitali", 1, "geography", "PARIGI LONDRA ROMA MADRID BERLINO TOKYO LISBONA"),
        t("Città italiane", 1, "geography", "MILANO NAPOLI TORINO VENEZIA FIRENZE BOLOGNA PALERMO"),
        t("Mari e oceani", 1, "geography", "PACIFICO ATLANTICO ARTICO ADRIATICO TIRRENO IONIO"),
        t("Cancelleria", 1, "school", "MATITA GOMMA RIGHELLO QUADERNO FORBICI PENNA ASTUCCIO"),
        t("Attrezzi", 1, "tools", "MARTELLO PINZA TRAPANO SEGA PALA RASTRELLO"),
        t("Balli", 1, "music", "VALZER TANGO BALLETTO SAMBA POLKA RUMBA TARANTELLA"),
        t("Colazione", 1, "food", "CORNETTO BISCOTTI BURRO MIELE YOGURT CEREALI"),
        t("Alberi", 1, "nature", "QUERCIA PINO ACERO BETULLA SALICE CEDRO OLMO"),
        t("Animali marini", 1, "animals", "SQUALO BALENA DELFINO POLPO MEDUSA ARAGOSTA CALAMARO"),
        t("Insetti", 1, "animals", "FORMICA APE FARFALLA ZANZARA LIBELLULA MOSCA GRILLO"),
        t("Forme", 1, "school", "CERCHIO QUADRATO TRIANGOLO OVALE ROMBO PENTAGONO ESAGONO"),
        t("Bevande", 1, "drinks", "ACQUA CAFFÈ LATTE SUCCO LIMONATA TÈ"),
        t("Piatti italiani", 1, "food", "PIZZA RISOTTO TIRAMISÙ MINESTRONE POLENTA CAPONATA"),
        // Tier 2
        t("Parti dell’auto", 2, "transport", "MOTORE FRENO FRIZIONE RADIATORE VOLANTE COFANO"),
        t("Dei greci", 2, "myth", "ZEUS ERA APOLLO ATENA ARES ERMES POSEIDONE"),
        t("Pittori", 2, "art", "MONET MANET RAFFAELLO GIOTTO TIZIANO PICASSO"),
        t("Compositori", 2, "music", "MOZART BEETHOVEN BACH CHOPIN VIVALDI VERDI PUCCINI ROSSINI"),
        t("Scienziati", 2, "science", "NEWTON EINSTEIN DARWIN CURIE GALILEO TESLA"),
        t("Unità di misura", 2, "science", "METRO LITRO GRAMMO POLLICE MIGLIO ONCIA"),
        t("Segni di punteggiatura", 2, "language", "VIRGOLA PUNTO TRATTINO PARENTESI APOSTROFO"),
        t("Formaggi", 2, "food", "RICOTTA PECORINO TALEGGIO ASIAGO FONTINA BURRATA GRANA"),
        t("Pasta", 2, "food", "SPAGHETTI LASAGNE RAVIOLI PENNE GNOCCHI FUSILLI"),
        t("Spezie", 2, "food", "CUMINO PAPRIKA CANNELLA CURCUMA ZAFFERANO ORIGANO"),
    )
}
