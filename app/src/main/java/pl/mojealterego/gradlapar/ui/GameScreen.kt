package pl.mojealterego.gradlapar.ui
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pl.mojealterego.gradlapar.domain.*
private val Plum=Color(0xFF120816);private val Panel=Color(0xFF2A1433);private val Rose=Color(0xFFE89BA8);private val Gold=Color(0xFFF5C2C7)
@Composable fun GameScreen(viewModel:GameViewModel){
 val state by viewModel.state.collectAsStateWithLifecycle()
 var firstName by remember{mutableStateOf(state.players[0].name)};var secondName by remember{mutableStateOf(state.players[1].name)}
 var cardTitle by remember{mutableStateOf("")};var cardText by remember{mutableStateOf("")};var cardCategory by remember{mutableStateOf(CardCategory.QUESTION)}
 var showCardEditor by remember{mutableStateOf(false)};var showCoupons by remember{mutableStateOf(false)}
 Surface(Modifier.fillMaxSize(),color=Plum){LazyColumn(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Plum,Color(0xFF24102E),Plum))),contentPadding=PaddingValues(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
 item{Column(horizontalAlignment=Alignment.CenterHorizontally,modifier=Modifier.fillMaxWidth()){Text("✨ WIECZORNY ZESTAW GIER DLA PAR ✨",color=Rose,fontSize=11.sp,fontWeight=FontWeight.Bold);Text("Podróż we Dwoje",color=Color.White,fontSize=31.sp,fontWeight=FontWeight.Bold);Text("Wasz wspólny wieczór zaczyna się tutaj",color=Gold,fontSize=13.sp)}}
 item{PanelCard{Text("Wybierz grę",color=Gold,fontWeight=FontWeight.Bold);GameType.values().forEach{g->ChoiceRow(g.icon+"  "+g.title,state.selectedGame==g){viewModel.chooseGame(g)}}}}
 item{PanelCard{Text("Gracze",color=Gold,fontWeight=FontWeight.Bold);OutlinedTextField(firstName,{firstName=it.take(16)},label={Text("Gracz 1")},modifier=Modifier.fillMaxWidth(),singleLine=true);OutlinedTextField(secondName,{secondName=it.take(16)},label={Text("Gracz 2")},modifier=Modifier.fillMaxWidth(),singleLine=true);Button(onClick={viewModel.saveNames(firstName,secondName)},modifier=Modifier.fillMaxWidth()){Text("Zapisz imiona")}}}
 item{PanelCard{Text("Klimat kart",color=Gold,fontWeight=FontWeight.Bold);Mood.values().toList().chunked(2).forEach{row->Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){row.forEach{m->FilterChip(selected=state.mood==m,onClick={viewModel.chooseMood(m)},label={Text(m.title,fontSize=11.sp)})}}}}}
 item{PanelCard{
  Text("Rozgrywka",color=Gold,fontWeight=FontWeight.Bold);Text(state.status,color=Color.White,fontSize=14.sp);Text("Aktywny gracz: "+state.players[state.currentPlayer].name,color=Rose,fontWeight=FontWeight.Bold)
  if(state.selectedGame==GameType.JOURNEY)Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){state.players.forEachIndexed{i,p->Column(Modifier.weight(1f)){Text(p.avatar+" "+p.name,color=Color.White);LinearProgressIndicator(progress={state.journeyPositions[i]/29f},modifier=Modifier.fillMaxWidth());Text((state.journeyPositions[i]+1).toString()+" / 30 pól",color=Gold,fontSize=12.sp)}}}
  if(state.selectedGame==GameType.JOURNEY)JourneyBoard(state)
  if(state.selectedGame==GameType.WHEEL){LinearProgressIndicator(progress={state.wheelHeat/100f},modifier=Modifier.fillMaxWidth());Text("Termometr Wieczoru: "+state.wheelHeat+"%",color=Gold)}
  if(state.selectedGame==GameType.LUDO_SPICY||state.selectedGame==GameType.LUDO_CLASSIC){Text("Pionki "+state.players[0].name+": "+state.ludoPawns[0].count{it.progress==43}+"/"+state.pawnCount,color=Rose);Text("Pionki "+state.players[1].name+": "+state.ludoPawns[1].count{it.progress==43}+"/"+state.pawnCount,color=Rose);if(state.pendingLudoRoll!=null){Text("Wyrzucono "+state.pendingLudoRoll+" — wybierz pionek:",color=Gold);Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){state.movablePawns.forEach{i->Button(onClick={viewModel.movePawn(i)}){Text("Pionek "+(i+1))}}}}}
  if(state.selectedGame==GameType.LUDO_SPICY||state.selectedGame==GameType.LUDO_CLASSIC)LudoBoard(state)
  if(state.selectedGame==GameType.PROTOCOL){Text("Faza "+state.protocolPhase+"/4 • Cykl "+state.protocolCycle,color=Rose);Text(if(state.radioSilence)"🤫 Cisza radiowa aktywna" else "🔊 Cisza radiowa wyłączona",color=Gold);Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){OutlinedButton(onClick=viewModel::toggleSilence){Text("Cisza ON/OFF")};OutlinedButton(onClick=viewModel::swapArchitect){Text("Zamień role")}}}
  Button(onClick={viewModel.start()},modifier=Modifier.fillMaxWidth()){Text("Nowa rozgrywka")}
  Button(onClick={viewModel.roll()},modifier=Modifier.fillMaxWidth(),enabled=!state.finished&&state.pendingLudoRoll==null&&state.activeCard==null){Text(when(state.selectedGame){GameType.JOURNEY,GameType.LUDO_SPICY,GameType.LUDO_CLASSIC->"🎲 Rzuć kostką";GameType.WHEEL->"🎡 Zakręć kołem";GameType.PROTOCOL->"Następny krok protokołu"})}
  if(state.activeCard!=null&&state.selectedGame!=GameType.PROTOCOL){OutlinedButton(onClick={if(state.selectedGame==GameType.JOURNEY)viewModel.finishTurn() else viewModel.dismissCard()},modifier=Modifier.fillMaxWidth()){Text(if(state.selectedGame==GameType.JOURNEY)"Zakończ turę • następny gracz" else "Zamknij kartę")}}
  if(state.finished)Text("🏆 Rozgrywka zakończona!",color=Gold,fontWeight=FontWeight.Bold)
 }}
 state.activeCard?.let{card->item{PanelCard{Text(card.category.icon+"  "+card.title,color=Gold,fontSize=20.sp,fontWeight=FontWeight.Bold);Text(card.text,color=Color.White,fontSize=16.sp);if(card.seconds>0)CardCountdown(card.id,card.seconds);if(state.selectedGame==GameType.PROTOCOL){Text("Obie osoby mogą w każdej chwili przerwać lub zmienić zadanie.",color=Rose,fontSize=12.sp);OutlinedButton(onClick=viewModel::roll,modifier=Modifier.fillMaxWidth()){Text("Wykonane • następny krok")}}}}}
 item{PanelCard{Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth()){Text("Własne karty ("+state.customCards.size+")",color=Gold,fontWeight=FontWeight.Bold);TextButton(onClick={showCardEditor=!showCardEditor}){Text(if(showCardEditor)"Zamknij" else "Dodaj")}}
  if(showCardEditor){OutlinedTextField(cardTitle,{cardTitle=it.take(45)},label={Text("Tytuł karty")},modifier=Modifier.fillMaxWidth());OutlinedTextField(cardText,{cardText=it.take(260)},label={Text("Treść karty")},modifier=Modifier.fillMaxWidth(),minLines=2);CardCategory.values().forEach{c->FilterChip(selected=cardCategory==c,onClick={cardCategory=c},label={Text(c.label)})};Button(onClick={viewModel.addCard(cardTitle,cardText,cardCategory);cardTitle="";cardText=""},modifier=Modifier.fillMaxWidth()){Text("Zapisz kartę")}}
  state.customCards.takeLast(4).forEach{Text("• "+it.title,color=Color.White,fontSize=12.sp)}
 }}
 item{PanelCard{Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth()){Text("Zdobyte kupony ("+state.coupons.size+")",color=Gold,fontWeight=FontWeight.Bold);TextButton(onClick={showCoupons=!showCoupons}){Text(if(showCoupons)"Ukryj" else "Pokaż")}}
  if(showCoupons){if(state.coupons.isEmpty())Text("Jeszcze nie zdobyliście kuponów.",color=Color.White);state.coupons.forEach{Text("🎟 "+it,color=Color.White)}}
 }}
 item{Text("Gra offline • Dane pozostają na urządzeniu",color=Rose,fontSize=11.sp,modifier=Modifier.fillMaxWidth())}
 }}
}
@Composable private fun PanelCard(content:@Composable ColumnScope.()->Unit){Card(modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(22.dp),colors=CardDefaults.cardColors(containerColor=Panel.copy(alpha=.94f))){Column(modifier=Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp),content=content)}}
@Composable private fun ChoiceRow(label:String,selected:Boolean,onClick:()->Unit){Surface(onClick=onClick,shape=RoundedCornerShape(14.dp),color=if(selected)Color(0xFF74334F)else Color(0xFF1B1021),modifier=Modifier.fillMaxWidth()){Text(label,color=Color.White,modifier=Modifier.padding(horizontal=14.dp,vertical=13.dp),fontWeight=if(selected)FontWeight.Bold else FontWeight.Normal)}}


