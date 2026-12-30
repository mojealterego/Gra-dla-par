package pl.mojealterego.gradlapar.domain

import java.io.StringReader
import java.io.StringWriter
import java.nio.charset.StandardCharsets
import java.util.Base64
import java.util.Properties

/**
 * Punkty 43 i 57 AAA: persystencja sesji gier panelowych pod osobnym
 * kluczem SharedPreferences, poza schematem zapisu gry v9 — jak
 * reduced_motion/app_language. Punkt 43: Royal Truth Ekipa, CHEMIA,
 * Royal Truth dla Dwojga. Punkt 57 dokłada Mapę Granic (45), Pięć
 * Zmysłów (46), Kupony 52 randek (47), Dziennik wdzięczności (50)
 * i Wieczór w 15 minut (52). Format jak BackupCodec: Properties +
 * Base64 UTF-8 dla tekstów, wersja 1; nowe sekcje są opcjonalne
 * (flagi *.present), więc zapisy z punktu 43 nadal się dekodują.
 * Odczyt waliduje całość: uszkodzony, za duży albo nieznanej wersji
 * zapis zwraca null, a wywołujący używa świeżej sesji (fallback).
 */
data class PanelSessions(
    val royalParty: RoyalPartySession? = null,
    val chemia: ChemiaSession? = null,
    val royal: RoyalSession? = null,
    val boundary: BoundaryMapSession? = null,
    val fiveSenses: FiveSensesSession? = null,
    val dateCoupons: DateCouponsSession? = null,
    val gratitude: GratitudeSession? = null,
    val quickEvening: QuickEveningSession? = null
) {
    val isEmpty: Boolean
        get() = royalParty == null && chemia == null && royal == null &&
            boundary == null && fiveSenses == null && dateCoupons == null &&
            gratitude == null && quickEvening == null
}

object PanelSessionCodec {
    private const val VERSION = "1"
    const val MAX_CHARS = 160_000
    private const val MAX_SCORE = 10_000
    private const val MAX_COUNTER = 100_000
    // 140 znaków UTF-8 w Base64 to maks. ok. 560 znaków.
    private const val MAX_GRATITUDE_TEXT_BASE64 = 768

