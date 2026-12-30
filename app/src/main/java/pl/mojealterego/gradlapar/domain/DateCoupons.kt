package pl.mojealterego.gradlapar.domain

// Punkt 47 AAA: „Kupony 52 randek" — talia kuponów randkowych z analizy PDF
// „Sto Gier" (mechanika generyczna, treści oryginalne). 52 kupony: 13
// motywów po 4 warianty, jeden na każdy tydzień roku. Losowanie bez
// powtórek spośród niewykorzystanych; kupon można zrealizować albo pominąć
// (wraca do puli). Bez zmiany schematu v9.

data class DateCoupon(val id: String, val theme: String, val title: String, val text: String)

object DateCoupons {
    private val themes: List<Pair<String, List<String>>> = listOf(
        "Spacer" to listOf(
            "Spacer o zachodzie słońca ulubioną trasą.",
            "Spacer w miejsce, w którym jeszcze nie byliście.",
            "Wieczorny spacer z gorącą herbatą w termosie.",
            "Spacer i sesja zdjęć telefonem: portrety siebie nawzajem."
        ),
        "Kuchnia" to listOf(
            "Kolacja z menu tylko z tego, co jest w lodówce.",
            "Wspólne gotowanie dania z nowego przepisu.",
            "Śniadanie do łóżka — kucharz wybierany losem.",
            "Degustacja deserów: trzy słodkości, wspólna ocena."
        ),
        "Film" to listOf(
            "Wieczór filmowy: każde wybiera jeden film z dzieciństwa.",
            "Maraton krótkich filmów animowanych przy popcornie.",
            "Film, którego żadne z Was nie widziało — losujecie gatunek.",
            "Kino domowe: koce, świece i ulubione przekąski."
        ),
        "Muzyka" to listOf(
            "Playlista z Waszych początków i taniec w kuchni.",
            "Każde pokazuje trzy piosenki, które ostatnio odkryło.",
            "Wieczór tylko z muzyką na żywo z koncertów online.",
            "Wspólne śpiewanie przy ulubionych refrenach."
        ),
        "Relaks" to listOf(
            "Kąpiel lub prysznic przy świecach i spokojnej muzyce.",
            "Masaż ramion i pleców — po 10 minut dla każdego.",
            "Dzień bez telefonów przez cały wieczór.",
            "Herbata, koce i czytanie sobie na głos."
        ),
        "Zabawa" to listOf(
            "Wieczór gier planszowych przy herbacie z miodem.",
            "Turniej w grę, w którą dawno nie graliście.",
            "Wspólne układanie puzzli przy muzyce.",
            "Konkurs na najśmieszniejsze zdjęcie z miną."
        ),
        "Wspomnienia" to listOf(
            "Przegląd starych zdjęć i opowieści o nich.",
            "Mapa Waszych miejsc: zaznaczcie, gdzie byliście razem.",
            "List do siebie za rok — schowajcie go wspólnie.",
            "Opowieści o pierwszym spotkaniu, każde swoją wersję."
        ),
        "Przyroda" to listOf(
            "Piknik na kocu — w parku albo w salonie.",
            "Obserwacja gwiazd z balkonu lub podwórka.",
            "Wycieczka rowerowa w pobliskie zielone miejsce.",
            "Zbieranie liści lub kamieni na wspólną pamiątkę."
        ),
        "Kreatywność" to listOf(
            "Rysujecie portrety siebie nawzajem — bez oceniania.",
            "Wspólne zdjęcie artystyczne telefonem z rekwizytami z domu.",
            "Piszecie krótką historyjkę, po jednym zdaniu na zmianę.",
            "Budujecie wieżę z tego, co jest pod ręką. Rekord do pobicia."
        ),
        "Rozmowa" to listOf(
            "Trzy pytania, których nigdy sobie nie zadaliście.",
            "Rozmowa o marzeniach na najbliższy rok.",
            "Każde opowiada o dniu, który chciałoby przeżyć jeszcze raz.",
            "Wieczór wdzięczności: po pięć rzeczy, za które dziękujecie."
        ),
        "Niespodzianka" to listOf(
            "Jedno z Was planuje cały wieczór w tajemnicy.",
            "Drobny prezent do ustalonej kwoty, wręczany z ceremonią.",
            "Losujecie miejsce z mapy okolicy i jedziecie tam.",
            "Kupon wymienny: dziś Ty wybierasz, jutro ja."
        ),
        "Sport" to listOf(
            "Wspólna gimnastyka lub joga z filmu instruktażowego.",
            "Spacer szybkim krokiem: 30 minut bez zatrzymywania.",
            "Gra w badmintona, frisbee albo piłkę w parku.",
            "Nauka prostego układu tanecznego z internetu."
        ),
        "Dom" to listOf(
            "Przemeblowanie jednego kąta mieszkania na próbę.",
            "Wspólne sadzenie rośliny i nadanie jej imienia.",
            "Porządkowanie zdjęć i wybór dziesięciu do wydruku.",
            "Wieczór przy świecach bez ekranów, tylko rozmowa."
        )
    )

    val coupons: List<DateCoupon> = themes.flatMapIndexed { t, (theme, variants) ->
        variants.mapIndexed { v, text ->
            DateCoupon(id = "coupon-${t * 4 + v + 1}", theme = theme, title = "$theme ${v + 1}", text = text)
        }
    }

    fun byId(id: String): DateCoupon? = coupons.firstOrNull { it.id == id }
}

data class DateCouponsSession(
    val usedIds: Set<String> = emptySet(),
    val currentId: String? = null,
    val redeemed: Int = 0
) {
    val remaining: List<DateCoupon> get() = DateCoupons.coupons.filter { it.id !in usedIds }
    val current: DateCoupon? get() = currentId?.let { DateCoupons.byId(it) }
    val exhausted: Boolean get() = remaining.isEmpty() && currentId == null

    // Losowanie deterministyczne z seeda, bez powtórek spośród pozostałych.
    fun draw(seed: Long): DateCouponsSession {
        if (currentId != null) return this
        val pool = remaining
        if (pool.isEmpty()) return this
        val index = (((seed % pool.size) + pool.size) % pool.size).toInt()
        return copy(currentId = pool[index].id)
    }

    fun redeem(): DateCouponsSession {
        val id = currentId ?: return this
        return copy(usedIds = usedIds + id, currentId = null, redeemed = redeemed + 1)
    }

    // Pominięcie: kupon wraca do puli, bez kary.
    fun skip(): DateCouponsSession = copy(currentId = null)

    fun reset(): DateCouponsSession = DateCouponsSession()
}
