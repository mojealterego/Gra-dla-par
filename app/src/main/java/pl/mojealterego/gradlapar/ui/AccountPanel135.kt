package pl.mojealterego.gradlapar.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pl.mojealterego.gradlapar.data.AccountHttpClient135
import pl.mojealterego.gradlapar.data.SecureTokenStore135
import pl.mojealterego.gradlapar.domain.AccountClient135
import pl.mojealterego.gradlapar.domain.AccountError135
import pl.mojealterego.gradlapar.domain.AccountEmail157
import pl.mojealterego.gradlapar.domain.AccountExport153
import pl.mojealterego.gradlapar.domain.AccountPassword154
import pl.mojealterego.gradlapar.domain.AccountPrivacy153
import pl.mojealterego.gradlapar.domain.AccountProfile135
import pl.mojealterego.gradlapar.domain.AccountSession156
import pl.mojealterego.gradlapar.domain.EmailChangeError157
import pl.mojealterego.gradlapar.domain.PasswordChangeError154
import pl.mojealterego.gradlapar.domain.Plan
import pl.mojealterego.gradlapar.domain.PrestigeDesign

/**
 * Punkt 135: panel konta Prestige PL/EN. Rejestracja/logowanie/
 * wylogowanie/odświeżenie przez AccountHttpClient135 (failover
 * primary/fallback), token sesji w SecureTokenStore135 (Keystore
 * AES-GCM), w UI tylko zamaskowany. Hasło czyszczone od razu po
 * wysłaniu i nigdy nie zapisywane. Plan i status 18+ pochodzą
 * z konta na serwerze — klient ich nie deklaruje.
 *
 * Punkt 153: eksport danych (GET /auth/export: podgląd JSON,
 * kopiowanie, udostępnianie) i usunięcie konta (DELETE /auth/me)
 * z przepisaniem frazy potwierdzającej; po usunięciu lokalna sesja
 * i plan czyszczone. Punkt 154: zmiana hasła (POST /auth/password)
 * unieważnia wszystkie sesje konta, to urządzenie dostaje świeżą.
 * Punkt 156: lista aktywnych sesji i unieważnianie pojedynczej albo
 * wszystkich pozostałych. Punkt 157: zmiana adresu e-mail z obecnym
 * hasłem (serwer nie wysyła maila potwierdzającego — UI mówi wprost).
 * Bez sesji/serwera uczciwy komunikat, nic nie udaje sukcesu.
 */
