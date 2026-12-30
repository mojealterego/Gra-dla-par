package pl.mojealterego.gradlapar.domain

// Punkt 112 AAA: mechaniki z PDF-ow Andrzeja („Sto Gier" + „Rynek Pikantnych
// Gier Dla Par") jako grywalne gry pod oryginalnymi nazwami. Raporty opisuja
// tytuly firm trzecich — nie kopiujemy nazw marek ani tresci; mechaniki
// generyczne wprowadzamy wszystkie, subtelnie, ze zgoda i pominięciem bez
// kary. Segment hardcore = negocjacja granic, role i stop, bez explicit.
// Gry wideo = mini-gry w aplikacji. Czysta domena, schema v9 bez zmian.

enum class PdfMechanic { BOARD, CAMPAIGN, DAILY, DECK, DUEL, GRID, JUDGE, MINI, NEGOTIATED, QUIZ, STORY, SWIPE }

data class PdfGame(val id:String,val titlePl:String,val titleEn:String,
 val mechanic:PdfMechanic,val intensity:Int,val cards:List<BiCard>,
 val minPlayers:Int=2,val maxPlayers:Int=8){
 fun title(polish:Boolean)=if(polish)titlePl else titleEn }

object PdfGames112 {
 // Punkt 113: talie pogłębione z 6 generycznych kart do 12 unikalnych
 // kart na grę (840 kart PL/EN), dopasowanych do mechaniki każdej gry;
 // subtelnie, za zgodą, pominięcie/stop bez kary, bez alkoholu.
 private val baseGames: List<PdfGame> = listOf(
  PdfGame("kampania-sekretow","Kampania Sekretów","Campaign of Secrets",PdfMechanic.CAMPAIGN,2,listOf(
   BiCard("Twoja sekretna misja na tę turę: spraw, by partner uśmiechnął się trzy razy, zanim skończycie herbatę. Jeśli się uda, ujawnij misję i zdobądź 2 punkty kampanii.","Your secret mission for this round: make your partner smile three times before you finish your tea. If you succeed, reveal the mission and earn 2 campaign points."),
   BiCard("Zagraj kartę akcji: wybierz piosenkę, która będzie Waszym motywem na następne dwie tury. Partner może ją zawetować bez kary i poprosić o inną.","Play an action card: choose a song to be your theme for the next two rounds. Your partner may veto it without penalty and ask for another."),
   BiCard("Sekretna misja: wpleć w rozmowę komplement, który brzmi zupełnie naturalnie. Gdy partner go zauważy, ujawnij kartę i weź 1 serce.","Secret mission: weave a compliment into the conversation so it sounds completely natural. When your partner notices it, reveal the card and take 1 heart."),
   BiCard("Użyj drugiej karty akcji, by zamienić się miejscami przy stole na resztę tury. Kto pierwszy zgadnie, dlaczego to zrobiłeś, zdobywa punkt.","Use your second action card to swap seats at the table for the rest of the round. Whoever first guesses why you did it earns a point."),
   BiCard("Twoja misja: zapamiętaj, co partner zamówiłby na idealną kolację, i powtórz to bezbłędnie w turze siódmej. Błąd kosztuje Cię 1 punkt kampanii.","Your mission: remember what your partner would order for a perfect dinner and repeat it flawlessly in round seven. A mistake costs you 1 campaign point."),
   BiCard("Zagraj kartę akcji i poproś partnera o opowieść z dzieciństwa w dokładnie trzech zdaniach. Za każde dodatkowe zdanie dopisujesz sobie serce.","Play an action card and ask your partner for a childhood story in exactly three sentences. For each extra sentence, you add a heart for yourself."),
   BiCard("Sekretna misja: trzy razy dotknij dłoni partnera tak, by za każdym razem wyglądało to na przypadek. Ujawnij misję dopiero po trzecim razie.","Secret mission: touch your partner's hand three times, making it look accidental each time. Reveal the mission only after the third time."),
   BiCard("W tej turze możesz podejrzeć jedną kartę akcji partnera, jeśli oddasz mu 1 punkt kampanii. Partner może odmówić i zachować sekret.","This round you may peek at one of your partner's action cards if you give them 1 campaign point. Your partner may refuse and keep the secret."),
   BiCard("Twoja misja: wymyśl tajny znak, który oznacza „tęsknię za Tobą”, i naucz go partnera bez słów. Poprawne odgadnięcie to 2 punkty dla Was obojga.","Your mission: invent a secret sign meaning “I miss you” and teach it to your partner without words. A correct guess earns 2 points for both of you."),
   BiCard("Zagraj kartę akcji, by cofnąć ostatnią turę i rozegrać ją z zamienionymi rolami. Wynik drugiej próby zastępuje pierwszy, nawet jeśli jest niższy.","Play an action card to rewind the last round and replay it with swapped roles. The second result replaces the first, even if it is lower."),
   BiCard("Sekretna misja finałowa: przygotuj krótką wiadomość, którą partner odczyta dopiero po ósmej turze. Jeśli wzruszy się choć trochę, kampania kończy się Waszym wspólnym zwycięstwem.","Final secret mission: prepare a short message your partner will read only after the eighth round. If it moves them even a little, the campaign ends in a shared victory."),
   BiCard("Przed ujawnieniem misji możesz powiedzieć „stop” i wymienić ją na nową bez utraty punktów. Nowa misja musi zostać ujawniona jeszcze w tej samej turze.","Before revealing your mission, you may say “stop” and swap it for a new one without losing points. The new mission must be revealed in the same round.")
  )),
  PdfGame("weekend-we-dwoje","Weekend we Dwoje 48h","Weekend for Two 48h",PdfMechanic.CAMPAIGN,2,listOf(
   BiCard("Piątek, 19:00: macie budżet 5 monet przyjemności na cały weekend. Wydajcie 1 monetę na wspólne gotowanie albo zachowajcie ją na niedzielny deser.","Friday, 7 p.m.: you have a budget of 5 pleasure coins for the whole weekend. Spend 1 coin on cooking together or save it for Sunday dessert."),
   BiCard("Etap pierwszy: każde z Was proponuje jeden plan na sobotni poranek, a potem losujecie, który realizujecie. Przegrany plan wraca w niedzielę.","Stage one: each of you proposes one plan for Saturday morning, then you draw lots to decide which one you do. The losing plan returns on Sunday."),
   BiCard("Misja na piątkowy wieczór: ułóżcie playlistę z sześciu utworów, po trzy od każdego z Was. Za każdy utwór, przy którym oboje zanuciicie, zdobywacie serce.","Friday evening mission: build a playlist of six tracks, three from each of you. For every track you both hum along to, you earn a heart."),
   BiCard("Sobota, etap spaceru: wybierzcie trasę, której żadne z Was jeszcze nie szło razem. Każde nowe odkrycie po drodze to 1 punkt do budżetu wspomnień.","Saturday, the walk stage: choose a route neither of you has walked together before. Every new discovery along the way adds 1 point to your memory budget."),
   BiCard("Wydajcie 2 monety przyjemności na śniadanie podane w łóżku albo 1 monetę na kawę na balkonie. Decyzja musi być wspólna, inaczej monety przepadają.","Spend 2 pleasure coins on breakfast in bed or 1 coin on coffee on the balcony. The decision must be mutual, otherwise the coins are lost."),
   BiCard("Misja sobotniego popołudnia: każde z Was ma godzinę na własną pasję, a potem opowiada partnerowi najciekawszą rzecz, którą odkryło.","Saturday afternoon mission: each of you gets an hour for your own passion, then tells your partner the most interesting thing you discovered."),
   BiCard("Etap wieczorny: wybierzcie film, którego żadne z Was nie widziało, i zgadujcie zakończenie w połowie seansu. Trafienie to 2 serca dla zgadującego.","Evening stage: choose a film neither of you has seen and guess the ending halfway through. A correct guess earns the guesser 2 hearts."),
   BiCard("Niedziela, etap lenistwa: przez 30 minut nie używacie telefonów i rozmawiacie tylko o planach na następny miesiąc. Złamanie zasady kosztuje 1 monetę.","Sunday, the lazy stage: for 30 minutes you put your phones away and talk only about plans for next month. Breaking the rule costs 1 coin."),
   BiCard("Misja budżetowa: jeśli zostało Wam co najmniej 2 monety, zamieńcie je na wspólną kąpiel z pianą lub masaż stóp. Wybór należy do osoby z mniejszą liczbą serc.","Budget mission: if you have at least 2 coins left, trade them for a shared bubble bath or a foot massage. The choice belongs to the person with fewer hearts."),
   BiCard("Etap podsumowania: każde z Was nazywa najlepszy moment weekendu i zapisuje go na kartce do słoika wspomnień. Zgodne wybory dają bonus 3 punktów.","Summary stage: each of you names the best moment of the weekend and writes it on a slip for your memory jar. Matching choices earn a 3-point bonus."),
   BiCard("Ostatnia misja: zaplanujcie jedną rzecz na następny weekend, zanim ten się skończy. Jeśli oboje powiecie „stop”, plan odkłada się bez kary na kolejny tydzień.","Final mission: plan one thing for next weekend before this one ends. If you both say “stop”, the plan is postponed to the following week without penalty."),
   BiCard("Finał 48 godzin: policzcie serca i niewydane monety. Jeśli suma przekracza 10, wygrywacie tytuł Mistrzów Weekendu i wybieracie nagrodę razem.","The 48-hour finale: count your hearts and unspent coins. If the total exceeds 10, you win the title of Weekend Masters and choose a reward together.")
  )),
  PdfGame("role-negocjowane","Role Negocjowane","Negotiated Roles",PdfMechanic.NEGOTIATED,3,listOf(
   BiCard("Zanim zaczniecie, ustalcie, kto w tej rundzie prowadzi, a kto jest prowadzony. Obie strony muszą wyraźnie powiedzieć „tak”, inaczej losujecie ponownie.","Before you begin, agree who leads this round and who is led. Both sides must clearly say “yes”, otherwise you draw again."),
   BiCard("Prowadzący wybiera muzykę na następne dziesięć minut. Prowadzony może raz poprosić o zmianę utworu, a prowadzący decyduje, czy się zgadza.","The leader chooses the music for the next ten minutes. The led partner may ask once for a track change, and the leader decides whether to agree."),
   BiCard("Negocjujcie granice tej sesji: każde z Was nazywa jedną rzecz, na którą się zgadza, i jedną, której dziś nie chce. Zapiszcie obie listy na telefonie.","Negotiate the boundaries of this session: each of you names one thing you agree to and one you do not want today. Save both lists on the phone."),
   BiCard("Prowadzący może poprosić o masaż dłoni, ale tylko po wyraźnej zgodzie partnera. Odmowa kończy prośbę bez dyskusji i bez utraty punktów.","The leader may ask for a hand massage, but only with the partner's clear consent. A refusal ends the request without discussion and without losing points."),
   BiCard("Zamiana ról: po pięciu minutach prowadzący oddaje rolę, chyba że oboje chcecie kontynuować. Zapytajcie siebie nawzajem, zanim zdecydujecie.","Role swap: after five minutes the leader hands over the role, unless you both want to continue. Ask each other before you decide."),
   BiCard("Słowo „stop” natychmiast kończy każde polecenie, bez pytań i bez kary. Po stopie siadacie razem i ustalacie, czy gracie dalej.","The word “stop” ends any instruction immediately, with no questions and no penalty. After a stop, you sit together and decide whether to keep playing."),
   BiCard("Prowadzący wydaje łagodne polecenie: „Wybierz, czy pijemy herbatę, czy kakao”. Prowadzony odpowiada, a prowadzący przygotowuje wybrany napój.","The leader gives a gentle instruction: “Choose whether we drink tea or cocoa.” The led partner answers, and the leader prepares the chosen drink."),
   BiCard("Przed nową rundą każde z Was ocenia komfort w skali od 1 do 10. Jeśli którakolwiek ocena jest poniżej 6, najpierw rozmawiacie, potem gracie.","Before a new round, each of you rates your comfort from 1 to 10. If either rating is below 6, you talk first and play afterwards."),
   BiCard("Prowadzony może zaproponować jedno polecenie dla prowadzącego, jeśli ten wcześniej się na to zgodził. Zgoda może zostać wycofana w każdej chwili.","The led partner may suggest one instruction for the leader, if the leader agreed to this beforehand. Consent can be withdrawn at any time."),
   BiCard("Ustalcie sygnał niewerbalny na „zwolnij” i ćwiczcie go raz, zanim zaczniecie. Poprawne rozpoznanie sygnału daje obojgu serce.","Agree on a nonverbal signal for “slow down” and practise it once before you start. Correctly recognising the signal earns you both a heart."),
   BiCard("Po sesji omówcie, co było przyjemne, a co chcielibyście zmienić następnym razem. Każda szczera uwaga to 1 punkt zaufania dla Was obojga.","After the session, discuss what felt good and what you would change next time. Every honest comment earns 1 trust point for both of you."),
   BiCard("Prowadzący proponuje zakończenie: wspólny taniec do jednej piosenki albo ciche przytulenie. Prowadzony wybiera, a odmowa obu opcji jest w pełni dozwolona.","The leader suggests an ending: a shared dance to one song or a quiet hug. The led partner chooses, and declining both options is fully allowed.")
  )),
  PdfGame("miekka-zgoda","Miękka Zgoda","Soft Consent",PdfMechanic.NEGOTIATED,3,listOf(
   BiCard("Załóż opaskę na oczy tylko wtedy, gdy czujesz się z tym dobrze, i spróbuj zgadnąć trzy smaki podane przez partnera. Każde trafienie to serce.","Put on the blindfold only if you feel comfortable with it, and try to guess three flavours your partner serves you. Each correct guess earns a heart."),
   BiCard("Ustalcie sygnały: zielony znaczy „dalej”, żółty „zwolnij”, czerwony „stop”. Przećwiczcie je, zanim zaczniecie degustację.","Agree on signals: green means “go on”, yellow “slow down”, red “stop”. Practise them before you start the tasting."),
   BiCard("Partner prowadzi Cię za rękę przez pokój z zamkniętymi oczami, omijając przeszkody. Jeśli powiesz „zwolnij”, tempo natychmiast maleje.","Your partner leads you by the hand across the room with your eyes closed, avoiding obstacles. If you say “slow down”, the pace eases at once."),
   BiCard("Oddaj partnerowi wybór deseru na dziś wieczór, ale najpierw nazwij jedną rzecz, której na pewno nie chcesz. Partner musi uszanować tę granicę.","Let your partner choose tonight's dessert, but first name one thing you definitely do not want. Your partner must respect that boundary."),
   BiCard("Z zamkniętymi oczami rozpoznaj po dotyku trzy przedmioty, które partner wkłada Ci w dłonie. Możesz pominąć każdy przedmiot bez kary.","With your eyes closed, identify by touch three objects your partner places in your hands. You may skip any object without penalty."),
   BiCard("Partner wybiera zapach, który masz zgadnąć: kawę, cytrynę albo cynamon. Jeśli zapach Ci nie odpowiada, powiedz „stop” i przejdźcie dalej.","Your partner chooses a scent for you to guess: coffee, lemon or cinnamon. If the scent does not suit you, say “stop” and move on."),
   BiCard("Przez pięć minut partner decyduje o kolejności piosenek, a Ty tylko słuchasz. Po czasie zamieniacie się rolami, jeśli oboje się zgadzacie.","For five minutes your partner decides the order of songs while you just listen. Afterwards you swap roles, if you both agree."),
   BiCard("Pozwól partnerowi uczesać Ci włosy lub poprawić kołnierzyk, jeśli wyraźnie się na to zgodzisz. Brak zgody oznacza przejście do następnej karty.","Let your partner brush your hair or straighten your collar, if you clearly agree to it. No consent means moving on to the next card."),
   BiCard("Partner prowadzi Cię głosem do ukrytej kartki z komplementem. Za każdym razem, gdy powie „ciepło”, jesteś bliżej celu i zdobywasz punkt.","Your partner guides you by voice to a hidden note with a compliment. Every time they say “warm”, you are closer to the goal and earn a point."),
   BiCard("Wybierz, komu oddajesz kontrolę nad wyborem filmu, i określ warunek, np. „tylko komedia”. Warunek obowiązuje do końca wieczoru.","Choose who gets control over picking the film and set a condition, for example “comedy only”. The condition applies for the rest of the evening."),
   BiCard("Sprawdźcie sygnały w praktyce: partner stopniowo zbliża dłoń do Twojego ramienia, a Ty mówisz „dalej” albo „stop”. Zatrzymanie dokładnie na sygnał to 2 serca.","Test your signals in practice: your partner slowly moves a hand toward your shoulder while you say “go on” or “stop”. Stopping exactly on the signal earns 2 hearts."),
   BiCard("Na koniec każde z Was mówi, w czym oddanie kontroli było przyjemne, a w czym wolicie decydować sami. Szczerość daje Wam obojgu punkt zaufania.","To finish, each of you says where giving up control felt good and where you prefer to decide yourselves. Honesty earns you both a trust point.")
  )),
  PdfGame("talia-rol","Talia Ról","Deck of Roles",PdfMechanic.NEGOTIATED,3,listOf(
   BiCard("Wylosuj kartę roli: jesteś Gospodarzem i witasz partnera jak gościa honorowego w Waszym salonie. Zaproponuj mu miejsce i napój w ciągu minuty.","Draw a role card: you are the Host, welcoming your partner as a guest of honour in your living room. Offer them a seat and a drink within a minute."),
   BiCard("Twoja rola to Przewodnik: oprowadź partnera po mieszkaniu, opowiadając o trzech przedmiotach jak o eksponatach muzealnych. Za każdy uśmiech dostajesz serce.","Your role is the Guide: show your partner around the flat, describing three objects as if they were museum exhibits. You earn a heart for every smile."),
   BiCard("Losujesz rolę Gościa, który przyjechał z daleka i nie zna miasta. Partner jako miejscowy ma polecić Ci trzy miejsca na randkę.","You draw the role of a Guest who has travelled from afar and does not know the city. Your partner, as a local, must recommend three places for a date."),
   BiCard("Zamieńcie się kartami ról w połowie scenki, nie przerywając rozmowy. Kto pierwszy się pomyli i wróci do starej roli, traci punkt.","Swap your role cards halfway through the scene without breaking the conversation. Whoever slips first and returns to the old role loses a point."),
   BiCard("Jesteś Baristą w małej kawiarni, a partner zamawia napój, którego nie ma w menu. Wymyśl go na miejscu i nadaj mu romantyczną nazwę.","You are a Barista in a small café, and your partner orders a drink that is not on the menu. Invent it on the spot and give it a romantic name."),
   BiCard("Twoja karta to Poeta: przez dwie minuty mów do partnera wyłącznie rymowanymi zdaniami. Każde udane zdanie to 1 punkt, potknięcie kończy turę.","Your card is the Poet: for two minutes, speak to your partner only in rhyming sentences. Each successful sentence earns 1 point, and a stumble ends the turn."),
   BiCard("Wylosowałeś rolę Detektywa, który bada sprawę zaginionego komplementu. Zadaj partnerowi trzy pytania i zgadnij, gdzie komplement się ukrył.","You drew the role of a Detective investigating a missing compliment. Ask your partner three questions and guess where the compliment is hiding."),
   BiCard("Jesteście parą z lat pięćdziesiątych na pierwszej randce w kinie. Odegrjcie scenkę zamawiania popcornu, zachowując ówczesne maniery.","You are a couple from the 1950s on a first date at the cinema. Act out ordering popcorn while keeping the manners of the era."),
   BiCard("Twoja rola to Nauczyciel tańca: naucz partnera prostego kroku w rytm wybranej piosenki. Jeśli partner powtórzy krok bezbłędnie, oboje zdobywacie serce.","Your role is the Dance Teacher: teach your partner a simple step to a chosen song. If your partner repeats the step flawlessly, you both earn a heart."),
   BiCard("Losujesz kartę Fotografa, który ustawia partnera do portretu przy oknie. Partner może odmówić każdej pozy, mówiąc „stop”, bez utraty punktów.","You draw the Photographer card and pose your partner for a portrait by the window. Your partner may refuse any pose by saying “stop”, without losing points."),
   BiCard("Jesteś Sprzedawcą na targu staroci i próbujesz sprzedać partnerowi zwykłą łyżkę jako skarb. Udana sprzedaż w minutę to 2 punkty.","You are a Seller at an antique market, trying to sell your partner an ordinary spoon as a treasure. A successful sale within a minute earns 2 points."),
   BiCard("Finałowa zamiana: każde z Was losuje ostatnią rolę i odgrywa ją przez minutę, a potem zgadujecie swoje karty. Trafienie obu ról kończy grę wspólną wygraną.","Final swap: each of you draws a last role and acts it out for a minute, then you guess each other's cards. Guessing both roles ends the game in a shared win.")
  )),
  PdfGame("scenariusze-rekwizyty","Scenariusze z Rekwizytami","Prop Scenarios",PdfMechanic.DECK,3,listOf(
   BiCard("Rekwizyt: szalik. Odegrjcie scenkę spotkania na wietrznym dworcu, gdzie szalik ciągle ucieka właścicielowi. Kto go złapie, zdobywa serce.","Prop: a scarf. Act out meeting at a windy station where the scarf keeps escaping its owner. Whoever catches it earns a heart."),
   BiCard("Rekwizyt: świeca. Przy jej świetle każde z Was opowiada jedno wspomnienie, którego partner jeszcze nie zna. Zgaśnięcie świecy kończy opowieść.","Prop: a candle. By its light, each of you shares one memory your partner does not know yet. The candle going out ends the story."),
   BiCard("Rekwizyt: list. Napiszcie do siebie krótkie listy i wymieńcie je, czytając na głos tylko pierwsze zdanie. Resztę zachowajcie na jutro.","Prop: a letter. Write each other short letters and exchange them, reading only the first sentence aloud. Save the rest for tomorrow."),
   BiCard("Rekwizyt: klucz. Jedno z Was ukrywa klucz w pokoju, a drugie szuka go, kierując się wskazówkami „ciepło–zimno”. Znalezienie w trzy minuty to 2 punkty.","Prop: a key. One of you hides the key in the room while the other searches, guided by “warm–cold” hints. Finding it within three minutes earns 2 points."),
   BiCard("Rekwizyt: kapelusz. Kto nosi kapelusz, mówi jak postać z filmu noir, a partner odpowiada zwyczajnie. Zamieńcie się po minucie.","Prop: a hat. Whoever wears the hat speaks like a film noir character, while the partner replies normally. Swap after a minute."),
   BiCard("Rekwizyt: kubek. Wymyślcie historię tego kubka: skąd pochodzi i kogo widział. Partner dopowiada kolejne zdanie, aż historia się domknie.","Prop: a mug. Invent this mug's story: where it came from and whom it has seen. Your partner adds the next sentence until the story comes full circle."),
   BiCard("Rekwizyt: mapa. Zaznaczcie na niej miejsce wymarzonej wspólnej podróży i zaplanujcie pierwszy dzień. Plan w pięciu zdaniach daje Wam serce.","Prop: a map. Mark the place of your dream trip together and plan the first day. A plan in five sentences earns you a heart."),
   BiCard("Rekwizyt: zegarek. Odegrjcie scenkę, w której macie tylko minutę, by się pożegnać przed długą podróżą. Timer na telefonie pilnuje czasu.","Prop: a watch. Act out a scene where you have only one minute to say goodbye before a long journey. A phone timer keeps the time."),
   BiCard("Rekwizyt: książka. Otwórzcie ją na losowej stronie i przeczytajcie pierwsze zdanie jako początek Waszej scenki. Dokończcie ją własnymi słowami.","Prop: a book. Open it at a random page and read the first sentence as the start of your scene. Finish it in your own words."),
   BiCard("Rekwizyt: parasol. Udawajcie, że pada deszcz, i zmieśćcie się oboje pod jednym parasolem w drodze przez pokój. Mokry łokieć kosztuje punkt.","Prop: an umbrella. Pretend it is raining and fit together under one umbrella on your way across the room. A wet elbow costs a point."),
   BiCard("Rekwizyt: zdjęcie. Wybierzcie wspólne zdjęcie i opowiedzcie, co działo się minutę przed jego zrobieniem. Bardziej przekonująca wersja wygrywa rundę.","Prop: a photo. Choose a photo of you together and describe what happened a minute before it was taken. The more convincing version wins the round."),
   BiCard("Rekwizyt: dowolny przedmiot z kuchni. Każde z Was ma 30 sekund, by sprzedać go partnerowi jako wynalazek przyszłości. Możecie pominąć kartę bez kary.","Prop: any object from the kitchen. Each of you has 30 seconds to sell it to your partner as an invention of the future. You may skip this card without penalty.")
  )),
  PdfGame("siedem-pokus","Siedem Pokus","Seven Temptations",PdfMechanic.BOARD,3,listOf(
   BiCard("Rzuć kostką i przesuń pionek na pole Pokusa Smaku: partner wybiera dla Ciebie mały deser z lodówki. Trafienie w Twój gust to serce dla niego.","Roll the die and move your pawn to the Temptation of Taste: your partner picks a small dessert for you from the fridge. Matching your taste earns them a heart."),
   BiCard("Pole specjalne, Lustro: powtarzaj ruchy partnera przez minutę, jak jego odbicie. Każda pomyłka cofa Cię o jedno pole.","Special square, the Mirror: copy your partner's movements for a minute, like their reflection. Every mistake moves you back one square."),
   BiCard("Pokusa Muzyki: wybierz piosenkę i zatańczcie do niej refren w kuchni. Jeśli oboje się roześmiejecie, przesuwacie się o pole do przodu.","Temptation of Music: choose a song and dance to its chorus in the kitchen. If you both burst out laughing, you both move one square forward."),
   BiCard("Rzut parzysty oznacza pole Komplementu: powiedz partnerowi coś miłego, czego jeszcze dziś nie słyszał. Rzut nieparzysty zamienia role.","An even roll means the Compliment square: tell your partner something kind they have not heard today. An odd roll swaps the roles."),
   BiCard("Pokusa Ciszy: przez dwie minuty porozumiewacie się tylko gestami. Kto pierwszy się odezwie, wraca na start planszy.","Temptation of Silence: for two minutes you communicate only with gestures. Whoever speaks first returns to the start of the board."),
   BiCard("Pole specjalne, Skrót: możesz przesunąć się o dwa pola, jeśli oddasz partnerowi jedno serce. Partner może odmówić transakcji.","Special square, the Shortcut: you may move two squares if you give your partner one heart. Your partner may refuse the deal."),
   BiCard("Pokusa Wspomnień: opowiedz o Waszym pierwszym spotkaniu w dokładnie czterech zdaniach. Partner poprawia szczegóły i zdobywa punkt za każdą poprawkę.","Temptation of Memories: describe your first meeting in exactly four sentences. Your partner corrects the details and earns a point for each correction."),
   BiCard("Wyrzuciłeś szóstkę: ruletka finału kręci się już teraz i wybiera nagrodę dla lidera. Nagroda obowiązuje dopiero po ukończeniu planszy.","You rolled a six: the finale roulette spins now and chooses a reward for the leader. The reward applies only after you finish the board."),
   BiCard("Pokusa Dotlenienia: wyjdźcie na balkon lub do okna i przez minutę patrzcie w niebo. Nazwijcie trzy rzeczy, które widzicie, by zdobyć punkt.","Temptation of Fresh Air: step onto the balcony or to the window and watch the sky for a minute. Name three things you see to earn a point."),
   BiCard("Pole specjalne, Zamiana: zamieńcie się miejscami pionków, jeśli oboje się na to zgadzacie. Brak zgody oznacza, że zostajecie na swoich polach.","Special square, the Swap: exchange your pawns' positions if you both agree. No agreement means you stay on your squares."),
   BiCard("Pokusa Wyznania: dokończ zdanie „Najbardziej lubię, gdy razem…”. Partner zgaduje Twoje zakończenie, zanim je wypowiesz.","Temptation of Confession: finish the sentence “What I love most is when together we…”. Your partner guesses your ending before you say it."),
   BiCard("Ostatnie pole, Ruletka Finału: zakręćcie i wylosujcie wspólne zakończenie wieczoru, np. taniec, deser albo film. Możecie raz odrzucić wynik bez kary.","Final square, the Finale Roulette: spin and draw a shared ending for the evening, such as a dance, dessert or a film. You may reject the result once without penalty.")
  )),
  PdfGame("swiateczne-combo","Świąteczne Combo","Festive Combo",PdfMechanic.DECK,2,listOf(
   BiCard("Combo startowe: połącz kartę Prezentu z Gestem — wręcz partnerowi drobiazg z domu i dodaj ukłon jak na dworze królewskim. Udane combo to serce.","Starting combo: combine a Gift card with a Gesture — hand your partner a small item from home and add a bow fit for a royal court. A successful combo earns a heart."),
   BiCard("Dobierz kartę Życzenia i dokończ combo: prezent, gest i życzenie muszą pasować do siebie tematycznie. Partner ocenia spójność w skali do trzech gwiazdek.","Draw a Wish card and complete the combo: gift, gesture and wish must fit together thematically. Your partner rates the coherence on a scale of up to three stars."),
   BiCard("Otwórzcie dzisiejsze okienko kalendarza adwentowego dla pary i wykonajcie zadanie, zanim zapalicie świecę. Zadanie można pominąć bez kary.","Open today's window of your couples' advent calendar and complete the task before you light a candle. The task may be skipped without penalty."),
   BiCard("Combo smakowe: połącz kartę Piernika z kartą Herbaty i przygotujcie razem świąteczny podwieczorek. Za własnoręcznie zrobioną dekorację stołu bonus punktowy.","Flavour combo: combine the Gingerbread card with the Tea card and prepare a festive afternoon snack together. A handmade table decoration earns a bonus point."),
   BiCard("Wylosuj kartę Kolędy i zaśpiewajcie razem jedną zwrotkę, choćby szeptem. Pomyłka w tekście nie kosztuje punktów, tylko śmiech.","Draw a Carol card and sing one verse together, even in a whisper. A mistake in the lyrics costs no points, only laughter."),
   BiCard("Combo listowe: napiszcie kartkę świąteczną do siebie nawzajem i schowajcie ją do koperty na Wigilię. Nie wolno podglądać przed czasem.","Letter combo: write each other a Christmas card and seal it in an envelope for Christmas Eve. No peeking before the time comes."),
   BiCard("Połącz kartę Śniegu z kartą Spaceru: wyjdźcie na krótki spacer i znajdźcie najpiękniej oświetlone okno w okolicy. Zróbcie mu zdjęcie na pamiątkę.","Combine the Snow card with the Walk card: go for a short walk and find the most beautifully lit window in the neighbourhood. Take a photo of it as a keepsake."),
   BiCard("Okienko adwentowe specjalne: każde z Was przygotowuje dla partnera małą niespodziankę z rzeczy znalezionych w domu. Budżet wynosi zero złotych.","Special advent window: each of you prepares a small surprise for your partner from things found at home. The budget is zero złoty."),
   BiCard("Combo ubierania choinki: jedna osoba podaje ozdoby, druga je wiesza, a po pięciu ozdobach zamieniacie się rolami. Za symetrię drzewka dodatkowe serce.","Tree-decorating combo: one person hands over the ornaments, the other hangs them, and after five ornaments you swap roles. A symmetrical tree earns an extra heart."),
   BiCard("Wylosuj kartę Gwiazdy i wypowiedz życzenie na nadchodzący rok, trzymając partnera za rękę. Partner powtarza życzenie własnymi słowami.","Draw the Star card and make a wish for the coming year while holding your partner's hand. Your partner repeats the wish in their own words."),
   BiCard("Combo filmowe: połącz kartę Kocyka z kartą Kakao i wybierzcie świąteczny film, którego jeszcze razem nie widzieliście. Przegrany w losowaniu zmywa kubki.","Film combo: combine the Blanket card with the Cocoa card and choose a festive film you have not seen together yet. The loser of the draw washes the mugs."),
   BiCard("Finałowe combo: ułóżcie z kart Prezentu, Gestu i Życzenia najpiękniejszy zestaw wieczoru i sfotografujcie go. Jeśli oboje dacie pięć gwiazdek, wygrywacie razem.","Final combo: arrange the Gift, Gesture and Wish cards into the most beautiful set of the evening and photograph it. If you both give five stars, you win together.")
  )),
  PdfGame("wieza-zrecznosci","Wieża Zręczności","Tower of Dexterity",PdfMechanic.MINI,1,listOf(
   BiCard("Dołóż pierwszy klocek wieży tak, by stał stabilnie, a partner dokłada następny jedną ręką. Każda udana warstwa to wspólny punkt.","Place the first block of the tower so it stands firmly, and let your partner add the next one with one hand. Every successful layer earns a shared point."),
   BiCard("Tolerancja maleje: od teraz każdy klocek musi dotykać poprzedniego co najmniej w dwóch miejscach. Naruszenie zasady cofa Was o warstwę.","Tolerance shrinks: from now on, each block must touch the previous one in at least two places. Breaking the rule sends you back one layer."),
   BiCard("Dokładajcie klocki na zmianę, ale bez mówienia — porozumiewajcie się tylko gestami. Wieża rośnie, a cisza trwa do piątej warstwy.","Add blocks in turns, but without speaking — communicate only with gestures. The tower grows, and the silence lasts until the fifth layer."),
   BiCard("Partner wybiera, który klocek masz dołożyć, a Ty decydujesz, gdzie go postawisz. Zamieńcie się rolami przy następnej warstwie.","Your partner chooses which block you must add, and you decide where to place it. Swap roles at the next layer."),
   BiCard("Runda kooperacji: trzymajcie klocek razem, każde jedną ręką, i ustawcie go na szczycie. Upuszczenie klocka nie kończy gry, tylko rundę.","Cooperation round: hold the block together, one hand each, and set it on top. Dropping the block ends the round, not the game."),
   BiCard("Wieża ma już sześć warstw: od teraz dokładacie klocki słabszą ręką. Za każdą warstwę bez drżenia zdobywacie serce.","The tower already has six layers: from now on, add blocks with your weaker hand. Every layer placed without trembling earns a heart."),
   BiCard("Możecie raz w grze powiedzieć „stop” i zdjąć ostatnią warstwę bez kary, jeśli wieża wygląda na niestabilną. Decyzja musi być wspólna.","Once per game you may say “stop” and remove the last layer without penalty if the tower looks unstable. The decision must be mutual."),
   BiCard("Wyzwanie precyzji: dołóż klocek tak, by wystawał poza krawędź wieży co najmniej o centymetr. Udany występ to 2 punkty, upadek to koniec próby.","Precision challenge: place a block so it overhangs the tower's edge by at least a centimetre. A successful overhang earns 2 points; a fall ends the attempt."),
   BiCard("Partner odlicza dziesięć sekund, a Ty w tym czasie dokładasz klocek. Jeśli zdążysz, zamieniacie się rolami liczącego.","Your partner counts down ten seconds while you add a block. If you make it in time, you swap the counting role."),
   BiCard("Budujcie most między dwiema wieżami z jednego długiego elementu. Most musi utrzymać się przez pięć sekund, by dać Wam punkt.","Build a bridge between two towers using one long piece. The bridge must hold for five seconds to earn you a point."),
   BiCard("Ostatnie klocki: każde z Was dokłada jeden element z zamkniętymi oczami, prowadzone głosem partnera. Zaufanie nagradzane jest sercem.","Final blocks: each of you adds one piece with your eyes closed, guided by your partner's voice. Trust is rewarded with a heart."),
   BiCard("Finał: zmierzcie wysokość wieży i zapiszcie wynik jako Wasz wspólny rekord. Pobijcie go następnym razem albo świętujcie dzisiejszy sukces deserem.","Finale: measure the tower's height and record it as your shared record. Beat it next time, or celebrate today's success with dessert.")
  )),
  PdfGame("usiadz-karty","Usiądź! Karty Humoru","Sit! Humour Cards",PdfMechanic.JUDGE,2,listOf(
   BiCard("Sędzia czyta: „Najlepszy sposób na romantyczny wieczór to ___”. Reszta dokłada najśmieszniejszą odpowiedź, a sędzia wybiera zwycięzcę rundy.","The judge reads: “The best way to spend a romantic evening is ___”. Everyone else adds the funniest answer, and the judge picks the round's winner."),
   BiCard("Karta z luką: „Moja partnerka / mój partner zawsze mówi ___, gdy próbuję gotować”. Najlepsza odpowiedź zdobywa punkt, a sędzia rotuje.","Gap card: “My partner always says ___ when I try to cook”. The best answer earns a point, and the judge rotates."),
   BiCard("Sędzia ogłasza: „Gdyby nasza kanapa umiała mówić, powiedziałaby ___”. Odpowiadający mają minutę, potem sędzia wskazuje faworyta.","The judge announces: “If our sofa could talk, it would say ___”. Players have one minute, then the judge names a favourite."),
   BiCard("Uzupełnij zdanie: „Najgorszy prezent na rocznicę to ___”. Sędzia nagradza odpowiedź, przy której najbardziej się roześmieje.","Complete the sentence: “The worst anniversary gift is ___”. The judge rewards the answer that makes them laugh the most."),
   BiCard("Karta sędziego: „W naszym związku za bałagan odpowiada ___”. Odpowiedzi muszą być krótkie, maksymalnie trzy słowa.","Judge's card: “In our relationship, the mess is caused by ___”. Answers must be short, three words at most."),
   BiCard("Sędzia czyta z powagą: „Tajny składnik mojej kuchni to ___”. Kto wywoła największy śmiech, wygrywa rundę i przejmuje rolę sędziego.","The judge reads solemnly: “The secret ingredient of my cooking is ___”. Whoever gets the biggest laugh wins the round and takes over as judge."),
   BiCard("Zdanie do dokończenia: „Gdy partner chrapie, udaję, że ___”. Sędzia może odrzucić odpowiedź zbyt oczywistą i poprosić o inną.","Sentence to complete: “When my partner snores, I pretend that ___”. The judge may reject an answer that is too obvious and ask for another."),
   BiCard("Karta z luką: „Nasza wspólna supermoc to ___”. Zwycięzca rundy zdobywa 2 punkty, jeśli odpowiedź rozbawi także pozostałych graczy.","Gap card: “Our shared superpower is ___”. The round's winner earns 2 points if the answer also amuses the other players."),
   BiCard("Sędzia pyta: „Co naprawdę myśli kot, gdy patrzy na nas o trzeciej w nocy? ___”. Najlepsza odpowiedź wchodzi do finału wieczoru.","The judge asks: “What is the cat really thinking when it stares at us at three in the morning? ___”. The best answer goes through to the evening final."),
   BiCard("Uzupełnij: „Romantyczny spacer psuje tylko ___”. Odpowiedź można pominąć bez kary, a sędzia losuje wtedy nową kartę.","Complete: “A romantic walk is ruined only by ___”. An answer may be skipped without penalty, and the judge then draws a new card."),
   BiCard("Karta sędziego: „Gdybym miał/miała wybrać piosenkę na nasze wesele, byłaby to ___”. Sędzia wybiera odpowiedź najbardziej absurdalną.","Judge's card: “If I had to choose a song for our wedding, it would be ___”. The judge picks the most absurd answer."),
   BiCard("Finałowa luka: „Po dziesięciu latach razem nadal śmiejemy się z ___”. Zwycięzca tej rundy zdobywa tytuł Króla lub Królowej Humoru.","Final gap: “After ten years together, we still laugh about ___”. The winner of this round earns the title of King or Queen of Humour.")
  )),
  PdfGame("talie-inspiracji","Talie Inspiracji","Inspiration Decks",PdfMechanic.DECK,3,listOf(
   BiCard("Dobierz jedną kartę z talii Rozmowy i jedną z talii Wspomnień, a potem połącz je w jedno pytanie do partnera.","Draw one card from the Conversation deck and one from the Memories deck, then combine them into a single question for your partner."),
   BiCard("Wybierz talię Gestów, ale zanim odkryjesz kartę, zapytaj partnera, czy woli gest czuły, zabawny czy pomocny.","Choose the Gestures deck, but before revealing a card, ask your partner whether they prefer a tender, playful, or helpful gesture."),
   BiCard("Dobierz kartę Planu i połącz ją z ostatnią kartą Rozmowy, układając pomysł na najbliższy wspólny wieczór.","Draw a Plan card and combine it with the last Conversation card to create an idea for your next evening together."),
   BiCard("Zamień się taliami z partnerem na jedną turę i wylosuj kartę, której sam zwykle byś nie wybrał.","Swap decks with your partner for one turn and draw a card you would not normally choose yourself."),
   BiCard("Dobierz dwie karty Gestów, pokaż obie partnerowi i pozwól mu wybrać tę, którą wykona najpierw.","Draw two Gesture cards, show both to your partner, and let them choose which one you will do first."),
   BiCard("Połącz kartę Wspomnień z kartą Planu: opowiedz o dawnym momencie i zaproponuj, jak przeżyć podobny raz jeszcze.","Combine a Memories card with a Plan card: talk about a past moment and suggest how to experience something similar again."),
   BiCard("Dobierz kartę z talii, którą partner wskaże palcem bez patrzenia, a jeśli temat ci nie pasuje, pomiń ją bez kary.","Draw a card from the deck your partner points to without looking, and if the topic does not suit you, skip it without penalty."),
   BiCard("Odrzuć jedną kartę z ręki i dobierz dwie z talii Rozmowy; wybierz pytanie, na które oboje chcecie odpowiedzieć.","Discard one card from your hand and draw two from the Conversation deck; choose a question you both want to answer."),
   BiCard("Dobierz kartę Gestów i kartę Planu, a następnie zaplanuj gest tak, by stał się początkiem wspólnego rytuału.","Draw a Gesture card and a Plan card, then plan the gesture so it becomes the start of a shared ritual."),
   BiCard("Przetasuj talię Wspomnień i dobierz kartę z samego spodu, opowiadając historię, której partner jeszcze nie słyszał.","Shuffle the Memories deck and draw a card from the very bottom, telling a story your partner has not heard yet."),
   BiCard("Połącz trzy talie: jedno słowo z Rozmowy, jeden gest i jedno miejsce z Planu mają stworzyć waszą mini-scenkę.","Combine three decks: one word from Conversation, one gesture, and one place from Plan should create your mini-scene."),
   BiCard("Dobierz kartę z każdej talii, ułóż je w kolejności, którą wybierze partner, i zrealizujcie je jako spokojny finał rundy.","Draw a card from each deck, arrange them in an order your partner chooses, and complete them as a calm end to the round.")
  )),
  PdfGame("zwiaz-wyscig","Zwiąż Mnie: Wyścig Kart","Tie Me: Card Race",PdfMechanic.DUEL,3,listOf(
   BiCard("Zagraj kartę serc i ogłoś, czy to blef; jeśli partner nie kontruje, zawiąż mu wstążkę na nadgarstku jako znak prowadzenia, tylko za jego zgodą.","Play a heart card and declare whether it is a bluff; if your partner does not counter, tie a ribbon around their wrist as a sign of the lead, only with their consent."),
   BiCard("Jeśli partner skontrował twoją kartę, oddaj mu jedno serce i zdejmij wstążkę, chyba że oboje chcecie, by została.","If your partner countered your card, give them one heart and remove the ribbon, unless you both want it to stay."),
   BiCard("Zagraj dwie karty naraz, lecz jedną możesz ukryć; partner zgaduje, która niesie prawdziwe serce.","Play two cards at once, but you may hide one; your partner guesses which one carries the real heart."),
   BiCard("Blefuj, twierdząc, że masz komplet serc; jeśli partner ci uwierzy, zyskujesz turę, a jeśli sprawdzi, tracisz serce.","Bluff by claiming you have a complete set of hearts; if your partner believes you, you gain a turn, and if they check, you lose a heart."),
   BiCard("Zawiąż wstążkę w kokardkę na własnym nadgarstku i zagraj kartę wyzwania, którą partner może przyjąć lub odrzucić słowem stop.","Tie the ribbon into a bow on your own wrist and play a challenge card that your partner may accept or reject with the word stop."),
   BiCard("Kontruj zagranie partnera kartą o tej samej wartości, a zwycięzca tej wymiany dobiera kartę z talii.","Counter your partner's play with a card of the same value, and the winner of this exchange draws a card from the deck."),
   BiCard("Gdy brakuje ci jednego serca do kompletu, możesz poprosić partnera o wymianę zamiast ryzykować blef.","When you need one heart to complete your set, you may ask your partner for a trade instead of risking a bluff."),
   BiCard("Zagraj kartę wstążki: partner wybiera, czy wstążka trafi na jego nadgarstek, na twój, czy zostanie na stole.","Play a ribbon card: your partner chooses whether the ribbon goes on their wrist, on yours, or stays on the table."),
   BiCard("Jeśli wygrasz trzy wymiany z rzędu, zbierz komplet serc i poproś partnera o wybranie nagrody z waszej ustalonej listy.","If you win three exchanges in a row, collect the complete set of hearts and ask your partner to choose a reward from your agreed list."),
   BiCard("Ukryj jedną kartę pod wstążką na stole; partner może ją odkryć tylko, jeśli odda serce albo poprawnie odgadnie jej kolor.","Hide one card under the ribbon on the table; your partner may reveal it only if they give up a heart or correctly guess its colour."),
   BiCard("Zagraj kartę pauzy i rozwiąż wstążkę, by pokazać, że wyścig można przerwać w każdej chwili bez utraty punktów.","Play a pause card and untie the ribbon to show that the race can be stopped at any moment without losing points."),
   BiCard("W ostatniej rundzie zagrajcie karty jednocześnie; kto ma więcej serc, rozwiązuje wstążkę i dziękuje partnerowi za grę.","In the final round, play your cards at the same time; whoever has more hearts unties the ribbon and thanks their partner for the game.")
  )),
  PdfGame("plansza-uslug","Plansza Usług","Board of Services",PdfMechanic.BOARD,3,listOf(
   BiCard("Stań na polu Herbaty i kup je za dwa serca, by w dowolnej turze poprosić partnera o ulubiony napój bezalkoholowy.","Land on the Tea space and buy it for two hearts so you can ask your partner for your favourite non-alcoholic drink on any turn."),
   BiCard("Pole Masażu Ramion kosztuje trzy serca; przed zakupem ustalcie, jak długo i z jaką siłą masaż będzie przyjemny.","The Shoulder Massage space costs three hearts; before buying it, agree how long the massage will last and how firm it should feel."),
   BiCard("Jeśli staniesz na polu partnera, zapłać mu jedno serce albo wykonaj drobną usługę, którą wybierze z listy.","If you land on your partner's space, pay them one heart or perform a small service they choose from the list."),
   BiCard("Kup pole Wyboru Filmu za dwa serca i wybierzcie razem tytuł, przy którym oboje czujecie się dobrze.","Buy the Film Choice space for two hearts and together choose a title you both feel good about."),
   BiCard("Pole Porządku pozwala zamienić trzy serca na dziesięć minut wspólnego sprzątania przy ulubionej muzyce.","The Tidying space lets you trade three hearts for ten minutes of tidying together to your favourite music."),
   BiCard("Gdy kupujesz pole Śniadania, partner decyduje o menu w ramach waszego budżetu i gustów.","When you buy the Breakfast space, your partner decides the menu within your budget and tastes."),
   BiCard("Stań na polu Odpoczynku i nie kupuj nic w tej turze; zamiast tego oddaj partnerowi jedno serce w podziękowaniu.","Land on the Rest space and buy nothing this turn; instead, give your partner one heart as a thank-you."),
   BiCard("Pole Listu kosztuje jedno serce i zobowiązuje właściciela do napisania krótkiej, miłej wiadomości następnego dnia.","The Letter space costs one heart and obliges its owner to write a short, kind message the next day."),
   BiCard("Możesz sprzedać partnerowi jedno ze swoich pól za cenę, którą wspólnie negocjujecie, bez presji na zgodę.","You may sell one of your spaces to your partner for a price you negotiate together, with no pressure to agree."),
   BiCard("Pole Spaceru daje właścicielowi prawo wyboru trasy, ale partner zawsze może zaproponować krótszą wersję.","The Walk space gives its owner the right to choose the route, but your partner may always suggest a shorter version."),
   BiCard("Jeśli masz pola w jednym kolorze, otrzymujesz bonusowe serce i wybierasz usługę, którą wykonasz dla partnera.","If you own spaces of one colour, you receive a bonus heart and choose a service you will do for your partner."),
   BiCard("Na polu Finału policzcie serca i pola, a potem wspólnie wybierzcie jedną usługę, którą zrealizujecie jeszcze dziś.","On the Final space, count your hearts and spaces, then together choose one service you will complete today.")
  )),
  PdfGame("kostki-negocjowane","Kostki Negocjowane","Negotiated Dice",PdfMechanic.DECK,3,listOf(
   BiCard("Przed rzutem ustalcie, czy pierwsza kostka oznacza gest, rozmowę czy wspólną czynność, a druga czas jej trwania.","Before rolling, agree whether the first die means a gesture, a conversation, or a shared activity, and the second means how long it lasts."),
   BiCard("Rzuć dwiema kostkami: wynik pierwszej wybiera czynność, a drugiej miejsce w domu, które oboje akceptujecie.","Roll two dice: the first result chooses the activity, and the second chooses a place at home that you both accept."),
   BiCard("Możesz przerzucić jedną kostkę raz, jeśli wcześniej powiesz partnerowi, dlaczego wynik ci nie odpowiada.","You may re-roll one die once if you first tell your partner why the result does not suit you."),
   BiCard("Jeśli wypadnie dublet, partner wybiera, czy powtarzacie poprzednią czynność, czy negocjujecie zupełnie nową.","If you roll doubles, your partner chooses whether you repeat the previous activity or negotiate a completely new one."),
   BiCard("Przed rzutem każde z was usuwa jedną opcję z listy czynności, bez konieczności tłumaczenia się.","Before rolling, each of you removes one option from the activity list, with no need to explain why."),
   BiCard("Wynik kostki czasu pomnóż przez dwie minuty, ale partner może skrócić czas słowem stop w każdej chwili.","Multiply the time die result by two minutes, but your partner may shorten the time with the word stop at any moment."),
   BiCard("Rzuć kostkami zakrytymi dłonią i pozwól partnerowi zgadnąć sumę; trafienie daje mu dodatkowe serce.","Roll the dice covered by your hand and let your partner guess the total; a correct guess earns them an extra heart."),
   BiCard("Jeśli suma oczek jest parzysta, wybierasz czynność; jeśli nieparzysta, partner wybiera miejsce.","If the total is even, you choose the activity; if it is odd, your partner chooses the place."),
   BiCard("Negocjujcie zakres przed rzutem: ustalcie najkrótszy i najdłuższy czas, na jaki oboje się zgadzacie.","Negotiate the range before rolling: agree on the shortest and longest time you both accept."),
   BiCard("Przerzuć obie kostki, oddając jedno serce, lecz nowy wynik możecie wspólnie zmodyfikować o jedno oczko.","Re-roll both dice by giving up one heart, but you may jointly adjust the new result by one pip."),
   BiCard("Gdy kostka czynności pokaże sześć, wymyślcie własną opcję zamiast korzystać z listy.","When the activity die shows six, invent your own option instead of using the list."),
   BiCard("Po trzech rzutach wybierzcie wynik, który podobał się wam najbardziej, i zrealizujcie go jako finał rundy.","After three rolls, choose the result you liked most and complete it as the end of the round.")
  )),
  PdfGame("saper-skarbow","Saper Skarbów","Treasure Sweeper",PdfMechanic.GRID,2,listOf(
   BiCard("Odkryj pole w rogu siatki; jeśli jest bezpieczne, zdobądź serce i wskazówkę o sąsiednich minach.","Reveal a corner square of the grid; if it is safe, earn a heart and a clue about neighbouring mines."),
   BiCard("Postaw flagę na polu, które podejrzewasz o minę, i wyjaśnij partnerowi, skąd bierze się twoje przeczucie.","Place a flag on a square you suspect hides a mine and explain to your partner where your hunch comes from."),
   BiCard("Jeśli odkryjesz minę, wykonaj łagodne zadanie, na przykład powiedz partnerowi komplement, i graj dalej.","If you reveal a mine, complete a gentle task, such as giving your partner a compliment, and keep playing."),
   BiCard("Liczba na odkrytym polu mówi, ile min je otacza; wspólnie zaznaczcie pola, które na pewno są bezpieczne.","The number on a revealed square tells how many mines surround it; together mark the squares that are definitely safe."),
   BiCard("Możesz poprosić partnera o jedną podpowiedź, oddając mu serce, zamiast zgadywać na ślepo.","You may ask your partner for one hint by giving them a heart instead of guessing blindly."),
   BiCard("Odkryj pole obok flagi tylko wtedy, gdy oboje zgadzacie się, że ryzyko jest tego warte.","Reveal a square next to a flag only when you both agree the risk is worth it."),
   BiCard("Skarb ukryty pod bezpiecznym polem daje dwa serca i prawo do wyboru następnego pola.","A treasure hidden under a safe square gives two hearts and the right to choose the next square."),
   BiCard("Jeśli mina wybuchnie łagodnie, zamieńcie się rolami: partner odkrywa następne trzy pola.","If a mine gently goes off, swap roles: your partner reveals the next three squares."),
   BiCard("Zdejmij flagę z pola, które okazało się bezpieczne, i odzyskaj serce za trafną korektę.","Remove a flag from a square that turned out to be safe and regain a heart for the correct adjustment."),
   BiCard("Gdy zostaje pięć pól, każde z was obstawia, gdzie kryje się ostatni skarb.","When five squares remain, each of you bets on where the last treasure is hidden."),
   BiCard("Odkrycie całego bezpiecznego rzędu pozwala pominąć jedno zadanie z miny bez kary.","Revealing an entire safe row lets you skip one mine task without penalty."),
   BiCard("Po oczyszczeniu siatki policzcie serca i flagi, a potem wybierzcie skarb, który zrealizujecie razem.","After clearing the grid, count your hearts and flags, then choose a treasure you will enjoy together.")
  )),
  PdfGame("arkana-kontrakcji","Arkana Kontrakcji","Arcana of Counters",PdfMechanic.DUEL,2,listOf(
   BiCard("Zagraj Arkanę Spokoju: partner nie może w tej turze zagrać Wyzwania, lecz dobiera kartę Akcji.","Play the Arcana of Calm: your partner cannot play a Challenge this turn, but draws an Action card."),
   BiCard("Karta Wyzwania każe partnerowi odpowiedzieć na pytanie; może ją skontrować Kartą Oddechu i pominąć bez kary.","A Challenge card asks your partner to answer a question; they may counter it with a Breathing card and skip without penalty."),
   BiCard("Zagraj Akcję Wymiany, by zamienić jedną kartę z ręki partnera na losową kartę z talii.","Play the Exchange Action to swap one card from your partner's hand for a random card from the deck."),
   BiCard("Karta Specjalna Lustra kopiuje efekt ostatniej karty partnera, jeśli oboje akceptujecie jej treść.","The Special Mirror card copies the effect of your partner's last card, if you both accept its content."),
   BiCard("Kontrakcja Ciszy kasuje zagranie partnera, ale kosztuje cię jedno serce i kończy twoją turę.","The Counter of Silence cancels your partner's play, but costs you one heart and ends your turn."),
   BiCard("Zagraj Arkanę Serca, by odzyskać serce za każdy komplement powiedziany w tej rundzie.","Play the Arcana of the Heart to regain a heart for every compliment given in this round."),
   BiCard("Wyzwanie Pamięci wymaga wymienienia trzech wspólnych dat; pomyłka oznacza jedynie dobranie karty.","The Memory Challenge requires naming three shared dates; a mistake simply means drawing a card."),
   BiCard("Akcja Przesunięcia pozwala przesunąć jedną kartę Specjalną z pola partnera na swoje pole.","The Shift Action lets you move one Special card from your partner's area to your own."),
   BiCard("Jeśli partner zagrywa Kontrakcję, możesz odpowiedzieć własną Kontrakcją i przywrócić pierwotny efekt.","If your partner plays a Counter, you may respond with your own Counter and restore the original effect."),
   BiCard("Karta Specjalna Pauzy zatrzymuje pojedynek na jedną turę, byście mogli ustalić granice dalszej gry.","The Special Pause card stops the duel for one turn so you can agree on the boundaries for the rest of the game."),
   BiCard("Zagraj Arkanę Zgody: następne Wyzwanie działa tylko, jeśli partner wyraźnie powie tak.","Play the Arcana of Consent: the next Challenge works only if your partner clearly says yes."),
   BiCard("Gdy talia się kończy, wygrywa osoba z większą liczbą serc, a przegrany wybiera spokojny gest na zakończenie.","When the deck runs out, the person with more hearts wins, and the loser chooses a calm gesture to finish.")
  )),
  PdfGame("kombinacje-scenariuszy","Kombinacje Scenariuszy","Scenario Combinations",PdfMechanic.DECK,2,listOf(
   BiCard("Wylosuj element Kto i zamień go, jeśli scenariusz ma być wykonywany wspólnie zamiast przez jedną osobę.","Draw the Who element and replace it if the scenario should be done together instead of by one person."),
   BiCard("Karta zmienia element Gdzie na miejsce w domu, które partner uzna za najwygodniejsze.","This card changes the Where element to a place at home that your partner finds most comfortable."),
   BiCard("Dobierz element Co i połącz go z obecnym scenariuszem, tworząc krótką scenkę z początkiem i końcem.","Draw the What element and combine it with the current scenario to create a short scene with a beginning and an end."),
   BiCard("Zamień element Jak Długo na połowę czasu, jeśli oboje wolicie krótszą wersję scenariusza.","Replace the How Long element with half the time if you both prefer a shorter version of the scenario."),
   BiCard("Wylosuj dwa elementy Co i pozwól partnerowi odrzucić jeden bez podawania powodu.","Draw two What elements and let your partner discard one without giving a reason."),
   BiCard("Karta każe zamienić się elementami Kto, tak by role w scenariuszu odwróciły się na jedną rundę.","This card swaps the Who elements so the roles in the scenario are reversed for one round."),
   BiCard("Dobierz element Gdzie z talii miejsc zewnętrznych i zaplanuj scenariusz na najbliższy spacer.","Draw the Where element from the outdoor places deck and plan the scenario for your next walk."),
   BiCard("Połącz obecne Co z nowym Jak Długo i sprawdźcie, czy scenariusz nadal brzmi przyjemnie dla obojga.","Combine the current What with a new How Long and check whether the scenario still sounds enjoyable for both of you."),
   BiCard("Wylosuj element Kto oznaczony jako oboje i wymyślcie scenariusz, w którym nikt nie jest widzem.","Draw the Who element marked as both of you and invent a scenario in which neither person is just watching."),
   BiCard("Zamień jeden dowolny element kombinacji, płacąc sercem, i wyjaśnij, co dzięki temu zyskujecie.","Replace any one element of the combination by paying a heart, and explain what you gain from the change."),
   BiCard("Karta losuje element Co z kategorii rozmów, więc scenariusz zamienia się w spokojną wymianę historii.","This card draws the What element from the conversation category, so the scenario becomes a calm exchange of stories."),
   BiCard("Ułóżcie finałową kombinację z ulubionych elementów całej gry i zapiszcie ją jako pomysł na inny wieczór.","Build the final combination from your favourite elements of the whole game and save it as an idea for another evening.")
  )),
  PdfGame("ekonomia-wyzwan","Ekonomia Wyzwań","Challenge Economy",PdfMechanic.BOARD,2,listOf(
   BiCard("Masz budżet dziesięciu serc; kup jedno wyzwanie rozmowy za trzy serca i zostaw resztę na aukcję gestów.","You have a budget of ten hearts; buy one conversation challenge for three hearts and keep the rest for the gesture auction."),
   BiCard("Zainwestuj dwa serca w wyzwanie partnera; jeśli je ukończy, oboje odzyskujecie po jednym sercu.","Invest two hearts in your partner's challenge; if they complete it, you both regain one heart each."),
   BiCard("Na aukcji gestów licytujcie sercami o to, kto wybierze muzykę na następną rundę.","At the gesture auction, bid hearts for who chooses the music for the next round."),
   BiCard("Kup wyzwanie za cenę promocyjną, ale tylko jeśli partner zgadza się na jego treść przed zakupem.","Buy a challenge at a promotional price, but only if your partner agrees to its content before the purchase."),
   BiCard("Jeśli twój budżet spadnie do zera, bankructwo oznacza, że robisz partnerowi herbatę i dostajesz pięć serc na start.","If your budget falls to zero, bankruptcy means you make your partner tea and receive five hearts to restart."),
   BiCard("Sprzedaj partnerowi nieużyte wyzwanie za cenę niższą od zakupu, jeśli oboje uznacie to za uczciwe.","Sell an unused challenge to your partner for less than its purchase price if you both consider it fair."),
   BiCard("Pole Inwestycji podwaja serca włożone w wyzwanie, które wykonacie razem zamiast osobno.","The Investment space doubles the hearts put into a challenge you complete together instead of separately."),
   BiCard("Przelicytuj partnera o kartę gestu, lecz możesz wycofać się z licytacji słowem stop bez straty serc.","Outbid your partner for a gesture card, but you may withdraw from the auction with the word stop without losing hearts."),
   BiCard("Kup ubezpieczenie za jedno serce, by pominąć jedno wyzwanie w przyszłości bez kary.","Buy insurance for one heart so you can skip one challenge in the future without penalty."),
   BiCard("Wspólny fundusz rośnie o serce za każde ukończone wyzwanie; wydajcie go na finałową nagrodę.","The shared fund grows by one heart for every completed challenge; spend it on a final reward."),
   BiCard("Ceny wyzwań rosną o jedno serce w każdej rundzie, więc zdecydujcie, czy kupować teraz, czy oszczędzać.","Challenge prices rise by one heart each round, so decide whether to buy now or save."),
   BiCard("Na końcu gry osoba z większym budżetem wybiera nagrodę, lecz druga osoba zatwierdza jej ostateczny kształt.","At the end of the game, the person with the larger budget chooses the reward, but the other person approves its final form.")
  )),
  PdfGame("plansza-wieczoru","Plansza Wieczoru","Evening Board",PdfMechanic.BOARD,2,listOf(
   BiCard("Wybierz tempo łagodne i przesuń pionek o dwa pola, zatrzymując się na rozmowie przy świetle lampy.","Choose the gentle pace and move your pawn two spaces, stopping for a conversation by lamplight."),
   BiCard("Pole odważniejsze wymaga najpierw zapytania partnera, czy chce tam wejść, czy woli trasę łagodną.","A bolder space first requires asking your partner whether they want to enter it or prefer the gentle route."),
   BiCard("Stań na polu Wspomnienia i opowiedz o wieczorze, który chciałbyś przeżyć jeszcze raz.","Land on the Memory space and talk about an evening you would like to experience again."),
   BiCard("Ruletka finału losuje między wspólnym deserem, spacerem a wyborem filmu na zakończenie planszy.","The final roulette chooses between a shared dessert, a walk, and picking a film to end the board."),
   BiCard("Jeśli pionki spotkają się na jednym polu, zdobywacie wspólne serce i dobieracie kartę gestu.","If your pawns meet on the same space, you earn a shared heart and draw a gesture card."),
   BiCard("Pole Tempa pozwala zamienić trasę łagodną na odważniejszą albo odwrotnie, bez utraty punktów.","The Pace space lets you switch from the gentle route to the bolder one or back, without losing points."),
   BiCard("Przesuń się na pole Ciszy i przez minutę słuchajcie razem ulubionego utworu bez rozmowy.","Move to the Silence space and listen to a favourite track together for one minute without talking."),
   BiCard("Na polu Planu zapiszcie jeden pomysł na przyszły wieczór i włóżcie go do koperty na później.","On the Plan space, write down one idea for a future evening and put it in an envelope for later."),
   BiCard("Gdy zbliżasz się do mety, partner może dołączyć do twojego pionka, byście kończyli planszę razem.","When you approach the finish, your partner may join your pawn so you finish the board together."),
   BiCard("Pole Niespodzianki odkrywa kartę, którą możecie przyjąć, odłożyć albo pominąć bez kary.","The Surprise space reveals a card that you may accept, postpone, or skip without penalty."),
   BiCard("Wybierz pole odważniejsze tylko za wyraźną zgodą partnera; w przeciwnym razie zostań na trasie łagodnej.","Choose a bolder space only with your partner's clear consent; otherwise, stay on the gentle route."),
   BiCard("Na mecie zakręćcie ruletką finału i zrealizujcie wylosowane zakończenie w tempie, które wam odpowiada.","At the finish, spin the final roulette and complete the drawn ending at a pace that suits you both.")
  )),
  PdfGame("list-dedukcji","List Dedukcji","Letter of Deduction",PdfMechanic.DUEL,1,listOf(
   BiCard("Ukryj kartę z liczbą od jednego do dziesięciu; partner pyta, czy jest wyższa niż pięć, a ty odpowiadasz tylko tak lub nie.","Hide a card with a number from one to ten; your partner asks whether it is higher than five, and you answer only yes or no."),
   BiCard("Zadaj pytanie tak lub nie o kolor ukrytej karty, zanim zgadniesz jej wartość.","Ask a yes-or-no question about the colour of the hidden card before guessing its value."),
   BiCard("Blefuj, mówiąc wyżej, choć twoja liczba jest niska; partner może cię sprawdzić, oddając serce.","Bluff by saying higher even though your number is low; your partner may check you by giving up a heart."),
   BiCard("Podpowiedź wyżej lub niżej kosztuje jedno serce, ale zawęża zakres zgadywania o połowę.","A higher-or-lower hint costs one heart but narrows the guessing range by half."),
   BiCard("Napisz na kartce trzy możliwe liczby i skreślaj je po każdej odpowiedzi partnera.","Write three possible numbers on a note and cross them out after each of your partner's answers."),
   BiCard("Jeśli zgadniesz ukrytą kartę w trzech próbach, zdobądź dwa serca i wybierz temat następnej rundy.","If you guess the hidden card within three attempts, earn two hearts and choose the topic of the next round."),
   BiCard("Partner może zadać jedno pytanie osobiste zamiast pytania o kartę, a ty możesz je pominąć bez kary.","Your partner may ask one personal question instead of a question about the card, and you may skip it without penalty."),
   BiCard("Zamień ukrytą liczbę po drugiej podpowiedzi, lecz przyznaj się do zamiany na końcu rundy.","Swap the hidden number after the second hint, but admit to the swap at the end of the round."),
   BiCard("Zgaduj, czy ukryta karta jest parzysta, a poprawna odpowiedź daje ci prawo do pytania bonusowego.","Guess whether the hidden card is even, and a correct answer gives you the right to a bonus question."),
   BiCard("Blef partnera możesz wykryć, pytając o tę samą liczbę na dwa różne sposoby.","You can detect your partner's bluff by asking about the same number in two different ways."),
   BiCard("Gdy zakres zawęzi się do dwóch liczb, obstaw jedną sercem albo poproś o ostatnią podpowiedź.","When the range narrows to two numbers, bet a heart on one or ask for a final hint."),
   BiCard("Po odkryciu karty napiszcie krótki list z tym, czego dowiedzieliście się o sobie podczas dedukcji.","After revealing the card, write a short letter about what you learned about each other during the deduction.")
  )),
  PdfGame("duet-slow-siatka","Duet Słów: Siatka","Word Duet: Grid",PdfMechanic.MINI,1,listOf(
   BiCard("Na siatce znajdźcie na zmianę trzy słowa związane z Waszym pierwszym spotkaniem; każde trafne słowo dodaje serce do wspólnego wyniku.","On the grid, take turns finding three words linked to your first meeting; each correct word adds a heart to your shared score."),
   BiCard("Ułóż słowo dłuższe niż sześć liter i powiedz, dlaczego pasuje do partnera; partner może je przyjąć albo poprosić o inne, bez utraty punktów.","Form a word longer than six letters and say why it fits your partner; your partner may accept it or ask for another, with no points lost."),
   BiCard("W tej rundzie używacie tylko liter z krawędzi siatki — kto pierwszy znajdzie słowo o miejscu, które chcecie razem odwiedzić, zdobywa bonus.","In this round, use only letters from the edge of the grid — whoever first finds a word for a place you want to visit together earns a bonus."),
   BiCard("Połączcie dwa krótkie słowa w jedno dłuższe, przesuwając palcem po sąsiednich literach; wspólna próba liczy się bardziej niż szybkość.","Join two short words into one longer word by sliding across neighbouring letters; trying together counts more than speed."),
   BiCard("Znajdź słowo, które opisuje dzisiejszy nastrój partnera, a partner zgaduje, dlaczego je wybrałeś; trafna odpowiedź to dwa serca.","Find a word that describes your partner's mood today, and let your partner guess why you chose it; a correct guess earns two hearts."),
   BiCard("Siatka kryje nazwę potrawy — ułóżcie ją wspólnie, dokładając po jednej literze, i zaplanujcie, kiedy ją razem przygotujecie.","The grid hides the name of a dish — build it together one letter at a time, and plan when you will prepare it together."),
   BiCard("Każde z Was szuka słowa zaczynającego się na tę samą literę; jeśli słowa do siebie pasują jak para, dostajecie premię za duet.","Each of you looks for a word starting with the same letter; if the words match like a pair, you earn a duet bonus."),
   BiCard("Wykorzystaj literę w centrum siatki w trzech różnych słowach; partner dopisuje do każdego krótkie wspomnienie, które mu się z nim kojarzy.","Use the letter in the centre of the grid in three different words; your partner adds a short memory linked to each one."),
   BiCard("Ułóż najdłuższe możliwe słowo o Waszej relacji — jeśli partner uzna je za trafne, bonus podwaja wspólny wynik rundy.","Form the longest possible word about your relationship — if your partner finds it fitting, the bonus doubles your shared round score."),
   BiCard("Znajdźcie słowo ukryte po skosie; możecie pominąć tę kartę bez kary, jeśli siatka nie układa się po Waszej myśli.","Find a word hidden diagonally; you may skip this card without penalty if the grid is not working in your favour."),
   BiCard("Na zmianę dokładajcie litery do jednego słowa, aż powstanie nazwa wymarzonego weekendu; przerwanie w dobrym momencie też daje punkt.","Take turns adding letters to a single word until it becomes the name of a dream weekend; stopping at the right moment also earns a point."),
   BiCard("Ostatnia runda: zbierzcie z siatki pięć słów tworzących mini-historię Was dwojga i przeczytajcie ją sobie na głos.","Final round: collect five words from the grid that form a mini-story about the two of you and read it aloud to each other.")
  )),
  PdfGame("sceny-zwiazku","Sceny Związku","Relationship Scenes",PdfMechanic.STORY,1,listOf(
   BiCard("Fikcyjna para gubi się w nowym mieście; wybierzcie dialog, który buduje zaufanie, zamiast szukać winnego — statystyka zaufania rośnie o dwa.","A fictional couple gets lost in a new city; choose dialogue that builds trust instead of looking for someone to blame — the trust stat rises by two."),
   BiCard("Bohaterowie dostają zaproszenie na dwie imprezy tego samego wieczoru; negocjujcie w ich imieniu kompromis i sprawdźcie konsekwencje dla uroku.","The characters receive invitations to two parties on the same evening; negotiate a compromise for them and see the consequences for charm."),
   BiCard("W scenie porannej kawy jedno z bohaterów jest ciche; wybierzcie kwestię, która delikatnie pyta o powód, nie naciskając na odpowiedź.","In a morning coffee scene, one character is quiet; choose a line that gently asks why without pressing for an answer."),
   BiCard("Para w opowieści planuje niespodziankę, ale budżet jest mały; zdecydujcie, czy liczy się gest, czy rozmach, i obserwujcie reakcję drugiej postaci.","The couple in the story plans a surprise, but the budget is small; decide whether the gesture or the scale matters, and watch the other character's reaction."),
   BiCard("Bohaterowie sprzeczają się o bałagan w kuchni; wybierzcie zakończenie sceny, w którym oboje biorą część odpowiedzialności.","The characters argue about a messy kitchen; choose a scene ending in which both take part of the responsibility."),
   BiCard("Na dworcu fikcyjna para ma dziesięć minut do odjazdu pociągu; wybierzcie dialog pożegnania, który zostawia ciepłe wspomnienie.","At the station, the fictional couple has ten minutes before the train leaves; choose farewell dialogue that leaves a warm memory."),
   BiCard("Jedna postać chce zmienić pracę, druga się boi; poprowadźcie rozmowę tak, by obie strony poczuły się wysłuchane, zanim zapadnie decyzja.","One character wants to change jobs, the other is afraid; lead the conversation so both sides feel heard before any decision is made."),
   BiCard("W scenie tańca na weselu znajomych bohaterowie mylą kroki; wybierzcie reakcję pełną humoru, która podnosi urok całej pary.","In a dance scene at friends' wedding, the characters mix up the steps; choose a humorous reaction that raises the couple's charm."),
   BiCard("Bohaterowie odkrywają starą fotografię; zdecydujcie, jaką historię o niej opowiedzą, i sprawdźcie, czy zaufanie rośnie, czy maleje.","The characters discover an old photograph; decide what story they will tell about it, and see whether trust rises or falls."),
   BiCard("Para z opowieści ustala granice dotyczące czasu z rodziną; wybierzcie kwestię, która mówi „stop” uprzejmie, ale stanowczo.","The story couple sets boundaries around time with family; choose a line that says “stop” politely but firmly."),
   BiCard("W deszczowy wieczór bohaterom psuje się plan wyjścia; wymyślcie w dialogu plan B w domu i oceńcie, czy scena kończy się uśmiechem.","On a rainy evening, the characters' outing plan falls through; invent a plan B at home in the dialogue and see whether the scene ends with a smile."),
   BiCard("Finałowa scena: fikcyjna para pisze list do siebie za rok; wybierzcie ostatnie zdanie, które najlepiej podsumuje Wasze wybory z całej historii.","Final scene: the fictional couple writes a letter to themselves in a year; choose the last sentence that best sums up your choices throughout the story.")
  )),
  PdfGame("synchronizacja-dwojga","Synchronizacja Dwojga","Sync for Two",PdfMechanic.MINI,1,listOf(
   BiCard("Na sygnał stuknijcie w ekran dokładnie w tym samym momencie; trzy zgodne tapnięcia z rzędu otwierają następny poziom.","On the signal, tap the screen at exactly the same moment; three matching taps in a row unlock the next level."),
   BiCard("Powtórzcie sekwencję czterech dźwięków, stukając na zmianę, ale ostatni dźwięk wykonajcie razem.","Repeat a sequence of four sounds by tapping in turns, but play the last sound together."),
   BiCard("Trzymajcie palce na ekranie i puśćcie je jednocześnie, gdy pasek osiągnie serce; zbyt wczesne puszczenie to tylko kolejna próba, bez kary.","Hold your fingers on the screen and release them together when the bar reaches the heart; releasing too early is just another try, with no penalty."),
   BiCard("Poziom lustrzany: jedno z Was rysuje prosty kształt, drugie odtwarza go w tym samym tempie po swojej stronie.","Mirror level: one of you draws a simple shape, the other recreates it at the same pace on their side."),
   BiCard("Liczcie w myślach do pięciu i klaśnijcie razem; jeśli się nie uda, śmiejcie się i spróbujcie w wolniejszym rytmie.","Count to five in your heads and clap together; if it does not work, laugh and try at a slower rhythm."),
   BiCard("Sekwencja rośnie: powtarzajcie układ świateł, dokładając po jednym elemencie, aż dojdziecie do ośmiu.","The sequence grows: repeat the pattern of lights, adding one element at a time, until you reach eight."),
   BiCard("Na zmianę stukajcie w rytm ulubionej piosenki, a na refrenie połączcie rytmy w jeden wspólny.","Take turns tapping to the rhythm of a favourite song, and at the chorus merge your rhythms into one shared beat."),
   BiCard("Zamknijcie oczy i podnieście rękę, gdy uznacie, że minęło dziesięć sekund; im bliżej siebie, tym więcej serc.","Close your eyes and raise your hand when you think ten seconds have passed; the closer you are, the more hearts you earn."),
   BiCard("Poziom ciszy: bez słów ustalcie gestem, kiedy stuknąć, i wykonajcie trzy wspólne tapnięcia w równych odstępach.","Silent level: without words, agree by gesture when to tap, and make three shared taps at even intervals."),
   BiCard("Jedno z Was nadaje tempo mruganiem, drugie stukając; zamieńcie się rolami i utrzymajcie synchronizację przez całą rundę.","One of you sets the tempo by blinking, the other by tapping; swap roles and stay in sync for the whole round."),
   BiCard("Jeśli rytm Was męczy, powiedzcie „stop” i przejdźcie do spokojniejszego poziomu — zgoda na przerwę też jest synchronizacją.","If the rhythm tires you, say “stop” and move to a calmer level — agreeing on a break is also synchronisation."),
   BiCard("Finał: wykonajcie sekwencję dziesięciu ruchów bezbłędnie razem, a gra przyzna Wam tytuł Duetu w Rytmie.","Finale: perform a sequence of ten moves together without a mistake, and the game will award you the title of Duet in Rhythm.")
  )),
  PdfGame("farma-we-dwoje","Farma we Dwoje","Farm for Two",PdfMechanic.MINI,1,listOf(
   BiCard("Na pierwszej działce sadzicie truskawki; zdecydujcie razem, kto podlewa rano, a kto wieczorem, by plon rósł równomiernie.","On the first plot you plant strawberries; decide together who waters in the morning and who in the evening so the crop grows evenly."),
   BiCard("Nadchodzi wiosenny deszcz — wybierzcie, które grządki osłonić, a które zostawić deszczowi, i zbierzcie bonus za trafną decyzję.","Spring rain is coming — choose which beds to cover and which to leave to the rain, and collect a bonus for a good decision."),
   BiCard("Pszczoły odwiedziły Wasze kwiaty; posadźcie obok zioła, które partner lubi najbardziej, by zwiększyć wspólny plon.","Bees have visited your flowers; plant the herbs your partner likes most beside them to increase your shared harvest."),
   BiCard("Letnia susza: macie ograniczoną wodę, więc negocjujcie, które uprawy ratujecie najpierw — zgoda obojga daje dodatkowe serca.","Summer drought: you have limited water, so negotiate which crops to save first — agreement from both of you earns extra hearts."),
   BiCard("Na targu wymieniacie nadwyżkę jabłek; wybierzcie, czy wziąć nasiona dyni, czy sadzonki róż na romantyczny zakątek.","At the market you trade your surplus apples; choose whether to take pumpkin seeds or rose seedlings for a romantic corner."),
   BiCard("Jesienią zbieracie plony z trzech działek; każde zebrane warzywo to punkt, a wspólne noszenie kosza podwaja wynik.","In autumn you harvest from three plots; each vegetable gathered is a point, and carrying the basket together doubles the score."),
   BiCard("Kret przekopał ścieżkę między grządkami; naprawcie ją razem, układając kamienie w kształt serca.","A mole has dug a path between the beds; repair it together by arranging stones in the shape of a heart."),
   BiCard("Zimą działki odpoczywają — zaplanujcie na papierze wiosenny ogród i zaznaczcie miejsce na ławkę tylko dla Was dwojga.","In winter the plots rest — plan the spring garden on paper and mark a spot for a bench just for the two of you."),
   BiCard("Sąsiad oferuje sadzonki pomidorów w zamian za pomoc przy płocie; zdecydujcie wspólnie, czy przyjmujecie propozycję.","A neighbour offers tomato seedlings in exchange for help with a fence; decide together whether to accept the offer."),
   BiCard("Na działce wyrosła niespodziewana dynia; możecie ją zostawić do zbiorów albo pominąć zdarzenie bez kary, jeśli wolicie inne uprawy.","An unexpected pumpkin has grown on the plot; you may leave it until harvest or skip the event without penalty if you prefer other crops."),
   BiCard("Podlejcie kwiaty w rytmie: jedno nalewa wodę, drugie trzyma konewkę — synchronizacja daje bonus do kwitnienia.","Water the flowers in rhythm: one pours the water, the other holds the watering can — synchronisation gives a blooming bonus."),
   BiCard("Wielkie zbiory: policzcie wspólny plon sezonu i wybierzcie jedno danie, które ugotujecie z niego na kolację we dwoje.","The big harvest: count your shared yield for the season and choose one dish you will cook from it for a dinner for two.")
  )),
  PdfGame("pytanie-codziennie","Pytanie Codziennie","Daily Question",PdfMechanic.DAILY,1,listOf(
   BiCard("Dzisiejsze pytanie: jaka drobna rzecz, którą partner robi codziennie, sprawia Ci najwięcej radości? Odpowiedzcie osobno i porównajcie wieczorem.","Today's question: what small thing your partner does every day brings you the most joy? Answer separately and compare in the evening."),
   BiCard("Gdybyście mieli jeden wolny dzień bez planów, jak każde z Was chciałoby go spędzić razem? Zapiszcie odpowiedzi przed rozmową.","If you had one free day with no plans, how would each of you like to spend it together? Write your answers before talking."),
   BiCard("Które wspomnienie z ostatniego miesiąca chcielibyście przeżyć jeszcze raz i dlaczego właśnie to?","Which memory from the past month would you like to live again, and why that one in particular?"),
   BiCard("Co pomaga Ci poczuć się wysłuchanym, gdy masz trudny dzień? Partner odpowiada, jak stara się to okazywać.","What helps you feel heard when you have a hard day? Your partner answers how they try to show it."),
   BiCard("Jaką nową umiejętność chcielibyście zdobyć razem w tym roku, choćby zupełnie dla zabawy?","What new skill would you like to learn together this year, even if just for fun?"),
   BiCard("Które miejsce w Waszym domu lub okolicy kojarzy Ci się najbardziej z spokojem we dwoje?","Which place in your home or neighbourhood do you associate most with calm time together?"),
   BiCard("Za co z ostatniego tygodnia jesteś partnerowi wdzięczny, choć jeszcze tego nie powiedziałeś na głos?","What from the past week are you grateful to your partner for, even though you have not said it aloud yet?"),
   BiCard("Jeśli jedno pytanie możesz pominąć bez kary, to właśnie to: o czym marzyłeś jako dziecko i czy coś z tego zostało do dziś?","If you may skip one question without penalty, it is this one: what did you dream about as a child, and has any of it stayed with you?"),
   BiCard("Jaki komplement od partnera zapamiętałeś najdłużej i co sprawiło, że tak zapadł w pamięć?","Which compliment from your partner have you remembered longest, and what made it stick in your memory?"),
   BiCard("Jak wyglądałby dla Ciebie idealny spokojny wieczór we dwoje, krok po kroku?","What would an ideal calm evening together look like for you, step by step?"),
   BiCard("Która cecha partnera najbardziej Cię inspiruje, by samemu stawać się lepszą wersją siebie?","Which of your partner's qualities inspires you most to become a better version of yourself?"),
   BiCard("Podtrzymajcie serię dni: co chcielibyście, aby zmieniło się w Waszej codzienności na lepsze w najbliższym miesiącu?","Keep your day streak going: what would you like to change for the better in your everyday life over the next month?")
  )),
  PdfGame("jezyki-milosci","Języki Miłości: Zadania","Love Languages: Tasks",PdfMechanic.DAILY,1,listOf(
   BiCard("Język słów: napisz partnerowi krótką wiadomość, w której doceniasz jedną konkretną rzecz z dzisiejszego dnia.","Words of affirmation: write your partner a short message appreciating one specific thing from today."),
   BiCard("Język czasu: odłóżcie telefony na kwadrans i porozmawiajcie o czymś, co nie dotyczy obowiązków ani zakupów.","Quality time: put your phones away for fifteen minutes and talk about something unrelated to chores or shopping."),
   BiCard("Język prezentów: przygotuj drobiazg znaleziony w domu — rysunek, karteczkę albo ulubioną przekąskę partnera.","Receiving gifts: prepare a small thing found at home — a drawing, a note, or your partner's favourite snack."),
   BiCard("Język pomocy: przejmij dziś jedno zadanie partnera, wcześniej pytając, które naprawdę odciąży jego dzień.","Acts of service: take over one of your partner's tasks today, asking first which one would truly lighten their day."),
   BiCard("Język dotyku: zapytaj, czy partner ma ochotę na przytulenie lub trzymanie się za ręce podczas spaceru, i uszanuj odpowiedź.","Physical touch: ask whether your partner would like a hug or to hold hands during a walk, and respect the answer."),
   BiCard("Odkrywajcie: każde z Was układa pięć języków miłości od najważniejszego do najmniej ważnego i porównujecie listy wieczorem.","Discover: each of you ranks the five love languages from most to least important and you compare lists in the evening."),
   BiCard("Język słów, poziom drugi: powiedz partnerowi, z czego jesteś dumny, gdy patrzysz na jego ostatni miesiąc.","Words of affirmation, level two: tell your partner what makes you proud when you look at their past month."),
   BiCard("Język czasu: wybierzcie wspólnie piosenkę i posłuchajcie jej w całości, bez przewijania i bez innych ekranów.","Quality time: choose a song together and listen to it in full, without skipping and without other screens."),
   BiCard("Język pomocy: przygotuj partnerowi ciepły napój dokładnie tak, jak lubi, pytając wcześniej o szczegóły.","Acts of service: make your partner a warm drink exactly as they like it, asking about the details first."),
   BiCard("Możecie pominąć zadanie bez kary i wybrać język, który dziś bardziej Wam odpowiada — zgoda obojga jest ważniejsza niż seria.","You may skip the task without penalty and choose the language that suits you better today — mutual agreement matters more than the streak."),
   BiCard("Język prezentów: schowaj małą karteczkę z miłym zdaniem tam, gdzie partner znajdzie ją jutro rano.","Receiving gifts: hide a small note with a kind sentence where your partner will find it tomorrow morning."),
   BiCard("Podsumowanie tygodnia: wskażcie, który język miłości partner okazywał najczęściej, i podziękujcie sobie za te gesty.","Week in review: point out which love language your partner showed most often, and thank each other for those gestures.")
  )),
  PdfGame("podwojna-zgoda","Podwójna Zgoda","Double Consent",PdfMechanic.SWIPE,3,listOf(
   BiCard("Propozycja: piknik o zachodzie słońca z ulubionymi przekąskami i kocem na trawie — oceń prywatnie: tak, może czy nie.","Proposal: a picnic at sunset with favourite snacks and a blanket on the grass — rate privately: yes, maybe or no."),
   BiCard("Propozycja: wspólna lekcja tańca dla początkujących w najbliższy weekend, bez presji na perfekcję.","Proposal: a shared dance lesson for beginners next weekend, with no pressure to be perfect."),
   BiCard("Propozycja: wieczór gier planszowych tylko we dwoje, z herbatą i telefonami w innym pokoju.","Proposal: a board game evening just for two, with tea and phones in another room."),
   BiCard("Propozycja: poranny spacer przed śniadaniem, trasą, której jeszcze razem nie przeszliście.","Proposal: a morning walk before breakfast, along a route you have not walked together yet."),
   BiCard("Propozycja: gotowanie nowej potrawy z przepisu wybranego losowo z książki kucharskiej.","Proposal: cooking a new dish from a recipe chosen at random from a cookbook."),
   BiCard("Propozycja: masaż dłoni z olejkiem, tylko jeśli oboje zaznaczycie „tak” — „może” oznacza rozmowę, nie zgodę.","Proposal: a hand massage with oil, only if you both mark “yes” — “maybe” means a conversation, not consent."),
   BiCard("Propozycja: wyjazd pociągiem do pobliskiego miasteczka na jeden dzień, bez sztywnego planu zwiedzania.","Proposal: a train trip to a nearby town for one day, without a rigid sightseeing plan."),
   BiCard("Propozycja: wspólne układanie puzzli z widokiem miejsca, które chcecie kiedyś odwiedzić.","Proposal: doing a jigsaw puzzle together showing a place you want to visit one day."),
   BiCard("Propozycja: wieczór wspomnień z przeglądaniem zdjęć i opowiadaniem historii, których jeszcze sobie nie opowiedzieliście.","Proposal: an evening of memories, looking through photos and telling stories you have not told each other yet."),
   BiCard("Propozycja: nauka kilku zwrotów w nowym języku i rozmowa nimi przez pięć minut dla zabawy.","Proposal: learning a few phrases in a new language and speaking them for five minutes for fun."),
   BiCard("Propozycja: obserwowanie gwiazd z dala od świateł miasta, z ciepłymi napojami w termosie.","Proposal: stargazing away from city lights, with warm drinks in a flask."),
   BiCard("Propozycja: dzień zamiany ról w drobiazgach — każde planuje małą niespodziankę dla drugiego w granicach, które wcześniej ustalicie.","Proposal: a day of swapping roles in small things — each plans a little surprise for the other within boundaries you agree on beforehand.")
  )),
  PdfGame("wyzwanie-asynchroniczne","Wyzwanie Asynchroniczne","Async Challenge",PdfMechanic.DAILY,2,listOf(
   BiCard("W ciągu dnia zrób zdjęcie czegoś w kolorze, który kojarzy Ci się z partnerem, i wyślij je z jednozdaniowym wyjaśnieniem.","During the day, take a photo of something in a colour you associate with your partner and send it with a one-sentence explanation."),
   BiCard("Zostaw partnerowi karteczkę z miłym zdaniem w miejscu, które odkryje dopiero wieczorem; dowód to zdjęcie karteczki przed schowaniem.","Leave your partner a note with a kind sentence somewhere they will only discover in the evening; the proof is a photo of the note before hiding it."),
   BiCard("Naucz się jednego nowego słowa w obcym języku i nagraj, jak wymawiasz je partnerowi w wiadomości głosowej.","Learn one new word in a foreign language and record yourself saying it to your partner in a voice message."),
   BiCard("Zrób dziesięć minut ruchu na świeżym powietrzu i wyślij zdjęcie widoku z trasy jako dowód wykonania.","Spend ten minutes moving outdoors and send a photo of the view from your route as proof of completion."),
   BiCard("Przygotuj playlistę trzech piosenek na wspólny wieczór i udostępnij ją partnerowi przed jego powrotem.","Prepare a playlist of three songs for an evening together and share it with your partner before they return."),
   BiCard("Uporządkuj jeden mały kącik w domu, który partner lubi, i zrób zdjęcie „po” — punkty za staranność, nie za rozmiar.","Tidy one small corner of the home that your partner likes and take an “after” photo — points for care, not for size."),
   BiCard("Napisz krótką listę trzech rzeczy, za które jesteś dziś wdzięczny, i wyślij ją partnerowi w południe.","Write a short list of three things you are grateful for today and send it to your partner at midday."),
   BiCard("Jeśli dzień jest zbyt intensywny, możesz pominąć wyzwanie bez kary i zachować serię, wysyłając partnerowi samo serce.","If the day is too intense, you may skip the challenge without penalty and keep your streak by simply sending your partner a heart."),
   BiCard("Znajdź w internecie przepis na deser, który chcecie wypróbować razem, i zapisz go do wspólnej listy.","Find a dessert recipe online that you want to try together and save it to your shared list."),
   BiCard("Zrób zdjęcie cienia, odbicia lub detalu architektury, który przypomina Ci wspólną podróż, i opisz go jednym zdaniem.","Take a photo of a shadow, a reflection or an architectural detail that reminds you of a trip together, and describe it in one sentence."),
   BiCard("Przećwicz komplement, który powiesz partnerowi wieczorem, i zapisz go w notatce jako dowód przygotowania.","Practise a compliment you will say to your partner in the evening and save it in a note as proof of preparation."),
   BiCard("Trofeum tygodnia: wykonaj trzy wyzwania z rzędu, a gra odblokuje odznakę „Duet na Odległość” dla Was obojga.","Trophy of the week: complete three challenges in a row and the game will unlock the “Duet at a Distance” badge for both of you.")
  )),
  PdfGame("miejsca-randek","Miejsca Randek","Date Places",PdfMechanic.SWIPE,2,listOf(
   BiCard("Ogród botaniczny w porze kwitnienia, z ławką w cieniu i czasem na niespieszny spacer — oceń prywatnie: tak, może czy nie.","A botanical garden in blooming season, with a bench in the shade and time for an unhurried walk — rate privately: yes, maybe or no."),
   BiCard("Mała księgarnia z kawiarnią, gdzie każde wybiera książkę dla drugiego na podstawie okładki.","A small bookshop with a café, where each of you chooses a book for the other based on its cover."),
   BiCard("Muzeum fotografii i rozmowa o tym, które zdjęcie najchętniej powiesilibyście w domu.","A photography museum and a conversation about which picture you would most like to hang at home."),
   BiCard("Targ lokalnych produktów rano, z zadaniem znalezienia składnika na wspólną kolację.","A local produce market in the morning, with the task of finding an ingredient for a shared dinner."),
   BiCard("Plaża lub brzeg jeziora poza sezonem, z termosem herbaty i kocem na piasku.","A beach or lakeshore out of season, with a flask of tea and a blanket on the sand."),
   BiCard("Warsztaty ceramiki, na których każde lepi kubek dla drugiego, nawet jeśli wyjdzie krzywy.","A pottery workshop where each of you makes a mug for the other, even if it comes out crooked."),
   BiCard("Kino studyjne i seans filmu, którego żadne z Was jeszcze nie widziało, a potem spacer i recenzje.","An arthouse cinema and a film neither of you has seen yet, followed by a walk and your reviews."),
   BiCard("Punkt widokowy o wschodzie słońca, z wczesną pobudką tylko jeśli oboje zaznaczycie „tak”.","A viewpoint at sunrise, with an early wake-up only if you both mark “yes”."),
   BiCard("Stara część miasta z mapą w ręku i szukaniem najstarszej kamienicy na trasie.","The old part of town with a map in hand, searching for the oldest tenement house on the route."),
   BiCard("Szklarnia lub palmiarnia zimą, gdy za oknem jest zimno, a w środku pachnie latem.","A greenhouse or palm house in winter, when it is cold outside and smells of summer inside."),
   BiCard("Mały koncert akustyczny w kameralnej sali, z miejscami blisko sceny.","A small acoustic concert in an intimate hall, with seats close to the stage."),
   BiCard("Własny balkon lub ogród urządzony jak kawiarnia: świece, muzyka i menu napisane odręcznie.","Your own balcony or garden arranged like a café: candles, music and a handwritten menu.")
  )),
  PdfGame("piec-minut","5 Minut Dziennie","5 Minutes a Day",PdfMechanic.DAILY,1,listOf(
   BiCard("Pięć minut: każde z Was wymienia trzy drobiazgi, które dziś sprawiły mu przyjemność, a partner zgaduje, który był najważniejszy.","Five minutes: each of you names three small things that gave you pleasure today, and your partner guesses which mattered most."),
   BiCard("Quiz relacji: zgadnijcie, jaka jest ulubiona pora roku partnera i dlaczego — punkt za trafienie, serce za dobre uzasadnienie.","Relationship quiz: guess your partner's favourite season and why — a point for guessing right, a heart for a good explanation."),
   BiCard("Ustawcie minutnik na pięć minut i wspólnie zaplanujcie jeden miły moment na jutro, bez telefonów w ręku.","Set a timer for five minutes and plan one pleasant moment for tomorrow together, without phones in hand."),
   BiCard("Każde pisze na kartce jedno zdanie zaczynające się od „Lubię, gdy my…” i wymieniacie się kartkami.","Each of you writes one sentence starting with “I like it when we…” on a card, and you swap cards."),
   BiCard("Pięć minut ciszy przy herbacie, trzymając się za ręce, jeśli oboje macie na to ochotę; „stop” kończy zadanie bez kary.","Five minutes of silence over tea, holding hands if you both feel like it; “stop” ends the task without penalty."),
   BiCard("Quiz: które danie partner zamówiłby w nowej restauracji? Odpowiedzcie jednocześnie na głos.","Quiz: which dish would your partner order in a new restaurant? Answer aloud at the same time."),
   BiCard("Wybierzcie jedną piosenkę i przez pięć minut opowiadajcie sobie, z czym Wam się kojarzy.","Choose one song and spend five minutes telling each other what it brings to mind."),
   BiCard("Każde z Was pokazuje zdjęcie z telefonu, które lubi, i w dwóch zdaniach opowiada jego historię.","Each of you shows a photo from your phone that you like and tells its story in two sentences."),
   BiCard("Pięć minut na listę: trzy miejsca w okolicy, które chcecie odwiedzić razem w tym miesiącu.","Five minutes for a list: three places nearby that you want to visit together this month."),
   BiCard("Quiz granic: każde nazywa jedną rzecz, która pomaga mu odpocząć po trudnym dniu, a partner powtarza ją własnymi słowami.","Boundaries quiz: each of you names one thing that helps you rest after a hard day, and your partner repeats it in their own words."),
   BiCard("Ułóżcie razem krótką rymowankę o Waszym dniu; nie musi być dobra, ma być Wasza.","Make up a short rhyme about your day together; it does not have to be good, it has to be yours."),
   BiCard("Podtrzymajcie codzienny nawyk: zakończcie pięć minut wspólnym zdaniem o tym, za co dziś dziękujecie sobie nawzajem.","Keep the daily habit going: finish the five minutes with a shared sentence about what you thank each other for today.")
  )),
  PdfGame("prywatna-os","Prywatna Oś Czasu","Private Timeline",PdfMechanic.DAILY,1,listOf(
   BiCard("Dopiszcie na osi czasu dzień, w którym po raz pierwszy naprawdę się rozśmieszyliście, i dodajcie jedno zdjęcie lub opis miejsca. Kto pamięta więcej szczegółów, zdobywa serce.","Add to your timeline the day you first truly made each other laugh, with one photo or a description of the place. Whoever remembers more details earns a heart."),
   BiCard("Wybierzcie datę z przeszłości i zapiszcie wpis „tego dnia rok temu” z perspektywy każdego z was. Jeśli któreś woli pominąć ten dzień, wybierzcie inny bez tłumaczenia.","Pick a date from the past and write an 'on this day a year ago' entry from each of your perspectives. If either of you prefers to skip that day, choose another without explaining."),
   BiCard("Dodajcie rocznicę, którą chcecie świętować tylko we dwoje, nawet jeśli to drobiazg jak pierwszy wspólny spacer. Ustawcie przypomnienie i dopiszcie, jak ma wyglądać ten dzień.","Add an anniversary you want to celebrate just the two of you, even if it is a small thing like your first walk together. Set a reminder and note how that day should look."),
   BiCard("Znajdźcie najstarsze wspólne zdjęcie w telefonie i umieśćcie je na osi z krótką notatką, co działo się tuż przed jego zrobieniem.","Find the oldest photo of you together on your phone and place it on the timeline with a short note about what happened just before it was taken."),
   BiCard("Wpiszcie na osi moment, gdy jedno z was wsparło drugie w trudnym dniu, nazywając konkretnie, co pomogło najbardziej. Osoba wspierana przyznaje serce, jeśli opis jest trafny.","Enter on the timeline a moment when one of you supported the other on a hard day, naming exactly what helped most. The supported person awards a heart if the description feels accurate."),
   BiCard("Stwórzcie wpis z przyszłości: za rok o tej porze chcielibyście pamiętać dzisiejszy wieczór jako... Dokończcie zdanie wspólnie i przypnijcie je do osi.","Create an entry from the future: a year from now, you would like to remember this evening as... Finish the sentence together and pin it to the timeline."),
   BiCard("Wybierzcie miesiąc, który był dla was przełomowy, i dodajcie trzy kamienie milowe z tego czasu. Możecie powiedzieć „stop” przy temacie, który nie jest na dziś.","Choose a month that was a turning point for you and add three milestones from that time. You may say 'stop' to any topic that is not for today."),
   BiCard("Dopiszcie miejsce, do którego chcecie wrócić, i oznaczcie je na osi jako plan z datą orientacyjną. Partner dopisuje jeden szczegół, który uczyni ten powrót wyjątkowym.","Add a place you want to return to and mark it on the timeline as a plan with a rough date. Your partner adds one detail that will make that return special."),
   BiCard("Zapiszcie wpis o piosence, zapachu lub smaku, który natychmiast przenosi was do wspólnego wspomnienia. Zgadnijcie nawzajem, które wspomnienie wybrała druga osoba — punkt za trafienie.","Write an entry about a song, scent, or taste that instantly takes you back to a shared memory. Guess each other's chosen memory — a point for a correct guess."),
   BiCard("Dodajcie na osi „małe zwycięstwo” z ostatniego tygodnia, które przeszło bez fanfar, a zasługuje na uwagę. Świętujcie je krótkim przytuleniem, jeśli oboje macie na to ochotę.","Add a 'small victory' from the past week to the timeline, one that passed without fanfare but deserves attention. Celebrate it with a brief hug if you both feel like it."),
   BiCard("Wybierzcie dzień, który pamiętacie zupełnie inaczej, i zapiszcie obie wersje obok siebie bez rozstrzygania, kto ma rację. Serce dostaje osoba, która lepiej opowie wersję partnera.","Pick a day you remember completely differently and write both versions side by side without deciding who is right. A heart goes to whoever retells their partner's version better."),
   BiCard("Zamknijcie oś dzisiejszą datą: każde z was dopisuje jedno zdanie wdzięczności za drugie. Przeczytajcie je na głos tylko, jeśli oboje wyrazicie na to zgodę.","Close the timeline with today's date: each of you adds one sentence of gratitude for the other. Read them aloud only if you both agree to it.")
  )),
  PdfGame("atlas-bliskosci","Atlas Bliskości","Atlas of Closeness",PdfMechanic.DECK,2,listOf(
   BiCard("Hasło atlasu: przytulenie od tyłu przy blacie kuchennym, tagi: codzienność, ciepło, poziom 1. Wypróbujcie przez 20 sekund albo omówcie, kiedy takie przytulenie jest mile widziane, a kiedy nie.","Atlas entry: a hug from behind at the kitchen counter, tags: everyday, warmth, level 1. Try it for 20 seconds or discuss when such a hug is welcome and when it is not."),
   BiCard("Hasło atlasu: masaż dłoni z kremem, tagi: dotyk, relaks, poziom 2. Wybierzcie dłoń, tempo i siłę nacisku, a słowo „stop” kończy masaż bez pytań.","Atlas entry: a hand massage with cream, tags: touch, relaxation, level 2. Choose the hand, pace, and pressure, and the word 'stop' ends the massage without questions."),
   BiCard("Hasło atlasu: rozmowa twarzą w twarz przy zgaszonym telewizorze, tagi: uwaga, słuchanie, poziom 1. Przez trzy minuty jedno mówi, drugie tylko słucha i potem streszcza.","Atlas entry: a face-to-face conversation with the TV off, tags: attention, listening, level 1. For three minutes one of you speaks while the other only listens and then summarises."),
   BiCard("Hasło atlasu: głaskanie włosów, tagi: czułość, spokój, poziom 2. Zapytajcie najpierw o zgodę i ustalcie, czy wolicie ciszę, czy rozmowę w trakcie.","Atlas entry: stroking hair, tags: tenderness, calm, level 2. Ask for consent first and agree whether you prefer silence or conversation during it."),
   BiCard("Hasło atlasu: wspólne oddychanie w tym samym rytmie, tagi: synchronizacja, oddech, poziom 1. Usiądźcie naprzeciw siebie na minutę i dopasujcie oddech bez dotyku.","Atlas entry: breathing together in the same rhythm, tags: synchronisation, breath, level 1. Sit facing each other for a minute and match your breathing without touching."),
   BiCard("Hasło atlasu: masaż barków po długim dniu, tagi: napięcie, ulga, poziom 3. Filtr intensywności wybiera osoba masowana i może go obniżyć w każdej chwili.","Atlas entry: a shoulder massage after a long day, tags: tension, relief, level 3. The person being massaged chooses the intensity filter and may lower it at any moment."),
   BiCard("Hasło atlasu: trzymanie się za ręce na spacerze, tagi: publiczne, lekkość, poziom 1. Omówcie, w jakich miejscach czujecie się z tym swobodnie, a w jakich wolicie iść obok siebie.","Atlas entry: holding hands on a walk, tags: public, lightness, level 1. Discuss where you feel comfortable with it and where you prefer to walk side by side."),
   BiCard("Hasło atlasu: szeptanie komplementu do ucha, tagi: słowa, bliskość, poziom 2. Komplement ma dotyczyć charakteru, nie wyglądu, a odbiorca ocenia go sercem lub prosi o inny.","Atlas entry: whispering a compliment into an ear, tags: words, closeness, level 2. The compliment should concern character, not appearance, and the receiver rates it with a heart or asks for a different one."),
   BiCard("Hasło atlasu: oparcie głowy na ramieniu partnera, tagi: zaufanie, odpoczynek, poziom 1. Zostańcie tak przez jedną piosenkę albo pomińcie hasło, jeśli dziś potrzebujecie więcej przestrzeni.","Atlas entry: resting your head on your partner's shoulder, tags: trust, rest, level 1. Stay like that for one song or skip the entry if you need more space today."),
   BiCard("Hasło atlasu: wspólne milczenie przy herbacie, tagi: obecność, cisza, poziom 1. Przez dwie minuty nie sięgajcie po telefony i zauważcie, czy cisza jest dla was wygodna.","Atlas entry: shared silence over tea, tags: presence, quiet, level 1. For two minutes do not reach for your phones and notice whether the silence feels comfortable."),
   BiCard("Hasło atlasu: delikatny masaż stóp po spacerze, tagi: troska, dotyk, poziom 3. Ustalcie granice przed startem: czas, miejsce i czy skarpety zostają.","Atlas entry: a gentle foot massage after a walk, tags: care, touch, level 3. Set the boundaries before you start: time, place, and whether socks stay on."),
   BiCard("Hasło atlasu: spojrzenie w oczy bez słów, tagi: kontakt wzrokowy, odwaga, poziom 2. Wytrzymajcie 30 sekund, a kto pierwszy się uśmiechnie, wybiera następne hasło z atlasu.","Atlas entry: looking into each other's eyes without words, tags: eye contact, courage, level 2. Hold it for 30 seconds, and whoever smiles first chooses the next atlas entry.")
  )),
  PdfGame("trening-umiejetnosci","Trening Jednej Umiejętności","One-Skill Training",PdfMechanic.DECK,2,listOf(
   BiCard("Wybierzcie jedną umiejętność na cały trening: masaż dłoni. Krok 1 — partner pokazuje na własnej dłoni, jaki nacisk lubi, a drugie powtarza ruch przez minutę.","Choose one skill for the whole training: hand massage. Step 1 — your partner shows on their own hand what pressure they like, and the other repeats the motion for a minute."),
   BiCard("Umiejętność: słuchanie bez przerywania. Poziom 1 — jedno opowiada o swoim dniu przez 90 sekund, drugie zadaje potem tylko jedno pytanie doprecyzowujące.","Skill: listening without interrupting. Level 1 — one of you talks about their day for 90 seconds, the other then asks only one clarifying question."),
   BiCard("Umiejętność: wolny taniec w salonie. Krok 1 — stańcie naprzeciw siebie, ustalcie, kto prowadzi pierwszą minutę, i poruszajcie się tylko w rytm oddechu.","Skill: slow dancing in the living room. Step 1 — stand facing each other, agree who leads for the first minute, and move only to the rhythm of your breathing."),
   BiCard("Trening masażu barków, poziom 2: masujcie tylko przez ubranie i co 30 sekund pytajcie „mocniej, słabiej czy tak samo?”. Informacja zwrotna decyduje o punkcie.","Shoulder massage training, level 2: massage only through clothing and every 30 seconds ask 'stronger, weaker, or the same?'. The feedback decides the point."),
   BiCard("Umiejętność: mówienie komplementów bez żartu obronnego. Ćwiczcie na zmianę po trzy zdania, a odbiorca odpowiada tylko „dziękuję, słyszę to”.","Skill: giving compliments without a defensive joke. Take turns practising three sentences each, and the receiver replies only 'thank you, I hear that'."),
   BiCard("Trening tańca, poziom 2: zamieńcie się prowadzeniem w połowie piosenki bez zatrzymywania się. Jeśli któreś powie „stop”, wracacie do kołysania w miejscu.","Dance training, level 2: swap who leads halfway through the song without stopping. If either of you says 'stop', return to swaying in place."),
   BiCard("Umiejętność: masaż dłoni, poziom 3 — kciukiem rysujcie powolne koła na wnętrzu dłoni partnera. Partner ocenia tempo w skali 1–5 i koryguje je raz.","Skill: hand massage, level 3 — draw slow circles with your thumb on the palm of your partner's hand. Your partner rates the pace from 1 to 5 and adjusts it once."),
   BiCard("Umiejętność: proszenie o bliskość wprost. Przećwiczcie zdanie „Czy mogę cię teraz przytulić?” i obie odpowiedzi: tak oraz „nie teraz, ale później”.","Skill: asking for closeness directly. Practise the sentence 'May I hug you now?' and both answers: yes and 'not now, but later'."),
   BiCard("Trening słuchania, poziom 3: partner opowiada o czymś, co go ostatnio wzruszyło. Zanim odpowiesz, powtórz własnymi słowami, co usłyszałeś lub usłyszałaś.","Listening training, level 3: your partner talks about something that moved them recently. Before you reply, repeat in your own words what you heard."),
   BiCard("Umiejętność: wspólne gotowanie bez wchodzenia sobie w drogę. Podzielcie role na krojenie i mieszanie, zamieńcie się po pięciu minutach i oceńcie współpracę sercami.","Skill: cooking together without getting in each other's way. Split the roles into chopping and stirring, swap after five minutes, and rate the teamwork with hearts."),
   BiCard("Trening oddechu przed trudną rozmową: cztery sekundy wdechu, cztery wydechu, razem przez minutę. Potem każde mówi jedno zdanie, od którego chce zacząć rozmowę.","Breathing training before a difficult conversation: four seconds in, four seconds out, together for a minute. Then each of you says one sentence you would like to start the conversation with."),
   BiCard("Finał treningu: wybierzcie umiejętność, w której zrobiliście największy postęp, i pokażcie ją raz jeszcze na najwyższym poziomie, na jaki oboje się zgadzacie. Przyznajcie sobie po sercu za feedback, nie za perfekcję.","Training finale: choose the skill in which you made the most progress and show it once more at the highest level you both agree to. Award each other a heart for feedback, not for perfection.")
  )),
  PdfGame("mapa-skarbow","Mapa Skarbów Czułości","Treasure Map of Tenderness",PdfMechanic.DECK,2,listOf(
   BiCard("Punkt startowy mapy: kanapa. Wskazówka prowadzi do miejsca, gdzie rano pachnie kawą lub herbatą — tam czeka następna wskazówka wymyślona przez partnera.","The map's starting point: the sofa. The clue leads to the place that smells of coffee or tea in the morning — the next clue, invented by your partner, waits there."),
   BiCard("Skarb ukryty jest przy oknie, z którego najczęściej patrzycie na pogodę. Kto pierwszy wskaże właściwe okno, zdobywa serce i czyta kolejną wskazówkę.","The treasure is hidden by the window you most often check the weather from. Whoever points to the right window first earns a heart and reads the next clue."),
   BiCard("Wskazówka: idźcie tam, gdzie zostawiacie klucze po powrocie do domu. Przy kluczach zostawcie karteczkę z jednym miłym zdaniem dla drugiego.","Clue: go to where you leave your keys when you come home. By the keys, leave a note with one kind sentence for the other person."),
   BiCard("Punkt na mapie: półka z książkami. Wybierzcie książkę, którą chcielibyście przeczytać razem, i zaznaczcie ją zakładką jako skarb do odkrycia później.","Point on the map: the bookshelf. Choose a book you would like to read together and mark it with a bookmark as a treasure to discover later."),
   BiCard("Wskazówka prowadzi do lustra w przedpokoju. Stańcie przed nim razem i każde nazywa jedną rzecz, którą lubi w uśmiechu drugiego.","The clue leads to the hallway mirror. Stand in front of it together and each name one thing you like about the other's smile."),
   BiCard("Skarb znajduje się tam, gdzie trzymacie koce. Zbudujcie z nich gniazdo na podłodze i spędźcie w nim trzy minuty, planując wspólny weekend.","The treasure is where you keep the blankets. Build a nest from them on the floor and spend three minutes in it planning a weekend together."),
   BiCard("Wskazówka: miejsce, w którym najczęściej gubicie ładowarkę. Kto ją znajdzie pierwszy, wybiera piosenkę na finał mapy; możecie pominąć punkt, jeśli szukanie zaczyna męczyć.","Clue: the place where you most often lose the charger. Whoever finds it first chooses the song for the map's finale; you may skip this point if searching starts to tire you."),
   BiCard("Punkt mapy: stół, przy którym jecie. Ukryjcie pod talerzem partnera karteczkę z zaproszeniem na deser, który przygotujecie razem.","Map point: the table where you eat. Hide a note under your partner's plate inviting them to a dessert you will prepare together."),
   BiCard("Wskazówka prowadzi na balkon lub do drzwi wejściowych. Wyjrzyjcie razem na zewnątrz i wybierzcie kierunek waszego następnego spaceru.","The clue leads to the balcony or the front door. Look outside together and choose the direction of your next walk."),
   BiCard("Skarb czeka przy miejscu, gdzie śpicie, ale tylko jako karteczka na poduszce z życzeniem dobrej nocy. Zostawcie ją sobie nawzajem na dziś.","The treasure waits by where you sleep, but only as a note on the pillow wishing good night. Leave one for each other for tonight."),
   BiCard("Wskazówka: szafa, w której wisi ubranie partnera, które najbardziej lubicie. Powiedzcie, z jakim wspomnieniem kojarzy wam się ten strój.","Clue: the wardrobe where your partner's outfit that you like most hangs. Say what memory that outfit brings to mind for you."),
   BiCard("Finałowy skarb: wróćcie na kanapę, gdzie mapa się zaczęła. Każde z was wręcza drugiemu „skarb” w formie obietnicy drobnej przyjemności na ten tydzień, którą można przyjąć albo negocjować.","The final treasure: return to the sofa where the map began. Each of you gives the other a 'treasure' in the form of a promise of a small pleasure this week, which can be accepted or negotiated.")
  )),
  PdfGame("splot-rownwagi","Splot Równowagi","Balance Twist",PdfMechanic.MINI,2,listOf(
   BiCard("Runda na macie: lewa ręka na czerwonym polu, prawa stopa na niebieskim. Utrzymajcie pozycje przez 20 sekund, wspierając się tylko spojrzeniem.","Round on the mat: left hand on a red spot, right foot on a blue one. Hold the positions for 20 seconds, supporting each other only with your gaze."),
   BiCard("Splot: jedno stawia prawą rękę na żółtym polu, drugie lewą stopę na zielonym, a wasze wolne dłonie łączą się w środku. Wytrzymajcie, aż timer pokaże 30 sekund.","Twist: one of you puts their right hand on a yellow spot, the other their left foot on a green one, and your free hands join in the middle. Hold on until the timer shows 30 seconds."),
   BiCard("Runda lustrzana: partner pokazuje pozycję na macie, a drugie odtwarza ją po przeciwnej stronie. Punkt za synchronizację, nie za szybkość.","Mirror round: one partner shows a position on the mat and the other recreates it on the opposite side. A point for synchronisation, not for speed."),
   BiCard("Wyzwanie równowagi: stójcie na jednej nodze, trzymając się za ręce, przez 15 sekund. Jeśli któreś powie „stop”, oboje stawiacie stopy na podłodze bez kary.","Balance challenge: stand on one leg holding hands for 15 seconds. If either of you says 'stop', you both put your feet down with no penalty."),
   BiCard("Losowanie kolorów: prawa ręka na zielonym, lewa ręka na czerwonym, kolana ugięte. Kto pierwszy się zaśmieje, oddaje serce, ale runda trwa dalej.","Colour draw: right hand on green, left hand on red, knees bent. Whoever laughs first gives up a heart, but the round continues."),
   BiCard("Splot plecami do siebie: oprzyjcie się o siebie plecami i powoli usiądźcie na macie bez pomocy rąk. Wstańcie w ten sam sposób albo przyznajcie remis.","Back-to-back twist: lean against each other's backs and slowly sit down on the mat without using your hands. Stand up the same way or call it a draw."),
   BiCard("Runda na czas: w 60 sekund ustawcie kolejno cztery wylosowane pozycje rąk i nóg. Każda utrzymana pozycja to punkt dla was obojga.","Timed round: in 60 seconds, set four drawn hand and foot positions in sequence. Each position held is a point for both of you."),
   BiCard("Pozycja mostu: jedno trzyma ręce na niebieskich polach, drugie przechodzi pod waszymi połączonymi ramionami bez dotykania maty kolanem.","Bridge position: one of you keeps their hands on blue spots while the other passes under your joined arms without touching the mat with a knee."),
   BiCard("Splot z zamkniętymi oczami: partner prowadzi wasze dłonie głosem na właściwe kolory. Zamieńcie się rolami i porównajcie czasy.","Eyes-closed twist: your partner guides your hands to the right colours with their voice. Swap roles and compare your times."),
   BiCard("Runda delikatna: tylko stopy na macie, dłonie na ramionach partnera, kołysanie w rytm liczenia do dziesięciu. Pomińcie rundę, jeśli któreś czuje dyskomfort w plecach.","Gentle round: only feet on the mat, hands on your partner's shoulders, swaying to a count of ten. Skip the round if either of you feels discomfort in your back."),
   BiCard("Finałowy splot: każde ma jedną rękę i jedną stopę na różnych kolorach, a wolnymi rękami tworzycie serce nad głowami. Utrzymajcie je przez zdjęcie lub 10 sekund.","Final twist: each of you has one hand and one foot on different colours, and with your free hands you form a heart above your heads. Hold it for a photo or 10 seconds."),
   BiCard("Dogrywka równowagi: stańcie naprzeciw siebie na linii maty i podawajcie sobie poduszkę bez schodzenia z linii. Dziesięć podań bez upadku to wspólne serce.","Balance tiebreaker: stand facing each other on the mat's line and toss a cushion to each other without stepping off the line. Ten tosses without a drop earn a shared heart.")
  )),
  PdfGame("bitwa-kart","Bitwa Kart","Card Battle",PdfMechanic.DUEL,2,listOf(
   BiCard("Bitwa: każde odkrywa jedną kartę, wyższa wygrywa rundę i serce. Przegrany wybiera, czy następną rundę gracie w ciszy, czy z dopingiem.","Battle: each of you reveals one card, the higher one wins the round and a heart. The loser chooses whether the next round is played in silence or with cheering."),
   BiCard("Remis to wojna: połóżcie po jednej karcie zakrytej i odkryjcie kolejną. Zwycięzca wojny zgarnia wszystkie serca ze stołu.","A tie means war: place one card face down each and reveal another. The winner of the war collects all the hearts on the table."),
   BiCard("Karta specjalna — Dama: kto ją odkryje, może zamienić swoją następną kartę z kartą partnera przed odkryciem. Zgoda partnera nie jest potrzebna, ale rewanż jest mile widziany.","Special card — the Queen: whoever reveals her may swap their next card with their partner's before revealing. Your partner's consent is not required, but a rematch is welcome."),
   BiCard("Bitwa na wyczucie: przed odkryciem każde zgaduje, czy jego karta będzie wyższa. Trafne przeczucie warte jest dodatkowe serce.","Battle of intuition: before revealing, each of you guesses whether your card will be higher. A correct hunch is worth an extra heart."),
   BiCard("Karta specjalna — As: as bije wszystko, ale właściciel musi powiedzieć partnerowi jeden szczery komplement, zanim odbierze serce.","Special card — the Ace: an ace beats everything, but its owner must give their partner one sincere compliment before collecting the heart."),
   BiCard("Runda odwrotna: tym razem niższa karta wygrywa. Kto zapomni o zasadzie i zacznie świętować za wcześnie, oddaje serce.","Reverse round: this time the lower card wins. Whoever forgets the rule and starts celebrating too early gives up a heart."),
   BiCard("Wojna podwójna: przy remisie dokładacie po dwie zakryte karty. Zwycięzca wybiera nagrodę: masaż dłoni albo wybór muzyki na wieczór, do negocjacji.","Double war: on a tie, add two face-down cards each. The winner chooses the prize: a hand massage or picking the evening's music, open to negotiation."),
   BiCard("Karta specjalna — Joker: joker przegrywa z każdą kartą, ale jego właściciel może pominąć następną rundę bez kary i dobrać kartę.","Special card — the Joker: a joker loses to every card, but its owner may skip the next round without penalty and draw a card."),
   BiCard("Bitwa szeptem: odkrywacie karty i ogłaszacie wynik tylko szeptem. Kto zaśmieje się głośno, traci serce na rzecz partnera.","Whisper battle: reveal your cards and announce the result only in a whisper. Whoever laughs out loud loses a heart to their partner."),
   BiCard("Runda parzysta: wygrywa karta parzysta o wyższej wartości, figury liczą się jako nieparzyste. Sprawdźcie zasady przed odkryciem, żeby uniknąć sporu.","Even round: the higher even card wins, and face cards count as odd. Check the rules before revealing to avoid a dispute."),
   BiCard("Karta specjalna — Król: król wygrywa rundę, ale oddaje jedno wcześniej zdobyte serce, jeśli partner opowie krótką historię o was dwojgu.","Special card — the King: the king wins the round but gives back one previously won heart if your partner tells a short story about the two of you."),
   BiCard("Finał bitwy: ostatnie trzy karty gracie jako serię, a zwycięzca dwóch rund wygrywa mecz. Przegrany przygotowuje ciepły napój dla obojga.","Battle finale: play the last three cards as a series, and whoever wins two rounds wins the match. The loser prepares a warm drink for both of you.")
  )),
  PdfGame("zbieraj-wisienki","Zbieraj Wisienki","Collect the Cherries",PdfMechanic.DUEL,2,listOf(
   BiCard("Dobierz kartę: jeśli to wisienka, połóż ją w swoim koszyku, jeśli liść, odrzuć go na stos. Pierwsza osoba z pięcioma wisienkami wygrywa serce.","Draw a card: if it is a cherry, put it in your basket; if it is a leaf, discard it onto the pile. The first person with five cherries wins a heart."),
   BiCard("Zestaw do skompletowania: trzy czerwone wisienki. Możesz wymienić jedną kartę z odrzuconych, ale partner widzi, co bierzesz.","Set to complete: three red cherries. You may exchange one card from the discard pile, but your partner sees what you take."),
   BiCard("Karta koszyka: twój koszyk mieści o jedną wisienkę więcej do końca gry. Partner może cię dogonić, dobierając dwie karty i odrzucając jedną.","Basket card: your basket holds one extra cherry until the end of the game. Your partner can catch up by drawing two cards and discarding one."),
   BiCard("Wisienka w parze: wisienki na jednej gałązce liczą się podwójnie, jeśli dobierzesz je w dwóch kolejnych turach. Ryzykujesz czy zabezpieczasz koszyk?","Paired cherry: cherries on one stem count double if you draw them in two consecutive turns. Do you take the risk or secure your basket?"),
   BiCard("Odrzuć kartę i powiedz partnerowi jedną wskazówkę, jakiej wisienki potrzebujesz. Jeśli zgadnie kolor, oboje dobieracie po karcie.","Discard a card and give your partner one clue about which cherry you need. If they guess the colour, you both draw a card."),
   BiCard("Karta ptaka: ptak podkrada jedną wisienkę z koszyka przeciwnika, chyba że ten powie „stop” i odda w zamian kartę liścia.","Bird card: the bird steals one cherry from your opponent's basket, unless they say 'stop' and give a leaf card instead."),
   BiCard("Zbieraj zestaw tęczowy: po jednej wisience każdego koloru. Brakujący kolor możesz wynegocjować wymianą dwóch liści.","Collect a rainbow set: one cherry of each colour. You can negotiate the missing colour by trading two leaves."),
   BiCard("Tura ostrożna: dobierasz kartę zakrytą i decydujesz, czy ją odkryć, czy odrzucić w ciemno. Odkryta wisienka daje punkt, odkryty liść kończy turę.","Cautious turn: draw a face-down card and decide whether to reveal it or discard it blind. A revealed cherry scores a point, a revealed leaf ends your turn."),
   BiCard("Karta sadu: oboje dobieracie po trzy karty i wybieracie jedną do koszyka, resztę odrzucacie. Kto wybrał rzadszą wisienkę, dostaje serce.","Orchard card: you both draw three cards and choose one for your basket, discarding the rest. Whoever chose the rarer cherry gets a heart."),
   BiCard("Wymiana koszyków: jeśli oboje się zgodzicie, zamieniacie się koszykami na jedną turę. Odmowa nie niesie kary i gra toczy się dalej.","Basket swap: if you both agree, swap baskets for one turn. Refusing carries no penalty and the game continues."),
   BiCard("Ostatnia wisienka sezonu: w talii została jedna złota wisienka warta trzy punkty. Dobierajcie na zmianę, aż ktoś ją znajdzie albo talia się skończy.","Last cherry of the season: one golden cherry worth three points remains in the deck. Take turns drawing until someone finds it or the deck runs out."),
   BiCard("Finał zbiorów: policzcie wisienki w koszykach i zestawy kolorów. Zwycięzca wybiera deser z wiśniami lub inny, który przygotujecie razem.","Harvest finale: count the cherries in your baskets and your colour sets. The winner chooses a cherry dessert or another one to prepare together.")
  )),
  PdfGame("gra-21","Gra 21","Game of 21",PdfMechanic.QUIZ,2,listOf(
   BiCard("Pytanie 1 z 21: jaka jest ulubiona pora dnia partnera i dlaczego? Zgadywacz odpowiada pierwszy, partner potwierdza albo poprawia — punkt za trafienie.","Question 1 of 21: what is your partner's favourite time of day and why? The guesser answers first, the partner confirms or corrects — a point for a correct guess."),
   BiCard("Pytanie 2 z 21: który zapach najbardziej kojarzy się partnerowi z domem? Możecie pominąć pytanie i wylosować inne bez utraty punktów.","Question 2 of 21: which scent does your partner most associate with home? You may skip the question and draw another without losing points."),
   BiCard("Pytanie 3 z 21: jaki film partner mógłby oglądać co roku bez znudzenia? Podpowiedź kosztuje pół punktu, ale ratuje serce.","Question 3 of 21: which film could your partner watch every year without getting bored? A hint costs half a point but saves the heart."),
   BiCard("Pytanie 4 z 21: co partner zrobiłby z wolnym popołudniem bez żadnych planów? Odpowiedź ma zawierać miejsce i towarzysza.","Question 4 of 21: what would your partner do with a free afternoon and no plans at all? The answer must include a place and a companion."),
   BiCard("Pytanie 5 z 21: jaka drobna rzecz najbardziej poprawia partnerowi humor po trudnym dniu? Trafienie w punkt daje dwa serca.","Question 5 of 21: what small thing most improves your partner's mood after a hard day? A spot-on answer earns two hearts."),
   BiCard("Pytanie 6 z 21: dokąd partner pojechałby na weekend, gdyby mógł wybrać dowolne miasto w kraju? Zgadywacz podaje też powód wyboru.","Question 6 of 21: where would your partner go for a weekend if they could choose any city in the country? The guesser also gives the reason for the choice."),
   BiCard("Pytanie 7 z 21: jaka piosenka sprawia, że partner mimowolnie się uśmiecha? Możecie ją od razu odtworzyć i sprawdzić reakcję.","Question 7 of 21: which song makes your partner smile involuntarily? You can play it right away and check the reaction."),
   BiCard("Pytanie 8 z 21: czego partner chciał się nauczyć jako dziecko, a wciąż o tym myśli? Słowo „stop” pozwala zmienić pytanie na lżejsze.","Question 8 of 21: what did your partner want to learn as a child and still think about? The word 'stop' lets you change to a lighter question."),
   BiCard("Pytanie 9 z 21: jaki jest ulubiony smak lodów partnera i czy woli wafelek, czy kubeczek? Punkt tylko za obie części odpowiedzi.","Question 9 of 21: what is your partner's favourite ice cream flavour, and do they prefer a cone or a cup? A point only for both parts of the answer."),
   BiCard("Pytanie 10 z 21: co partner uważa za wasze najzabawniejsze wspólne nieporozumienie? Jeśli oboje wskażecie to samo, dostajecie po sercu.","Question 10 of 21: what does your partner consider your funniest shared misunderstanding? If you both name the same one, you each get a heart."),
   BiCard("Pytanie 11 z 21: jaką supermoc partner wybrałby na jeden dzień i do czego by jej użył? Kreatywność odpowiedzi ocenia partner.","Question 11 of 21: what superpower would your partner choose for one day and what would they use it for? Your partner judges the answer's creativity."),
   BiCard("Pytanie 21 z 21, finałowe: za co partner jest najbardziej wdzięczny w waszym związku w tym miesiącu? Nie zgadujcie — posłuchajcie odpowiedzi i zapiszcie ją na osi czasu.","Question 21 of 21, the finale: what is your partner most grateful for in your relationship this month? Do not guess — listen to the answer and write it on your timeline.")
  )),
  PdfGame("wyznania","Wyznania","Confessions",PdfMechanic.DECK,2,listOf(
   BiCard("Dokończ szczerze: „Najbardziej lubię, kiedy razem...” Partner słucha bez oceniania i dziękuje za wyznanie.","Finish honestly: 'I like it most when together we...' Your partner listens without judging and thanks you for the confession."),
   BiCard("Dokończ zdanie: „Czasem boję się, że...” Możesz pominąć tę kartę bez kary i wybrać lżejszą, jeśli dziś tego potrzebujesz.","Finish the sentence: 'Sometimes I am afraid that...' You may skip this card without penalty and choose a lighter one if you need that today."),
   BiCard("Wyznanie: „Nie mówiłem ani nie mówiłam ci jeszcze, że podziwiam w tobie...” Nazwij konkretną cechę i sytuację, w której ją zauważyłeś lub zauważyłaś.","Confession: 'I have not told you yet that I admire in you...' Name a specific quality and a situation in which you noticed it."),
   BiCard("Dokończ: „Najmilej wspominam dzień, w którym...” Partner może zadać tylko jedno pytanie, i to za twoją zgodą.","Finish: 'I remember most fondly the day when...' Your partner may ask only one question, and only with your consent."),
   BiCard("Wyznanie wdzięczności: „Dziękuję ci za to, że wtedy...” Mów o drobiazgu, który dla ciebie znaczył więcej, niż partner przypuszcza.","Confession of gratitude: 'Thank you for the time when you...' Talk about a small thing that meant more to you than your partner suspects."),
   BiCard("Dokończ zdanie: „Chciałbym lub chciałabym, żebyśmy częściej...” Partner odpowiada, czy to możliwe, i negocjujecie jeden mały krok.","Finish the sentence: 'I would like us to more often...' Your partner replies whether it is possible, and you negotiate one small step."),
   BiCard("Wyznanie: „Kiedy jesteś smutny lub smutna, najbardziej chcę...” Ustalcie, czy w takich chwilach pomaga przytulenie, rozmowa, czy cisza.","Confession: 'When you are sad, I most want to...' Agree whether in such moments a hug, a conversation, or silence helps."),
   BiCard("Dokończ szczerze: „Przepraszam za to, że...” Bez usprawiedliwień, a partner decyduje, czy chce o tym porozmawiać teraz, czy później.","Finish honestly: 'I am sorry that I...' No excuses, and your partner decides whether to talk about it now or later."),
   BiCard("Wyznanie marzenia: „Za pięć lat wyobrażam nas sobie...” Partner dopisuje jeden szczegół do tej wizji, zamiast ją oceniać.","Confession of a dream: 'In five years I imagine us...' Your partner adds one detail to that vision instead of judging it."),
   BiCard("Dokończ zdanie: „Najbezpieczniej czuję się przy tobie, gdy...” Jeśli któreś powie „stop”, zmieniacie kartę na wyznanie o ulubionym wspólnym posiłku.","Finish the sentence: 'I feel safest with you when...' If either of you says 'stop', switch to a confession about your favourite meal together."),
   BiCard("Wyznanie: „Nauczyłem się lub nauczyłam się od ciebie...” Podaj przykład, jak ta lekcja zmieniła twoje codzienne zachowanie.","Confession: 'I have learned from you...' Give an example of how that lesson changed your everyday behaviour."),
   BiCard("Dokończ na zakończenie: „Dziś chcę ci powiedzieć po prostu...” Krótkie wyznanie bez oczekiwań — partner odpowiada sercem lub przytuleniem, jeśli oboje chcecie.","Finish to close: 'Today I simply want to tell you...' A short confession with no expectations — your partner responds with a heart or a hug if you both want that.")
  )),
  PdfGame("karty-z-zadaniem","Karty z Zadaniem","Task Playing Cards",PdfMechanic.DECK,2,listOf(
   BiCard("Kier oznacza komplement: kto wyciągnie kartę kier, mówi partnerowi coś miłego o jego charakterze. Figura nie ma znaczenia, liczy się szczerość.","Hearts mean a compliment: whoever draws a heart tells their partner something kind about their character. The rank does not matter, sincerity does."),
   BiCard("Dama to wybór partnera: osoba, która nie wyciągnęła damy, wybiera zadanie z trzech propozycji. Każda propozycja może zostać odrzucona bez kary.","The Queen is the partner's choice: the person who did not draw the queen chooses a task from three suggestions. Any suggestion may be rejected without penalty."),
   BiCard("Karo oznacza wspomnienie: opowiedz krótką historię związaną z miejscem, które lubisz. Partner zgaduje, dlaczego to miejsce jest dla ciebie ważne.","Diamonds mean a memory: tell a short story connected with a place you like. Your partner guesses why that place matters to you."),
   BiCard("Trefl oznacza pomoc: zaproponuj partnerowi drobną przysługę na dziś, na przykład przygotowanie herbaty. Partner może ją przyjąć, zmienić albo odłożyć.","Clubs mean help: offer your partner a small favour for today, such as making tea. Your partner may accept it, change it, or postpone it."),
   BiCard("Pik oznacza pytanie: zadaj partnerowi jedno pytanie, na które naprawdę chcesz znać odpowiedź. Partner może powiedzieć „stop” i poprosić o inne pytanie.","Spades mean a question: ask your partner one question you truly want answered. Your partner may say 'stop' and ask for a different question."),
   BiCard("Król kier: osoba z królem kier wybiera piosenkę do wspólnego posłuchania. Druga osoba decyduje, czy tańczycie, czy tylko słuchacie.","King of hearts: the person with the king of hearts chooses a song to listen to together. The other person decides whether you dance or just listen."),
   BiCard("Walet karo: wymyśl mały plan na weekend w ramach waszego budżetu. Partner dokłada jeden szczegół i przyznaje serce za pomysł.","Jack of diamonds: invent a small weekend plan within your budget. Your partner adds one detail and awards a heart for the idea."),
   BiCard("As pik: najsilniejsza karta pytań — odpowiedz na pytanie partnera o twoje marzenie. Możesz negocjować, jak szczegółowa będzie odpowiedź.","Ace of spades: the strongest question card — answer your partner's question about your dream. You may negotiate how detailed the answer will be."),
   BiCard("Dziesiątka trefl: dziesięć sekund masażu dłoni dla partnera, jeśli wyrazi zgodę. Liczcie na głos razem, a potem zamieńcie się rolami.","Ten of clubs: ten seconds of hand massage for your partner, if they agree. Count aloud together, then swap roles."),
   BiCard("Dama kier: partner wybiera, czy woli przytulenie, komplement, czy wspólną herbatę. Wybór można zmienić po namyśle bez utraty serca.","Queen of hearts: your partner chooses whether they prefer a hug, a compliment, or tea together. The choice can be changed after thinking it over without losing a heart."),
   BiCard("Siódemka karo: nazwij siedem rzeczy, które lubisz w waszym wspólnym domu lub mieszkaniu. Partner dopisuje ósmą jako bonus.","Seven of diamonds: name seven things you like about your shared home or flat. Your partner adds an eighth as a bonus."),
   BiCard("Joker to karta wolna: wymyśl własne zadanie dla obojga i przedstaw je do akceptacji. Jeśli partner się nie zgodzi, wymyślacie zadanie wspólnie.","The Joker is a wild card: invent your own task for both of you and present it for approval. If your partner does not agree, invent a task together.")
  )),
  PdfGame("wybuchowe-serca","Wybuchowe Serca","Exploding Hearts",PdfMechanic.DUEL,1,listOf(
   BiCard("Rozbrojenie: jeśli wyciągniesz Wybuchowe Serce, połóż tę kartę i wybierz miejsce w talii, w które je wsuniesz z powrotem, nie mówiąc partnerowi gdzie.","Defuse: if you draw an Exploding Heart, play this card and choose a spot in the deck to slide it back into without telling your partner where."),
   BiCard("Podgląd talii: podejrzyj trzy wierzchnie karty, a potem szepnij partnerowi jedną prawdziwą podpowiedź i jedną zmyśloną.","Peek at the deck: look at the top three cards, then whisper your partner one true hint and one made-up one."),
   BiCard("Pominięcie tury: nie dobierasz karty, ale oddajesz partnerowi komplement, który brzmi jak tytuł piosenki.","Skip a turn: you do not draw a card, but you give your partner a compliment that sounds like a song title."),
   BiCard("Tasowanie zakochanych: potasuj talię i zamień się miejscami z partnerem, zanim następna osoba dobierze kartę.","Lovers' shuffle: shuffle the deck and swap seats with your partner before the next player draws a card."),
   BiCard("Atak serca: partner musi wykonać dwie tury pod rząd, chyba że zagra Rozbrojenie albo powie „stop” i wtedy atak znika bez kary.","Heart attack: your partner must take two turns in a row, unless they play a Defuse or say “stop”, in which case the attack disappears with no penalty."),
   BiCard("Kradzież spojrzenia: wylosuj jedną kartę z ręki partnera; jeśli to Rozbrojenie, oddaj mu w zamian najczulszy uśmiech, na jaki cię stać.","Stolen glance: draw one card at random from your partner's hand; if it is a Defuse, give them the tenderest smile you can manage in return."),
   BiCard("Bezpieczna przystań: odłóż tę kartę odkrytą przed sobą — następny wybuch, który na ciebie trafi, zamienia się w jedno serce dla partnera zamiast porażki.","Safe harbour: place this card face up in front of you — the next explosion that hits you becomes one heart for your partner instead of a defeat."),
   BiCard("Zmień przyszłość: podejrzyj wierzchnią kartę i zdecyduj wspólnie z partnerem, czy zostaje na górze, czy wędruje na spód talii.","Change the future: peek at the top card and decide together with your partner whether it stays on top or moves to the bottom of the deck."),
   BiCard("Podwójne dobranie: dobierz dwie karty zamiast jednej; za każdą bezpieczną kartę zdobywasz jedno serce.","Double draw: draw two cards instead of one; for each safe card you earn one heart."),
   BiCard("Cicha wymiana: zamień jedną kartę z ręki z partnerem, nie patrząc na nią, a potem oboje zgadnijcie, co dostaliście.","Silent exchange: swap one card from your hand with your partner without looking at it, then both guess what you received."),
   BiCard("Ostatnia szansa: jeśli talia ma już tylko pięć kart, możesz odrzucić dwie swoje karty, by pominąć dobieranie w tej turze.","Last chance: if the deck has only five cards left, you may discard two of your cards to skip drawing this turn."),
   BiCard("Serce w ukryciu: włóż jedną kartę z ręki pod telefon; jeśli przetrwasz do końca rundy, odkryj ją i zgarnij dwa serca.","Hidden heart: place one card from your hand under the phone; if you survive to the end of the round, reveal it and collect two hearts.")
  )),
  PdfGame("absurd-sedzia","Absurd dla Par","Absurd for Couples",PdfMechanic.JUDGE,1,listOf(
   BiCard("Nasza rocznica byłaby idealna, gdyby nie ___ i sąsiad z wiertarką.","Our anniversary would be perfect if it weren't for ___ and the neighbour with a drill."),
   BiCard("Partner twierdzi, że chrapie romantycznie, ale naprawdę brzmi jak ___.","My partner claims they snore romantically, but they really sound like ___."),
   BiCard("Najgorszy prezent, jaki mogłabym/mógłbym dostać od partnera, to ___ zawinięte w papier w serca.","The worst gift my partner could give me is ___ wrapped in heart-patterned paper."),
   BiCard("Gdybyśmy otworzyli wspólny biznes, sprzedawalibyśmy wyłącznie ___.","If we started a business together, we would sell nothing but ___."),
   BiCard("Romantyczna kolacja przy świecach skończyła się, gdy na stole pojawił się ___.","Our romantic candlelit dinner ended when ___ appeared on the table."),
   BiCard("Partner ma jedną supermoc: potrafi znaleźć ___ w każdej szufladzie w domu.","My partner has one superpower: they can find ___ in every drawer in the house."),
   BiCard("Nasza playlista do tańca w kuchni zaczyna się od utworu o ___.","Our kitchen-dancing playlist starts with a song about ___."),
   BiCard("Gdyby nasze życie było serialem, odcinek o niedzielnym sprzątaniu nazywałby się „___”.","If our life were a TV series, the episode about Sunday cleaning would be called “___”."),
   BiCard("Najbardziej absurdalna wymówka partnera za spóźnienie brzmiała: „Zatrzymał mnie ___”.","My partner's most absurd excuse for being late was: “I was stopped by ___”."),
   BiCard("W naszym wspólnym pamiętniku za dziesięć lat najwięcej miejsca zajmie historia o ___.","In our shared diary ten years from now, the most space will be taken up by the story of ___."),
   BiCard("Gdyby kot sąsiadów mógł mówić, opowiedziałby wszystkim, jak tańczymy do ___ o północy.","If the neighbours' cat could talk, it would tell everyone how we dance to ___ at midnight."),
   BiCard("Tajemnica naszego udanego związku to ___ i wspólne dzielenie ostatniego kawałka ciasta.","The secret of our happy relationship is ___ and sharing the last piece of cake.")
  )),
  PdfGame("zgadnij-partnera","Zgadnij Partnera","Guess Your Partner",PdfMechanic.QUIZ,2,listOf(
   BiCard("Co partner wybrałby na leniwe niedzielne śniadanie: A) naleśniki z owocami, B) jajecznicę z ziołami, C) tylko kawę i książkę?","What would your partner choose for a lazy Sunday breakfast: A) pancakes with fruit, B) scrambled eggs with herbs, or C) just coffee and a book?"),
   BiCard("Gdzie partner najchętniej spędziłby wolny wieczór: A) na spacerze o zmierzchu, B) w kinie, C) pod kocem z serialem?","Where would your partner most like to spend a free evening: A) on a walk at dusk, B) at the cinema, or C) under a blanket with a series?"),
   BiCard("Który komplement najbardziej ucieszyłby partnera: A) o uśmiechu, B) o poczuciu humoru, C) o tym, jak dobrze słucha?","Which compliment would please your partner most: A) about their smile, B) about their sense of humour, or C) about how well they listen?"),
   BiCard("Jaką niespodziankę partner wybrałby na urodziny: A) list pisany ręcznie, B) wycieczkę w nieznane miejsce, C) kolację w ulubionej restauracji?","Which birthday surprise would your partner choose: A) a handwritten letter, B) a trip to an unknown place, or C) dinner at their favourite restaurant?"),
   BiCard("Którą porę roku partner uważa za najbardziej romantyczną: A) wiosnę, B) lato, C) jesień, D) zimę?","Which season does your partner consider the most romantic: A) spring, B) summer, C) autumn, or D) winter?"),
   BiCard("Co partner zrobiłby najpierw po wygranej wycieczki marzeń: A) spakował walizkę, B) sprawdził pogodę, C) zadzwonił do bliskich?","What would your partner do first after winning a dream trip: A) pack a suitcase, B) check the weather, or C) call their loved ones?"),
   BiCard("Który drobny gest znaczy dla partnera najwięcej: A) herbata przyniesiona bez pytania, B) wiadomość w środku dnia, C) przytulenie przy drzwiach?","Which small gesture means the most to your partner: A) tea brought without being asked, B) a message in the middle of the day, or C) a hug at the door?"),
   BiCard("Jaką piosenkę partner włączyłby do wspólnego tańca: A) wolną balladę, B) stary przebój z młodości, C) coś zupełnie nowego?","Which song would your partner put on for a dance together: A) a slow ballad, B) an old hit from their youth, or C) something completely new?"),
   BiCard("Co partner wybrałby na wspólny weekend: A) domek nad jeziorem, B) zwiedzanie nowego miasta, C) leniwy czas w domu?","What would your partner choose for a weekend together: A) a cabin by a lake, B) exploring a new city, or C) lazy time at home?"),
   BiCard("Które zdanie partner najchętniej usłyszałby dziś wieczorem: A) „Jestem z ciebie dumny/dumna”, B) „Chodź, opowiedz mi o swoim dniu”, C) „Masz ochotę na spacer?”","Which sentence would your partner most like to hear tonight: A) “I'm proud of you”, B) “Come and tell me about your day”, or C) “Fancy a walk?”"),
   BiCard("Jak partner najchętniej świętuje małe sukcesy: A) ulubionym deserem, B) telefonem do przyjaciela, C) chwilą ciszy tylko dla siebie?","How does your partner most like to celebrate small successes: A) with a favourite dessert, B) with a call to a friend, or C) with a quiet moment alone?"),
   BiCard("Który zapach najbardziej kojarzy się partnerowi z domem: A) świeżo pieczony chleb, B) deszcz za oknem, C) ulubione perfumy bliskiej osoby?","Which scent does your partner most associate with home: A) freshly baked bread, B) rain outside the window, or C) a loved one's favourite perfume?")
  )),
  PdfGame("trudne-pytania","Trudne Pytania","Bold Questions",PdfMechanic.QUIZ,3,listOf(
   BiCard("Jaka granica jest dla ciebie najważniejsza, by czuć się bezpiecznie i swobodnie w bliskości z partnerem?","Which boundary matters most to you in order to feel safe and at ease being close with your partner?"),
   BiCard("O jakiej romantycznej scenie z filmu lub książki czasem marzysz, że wydarzy się między wami naprawdę? Możesz pominąć to pytanie bez wyjaśnienia.","Which romantic scene from a film or book do you sometimes dream might really happen between you? You may skip this question without explaining why."),
   BiCard("W jaki sposób najbardziej lubisz, gdy partner okazuje ci czułość, a jaki gest wolisz zostawić tylko na wyjątkowe chwile?","How do you most like your partner to show you affection, and which gesture would you rather save for special moments only?"),
   BiCard("Czy jest coś, o co od dawna chcesz poprosić partnera w waszej bliskości, ale nie znalazłaś/znalazłeś jeszcze odwagi?","Is there something you have long wanted to ask your partner for in your closeness, but have not yet found the courage?"),
   BiCard("Jakie słowo lub sygnał chciałabyś/chciałbyś ustalić, by w każdej chwili móc zwolnić tempo albo powiedzieć „stop” bez poczucia winy?","What word or signal would you like to agree on so that you can slow things down or say “stop” at any moment without feeling guilty?"),
   BiCard("Które miejsce poza domem wydaje ci się najbardziej romantyczne na długi pocałunek, i dlaczego właśnie ono?","Which place away from home seems most romantic to you for a long kiss, and why that one?"),
   BiCard("Co sprawia, że czujesz się najbardziej pożądana/pożądany: spojrzenie, słowa, czy drobny gest w ciągu dnia?","What makes you feel most desired: a look, words, or a small gesture during the day?"),
   BiCard("Czy wolisz, by partner najpierw zapytał o zgodę na czuły gest, czy by odczytywał twoje sygnały? Jak najlepiej się w tym porozumieć?","Do you prefer your partner to ask permission first for a tender gesture, or to read your signals? What is the best way to agree on this?"),
   BiCard("Jaka fantazja o wspólnym wieczorze — od muzyki po światło świec — chodzi ci po głowie najczęściej? Opowiedz tylko tyle, ile chcesz.","Which fantasy about an evening together — from the music to candlelight — crosses your mind most often? Share only as much as you wish."),
   BiCard("Co w waszej bliskości chciałabyś/chciałbyś robić częściej, a co rzadziej, by oboje czuli się dobrze?","What in your closeness would you like to do more often, and what less often, so that you both feel good?"),
   BiCard("Czy jest komplement o twoim wyglądzie, który partner mógłby mówić częściej, a który na któryś wolisz, by unikał?","Is there a compliment about your appearance that your partner could say more often, and one you would rather they avoided?"),
   BiCard("Jak wyobrażasz sobie idealny poranek we dwoje po romantycznym wieczorze, krok po kroku, od przebudzenia?","How do you imagine the ideal morning for two after a romantic evening, step by step from waking up?")
  )),
  PdfGame("pogarszaj-sytuacje","Pogarszaj Sytuacje","Make It Worse",PdfMechanic.JUDGE,1,listOf(
   BiCard("Sytuacja startowa: romantyczna kolacja w restauracji, a kelner właśnie pomylił wasze zamówienie z zamówieniem sąsiedniego stolika.","Starting situation: a romantic dinner at a restaurant, and the waiter has just mixed up your order with the neighbouring table's."),
   BiCard("Zwrot akcji: nagle gaśnie światło, a z kuchni dobiega zapach przypalonego deseru.","Plot twist: the lights suddenly go out, and the smell of burnt dessert drifts in from the kitchen."),
   BiCard("Sytuacja startowa: piknik nad jeziorem, kosz pełny smakołyków i ani jednej chmurki na niebie.","Starting situation: a picnic by the lake, a basket full of treats and not a single cloud in the sky."),
   BiCard("Zwrot akcji: stado kaczek uznaje wasz koc za swoją prywatną plażę.","Plot twist: a flock of ducks claims your blanket as its private beach."),
   BiCard("Sytuacja startowa: wspólny taniec w salonie do ulubionej piosenki, świece zapalone, nastrój idealny.","Starting situation: dancing together in the living room to your favourite song, candles lit, the mood perfect."),
   BiCard("Zwrot akcji: sąsiad puka w ścianę i prosi o bis, bo słuchał przez cały wieczór.","Plot twist: the neighbour knocks on the wall and asks for an encore, because they have been listening all evening."),
   BiCard("Sytuacja startowa: wyjazd na weekend, walizki spakowane, a pociąg odjeżdża za godzinę.","Starting situation: a weekend trip, suitcases packed, and the train leaves in an hour."),
   BiCard("Zwrot akcji: okazuje się, że bilety kupiliście na pociąg jadący w przeciwną stronę.","Plot twist: it turns out you bought tickets for a train going in the opposite direction."),
   BiCard("Sytuacja startowa: partner przygotował niespodziankę i prowadzi cię z zamkniętymi oczami przez mieszkanie.","Starting situation: your partner has prepared a surprise and is leading you through the flat with your eyes closed."),
   BiCard("Zwrot akcji: po drodze mijacie kota, który właśnie przewrócił wazon z kwiatami na niespodziankę.","Plot twist: on the way you pass the cat, which has just knocked a vase of flowers onto the surprise."),
   BiCard("Sytuacja startowa: sesja zdjęciowa we dwoje o zachodzie słońca, aparat ustawiony na samowyzwalacz.","Starting situation: a photo session for two at sunset, the camera set on a self-timer."),
   BiCard("Zwrot akcji: wiatr porywa kapelusz prosto przed obiektyw w najpiękniejszym kadrze.","Plot twist: the wind snatches a hat straight in front of the lens in the most beautiful shot.")
  )),
  PdfGame("lyk-herbaty","Łyk Herbaty, Jeśli…","Sip of Tea If…",PdfMechanic.DECK,2,listOf(
   BiCard("Łyk herbaty, jeśli kiedykolwiek zasnęłaś/zasnąłeś podczas romantycznego filmu, który sam/sama wybrałaś/wybrałeś.","Take a sip of tea if you have ever fallen asleep during a romantic film that you chose yourself."),
   BiCard("Łyk herbaty, jeśli kiedykolwiek wysłałaś/wysłałeś partnerowi wiadomość przeznaczoną dla kogoś innego.","Take a sip of tea if you have ever sent your partner a message meant for someone else."),
   BiCard("Łyk herbaty, jeśli kiedykolwiek udawałaś/udawałeś, że znasz piosenkę, do której partner tańczył w kuchni.","Take a sip of tea if you have ever pretended to know the song your partner was dancing to in the kitchen."),
   BiCard("Łyk herbaty, jeśli kiedykolwiek zjadłaś/zjadłeś ostatni kawałek ciasta i liczyłaś/liczyłeś, że partner nie zauważy.","Take a sip of tea if you have ever eaten the last piece of cake and hoped your partner would not notice."),
   BiCard("Łyk herbaty, jeśli kiedykolwiek zapomniałaś/zapomniałeś o rocznicy i ratowałaś/ratowałeś sytuację improwizowaną niespodzianką.","Take a sip of tea if you have ever forgotten an anniversary and saved the day with an improvised surprise."),
   BiCard("Łyk herbaty, jeśli kiedykolwiek płakałaś/płakałeś ze wzruszenia na reklamie, a partner podał ci chusteczkę bez słowa.","Take a sip of tea if you have ever cried with emotion at an advert while your partner silently handed you a tissue."),
   BiCard("Łyk herbaty, jeśli kiedykolwiek zgubiłaś/zgubiłeś się z partnerem w obcym mieście i skończyło się to najlepszą kawą wyjazdu.","Take a sip of tea if you have ever got lost with your partner in a strange city and it ended with the best coffee of the trip."),
   BiCard("Łyk herbaty, jeśli kiedykolwiek tańczyłaś/tańczyłeś z partnerem w deszczu, choćby tylko przez minutę.","Take a sip of tea if you have ever danced with your partner in the rain, even if only for a minute."),
   BiCard("Łyk herbaty, jeśli kiedykolwiek trzymałaś/trzymałeś partnera za rękę tak długo, aż oboje udawaliście, że to przypadek.","Take a sip of tea if you have ever held your partner's hand for so long that you both pretended it was an accident."),
   BiCard("Łyk herbaty, jeśli kiedykolwiek napisałaś/napisałeś partnerowi kartkę i schowałaś/schowałeś ją tak dobrze, że sam/sama jej nie znalazłaś/znalazłeś.","Take a sip of tea if you have ever written your partner a note and hidden it so well that you could not find it yourself."),
   BiCard("Łyk herbaty, jeśli kiedykolwiek powiedziałaś/powiedziałeś „jeszcze pięć minut” i oboje wstaliście godzinę później.","Take a sip of tea if you have ever said “five more minutes” and you both got up an hour later."),
   BiCard("Łyk herbaty, jeśli kiedykolwiek śmiałaś/śmiałeś się z żartu partnera, zanim zdążył go dokończyć. Możesz też pominąć łyk i opowiedzieć tę historię.","Take a sip of tea if you have ever laughed at your partner's joke before they could finish it. You may also skip the sip and tell that story instead.")
  )),
  PdfGame("slodkie-zetony","Słodkie Żetony","Sweet Tokens",PdfMechanic.MINI,1,listOf(
   BiCard("Zbierz żeton truskawkowy: wymień trzy drobne rzeczy, za które jesteś dziś wdzięczna/wdzięczny partnerowi, zanim stoper odliczy trzydzieści sekund.","Collect a strawberry token: name three small things you are grateful to your partner for today before the timer counts down thirty seconds."),
   BiCard("Wymiana: oddaj dwa żetony cytrynowe, by partner przygotował ci ulubioną herbatę dokładnie tak, jak lubisz.","Exchange: give up two lemon tokens so your partner makes you your favourite tea exactly the way you like it."),
   BiCard("Licytacja o ostatni żeton czekoladowy: licytujcie komplementami, a wygrywa ten, którego komplement wywoła większy uśmiech.","Auction for the last chocolate token: bid with compliments, and whoever's compliment brings the bigger smile wins."),
   BiCard("Zbierz żeton miętowy: zgadnij ulubiony smak lodów partnera; jeśli trafisz, żeton jest twój, jeśli nie, partner dostaje serce.","Collect a mint token: guess your partner's favourite ice-cream flavour; if you are right the token is yours, if not your partner gets a heart."),
   BiCard("Wymiana: za jeden żeton malinowy partner opowiada ci najsłodsze wspomnienie z waszych początków.","Exchange: for one raspberry token your partner tells you the sweetest memory from your early days together."),
   BiCard("Kradzież słodyczy: jeśli masz najwięcej żetonów, oddaj jeden osobie, która ma ich najmniej, wraz z miłym słowem.","Sweet theft: if you have the most tokens, give one to the person who has the fewest, along with a kind word."),
   BiCard("Zbierz żeton karmelowy: ułóż z partnerem rymowankę o waszym wspólnym śniadaniu w mniej niż minutę.","Collect a caramel token: make up a rhyme with your partner about your breakfast together in under a minute."),
   BiCard("Licytacja gestów: wystaw na licytację masaż dłoni; partner licytuje żetonami, ale może też powiedzieć „stop” i licytacja kończy się bez kary.","Gesture auction: put a hand massage up for auction; your partner bids with tokens, but may also say “stop” and the auction ends with no penalty."),
   BiCard("Wymiana: trzy żetony dowolnych smaków zamień na wspólny spacer o zachodzie słońca, który planuje partner.","Exchange: trade three tokens of any flavours for a walk together at sunset, planned by your partner."),
   BiCard("Zbierz żeton waniliowy: przypomnij sobie dokładną datę waszego pierwszego wspólnego zdjęcia albo opowiedz, co na nim było.","Collect a vanilla token: recall the exact date of your first photo together, or describe what was in it."),
   BiCard("Podwójny żeton: jeśli oboje jednocześnie powiecie ten sam smak słodyczy, każde z was dostaje po żetonie.","Double token: if you both say the same sweet flavour at the same time, each of you gets a token."),
   BiCard("Finałowa wymiana: na koniec gry zamień wszystkie żetony na serca — jedno serce za każde dwa żetony, a resztę oddaj partnerowi.","Final exchange: at the end of the game trade all your tokens for hearts — one heart for every two tokens, and give the rest to your partner.")
  )),
  PdfGame("szachy-dla-par","Szachy dla Par","Chess for Couples",PdfMechanic.DUEL,2,listOf(
   BiCard("Pionek: gdy zbijesz pionka partnera, opowiedz mu o małym kroku, który zrobiłaś/zrobiłeś ostatnio dla waszego związku.","Pawn: when you capture your partner's pawn, tell them about a small step you have taken recently for your relationship."),
   BiCard("Skoczek: po ruchu skoczkiem zamień się z partnerem miejscami przy stole, jak figura skacząca przez inne.","Knight: after a knight move, swap seats with your partner at the table, like a piece jumping over others."),
   BiCard("Goniec: gdy twój goniec przejedzie przez całą przekątną, wyślij partnerowi spojrzenie i jeden komplement po przekątnej stołu.","Bishop: when your bishop travels the whole diagonal, send your partner a look and one compliment across the diagonal of the table."),
   BiCard("Wieża: zbicie wieży oznacza, że zbity gracz wybiera piosenkę do wspólnego posłuchania po partii.","Rook: capturing a rook means the player who lost it chooses a song to listen to together after the game."),
   BiCard("Hetman: gdy hetman zbije dowolną figurę, zbijający może poprosić o czuły gest, a partner może się zgodzić albo zaproponować inny.","Queen: when the queen captures any piece, the capturing player may ask for a tender gesture, and their partner may agree or suggest a different one."),
   BiCard("Król: przy każdym ruchu króla powiedz partnerowi jedną rzecz, która daje ci poczucie bezpieczeństwa przy nim/niej.","King: with every king move, tell your partner one thing that makes you feel safe with them."),
   BiCard("Szach: gracz, który ogłasza szacha, musi najpierw powiedzieć partnerowi szczery komplement, inaczej szach się nie liczy.","Check: the player who gives check must first give their partner a sincere compliment, otherwise the check does not count."),
   BiCard("Wyjście z szacha: jeśli obronisz króla, partner podaje ci rękę przez stół i trzyma ją przez trzy sekundy.","Escaping check: if you defend your king, your partner reaches a hand across the table and holds yours for three seconds."),
   BiCard("Roszada: po roszadzie oboje wstajecie i zamieniacie się kubkami, jakbyście zamienili króla z wieżą.","Castling: after castling, you both stand up and swap mugs, as if swapping the king with the rook."),
   BiCard("Promocja pionka: gdy pionek dotrze do ostatniego rzędu, wybierz dla niego nowe imię i opowiedz jego historię w dwóch zdaniach.","Pawn promotion: when a pawn reaches the last rank, choose a new name for it and tell its story in two sentences."),
   BiCard("Bicie w przelocie: jeśli uda ci się bicie w przelocie, zgarnij dwa serca i opowiedz partnerowi o chwili, gdy wasze drogi minęły się po raz pierwszy.","En passant: if you manage an en passant capture, collect two hearts and tell your partner about the moment your paths first crossed."),
   BiCard("Mat: finał partii — zwycięzca wybiera nagrodę z listy ustalonej przed grą, a przegrany może powiedzieć „stop” i wybrać inną z tej listy.","Checkmate: the end of the game — the winner chooses a prize from a list agreed before the game, and the loser may say “stop” and choose a different one from that list.")
  )),
  PdfGame("klub-zarzadzanie","Klub: Zarządzanie","Club Management",PdfMechanic.STORY,2,listOf(
   BiCard("Otwarcie klubu: macie budżet na jeden wieczór — wybieracie koncert kameralny czy degustację deserów dla gości? Uzasadnijcie wybór wspólnie.","Opening the club: you have a budget for one evening — do you choose an intimate concert or a dessert tasting for guests? Justify your choice together."),
   BiCard("Gość specjalny: znana poetka chce wystąpić w waszej kawiarni, ale żąda ciszy i wyłączonych telefonów; jak ogłaszacie to gościom?","Special guest: a well-known poet wants to perform in your café but demands silence and phones switched off; how do you announce this to guests?"),
   BiCard("Budżet miesiąca: wpływy rosną, ale ekspres do kawy wymaga naprawy — naprawiacie od razu czy odkładacie na nowy model?","Monthly budget: income is rising, but the coffee machine needs repair — do you fix it right away or save for a new model?"),
   BiCard("Wydarzenie: planujecie wieczór dla par z muzyką na żywo; wybierzcie motyw przewodni i jedno danie, które będzie jego symbolem.","Event: you are planning an evening for couples with live music; choose a theme and one dish that will be its symbol."),
   BiCard("Trudny gość: stały klient narzeka, że jego ulubiony stolik jest zajęty; jak rozwiązujecie sytuację, by wszyscy wyszli zadowoleni?","Difficult guest: a regular complains that their favourite table is taken; how do you resolve the situation so everyone leaves happy?"),
   BiCard("Nowy pracownik: zatrudniacie baristę — jedno z was prowadzi rozmowę, drugie obserwuje i potem porównujecie wrażenia.","New employee: you are hiring a barista — one of you leads the interview, the other observes, and then you compare impressions."),
   BiCard("Menu sezonowe: jesień w klubie to trzy nowe napoje; wymyślcie nazwy tak romantyczne, by goście chcieli je fotografować.","Seasonal menu: autumn at the club means three new drinks; invent names so romantic that guests will want to photograph them."),
   BiCard("Awaria: w piątkowy wieczór wysiada oświetlenie; decydujecie: świece i akustyczny koncert czy wcześniejsze zamknięcie z przeprosinami?","Breakdown: on Friday evening the lighting fails; you decide: candles and an acoustic concert, or closing early with apologies?"),
   BiCard("Współpraca: lokalna kwiaciarnia proponuje świeże kwiaty na stoły w zamian za reklamę; negocjujcie warunki tak, by obie strony zyskały.","Partnership: a local florist offers fresh flowers for the tables in exchange for advertising; negotiate terms so both sides benefit."),
   BiCard("Rocznica klubu: rok działalności świętujecie z gośćmi; każde z was wybiera jedno wspomnienie, które opowiecie przy mikrofonie.","Club anniversary: you celebrate a year in business with your guests; each of you chooses one memory to share at the microphone."),
   BiCard("Decyzja o remoncie: macie środki na odnowienie tylko jednego kąta — czytelni czy tarasu? Przekonajcie się nawzajem argumentami.","Renovation decision: you have funds to redo only one corner — the reading nook or the terrace? Persuade each other with arguments."),
   BiCard("Wieczór zamknięty: po ostatnim gościu zostajecie sami w klubie; zaplanujcie, jak spędzicie tę godzinę tylko we dwoje.","Closing time: after the last guest leaves, you stay alone in the club; plan how you will spend that hour just the two of you.")
  )),
  PdfGame("pojedynek-czasu","Pojedynek Czasu","Timing Duel",PdfMechanic.MINI,1,listOf(
   BiCard("Zatrzymaj stoper najbliżej pięciu sekund, nie patrząc na ekran; bliższy wynik zdobywa serce.","Stop the timer as close to five seconds as you can without looking at the screen; the closer result earns a heart."),
   BiCard("Tapnij w ekran dokładnie, gdy zapali się zielone serce; falstart oznacza, że partner dostaje punkt.","Tap the screen exactly when the green heart lights up; a false start means your partner gets the point."),
   BiCard("Runda szeptu: przez dziesięć sekund mów partnerowi komplementy, a on liczy, ile zdążyłaś/zdążyłeś powiedzieć.","Whisper round: for ten seconds, say compliments to your partner while they count how many you managed."),
   BiCard("Zatrzymaj stoper najbliżej siedmiu i pół sekundy, licząc w myślach w rytmie waszej ulubionej piosenki.","Stop the timer as close to seven and a half seconds as you can, counting in your head to the rhythm of your favourite song."),
   BiCard("Tapnij na sygnał dźwiękowy, ale tylko jeśli usłyszysz dzwonek, a nie stuknięcie; pomyłka oddaje turę partnerowi.","Tap on the sound signal, but only if you hear a bell and not a knock; a mistake gives the turn to your partner."),
   BiCard("Runda spojrzeń: patrzcie sobie w oczy i tapnijcie jednocześnie, gdy oboje poczujecie, że minęło dziesięć sekund.","Gazing round: look into each other's eyes and tap at the same time when you both feel ten seconds have passed."),
   BiCard("Zatrzymaj stoper najbliżej trzech sekund jedną ręką, drugą trzymając dłoń partnera.","Stop the timer as close to three seconds as you can with one hand, holding your partner's hand with the other."),
   BiCard("Seria refleksu: trzy sygnały pod rząd — tapnij przy każdym sercu, ale pomiń gwiazdkę; komplet bez błędu to dwa serca.","Reflex series: three signals in a row — tap at each heart but skip the star; a flawless set is worth two hearts."),
   BiCard("Zatrzymaj stoper najbliżej dwunastu sekund, opowiadając w tym czasie partnerowi o swoim dniu.","Stop the timer as close to twelve seconds as you can while telling your partner about your day."),
   BiCard("Tapnij dokładnie w chwili, gdy partner mrugnie; macie po trzy próby, a każde trafienie to punkt.","Tap exactly at the moment your partner blinks; you each have three attempts, and every hit is a point."),
   BiCard("Runda finałowa: oboje zatrzymujecie stoper najbliżej dziesięciu sekund, a przegrany wybiera wspólną nagrodę z ustalonej listy.","Final round: you both stop the timer as close to ten seconds as you can, and the loser chooses a shared prize from an agreed list."),
   BiCard("Wyczucie rytmu: partner stuka rytm na stole przez pięć sekund, a ty tapnij, gdy uznasz, że minęło kolejne pięć.","Sense of rhythm: your partner taps a rhythm on the table for five seconds, and you tap when you think another five have passed.")
  )),
  PdfGame("loch-przygod","Loch Przygód","Dungeon of Adventures",PdfMechanic.GRID,2,listOf(
   BiCard("Komnata Szeptów: przesuńcie pionek o jedno pole i przez minutę mówcie do siebie wyłącznie szeptem, każde jedno miłe zdanie.","Chamber of Whispers: move your pawn one square and for one minute speak to each other only in whispers, one kind sentence each."),
   BiCard("Skarb za kamiennymi drzwiami: odgadnij, który palec partnera ukrywa wyimaginowany klucz, a trafienie daje wam 2 serca.","Treasure behind stone doors: guess which of your partner's fingers hides the imaginary key, and a correct guess earns you 2 hearts."),
   BiCard("Pułapka miękkich poduszek: następne pole możecie przejść tylko trzymając się za ręce; jeśli wolicie, powiedzcie stop i obejdźcie ją bez kary.","Soft-pillow trap: you may cross the next square only while holding hands; if you prefer, say stop and walk around it with no penalty."),
   BiCard("Studnia życzeń na środku siatki: każde wrzuca do niej jedno wspólne życzenie na ten tydzień i zapisuje je w telefonie.","Wishing well in the middle of the grid: each of you drops in one shared wish for this week and saves it on the phone."),
   BiCard("Mapa jest poszarpana: partner opisuje drogę do skarbu trzema wskazówkami, a ty rysujesz ją palcem na ekranie lub stole.","The map is torn: your partner describes the way to the treasure in three clues, and you trace it with your finger on the screen or table."),
   BiCard("Komnata luster: naśladujcie nawzajem swoje miny przez pięć rund, a kto pierwszy się roześmieje, oddaje drugiemu punkt.","Chamber of mirrors: mimic each other's facial expressions for five rounds, and whoever laughs first gives the other a point."),
   BiCard("Złoty klucz wisi za wysoko: wymyślcie razem, jak wasze postacie sięgną go bez magii, a najlepszy pomysł nagrodźcie sercem.","The golden key hangs too high: invent together how your characters will reach it without magic, and reward the best idea with a heart."),
   BiCard("Cichy korytarz: przejdźcie trzy pola w całkowitej ciszy, porozumiewając się tylko gestami; pomyłka cofa was o jedno pole.","Silent corridor: cross three squares in complete silence, communicating only with gestures; a mistake moves you back one square."),
   BiCard("Skarbczyk wspomnień: otwórzcie go, opowiadając każde jedno wspólne wspomnienie, którego dawno nie przywoływaliście.","Memory chest: open it by each telling one shared memory you have not recalled in a long time."),
   BiCard("Most linowy nad przepaścią: zanim wejdziecie, ustalcie hasło bezpieczeństwa, które zawsze zatrzymuje grę i pozwala pominąć zadanie.","Rope bridge over a chasm: before you step on, agree on a safety word that always pauses the game and lets you skip a task."),
   BiCard("Komnata zagadek: jedno układa zagadkę o waszej ulubionej wspólnej rzeczy, drugie ma trzy próby i może prosić o podpowiedź.","Riddle chamber: one of you makes up a riddle about your favourite shared thing, the other has three tries and may ask for a hint."),
   BiCard("Boss finałowy, Strażnik Drzwi: pokonacie go tylko, gdy każde powie, za co jest dziś wdzięczne drugiemu, a potem wspólnie wybierzecie nagrodę.","Final boss, the Door Keeper: you will defeat him only when each of you says what you are grateful to the other for today, then you choose a reward together.")
  )),
  PdfGame("opowiesc-rpg","Opowieść RPG","RPG Tale",PdfMechanic.STORY,2,listOf(
   BiCard("Rozdział pierwszy, karczma na rozdrożu: twoja postać ma Urok 3 i Odwagę 2; wybierz powitanie, które partner oceni sercem albo prośbą o inną wersję.","Chapter one, an inn at the crossroads: your character has Charm 3 and Courage 2; choose a greeting your partner will rate with a heart or a request for another version."),
   BiCard("Spotkanie z wędrownym bardem: zaśpiewajcie razem refren znanej piosenki, a wasze Zaufanie rośnie o 1 punkt.","Meeting a travelling bard: sing the chorus of a known song together, and your Trust grows by 1 point."),
   BiCard("Dialog przy ognisku: zapytaj postać partnera, czego się boi w podróży, i odpowiedz tylko jako swoja postać, bez przerywania.","Dialogue by the campfire: ask your partner's character what they fear on the journey, and answer only as your character, without interrupting."),
   BiCard("Odpoczynek w gaju: przez dwie minuty nic nie róbcie poza spokojnym oddychaniem obok siebie; każde może w każdej chwili powiedzieć stop.","Rest in a grove: for two minutes do nothing but breathe calmly beside each other; either of you may say stop at any moment."),
   BiCard("Test Odwagi: twoja postać musi przeprosić strażnika mostu; odegranie przeprosin szczerze daje wam przepustkę i 2 punkty.","Courage test: your character must apologise to the bridge guard; playing the apology sincerely earns you a pass and 2 points."),
   BiCard("Rozdroże bez drogowskazów: każde proponuje inny kierunek fabuły, a potem negocjujecie wybór, aż oboje powiecie tak.","Crossroads without signposts: each of you proposes a different direction for the story, then you negotiate the choice until you both say yes."),
   BiCard("Spotkanie z uzdrowicielką: wymieńcie po jednej rzeczy, która naprawdę pomaga wam odpocząć, i dopiszcie je do ekwipunku drużyny.","Meeting a healer: name one thing each that truly helps you rest, and add them to the party's equipment."),
   BiCard("Tawerna pełna plotek: wymyślcie plotkę o waszych postaciach, która jest miła i zupełnie nieprawdziwa, a partner zgaduje, co w niej zmyśliliście.","A tavern full of rumours: invent a rumour about your characters that is kind and completely untrue, and your partner guesses what you made up."),
   BiCard("Rozdział drugi, list z domu: przeczytaj na głos wymyślony list od bliskiej osoby twojej postaci i zdecyduj, czy odpiszesz od razu.","Chapter two, a letter from home: read aloud an invented letter from someone close to your character and decide whether to reply at once."),
   BiCard("Walka na słowa z rycerzem: wymieniajcie komplementy jak ciosy, aż jedno zabraknie pomysłów; przegrany ustępuje drogi z uśmiechem.","A battle of words with a knight: trade compliments like blows until one of you runs out of ideas; the loser yields the road with a smile."),
   BiCard("Nocleg pod gwiazdami: wasze postacie dzielą się jednym marzeniem, a wy dopisujecie je do kroniki jako cel następnego rozdziału.","A night under the stars: your characters share one dream, and you write it into the chronicle as the goal of the next chapter."),
   BiCard("Finał rozdziału: podsumujcie przygodę trzema zdaniami każde, przyznajcie sobie tytuły i zdecydujcie, czy gracie dalej, czy robicie przerwę.","End of the chapter: sum up the adventure in three sentences each, award each other titles, and decide whether to play on or take a break.")
  )),
  PdfGame("symulator-zycia","Symulator Życia we Dwoje","Life Simulator for Two",PdfMechanic.STORY,1,listOf(
   BiCard("Pierwsze mieszkanie: macie budżet 100 punktów; każde wybiera jedną rzecz, bez której dom nie byłby wasz, i uzasadnia wybór.","First flat: you have a budget of 100 points; each of you chooses one thing without which the home would not feel yours, and explains the choice."),
   BiCard("Zepsuta pralka w poniedziałek: zdecydujcie, kto dzwoni po pomoc, kto robi herbatę, a kto odkłada pranie bez narzekania.","A broken washing machine on Monday: decide who calls for help, who makes tea, and who puts the laundry aside without complaining."),
   BiCard("Oferta pracy w innym mieście: każde nazywa jedną korzyść i jeden koszt przeprowadzki, a decyzję odkładacie do jutra.","A job offer in another city: each of you names one benefit and one cost of moving, and you postpone the decision until tomorrow."),
   BiCard("Adoptujecie kota ze schroniska: wymyślcie mu imię, ulubione miejsce do spania i pierwszą zasadę domową, na którą oboje się zgadzacie.","You adopt a cat from a shelter: invent its name, its favourite sleeping spot, and the first house rule you both agree on."),
   BiCard("Budżet na wakacje jest o połowę mniejszy: przeprojektujcie wyjazd tak, by nadal był wyjątkowy, zachowując jedną wspólną atrakcję.","Your holiday budget is half as big: redesign the trip so it still feels special, keeping one shared attraction."),
   BiCard("Sąsiad prosi o pomoc w noszeniu mebli: ustalcie, ile czasu możecie oddać w tym tygodniu, nie rezygnując z własnego odpoczynku.","A neighbour asks for help carrying furniture: agree how much time you can give this week without giving up your own rest."),
   BiCard("Dzień wypłaty: każde przeznacza symboliczną kwotę na przyjemność drugiego i zgaduje, co sprawiłoby mu radość.","Payday: each of you sets aside a symbolic amount for the other's pleasure and guesses what would bring them joy."),
   BiCard("Goście zapowiadają się za godzinę: podzielcie zadania tak, by każde miało też dziesięć minut tylko dla siebie przed ich przyjściem.","Guests announce themselves in an hour: split the tasks so each of you also gets ten minutes just for yourself before they arrive."),
   BiCard("Roślina na parapecie marnieje: potraktujcie ją jak metaforę waszego tygodnia i nazwijcie, czego potrzebuje więcej — światła, wody czy spokoju.","The plant on the windowsill is wilting: treat it as a metaphor for your week and name what it needs more of — light, water, or calm."),
   BiCard("Wspólny kalendarz pęka w szwach: wybierzcie jedno wydarzenie do odwołania lub przełożenia, bez poczucia winy i bez kary za odmowę.","Your shared calendar is bursting: choose one event to cancel or postpone, without guilt and without any penalty for saying no."),
   BiCard("Remont kuchni przeciąga się o miesiąc: wymyślcie prosty posiłek z jednej patelni i zjedzcie go przy świecach lub lampce.","The kitchen renovation drags on for another month: invent a simple one-pan meal and eat it by candlelight or lamplight."),
   BiCard("Rocznica w symulatorze: zapiszcie trzy decyzje z tej rozgrywki, które chcielibyście przenieść do prawdziwego życia, i jedną, którą odrzucacie.","Anniversary in the simulator: write down three decisions from this game you would like to bring into real life, and one you reject.")
  )),
  PdfGame("klocki-wiezy","Klocki Wieży","Tower Blocks",PdfMechanic.MINI,1,listOf(
   BiCard("Poziom pierwszy: połóż klocek tak, by wieża była jak najszersza u podstawy, a partner ocenia stabilność w skali serc.","Level one: place a block so the tower is as wide as possible at the base, and your partner rates its stability in hearts."),
   BiCard("Klocek w kształcie serca: można go położyć tylko po powiedzeniu partnerowi jednej rzeczy, którą w nim lubicie.","Heart-shaped block: it may be placed only after telling your partner one thing you like about them."),
   BiCard("Niestabilny poziom: dokładajcie klocki wyłącznie jedną ręką, a drugą trzymajcie za plecami; stop zatrzymuje turę bez utraty punktów.","Unstable level: add blocks using only one hand, keeping the other behind your back; stop pauses the turn without losing points."),
   BiCard("Wiatr nad wieżą: partner delikatnie dmucha z boku, a ty masz dziesięć sekund, by ustawić klocek i cofnąć rękę.","Wind over the tower: your partner blows gently from the side, and you have ten seconds to place the block and withdraw your hand."),
   BiCard("Klocek lustrzany: połóż go dokładnie tak, jak partner położył poprzedni, i sprawdźcie, czy wieża nadal stoi prosto.","Mirror block: place it exactly as your partner placed the previous one, and check whether the tower still stands straight."),
   BiCard("Poziom szeptów: podczas układania wolno mówić tylko szeptem, a głośniejsze słowo kosztuje jedno serce.","Whisper level: while stacking you may speak only in a whisper, and a louder word costs one heart."),
   BiCard("Dwa klocki naraz: każde trzyma jeden klocek i na znak kładziecie je jednocześnie, negocjując wcześniej, który będzie niżej.","Two blocks at once: each of you holds one block and on a signal you place them at the same time, negotiating beforehand which will go lower."),
   BiCard("Klocek z zakazem: wylosujcie kolor, którego nie wolno użyć przez trzy tury, i zaplanujcie obejście tego ograniczenia.","Forbidden block: draw a colour that may not be used for three turns, and plan a way around that limitation."),
   BiCard("Pomiar wysokości: zmierzcie wieżę dłonią lub telefonem i zapiszcie wspólny rekord, który spróbujecie pobić w następnej rundzie.","Measuring the height: measure the tower with a hand or phone and record your shared record to try to beat in the next round."),
   BiCard("Klocek równowagi: przed położeniem powiedz, co dziś pomaga ci zachować równowagę, a partner dokłada własny sposób.","Balance block: before placing it, say what helps you keep your balance today, and your partner adds their own way."),
   BiCard("Ostatni klocek przed szczytem: zdecydujcie wspólnie, czy ryzykujecie jeszcze jeden poziom, czy kończycie z obecnym rekordem.","Last block before the top: decide together whether to risk one more level or finish with your current record."),
   BiCard("Wieża runęła albo stoi: niezależnie od wyniku każde nazywa jeden ruch partnera, który był szczególnie udany, i przyznaje mu serce.","The tower fell or stands: whatever the result, each of you names one move by your partner that was especially good and awards it a heart.")
  )),
  PdfGame("randka-symulator","Symulator Randki","Dating Simulator",PdfMechanic.STORY,1,listOf(
   BiCard("Wybór miejsca: kawiarnia, spacer nad rzeką czy księgarnia? Każde broni jednej opcji zdaniem, a potem wybieracie wspólnie.","Choosing a place: a café, a walk by the river, or a bookshop? Each of you defends one option in a sentence, then you choose together."),
   BiCard("Pierwsze zdanie postaci: zacznij rozmowę od pytania o coś, co widać wokół, a partner odpowiada jako postać z symulatora.","Your character's first line: start the conversation with a question about something visible around you, and your partner answers as a character in the simulator."),
   BiCard("Kelner pomylił zamówienie: zareagujcie uprzejmie i z humorem, a reakcja partnera decyduje, czy dostajecie dodatkowe serce.","The waiter mixed up the order: react politely and with humour, and your partner's reaction decides whether you earn an extra heart."),
   BiCard("Dialog o hobby: zapytaj postać partnera o jej pasję i dopytaj dwa razy, zanim opowiesz o swojej.","Dialogue about hobbies: ask your partner's character about their passion and ask two follow-up questions before talking about yours."),
   BiCard("Deszcz przerywa spacer: wybierzcie — bieg pod daszek, parasol z jednej kurtki czy przeczekanie w bramie; każde może zawetować opcję.","Rain interrupts the walk: choose — running under an awning, an umbrella made from one jacket, or waiting in a gateway; either of you may veto an option."),
   BiCard("Postać partnera jest zmęczona: zaproponuj zakończenie randki wcześniej bez rozczarowania i sprawdź, jak zareaguje.","Your partner's character is tired: suggest ending the date early without disappointment and see how they react."),
   BiCard("Wybór muzyki w tle: każde proponuje jeden utwór na tę scenę i tłumaczy, jaki nastrój ma wprowadzić.","Choosing background music: each of you proposes one track for this scene and explains what mood it should create."),
   BiCard("Niezręczna cisza: macie trzydzieści sekund, by zamienić ją w grę — na przykład wymieniając ulubione słowa na literę R.","An awkward silence: you have thirty seconds to turn it into a game — for example, naming favourite words starting with the letter R."),
   BiCard("Pytanie o granice: postać pyta, czy może wziąć cię za rękę; odpowiedz zgodnie z własnym komfortem, a odmowa też daje punkt za szczerość.","A question about boundaries: the character asks if they may hold your hand; answer according to your own comfort, and a refusal also earns a point for honesty."),
   BiCard("Wspólne zdjęcie na pamiątkę: ustawcie miny jak na okładce filmu romantycznego, ale zdjęcie robicie tylko za zgodą obojga.","A souvenir photo together: pose as if for a romantic film cover, but take the photo only with both of you agreeing."),
   BiCard("Droga powrotna: każde wybiera, czy postacie idą dłuższą malowniczą trasą, czy krótszą, i negocjujecie finał sceny.","The way back: each of you chooses whether the characters take the longer scenic route or the shorter one, and you negotiate the scene's ending."),
   BiCard("Zakończenie zależne od wyborów: podsumujcie, które trzy decyzje najbardziej wpłynęły na nastrój randki, i nadajcie jej tytuł jak rozdziałowi.","An ending shaped by choices: sum up which three decisions most influenced the mood of the date, and give it a title like a chapter.")
  )),
  PdfGame("ukryte-detale","Ukryte Detale","Hidden Details",PdfMechanic.GRID,1,listOf(
   BiCard("Na ilustracji rynku ukryto pięć czerwonych detali: kto pierwszy wskaże trzy, dostaje serce, a drugi dostaje podpowiedź.","Five red details are hidden in the market illustration: whoever points out three first gets a heart, and the other gets a clue."),
   BiCard("Szukajcie detalu, który nie pasuje do epoki sceny, i wyjaśnijcie, dlaczego właśnie on rzuca się w oczy.","Look for a detail that does not fit the scene's era, and explain why that one stands out."),
   BiCard("Mapa ogrodu: znajdźcie ukryte serce wśród liści; wolno prosić o podpowiedź „ciepło–zimno”, ale kosztuje ona punkt.","Garden map: find the hidden heart among the leaves; you may ask for a 'warm–cold' hint, but it costs a point."),
   BiCard("Na zdjęciu pokoju policzcie wszystkie przedmioty w kształcie koła, a wynik porównajcie dopiero po odliczeniu do trzech.","In the photo of the room, count all the round objects, and compare your results only after counting to three."),
   BiCard("Ukryty napis: odszukajcie słowo wplecione w ornament i ułóżcie z nim zdanie o waszym wieczorze.","Hidden inscription: find the word woven into the ornament and make a sentence about your evening using it."),
   BiCard("Detal na krawędzi: przeszukajcie rogi ilustracji, bo tam ukryto klucz; kto go znajdzie, wybiera następną mapę.","Detail on the edge: search the corners of the illustration, because a key is hidden there; whoever finds it chooses the next map."),
   BiCard("Dwie prawie identyczne sceny: znajdźcie trzy różnice, współpracując, a czas mierzycie wspólnie bez rywalizacji.","Two almost identical scenes: find three differences working together, timing yourselves jointly without competing."),
   BiCard("Zwierzę w kamuflażu: wskażcie ukrytego kota na mapie lasu; jeśli po minucie go nie ma, karta przechodzi dalej bez kary.","An animal in camouflage: point out the hidden cat on the forest map; if it is not found after a minute, the card moves on with no penalty."),
   BiCard("Skarb pod schodami: podążajcie za trzema podpowiedziami partnera, który zna miejsce, ale nie może wskazywać palcem.","Treasure under the stairs: follow three clues from your partner, who knows the place but may not point with a finger."),
   BiCard("Detal dźwiękowy: zamknijcie oczy i nazwijcie trzy odgłosy z otoczenia, których wcześniej nie zauważaliście.","A sound detail: close your eyes and name three sounds around you that you had not noticed before."),
   BiCard("Ostatni brakujący element układanki: opiszcie go tak dokładnie, by partner mógł go narysować bez patrzenia na obrazek.","The last missing puzzle piece: describe it so precisely that your partner could draw it without looking at the picture."),
   BiCard("Finał poszukiwań: każde wybiera ulubiony znaleziony detal i mówi, dlaczego właśnie ten zapamięta z tej rundy.","End of the search: each of you chooses a favourite detail you found and says why that one will stay in your memory from this round.")
  )),
  PdfGame("glebokie-pytania","Głębokie Pytania","Deep Questions",PdfMechanic.DECK,1,listOf(
   BiCard("Kiedy ostatnio poczułeś lub poczułaś, że naprawdę cię słucham, i co wtedy zrobiłem lub zrobiłam inaczej niż zwykle?","When did you last feel that I truly listened to you, and what did I do differently than usual then?"),
   BiCard("Która wartość jest dla ciebie nienegocjowalna w związku, a którą jesteś gotów lub gotowa negocjować w codziennych sprawach?","Which value is non-negotiable for you in a relationship, and which are you willing to negotiate in everyday matters?"),
   BiCard("Czego najbardziej obawiasz się w naszej przyszłości i co mogłoby tę obawę choć trochę zmniejszyć?","What do you fear most about our future, and what could lessen that fear at least a little?"),
   BiCard("Jakie marzenie odkładasz od dawna i jak mógłbym lub mogłabym wesprzeć jego pierwszy, mały krok?","What dream have you been putting off for a long time, and how could I support its first small step?"),
   BiCard("Słuchanie bez przerywania: opowiedz o dniu, który cię ukształtował, a partner przez trzy minuty tylko słucha i potem streszcza.","Listening without interrupting: talk about a day that shaped you, while your partner only listens for three minutes and then summarises."),
   BiCard("W czym czujesz się ode mnie najbardziej różny lub różna i dlaczego ta różnica bywa dla nas siłą?","In what way do you feel most different from me, and why can that difference be a strength for us?"),
   BiCard("Jak wygląda dla ciebie dobre przeproszenie — co musi się w nim znaleźć, byś poczuł lub poczuła, że jest szczere?","What does a good apology look like to you — what must it contain for you to feel it is sincere?"),
   BiCard("Które wspomnienie z nami chciałbyś lub chciałabyś przeżyć jeszcze raz dokładnie tak samo i dlaczego?","Which memory with us would you like to live through again exactly the same way, and why?"),
   BiCard("Możesz pominąć to pytanie bez wyjaśniania: co w twojej rodzinie pochodzenia chcesz powtórzyć, a czego świadomie nie powtarzasz?","You may skip this question without explaining: what from your family of origin do you want to repeat, and what do you consciously not repeat?"),
   BiCard("Gdybyśmy mieli rok bez ograniczeń finansowych, co zmieniłbyś lub zmieniłabyś w naszym życiu jako pierwsze?","If we had a year without financial limits, what would you change in our life first?"),
   BiCard("Jak chcesz, żebym reagował lub reagowała, gdy jesteś smutny lub smutna — pocieszać, słuchać czy dać przestrzeń?","How do you want me to react when you are sad — comfort you, listen, or give you space?"),
   BiCard("Za co w naszym związku jesteś najbardziej wdzięczny lub wdzięczna, choć rzadko mówisz o tym na głos?","What in our relationship are you most grateful for, even though you rarely say it aloud?")
  )),
  PdfGame("quiz-wiedzy","Quiz Wiedzy o Bliskości","Closeness Knowledge Quiz",PdfMechanic.QUIZ,2,listOf(
   BiCard("Co najlepiej pomaga, gdy partner mówi „stop” podczas gry? A) Namawiać do kontynuacji B) Zatrzymać się od razu i zapytać, czego potrzebuje C) Obrazić się","What helps most when your partner says 'stop' during a game? A) Persuade them to continue B) Stop at once and ask what they need C) Take offence"),
   BiCard("Zgoda na jedną rzecz oznacza: A) Zgodę na wszystko B) Zgodę tylko na tę rzecz, którą można wycofać C) Zgodę na zawsze","Consent to one thing means: A) Consent to everything B) Consent only to that thing, which can be withdrawn C) Consent forever"),
   BiCard("Aktywne słuchanie to: A) Przerywanie dobrymi radami B) Powtarzanie własnymi słowami, co się usłyszało C) Patrzenie w telefon","Active listening is: A) Interrupting with good advice B) Repeating in your own words what you heard C) Looking at your phone"),
   BiCard("Gdy granice partnera różnią się od twoich, najlepiej: A) Przekonać go lub ją B) Uszanować je i poszukać wspólnego rozwiązania C) Ignorować temat","When your partner's boundaries differ from yours, it is best to: A) Persuade them B) Respect them and look for a shared solution C) Ignore the topic"),
   BiCard("Komunikat „ja” zaczyna się od: A) „Ty zawsze…” B) „Czuję…, gdy…” C) „Wszyscy wiedzą, że…”","An 'I' statement begins with: A) 'You always…' B) 'I feel… when…' C) 'Everyone knows that…'"),
   BiCard("Pominięcie karty bez kary pomaga, bo: A) Psuje grę B) Buduje poczucie bezpieczeństwa i zaufanie C) Daje przewagę","Skipping a card without penalty helps because: A) It spoils the game B) It builds a sense of safety and trust C) It gives an advantage"),
   BiCard("Po kłótni naprawę najlepiej zacząć od: A) Ciszy przez tydzień B) Nazwania własnej części odpowiedzialności C) Wypominania dawnych błędów","After an argument, repair is best begun by: A) Silence for a week B) Naming your own part of the responsibility C) Bringing up old mistakes"),
   BiCard("Bliskość emocjonalna rośnie głównie dzięki: A) Wielkim gestom raz w roku B) Małym, regularnym gestom uwagi C) Porównywaniu się z innymi parami","Emotional closeness grows mainly thanks to: A) Grand gestures once a year B) Small, regular gestures of attention C) Comparing yourselves with other couples"),
   BiCard("Gdy nie rozumiesz reakcji partnera, warto: A) Zgadywać najgorsze B) Zapytać wprost i wysłuchać odpowiedzi C) Udawać, że nic się nie stało","When you do not understand your partner's reaction, it is worth: A) Guessing the worst B) Asking directly and listening to the answer C) Pretending nothing happened"),
   BiCard("Negocjowanie granic powinno odbywać się: A) Pod presją czasu B) Spokojnie, z prawem każdej strony do odmowy C) Tylko żartem","Negotiating boundaries should happen: A) Under time pressure B) Calmly, with each side having the right to refuse C) Only as a joke"),
   BiCard("Docenianie partnera działa najlepiej, gdy jest: A) Ogólne i rzadkie B) Konkretne i szczere C) Warunkowe","Appreciating your partner works best when it is: A) General and rare B) Specific and sincere C) Conditional"),
   BiCard("Czas osobno w związku jest: A) Zagrożeniem B) Naturalną częścią równowagi razem i osobno C) Karą","Time apart in a relationship is: A) A threat B) A natural part of the balance between together and apart C) A punishment")
  )),
  PdfGame("generator-pomyslow","Generator Pomysłów","Idea Generator",PdfMechanic.DECK,2,listOf(
   BiCard("Kategoria: spacer, ograniczenie: bez telefonu. Wymyślcie trasę na dwadzieścia minut z jednym przystankiem, który wybierze partner.","Category: a walk, limitation: no phone. Invent a twenty-minute route with one stop chosen by your partner."),
   BiCard("Kategoria: kuchnia, ograniczenie: tylko trzy składniki. Zaplanujcie przekąskę i nadajcie jej nazwę jak w eleganckiej restauracji.","Category: kitchen, limitation: only three ingredients. Plan a snack and give it a name as in an elegant restaurant."),
   BiCard("Kategoria: muzyka, ograniczenie: rok waszego poznania. Zróbcie listę trzech utworów z tamtego czasu i posłuchajcie jednego.","Category: music, limitation: the year you met. Make a list of three tracks from that time and listen to one."),
   BiCard("Kategoria: domowe kino, ograniczenie: film krótszy niż dziewięćdziesiąt minut. Każde proponuje tytuł, a los rozstrzyga remis.","Category: home cinema, limitation: a film shorter than ninety minutes. Each of you proposes a title, and chance breaks the tie."),
   BiCard("Kategoria: twórczość, ograniczenie: papier i jeden kolor. Narysujcie nawzajem portrety w pięć minut, bez oceniania efektu.","Category: creativity, limitation: paper and one colour. Draw portraits of each other in five minutes, without judging the result."),
   BiCard("Kategoria: wspomnienia, ograniczenie: tylko zdjęcia z telefonu. Wybierzcie trzy i opowiedzcie, co działo się tuż przed każdym z nich.","Category: memories, limitation: only photos from your phone. Choose three and tell what happened just before each of them."),
   BiCard("Kategoria: ruch, ograniczenie: bez wychodzenia z pokoju. Wymyślcie dziesięciominutową sekwencję rozciągania, którą poprowadzi jedno z was.","Category: movement, limitation: without leaving the room. Invent a ten-minute stretching sequence led by one of you."),
   BiCard("Kategoria: niespodzianka, ograniczenie: zero wydatków. Każde przygotowuje drobiazg z tego, co już macie w domu; stop oznacza rezygnację bez żalu.","Category: surprise, limitation: zero spending. Each of you prepares a small thing from what you already have at home; stop means opting out without regret."),
   BiCard("Kategoria: rozmowa, ograniczenie: pytania tylko o przyszłość. Wymyślcie po trzy pytania o wasze życie za pięć lat.","Category: conversation, limitation: questions only about the future. Invent three questions each about your life in five years."),
   BiCard("Kategoria: gra, ograniczenie: zasady wymyślone w minutę. Stwórzcie grę z kartkami i punktami, którą da się skończyć w kwadrans.","Category: a game, limitation: rules invented in one minute. Create a game with slips of paper and points that can be finished in fifteen minutes."),
   BiCard("Kategoria: relaks, ograniczenie: światło tylko jednej lampy. Zaplanujcie kwadrans ciszy, herbaty i wygodnych poduszek.","Category: relaxation, limitation: light from only one lamp. Plan fifteen minutes of quiet, tea, and comfortable cushions."),
   BiCard("Kategoria: planowanie, ograniczenie: jeden weekend w miesiącu. Zaprojektujcie wymarzony weekend i wybierzcie jeden element do realizacji.","Category: planning, limitation: one weekend a month. Design your dream weekend and choose one element to make happen.")
  )),
  PdfGame("czas-dla-siebie","Czas dla Siebie","Time for Yourself",PdfMechanic.DAILY,1,listOf(
   BiCard("Zaplanuj trzydzieści minut tylko dla siebie w tym tygodniu i powiedz partnerowi, jak może ci w tym pomóc, nie przeszkadzając.","Plan thirty minutes just for yourself this week and tell your partner how they can help you with that without disturbing you."),
   BiCard("Wesprzyj hobby partnera: zapytaj, czego potrzebuje — czasu, miejsca czy towarzystwa — i wybierzcie jedną konkretną formę wsparcia.","Support your partner's hobby: ask what they need — time, space, or company — and choose one concrete form of support."),
   BiCard("Równowaga razem i osobno: każde nazywa jedną rzecz, którą woli robić samo, i jedną, którą woli robić razem, bez oceniania.","Balance of together and apart: each of you names one thing you prefer to do alone and one you prefer to do together, without judging."),
   BiCard("Wieczór regeneracji: wybierz kąpiel, książkę albo drzemkę, a partner przejmuje na ten czas domowe obowiązki.","A regeneration evening: choose a bath, a book, or a nap, while your partner takes over household duties for that time."),
   BiCard("Napisz listę trzech małych przyjemności, które nic nie kosztują, i zaznacz tę, którą zrealizujesz jutro.","Write a list of three small pleasures that cost nothing, and mark the one you will do tomorrow."),
   BiCard("Partner ma czas dla siebie, a ty masz ochotę na rozmowę: zaproponuj termin później i dotrzymaj ciszy, jeśli się zgodzi.","Your partner is having time to themselves and you feel like talking: suggest a time later and keep the quiet if they agree."),
   BiCard("Zrób porządek w jednym małym miejscu, które jest tylko twoje — szufladzie, półce albo folderze — i pokaż efekt, jeśli chcesz.","Tidy one small place that is only yours — a drawer, a shelf, or a folder — and show the result if you want to."),
   BiCard("Wyjdź na samotny spacer bez celu na kwadrans, a po powrocie opowiedz partnerowi jedną zauważoną rzecz.","Go for a solitary aimless walk for fifteen minutes, and on your return tell your partner one thing you noticed."),
   BiCard("Możesz pominąć tę kartę: opowiedz, po czym poznajesz, że potrzebujesz przerwy, zanim zmęczenie zamieni się w irytację.","You may skip this card: tell how you recognise that you need a break before tiredness turns into irritation."),
   BiCard("Zapytaj partnera, które jego hobby chciałbyś lub chciałabyś lepiej zrozumieć, i umówcie się na krótką prezentację.","Ask your partner which of their hobbies you would like to understand better, and arrange a short presentation."),
   BiCard("Ustalcie sygnał „potrzebuję chwili”, który nie oznacza odrzucenia, i przećwiczcie jego użycie w spokojnej sytuacji.","Agree on a signal for 'I need a moment' that does not mean rejection, and practise using it in a calm situation."),
   BiCard("Podsumujcie tydzień: każde mówi, czy miało dość czasu dla siebie, i wspólnie korygujecie plan na następny tydzień.","Sum up the week: each of you says whether you had enough time for yourself, and together you adjust the plan for next week.")
  )),
  PdfGame("ryzyko-nagroda","Ryzyko i Nagroda","Risk and Reward",PdfMechanic.DUEL,2,listOf(
   BiCard("Wybierz: bezpieczne serce za przytulenie teraz albo ryzykuj podwójne, jeśli zgadniesz, co partner myśli o waszym pierwszym spotkaniu.","Choose: a safe heart for a hug now, or risk double if you guess what your partner thinks about your first meeting."),
   BiCard("Zadeklaruj blef albo prawdę: powiedz komplement, a partner zgaduje, czy wymyśliłeś go na poczekaniu. Trafiony blef to dwa serca dla zgadującego.","Declare bluff or truth: give a compliment and your partner guesses whether you made it up on the spot. A caught bluff earns the guesser two hearts."),
   BiCard("Możesz wycofać się w porę i zachować jedno serce, albo zostać i wykonać zadanie partnera: opowiedzieć waszą historię w 30 sekund.","You may withdraw in time and keep one heart, or stay and complete your partner's task: tell your story in 30 seconds."),
   BiCard("Postaw jedno serce na to, że partner wybierze taniec zamiast masażu dłoni. Jeśli przegrasz, serce przechodzi do niego.","Bet one heart that your partner will choose a dance over a hand massage. If you lose, the heart goes to them."),
   BiCard("Ryzykuj: zadaj pytanie, na które boisz się odpowiedzi, ale partner może powiedzieć stop i oddać Ci bezpieczne serce bez kary.","Take a risk: ask a question whose answer you fear, but your partner may say stop and give you a safe heart with no penalty."),
   BiCard("Podwójna stawka: utrzymaj kontakt wzrokowy przez minutę bez śmiechu. Uda się — dwa serca, przerwiesz — zero.","Double stakes: hold eye contact for a minute without laughing. Succeed for two hearts, break it for zero."),
   BiCard("Partner proponuje wymianę: oddajesz serce, dostajesz wybór następnej karty. Przyjmujesz, czy ryzykujesz losowanie w ciemno?","Your partner offers a trade: you give up a heart and get to choose the next card. Do you accept, or risk drawing blind?"),
   BiCard("Bezpieczna opcja to wyznanie drobnej wdzięczności. Ryzykowna to wyznanie marzenia, którego jeszcze nie znasz — nagroda to trzy serca.","The safe option is expressing a small gratitude. The risky one is sharing a dream you do not yet know — the reward is three hearts."),
   BiCard("Zgadnij, czy partner woli poranek czy wieczór z Tobą i uzasadnij. Błąd kosztuje Cię serce, trafienie daje dwa.","Guess whether your partner prefers mornings or evenings with you and explain why. A miss costs you a heart, a hit earns two."),
   BiCard("Możesz podbić stawkę komplementem szeptanym do ucha, jeśli partner wyrazi zgodę. Odmowa kończy rundę bez straty punktów.","You may raise the stakes with a compliment whispered in their ear if your partner agrees. A refusal ends the round with no loss of points."),
   BiCard("Wycofaj się teraz z jednym sercem albo zostań na pojedynek na najpiękniejsze wspomnienie — zwycięzcę wybiera ten, kto przegrał poprzednią rundę.","Withdraw now with one heart or stay for a duel of the loveliest memory — the winner is chosen by whoever lost the previous round."),
   BiCard("Ostatnia karta: postaw wszystkie serca na jedno zdanie, które sprawi, że partner się uśmiechnie. Możesz też spasować i zachować wynik.","Final card: bet all your hearts on one sentence that will make your partner smile. You may also pass and keep your score.")
  )),
  PdfGame("inkluzywne-talie","Talie dla Każdej Pary","Decks for Every Couple",PdfMechanic.DECK,2,listOf(
   BiCard("Wybierzcie razem talię na dziś: czułą, zabawną albo odkrywczą. Każde z was ma prawo veta bez wyjaśniania.","Choose today's deck together: tender, playful, or exploratory. Each of you has a veto with no need to explain."),
   BiCard("Karta uniwersalna: powiedzcie sobie nawzajem, jak lubicie być nazywani, gdy jesteście tylko we dwoje.","Universal card: tell each other what you like to be called when it is just the two of you."),
   BiCard("Niezależnie od talii: opiszcie idealny wspólny wieczór w domu, każde po jednym zdaniu, na zmianę.","Whatever the deck: describe your ideal evening at home together, one sentence each, taking turns."),
   BiCard("Zamieńcie role inicjatora: osoba, która zwykle proponuje plany, dziś tylko odpowiada tak, nie albo stop.","Swap initiator roles: the person who usually suggests plans today only answers yes, no, or stop."),
   BiCard("Wybierz kartę z talii dopasowanej do waszej pary i przeczytaj ją neutralnie, zastępując imiona waszymi.","Pick a card from the deck suited to your couple and read it neutrally, replacing the names with your own."),
   BiCard("Powiedzcie, co w waszym związku działa najlepiej, a co chcielibyście delikatnie zmienić. Słuchajcie bez przerywania.","Say what works best in your relationship and what you would gently like to change. Listen without interrupting."),
   BiCard("Każde z was losuje pytanie i może je pominąć, wybierając zamiast tego wspólne zdjęcie do albumu.","Each of you draws a question and may skip it, choosing a shared photo for your album instead."),
   BiCard("Ustalcie wasze słowo stop na dziś i potwierdźcie, że działa w każdej talii i w każdej chwili.","Agree on your stop word for today and confirm that it works in every deck and at any moment."),
   BiCard("Opowiedzcie o miejscu, w którym oboje czujecie się sobą najbardziej. Zaplanujcie powrót tam w tym miesiącu.","Talk about a place where you both feel most yourselves. Plan a return there this month."),
   BiCard("Wymieńcie się kartami: wykonaj zadanie przeznaczone dla partnera, a on wykona Twoje, jeśli oboje się zgadzacie.","Swap cards: do the task meant for your partner and they do yours, if you both agree."),
   BiCard("Stwórzcie własną kartę do talii: jedno zdanie zadania, które pasuje tylko do was. Zapiszcie ją na później.","Create your own deck card: a one-sentence task that fits only the two of you. Save it for later."),
   BiCard("Zakończcie wyborem: która talia była dziś najbliższa waszemu nastrojowi i dlaczego? Przyznajcie sobie po sercu za szczerość.","Finish with a choice: which deck matched your mood best today and why? Award each other a heart for honesty.")
  )),
  PdfGame("atlas-pozycji","Atlas Pozycji Przytulenia","Atlas of Embrace Positions",PdfMechanic.DECK,3,listOf(
   BiCard("Pozycja łyżeczki na kanapie: ułóżcie się wygodnie na dwie minuty i oceńcie wygodę od 1 do 10.","Spooning on the couch: settle in comfortably for two minutes and rate the comfort from 1 to 10."),
   BiCard("Głowa na kolanach partnera, jeśli wyraża zgodę. Opowiedz o swoim dniu, patrząc w sufit.","Head on your partner's lap, if they agree. Talk about your day while looking at the ceiling."),
   BiCard("Siedzenie plecami do siebie na podłodze: poczujcie oddech drugiej osoby i zsynchronizujcie go na minutę.","Sitting back to back on the floor: feel each other's breathing and sync it for a minute."),
   BiCard("Przytulenie na stojąco przy oknie: jedno z was wybiera widok, drugie opisuje, co w nim lubi.","A standing hug by the window: one of you chooses the view, the other describes what they like about it."),
   BiCard("Pozycja fotelowa: siedzicie obok, nogi splecione pod kocem, każde z kubkiem herbaty. Oceńcie ciepło i bliskość.","Armchair position: sit side by side with legs entwined under a blanket, each with a mug of tea. Rate the warmth and closeness."),
   BiCard("Leżenie głowa przy głowie w przeciwne strony: szepczcie sobie plany na weekend.","Lying head to head in opposite directions: whisper your weekend plans to each other."),
   BiCard("Przytulenie z boku podczas czytania: jedna osoba czyta akapit na głos, druga słucha z głową na jej ramieniu.","A side hug while reading: one person reads a paragraph aloud, the other listens with their head on their shoulder."),
   BiCard("Pozycja taneczna bez muzyki: kołyszcie się powoli, aż któreś powie stop albo zmieni tempo.","A dance position without music: sway slowly until one of you says stop or changes the tempo."),
   BiCard("Siedzenie naprzeciw siebie, kolana się stykają: wymieńcie trzy rzeczy, które w sobie podziwiacie.","Sitting facing each other, knees touching: name three things you admire in each other."),
   BiCard("Atlasowy wybór: partner pokazuje pozycję z listy, a Ty możesz ją przyjąć, zmodyfikować albo pominąć bez kary.","Atlas choice: your partner shows a position from the list and you may accept it, modify it, or skip it with no penalty."),
   BiCard("Przytulenie po przebudzeniu, nawet jeśli jest wieczór: udawajcie, że to poranek i powiedzcie sobie dzień dobry.","A just-woke-up hug, even if it is evening: pretend it is morning and say good morning to each other."),
   BiCard("Ulubiona pozycja z atlasu wraca na finał: zostańcie w niej, aż timer odliczy trzy minuty ciszy.","Your favourite atlas position returns for the finale: stay in it until the timer counts three minutes of silence.")
  )),
  PdfGame("zamkniete-drzwi","Za Zamkniętymi Drzwiami","Behind Closed Doors",PdfMechanic.BOARD,2,listOf(
   BiCard("Pole Kuchnia: przygotujcie razem coś prostego, a kucharz wybiera muzykę. Klucz do salonu za wspólne sprzątnięcie blatu.","Kitchen square: make something simple together while the cook chooses the music. Earn the living room key by clearing the counter together."),
   BiCard("Pole Salon: usiądźcie na kanapie i opowiedzcie film, który chcielibyście obejrzeć we dwoje. Rzut decyduje, kto wybiera tytuł.","Living Room square: sit on the couch and describe a film you would like to watch together. A roll decides who picks the title."),
   BiCard("Pole Balkon: wyjdźcie na chwilę, jeśli pogoda pozwala, i nazwijcie trzy dźwięki wieczoru. Brak balkonu — otwórzcie okno.","Balcony square: step out for a moment if the weather allows and name three sounds of the evening. No balcony — open a window."),
   BiCard("Zamknięte drzwi do sypialni otwierają się tylko za zgodą obojga. W środku: rozmowa o snach, bez telefonów.","The closed bedroom door opens only with both partners' consent. Inside: talk about dreams, with no phones."),
   BiCard("Pole Przedpokój: powitajcie się tak, jakbyście wracali po długiej podróży. Najlepsze powitanie dostaje klucz.","Hallway square: greet each other as if returning from a long journey. The best greeting earns a key."),
   BiCard("Pole Łazienka: umyjcie sobie nawzajem ręce ciepłą wodą i porozmawiajcie o rytuałach relaksu. Prywatność każdego jest nienaruszalna.","Bathroom square: wash each other's hands with warm water and talk about relaxation rituals. Each person's privacy is inviolable."),
   BiCard("Trafiliście na drzwi z kluczem partnera: może on je otworzyć, zostawić zamknięte albo powiedzieć stop i cofnąć was o pole.","You reached a door with your partner's key: they may open it, leave it closed, or say stop and move you back a square."),
   BiCard("Pole Gabinet: pokażcie sobie jedno zdjęcie lub notatkę z pracy, z której jesteście dumni. Bez oceniania.","Study square: show each other one photo or note from work that you are proud of. No judging."),
   BiCard("Pole Jadalnia: nakryjcie stół tylko dla was dwojga, nawet do herbaty. Świeca lub lampka tworzy nastrój.","Dining Room square: set the table just for the two of you, even for tea. A candle or lamp sets the mood."),
   BiCard("Skrót przez spiżarnię: wymieńcie ulubione smaki dzieciństwa. Zgadnięcie smaku partnera daje dodatkowy ruch.","Shortcut through the pantry: name your favourite childhood flavours. Guessing your partner's flavour grants an extra move."),
   BiCard("Ostatnie drzwi prowadzą na taras wyobraźni: opiszcie dom, w którym chcielibyście mieszkać za dziesięć lat.","The last door leads to an imaginary terrace: describe the home you would like to live in ten years from now."),
   BiCard("Meta w salonie: policzcie klucze i serca. Zwycięzca wybiera, które drzwi otworzycie jutro jako pierwsze.","Finish in the living room: count your keys and hearts. The winner chooses which door you will open first tomorrow.")
  )),
  PdfGame("flirt-karty","Flirt: Karty","Flirt: Cards",PdfMechanic.DECK,2,listOf(
   BiCard("Spojrzenie przez pokój: utrzymaj kontakt wzrokowy, aż partner się uśmiechnie albo odwróci wzrok. Tempo ustala osoba patrząca.","A look across the room: hold eye contact until your partner smiles or looks away. The person looking sets the pace."),
   BiCard("Komplement z zaczepką: pochwal coś, co partner zrobił dziś, i dodaj żartobliwe wyzwanie na jutro.","A compliment with a tease: praise something your partner did today and add a playful challenge for tomorrow."),
   BiCard("Zatańczcie do jednej piosenki w kuchni. Możecie przerwać w każdej chwili słowem stop, bez utraty serc.","Dance to one song in the kitchen. You may stop at any moment with the word stop, without losing hearts."),
   BiCard("Napisz na kartce krótką wiadomość flirtu i podaj ją tak, jakbyście byli nieznajomymi w kawiarni.","Write a short flirty note and hand it over as if you were strangers in a café."),
   BiCard("Partner wybiera tempo: wolne spojrzenia, szybkie komplementy albo taniec. Dostosuj się do jego wyboru.","Your partner chooses the pace: slow glances, quick compliments, or dancing. Adapt to their choice."),
   BiCard("Powiedz komplement, którego nigdy wcześniej nie wypowiedziałeś na głos. Partner odpowiada tylko uśmiechem.","Say a compliment you have never spoken aloud before. Your partner replies only with a smile."),
   BiCard("Zaczepka słowna: dokończ zdanie „Gdybym Cię dziś poznał, to...” w dwóch wersjach — miłej i odważniejszej.","A verbal tease: finish the sentence 'If I met you today, I would...' in two versions — sweet and bolder."),
   BiCard("Wymieńcie się rolami: osoba zwykle cichsza prowadzi flirt przez trzy minuty, druga tylko reaguje.","Swap roles: the usually quieter person leads the flirt for three minutes, the other only reacts."),
   BiCard("Karta pauzy: przytulcie się bez słów i zdecydujcie, czy chcecie przyspieszyć, czy zwolnić grę.","Pause card: hug without words and decide whether you want to speed up or slow down the game."),
   BiCard("Opisz, co w partnerze przyciągnęło Twoją uwagę po raz pierwszy. Dodaj, co przyciąga Cię dziś.","Describe what first caught your attention about your partner. Add what attracts you today."),
   BiCard("Flirt na odległość stołu: przesuwajcie do siebie serwetkę z coraz milszym słowem, aż zabraknie miejsca.","Flirting across the table: slide a napkin toward each other with an ever kinder word until you run out of space."),
   BiCard("Finałowy taniec przy przygaszonym świetle, jeśli oboje się zgadzacie. Zakończcie ukłonem i sercem dla każdego.","A final dance in dim light, if you both agree. End with a bow and a heart for each of you.")
  )),
  PdfGame("ty-i-ja","Ty i Ja","You and Me",PdfMechanic.DECK,2,listOf(
   BiCard("Ty i Ja: każde zapisuje ulubioną porę roku partnera. Zgadnięcie daje serce, pomyłka — rozmowę o tym, dlaczego.","You and Me: each of you writes down your partner's favourite season. A correct guess earns a heart, a miss earns a conversation about why."),
   BiCard("Znajdźcie jedną podobną cechę i jedną różnicę, która was wzmacnia. Nazwijcie je na głos.","Find one similarity and one difference that makes you stronger. Name them aloud."),
   BiCard("Wspólny wybór: macie dziesięć minut na zaplanowanie randki za darmo. Każde proponuje połowę planu.","A shared choice: you have ten minutes to plan a free date. Each of you proposes half the plan."),
   BiCard("Ty mówisz „kawa”, Ja odpowiadam pierwszym skojarzeniem. Zamieńcie się po pięciu słowach.","You say 'coffee', I reply with the first association. Swap after five words."),
   BiCard("Porównajcie wasze poranki: kto wstaje pierwszy i co mogłoby sprawić, że poranek będzie milszy dla obojga?","Compare your mornings: who gets up first and what could make mornings kinder for both of you?"),
   BiCard("Każde wybiera piosenkę, która opisuje waszą parę. Posłuchajcie fragmentów i wyjaśnijcie wybór.","Each of you chooses a song that describes your couple. Listen to excerpts and explain your choice."),
   BiCard("Ty i Ja w przyszłości: opiszcie siebie za pięć lat w jednym zdaniu każde. Możecie pominąć kartę bez kary.","You and Me in the future: describe yourselves in five years in one sentence each. You may skip this card with no penalty."),
   BiCard("Zgadnij, co partner wybrałby na deser, a potem przygotujcie lub zamówcie to razem, jeśli się da.","Guess what your partner would choose for dessert, then make or order it together if you can."),
   BiCard("Wymieńcie trzy wspólne wspomnienia i ułóżcie je od najzabawniejszego do najbardziej wzruszającego.","Name three shared memories and rank them from funniest to most touching."),
   BiCard("Jedno z was jest przewodnikiem, drugie turystą po waszym mieszkaniu. Przewodnik pokazuje ulubione miejsce partnera.","One of you is the guide, the other a tourist in your home. The guide shows your partner's favourite spot."),
   BiCard("Powiedzcie, czego nauczyliście się od siebie w tym roku. Podziękujcie sobie konkretnie.","Say what you have learned from each other this year. Thank each other specifically."),
   BiCard("Zakończcie wspólnym zdaniem: „Ty i Ja to...” — każde dopisuje trzy słowa, aż powstanie wasze motto.","Finish with a shared sentence: 'You and Me is...' — each adds three words until you have your motto.")
  )),
  PdfGame("uwodzenie","Uwodzenie: Talia","Seduction Deck",PdfMechanic.DECK,2,listOf(
   BiCard("Zadbaj o atmosferę: przygaś światło, włącz cichą muzykę i zapytaj partnera, czy taki nastrój mu odpowiada.","Set the atmosphere: dim the light, put on quiet music, and ask your partner whether this mood suits them."),
   BiCard("Zapach wieczoru: wybierzcie razem zapach świecy lub herbaty, który kojarzy się wam z bliskością.","Scent of the evening: choose together a candle or tea scent that you associate with closeness."),
   BiCard("Powolny gest za zgodą: podaj partnerowi dłoń i poczekaj, aż sam zdecyduje, czy ją ująć.","A slow gesture with consent: offer your partner your hand and wait for them to decide whether to take it."),
   BiCard("Opisz głosem, jakbyś czytał wiersz, co w partnerze zachwyca Cię dziś najbardziej.","Describe in a voice as if reading a poem what delights you most about your partner today."),
   BiCard("Muzyka prowadzi: każde wybiera utwór, przy którym chcecie się kołysać. Możecie powiedzieć stop w każdej chwili.","Music leads: each of you chooses a track to sway to. You may say stop at any moment."),
   BiCard("Przygotuj miejsce do siedzenia dla partnera: poduszka, koc i ulubiony napój. Zaproś go gestem.","Prepare a seat for your partner: a cushion, a blanket, and a favourite drink. Invite them with a gesture."),
   BiCard("Szeptana obietnica: powiedz cicho jedną miłą rzecz, którą zrobisz dla partnera w tym tygodniu.","A whispered promise: quietly say one kind thing you will do for your partner this week."),
   BiCard("Partner ustala granice na dziś: rozmowa, taniec, przytulenie czy cisza. Uszanuj wybór bez negocjacji nacisku.","Your partner sets today's boundaries: conversation, dancing, hugging, or silence. Respect the choice without pressuring."),
   BiCard("Powolne spojrzenie i uśmiech przez stół, jakbyście spotykali się pierwszy raz. Przedstaw się na nowo.","A slow look and smile across the table, as if meeting for the first time. Introduce yourself anew."),
   BiCard("Zaproponuj masaż dłoni z kremem o ulubionym zapachu, tylko jeśli partner wyraźnie się zgodzi.","Offer a hand massage with a favourite-scented cream, only if your partner clearly agrees."),
   BiCard("Opowiedzcie o miejscu, w którym chcielibyście spędzić romantyczny wieczór, i zaplanujcie jego domową wersję.","Talk about a place where you would like a romantic evening and plan a home version of it."),
   BiCard("Zakończcie podziękowaniem za zaufanie: każde mówi, co sprawiło, że czuło się bezpiecznie i wyjątkowo.","End by thanking each other for trust: each says what made them feel safe and special.")
  )),
  PdfGame("gierki-malzenskie","Gierki Małżeńskie po Polsku","Polish Couple Games",PdfMechanic.DECK,2,listOf(
   BiCard("Niedzielny obiad: ustalcie menu jak u babci, a każde wybiera jedno danie. Pierogi liczą się podwójnie w sercach.","Sunday dinner: plan a menu like at grandma's, each choosing one dish. Pierogi count double in hearts."),
   BiCard("Działka marzeń: narysujcie na kartce waszą działkę z hamakiem i grządką pomidorów. Kto podlewa, kto odpoczywa?","Dream allotment: draw your plot with a hammock and a tomato bed. Who waters and who rests?"),
   BiCard("Spacer nad Wisłą, nawet w wyobraźni: opiszcie trasę od mostu do kawiarni i zatrzymajcie się na komplement.","A walk by the Vistula, even in imagination: describe the route from the bridge to a café and pause for a compliment."),
   BiCard("Lepienie pierogów na czas: kto ulepi najładniejszy kształt z plasteliny lub ciasta, wygrywa serce.","Making pierogi against the clock: whoever shapes the prettiest one from play dough or pastry wins a heart."),
   BiCard("Polskie przysłowie o miłości: wymyślcie własne, zabawne i czułe, i zapiszcie je na lodówce.","A Polish proverb about love: invent your own, funny and tender, and stick it on the fridge."),
   BiCard("Herbata z cytryną i rozmowa o wakacjach nad Bałtykiem: każde wybiera plażę i wspomnienie.","Tea with lemon and talk of Baltic holidays: each chooses a beach and a memory."),
   BiCard("Kto lepiej pamięta rodzinne urodziny? Quiz z dat, a pomyłka kosztuje wspólne mycie naczyń.","Who remembers family birthdays better? A date quiz, and a mistake costs you washing up together."),
   BiCard("Wieczór przy polskim filmie: wybierzcie tytuł z młodości i opowiedzcie, z kim go oglądaliście.","An evening with a Polish film: choose a title from your youth and say who you watched it with."),
   BiCard("Zakupy na targu: każde ma wyobrażone 50 zł i kupuje partnerowi coś miłego. Uzasadnijcie wybór.","Market shopping: each has an imagined 50 zł and buys something nice for their partner. Explain your choice."),
   BiCard("Możecie pominąć kartę o teściach bez kary i wybrać zamiast tego wspólne zdjęcie z rodzinnego albumu.","You may skip the in-laws card with no penalty and choose a shared photo from the family album instead."),
   BiCard("Jesienny spacer po lesie: nazwijcie grzyby, których nie zbieracie, i liście, które chcielibyście zachować.","An autumn forest walk: name mushrooms you do not pick and leaves you would like to keep."),
   BiCard("Finał przy serniku: podzielcie kawałek sprawiedliwie, a ostatnie okruszki należą do tego, kto powie najmilszą rzecz.","A cheesecake finale: share a slice fairly, and the last crumbs go to whoever says the kindest thing.")
  )),
  PdfGame("ceremonia-ai","Ceremonia AI i Gadżetów","AI Ceremony and Gadgets",PdfMechanic.DECK,3,listOf(
   BiCard("Mistrz ceremonii ogłasza otwarcie wieczoru: aplikacja losuje kolejność, a wy potwierdzacie granice i słowo stop.","The master of ceremonies opens the evening: the app draws the order and you confirm boundaries and the stop word."),
   BiCard("Głośnik gra waszą piosenkę, a timer odlicza dwie minuty tańca. Dane zostają tylko na waszym telefonie.","The speaker plays your song while the timer counts two minutes of dancing. Data stays only on your phone."),
   BiCard("Lampki zmieniają kolor na ciepły: każde mówi, jaki nastrój chce na resztę wieczoru. Aplikacja zapisuje wybór lokalnie.","The lights turn warm: each of you says what mood you want for the rest of the evening. The app saves the choice locally."),
   BiCard("Żartobliwy pomiar pulsu za zgodą: przyłóżcie palce do nadgarstków i zgadnijcie, czy serce bije szybciej po komplementcie.","A playful pulse check with consent: place fingers on wrists and guess whether the heart beats faster after a compliment."),
   BiCard("Ceremonia herbaty prowadzona przez aplikację: kroki na ekranie, rozmowa tylko między wami, bez wysyłania nagrań.","An app-led tea ceremony: steps on screen, conversation only between you, with no recordings sent anywhere."),
   BiCard("Gadżet losuje kartę, ale każde z was może ją odrzucić jednym dotknięciem bez kary.","The gadget draws a card, but each of you may reject it with one tap and no penalty."),
   BiCard("Timer ciszy: przez minutę patrzycie na siebie, a aplikacja tylko odlicza czas i nie zapisuje obrazu.","Silence timer: look at each other for a minute while the app only counts time and records no image."),
   BiCard("Mistrz ceremonii proponuje toast sokiem: każde wznosi kubek za jedną wspólną rzecz z tego tygodnia.","The master of ceremonies proposes a juice toast: each raises a mug to one shared thing from this week."),
   BiCard("Lampka pulsuje powoli jak oddech: oddychajcie razem, aż światło zgaśnie. Przerwijcie, gdy któreś powie stop.","The lamp pulses slowly like breathing: breathe together until the light fades. Stop whenever either of you says stop."),
   BiCard("Aplikacja zadaje pytanie, a odpowiedź zostaje w pokoju: czego życzycie sobie na kolejny miesiąc?","The app asks a question and the answer stays in the room: what do you wish for each other next month?"),
   BiCard("Ceremonia podziękowań: głośnik cichnie, a każde dziękuje partnerowi za konkretną drobnostkę.","Gratitude ceremony: the speaker fades and each thanks their partner for a specific small thing."),
   BiCard("Zamknięcie ceremonii: aplikacja podsumowuje serca lokalnie, a wy wybieracie, czy zapisać wieczór w dzienniku.","Closing the ceremony: the app totals hearts locally and you choose whether to save the evening in your journal.")
  )),
  PdfGame("sceny-wyobrazni","Sceny Wyobraźni VR","VR Imagination Scenes",PdfMechanic.STORY,2,listOf(
   BiCard("Wirtualna plaża o zachodzie słońca: opiszcie piasek, fale i to, gdzie siadacie. Wybierzcie dialog na powitanie.","A virtual beach at sunset: describe the sand, waves, and where you sit. Choose your greeting dialogue."),
   BiCard("Bal w pałacu wyobraźni: każde opisuje strój partnera i pierwszy taniec. Możecie zmienić scenę słowem stop.","A ball in an imaginary palace: each describes their partner's outfit and first dance. You may change the scene with the word stop."),
   BiCard("Statek kosmiczny tylko dla was dwojga: wybierzcie planetę docelową i nazwę statku. Kapitanem jest osoba, która przegrała poprzednią scenę.","A spaceship for just the two of you: choose your destination planet and the ship's name. The captain is whoever lost the previous scene."),
   BiCard("Kawiarnia w Paryżu bez biletów: zamówcie wyobrażone desery i prowadźcie rozmowę jak na pierwszej randce.","A Paris café without tickets: order imaginary desserts and talk as if on a first date."),
   BiCard("Zamek na wzgórzu w deszczu: schrońcie się w bibliotece i wybierzcie książkę, która otwiera tajemne drzwi.","A hilltop castle in the rain: shelter in the library and choose a book that opens a secret door."),
   BiCard("Podwodne miasto świateł: opisujcie na zmianę, co widzicie za oknem łodzi. Każde zdanie daje serce.","An underwater city of lights: take turns describing what you see through the boat window. Each sentence earns a heart."),
   BiCard("Wybór w scenie: most linowy nad kanionem albo łódź po rzece? Uzasadnijcie i przejdźcie razem w wyobraźni.","A scene choice: a rope bridge over a canyon or a boat down the river? Explain and cross together in imagination."),
   BiCard("Teatr pustej sceny: improwizujcie dialog zakochanych listonoszy, którzy gubią najważniejszy list.","An empty stage theatre: improvise a dialogue of postmen in love who lose the most important letter."),
   BiCard("Ogród na dachu wieżowca: posadźcie wyobrażone drzewo i nazwijcie je waszym imieniem.","A rooftop garden on a skyscraper: plant an imaginary tree and name it after the two of you."),
   BiCard("Pociąg nocny przez góry: wybierzcie przedział, widok za oknem i rozmowę szeptem, by nie obudzić współpasażerów.","A night train through the mountains: choose your compartment, the view, and a whispered conversation so as not to wake fellow passengers."),
   BiCard("Wyspa, na której czas zwalnia: każde decyduje, co robi przez pierwszą godzinę, a partner dopisuje drugą.","An island where time slows down: each decides what to do in the first hour and their partner adds the second."),
   BiCard("Powrót z VR: zdejmijcie wyobrażone gogle, przytulcie się i wybierzcie scenę, którą chcecie przeżyć naprawdę.","Returning from VR: remove your imaginary headsets, hug, and choose a scene you want to experience for real.")
  ))
 )
 // Punkt 114: talia kazdej gry pogłębiona do 24 autorskich kart PL/EN.
 // Punkt 123: talia pogłębiona do 48 kart PL/EN (PdfCards123, +24 na grę).
 val games: List<PdfGame> = baseGames.map { g ->
  g.copy(cards = g.cards + (PdfCards114.extra[g.id] ?: emptyList()) +
      (PdfCards123.extra[g.id] ?: emptyList())) }
 fun byId(id:String):PdfGame?=games.firstOrNull{it.id==id}
 val ids:Set<String> get()=games.map{it.id}.toSet()
}