    fun encode(sessions: PanelSessions): String {
        val properties = Properties()
        properties.setProperty("panel_version", VERSION)
        sessions.royalParty?.let { party ->
            properties.setProperty("party.present", "1")
            properties.setProperty("party.count", party.names.size.toString())
            party.names.forEachIndexed { index, name ->
                putText(properties, "party.name.$index", name.take(RoyalPartyRules.MAX_NAME_LENGTH))
                properties.setProperty("party.score.$index", party.scores[index].coerceIn(-MAX_SCORE, MAX_SCORE).toString())
            }
            properties.setProperty("party.current", party.currentPlayer.toString())
            properties.setProperty("party.target", party.targetPlayer.toString())
            properties.setProperty("party.task_type", party.taskType?.name ?: "NONE")
            properties.setProperty("party.task_index", party.taskIndex.coerceIn(-MAX_COUNTER, MAX_COUNTER).toString())
            properties.setProperty("party.verdict", party.verdict?.name ?: "NONE")
            properties.setProperty("party.series", party.seriesLeft.coerceIn(0, 3).toString())
            properties.setProperty("party.taken_over", if (party.takenOver) "1" else "0")
            properties.setProperty("party.turns", party.turnsCompleted.coerceIn(0, MAX_COUNTER).toString())
            properties.setProperty("party.max_rounds", party.maxRounds.coerceIn(RoyalPartyRules.MIN_ROUNDS, RoyalPartyRules.MAX_ROUNDS).toString())
        }
        sessions.chemia?.let { chemia ->
            properties.setProperty("chemia.present", "1")
            properties.setProperty("chemia.heat", chemia.heat.coerceIn(0, 100).toString())
            properties.setProperty("chemia.chain", chemia.chain.coerceIn(1, 4).toString())
            properties.setProperty("chemia.current", chemia.currentPlayer.coerceIn(0, 1).toString())
            properties.setProperty("chemia.card_index", chemia.cardIndex.coerceIn(0, MAX_COUNTER).toString())
            properties.setProperty("chemia.rounds", chemia.rounds.coerceIn(0, MAX_COUNTER).toString())
        }
        sessions.royal?.let { royal ->
            properties.setProperty("royal.present", "1")
            properties.setProperty("royal.current", royal.currentPlayer.coerceIn(0, 1).toString())
            properties.setProperty("royal.score.0", royal.scores[0].coerceIn(-MAX_SCORE, MAX_SCORE).toString())
            properties.setProperty("royal.score.1", royal.scores[1].coerceIn(-MAX_SCORE, MAX_SCORE).toString())
            properties.setProperty("royal.task_type", royal.taskType?.name ?: "NONE")
            properties.setProperty("royal.task_index", royal.taskIndex.coerceIn(-MAX_COUNTER, MAX_COUNTER).toString())
            properties.setProperty("royal.verdict", royal.verdict?.name ?: "NONE")
            properties.setProperty("royal.series", royal.seriesLeft.coerceIn(0, 3).toString())
            properties.setProperty("royal.taken_over", if (royal.takenOver) "1" else "0")
            properties.setProperty("royal.rounds", royal.rounds.coerceIn(0, MAX_COUNTER).toString())
        }

        sessions.boundary?.let { boundary ->
            properties.setProperty("boundary.present", "1")
            properties.setProperty("boundary.current", boundary.currentPlayer.coerceIn(0, 1).toString())
            boundary.answers.forEachIndexed { player, row ->
                row.forEachIndexed { area, level ->
                    properties.setProperty("boundary.answer.$player.$area", level?.name ?: "NONE")
                }
            }
        }
        sessions.fiveSenses?.let { senses ->
            properties.setProperty("senses.present", "1")
            Sense.values().forEach { sense ->
                properties.setProperty(
                    "senses.position.${sense.name}",
                    (senses.positions[sense] ?: 0).coerceIn(0, MAX_COUNTER).toString()
                )
            }
            properties.setProperty("senses.done", senses.done.joinToString(",") { it.name })
            properties.setProperty("senses.skipped", senses.skipped.joinToString(",") { it.name })
            properties.setProperty("senses.rounds", senses.roundsCompleted.coerceIn(0, MAX_COUNTER).toString())
        }
        sessions.dateCoupons?.let { coupons ->
            properties.setProperty("coupons.present", "1")
            properties.setProperty("coupons.used", coupons.usedIds.sorted().joinToString(","))
            properties.setProperty("coupons.current", coupons.currentId ?: "NONE")
            properties.setProperty("coupons.redeemed", coupons.redeemed.coerceIn(0, DateCoupons.coupons.size).toString())
        }
        sessions.gratitude?.let { gratitude ->
            properties.setProperty("gratitude.present", "1")
            val entries = gratitude.entries.takeLast(GratitudeJournal.MAX_ENTRIES)
            properties.setProperty("gratitude.count", entries.size.toString())
            entries.forEachIndexed { index, entry ->
                properties.setProperty("gratitude.day.$index", entry.epochDay.toString())
                properties.setProperty("gratitude.player.$index", entry.player.coerceIn(0, 1).toString())
                putText(properties, "gratitude.text.$index", entry.text.take(GratitudeJournal.MAX_TEXT_LENGTH))
            }
        }
        sessions.quickEvening?.let { quick ->
            properties.setProperty("quick.present", "1")
            properties.setProperty("quick.done", quick.done.sorted().joinToString(","))
            properties.setProperty("quick.skipped", quick.skipped.sorted().joinToString(","))
        }
        return StringWriter().also { properties.store(it, null) }.toString()
    }

    fun decode(raw: String?): PanelSessions? {
        if (raw.isNullOrBlank() || raw.length > MAX_CHARS) return null
        return runCatching {
            val properties = Properties().apply { load(StringReader(raw)) }
            require(properties.getProperty("panel_version") == VERSION)
            PanelSessions(
                royalParty = if (properties.getProperty("party.present") == "1") decodeParty(properties) else null,
                chemia = if (properties.getProperty("chemia.present") == "1") decodeChemia(properties) else null,
                royal = if (properties.getProperty("royal.present") == "1") decodeRoyal(properties) else null,
                boundary = if (properties.getProperty("boundary.present") == "1") decodeBoundary(properties) else null,
                fiveSenses = if (properties.getProperty("senses.present") == "1") decodeFiveSenses(properties) else null,
                dateCoupons = if (properties.getProperty("coupons.present") == "1") decodeDateCoupons(properties) else null,
                gratitude = if (properties.getProperty("gratitude.present") == "1") decodeGratitude(properties) else null,
                quickEvening = if (properties.getProperty("quick.present") == "1") decodeQuickEvening(properties) else null
            )
        }.getOrNull()
    }

