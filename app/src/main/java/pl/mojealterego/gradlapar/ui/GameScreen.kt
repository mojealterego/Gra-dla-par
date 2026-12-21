package pl.mojealterego.gradlapar.ui
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.ceil
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import pl.mojealterego.gradlapar.domain.*
private val Plum=Color(0xFF120816);private val Panel=Color(0xFF2A1433);private val Rose=Color(0xFFE89BA8);private val Gold=Color(0xFFF5C2C7)
@Composable fun GameScreen(viewModel:GameViewModel){
 val state by viewModel.state.collectAsStateWithLifecycle()
 val history by viewModel.history.collectAsStateWithLifecycle()
 val haptic = LocalHapticFeedback.current
 val toneGenerator = remember { runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 55) }.getOrNull() }
 var previousStatus by remember { mutableStateOf(state.status) }
 DisposableEffect(toneGenerator) { onDispose { runCatching { toneGenerator?.release() } } }
 LaunchedEffect(state.status, state.soundEnabled, state.finished) {
  val changed = previousStatus != state.status
  if (changed && state.soundEnabled) {
   val tone = if (state.finished) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_BEEP
   val duration = if (state.finished) 240 else 75
   runCatching { toneGenerator?.startTone(tone, duration) }
  }
  previousStatus = state.status
 }
 var firstName by remember{mutableStateOf(state.players[0].name)};var secondName by remember{mutableStateOf(state.players[1].name)}
 var cardTitle by remember{mutableStateOf("")};var cardText by remember{mutableStateOf("")};var cardCategory by remember{mutableStateOf(CardCategory.QUESTION)}
 var showCardEditor by remember{mutableStateOf(false)};var showCoupons by remember{mutableStateOf(false)};var showHistory by remember{mutableStateOf(false)}
 Surface(Modifier.fillMaxSize(),color=Plum){LazyColumn(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Plum,Color(0xFF24102E),Plum))),contentPadding=PaddingValues(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
 item{Column(horizontalAlignment=Alignment.CenterHorizontally,modifier=Modifier.fillMaxWidth()){Text("✨ WIECZORNY ZESTAW GIER DLA PAR ✨",color=Rose,fontSize=11.sp,fontWeight=FontWeight.Bold);Text("Podróż we Dwoje",color=Color.White,fontSize=31.sp,fontWeight=FontWeight.Bold);Text("Wasz wspólny wieczór zaczyna się tutaj",color=Gold,fontSize=13.sp)}}
 item{PanelCard{Text("Wybierz grę",color=Gold,fontWeight=FontWeight.Bold);GameType.values().forEach{g->ChoiceRow(g.icon+"  "+g.title,state.selectedGame==g){viewModel.chooseGame(g)}}}}
 item{PanelCard{Text("Gracze",color=Gold,fontWeight=FontWeight.Bold);OutlinedTextField(firstName,{firstName=it.take(16)},label={Text("Gracz 1")},modifier=Modifier.fillMaxWidth(),singleLine=true);OutlinedTextField(secondName,{secondName=it.take(16)},label={Text("Gracz 2")},modifier=Modifier.fillMaxWidth(),singleLine=true);Button(onClick={viewModel.saveNames(firstName,secondName)},modifier=Modifier.fillMaxWidth()){Text("Zapisz imiona")}}}
 item{PanelCard{Text("Klimat kart",color=Gold,fontWeight=FontWeight.Bold);Mood.values().toList().chunked(2).forEach{row->Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){row.forEach{m->FilterChip(selected=state.mood==m,onClick={viewModel.chooseMood(m)},label={Text(m.title,fontSize=11.sp)})}}}}}
 item{PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth()){
   Text("Historia rozgrywek",color=Gold,fontWeight=FontWeight.Bold)
   OutlinedButton(onClick={showHistory=!showHistory}){Text(if(showHistory)"Ukryj" else "Pokaż")}
  }
  if(showHistory){
   if(history.isEmpty())Text("Nie ma jeszcze zakończonych sesji.",color=Rose,fontSize=12.sp)
   history.take(20).forEach{entry->
    Divider(color=Color(0xFF60445F))
    val winnerName=if(entry.winnerPlayer==0)entry.playerOneName else entry.playerTwoName
    Text(SimpleDateFormat("dd.MM.yyyy HH:mm",Locale.getDefault()).format(Date(entry.completedAtEpochMillis)),color=Rose,fontSize=10.sp)
    Text(entry.selectedGame.icon+" "+entry.selectedGame.title,color=Gold,fontWeight=FontWeight.Bold,fontSize=13.sp)
    Text("Zwycięzca: "+winnerName+" • "+entry.playerOneHearts+" : "+entry.playerTwoHearts+" ❤️",color=Color.White,fontSize=12.sp)
    entry.finalPrize?.let{Text("Nagroda: "+it,color=Rose,fontSize=11.sp)}
   }
   if(history.size>20)Text("Wyświetlono 20 z "+history.size+" zapisanych sesji.",color=Rose,fontSize=10.sp)
  }
 }}
 item{PanelCard{
  Text("Rozgrywka",color=Gold,fontWeight=FontWeight.Bold);Text(state.status,color=Color.White,fontSize=14.sp);Text("Aktywny gracz: "+state.players[state.currentPlayer].name,color=Rose,fontWeight=FontWeight.Bold);Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth()){Text("Dźwięk i wibracje",color=Gold,fontSize=12.sp);Switch(checked=state.soundEnabled,onCheckedChange=viewModel::setSoundEnabled)}
  if(state.selectedGame==GameType.JOURNEY)Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){state.players.forEachIndexed{i,p->Column(Modifier.weight(1f)){Text(p.avatar+" "+p.name,color=Color.White);LinearProgressIndicator(progress={state.journeyPositions[i]/29f},modifier=Modifier.fillMaxWidth());Text((state.journeyPositions[i]+1).toString()+" / 30 pól",color=Gold,fontSize=12.sp)}}}
  if(state.selectedGame==GameType.JOURNEY)DiceDisplay(state.lastDiceRoll,state.diceRollCount)
  if(state.selectedGame==GameType.JOURNEY)JourneyBoard(state)
  if(state.selectedGame==GameType.WHEEL){WheelDisplay(state.lastWheelSlice,state.wheelSpinCount);LinearProgressIndicator(progress={state.wheelHeat/100f},modifier=Modifier.fillMaxWidth());Text("Termometr Wieczoru: "+state.wheelHeat+"% • Runda "+state.wheelRounds,color=Gold);Text("Serca: "+state.players[0].name+" "+state.players[0].hearts+" ❤️  |  "+state.players[1].name+" "+state.players[1].hearts+" ❤️",color=Rose,fontSize=12.sp)}
  if(state.selectedGame==GameType.LUDO_SPICY||state.selectedGame==GameType.LUDO_CLASSIC){Text("Pionki "+state.players[0].name+": "+state.ludoPawns[0].count{it.progress>=40}+"/"+state.pawnCount+" • ❤️ "+state.players[0].hearts,color=Rose);Text("Pionki "+state.players[1].name+": "+state.ludoPawns[1].count{it.progress>=40}+"/"+state.pawnCount+" • ❤️ "+state.players[1].hearts,color=Rose);Text("Liczba pionków na gracza",color=Gold,fontSize=12.sp);Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){FilterChip(selected=state.pawnCount==2,onClick={viewModel.choosePawnCount(2)},label={Text("2 • Szybka gra")});FilterChip(selected=state.pawnCount==4,onClick={viewModel.choosePawnCount(4)},label={Text("4 • Pełna gra")})};if(state.baseAttempts>0)Text("Próby wyjścia z bazy: "+(3-state.baseAttempts)+"/3",color=Gold);if(state.pendingLudoRoll!=null){Text("Wyrzucono "+state.pendingLudoRoll+" — wybierz pionek:",color=Gold);Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){state.movablePawns.forEach{i->Button(onClick={viewModel.movePawn(i)}){Text("Pionek "+(i+1))}}}}}
  if(state.selectedGame==GameType.LUDO_SPICY||state.selectedGame==GameType.LUDO_CLASSIC)DiceDisplay(state.lastDiceRoll,state.diceRollCount)
  if(state.selectedGame==GameType.LUDO_SPICY||state.selectedGame==GameType.LUDO_CLASSIC)LudoBoard(state,viewModel::movePawn)
  if(state.selectedGame==GameType.PROTOCOL){
   Text("Faza "+state.protocolPhase+"/4 • Cykl "+state.protocolCycle,color=Rose)
   Text("Architekt: "+state.players[state.architectPlayer].name+" • Odbiorca: "+state.players[1-state.architectPlayer].name,color=Rose,fontSize=12.sp)
   Text(if(state.radioSilence)"🤫 Cisza radiowa aktywna" else "🔊 Cisza radiowa wyłączona",color=Gold)
   Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
    OutlinedButton(onClick=viewModel::toggleSilence){Text("Cisza ON/OFF")}
    OutlinedButton(onClick=viewModel::swapArchitect){Text("Zamień role")}
   }
   ProtocolRhythm(state.protocolPhase,state.radioSilence)
   if(state.protocolPhase==3&&(state.activeCard!=null||state.protocolBypassAvailable)){
    Button(onClick=viewModel::triggerProtocolBypass,modifier=Modifier.fillMaxWidth()){Text("⚡ Uruchom Bypass")}
   }
   if(state.protocolPhase==4){
    OutlinedButton(onClick=viewModel::reinitiateProtocolLoop,modifier=Modifier.fillMaxWidth()){Text("♾️ Re-inicjuj pętlę teraz")}
   }
   OutlinedButton(onClick=viewModel::finishProtocolSession,modifier=Modifier.fillMaxWidth()){
    Text("Zakończ sesję i podsumuj wynik")
   }
  }
  Button(onClick={viewModel.start()},modifier=Modifier.fillMaxWidth()){Text("Nowa rozgrywka")}
  Button(onClick={if(state.soundEnabled)haptic.performHapticFeedback(HapticFeedbackType.LongPress);viewModel.roll()},modifier=Modifier.fillMaxWidth(),enabled=!state.finished&&state.pendingLudoRoll==null&&state.activeCard==null&&!(state.selectedGame==GameType.PROTOCOL&&state.protocolBypassAvailable)){Text(when(state.selectedGame){GameType.JOURNEY,GameType.LUDO_SPICY,GameType.LUDO_CLASSIC->"🎲 Rzuć kostką";GameType.WHEEL->"🎡 Zakręć kołem";GameType.PROTOCOL->"Następny krok protokołu"})}
  if(state.finished){
   Text("🏆 Wygrywa "+(state.winnerPlayer?.let{state.players[it].name}?: "Wasza drużyna")+"!",color=Gold,fontWeight=FontWeight.Bold,fontSize=20.sp)
   Text("Wynik: "+state.players[0].name+" • "+state.players[0].hearts+" ❤️  |  "+state.players[1].name+" • "+state.players[1].hearts+" ❤️",color=Rose,fontSize=13.sp)
   Text("Nagroda główna — wybierzcie ją wspólnie. Każda osoba może odmówić lub zaproponować inną.",color=Color.White,fontSize=12.sp)
   GameEngine.finalPrizes.forEach{prize->OutlinedButton(onClick={viewModel.chooseFinalPrize(prize)},modifier=Modifier.fillMaxWidth()){Text((if(state.finalPrize==prize)"✓ " else "")+prize,color=if(state.finalPrize==prize)Gold else Color.White)}}
   state.finalPrize?.let{Text("Wybrana nagroda: "+it,color=Gold,fontWeight=FontWeight.Bold)}
  }
 state.activeCard?.let{card->item{PanelCard{Text(card.category.icon+"  "+card.title,color=Gold,fontSize=20.sp,fontWeight=FontWeight.Bold);state.activeCardTarget?.let{target->Text("Wykonuje: "+state.players[target].name,color=Rose,fontSize=12.sp,fontWeight=FontWeight.Bold)};Text(card.text,color=Color.White,fontSize=16.sp);if(card.seconds>0)CardCountdown(card.id,card.seconds,autoStart=state.selectedGame==GameType.PROTOCOL&&state.protocolPhase==4){if(state.soundEnabled){haptic.performHapticFeedback(HapticFeedbackType.LongPress);runCatching{toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK,180)}};if(state.selectedGame==GameType.PROTOCOL&&state.protocolPhase==4)viewModel.roll()};if(state.selectedGame==GameType.PROTOCOL){Text("Obie osoby mogą w każdej chwili przerwać, pominąć lub zmienić zadanie.",color=Rose,fontSize=12.sp);OutlinedButton(onClick={if(state.soundEnabled)haptic.performHapticFeedback(HapticFeedbackType.LongPress);viewModel.roll()},modifier=Modifier.fillMaxWidth()){Text("Wykonane • następny krok")};OutlinedButton(onClick=viewModel::skipProtocolStep,modifier=Modifier.fillMaxWidth()){Text("Pomiń krok • bez punktu")}}else{Button(onClick={if(state.soundEnabled)haptic.performHapticFeedback(HapticFeedbackType.LongPress);viewModel.completeCard()},modifier=Modifier.fillMaxWidth()){Text(if(card.category==CardCategory.COUPON)"Odbierz kupon (+"+state.activeCardBonusHearts+" ❤️)" else if(card.category==CardCategory.TOGETHER)"Wykonaliśmy razem (+"+state.activeCardBonusHearts+" ❤️ dla każdego)" else "Wykonane (+"+state.activeCardBonusHearts+" ❤️)")};if(card.category!=CardCategory.COUPON){OutlinedButton(onClick={if(state.soundEnabled)haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove);viewModel.skipCard()},modifier=Modifier.fillMaxWidth()){Text("Pomiń • bez nagrody")}}}}}}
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