/** Sesja dowolnej gry z PDF-ow: tury para/grupa pass-and-play, serca,
 *  pominięcie bez kary, zwycięzca. Online: ten sam id w rejestrze. */
data class PdfGameSession(
    val gameId:String, val playerNames:List<String>,
    val turn:Int=0, val cardIndex:Int=0,
    val hearts:List<Int> =playerNames.map{0},
    val done:Int=0, val skipped:Int=0, val extra:Int=0
){
    init{ require(playerNames.size in 2..8){"2-8 players"}
          require(PdfGames112.byId(gameId)!=null){"unknown game"} }
    val game:PdfGame get()=PdfGames112.byId(gameId)!!
    val activePlayer:String get()=playerNames[turn%playerNames.size]
    val currentCard:BiCard get()=game.cards[cardIndex%game.cards.size]
    fun complete(points:Int=2):PdfGameSession{
        val i=turn%playerNames.size
        return copy(turn=turn+1,cardIndex=cardIndex+1,done=done+1,
            hearts=hearts.mapIndexed{j,h->if(j==i)h+points.coerceIn(0,5) else h})}
    fun skip():PdfGameSession=copy(turn=turn+1,cardIndex=cardIndex+1,skipped=skipped+1)
    val winner:String? get(){ val m=hearts.maxOrNull()?:return null
        return if(m>0&&hearts.count{it==m}==1)playerNames[hearts.indexOf(m)] else null }
}