@Composable private fun JourneyBoard(state:GameState){
 Column(verticalArrangement=Arrangement.spacedBy(3.dp)){
  for(row in 0 until 6){Row(horizontalArrangement=Arrangement.spacedBy(3.dp)){
   for(col in 0 until 5){val index=row*5+(if(row%2==0)col else 4-col);val tokens=state.players.mapIndexedNotNull{player,p->if(state.journeyPositions[player]==index)p.avatar else null}.joinToString("")
    Surface(modifier=Modifier.weight(1f).height(42.dp),shape=RoundedCornerShape(8.dp),color=if(state.journeyPositions.contains(index))Color(0xFF74334F)else Color(0xFF1B1021)){
     Box(contentAlignment=Alignment.Center){Column(horizontalAlignment=Alignment.CenterHorizontally){Text((index+1).toString(),fontSize=9.sp,color=Gold);if(tokens.isNotEmpty())Text(tokens,fontSize=12.sp)}}
    }
   }
  }}
 }
}
@Composable private fun LudoBoard(state:GameState){
 Column(verticalArrangement=Arrangement.spacedBy(2.dp)){
  for(row in 0 until 4){Row(horizontalArrangement=Arrangement.spacedBy(2.dp)){
   for(col in 0 until 10){val index=row*10+col
    val p1=state.ludoPawns[0].count{it.progress in 0..39&&it.progress==index}
    val p2=state.ludoPawns[1].count{it.progress in 0..39&&(it.progress+20)%40==index}
    val content=(if(p1>0)"❤️" else "")+(if(p2>0)"💜" else "")
    Surface(modifier=Modifier.weight(1f).height(32.dp),shape=RoundedCornerShape(6.dp),color=when{content.isNotEmpty()->Color(0xFF74334F);index%5==0->Color(0xFF49304F);else->Color(0xFF1B1021)}){
     Box(contentAlignment=Alignment.Center){Column(horizontalAlignment=Alignment.CenterHorizontally){Text((index+1).toString(),fontSize=8.sp,color=Gold);if(content.isNotEmpty())Text(content,fontSize=9.sp)}}}
    }
   }
  }}
  Text("Schemat toru 40 pól • baza i domek pionków są pokazane w liczniku postępu.",color=Rose,fontSize=10.sp)
 }
}
@Composable private fun CardCountdown(cardId:String,seconds:Int){
 var remaining by remember(cardId){mutableIntStateOf(seconds)}
 var running by remember(cardId){mutableStateOf(false)}
 LaunchedEffect(running,remaining){if(running&&remaining>0){kotlinx.coroutines.delay(1000);if(remaining<=1){remaining=0;running=false}else{remaining-=1}}}
 Column(verticalArrangement=Arrangement.spacedBy(6.dp)){
  Text("⏱ Pozostało: "+(remaining/60).toString().padStart(2,'0')+":"+(remaining%60).toString().padStart(2,'0'),color=Rose,fontWeight=FontWeight.Bold)
  Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
   Button(onClick={running=!running},enabled=remaining>0){Text(if(running)"Pauza" else "Start")}
   OutlinedButton(onClick={running=false;remaining=seconds}){Text("Reset")}
  }
 }
}