private val WheelPalette=listOf(
 Color(0xFF74334F),Color(0xFF493A78),Color(0xFF8A4F5C),Color(0xFF92713D),
 Color(0xFF3D715D),Color(0xFF68406F),Color(0xFF9A5A72),Color(0xFF6B578F)
)
private val WheelLabels=listOf(
 "Pytanie","Czułość","Wyzwanie","Kupon","Razem","Gorąca niespodzianka","Czułość ×2","Wyzwanie ×2"
)
@Composable private fun WheelDisplay(selectedSlice:Int,spinCount:Int){
 val rotation=remember{Animatable(0f)}
 var previousSpinCount by remember{mutableIntStateOf(spinCount)}
 LaunchedEffect(spinCount,selectedSlice){
  if(spinCount!=previousSpinCount&&selectedSlice in 0..7){
   previousSpinCount=spinCount
   val normalized=((rotation.value%360f)+360f)%360f
   val finalAngle=(360f-(selectedSlice*45f+22.5f))%360f
   val alignmentDelta=(finalAngle-normalized+360f)%360f
   val target=rotation.value+1440f+alignmentDelta
   rotation.animateTo(target,animationSpec=tween(durationMillis=3600,easing=androidx.compose.animation.core.FastOutSlowInEasing))
  }else if(previousSpinCount==0&&spinCount==0){
   previousSpinCount=0
  }
 }
 Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(4.dp),modifier=Modifier.fillMaxWidth()){
  Box(Modifier.size(236.dp),contentAlignment=Alignment.Center){
   Canvas(Modifier.size(220.dp).graphicsLayer(rotationZ=rotation.value)){
    val inset=2.dp.toPx()
    val diameter=size.minDimension-2*inset
    val arcSize=androidx.compose.ui.geometry.Size(diameter,diameter)
    val topLeft=androidx.compose.ui.geometry.Offset(inset,inset)
    WheelPalette.forEachIndexed{index,color->
     drawArc(
      color=color,
      startAngle=-90f+index*45f+1f,
      sweepAngle=43f,
      useCenter=true,
      topLeft=topLeft,
      size=arcSize
     )
    }
    drawCircle(color=Color(0xFFFFF3F4),radius=18.dp.toPx())
    drawCircle(color=Color(0xFF3B203B),radius=5.dp.toPx())
   }
   Text("▼",modifier=Modifier.align(Alignment.TopCenter).offset(y=(-4).dp),color=Gold,fontSize=24.sp,fontWeight=FontWeight.Bold)
  }
  Text(if(selectedSlice in 0..7)"Wylosowano: "+WheelLabels[selectedSlice] else "Koło gotowe do losowania",color=Gold,fontWeight=FontWeight.Bold)
  Text("8 pól • ×1 / ×2 • nagroda po wykonaniu zadania",color=Rose,fontSize=11.sp)
 }
}