/** Kampania Legacy: 8 tur, sekretna misja + 2 karty akcji na gracza. */
object LegacyCampaign{
    const val ROUNDS=8
    fun missionIndex(seed:Long,player:Int,round:Int,deckSize:Int):Int=
        (((seed+player*31L+round*17L)%deckSize)+deckSize).toInt()%deckSize
    fun actionIndexes(seed:Long,player:Int,round:Int,deckSize:Int):List<Int> =
        listOf(missionIndex(seed+7,player,round,deckSize),missionIndex(seed+13,player,round,deckSize))
    fun levelName(level:Int,polish:Boolean):String=when(level.coerceIn(1,3)){
        1->if(polish)"Romantyczny" else "Romantic"
        2->if(polish)"Negocjowany" else "Negotiated"
        else->if(polish)"Zamiana ról" else "Switch"}
}

/** Double-blind: dopasowanie tylko przy obopólnej zgodzie. */
data class DoubleBlindSession(val ideas:List<BiCard>,
    val answersA:Map<Int,String> =emptyMap(), val answersB:Map<Int,String> =emptyMap()){
    fun answer(player:Int,index:Int,value:String):DoubleBlindSession=
        if(player==0)copy(answersA=answersA+(index to value)) else copy(answersB=answersB+(index to value))
    val matches:List<Int> get()=ideas.indices.filter{
        answersA[it]=="yes"&&answersB[it]=="yes"}
    val maybes:List<Int> get()=ideas.indices.filter{
        answersA[it] in listOf("yes","maybe")&&answersB[it] in listOf("yes","maybe")&&it !in matches}
}

