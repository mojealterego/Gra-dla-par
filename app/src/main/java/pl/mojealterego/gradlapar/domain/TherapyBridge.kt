package pl.mojealterego.gradlapar.domain

// Punkt 17 AAA: „Most Zrozumienia" — port gry terapeutycznej z Ultimate Edition
// (THERAPY_DECKS: Mapy Miłości Gottmana / Przełącznik NVC / Naprawa &
// Bezpieczeństwo), talie rozbudowane z 4/3/3 do 12/12/12 kart. Ćwiczenia
// komunikacji, nie terapia medyczna. Czysta logika, bez zmiany schematu v9.

enum class TherapyDeck(val title: String, val icon: String) {
    LOVE_MAPS("Mapy Miłości", "🗺️"),
    NVC("Przełącznik NVC", "🕊️"),
    REPAIR("Naprawa & Bezpieczeństwo", "🤝")
}

object TherapyBridge {
    val decks: Map<TherapyDeck, List<String>> = mapOf(
        TherapyDeck.LOVE_MAPS to listOf(
            "Co w tym tygodniu najbardziej Cię zmęczyło i jak dokładnie mogę Cię dziś odciążyć?",
            "Jaka jest jedna mała rzecz, którą ostatnio zrobiłem/am, a która sprawiła, że poczułeś/aś się kochany/a?",
            "Jakie Twoje marzenie na najbliższy rok powinienem/powinnam lepiej poznać i wspierać?",
            "Które nasze wspólne wspomnienie najbardziej daje Ci poczucie bezpieczeństwa?",
            "Co ostatnio sprawiło Ci radość, o czym jeszcze mi nie opowiedziałeś/aś?",
            "Jaka drobna rzecz w naszym domu najbardziej pomaga Ci odpocząć?",
            "Czego najbardziej potrzebujesz ode mnie, gdy masz trudny dzień?",
            "Jakie miejsce chciałbyś/abyś, żebyśmy odwiedzili razem w tym roku i dlaczego?",
            "Co w Twojej pracy lub pasji ostatnio Cię pochłania i co w tym lubisz?",
            "Jaka piosenka, film albo zapach najbardziej kojarzy Ci się z nami?",
            "Czego chciałbyś/abyś się nauczyć razem ze mną?",
            "Za co z ostatniego miesiąca jesteś mi najbardziej wdzięczny/a?"
        ),
        TherapyDeck.NVC to listOf(
            "Dokończ zdanie (NVC): „Kiedy wydarzyło się..., poczułem/am..., ponieważ potrzebuję... Czy możemy spróbować...?”",
            "Powiedz partnerowi jedną rzecz, którą trudno Ci wyrazić bez obwiniania. Partner tylko słucha i powtarza własnymi słowami.",
            "Co sprawia, że w trakcie sprzeczki czujesz się najszybciej atakowany/a, a co pomaga Ci odetchnąć?",
            "Nazwij jedną potrzebę, którą ostatnio odkładałeś/aś na później. Jak możemy ją spełnić w tym tygodniu?",
            "Dokończ: „Czuję się spokojny/a, kiedy Ty...” — podaj konkretny, obserwowalny przykład.",
            "Powiedz o jednej sytuacji z tego tygodnia językiem faktów, bez ocen. Partner nazywa uczucie, które słyszy.",
            "O co chciałbyś/abyś mnie poprosić, ale boisz się odmowy? Poproś teraz — odmowa też jest w porządku.",
            "Co w moich słowach najczęściej brzmi dla Ciebie jak krytyka, nawet gdy jej nie zamierzam?",
            "Dokończ: „Potrzebuję więcej... i mniej... w naszych wieczorach”.",
            "Wybierz jedną drobną prośbę na jutro, sformułowaną pozytywnie: co ma się wydarzyć, a nie czego unikać.",
            "Powiedz partnerowi, co doceniasz w sposobie, w jaki rozwiązujecie nieporozumienia.",
            "Jaką jedną zasadę rozmowy chcielibyście wprowadzić od dziś? Zapiszcie ją wspólnie."
        ),
        TherapyDeck.REPAIR to listOf(
            "Przerwa ko-regulacji: trzymajcie się za ręce przez 60 sekund i wykonajcie 5 wspólnych, spokojnych oddechów.",
            "Docenienie: wymień 3 konkretne cechy charakteru partnera, które najbardziej podziwiasz w trudnych momentach.",
            "Zasada „Stop & Reset”: umówcie się na jedno czułe hasło, które od dziś będzie zatrzymywać kłótnię i dawać 10 minut przerwy.",
            "Przytulenie 20 sekund bez słów — tyle, ile trzeba, by ciało poczuło bezpieczeństwo.",
            "Przeprosiny za jedną drobną rzecz z tego tygodnia, bez „ale”. Partner odpowiada tylko: „Dziękuję, przyjmuję”.",
            "Wspólny spacer lub herbata bez telefonów przez 10 minut, rozmowa tylko o przyjemnych rzeczach.",
            "Powiedz partnerowi: „Jesteśmy drużyną, problem jest po drugiej stronie”. Podajcie sobie ręce na zgodę.",
            "Wymieńcie po jednej rzeczy, którą każde z Was zrobi jutro, by drugiej osobie było lżej.",
            "Usiądźcie plecami do siebie i oddychajcie w jednym rytmie przez minutę.",
            "Przypomnijcie sobie Waszą najtrudniejszą wspólną chwilę, którą udało się przetrwać. Co Wam wtedy pomogło?",
            "Masaż dłoni przez 2 minuty w ciszy, potem zamiana.",
            "Zakończcie dzień zdaniem: „Dziś najbardziej cieszę się, że...” — każde z Was po jednym."
        )
    )

    fun cards(deck: TherapyDeck): List<String> = decks.getValue(deck)
}

data class TherapySession(
    val deck: TherapyDeck = TherapyDeck.LOVE_MAPS,
    val index: Int = 0,
    val completed: Int = 0
) {
    val currentCard: String get() = TherapyBridge.cards(deck)[index % TherapyBridge.cards(deck).size]
    val positionLabel: String get() = (index % TherapyBridge.cards(deck).size + 1).toString() + " / " + TherapyBridge.cards(deck).size

    fun switchDeck(newDeck: TherapyDeck): TherapySession =
        if (newDeck == deck) this else copy(deck = newDeck, index = 0)

    // Ukończona karta: serce dla obojga (jak w Ultimate) i następna karta.
    fun complete(): TherapySession = copy(index = index + 1, completed = completed + 1)

    // Pominięcie bez punktu, też przechodzi dalej — bez presji.
    fun skip(): TherapySession = copy(index = index + 1)
}