@Composable private fun DiceDisplay(value:Int,rollCount:Int){
 val rotation=remember{Animatable(0f)}
 var face by remember{mutableIntStateOf(value)}
 var previousRollCount by remember{mutableIntStateOf(rollCount)}
 LaunchedEffect(rollCount){
  if(rollCount!=previousRollCount){
   previousRollCount=rollCount
   rotation.snapTo(0f)
   repeat(10){step->
    face=((rollCount+step)%6)+1
    rotation.animateTo((step+1)*72f,animationSpec=tween(durationMillis=36))
   }
   face=value
  }else face=value
 }
 Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){
  Surface(shape=RoundedCornerShape(12.dp),color=Color(0xFFFFF3F4),shadowElevation=4.dp){
   Box(Modifier.size(46.dp).graphicsLayer(rotationZ=rotation.value),contentAlignment=Alignment.Center){
    Text(face.toString(),color=Plum,fontSize=24.sp,fontWeight=FontWeight.Bold)
   }
  }
  Column{
   Text("Wynik kostki: "+value,color=Gold,fontWeight=FontWeight.Bold)
   Text(if(rollCount==0)"Kostka gotowa" else "Rzut #"+rollCount,color=Rose,fontSize=11.sp)
  }
 }
}

@Composable private fun JourneyBoard(state:GameState){
 BoxWithConstraints(Modifier.fillMaxWidth()){
  val horizontalGap=3.dp
  val verticalGap=3.dp
  val cellWidth=(maxWidth-horizontalGap*4)/5
  fun playerX(position:Int):androidx.compose.ui.unit.Dp {
   val row=position/5
   val logicalColumn=position%5
   val column=if(row%2==0)logicalColumn else 4-logicalColumn
   return (cellWidth+horizontalGap)*column+cellWidth/2
  }
  fun playerY(position:Int):androidx.compose.ui.unit.Dp {
   val row=position/5
   return (42.dp+verticalGap)*row+21.dp
  }
  val sameTile=state.journeyPositions[0]==state.journeyPositions[1]
  val player0X by animateDpAsState(playerX(state.journeyPositions[0])-13.dp+(if(sameTile)-8.dp else 0.dp),animationSpec=tween(320),label="journey-player-0-x")
  val player0Y by animateDpAsState(playerY(state.journeyPositions[0])-13.dp-(if(sameTile)3.dp else 0.dp),animationSpec=tween(320),label="journey-player-0-y")
  val player1X by animateDpAsState(playerX(state.journeyPositions[1])-13.dp+(if(sameTile)8.dp else 0.dp),animationSpec=tween(320),label="journey-player-1-x")
  val player1Y by animateDpAsState(playerY(state.journeyPositions[1])-13.dp+(if(sameTile)3.dp else 0.dp),animationSpec=tween(320),label="journey-player-1-y")
  Column(verticalArrangement=Arrangement.spacedBy(verticalGap)){
   for(row in 0 until 6){
    Row(horizontalArrangement=Arrangement.spacedBy(horizontalGap)){
     for(col in 0 until 5){
      val index=row*5+(if(row%2==0)col else 4-col)
      val occupied=state.journeyPositions.contains(index)
      val tileColor=when{
       index==0->Color(0xFF385C4A)
       index==29->Color(0xFF765A2D)
       occupied->Color(0xFF74334F)
       else->Color(0xFF1B1021)
      }
      Surface(modifier=Modifier.weight(1f).height(42.dp),shape=RoundedCornerShape(8.dp),color=tileColor){
       Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
        Text((index+1).toString(),fontSize=9.sp,color=Gold,fontWeight=FontWeight.Bold)
        if(index==0)Text("START",fontSize=7.sp,color=Color.White)
        else if(index==29)Text("META",fontSize=7.sp,color=Color.White)
       }
      }
     }
    }
   }
  }
  state.players.forEachIndexed{player,details->
   val x=if(player==0)player0X else player1X
   val y=if(player==0)player0Y else player1Y
   val active=state.currentPlayer==player
   Surface(
    modifier=Modifier.offset(x=x,y=y).size(26.dp).zIndex(if(active)4f else 3f)
     .border(if(active)2.dp else 1.dp,if(active)Gold else Color(0xFF2A1433),CircleShape),
    shape=CircleShape,
    color=if(player==0)Color(0xFFE7839D)else Color(0xFF9A8BE8),
    shadowElevation=if(active)8.dp else 2.dp
   ){
    Box(contentAlignment=Alignment.Center){Text(details.avatar,fontSize=13.sp)}
   }
  }
 }
}
@Composable private fun LudoBoard(state:GameState,onMovePawn:(Int)->Unit){
 val special=mapOf(
  3 to CardCategory.AFFECTION,6 to CardCategory.QUESTION,9 to CardCategory.CHALLENGE,
  12 to CardCategory.TOGETHER,15 to CardCategory.AFFECTION,18 to CardCategory.COUPON,
  23 to CardCategory.AFFECTION,26 to CardCategory.QUESTION,29 to CardCategory.CHALLENGE,
  32 to CardCategory.TOGETHER,35 to CardCategory.AFFECTION,38 to CardCategory.COUPON
 )
 BoxWithConstraints(Modifier.fillMaxWidth()){
  val horizontalGap=2.dp
  val verticalGap=4.dp
  val cellSize=(maxWidth-horizontalGap*10)/11
  Column(verticalArrangement=Arrangement.spacedBy(verticalGap)){
   for(row in 0..10){
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(horizontalGap)){
     for(col in 0..10){
      val coordinate=row to col
      val trackIndex=LudoBoardLayout.track.indexOf(coordinate)
      val homeOwner=LudoBoardLayout.homes.indexOfFirst{it.contains(coordinate)}
      val baseOwner=LudoBoardLayout.bases.indexOfFirst{it.contains(coordinate)}
      val category=if(state.selectedGame==GameType.LUDO_SPICY)special[trackIndex] else null
      val color=when{
       row==5&&col==5->Color(0xFF594044)
       trackIndex==0->Color(0xFF74334F)
       trackIndex==20->Color(0xFF493A78)
       category!=null->Color(0xFF66415A)
       trackIndex>=0->Color(0xFF35223D)
       homeOwner==0->Color(0xFF583144)
       homeOwner==1->Color(0xFF39305F)
       baseOwner==0->Color(0xFF462837)
       baseOwner==1->Color(0xFF30294D)
       else->Color.Transparent
      }
      Surface(
       modifier=Modifier.weight(1f).aspectRatio(1f),
       shape=RoundedCornerShape(4.dp),
       color=color
      ){
       Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
        when{
         row==5&&col==5->Text("🏆",fontSize=12.sp)
         trackIndex==0||trackIndex==20->Text("START",fontSize=6.sp,color=Gold,fontWeight=FontWeight.Bold)
         category!=null->Text(category.icon,fontSize=10.sp)
         homeOwner>=0->Text("◆",fontSize=7.sp,color=Gold)
         baseOwner>=0->Text("•",fontSize=8.sp,color=Gold)
         trackIndex>=0->Text((trackIndex+1).toString(),fontSize=6.sp,color=Gold)
        }
       }
      }
     }
    }
   }
  }
  state.ludoPawns.forEachIndexed{player,pawns->
   pawns.take(state.pawnCount).forEachIndexed{pawnIndex,pawn->
    val position=LudoBoardLayout.position(player,pawnIndex,pawn.progress)
    val x=(cellSize+horizontalGap)*position.second+(cellSize-20.dp)/2
    val y=(cellSize+verticalGap)*position.first+(cellSize-20.dp)/2
    val movable=player==state.currentPlayer&&state.pendingLudoRoll!=null&&state.movablePawns.contains(pawnIndex)
    AnimatedLudoPawn(player,pawnIndex,state.players[player].avatar,x,y,movable,state.soundEnabled,onMovePawn)
   }
  }
 }
 Text("Plansza 11×11 • 40 pól toru • 4 pola domku dla każdego gracza.",color=Rose,fontSize=10.sp)
}