/** Kombinatoryka scenariuszy: kto x co x gdzie x jak długo. */
object ScenarioCombinatorics{
    val who=listOf("ja","Ty","oboje","los")
    val what=listOf("rozmowa","masaż dłoni","taniec","wspomnienie","plan randki","komplement","gra karciana","herbata")
    val where=listOf("salon","kuchnia","balkon","spacer","sypialnia","park")
    val howLong=listOf("5 minut","15 minut","30 minut","cały wieczór")
    val total:Int get()=who.size*what.size*where.size*howLong.size
    fun pick(seed:Long):List<String>{
        var v=((seed%total)+total)%total
        val a=who[(v%who.size).toInt()];v/=who.size
        val b=what[(v%what.size).toInt()];v/=what.size
        val c=where[(v%where.size).toInt()];v/=where.size
        return listOf(a,b,c,howLong[(v%howLong.size).toInt()])}
}

/** Saper: mina nie kończy gry, losuje łagodne zadanie. */
data class SweeperSession(val size:Int=5,val mines:Set<Int> =setOf(3,7,11,18,22),
    val revealed:Set<Int> =emptySet(),val flagged:Set<Int> =emptySet(),val tasksDrawn:Int=0){
    fun reveal(cell:Int):SweeperSession=
        if(cell in revealed||cell in flagged)this
        else copy(revealed=revealed+cell,tasksDrawn=tasksDrawn+if(cell in mines)1 else 0)
    fun flag(cell:Int):SweeperSession=
        copy(flagged=if(cell in flagged)flagged-cell else flagged+cell)
    fun neighbours(cell:Int):Int{
        val x=cell%size;val y=cell/size;var n=0
        for(dx in -1..1)for(dy in -1..1){
            val nx=x+dx;val ny=y+dy
            if(nx in 0 until size&&ny in 0 until size&&(ny*size+nx) in mines)n++}
        return n}
    val cleared:Boolean get()=revealed.size>=size*size-mines.size
}

