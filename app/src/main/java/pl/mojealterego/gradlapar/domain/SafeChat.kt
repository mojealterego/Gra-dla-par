package pl.mojealterego.gradlapar.domain

// Punkt 28 AAA: bezpieczny czat po dopasowaniu (The Dating Game / online).
// Zakaz numerów, e-maili, linków, mediów społecznościowych i zdjęć — filtr
// działa w domenie, serwer musi go powtórzyć (docs/ONLINE_ARCHITECTURE.md).
// Czat tekstowy lub głosowy; otwarcie tylko po dopasowaniu i zgodzie bota.
// Bez schematu v9.

enum class ChatMode { TEXT, VOICE }
enum class ChatViolation { PHONE, EMAIL, LINK, SOCIAL_MEDIA, HANDLE, PHOTO_REQUEST }

data class ChatFilterResult(
    val allowed: Boolean,
    val redactedText: String,
    val violations: Set<ChatViolation>
)

object SafeChatFilter {
    private val email = Regex("""[\w.+-]+@[\w-]+\.[\w.]+""")
    private val link = Regex("""(?i)\b(https?://|www\.)\S+|\b[\w-]+\.(pl|com|net|org|io|me|gg|xyz)\b""")
    private val phone = Regex("""(\+?\d[\s-]?){9,}""")
    private val handle = Regex("""@[A-Za-z0-9_.]{3,}""")
    private val social = Regex(
        """(?i)\b(instagram|insta|facebook|messenger|whatsapp|telegram|snapchat|snap|tiktok|signal|discord)\b""")
    private val photoRequest = Regex(
        """(?i)(wyślij|wyslij|pokaż|pokaz|send|share).{0,20}(zdjęci|zdjec|foto|photo|pic|selfie)""")

    fun filter(text: String): ChatFilterResult {
        val violations = mutableSetOf<ChatViolation>()
        var redacted = text
        fun apply(regex: Regex, violation: ChatViolation) {
            if (regex.containsMatchIn(redacted)) {
                violations += violation
                redacted = regex.replace(redacted, "[ukryte]")
            }
        }
        apply(email, ChatViolation.EMAIL)
        apply(link, ChatViolation.LINK)
        apply(phone, ChatViolation.PHONE)
        apply(social, ChatViolation.SOCIAL_MEDIA)
        apply(handle, ChatViolation.HANDLE)
        if (photoRequest.containsMatchIn(text)) violations += ChatViolation.PHOTO_REQUEST
        return ChatFilterResult(violations.isEmpty(), redacted, violations)
    }
}

data class SafeChatSession(
    val matched: Boolean = false,
    val botApproved: Boolean = false,
    val bothConsented: Boolean = false,
    val mode: ChatMode = ChatMode.TEXT,
    val microphoneConsentBoth: Boolean = false,
    val blocked: Boolean = false,
    val reported: Boolean = false,
    val sentMessages: Int = 0,
    val rejectedMessages: Int = 0
) {
    val open: Boolean get() = matched && botApproved && bothConsented && !blocked &&
        (mode == ChatMode.TEXT || microphoneConsentBoth)

    fun send(text: String): Pair<SafeChatSession, ChatFilterResult> {
        val result = SafeChatFilter.filter(text)
        if (!open || text.isBlank()) {
            return copy(rejectedMessages = rejectedMessages + 1) to
                ChatFilterResult(false, "", result.violations)
        }
        return if (result.allowed)
            copy(sentMessages = sentMessages + 1) to result
        else
            copy(rejectedMessages = rejectedMessages + 1) to result
    }

    // Zdjęć nie da się wysłać w czacie — brak takiej funkcji z założenia.
    fun sendPhoto(): Boolean = false

    fun block(): SafeChatSession = copy(blocked = true)
    fun report(): SafeChatSession = copy(reported = true, blocked = true)
}