@Composable
internal fun AccountPanel135(
    language: AppLanguage,
    serverUrl: String,
    fallbackUrl: String,
    accountToken: String,
    profile: AccountProfile135?,
    onTokenChange: (String) -> Unit,
    onProfileChange: (AccountProfile135?) -> Unit,
    onPlanFromServer: (Plan, Long?) -> Unit
) {
    val strings = GameStringsCatalog.of(language)
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val tokenStore = remember { SecureTokenStore135(context) }
    val scope = rememberCoroutineScope()
    var show by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var exportData by remember { mutableStateOf<AccountExport153?>(null) }
    var showDelete by remember { mutableStateOf(false) }
    var deletePhrase by remember { mutableStateOf("") }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var sessions by remember { mutableStateOf<List<AccountSession156>?>(null) }
    var newEmail by remember { mutableStateOf("") }
    var confirmEmail by remember { mutableStateOf("") }
    var emailPassword by remember { mutableStateOf("") }
    val gold = Color(PrestigeDesign.GOLD)
    val ivory = Color(PrestigeDesign.IVORY)
    val rose = Color(PrestigeDesign.ROSE_PEARL)
    val serverConfigured = serverUrl.isNotBlank() || fallbackUrl.isNotBlank()
    val loggedIn = accountToken.isNotBlank() && profile != null

    fun errorText(code: String?, httpStatus: Int): String = when (code) {
        "INVALID_EMAIL" -> strings[PanelText.T602]
        "WEAK_PASSWORD" -> strings[PanelText.T603]
        "EMAIL_TAKEN" -> strings[PanelText.T604]
        "INVALID_CREDENTIALS" -> strings[PanelText.T605]
        "ACCOUNT_SUSPENDED" -> strings[PanelText.T606]
        "UNAUTHENTICATED" -> strings[PanelText.T607]
        "RATE_LIMITED" -> strings[PanelText.T608]
        "CURRENT_PASSWORD_WRONG" -> strings[PanelText.T722]
        "PASSWORD_UNCHANGED" -> strings[PanelText.T723]
        "SESSION_NOT_FOUND" -> strings[PanelText.T741]
        "CURRENT_SESSION" -> strings[PanelText.T742]
        "EMAIL_UNCHANGED" -> strings[PanelText.T749]
        else -> strings[PanelText.T610] + (code ?: httpStatus.toString())
    }

    fun applySession(token: String, newProfile: AccountProfile135, okText: String) {
        val stored = tokenStore.save(token)
        onTokenChange(token)
        onProfileChange(newProfile)
        onPlanFromServer(newProfile.plan, newProfile.planExpiresAtMillis)
        status = okText + if (stored) " " + strings[PanelText.T612]
        else " " + strings[PanelText.T613]
    }

    fun auth(register: Boolean) {
        if (!serverConfigured) { status = strings[PanelText.T596]; return }
        val errors = AccountClient135.validateCredentials(email, password)
        if (errors.isNotEmpty()) {
            status = when (errors.first()) {
                AccountError135.INVALID_EMAIL -> strings[PanelText.T602]
                AccountError135.WEAK_PASSWORD -> strings[PanelText.T603]
            }
            return
        }
        val sentEmail = email
        val sentPassword = password
        password = "" // hasło czyszczone od razu, przed wysyłką
        busy = true
        status = strings[PanelText.T597]
        scope.launch {
            val client = AccountHttpClient135(serverUrl.trim(), fallbackUrl.trim())
            val outcome = withContext(Dispatchers.IO) {
                if (register) client.register(sentEmail, sentPassword)
                else client.login(sentEmail, sentPassword)
            }
            busy = false
            when (outcome) {
                is AccountHttpClient135.AuthOutcome.Ok -> applySession(
                    outcome.token, outcome.profile,
                    if (register) strings[PanelText.T598] else strings[PanelText.T599]
                )
                is AccountHttpClient135.AuthOutcome.HttpError ->
                    status = errorText(outcome.code, outcome.status)
                AccountHttpClient135.AuthOutcome.Unreachable ->
                    status = strings[PanelText.T609]
            }
        }
    }

    /** Punkt 153: czyszczenie lokalnej sesji i planu (usunięcie/wygaśnięcie). */
    fun clearLocalSession() {
        val cleared = AccountPrivacy153.clearedLocalSession()
        tokenStore.clear()
        onTokenChange(cleared.token)
        onProfileChange(cleared.profile)
        onPlanFromServer(cleared.plan, cleared.planExpiresAtMillis)
        password = ""
        currentPassword = ""; newPassword = ""; confirmPassword = ""
        sessions = null; newEmail = ""; confirmEmail = ""; emailPassword = ""
        exportData = null; showDelete = false; deletePhrase = ""
    }

    fun refresh() {
        if (!serverConfigured || accountToken.isBlank()) return
        busy = true
        scope.launch {
            val client = AccountHttpClient135(serverUrl.trim(), fallbackUrl.trim())
            val outcome = withContext(Dispatchers.IO) { client.me(accountToken) }
            busy = false
            when (outcome) {
                is AccountHttpClient135.ProfileOutcome.Ok -> {
                    onProfileChange(outcome.profile)
                    onPlanFromServer(outcome.profile.plan, outcome.profile.planExpiresAtMillis)
                    status = strings[PanelText.T591] + outcome.profile.email
                }
                is AccountHttpClient135.ProfileOutcome.HttpError -> {
                    status = errorText(outcome.code, outcome.status)
                    if (outcome.status == 401) clearLocalSession()
                }
                AccountHttpClient135.ProfileOutcome.Unreachable ->
                    status = strings[PanelText.T609]
            }
        }
    }

    fun logout() {
        val token = accountToken
        busy = true
        scope.launch {
            val confirmed = if (serverConfigured && token.isNotBlank()) {
                val client = AccountHttpClient135(serverUrl.trim(), fallbackUrl.trim())
                withContext(Dispatchers.IO) { client.logout(token) }
            } else false
            busy = false
            // Lokalnie czyścimy zawsze (też plan — punkt 153); status
            // mówi uczciwie o serwerze.
            clearLocalSession()
            status = if (confirmed) strings[PanelText.T600] else strings[PanelText.T601]
        }
    }

    fun exportAccount() {
        if (!serverConfigured || accountToken.isBlank()) {
            status = strings[PanelText.T725]; return
        }
        busy = true
        scope.launch {
            val client = AccountHttpClient135(serverUrl.trim(), fallbackUrl.trim())
            val outcome = withContext(Dispatchers.IO) {
                client.exportAccount(accountToken)
            }
            busy = false
            when (outcome) {
                is AccountHttpClient135.ExportOutcome.Ok -> {
                    exportData = outcome.export
                    status = strings[PanelText.T702] + outcome.export.exportedAt
                }
                is AccountHttpClient135.ExportOutcome.HttpError -> {
                    exportData = null
                    status = strings[PanelText.T716] +
                        errorText(outcome.code, outcome.status)
                    if (outcome.status == 401) clearLocalSession()
                }
                AccountHttpClient135.ExportOutcome.Unreachable -> {
                    exportData = null
                    status = strings[PanelText.T609]
                }
            }
        }
    }

    fun deleteAccount() {
        if (!serverConfigured || accountToken.isBlank()) {
            status = strings[PanelText.T725]; return
        }
        if (!AccountPrivacy153.isDeleteConfirmed(
                deletePhrase, strings[PanelText.T712]
            )
        ) return
        busy = true
        scope.launch {
            val client = AccountHttpClient135(serverUrl.trim(), fallbackUrl.trim())
            val outcome = withContext(Dispatchers.IO) {
                client.deleteAccount(accountToken)
            }
            busy = false
            when (outcome) {
                AccountHttpClient135.DeleteOutcome.Ok -> {
                    clearLocalSession()
                    status = strings[PanelText.T715]
                }
                is AccountHttpClient135.DeleteOutcome.HttpError -> {
                    if (outcome.status == 401) {
                        // Sesja nieważna: usuwamy lokalnie, ale NIE
                        // twierdzimy, że konto zostało usunięte.
                        clearLocalSession()
                        status = strings[PanelText.T728]
                    } else {
                        status = strings[PanelText.T716] +
                            errorText(outcome.code, outcome.status)
                    }
                }
                AccountHttpClient135.DeleteOutcome.Unreachable ->
                    status = strings[PanelText.T609]
            }
        }
    }

    fun changePassword() {
        if (!serverConfigured || accountToken.isBlank()) {
            status = strings[PanelText.T725]; return
        }
        val errors = AccountPassword154.validate(
            currentPassword, newPassword, confirmPassword
        )
        if (errors.isNotEmpty()) {
            status = when (errors.first()) {
                PasswordChangeError154.CURRENT_BLANK -> strings[PanelText.T718]
                PasswordChangeError154.NEW_WEAK -> strings[PanelText.T603]
                PasswordChangeError154.SAME_AS_CURRENT -> strings[PanelText.T723]
                PasswordChangeError154.CONFIRM_MISMATCH -> strings[PanelText.T724]
            }
            return
        }
        val sentCurrent = currentPassword
        val sentNew = newPassword
        currentPassword = ""; newPassword = ""; confirmPassword = ""
        busy = true
        scope.launch {
            val client = AccountHttpClient135(serverUrl.trim(), fallbackUrl.trim())
            val outcome = withContext(Dispatchers.IO) {
                client.changePassword(accountToken, sentCurrent, sentNew)
            }
            busy = false
            when (outcome) {
                is AccountHttpClient135.PasswordOutcome.Ok -> {
                    sessions = null
                    applySession(
                        outcome.changed.token, outcome.changed.profile,
                        strings[PanelText.T721]
                    )
                }
                is AccountHttpClient135.PasswordOutcome.HttpError -> {
                    status = errorText(outcome.code, outcome.status)
                    if (outcome.status == 401) clearLocalSession()
                }
                AccountHttpClient135.PasswordOutcome.Unreachable ->
                    status = strings[PanelText.T609]
            }
        }
    }


    /** Punkt 156: lista aktywnych sesji konta z serwera. */
    fun loadSessions(quiet: Boolean = false) {
        if (!serverConfigured || accountToken.isBlank()) {
            if (!quiet) status = strings[PanelText.T725]
            return
        }
        busy = true
        scope.launch {
            val client = AccountHttpClient135(serverUrl.trim(), fallbackUrl.trim())
            val outcome = withContext(Dispatchers.IO) {
                client.listSessions(accountToken)
            }
            busy = false
            when (outcome) {
                is AccountHttpClient135.SessionsOutcome.Ok -> {
                    sessions = outcome.sessions
                    if (!quiet) {
                        status = strings[PanelText.T740] + outcome.sessions.size
                    }
                }
                is AccountHttpClient135.SessionsOutcome.HttpError -> {
                    sessions = null
                    status = strings[PanelText.T716] +
                        errorText(outcome.code, outcome.status)
                    if (outcome.status == 401) clearLocalSession()
                }
                AccountHttpClient135.SessionsOutcome.Unreachable ->
                    status = strings[PanelText.T609]
            }
        }
    }

    /** Punkt 156: unieważnienie jednej albo wszystkich pozostałych sesji. */
    fun revokeSessions(sessionId: String?) {
        if (!serverConfigured || accountToken.isBlank()) {
            status = strings[PanelText.T725]; return
        }
        busy = true
        scope.launch {
            val client = AccountHttpClient135(serverUrl.trim(), fallbackUrl.trim())
            val outcome = withContext(Dispatchers.IO) {
                if (sessionId == null) client.revokeOtherSessions(accountToken)
                else client.revokeSession(accountToken, sessionId)
            }
            busy = false
            when (outcome) {
                is AccountHttpClient135.RevokeOutcome.Ok -> {
                    status = if (sessionId == null) {
                        strings[PanelText.T739] + outcome.sessionsRevoked
                    } else strings[PanelText.T738]
                    loadSessions(quiet = true)
                }
                is AccountHttpClient135.RevokeOutcome.HttpError -> {
                    status = strings[PanelText.T716] +
                        errorText(outcome.code, outcome.status)
                    if (outcome.status == 401) clearLocalSession()
                    else loadSessions(quiet = true)
                }
                AccountHttpClient135.RevokeOutcome.Unreachable ->
                    status = strings[PanelText.T609]
            }
        }
    }

    /** Punkt 157: zmiana adresu e-mail z potwierdzeniem hasłem. */
    fun changeEmail() {
        if (!serverConfigured || accountToken.isBlank() || profile == null) {
            status = strings[PanelText.T725]; return
        }
        val errors = AccountEmail157.validate(
            profile.email, newEmail, confirmEmail, emailPassword
        )
        if (errors.isNotEmpty()) {
            status = when (errors.first()) {
                EmailChangeError157.INVALID_EMAIL -> strings[PanelText.T602]
                EmailChangeError157.EMAIL_UNCHANGED -> strings[PanelText.T749]
                EmailChangeError157.CONFIRM_MISMATCH -> strings[PanelText.T747]
                EmailChangeError157.CURRENT_BLANK -> strings[PanelText.T750]
            }
            return
        }
        val sentEmail = newEmail
        val sentPassword = emailPassword
        emailPassword = ""
        busy = true
        scope.launch {
            val client = AccountHttpClient135(serverUrl.trim(), fallbackUrl.trim())
            val outcome = withContext(Dispatchers.IO) {
                client.changeEmail(accountToken, sentEmail, sentPassword)
            }
            busy = false
            when (outcome) {
                is AccountHttpClient135.EmailOutcome.Ok -> {
                    sessions = null
                    newEmail = ""; confirmEmail = ""
                    email = outcome.changed.profile.email
                    applySession(
                        outcome.changed.token, outcome.changed.profile,
                        strings[PanelText.T748] + outcome.changed.profile.email
                    )
                }
                is AccountHttpClient135.EmailOutcome.HttpError -> {
                    status = errorText(outcome.code, outcome.status)
                    if (outcome.status == 401) clearLocalSession()
                }
                AccountHttpClient135.EmailOutcome.Unreachable ->
                    status = strings[PanelText.T609]
            }
        }
    }

    fun formatSessionDate(millis: Long): String =
        java.text.DateFormat.getDateTimeInstance(
            java.text.DateFormat.MEDIUM, java.text.DateFormat.SHORT,
            if (language == AppLanguage.PL) java.util.Locale("pl", "PL")
            else java.util.Locale.ENGLISH
        ).format(java.util.Date(millis))

    // Po starcie aplikacji: token z Keystore + profil z GET /auth/me.
    LaunchedEffect(serverConfigured, accountToken) {
        if (serverConfigured && accountToken.isNotBlank() && profile == null && !busy) {
            refresh()
        }
    }

    PanelCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) {
            PanelTitle(strings[PanelText.T583])
            TextButton(onClick = { show = !show }, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(if (show) strings[PanelText.T110] else strings[PanelText.T111])
            }
        }
        if (show) {
            Text(strings[PanelText.T584], color = rose,
                fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp)
            if (!serverConfigured) Text(
                strings[PanelText.T596], color = gold,
                fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp,
                fontWeight = FontWeight.Bold
            )
            if (loggedIn) {
                val current = profile!!
                Text(strings[PanelText.T591] + current.email, color = ivory,
                    fontWeight = FontWeight.Bold,
                    fontSize = PrestigeDesign.TYPE_BODY_SMALL_SP.sp)
                Text(
                    strings[PanelText.T592] + PlanStrings.planName(current.plan) +
                        " • " + strings[PanelText.T611] + current.status,
                    color = gold, fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp
                )
                Text(
                    if (current.ageVerified) strings[PanelText.T593]
                    else strings[PanelText.T594],
                    color = if (current.ageVerified) gold else rose,
                    fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp
                )
                Text(
                    strings[PanelText.T595] + AccountClient135.maskToken(accountToken),
                    color = rose, fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp,
                    modifier = Modifier.semantics {
                        contentDescription = strings[PanelText.T595] +
                            AccountClient135.maskToken(accountToken)
                    }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = { refresh() }, enabled = !busy && serverConfigured,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text(strings[PanelText.T590]) }
                    Button(
                        onClick = { logout() }, enabled = !busy,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text(strings[PanelText.T589]) }
                }
                // Punkt 153: eksport danych konta (RODO).
                Text(strings[PanelText.T700], color = gold,
                    fontWeight = FontWeight.Bold,
                    fontSize = PrestigeDesign.TYPE_BODY_SMALL_SP.sp)
                Text(strings[PanelText.T726], color = rose,
                    fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp)
                OutlinedButton(
                    onClick = { exportAccount() },
                    enabled = !busy && serverConfigured,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) { Text(strings[PanelText.T701]) }
                exportData?.let { data ->
                    Text(
                        strings[PanelText.T702] + data.exportedAt + " • " +
                            data.email,
                        color = ivory,
                        fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp
                    )
                    Text(
                        strings[PanelText.T703] + data.sessionsCount + " • " +
                            strings[PanelText.T704] + data.reportsFiledCount +
                            " / " + data.reportsAboutMeCount + " • " +
                            strings[PanelText.T705] + data.purchasesCount,
                        color = rose,
                        fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(data.rawJson))
                                status = strings[PanelText.T708]
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) { Text(strings[PanelText.T706]) }
                        OutlinedButton(
                            onClick = {
                                val send = android.content.Intent(
                                    android.content.Intent.ACTION_SEND
                                ).apply {
                                    type = "application/json"
                                    putExtra(
                                        android.content.Intent.EXTRA_TEXT,
                                        data.rawJson
                                    )
                                    putExtra(
                                        android.content.Intent.EXTRA_SUBJECT,
                                        strings[PanelText.T700]
                                    )
                                }
                                context.startActivity(
                                    android.content.Intent.createChooser(
                                        send, strings[PanelText.T707]
                                    )
                                )
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) { Text(strings[PanelText.T707]) }
                    }
                    Text(strings[PanelText.T727], color = gold,
                        fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp,
                        fontWeight = FontWeight.Bold)
                    SelectionContainer {
                        Text(
                            data.rawJson, color = ivory,
                            fontFamily = FontFamily.Monospace,
                            fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp,
                            modifier = Modifier.fillMaxWidth()
                                .heightIn(max = 220.dp)
                                .verticalScroll(rememberScrollState())
                        )
                    }
                }
                // Punkt 154: zmiana hasła (unieważnia wszystkie sesje).
                Text(strings[PanelText.T717], color = gold,
                    fontWeight = FontWeight.Bold,
                    fontSize = PrestigeDesign.TYPE_BODY_SMALL_SP.sp)
                Text(strings[PanelText.T729], color = rose,
                    fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        currentPassword, { currentPassword = it.take(128) },
                        label = { Text(strings[PanelText.T718]) },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        )
                    )
                    OutlinedTextField(
                        newPassword, { newPassword = it.take(128) },
                        label = { Text(strings[PanelText.T719]) },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        )
                    )
                    OutlinedTextField(
                        confirmPassword, { confirmPassword = it.take(128) },
                        label = { Text(strings[PanelText.T720]) },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        )
                    )
                    OutlinedButton(
                        onClick = { changePassword() },
                        enabled = !busy && serverConfigured,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) { Text(strings[PanelText.T717]) }
                }

                // Punkt 156: aktywne sesje konta i ich unieważnianie.
                Text(strings[PanelText.T730], color = gold,
                    fontWeight = FontWeight.Bold,
                    fontSize = PrestigeDesign.TYPE_BODY_SMALL_SP.sp)
                Text(strings[PanelText.T731], color = rose,
                    fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp)
                OutlinedButton(
                    onClick = { loadSessions() },
                    enabled = !busy && serverConfigured,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text(if (sessions == null) strings[PanelText.T732]
                    else strings[PanelText.T751])
                }
                sessions?.let { list ->
                    list.forEach { session ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                (if (session.current) "◆ " + strings[PanelText.T733]
                                else "◇") + " • " +
                                    strings[PanelText.T734] +
                                    formatSessionDate(session.createdAtMillis),
                                color = if (session.current) gold else ivory,
                                fontWeight = if (session.current) {
                                    FontWeight.Bold
                                } else FontWeight.Normal,
                                fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp
                            )
                            Text(
                                strings[PanelText.T735] +
                                    formatSessionDate(session.expiresAtMillis),
                                color = rose,
                                fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp
                            )
                            if (!session.current) {
                                OutlinedButton(
                                    onClick = { revokeSessions(session.id) },
                                    enabled = !busy && serverConfigured,
                                    modifier = Modifier.fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                ) { Text(strings[PanelText.T736]) }
                            }
                        }
                    }
                    if (list.any { !it.current }) {
                        OutlinedButton(
                            onClick = { revokeSessions(null) },
                            enabled = !busy && serverConfigured,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) { Text(strings[PanelText.T737]) }
                    }
                }
                // Punkt 157: zmiana adresu e-mail z obecnym hasłem.
                Text(strings[PanelText.T743], color = gold,
                    fontWeight = FontWeight.Bold,
                    fontSize = PrestigeDesign.TYPE_BODY_SMALL_SP.sp)
                Text(strings[PanelText.T744], color = rose,
                    fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        newEmail, { newEmail = it.take(254) },
                        label = { Text(strings[PanelText.T745]) },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email
                        )
                    )
                    OutlinedTextField(
                        confirmEmail, { confirmEmail = it.take(254) },
                        label = { Text(strings[PanelText.T746]) },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email
                        )
                    )
                    OutlinedTextField(
                        emailPassword, { emailPassword = it.take(128) },
                        label = { Text(strings[PanelText.T718]) },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        )
                    )
                    OutlinedButton(
                        onClick = { changeEmail() },
                        enabled = !busy && serverConfigured,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) { Text(strings[PanelText.T743]) }
                }
                // Punkt 153: usunięcie konta z frazą potwierdzającą.
                Text(strings[PanelText.T709], color = gold,
                    fontWeight = FontWeight.Bold,
                    fontSize = PrestigeDesign.TYPE_BODY_SMALL_SP.sp)
                if (!showDelete) {
                    OutlinedButton(
                        onClick = { showDelete = true },
                        enabled = !busy && serverConfigured,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) { Text(strings[PanelText.T709]) }
                } else {
                    Text(strings[PanelText.T710], color = rose,
                        fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp)
                    Text(
                        strings[PanelText.T711] + strings[PanelText.T712],
                        color = ivory,
                        fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        deletePhrase, { deletePhrase = it.take(16) },
                        label = { Text(strings[PanelText.T712]) },
                        modifier = Modifier.fillMaxWidth(), singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { showDelete = false; deletePhrase = "" },
                            enabled = !busy,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) { Text(strings[PanelText.T714]) }
                        Button(
                            onClick = { deleteAccount() },
                            enabled = !busy && serverConfigured &&
                                AccountPrivacy153.isDeleteConfirmed(
                                    deletePhrase, strings[PanelText.T712]
                                ),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) { Text(strings[PanelText.T713]) }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        email, { email = it.take(254) },
                        label = { Text(strings[PanelText.T585]) },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )
                    OutlinedTextField(
                        password, { password = it.take(128) },
                        label = { Text(strings[PanelText.T586]) },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = { auth(register = false) },
                            enabled = !busy && serverConfigured,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) { Text(strings[PanelText.T588]) }
                        OutlinedButton(
                            onClick = { auth(register = true) },
                            enabled = !busy && serverConfigured,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) { Text(strings[PanelText.T587]) }
                    }
                }
            }
            status?.let {
                Text(
                    it, color = gold,
                    fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
            }
        }
    }
}