/** Wieża zręczności: tolerancja maleje z poziomem. */
object TowerDexterity{
    fun tolerance(level:Int):Int=(50-level.coerceIn(0,20)*2).coerceAtLeast(5)
    fun placed(level:Int,offset:Int):Boolean=kotlin.math.abs(offset)<=tolerance(level)
}

/** Szachy dla par (lite): bicie = karta zadania; ruchy figur walidowane. */
object ChessLite{
    fun canMove(piece:Char,from:Int,to:Int):Boolean{
        if(from==to||from !in 0..63||to !in 0..63)return false
        val dx=kotlin.math.abs(to%8-from%8);val dy=kotlin.math.abs(to/8-from/8)
        return when(piece.lowercaseChar()){
            'r'->dx==0||dy==0
            'b'->dx==dy
            'q'->dx==0||dy==0||dx==dy
            'n'->(dx==1&&dy==2)||(dx==2&&dy==1)
            'k'->dx<=1&&dy<=1
            'p'->dx<=1&&dy==1
            else->false}}
}

/** Ekonomia wyzwań: budżet serc, kupowanie wyzwań. */
data class ChallengeEconomy(val budget:Int=20,val owned:List<String> =emptyList()){
    fun buy(id:String,price:Int):ChallengeEconomy=
        if(price<0||price>budget||id in owned)this
        else copy(budget=budget-price,owned=owned+id)
}

