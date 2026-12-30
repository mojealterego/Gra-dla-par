package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

/**
 * Punkt 136: near-dublety talii. Podobieństwo Jaccarda zbiorów tokenów
 * (małe litery, tokeny literowo-cyfrowe) osobno dla PL i EN, próg 0,75,
 * na wszystkich kartach talii: PDF 70×48, klasyki (prawdy/wyzwania/
 * butelka/kalambury), talie Biblioteki 13×36 oraz katalog 216.
 * Przed punktem 136: długie karty (≥10 tokenów PL) 44 pary PL / 80 EN
 * (same talie BiCard 38 PL — liczba z audytu 129 — i 78 EN);
 * wszystkie karty 406 PL / 383 EN. Przepisano 131 kart
 * (PdfCards123 71, ClassicCards123 32, katalog 28) przy zachowaniu
 * id, liczby kart, kategorii i efektów.
 *
 * Udokumentowane wyjątki (szablony mechaniki, nie near-dublety treści):
 * 1. Talia Biblioteki „duet-slow”: karta to stała instrukcja
 *    „Naprowadź partnera jednym słowem na hasło: X.” — zmienną jest
 *    samo hasło, więc pary wewnątrz talii mają Jaccarda 0,75 z natury
 *    mechaniki (325 par PL / 259 EN). Pary duet-slow z kartami spoza
 *    talii NIE są wyłączone.
 * Punkt 139: pięć krótkich par z ClassicGames.kt (role, masaz,
 * pytanie-dnia, wyzwania, czekolada) przepisanych przy zachowaniu
 * liczby kart, kategorii i zgody — wyjątek ClassicGames usunięty,
 * jedynym wyjątkiem zostaje szablon mechaniki duet-slow powyżej.
 * Poza zakresem: krótkie opcje wyboru quizu/„Co wolisz?” i stwierdzenia
 * dwóch prawd (stem pytania jest celowo stały), jak w Audit129Test.
 */
class DeckUniqueness136Test {

    private data class Entry(val deck: String, val pl: String, val en: String)

    private fun entries(): List<Entry> {
        val out = mutableListOf<Entry>()
        PdfGames112.games.forEach { g ->
            g.cards.forEach { out += Entry("pdf/${g.id}", it.pl, it.en) }
        }
        TruthOrDareGame.truths.forEach { out += Entry("truths", it.pl, it.en) }
        TruthOrDareGame.dares.forEach { out += Entry("dares", it.pl, it.en) }
        BottleGame.tasks.forEach { out += Entry("bottle", it.pl, it.en) }
        CharadesGame.prompts.forEach { out += Entry("charades", it.pl, it.en) }
        LibraryDecks.decks.forEach { (id, deck) ->
            deck.forEach { out += Entry("library/$id", it.pl, it.en) }
        }
        CardCatalog.cards.forEach { card ->
            out += Entry(
                "katalog/${card.id}", card.text,
                CatalogTranslations.english.getValue(card.id).text
            )
        }
        return out
    }

    private fun tokens(text: String): Set<String> =
        text.lowercase().split(Regex("[^\\p{L}\\p{N}]+"))
            .filter { it.isNotEmpty() }.toSet()

    private fun jaccard(a: Set<String>, b: Set<String>): Double {
        if (a.isEmpty() || b.isEmpty()) return 0.0
        val inter = if (a.size <= b.size) a.count { it in b } else b.count { it in a }
        return inter.toDouble() / (a.size + b.size - inter)
    }

    private fun offendingPairs(english: Boolean): List<String> {
        val entries = entries()
        val sets = entries.map { tokens(if (english) it.en else it.pl) }
        // Sortowanie wg rozmiaru zbioru: Jaccard ≥0,75 wymaga
        // min/max ≥0,75, więc dla każdego i przeglądamy tylko j
        // o rozmiarze ≤ size(i)/0,75.
        val order = entries.indices.sortedBy { sets[it].size }
        val bad = mutableListOf<String>()
        for (oi in order.indices) {
            val i = order[oi]
            for (oj in oi + 1 until order.size) {
                val j = order[oj]
                if (sets[j].size > sets[i].size / 0.75) break
                val a = entries[i]; val b = entries[j]
                if (a.deck == "library/duet-slow" && b.deck == "library/duet-slow") continue
                val sim = jaccard(sets[i], sets[j])
                if (sim >= 0.75) {
                    bad += "${"%.3f".format(sim)} [${a.deck}] ${if (english) a.en else a.pl}" +
                        " || [${b.deck}] ${if (english) b.en else b.pl}"
                }
            }
        }
        return bad
    }

    @Test fun noNearDuplicatesInPolishDecks() {
        val bad = offendingPairs(english = false)
        assertTrue("near-dublety PL ≥0,75:\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    @Test fun noNearDuplicatesInEnglishDecks() {
        val bad = offendingPairs(english = true)
        assertTrue("near-dublety EN ≥0,75:\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    @Test fun deckCardCountAndExactUniqueness() {
        // 3360 PDF + 624 klasyki/biblioteka + 216 katalog.
        val all = entries()
        assertEquals(4200, all.size)
        assertEquals(36, LibraryDecks.decks.getValue("duet-slow").size)
        // Punkt 139: 4200 kart unikalnych dokładnie (PL i EN osobno),
        // bez listy wyjątków ClassicGames.
        assertEquals(4200, all.map { it.pl }.toSet().size)
        assertEquals(4200, all.map { it.en }.toSet().size)
    }
}