    /** Bezpieczny fallback dla UI: uszkodzony zapis = puste sesje, bez wyjątku. */
    fun decodeOrEmpty(raw: String?): PanelSessions = decode(raw) ?: PanelSessions()

    private fun decodeParty(properties: Properties): RoyalPartySession {
        val count = intProperty(properties, "party.count")
        require(count in RoyalPartyRules.MIN_PLAYERS..RoyalPartyRules.MAX_PLAYERS)
        val names = (0 until count).map { readText(properties, "party.name.$it") }
        val normalized = RoyalPartyRules.normalizedNames(names) ?: error("Invalid party names")
        val scores = (0 until count).map {
            intProperty(properties, "party.score.$it").also { score -> require(score in -MAX_SCORE..MAX_SCORE) }
        }
        val current = intProperty(properties, "party.current")
        require(current in 0 until count)
        val target = intProperty(properties, "party.target")
        require(target == -1 || (target in 0 until count && target != current))
        val taskType = taskTypeProperty(properties, "party.task_type")
        require(taskType == null || target in 0 until count)
        val maxRounds = intProperty(properties, "party.max_rounds")
        require(maxRounds in RoyalPartyRules.MIN_ROUNDS..RoyalPartyRules.MAX_ROUNDS)
        val turns = intProperty(properties, "party.turns")
        require(turns in 0..maxRounds * count)
        val series = intProperty(properties, "party.series")
        require(series in 0..3)
        return RoyalPartySession(
            names = normalized,
            scores = scores,
            currentPlayer = current,
            targetPlayer = target,
            taskType = taskType,
            taskIndex = intProperty(properties, "party.task_index").also { require(it in -MAX_COUNTER..MAX_COUNTER) },
            verdict = verdictProperty(properties, "party.verdict"),
            seriesLeft = series,
            takenOver = flagProperty(properties, "party.taken_over"),
            turnsCompleted = turns,
            maxRounds = maxRounds
        )
    }

    private fun decodeChemia(properties: Properties): ChemiaSession {
        val heat = intProperty(properties, "chemia.heat"); require(heat in 0..100)
        val chain = intProperty(properties, "chemia.chain"); require(chain in 1..4)
        val current = intProperty(properties, "chemia.current"); require(current in 0..1)
        val cardIndex = intProperty(properties, "chemia.card_index"); require(cardIndex in 0..MAX_COUNTER)
        val rounds = intProperty(properties, "chemia.rounds"); require(rounds in 0..MAX_COUNTER)
        return ChemiaSession(heat, chain, current, cardIndex, rounds)
    }

    private fun decodeRoyal(properties: Properties): RoyalSession {
        val current = intProperty(properties, "royal.current"); require(current in 0..1)
        val score0 = intProperty(properties, "royal.score.0"); require(score0 in -MAX_SCORE..MAX_SCORE)
        val score1 = intProperty(properties, "royal.score.1"); require(score1 in -MAX_SCORE..MAX_SCORE)
        val series = intProperty(properties, "royal.series"); require(series in 0..3)
        val rounds = intProperty(properties, "royal.rounds"); require(rounds in 0..MAX_COUNTER)
        return RoyalSession(
            currentPlayer = current,
            scores = listOf(score0, score1),
            taskType = taskTypeProperty(properties, "royal.task_type"),
            taskIndex = intProperty(properties, "royal.task_index").also { require(it in -MAX_COUNTER..MAX_COUNTER) },
            verdict = verdictProperty(properties, "royal.verdict"),
            seriesLeft = series,
            takenOver = flagProperty(properties, "royal.taken_over"),
            rounds = rounds
        )
    }


    private fun decodeBoundary(properties: Properties): BoundaryMapSession {
        val current = intProperty(properties, "boundary.current")
        require(current in 0..1)
        val answers = (0..1).map { player ->
            BoundaryMap.areas.indices.map { area ->
                when (val raw = properties.getProperty("boundary.answer.$player.$area")) {
                    "NONE" -> null
                    else -> ComfortLevel.valueOf(raw ?: error("Missing boundary answer"))
                }
            }
        }
        return BoundaryMapSession(answers = answers, currentPlayer = current)
    }

    private fun decodeFiveSenses(properties: Properties): FiveSensesSession {
        val positions = Sense.values().associateWith { sense ->
            intProperty(properties, "senses.position.${sense.name}")
                .also { require(it in 0..MAX_COUNTER) }
        }
        val done = senseSetProperty(properties, "senses.done")
        val skipped = senseSetProperty(properties, "senses.skipped")
        require(done.intersect(skipped).isEmpty())
        val rounds = intProperty(properties, "senses.rounds")
        require(rounds in 0..MAX_COUNTER)
        return FiveSensesSession(positions, done, skipped, rounds)
    }