/** Dedukcja listu: zgadnij rangę karty partnera. */
data class LetterDeduction(val secretRank:Int,val guesses:List<Int> =emptyList()){
    fun guess(rank:Int):LetterDeduction=copy(guesses=guesses+rank)
    val solved:Boolean get()=guesses.lastOrNull()==secretRank
    val hint:String get()=when{
        guesses.isEmpty()->""
        solved->"trafione"
        (guesses.last())<secretRank->"wyżej"
        else->"niżej"}
}

/** Synchronizacja: oboje muszą podać tę samą sekwencję. */
object SyncMini{
    fun sequence(seed:Long,length:Int):List<Int> =
        (0 until length).map{(((seed+it*7)%4)+4).toInt()%4}
    fun matched(seed:Long,length:Int,a:List<Int>,b:List<Int>):Boolean=
        a==sequence(seed,length)&&b==a
}

/** Farma: sadź, podlewaj, zbieraj; pory roku rotują. */
data class FarmSession(val plots:List<Int> =List(9){0},val season:Int=0,val harvested:Int=0){
    fun act(plot:Int):FarmSession{
        if(plot !in plots.indices)return this
        val next=plots.toMutableList();var h=harvested
        when(next[plot]){0->next[plot]=1;1->next[plot]=2;2->{next[plot]=0;h++}}
        return copy(plots=next,harvested=h)}
    fun nextSeason():FarmSession=copy(season=(season+1)%4)
}

