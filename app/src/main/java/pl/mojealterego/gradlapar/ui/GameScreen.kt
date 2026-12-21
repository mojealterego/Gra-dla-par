package pl.mojealterego.gradlapar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.mojealterego.gradlapar.domain.CardCategory
import pl.mojealterego.gradlapar.domain.GameType
import pl.mojealterego.gradlapar.domain.Mood

private val Plum = Color(0xFF120816)
private val Panel = Color(0xFF2A1433)
private val Rose = Color(0xFFE89BA8)
private val Gold = Color(0xFFF5C2C7)

@Composable
fun GameScreen(viewModel: GameViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var firstName by remember { mutableStateOf(state.players[0].name) }
    var secondName by remember { mutableStateOf(state.players[1].name) }
    var cardTitle by remember { mutableStateOf("") }
    var cardText by remember { mutableStateOf("") }
    var cardCategory by remember { mutableStateOf(CardCategory.QUESTION) }
    var showCardEditor by remember { mutableStateOf(false) }
    var showCoupons by remember { mutableStateOf(false) }

    Surface(modifier = Modifier.fillMaxSize(), color = Plum) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Plum, Color(0xFF24102E), Plum))),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("✨ WIECZORNY ZESTAW GIER DLA PAR ✨", color = Rose, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Podróż we Dwoje", color = Color.White, fontSize = 31.sp, fontWeight = FontWeight.Bold)
                    Text("Wasz wspólny wieczór zaczyna się tutaj", color = Gold, fontSize = 13.sp)
                }
            }
            item {
                PanelCard {
                    Text("Wybierz grę", color = Gold, fontWeight = FontWeight.Bold)
                    GameType.values().forEach { game ->
                        ChoiceRow(game.icon + "  " + game.title, state.selectedGame == game) { viewModel.chooseGame(game) }
                    }
                }
            }
            item {
                PanelCard {
                    Text("Gracze", color = Gold, fontWeight = FontWeight.Bold)
                    OutlinedTextField(firstName, { firstName = it.take(16) }, label = { Text("Gracz 1") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(secondName, { secondName = it.take(16) }, label = { Text("Gracz 2") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Button(onClick = { viewModel.saveNames(firstName, secondName) }, modifier = Modifier.fillMaxWidth()) { Text("Zapisz imiona") }
                }
            }
            item {
                PanelCard {
                    Text("Klimat kart", color = Gold, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        Mood.values().forEach { mood ->
                            FilterChip(selected = state.mood == mood, onClick = { viewModel.chooseMood(mood) }, label = { Text(mood.title, fontSize = 10.sp) })
                        }
                    }
                }
            }
            item {
                PanelCard {
                    Text("Rozgrywka", color = Gold, fontWeight = FontWeight.Bold)
                    Text(state.status, color = Color.White, fontSize = 14.sp)
                    if (state.selectedGame == GameType.JOURNEY) {
                        Text("Plansza: " + state.players[0].name + " — " + (state.journeyPositions[0] + 1) + "/30  •  " + state.players[1].name + " — " + (state.journeyPositions[1] + 1) + "/30", color = Rose)
                    }
                    if (state.selectedGame == GameType.WHEEL) {
                        LinearProgressIndicator(progress = { state.wheelHeat / 100f }, modifier = Modifier.fillMaxWidth())
                        Text("Termometr Wieczoru: " + state.wheelHeat + "%", color = Gold)
                    }
                    if (state.selectedGame == GameType.LUDO_SPICY || state.selectedGame == GameType.LUDO_CLASSIC) {
                        Text("Pionki " + state.players[0].name + ": " + state.ludoPawns[0].count { it.progress >= 40 } + "/" + state.pawnCount, color = Rose)
                        Text("Pionki " + state.players[1].name + ": " + state.ludoPawns[1].count { it.progress >= 40 } + "/" + state.pawnCount, color = Rose)
                        if (state.pendingLudoRoll != null) {
                            Text("Wyrzucono " + state.pendingLudoRoll + " — wybierz pionek:", color = Gold)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                state.movablePawns.forEach { index -> Button(onClick = { viewModel.movePawn(index) }) { Text("Pionek " + (index + 1)) } }
                            }
                        }
                    }
                    if (state.selectedGame == GameType.PROTOCOL) {
                        Text("Faza " + state.protocolPhase + "/4  •  Cykl " + state.protocolCycle, color = Rose)
                        Text(if (state.radioSilence) "🤫 Cisza radiowa aktywna" else "🔊 Cisza radiowa wyłączona", color = Gold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = viewModel::toggleSilence) { Text("Cisza ON/OFF") }
                            OutlinedButton(onClick = viewModel::swapArchitect) { Text("Zamień role") }
                        }
                    }
                    Button(onClick = { viewModel.start() }, modifier = Modifier.fillMaxWidth()) { Text("Nowa rozgrywka") }
                    Button(onClick = { viewModel.roll() }, modifier = Modifier.fillMaxWidth(), enabled = !state.finished && state.pendingLudoRoll == null) {
                        Text(when (state.selectedGame) {
                            GameType.JOURNEY, GameType.LUDO_SPICY, GameType.LUDO_CLASSIC -> "🎲 Rzuć kostką"
                            GameType.WHEEL -> "🎡 Zakręć kołem"
                            GameType.PROTOCOL -> "Następny krok protokołu"
                        })
                    }
                    if (state.finished) Text("🏆 Rozgrywka zakończona!", color = Gold, fontWeight = FontWeight.Bold)
                }
            }
            state.activeCard?.let { card ->
                item {
                    PanelCard {
                        Text(card.category.icon + "  " + card.title, color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(card.text, color = Color.White, fontSize = 16.sp)
                        if (card.seconds > 0) Text("⏱ " + card.seconds + " sekund", color = Rose)
                    }
                }
            }
            item {
                PanelCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Własne karty (" + state.customCards.size + ")", color = Gold, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { showCardEditor = !showCardEditor }) { Text(if (showCardEditor) "Zamknij" else "Dodaj") }
                    }
                    if (showCardEditor) {
                        OutlinedTextField(cardTitle, { cardTitle = it.take(45) }, label = { Text("Tytuł karty") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(cardText, { cardText = it.take(260) }, label = { Text("Treść karty") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                        CardCategory.values().forEach { category ->
                            FilterChip(selected = cardCategory == category, onClick = { cardCategory = category }, label = { Text(category.label) })
                        }
                        Button(onClick = {
                            viewModel.addCard(cardTitle, cardText, cardCategory)
                            cardTitle = ""; cardText = ""
                        }, modifier = Modifier.fillMaxWidth()) { Text("Zapisz kartę") }
                    }
                    state.customCards.takeLast(4).forEach { Text("• " + it.title, color = Color.White, fontSize = 12.sp) }
                }
            }
            item {
                PanelCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Zdobyte kupony (" + state.coupons.size + ")", color = Gold, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { showCoupons = !showCoupons }) { Text(if (showCoupons) "Ukryj" else "Pokaż") }
                    }
                    if (showCoupons) {
                        if (state.coupons.isEmpty()) Text("Jeszcze nie zdobyliście kuponów.", color = Color.White)
                        state.coupons.forEach { Text("🎟 " + it, color = Color.White) }
                    }
                }
            }
            item { Text("Gra offline • Dane pozostają na urządzeniu", color = Rose, fontSize = 11.sp, modifier = Modifier.fillMaxWidth()) }
        }
    }
}

@Composable
private fun PanelCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Panel.copy(alpha = 0.94f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
private fun ChoiceRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) Color(0xFF74334F) else Color(0xFF1B1021),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(label, color = Color.White, modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp), fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    }
}