    private fun senseSetProperty(properties: Properties, key: String): Set<Sense> {
        val raw = properties.getProperty(key) ?: error("Missing $key")
        if (raw.isEmpty()) return emptySet()
        val senses = raw.split(",").map { Sense.valueOf(it) }
        require(senses.size == senses.toSet().size)
        return senses.toSet()
    }

    private fun decodeDateCoupons(properties: Properties): DateCouponsSession {
        val knownIds = DateCoupons.coupons.map { it.id }.toSet()
        val rawUsed = properties.getProperty("coupons.used") ?: error("Missing coupons.used")
        val used = if (rawUsed.isEmpty()) emptySet() else rawUsed.split(",").toSet()
        require(used.all { it in knownIds })
        require(rawUsed.isEmpty() || used.size == rawUsed.split(",").size)
        val current = when (val raw = properties.getProperty("coupons.current")) {
            "NONE" -> null
            else -> (raw ?: error("Missing coupons.current")).also {
                require(it in knownIds && it !in used)
            }
        }
        val redeemed = intProperty(properties, "coupons.redeemed")
        // Domena: redeem() dodaje id do used i podnosi licznik razem.
        require(redeemed == used.size)
        return DateCouponsSession(usedIds = used, currentId = current, redeemed = redeemed)
    }

    private fun decodeGratitude(properties: Properties): GratitudeSession {
        val count = intProperty(properties, "gratitude.count")
        require(count in 0..GratitudeJournal.MAX_ENTRIES)
        val entries = (0 until count).map { index ->
            val day = properties.getProperty("gratitude.day.$index")?.toLongOrNull()
                ?: error("Missing gratitude day")
            val player = intProperty(properties, "gratitude.player.$index")
            require(player in 0..1)
            val text = readText(properties, "gratitude.text.$index", MAX_GRATITUDE_TEXT_BASE64)
            require(text.isNotBlank() && text.length <= GratitudeJournal.MAX_TEXT_LENGTH)
            GratitudeEntry(epochDay = day, player = player, text = text)
        }
        // Jeden wpis na osobę dziennie — duplikat oznacza uszkodzony zapis.
        require(entries.map { it.epochDay to it.player }.toSet().size == entries.size)
        return GratitudeSession(entries)
    }

    private fun decodeQuickEvening(properties: Properties): QuickEveningSession {
        val done = stepSetProperty(properties, "quick.done")
        val skipped = stepSetProperty(properties, "quick.skipped")
        require(done.intersect(skipped).isEmpty())
        return QuickEveningSession(done = done, skipped = skipped)
    }

    private fun stepSetProperty(properties: Properties, key: String): Set<Int> {
        val raw = properties.getProperty(key) ?: error("Missing $key")
        if (raw.isEmpty()) return emptySet()
        val steps = raw.split(",").map { it.toIntOrNull() ?: error("Invalid $key") }
        require(steps.all { it in 0..2 } && steps.size == steps.toSet().size)
        return steps.toSet()
    }

    private fun intProperty(properties: Properties, key: String): Int =
        properties.getProperty(key)?.toIntOrNull() ?: error("Missing $key")

    private fun flagProperty(properties: Properties, key: String): Boolean =
        when (properties.getProperty(key)) {
            "0" -> false
            "1" -> true
            else -> error("Invalid $key")
        }

    private fun taskTypeProperty(properties: Properties, key: String): RoyalTaskType? =
        when (val raw = properties.getProperty(key)) {
            "NONE" -> null
            else -> RoyalTaskType.valueOf(raw ?: error("Missing $key"))
        }

    private fun verdictProperty(properties: Properties, key: String): PolygraphVerdict? =
        when (val raw = properties.getProperty(key)) {
            "NONE" -> null
            else -> PolygraphVerdict.valueOf(raw ?: error("Missing $key"))
        }

    private fun putText(properties: Properties, key: String, value: String) {
        properties.setProperty(
            key,
            Base64.getEncoder().encodeToString(value.toByteArray(StandardCharsets.UTF_8))
        )
    }

    private fun readText(properties: Properties, key: String, maxLength: Int = 128): String {
        val raw = properties.getProperty(key) ?: error("Missing $key")
        require(raw.length <= maxLength)
        return String(Base64.getDecoder().decode(raw), StandardCharsets.UTF_8)
    }
}