/** Tabela pokrycia PDF-ów: każda pozycja ma odpowiednik albo jawny powód. */
data class CoverageEntry(val source:String,val position:String,
    val gameId:String,val statusBefore:String,val note:String)
object PdfCoverage{
    val entries:List<CoverageEntry> = listOf(
     CoverageEntry("Sto Gier","1. Mindful intimacy card deck","existing:wspomnienia","CZESCIOWA","talia rozmowy była, bez uważności jako mechaniki"),
     CoverageEntry("Sto Gier","2. Talk/Flirt/Dare","existing:rozmawiaj-flirtuj","PELNA",""),
     CoverageEntry("Sto Gier","3. Hygge game","existing:hygge","PELNA","talia Hygge"),
     CoverageEntry("Sto Gier","4. Love Letter deduction","list-dedukcji","BRAK",""),
     CoverageEntry("Sto Gier","5. Codenames Duet","duet-slow-siatka","CZESCIOWA","Duet Słów bez siatki"),
     CoverageEntry("Sto Gier","6. Fog of Love","existing:mgla","CZESCIOWA","scenki bez celów postaci"),
     CoverageEntry("Sto Gier","7. Haven co-op video","synchronizacja-dwojga","BRAK","mini-gra synchronizacji"),
     CoverageEntry("Sto Gier","8. It Takes Two","synchronizacja-dwojga","BRAK","mini-gra synchronizacji"),
     CoverageEntry("Sto Gier","9. Unravel Two","synchronizacja-dwojga","BRAK","mini-gra synchronizacji"),
     CoverageEntry("Sto Gier","10. Stardew co-op farm","farma-we-dwoje","BRAK","mini-farma"),
     CoverageEntry("Sto Gier","11. Paired app","pytanie-codziennie","CZESCIOWA","Pytanie Dnia bez serii"),
     CoverageEntry("Sto Gier","12. Love Nudge","jezyki-milosci","BRAK",""),
     CoverageEntry("Sto Gier","13. Agape daily","pytanie-codziennie","CZESCIOWA",""),
     CoverageEntry("Sto Gier","14. Gottman decks","existing:most","PELNA","Most Zrozumienia"),
     CoverageEntry("Sto Gier","15. Spicer swipe","podwojna-zgoda","CZESCIOWA","Mapa Granic bez double-blind"),
     CoverageEntry("Sto Gier","16. Monogamy board","plansza-wieczoru","CZESCIOWA","Podróż we Dwoje podobna"),
     CoverageEntry("Sto Gier","17. Sex Roulette","existing:ruletka","PELNA","Ruletka Wieczoru"),
     CoverageEntry("Sto Gier","18. Intimacy board","plansza-wieczoru","CZESCIOWA",""),
     CoverageEntry("Sto Gier","19. Sexopoly economy","ekonomia-wyzwan","BRAK",""),
     CoverageEntry("Sto Gier","20. Behind Closed Doors","zamkniete-drzwi","BRAK",""),
     CoverageEntry("Sto Gier","21. Single-activity game","trening-umiejetnosci","BRAK","trening jednej umiejętności, subtelnie"),
     CoverageEntry("Sto Gier","22. Fondle/Twister variant","splot-rownwagi","BRAK",""),
     CoverageEntry("Sto Gier","23. Treasure hunt on body","mapa-skarbow","BRAK","mapa czułości za zgodą"),
     CoverageEntry("Sto Gier","24. Positions card-board","atlas-pozycji","BRAK","atlas przytulenia, bez explicit"),
     CoverageEntry("Sto Gier","25. Bedroom Battle strategy","bitwa-kart","BRAK",""),
     CoverageEntry("Sto Gier","26. Flirt card game","flirt-karty","BRAK",""),
     CoverageEntry("Sto Gier","27. Spicy Dice","kostki-negocjowane","CZESCIOWA","Kości Czułości łagodniejsze"),
     CoverageEntry("Sto Gier","28. Sex Fun 21","gra-21","BRAK",""),
     CoverageEntry("Sto Gier","29. Cherry Picking sets","zbieraj-wisienki","BRAK",""),
     CoverageEntry("Sto Gier","30. You & Me deck","ty-i-ja","BRAK",""),
     CoverageEntry("Sto Gier","31. 52 Weeks of Date Nights","existing:randka-52","PELNA","52 Randki/kupony"),
     CoverageEntry("Sto Gier","32. Entice deck","uwodzenie","BRAK",""),
     CoverageEntry("Sto Gier","33. Confessions","wyznania","BRAK",""),
     CoverageEntry("Sto Gier","34. Dirty playing cards","karty-z-zadaniem","BRAK","talia kart z zadaniami"),
     CoverageEntry("Sto Gier","35. Truth or Dare app","existing:prawda-wyzwanie","PELNA",""),
     CoverageEntry("Sto Gier","36. Sex Scrabble","existing:scrabble","PELNA","Słowne Iskry"),
     CoverageEntry("Sto Gier","37. Spin the Bottle","existing:butelka","PELNA",""),
     CoverageEntry("Sto Gier","38. I Never Have","existing:nigdy","PELNA","Nigdy Przenigdy"),
     CoverageEntry("Sto Gier","39. Romantic First Aid Kit","existing:apteczka","PELNA",""),
     CoverageEntry("Sto Gier","40. Chocolate Seductions","existing:czekolada","PELNA","Czekoladowe Szepty"),
     CoverageEntry("Sto Gier","41. 50 Positions of Bondage","atlas-pozycji","BRAK","pozycje przytulenia + negocjacja, bez explicit"),
     CoverageEntry("Sto Gier","42. Bondage Seductions roles","talia-rol","BRAK","karty ról ze stopem"),
     CoverageEntry("Sto Gier","43. Weekend in Bed 48h","weekend-we-dwoje","BRAK","harmonogram 48h subtelnie"),
     CoverageEntry("Sto Gier","44. Kinksweeper minesweeper","saper-skarbow","BRAK","mina = łagodne zadanie"),
     CoverageEntry("Sto Gier","45. Sei Mio scenario guides","scenariusze-rekwizyty","BRAK","scenariusze z rekwizytami"),
     CoverageEntry("Sto Gier","46. Master & Slave cards","role-negocjowane","BRAK","role negocjowane, switch, stop"),
     CoverageEntry("Sto Gier","47. 7 Deadly Sins board","siedem-pokus","BRAK","pokuta = pominięcie bez kary"),
     CoverageEntry("Sto Gier","48. Santa combo/scratch","swiateczne-combo","BRAK","combo 5 + zdrapki w aplikacji"),
     CoverageEntry("Sto Gier","49. Tower dexterity","wieza-zrecznosci","BRAK","mini-gra zręcznościowa"),
     CoverageEntry("Sto Gier","50. Sit card game humour","usiadz-karty","BRAK","humor, bez explicit"),
     CoverageEntry("Sto Gier","51. Fetish Seductions decks","talie-inspiracji","BRAK","kategorie inspiracji subtelnie"),
     CoverageEntry("Sto Gier","52. Tie Me Up race","zwiaz-wyscig","BRAK","wyścig kombinacji kart"),
     CoverageEntry("Sto Gier","53. Whipped board","plansza-uslug","BRAK","plansza usług, bez bólu"),
     CoverageEntry("Sto Gier","54. Submission board","plansza-uslug","BRAK","plansza usług za zgodą"),
     CoverageEntry("Sto Gier","55. Kinky Dice hardcore","kostki-negocjowane","BRAK","kości z granicami i stopem"),
     CoverageEntry("Sto Gier","56. Night Club Simulator","klub-zarzadzanie","BRAK","mini-symulator zarządzania"),
     CoverageEntry("Sto Gier","57. Boxing game","pojedynek-czasu","BRAK","pojedynek czasu"),
     CoverageEntry("Sto Gier","58. Strip Duel battler","bitwa-kart","BRAK","pojedynek kart o serca"),
     CoverageEntry("Sto Gier","59. Flick club","pojedynek-czasu","BRAK","timing flick"),
     CoverageEntry("Sto Gier","60. Dungeon crawler","loch-przygod","BRAK","siatka lochu"),
     CoverageEntry("Sto Gier","61. Solo game","czas-dla-siebie","BRAK","rytuał solo, subtelnie"),
     CoverageEntry("Sto Gier","62. Sex Quiz","quiz-wiedzy","CZESCIOWA","Quiz dla Par bez wiedzy"),
     CoverageEntry("Sto Gier","63. Frot with Danger risk","ryzyko-nagroda","BRAK","ryzyko/nagroda kośćmi"),
     CoverageEntry("Sto Gier","64. BG3 co-op romance","opowiesc-rpg","BRAK","dialogi RPG kooperacyjne"),
     CoverageEntry("Sto Gier","65. Sims + mod","symulator-zycia","BRAK","mini-symulator życia"),
     CoverageEntry("Sto Gier","66. Cyberpunk together","opowiesc-rpg","BRAK","przygoda miejska tekstowa"),
     CoverageEntry("Sto Gier","67. Catherine blocks","klocki-wiezy","BRAK","mini-puzzle klocków"),
     CoverageEntry("Sto Gier","68. Monster Prom dating sim","randka-symulator","BRAK","symulator randki"),
     CoverageEntry("Sto Gier","69. Dream Daddy dating sim","randka-symulator","BRAK","symulator randki"),
     CoverageEntry("Sto Gier","70. Lust from Beyond horror","opowiesc-rpg","BRAK","tajemnica tekstowa"),
     CoverageEntry("Sto Gier","71. Think Like a Pervert","zgadnij-partnera","BRAK","zgadnij odpowiedź partnera"),
     CoverageEntry("Sto Gier","72. Filthy Questions","trudne-pytania","BRAK","pytania odważne, bez wulgarności"),
     CoverageEntry("Sto Gier","73. Making Bad Situations Worse","pogarszaj-sytuacje","BRAK",""),
     CoverageEntry("Sto Gier","74. Drink If taboo","lyk-herbaty","BRAK","bez alkoholu: łyk herbaty"),
     CoverageEntry("Sto Gier","75. Photo playing cards","karty-z-zadaniem","BRAK","karty z zadaniami, bez zdjęć"),
     CoverageEntry("Sto Gier","76. Candy tokens","slodkie-zetony","BRAK","żetony słodkości"),
     CoverageEntry("Sto Gier","77. Rozkosz (PL)","gierki-malzenskie","BRAK","polska talia dla par"),
     CoverageEntry("Sto Gier","78. Gierki Małżeńskie","gierki-malzenskie","BRAK",""),
     CoverageEntry("Sto Gier","79. Apteczka romantyczna","existing:apteczka","PELNA","duplikat poz. 39"),
     CoverageEntry("Sto Gier","80. Sex-o-Chess","szachy-dla-par","BRAK","szachy: bicie = karta zadania"),
     CoverageEntry("Sto Gier","81. Hump (dup. 24)","atlas-pozycji","BRAK","duplikat"),
     CoverageEntry("Sto Gier","82. Bedroom Battle (dup. 25)","bitwa-kart","BRAK","duplikat"),
     CoverageEntry("Sto Gier","83. Foreplay Dice glow","kostki-negocjowane","CZESCIOWA","kości czułości"),
     CoverageEntry("Sto Gier","84. Tie Me Up (dup. 52)","zwiaz-wyscig","BRAK","duplikat"),
     CoverageEntry("Sto Gier","85. Spin the Bottle board","existing:butelka","PELNA","duplikat poz. 37"),
     CoverageEntry("Sto Gier","86. Naughty Nights Coupons","existing:kupony","PELNA","Kupony Czułości"),
     CoverageEntry("Sto Gier","87. I Never (dup. 38)","existing:nigdy","PELNA","duplikat"),
     CoverageEntry("Sto Gier","88. Exploding Kittens NSFW","wybuchowe-serca","BRAK","rozbrajanie kart"),
     CoverageEntry("Sto Gier","89. Cards Against Humanity","absurd-sedzia","BRAK","sędzia i luki"),
     CoverageEntry("Sto Gier","90. Sex Scrabble (dup. 36)","existing:scrabble","PELNA","duplikat"),
     CoverageEntry("Sto Gier","91. Strip Poker set","existing:poker","CZESCIOWA","poker o serca/zadania za zgodą"),
     CoverageEntry("Sto Gier","92. Massage Seductions","existing:masaz","PELNA","Masażowe Szepty"),
     CoverageEntry("Sto Gier","93. Chocolate (dup. 40)","existing:czekolada","PELNA","duplikat"),
     CoverageEntry("Sto Gier","94. Lesbian card game","inkluzywne-talie","BRAK","talia ona+ona"),
     CoverageEntry("Sto Gier","95. Gay card game","inkluzywne-talie","BRAK","talia on+on"),
     CoverageEntry("Sto Gier","96. Date Nights questions","existing:wspomnienia","CZESCIOWA","karty rozmowy"),
     CoverageEntry("Sto Gier","97. 1000 Sex Games book","generator-pomyslow","BRAK","generator kombinacji pomysłów"),
     CoverageEntry("Sto Gier","98. WickedWhims mod","symulator-zycia","BRAK","moduł romansu symulatora"),
     CoverageEntry("Sto Gier","99. Degrees of Lewdity text RPG","opowiesc-rpg","BRAK","tekstowe RPG ze statystykami"),
     CoverageEntry("Sto Gier","100. Kinky Dice (dup. 55)","kostki-negocjowane","BRAK","duplikat"),
     CoverageEntry("Rynek","The Lovers Legacy: 8 tur, sekretne misje, karty akcji","kampania-sekretow","BRAK",""),
     CoverageEntry("Rynek","The Lovers L1 Romantic","kampania-sekretow","BRAK",""),
     CoverageEntry("Rynek","The Lovers L2 Hardcore Master&Slave/Switch","role-negocjowane","BRAK",""),
     CoverageEntry("Rynek","The Lovers L3 Pervert / non-monogamy","role-negocjowane","BRAK",""),
     CoverageEntry("Rynek","The Lovers Stories (role-play)","scenariusze-rekwizyty","CZESCIOWA",""),
     CoverageEntry("Rynek","The Lovers Extras (pozycje, gadżety)","atlas-pozycji","BRAK",""),
     CoverageEntry("Rynek","Chilli: soft BDSM, opaski, oddawanie kontroli","miekka-zgoda","BRAK",""),
     CoverageEntry("Rynek","Lollipop: trening jednej umiejętności","trening-umiejetnosci","BRAK",""),
     CoverageEntry("Rynek","Arkana miłości: Arkana/Wyzwania/Akcje/Specjalne/Kontrakcje","arkana-kontrakcji","BRAK",""),
     CoverageEntry("Rynek","Arkana Deluxe: rekwizyty","scenariusze-rekwizyty","BRAK",""),
     CoverageEntry("Rynek","Oh Yes!: 4 talie, 31920 scenariuszy","kombinacje-scenariuszy","BRAK",""),
     CoverageEntry("Rynek","69 gra planszowa Soft/Hard + ruletka finału","plansza-wieczoru","CZESCIOWA",""),
     CoverageEntry("Rynek","Ero-biznes: ekonomia wyzwań","ekonomia-wyzwan","BRAK",""),
     CoverageEntry("Rynek","Portal 2: kooperacja synchronizacji","synchronizacja-dwojga","BRAK",""),
     CoverageEntry("Rynek","MicroMacro: ukryte detale na mapie","ukryte-detale","BRAK",""),
     CoverageEntry("Rynek","Fog of Love: role fikcyjnej pary","sceny-zwiazku","CZESCIOWA",""),
     CoverageEntry("Rynek","We're Not Really Strangers Couples","glebokie-pytania","BRAK",""),
     CoverageEntry("Rynek","Love Lingual: głębokie pytania","glebokie-pytania","BRAK",""),
     CoverageEntry("Rynek","Desire: asynchroniczne wyzwania, punkty, trofea","wyzwanie-asynchroniczne","BRAK",""),
     CoverageEntry("Rynek","Loveee.app: katalog wyzwań","wyzwanie-asynchroniczne","BRAK",""),
     CoverageEntry("Rynek","Kindu: double-blind swipe tak/nie/może","podwojna-zgoda","BRAK",""),
     CoverageEntry("Rynek","69 Places: katalog miejsc","miejsca-randek","BRAK",""),
     CoverageEntry("Rynek","CoupleGrow: 5 minut dziennie, CBT, quizy","piec-minut","CZESCIOWA",""),
     CoverageEntry("Rynek","Couple/Between: prywatna oś czasu","prywatna-os","BRAK",""),
     CoverageEntry("Rynek","Thumbkiss: dotyk w tym samym miejscu","prywatna-os","BRAK",""),
     CoverageEntry("Rynek","Spicy Truth or Dare app","existing:prawda-wyzwanie","PELNA",""),
     CoverageEntry("Rynek","Gra dla par: pikantne pytania","existing:prawda-wyzwanie","PELNA",""),
     CoverageEntry("Rynek","iKamasutra: encyklopedia, tagowanie, filtry","atlas-bliskosci","BRAK",""),
     CoverageEntry("Rynek","Smart toys / teledildonika (Lovense itd.)","existing:gadzet","CZESCIOWA",""),
     CoverageEntry("Rynek","VR: sceny wirtualne","sceny-wyobrazni","BRAK",""),
     CoverageEntry("Rynek","AI mistrz ceremonii / biometria","ceremonia-ai","BRAK",""),
     CoverageEntry("Rynek","Privacy by Design: lokalnie, szyfrowanie","existing:backup","CZESCIOWA",""),
     CoverageEntry("Rynek","Monetyzacja freemium/subskrypcje","existing:plany","PELNA",""),
     CoverageEntry("Rynek","Premium estetyka / legacy w codziennej rutynie","existing:prestige","CZESCIOWA",""),
    )
    val total:Int get()=entries.size
    fun countBefore(status:String):Int=entries.count{it.statusBefore==status}
}