@Composable private fun AnimatedLudoPawn(
 player:Int,
 pawnIndex:Int,
 avatar:String,
 targetX:androidx.compose.ui.unit.Dp,
 targetY:androidx.compose.ui.unit.Dp,
 movable:Boolean,
 feedbackEnabled:Boolean,
 onMovePawn:(Int)->Unit
){
 val x by animateDpAsState(targetX,animationSpec=tween(300),label="ludo-player-$player-pawn-$pawnIndex-x")
 val y by animateDpAsState(targetY,animationSpec=tween(300),label="ludo-player-$player-pawn-$pawnIndex-y")
 val haptic=androidx.compose.ui.platform.LocalHapticFeedback.current
 val modifier=Modifier.offset(x=x,y=y).size(20.dp).zIndex(if(movable)5f else 3f)
 if(movable){
  Surface(
   onClick={if(feedbackEnabled)haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress);onMovePawn(pawnIndex)},
   modifier=modifier.border(1.dp,Gold,CircleShape),
   shape=CircleShape,
   color=if(player==0)Color(0xFFE7839D)else Color(0xFF9A8BE8),
   shadowElevation=8.dp
  ){
   Box(contentAlignment=Alignment.Center){Text(avatar,fontSize=11.sp)}
  }
 }else{
  Surface(
   modifier=modifier.border(1.dp,Color(0xFF2A1433),CircleShape),
   shape=CircleShape,
   color=if(player==0)Color(0xFFE7839D)else Color(0xFF9A8BE8),
   shadowElevation=2.dp
  ){
   Box(contentAlignment=Alignment.Center){Text(avatar,fontSize=11.sp)}
  }
 }
}
@Composable private fun ProtocolRhythm(phase:Int,radioSilence:Boolean){
 val ctMode=phase==2
 val transition=rememberInfiniteTransition(label="protocol-rhythm")
 val progress by transition.animateFloat(
  initialValue=0f,
  targetValue=1f,
  animationSpec=if(ctMode) infiniteRepeatable(animation=tween(5000,easing=LinearEasing),repeatMode=RepeatMode.Reverse)
   else infiniteRepeatable(animation=tween(12000,easing=LinearEasing),repeatMode=RepeatMode.Restart),
  label="protocol-rhythm-progress"
 )
 PanelCard{
  Text(if(ctMode)"Prowadnica ruchu • równomierne tempo" else "Wizualny metronom • rytm 6s / 6s",color=Gold,fontWeight=FontWeight.Bold)
  if(ctMode){
   LinearProgressIndicator(progress={progress},modifier=Modifier.fillMaxWidth())
   Text(if(progress<0.5f)"Ruch w kierunku dłoni" else "Powrót do punktu startowego",color=Rose,fontSize=12.sp)
  }else{
   val inhale=progress<0.5f
   val breathProgress=if(inhale)progress*2f else (1f-progress)*2f
   val remaining=if(inhale)ceil((0.5f-progress)*12f).toInt().coerceIn(1,6) else ceil((1f-progress)*12f).toInt().coerceIn(1,6)
   Box(Modifier.fillMaxWidth().height(62.dp),contentAlignment=Alignment.Center){
    Surface(
     modifier=Modifier.size(46.dp).graphicsLayer(scaleX=0.85f+0.3f*breathProgress,scaleY=0.85f+0.3f*breathProgress),
     shape=CircleShape,
     color=Color(0xFF74334F),
     shadowElevation=5.dp
    ){Box(contentAlignment=Alignment.Center){Text(remaining.toString(),color=Color.White,fontWeight=FontWeight.Bold)}}
   }
   Text(if(inhale)"WDECH • $remaining s" else "WYDECH • $remaining s",color=Rose,fontWeight=FontWeight.Bold)
  }
  Text(if(radioSilence)"Wskaźnik wizualny • cisza radiowa" else "Wskaźnik wizualny • bez dźwięku",color=Rose,fontSize=10.sp)
 }
}

@Composable private fun CardCountdown(cardId:String,seconds:Int,autoStart:Boolean=false,onFinished:()->Unit){
 val latestOnFinished by rememberUpdatedState(onFinished)
 var remaining by remember(cardId){mutableIntStateOf(seconds)}
 var running by remember(cardId,autoStart){mutableStateOf(autoStart)}
 LaunchedEffect(running,remaining){if(running&&remaining>0){kotlinx.coroutines.delay(1000);if(remaining<=1){remaining=0;running=false;latestOnFinished()}else{remaining-=1}}}
 Column(verticalArrangement=Arrangement.spacedBy(6.dp)){
  Text("⏱ Pozostało: "+(remaining/60).toString().padStart(2,'0')+":"+(remaining%60).toString().padStart(2,'0'),color=Rose,fontWeight=FontWeight.Bold)
  Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
   Button(onClick={running=!running},enabled=remaining>0){Text(if(running)"Pauza" else "Start")}
   OutlinedButton(onClick={running=autoStart;remaining=seconds}){Text("Reset")}
  }
 }
}
