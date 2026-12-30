package pl.mojealterego.gradlapar.domain

// Punkt 54 AAA (roadmapa, Etap 2): ochrona idempotentna pozostałych
// szybkich akcji UI. Rzuty Journey/Ludo i kroki protokołu chroni już
// ActionDebouncer w ViewModelu; ta bramka chroni akcje panelowe i karty
// (wykonane/pomiń, nagroda finałowa, nowa gra) przed podwójnym kliknięciem.
// Klucze są niezależne: blokada „complete-card" nie blokuje „skip-card".
// Czysta logika z wstrzykiwanym czasem (nanosekundy), bez zmiany schematu v9.
class QuickActionGate(
    private val windowNanos: Long = DEFAULT_WINDOW_NANOS
) {
    private val lastAccepted = mutableMapOf<String, Long>()

    // true = akcja przyjęta (i zapamiętana); false = duplikat w oknie czasu.
    @Synchronized
    fun tryAcquire(key: String, nowNanos: Long): Boolean {
        if (key.isBlank()) return false
        val last = lastAccepted[key]
        if (last != null && nowNanos - last < windowNanos) return false
        lastAccepted[key] = nowNanos
        return true
    }

    // Czy akcja przeszłaby teraz, bez jej przyjmowania (np. stan przycisku).
    @Synchronized
    fun isReady(key: String, nowNanos: Long): Boolean {
        if (key.isBlank()) return false
        val last = lastAccepted[key] ?: return true
        return nowNanos - last >= windowNanos
    }

    // Jawne zwolnienie klucza, np. po zmianie karty: nowa karta to nowa akcja.
    @Synchronized
    fun release(key: String) {
        lastAccepted.remove(key)
    }

    @Synchronized
    fun reset() {
        lastAccepted.clear()
    }

    companion object {
        const val DEFAULT_WINDOW_NANOS: Long = 400_000_000L // 400 ms
    }
}
