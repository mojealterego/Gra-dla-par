package pl.mojealterego.gradlapar.domain

// Punkt 123: pogłębienie najpłytszych talii klasycznych (+12 kart PL/EN na
// talię 24 -> 36, Kalambury 36 -> 48). Tresc autorska, subtelna, zgoda i
// pominiecie bez kary. Id kart i schema v9 bez zmian.
object ClassicCards123 {
    val truths: List<BiCard> = listOf(
        BiCard("Który nasz wspólny nawyk chciałbyś/chciałabyś zachować na zawsze?", "Which of our shared habits would you like to keep forever?"),
        BiCard("Co ostatnio zrobiłem/am, co Cię pozytywnie zaskoczyło?", "What did I do recently that positively surprised you?"),
        BiCard("Jaki drobiazg z naszego mieszkania kojarzy Ci się ze mną?", "What small thing in our flat reminds you of me?"),
        BiCard("Kiedy ostatnio poczułeś/aś dumę z nas jako pary?", "When did you last feel proud of us as a couple?"),
        BiCard("Co chciałbyś/chciałabyś, żebym wiedział/a o Twoim trudnym dniu?", "What would you like me to know about your hard day?"),
        BiCard("Jaka wspólna podróż wraca do Ciebie w myślach najczęściej?", "Which trip together returns to your thoughts most often?"),
        BiCard("Która twoja cecha najbardziej zmieniła się, odkąd jesteśmy razem?", "Which of your traits has changed most since we have been together?"),
        BiCard("Jaki gest z mojej strony najbardziej Cię uspokaja?", "Which of my gestures calms you most?"),
        BiCard("Co chciałbyś/chciałabyś robić razem częściej w weekendy?", "What would you like us to do together more often at weekends?"),
        BiCard("Które zdanie ode mnie chciałbyś/chciałabyś usłyszeć dziś wieczorem?", "Which sentence from me would you like to hear tonight?"),
        BiCard("Jaka nasza tradycja powstała przypadkiem, a lubisz ją najbardziej?", "Which of our traditions happened by accident and you like it most?"),
        BiCard("Jaką jedną rzecz w naszej relacji chcesz wzmocnić przed końcem miesiąca?", "What one thing in our relationship do you want to strengthen before the month ends?")
    )
    val dares: List<BiCard> = listOf(
        BiCard("Zrób mi napój dokładnie taki, jaki lubię, bez pytania o przepis.", "Make me a drink exactly as I like it, without asking for the recipe."),
        BiCard("Opowiedz naszą historię w trzech zdaniach jak bajkę na dobranoc.", "Tell our story in three sentences like a bedtime tale."),
        BiCard("Narysuj mapę naszego mieszkania i zaznacz ulubione miejsce.", "Draw a map of our flat and mark your favourite place."),
        BiCard("Zaśpiewaj lub zanuć melodię, która kojarzy Ci się ze mną.", "Sing or hum a melody that reminds you of me."),
        BiCard("Napisz na kartce jedno życzenie dla nas i schowaj je do książki.", "Write one wish for us on a slip and hide it in a book."),
        BiCard("Zatańcz ze mną powoli do jednej piosenki, jeśli się zgadzam.", "Slow-dance with me to one song, if I agree."),
        BiCard("Powiedz mi trzy konkretne rzeczy, które dziś we mnie doceniasz.", "Tell me three specific things you appreciate in me today."),
        BiCard("Opowiedz plan naszej domowej randki tak, jakbyś zapowiadał film w kinie.", "Describe the plan for our home date as if announcing a film at the cinema."),
        BiCard("Pokaż zdjęcie w telefonie, które najbardziej kojarzy Ci się z nami.", "Show a phone photo that reminds you most of us."),
        BiCard("Rozmasuj mi ramiona przez minutę, pytając co chwilę o nacisk, jeśli się zgadzam.", "Massage my shoulders for a minute, asking about pressure now and then, if I agree."),
        BiCard("Wymyśl nazwę dla naszego wymyślonego klubu wieczornego.", "Invent a name for our invented evening club."),
        BiCard("Przygotuj mi jutro rano napój i zostaw przy nim miłą kartkę.", "Prepare me a drink tomorrow morning and leave a kind card beside it.")
    )
    val bottle: List<BiCard> = listOf(
        BiCard("Wskazana osoba opowiada najmilszą historię z tego tygodnia w minutę.", "The chosen person tells the kindest story from this week in a minute."),
        BiCard("Wskazana osoba nuci melodię, a reszta zgaduje tytuł piosenki.", "The chosen person hums a melody and the rest guess the song title."),
        BiCard("Wskazana osoba mówi komplement osobie naprzeciwko.", "The chosen person compliments the person opposite."),
        BiCard("Wskazana osoba wznosi toast sokiem za zdrowie wszystkich przy stole.", "The chosen person raises a juice toast to the health of everyone at the table."),
        BiCard("Wskazana osoba pokazuje zdjęcie w telefonie i opowiada jego historię.", "The chosen person shows a phone photo and tells its story."),
        BiCard("Wskazana osoba wymyśla nazwę dla wymyślonego miasta grupy.", "The chosen person invents a name for the group invented city."),
        BiCard("Wskazana osoba opowiada żart, który zawsze ją śmieszy.", "The chosen person tells a joke that always makes them laugh."),
        BiCard("Wskazana osoba wybiera zadanie życzliwości dla osoby po prawej.", "The chosen person chooses a kindness task for the person on their right."),
        BiCard("Wskazana osoba mówi jedno zdanie wdzięczności za ten wieczór.", "The chosen person says one sentence of gratitude for this evening."),
        BiCard("Wskazana osoba prowadzi minutę ciszy przy świecy lub lampie.", "The chosen person leads a minute of silence by candle or lamp light."),
        BiCard("Wskazana osoba zgaduje ulubiony smak osoby po lewej.", "The chosen person guesses the favourite flavour of the person on their left."),
        BiCard("Wskazana osoba wybiera deser dla grupy w ramach budżetu wieczoru.", "The chosen person chooses dessert for the group within the evening budget.")
    )
    val charades: List<BiCard> = listOf(
        BiCard("Poranna kawa na balkonie", "Morning coffee on the balcony"),
        BiCard("Zgubione klucze do mieszkania", "Lost flat keys"),
        BiCard("Taniec w deszczu pod parasolem", "Dancing in the rain under an umbrella"),
        BiCard("Pieczenie ciasta we dwoje", "Baking a cake together"),
        BiCard("Spacer brzegiem jeziora o świcie", "Walk by a lake at dawn"),
        BiCard("List w butelce na plaży", "Message in a bottle on the beach"),
        BiCard("Kwiaciarnia przed walentynkami", "Flower shop before Valentine Day"),
        BiCard("Nocny pociąg do wymyślonego miasta", "Night train to an invented city"),
        BiCard("Fotobudka na weselu znajomych", "Photo booth at friends wedding"),
        BiCard("Ogród różany po deszczu", "Rose garden after rain"),
        BiCard("Balon na gorące powietrze o zachodzie", "Hot-air balloon at sunset"),
        BiCard("Stary gramofon w salonie", "Old gramophone in the living room")
    )
    val quiz: List<ChoiceQuestion> = listOf(
        ChoiceQuestion(BiCard("Poranek idealny…", "The ideal morning…"), BiCard("Kawa i cisza", "Coffee and silence"), BiCard("Śniadanie i rozmowa", "Breakfast and conversation")),
        ChoiceQuestion(BiCard("Weekend marzeń…", "Dream weekend…"), BiCard("Wyjazd za miasto", "Trip out of town"), BiCard("Dom i książki", "Home and books")),
        ChoiceQuestion(BiCard("Drobiazg bez okazji…", "A small thing for no occasion…"), BiCard("Drobiazg z historią", "A small thing with a story"), BiCard("Bilet na wspólne wyjście", "A ticket for a shared outing")),
        ChoiceQuestion(BiCard("Wieczór filmowy…", "Film evening…"), BiCard("Klasyka kina", "Cinema classic"), BiCard("Nowość z listy", "New release from the list")),
        ChoiceQuestion(BiCard("Podróż pociągiem czy samochodem…", "Travel by train or car…"), BiCard("Pociąg i widoki", "Train and views"), BiCard("Samochód i postoje", "Car and stops")),
        ChoiceQuestion(BiCard("Mieszkanie marzeń…", "Dream flat…"), BiCard("Balkon z roślinami", "Balcony with plants"), BiCard("Ogród za domem", "Garden behind the house")),
        ChoiceQuestion(BiCard("Po ciężkim tygodniu…", "After a hard week…"), BiCard("Spacer o zachodzie", "Sunset walk"), BiCard("Herbata i cisza", "Tea and silence")),
        ChoiceQuestion(BiCard("Spotkanie idealne…", "Ideal meeting…"), BiCard("Kawiarnia z książkami", "Book café"), BiCard("Spacer z aparatem", "Walk with a camera")),
        ChoiceQuestion(BiCard("Zdjęcia wspólne…", "Shared photos…"), BiCard("Album drukowany", "Printed album"), BiCard("Folder w telefonie", "Phone folder")),
        ChoiceQuestion(BiCard("Słodkie na deser…", "Sweet for dessert…"), BiCard("Ciasto domowe", "Homemade cake"), BiCard("Owoce sezonowe", "Seasonal fruit")),
        ChoiceQuestion(BiCard("Święta wymarzone…", "Dream holidays…"), BiCard("U rodziny przy stole", "With family at the table"), BiCard("Tylko we dwoje w domu", "Just the two of us at home")),
        ChoiceQuestion(BiCard("Nauka razem…", "Learning together…"), BiCard("Nowy język", "A new language"), BiCard("Gra na instrumencie", "Playing an instrument"))
    )
    val wouldYouRather: List<ChoiceQuestion> = listOf(
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"), BiCard("Chatka przy lesie sosnowym", "A cabin by a pine forest"), BiCard("Mieszkanie przy rzece z mostem", "A flat by a river with a bridge")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"), BiCard("Znać przepisy kuchni świata", "Know recipes from world cuisines"), BiCard("Wymyślać dania z wyobraźni", "Invent dishes from imagination")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"), BiCard("Lot balonem nad łąkami", "Balloon flight over meadows"), BiCard("Rejs łodzią po jeziorze", "Boat trip on a lake")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"), BiCard("Pokój pełen książek", "A room full of books"), BiCard("Balkon pełen ziół", "A balcony full of herbs")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"), BiCard("Zapisywać sny w zeszycie", "Write dreams in a notebook"), BiCard("Opowiadać sny przy śniadaniu", "Tell dreams at breakfast")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"), BiCard("Tańczyć w kuchni codziennie", "Dance in the kitchen daily"), BiCard("Śpiewać przy gotowaniu", "Sing while cooking")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"), BiCard("Wiosna przez cały rok", "Spring all year"), BiCard("Złota jesień przez cały rok", "Golden autumn all year")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"), BiCard("Pamiętnik pisany ręcznie", "A handwritten diary"), BiCard("Kronika zdjęć drukowanych", "A chronicle of printed photos")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"), BiCard("Latać nad miastem o świcie", "Fly over the city at dawn"), BiCard("Pływać w jeziorze o zachodzie", "Swim in a lake at sunset")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"), BiCard("Śniadanie na tarasie w weekend", "Weekend breakfast on the terrace"), BiCard("Kolacja przy świecach w piątek", "Candlelit dinner on Friday")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"), BiCard("Pisać miłe kartki codziennie", "Write kind cards daily"), BiCard("Dostawać miłe kartki codziennie", "Receive kind cards daily")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"), BiCard("Dom przy latarni nad morzem", "A house by a seaside lighthouse"), BiCard("Domek wśród koron drzew", "A house among treetops"))
    )
    val twoTruths: List<TwoTruthsRound> = listOf(
        TwoTruthsRound(listOf(BiCard("Znam imię pierwszego nauczyciela muzyki.", "I remember my first music teacher name."), BiCard("Nigdy nie spałem/am w pociągu sypialnym.", "I have never slept in a sleeper train."), BiCard("Mam ulubioną ławkę nad rzeką.", "I have a favourite bench by the river.")), 2),
        TwoTruthsRound(listOf(BiCard("Potrafię upiec ciasto marchewkowe.", "I can bake a carrot cake."), BiCard("Zawsze noszę przy sobie notes.", "I always carry a notebook."), BiCard("Nigdy nie zgubiłem/am rękawiczek.", "I have never lost gloves.")), 2),
        TwoTruthsRound(listOf(BiCard("Mam wiersz, do którego wracam co roku.", "I have a poem I return to every year."), BiCard("Umiem tańczyć tango.", "I can dance the tango."), BiCard("Nigdy nie byłem/am w górach zimą.", "I have never been to the mountains in winter.")), 1),
        TwoTruthsRound(listOf(BiCard("Nigdy nie zaspałem/am na podróż.", "I have never overslept for a trip."), BiCard("Lubię herbatę bez cukru.", "I like tea without sugar."), BiCard("Mam bilet z pierwszej podróży w szufladzie.", "I keep a ticket from my first trip in a drawer.")), 0),
        TwoTruthsRound(listOf(BiCard("Umiem naprawić cieknący kran.", "I can fix a leaking tap."), BiCard("Znam refren ulubionej piosenki na pamięć.", "I know my favourite song chorus by heart."), BiCard("Nigdy nie jadłem/am kolacji o świcie.", "I have never had dinner at dawn.")), 2),
        TwoTruthsRound(listOf(BiCard("Potrafię zasnąć przy muzyce.", "I can fall asleep to music."), BiCard("Nigdy nie pomyliłem/am dat urodzin bliskich.", "I have never mixed up loved ones birthdays."), BiCard("Mam ulubioną filiżankę do kawy.", "I have a favourite coffee cup.")), 1),
        TwoTruthsRound(listOf(BiCard("Nigdy nie byłem/am na koncercie plenerowym.", "I have never been to an open-air concert."), BiCard("Umiem gwizdać melodię z filmu.", "I can whistle a film melody."), BiCard("Znam drogę na targ bez mapy.", "I can find my way to the market without a map.")), 0),
        TwoTruthsRound(listOf(BiCard("Mam playlistę na wieczorne spacery.", "I have a playlist for evening walks."), BiCard("Potrafię rozpoznać drzewa po liściach.", "I can recognise trees by their leaves."), BiCard("Nigdy nie zgubiłem/am portfela.", "I have never lost my wallet.")), 1),
        TwoTruthsRound(listOf(BiCard("Zawsze czytam spis treści książki najpierw.", "I always read a book table of contents first."), BiCard("Lubię zapach deszczu na chodniku.", "I like the smell of rain on pavement."), BiCard("Umiem złożyć namiot bez instrukcji.", "I can pitch a tent without instructions.")), 0),
        TwoTruthsRound(listOf(BiCard("Potrafię rozpoznać piosenkę po intro.", "I can name a song from its opening bars."), BiCard("Mam ulubiony kamień z wakacji.", "I have a favourite stone from holidays."), BiCard("Nigdy nie spóźniłem/am się na samolot.", "I have never missed a plane.")), 2),
        TwoTruthsRound(listOf(BiCard("Umiem zrobić idealną jajecznicę.", "I can make perfect scrambled eggs."), BiCard("Zawsze wygrywam w Scrabble.", "I always win at Scrabble."), BiCard("Pamiętam adres pierwszego mieszkania.", "I remember the address of my first flat.")), 1),
        TwoTruthsRound(listOf(BiCard("Nigdy nie spałem/am na hamaku.", "I have never slept in a hammock."), BiCard("Mam kolekcję znaczków pocztowych.", "I have a stamp collection."), BiCard("Potrafię zawiązać kokardę jedną ręką.", "I can tie a bow with one hand.")), 0)
    )
    val library: Map<String, List<BiCard>> = mapOf(
        "wspomnienia" to listOf(
            BiCard("Opowiedz wspomnienie, w którym śmialiśmy się bez powodu.", "Tell a memory where we laughed for no reason."),
            BiCard("Które nasze zdjęcie powiesiłbyś w kuchni, żeby widzieć je przy śniadaniu?", "Which photo of us would you hang in the kitchen to see it at breakfast?"),
            BiCard("Wspomnij dzień, który zaczęliśmy razem od śniadania.", "Recall a day we started together with breakfast."),
            BiCard("Co z pierwszych tygodni znajomości wspominasz dziś z największym ciepłem?", "What from the first weeks of knowing each other do you recall today with the most warmth?"),
            BiCard("Opowiedz o miejscu, które odwiedziliśmy tylko raz, a pamiętasz je dobrze.", "Tell about a place we visited only once but you remember well."),
            BiCard("Jaki nasz zwyczaj narodził się z przypadku, a został z nami na stałe?", "Which of our habits was born by chance and stayed with us for good?"),
            BiCard("Wspomnij podróż, w której zgubiliśmy drogę, ale znaleźliśmy kawiarnię.", "Recall a trip where we lost the way but found a café."),
            BiCard("Który wspólny posiłek pamiętasz najlepiej z tego roku?", "Which meal together do you remember best from this year?"),
            BiCard("Opowiedz o sytuacji, w której działaliśmy jak zgrana drużyna.", "Tell about a situation where we acted like a well-matched team."),
            BiCard("Która piosenka przenosi Cię do naszego pierwszego lata?", "Which song takes you back to our first summer?"),
            BiCard("Jaki drobiazg z podróży trzymasz do dziś i dlaczego właśnie ten?", "What small travel keepsake do you still hold on to, and why that one?"),
            BiCard("Które wspomnienie opowiedziałbyś wnukom jako pierwsze o nas?", "Which memory would you tell grandchildren first about us?")
        ),
        "hygge" to listOf(
            BiCard("Zaparz herbatę i opowiedz o poranku, który zaczął się idealnie.", "Brew tea and tell about a morning that began perfectly."),
            BiCard("Postaw na stole coś, co pachnie domem — skórkę pomarańczy, cynamon albo świeżo zaparzoną herbatę — i opowiedz, skąd ten zapach znasz.", "Put something that smells of home on the table — orange peel, cinnamon or freshly brewed tea — and tell where you know that scent from."),
            BiCard("Owińcie się kocem i przeczytajcie sobie po jednym akapicie książki.", "Wrap up in a blanket and read each other one book paragraph."),
            BiCard("Jaki drobiazg sprawił, że dzisiejszy dzień był choć trochę lepszy?", "What small thing made today at least a little better?"),
            BiCard("Wybierzcie zapach na zimowy wieczór i zgadnijcie skojarzenia partnera.", "Choose a scent for a winter evening and guess your partner associations."),
            BiCard("Siedźcie przy oknie, licząc razem do sześćdziesięciu w ciszy.", "Sit by the window, counting together to sixty in silence."),
            BiCard("Wybierzcie koc na wieczór i zgadnijcie, ile ma lat.", "Choose a blanket for the evening and guess how old it is."),
            BiCard("Zróbcie kakao z cynamonem i pijcie je, patrząc przez okno.", "Make cocoa with cinnamon and drink it looking out of the window."),
            BiCard("Przygaście lampę i opowiedzcie sobie po jednej miłej chwili z dziś.", "Dim the lamp and tell each other one kind moment from today."),
            BiCard("Ułóżcie gniazdo z poduszek i poleżcie w nim, słuchając jednej piosenki.", "Arrange a nest of cushions and lie in it listening to one song."),
            BiCard("Wybierzcie muzykę na zimowy wieczór spośród utworów z waszej młodości.", "Choose music for a winter evening from tracks of your youth."),
            BiCard("Na dobranoc każde mówi, za co dziś dziękuje drugiemu.", "At bedtime, each of you says what you thank the other for today.")
        ),
        "listy" to listOf(
            BiCard("Na odwrocie paragonu zapisz tytuł wymyślonego filmu o waszym tygodniu. Partner wymyśla do niego jednozdaniową recenzję.", "On the back of a receipt, write the title of an invented film about your week. Your partner invents a one-sentence review for it."),
            BiCard("Zostaw liścik w książce partnera, którą czyta wieczorem.", "Leave a note in the book your partner reads in the evening."),
            BiCard("Napisz kartkę do nas za pięć lat: co mamy wtedy pamiętać o dzisiejszym dniu?", "Write a card to us in five years: what should we remember then about today?"),
            BiCard("Zostaw partnerowi liścik z podziękowaniem w kieszeni płaszcza.", "Leave your partner a thank-you note in their coat pocket."),
            BiCard("Napisz życzenie na jutro i włóż kartkę do portfela partnera.", "Write a wish for tomorrow and put the slip in your partner wallet."),
            BiCard("Napisz listę trzech rzeczy, za które dziękujesz partnerowi.", "Write a list of three things you thank your partner for."),
            BiCard("Napisz pocztówkę do siebie z wymyślonego miejsca wakacji.", "Write a postcard to yourselves from an invented holiday place."),
            BiCard("Napisz jedno zdanie, które partner ma przeczytać rano.", "Write one sentence for your partner to read in the morning."),
            BiCard("Napisz list do partnera bez używania słowa „kocham”.", "Write a letter to your partner without using the word “love”."),
            BiCard("Napisz kartkę z planem weekendu i powieś ją na drzwiach.", "Write a weekend plan card and hang it on the door."),
            BiCard("Napisz wspomnienie na kartce i włóż je do kroniki pary.", "Write a memory on a slip and put it in the couple chronicle."),
            BiCard("Napisz list, który otworzycie za miesiąc, i schowaj go do książki kucharskiej.", "Write a letter to open in a month and hide it in the cookbook.")
        ),
        "duet-slow" to listOf(
            BiCard("Naprowadź partnera jednym słowem na hasło: plaża.", "Lead your partner with one word to the prompt: beach."),
            BiCard("Naprowadź partnera jednym słowem na hasło: biblioteka.", "Lead your partner with one word to the prompt: library."),
            BiCard("Ułóż zdanie, w którym każde słowo zaczyna się tą samą literą.", "Build a sentence where every word starts with the same letter."),
            BiCard("Wymieńcie na zmianę miasta na kolejne litery alfabetu.", "Take turns naming cities for successive letters of the alphabet."),
            BiCard("Naprowadź partnera gestem na hasło: pociąg nocny.", "Lead your partner with a gesture to the prompt: night train."),
            BiCard("Ułóżcie zdanie na zmianę, dokładając po jednym słowie.", "Build a sentence in turns, adding one word at a time."),
            BiCard("Naprowadź partnera jednym słowem na hasło: sad wiśniowy.", "Lead your partner with one word to the prompt: cherry orchard."),
            BiCard("Wymieńcie na zmianę owoce przez minutę bez powtórek.", "Take turns naming fruits for a minute without repeats."),
            BiCard("Naprowadź partnera rysunkiem na hasło: latarnia morska.", "Lead your partner with a drawing to the prompt: lighthouse."),
            BiCard("Ułóż wiersz czterowersowy o Waszym wieczorze.", "Compose a four-line poem about your evening."),
            BiCard("Naprowadź partnera jednym słowem na hasło: śniadanie.", "Lead your partner with one word to the prompt: breakfast."),
            BiCard("Wymieńcie słowa o uczuciach na zmianę przez minutę.", "Take turns naming words about feelings for a minute.")
        ),
        "mgla" to listOf(
            BiCard("Scenka: zgubiliście się w lesie o zmierzchu. Co robicie razem?", "Scene: you got lost in a forest at dusk. What do you do together?"),
            BiCard("Scenka: pociąg spóźnia się o godzinę na dworcu. Jak spędzacie czas?", "Scene: the train is an hour late at the station. How do you spend the time?"),
            BiCard("Scenka: pada deszcz, a parasol został w domu. Jaki jest plan B?", "Scene: it is raining and the umbrella stayed at home. What is plan B?"),
            BiCard("Scenka: zgubiliście klucze przed domem wieczorem. Kogo prosicie o pomoc?", "Scene: you lost your keys outside the house in the evening. Whom do you ask for help?"),
            BiCard("Scenka: kawiarnia, do której szliście, jest zamknięta. Dokąd idziecie?", "Scene: the café you were heading to is closed. Where do you go?"),
            BiCard("Scenka: telefon rozładował się w obcym mieście. Jak wracacie do hotelu?", "Scene: the phone died in a foreign city. How do you return to the hotel?"),
            BiCard("Scenka: ciasto przypaliło się przed przyjściem gości. Co podajecie na deser?", "Scene: the cake burnt before guests arrive. What do you serve for dessert?"),
            BiCard("Scenka: rower złapał gumę daleko od domu. Jak wracacie razem?", "Scene: the bicycle got a puncture far from home. How do you return together?"),
            BiCard("Scenka: zgubiliście bilet do kina przed seansem. Jaki jest plan wieczoru?", "Scene: you lost the cinema ticket before the screening. What is the evening plan?"),
            BiCard("Scenka: kot sąsiada wszedł do mieszkania. Jak bezpiecznie go odprowadzacie?", "Scene: the neighbour cat entered the flat. How do you return it safely?"),
            BiCard("Scenka: skończyła się kawa rano przed pracą. Co pijecie zamiast niej?", "Scene: the coffee ran out in the morning before work. What do you drink instead?"),
            BiCard("Scenka: mgła nad jeziorem rano, a Wy planowaliście spacer. Co wybieracie?", "Scene: fog over the lake in the morning and you planned a walk. What do you choose?")
        ),
        "pytanie-dnia" to listOf(
            BiCard("Za co dziś jesteś wdzięczny/a partnerowi najbardziej?", "What are you most grateful to your partner for today?"),
            BiCard("Co dziś wywołało twój uśmiech, choć nikt tego nie zauważył?", "What made you smile today, even though nobody noticed?"),
            BiCard("Jaki smak kojarzy Ci się z domem rodzinnym?", "What flavour reminds you of your family home?"),
            BiCard("Co chcesz jutro zrobić inaczej niż dziś?", "What do you want to do differently tomorrow?"),
            BiCard("Jaka piosenka pasuje do dzisiejszego dnia i dlaczego?", "What song fits today and why?"),
            BiCard("Kogo dziś miło wspominałeś/aś i dlaczego?", "Whom did you think of kindly today and why?"),
            BiCard("Co dziś było trudne i co Ci pomogło?", "What was hard today and what helped you?"),
            BiCard("Jaki zapach chcesz poczuć jutro rano?", "What scent do you want to smell tomorrow morning?"),
            BiCard("Co dziś zrobiłeś/aś dla siebie bez poczucia winy?", "What did you do for yourself today without guilt?"),
            BiCard("Jakie miejsce chcesz odwiedzić w tym miesiącu?", "What place do you want to visit this month?"),
            BiCard("Co partner zrobił dziś, co zauważyłeś/aś i doceniasz?", "What did your partner do today that you noticed and appreciate?"),
            BiCard("Jaki drobiazg chcesz jutro zauważyć uważniej?", "What small thing do you want to notice more carefully tomorrow?")
        ),
        "wdziecznosc" to listOf(
            BiCard("Wylosuj gest: przygotuj partnerowi napój, który najbardziej lubi o tej porze.", "Draw a gesture: prepare your partner the drink they like most at this hour."),
            BiCard("Powiedz partnerowi, za co dziękujesz mu w tym tygodniu.", "Tell your partner what you thank them for this week."),
            BiCard("Napisz kartkę z podziękowaniem i zostaw ją na poduszce.", "Write a thank-you card and leave it on the pillow."),
            BiCard("Zrób za partnera jedną domową czynność, którą zwykle on robi.", "Do one household task for your partner that they usually do."),
            BiCard("Wymień trzy rzeczy, które partner robi dla Was na co dzień.", "Name three things your partner does for you both day to day."),
            BiCard("Przygotuj partnerowi śniadanie w weekend bez okazji.", "Prepare breakfast for your partner at the weekend for no occasion."),
            BiCard("Powiedz partnerowi zdanie, które chcesz, by pamiętał w trudny dzień.", "Tell your partner a sentence you want them to remember on a hard day."),
            BiCard("Uporządkuj fragment mieszkania, który najbardziej przeszkadza partnerowi.", "Tidy the part of the flat that bothers your partner most."),
            BiCard("Zadzwoń razem z partnerem do osoby, której jesteście wdzięczni.", "Call together with your partner a person you are grateful to."),
            BiCard("Wymieńcie na zmianę rzeczy, za które dziękujecie sobie dziś.", "Take turns naming things you thank each other for today."),
            BiCard("Zostaw partnerowi liścik z podziękowaniem w książce.", "Leave your partner a thank-you note in a book."),
            BiCard("Zakończcie dzień zdaniem wdzięczności każde.", "End the day with a sentence of gratitude each.")
        ),
        "apteczka" to listOf(
            BiCard("Karta pocieszenia: przypomnij partnerowi o jego sile, której sam czasem nie dostrzega, podając konkretny przykład z ostatniego miesiąca.", "Comfort card: remind your partner of a strength they sometimes overlook in themselves, giving a concrete example from the last month."),
            BiCard("Zrób partnerowi ciepły napój i posiedźcie razem w ciszy.", "Make your partner a warm drink and sit together in silence."),
            BiCard("Powiedz partnerowi zdanie wsparcia, które sam chciałbyś usłyszeć.", "Tell your partner a supportive sentence you would like to hear yourself."),
            BiCard("Wybierzcie razem muzykę spokojną na trudny wieczór.", "Choose calm music together for a hard evening."),
            BiCard("Opowiedz partnerowi o miejscu, w którym czujesz się bezpiecznie.", "Tell your partner about a place where you feel safe."),
            BiCard("Zrób listę trzech rzeczy, które pomagają Ci w trudny dzień.", "Make a list of three things that help you on a hard day."),
            BiCard("Przytulcie się przez minutę, jeśli oboje się zgadzacie.", "Hug for a minute if you both agree."),
            BiCard("Zaplanujcie razem łagodny wieczór bez obowiązków.", "Plan a gentle evening together without duties."),
            BiCard("Powiedz partnerowi, czego najbardziej potrzebujesz dziś wieczorem.", "Tell your partner what you need most tonight."),
            BiCard("Wybierzcie razem film lub książkę na pocieszenie.", "Choose a film or book together for comfort."),
            BiCard("Napisz kartkę wsparcia i zostaw ją partnerowi na rano.", "Write a support card and leave it for your partner for the morning."),
            BiCard("Zakończcie dzień zdaniem: jutro będzie nowy dzień.", "End the day with the sentence: tomorrow will be a new day.")
        ),
        "ruletka" to listOf(
            BiCard("Ruletka: losujecie temat rozmowy z koperty przygotowanej rano.", "Roulette: you draw a conversation topic from an envelope prepared in the morning."),
            BiCard("Ruletka: losujecie aktywność weekendową z trzech propozycji.", "Roulette: you draw a weekend activity from three suggestions."),
            BiCard("Ruletka: partner wybiera deser dla obojga w ramach budżetu.", "Roulette: your partner chooses dessert for both within budget."),
            BiCard("Ruletka: losujecie piosenkę na następne trzy minuty.", "Roulette: you draw a song for the next three minutes."),
            BiCard("Ruletka: partner wybiera miejsce spaceru z mapy okolicy.", "Roulette: your partner chooses a walk place from a local map."),
            BiCard("Ruletka: losujecie zadanie życzliwości dla sąsiada lub bliskiej osoby.", "Roulette: you draw a kindness task for a neighbour or loved one."),
            BiCard("Ruletka: partner wybiera film na wieczór z krótkiej listy obojga.", "Roulette: your partner chooses the evening film from both short lists."),
            BiCard("Ruletka: losujecie temat rozmowy na dziesięć minut.", "Roulette: you draw a conversation topic for ten minutes."),
            BiCard("Ruletka: partner wybiera zapach świecy na wieczór.", "Roulette: your partner chooses a candle scent for the evening."),
            BiCard("Ruletka: losujecie grę planszową na wieczór z półki.", "Roulette: you draw a board game for the evening from the shelf."),
            BiCard("Ruletka: partner wybiera książkę do czytania na głos.", "Roulette: your partner chooses a book to read aloud."),
            BiCard("Ruletka finałowa: losujecie wspólną nagrodę z listy ustalonej wcześniej.", "Finale roulette: you draw a shared prize from a list agreed beforehand.")
        ),
        "czekolada" to listOf(
            BiCard("Degustacja: z zamkniętymi oczami rozpoznaj, czy czekolada jest mleczna, czy gorzka.", "Tasting: with eyes closed, tell whether the chocolate is milk or dark."),
            BiCard("Oceńcie trzy czekolady w skali serc od 1 do 5.", "Rate three chocolates on a heart scale from 1 to 5."),
            BiCard("Wybierz czekoladę dla partnera według jego gustu.", "Choose chocolate for your partner according to their taste."),
            BiCard("Opowiedz wspomnienie związane z czekoladą z dzieciństwa.", "Tell a childhood memory connected with chocolate."),
            BiCard("Zróbcie razem gorącą czekoladę z przyprawami korzennymi.", "Make hot chocolate with spices together."),
            BiCard("Degustacja ślepa: partner podaje kawałek, Ty zgadujesz nadzienie.", "Blind tasting: your partner serves a piece and you guess the filling."),
            BiCard("Wymyśl nazwę dla wymyślonej czekolady Waszej pary.", "Invent a name for your couple invented chocolate."),
            BiCard("Podzielcie tabliczkę czekolady po połowie i wymieńcie się smakami.", "Split a chocolate bar in half and exchange flavours."),
            BiCard("Zapiszcie ranking czekolad w dzienniku smaków.", "Record a chocolate ranking in the flavour journal."),
            BiCard("Upieczcie razem ciasto czekoladowe z prostego przepisu.", "Bake a chocolate cake together from a simple recipe."),
            BiCard("Wybierz czekoladę na prezent dla bliskiej osoby razem.", "Choose chocolate as a gift for a loved one together."),
            BiCard("Zakończcie degustację zdaniem o ulubionym smaku każde.", "End the tasting with a sentence about your favourite flavour each.")
        ),
        "masaz" to listOf(
            BiCard("Masaż dłoni z kremem przez dwie minuty, tempo wybiera osoba masowana; stop kończy.", "Hand massage with cream for two minutes; the person being massaged sets the tempo; stop ends it."),
            BiCard("Masaż ramion za zgodą, o nacisku wybranym przez osobę masowaną; stop kończy od razu.", "A consensual shoulder massage with pressure chosen by the person being massaged; stop ends it at once."),
            BiCard("Masaż karku powoli za zgodą, tempo ustala osoba masowana słowami; stop kończy.", "Slow consensual neck massage; tempo is set by the person being massaged in words; stop ends it."),
            BiCard("Masaż stóp z kremem przez dwie minuty, potem zamiana ról za zgodą.", "Foot massage with cream for two minutes, then role swap by consent."),
            BiCard("Masaż głowy za zgodą, delikatnie opuszkami palców przez minutę; stop kończy.", "Consensual gentle head massage with fingertips for a minute; stop ends it."),
            BiCard("Zapytaj partnera, jaki masaż jest dziś mile widziany.", "Ask your partner what massage is welcome today."),
            BiCard("Masaż pleców przez ubranie, nacisk łagodny, stop kończy gest.", "Back massage over clothes, gentle pressure; stop ends the gesture."),
            BiCard("Masaż przedramion po minucie na każdą stronę, za zgodą.", "Forearm massage, a minute per side, by consent."),
            BiCard("Wybierz olejek lub krem do masażu spośród zaakceptowanych zapachów.", "Choose massage oil or cream from approved scents."),
            BiCard("Masaż dłoni za zgodą, z opowieścią o dniu osoby masowanej; stop kończy.", "Consensual hand massage with a story about the massaged person's day; stop ends it."),
            BiCard("Zamiana ról masażu tylko, jeśli osoba masowana sama to zaproponuje.", "Massage role swap only if the massaged person suggests it themselves."),
            BiCard("Zakończcie masaż pytaniem: więcej, mniej czy stop?", "End the massage with the question: more, less or stop?")
        ),
        "role" to listOf(
            BiCard("Scenka: nieznajomi dzielą stolik w zatłoczonej kawiarni. Hasło bezpieczeństwa ustalone wcześniej.", "Scene: strangers share a table in a crowded café. Safeword agreed beforehand."),
            BiCard("Scenka: przewodnik oprowadza turystę po wymyślonym mieście.", "Scene: a guide shows a tourist around an invented city."),
            BiCard("Scenka: kelner poleca danie spoza karty w eleganckiej restauracji.", "Scene: a waiter recommends an off-menu dish in an elegant restaurant."),
            BiCard("Scenka: bibliotekarz poleca książkę na podstawie trzech pytań.", "Scene: a librarian recommends a book based on three questions."),
            BiCard("Scenka: kapitan statku wydaje rozkazy załodze przed sztormem poduszek.", "Scene: a ship captain gives orders to the crew before a cushion storm."),
            BiCard("Scenka: detektyw bada sprawę znikniętej łyżeczki w kuchni.", "Scene: a detective investigates the case of the missing kitchen teaspoon."),
            BiCard("Scenka: ogrodnik oprowadza gościa po balkonie jak po ogrodzie botanicznym.", "Scene: a gardener shows a guest around the balcony as if a botanical garden."),
            BiCard("Scenka: meteorolog zapowiada pogodę na Waszą randkę z mapą.", "Scene: a meteorologist forecasts weather for your date with a map."),
            BiCard("Scenka: sąsiedzi spotykają się przy skrzynkach pocztowych i wymieniają plotki życzliwe.", "Scene: neighbours meet by the letterboxes and exchange kind gossip."),
            BiCard("Scenka: dyrygent prowadzi partnera nucącego melodię gestami tempa.", "Scene: a conductor leads a partner humming a melody with tempo gestures."),
            BiCard("Scenka: fotograf ustawia partnera do portretu przy oknie za zgodą.", "Scene: a photographer poses their partner for a portrait by the window by consent."),
            BiCard("Finał ról: każde wybiera ulubioną rolę wieczoru i odgrywa ją 30 sekund.", "Roles finale: each chooses a favourite role of the evening and acts it for 30 seconds.")
        ),
        "siedem" to listOf(
            BiCard("Siedem małych przyjemności na ten miesiąc wypiszcie na kartkach i wrzućcie do słoika; co piątek losujecie jedną do zrealizowania.", "Write seven small pleasures for this month on slips and drop them into a jar; every Friday you draw one to make happen."),
            BiCard("Wymień siedem miejsc, które chcecie odwiedzić razem.", "Name seven places you want to visit together."),
            BiCard("Wypisz siedem rzeczy, za które dziękujesz partnerowi.", "List seven things you thank your partner for."),
            BiCard("Wymień siedem piosenek, które kojarzą Ci się z nami.", "Name seven songs that remind you of us."),
            BiCard("Wypisz siedem drobiazgów, które poprawiają Ci humor.", "List seven small things that lift your mood."),
            BiCard("Wymień siedem wspomnień, które chcesz zapisać w kronice.", "Name seven memories you want to record in the chronicle."),
            BiCard("Wypisz siedem umiejętności, których chcecie się nauczyć razem.", "List seven skills you want to learn together."),
            BiCard("Wymień siedem smaków, które lubicie oboje najbardziej.", "Name seven flavours you both like most."),
            BiCard("Wypisz siedem planów na weekendy w tym miesiącu.", "List seven weekend plans for this month."),
            BiCard("Wymień siedem gestów, które sprawiają, że czujesz się kochany/a.", "Name seven gestures that make you feel loved."),
            BiCard("Wypisz siedem książek lub filmów do wspólnego poznania.", "List seven books or films to discover together."),
            BiCard("Wybierzcie jedną siódemkę z listy i zaplanujcie jej realizację.", "Choose one seven from the list and plan its fulfilment.")
        )
    )
}
