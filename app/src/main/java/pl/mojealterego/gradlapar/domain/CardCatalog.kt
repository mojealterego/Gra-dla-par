package pl.mojealterego.gradlapar.domain

object CardCatalog {
    val cards: List<GameCard> = listOf(
        card("q1", "Wspomnienie", "Jaki wspólny moment najchętniej przeżyjesz jeszcze raz?", CardCategory.QUESTION, Mood.ROMANTIC),
        card("q2", "Małe rzeczy", "Jaki drobiazg, który robię, najbardziej poprawia Ci humor?", CardCategory.QUESTION, Mood.ROMANTIC),
        card("q3", "Nasza przyszłość", "Jak wyglądałby nasz idealny wspólny weekend za rok?", CardCategory.QUESTION),
        card("q4", "Szczerość", "Czego chciał(a)byś częściej doświadczać w naszym związku?", CardCategory.QUESTION, Mood.ROMANTIC),
        card("q5", "Pierwsze wrażenie", "Co zapamiętałeś(-aś) z naszego pierwszego spotkania?", CardCategory.QUESTION),
        card("a1", "Ciepły uścisk", "Przytulcie się przez 30 sekund, bez pośpiechu.", CardCategory.AFFECTION, seconds = 30),
        card("a2", "Pocałunek", "Podaruj partnerowi pocałunek wybrany przez niego.", CardCategory.AFFECTION),
        card("a3", "Masaż dłoni", "Zrób partnerowi dwuminutowy masaż dłoni.", CardCategory.AFFECTION, seconds = 120),
        card("a4", "Bliskość", "Usiądźcie blisko i przez chwilę trzymajcie się za ręce.", CardCategory.AFFECTION),
        card("c1", "Taniec", "Zatańczcie razem do piosenki wybranej przez partnera.", CardCategory.CHALLENGE, seconds = 60),
        card("c2", "Komplement", "Powiedz trzy rzeczy, które naprawdę podziwiasz w partnerze.", CardCategory.CHALLENGE),
        card("c3", "Kalambury", "Pokaż bez słów scenę z waszej pierwszej randki.", CardCategory.CHALLENGE, Mood.PLAYFUL),
        card("c4", "Improwizacja", "Wymyślcie w 30 sekund nazwę i slogan dla waszej wspólnej kawiarni.", CardCategory.CHALLENGE, Mood.PLAYFUL),
        card("t1", "Wspólny plan", "Wybierzcie jedną nową rzecz, którą zrobicie razem w tym miesiącu.", CardCategory.TOGETHER),
        card("t2", "Jedno życzenie", "Każde z was mówi po jednym małym życzeniu na ten tydzień.", CardCategory.TOGETHER),
        card("t3", "Wspólna playlista", "Dodajcie po jednej piosence do waszej playlisty.", CardCategory.TOGETHER),
        card("s1", "Niespodzianka", "Wymyślcie spontaniczną mini-randkę, którą da się zrobić dziś.", CardCategory.SURPRISE, Mood.PLAYFUL),
        card("s2", "Zamiana ról", "Przez minutę naśladujcie nawzajem swoje codzienne powiedzonka.", CardCategory.SURPRISE, Mood.PLAYFUL),
        card("s3", "Dwa kroki bliżej", "Przesuń swój pionek o dwa pola do przodu.", CardCategory.SURPRISE, effect = CardEffect.MOVE_FORWARD, effectValue = 2),
        card("s4", "Dodatkowa szansa", "Zachowujesz kolejkę i rzucasz kostką jeszcze raz.", CardCategory.SURPRISE, effect = CardEffect.EXTRA_ROLL),
        card("s5", "Dwa ciepłe serca", "Zdobądź dwa dodatkowe serca za wspólny dobry moment.", CardCategory.SURPRISE, effect = CardEffect.BONUS_HEARTS, effectValue = 2),
        card("s6", "Razem na szlaku", "Partner dołącza do Ciebie na tym samym polu.", CardCategory.SURPRISE, effect = CardEffect.PULL_PARTNER),
        card("s7", "Krok w tył, serce do przodu", "Cofnij się o dwa pola i zdobądź dwa serca.", CardCategory.SURPRISE, effect = CardEffect.MOVE_BACK_WITH_HEARTS, effectValue = 2),
        card("s8", "Zamiana miejsc", "Wymieńcie się pozycjami na planszy.", CardCategory.SURPRISE, effect = CardEffect.SWAP_POSITIONS),
        card("k1", "Złoty kupon", "Kupon na śniadanie przygotowane przez drugą osobę.", CardCategory.COUPON),
        card("k2", "Wieczór wyboru", "Kupon: zwycięzca wybiera film lub wspólną aktywność.", CardCategory.COUPON),
        card("k3", "Czas tylko dla nas", "Kupon na godzinę wspólnego czasu bez telefonów.", CardCategory.COUPON),
        card("sp1", "Odważne pytanie", "Jaką nową, uzgodnioną przez oboje rzecz chcielibyście kiedyś wypróbować?", CardCategory.QUESTION, Mood.SPICY),
        card("sp2", "Wybór partnera", "Wybierzcie czuły gest, na który oboje macie dziś ochotę.", CardCategory.AFFECTION, Mood.SPICY),
        card("sp3", "Granice i pragnienia", "Powiedzcie sobie, co jest przyjemne, a co pozostaje poza waszymi granicami.", CardCategory.QUESTION, Mood.SPICY)
    )

    private fun card(id: String, title: String, text: String, category: CardCategory, mood: Mood = Mood.MIXED, seconds: Int = 0, effect: CardEffect = CardEffect.NONE, effectValue: Int = 0) =
        GameCard(id, title, text, category, mood, seconds, effect = effect, effectValue = effectValue)
}
