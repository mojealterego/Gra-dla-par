package pl.mojealterego.gradlapar.domain
import kotlin.random.Random
import java.util.UUID
object GameEngine {
 val finalPrizes=listOf(
  "💆‍♀️ Długi, zmysłowy masaż z olejkiem jeszcze dziś wieczorem",
  "🥂 Zorganizowanie wymarzonej randki-niespodzianki od A do Z",
  "🔥 Spełnienie jednej wybranej fantazji lub gorącego życzenia zwycięzcy",
  "🥐 Leniwy poranek ze śniadaniem do łóżka i kawą bez kiwnięcia palcem"
 )
 // Kategorie pól Journey 2..29 (indeks 0 = pole 2); pole 1 to START, pole 30 to META.
 val journeyTileCategories=listOf(CardCategory.QUESTION,CardCategory.AFFECTION,CardCategory.CHALLENGE,CardCategory.TOGETHER,CardCategory.SURPRISE,CardCategory.QUESTION,CardCategory.COUPON,CardCategory.AFFECTION,CardCategory.CHALLENGE,CardCategory.TOGETHER,CardCategory.QUESTION,CardCategory.AFFECTION,CardCategory.SURPRISE,CardCategory.CHALLENGE,CardCategory.COUPON,CardCategory.QUESTION,CardCategory.TOGETHER,CardCategory.AFFECTION,CardCategory.CHALLENGE,CardCategory.QUESTION,CardCategory.SURPRISE,CardCategory.AFFECTION,CardCategory.TOGETHER,CardCategory.CHALLENGE,CardCategory.QUESTION,CardCategory.COUPON,CardCategory.AFFECTION,CardCategory.SURPRISE)
 private data class WheelSlice(val category: CardCategory?, val bonusHearts: Int, val spicyMix: Boolean = false)
 private val wheelSlices=listOf(
  WheelSlice(CardCategory.QUESTION,1),WheelSlice(CardCategory.AFFECTION,1),WheelSlice(CardCategory.CHALLENGE,1),
  WheelSlice(CardCategory.COUPON,1),WheelSlice(CardCategory.TOGETHER,1),WheelSlice(null,2,true),
  WheelSlice(CardCategory.AFFECTION,2),WheelSlice(CardCategory.CHALLENGE,2)
 )
 private val specialLudo=mapOf(3 to CardCategory.AFFECTION,6 to CardCategory.QUESTION,9 to CardCategory.CHALLENGE,12 to CardCategory.TOGETHER,15 to CardCategory.AFFECTION,18 to CardCategory.COUPON,23 to CardCategory.AFFECTION,26 to CardCategory.QUESTION,29 to CardCategory.CHALLENGE,32 to CardCategory.TOGETHER,35 to CardCategory.AFFECTION,38 to CardCategory.COUPON)
 private val protocolDeck=listOf(
  listOf(ProtocolStep("Heart Hug & synchronizacja","Usiądźcie naprzeciwko siebie, złapcie się za dłonie i przez trzy minuty spokojnie oddychajcie we własnym, wygodnym rytmie.",180,1),ProtocolStep("Wymiana czułych słów","Każda osoba mówi, co sprawia, że czuje się bezpiecznie i doceniana. Możecie pominąć dowolne pytanie.",60,1),ProtocolStep("Kontakt wzrokowy","Przez chwilę patrzcie sobie w oczy. Jeśli to niekomfortowe, wybierzcie inny rodzaj bliskości.",180,1)),
  listOf(ProtocolStep("Mapa przyjemności","Zapytajcie partnera, jaki rodzaj delikatnego dotyku jest dziś mile widziany. Ustalcie granice przed rozpoczęciem.",240,2),ProtocolStep("Kontrast i uważność","Wypróbujcie dwa uzgodnione sposoby masażu dłoni lub ramion. Zatrzymajcie się, jeśli któreś z was tego chce.",90,2),ProtocolStep("Informacja zwrotna","Każda osoba opisuje, co było przyjemne, a co wolałaby zmienić. Bez oceniania.",180,2)),
  listOf(ProtocolStep("Fala bliskości","Wybierzcie wspólnie gest czułości. Tempo i intensywność ustalacie razem.",180,3),ProtocolStep("Pauza i oddech","Zróbcie krótką przerwę, napijcie się wody i sprawdźcie, czy oboje nadal macie ochotę kontynuować.",180,3),ProtocolStep("Wspólny wybór","Zdecydujcie, czy chcecie kontynuować, zmienić aktywność, czy zakończyć tę rundę.",180,3)),
  listOf(ProtocolStep("Pauza regeneracyjna","Zatrzymajcie aktywność. Usiądźcie wygodnie, rozluźnijcie ciało i zapytajcie siebie nawzajem, czego teraz potrzebujecie.",25,4),ProtocolStep("Powrót do komfortu","Wybierzcie spokojny, nieruchomy i obustronnie komfortowy gest. Możecie zamiast dotyku zrobić przerwę.",75,4),ProtocolStep("Nowy początek","Zdecydujcie wspólnie, czy chcecie kontynuować, zmienić aktywność czy zakończyć wieczór. Wróćcie do spokojnego oddechu.",80,4))
 )
 private val protocolReinitDeck=listOf(
  ProtocolStep("Re-inicjacja: nowy początek","Opowiedzcie sobie, co było dla was dobre w poprzednim cyklu, a co chcecie zmienić. Nie musicie powtarzać żadnego zadania.",180,2),
  ProtocolStep("Re-inicjacja: nowy gest","Wybierzcie inny, obustronnie komfortowy gest bliskości. Każda osoba może zaproponować alternatywę lub odmówić.",180,2),
  ProtocolStep("Re-inicjacja: wspólne granice","Ustalcie, co dziś jest mile widziane, czego nie chcecie i jaki sygnał oznacza natychmiastową pauzę.",150,2)
 )
 fun start(state:GameState,game:GameType=state.selectedGame):GameState { val n=state.pawnCount.coerceIn(2,4); val resetPlayers=state.players.map { it.copy(position=0,hearts=0) }; return state.copy(sessionId=UUID.randomUUID().toString(),selectedGame=game,players=resetPlayers,currentPlayer=0,journeyPositions=listOf(0,0),ludoPawns=listOf(List(n){Pawn()},List(n){Pawn()}),pendingLudoRoll=null,movablePawns=emptyList(),baseAttempts=0,extraRollPending=false,wheelHeat=0,wheelRounds=0,lastWheelSlice=-1,wheelSpinCount=0,protocolPhase=1,protocolCardIndex=0,protocolCycle=1,protocolBypassAvailable=false,lastDiceRoll=1,diceRollCount=0,coupons=emptyList(),usedCardIds=emptySet(),activeCard=null,activeCardTarget=null,activeCardBonusHearts=1,activeWheelHeatBonus=0,activeCardIsWheel=false,winnerPlayer=null,finalPrize=null,finished=false,status="Zaczyna "+state.players[0].name+". Powodzenia!") }
 fun rollJourney(state:GameState,dice:Int,random:Random=Random.Default):GameState { require(dice in 1..6); if(state.finished||state.activeCard!=null||state.selectedGame!=GameType.JOURNEY)return state; val rolled=state.copy(lastDiceRoll=dice,diceRollCount=(state.diceRollCount+1).coerceAtMost(1_000_000_000)); val p=rolled.currentPlayer; val next=(rolled.journeyPositions[p]+dice).coerceAtMost(29); val pos=rolled.journeyPositions.toMutableList().also{it[p]=next}; if(next==29)return rolled.copy(journeyPositions=pos,winnerPlayer=p,finalPrize=null,finished=true,status=rolled.players[p].name+" dociera do finału!"); return drawForCategory(rolled.copy(journeyPositions=pos),journeyTileCategories[(next-1).coerceAtLeast(0)%journeyTileCategories.size],"Pole "+(next+1),random) }
 fun finishTurn(state:GameState):GameState {
  if(state.finished)return state.copy(activeCard=null,activeCardTarget=null)
  if(state.extraRollPending){
   return state.copy(extraRollPending=false,activeCard=null,activeCardTarget=null,activeCardBonusHearts=1,activeWheelHeatBonus=0,activeCardIsWheel=false,status="Bonusowy rzut! "+state.players[state.currentPlayer].name+" rzuca ponownie.")
  }
  val next=1-state.currentPlayer
  return state.copy(currentPlayer=next,extraRollPending=false,activeCard=null,activeCardTarget=null,activeCardBonusHearts=1,activeWheelHeatBonus=0,activeCardIsWheel=false,status="Teraz gra "+state.players[next].name+".")
 }
 fun dismissCard(state:GameState)=state.copy(activeCard=null,activeCardTarget=null,activeCardBonusHearts=1,activeWheelHeatBonus=0,activeCardIsWheel=false)
 fun configurePawnCount(state:GameState,count:Int):GameState {
  val safe=count.coerceIn(2,4)
  return state.copy(pawnCount=safe,ludoPawns=listOf(List(safe){Pawn()},List(safe){Pawn()}),pendingLudoRoll=null,movablePawns=emptyList(),baseAttempts=0,extraRollPending=false,activeCard=null,activeCardTarget=null,activeCardBonusHearts=1,activeWheelHeatBonus=0,activeCardIsWheel=false,status="Ustawiono "+safe+" pionki na gracza. Rozpocznij nową rozgrywkę.")
 }
 fun rollLudo(state:GameState,dice:Int):GameState {
  require(dice in 1..6)
  if(state.finished||state.activeCard!=null||state.pendingLudoRoll!=null||state.movablePawns.isNotEmpty()||(state.selectedGame!=GameType.LUDO_SPICY&&state.selectedGame!=GameType.LUDO_CLASSIC))return state
  val rolled=state.copy(lastDiceRoll=dice,diceRollCount=(state.diceRollCount+1).coerceAtMost(1_000_000_000))
  val pawns=rolled.ludoPawns[rolled.currentPlayer]
  val movable=pawns.indices.filter { index ->
   val progress=pawns[index].progress
   if(progress == -1) dice==6 && pawns.none { it.progress==0 }
   else {
    val target=progress+dice
    target<=43 && pawns.indices.none { other -> other!=index && pawns[other].progress==target }
   }
  }
  if(movable.isEmpty()){
   val hasPawnOnTrack=pawns.any { it.progress in 0..39 }
   val hasPawnInBase=pawns.any { it.progress == -1 }
   if(!hasPawnOnTrack&&hasPawnInBase&&rolled.baseAttempts<2){
    val attempts=state.baseAttempts+1
    val left=3-attempts
    return rolled.copy(baseAttempts=attempts,pendingLudoRoll=null,movablePawns=emptyList(),status="Wypadło "+dice+" — potrzebujesz 6! Zostały "+left+" próby w tej turze.")
   }
   val next=1-rolled.currentPlayer
   return rolled.copy(baseAttempts=0,pendingLudoRoll=null,movablePawns=emptyList(),extraRollPending=false,currentPlayer=next,status="Brak możliwego ruchu. Teraz gra "+rolled.players[next].name+".")
  }
  return rolled.copy(baseAttempts=0,pendingLudoRoll=dice,movablePawns=movable,status="Wybierz pionek do ruchu: "+movable.size+" możliwe.")
 }
 fun moveLudoPawn(state:GameState,pawnIndex:Int,random:Random=Random.Default):GameState {
  val dice=state.pendingLudoRoll?:return state
  if(pawnIndex !in state.movablePawns)return state
  val player=state.currentPlayer
  val own=state.ludoPawns[player].toMutableList()
  if(pawnIndex !in own.indices)return state
  val old=own[pawnIndex].progress
  val progress=if(old == -1)0 else old+dice
  if(progress !in 0..43)return state
  if(old == -1 && (dice!=6 || own.any { it.progress==0 }))return state
  if(old >= 0 && own.indices.any { it!=pawnIndex && own[it].progress==progress })return state
  own[pawnIndex]=Pawn(progress)
  val all=state.ludoPawns.toMutableList().also { it[player]=own }
  val track=if(progress in 0..39)(progress+if(player==0)0 else 20)%40 else -1
  val other=1-player
  var captured=false
  if(track>=0){
   val opponents=all[other].toMutableList()
   opponents.indices.forEach { index ->
    val opponentProgress=opponents[index].progress
    val opponentTrack=if(opponentProgress in 0..39)(opponentProgress+if(other==0)0 else 20)%40 else -1
    if(opponentTrack==track){
     opponents[index]=Pawn()
     captured=true
    }
   }
   all[other]=opponents
  }
  val enteredHome=old<40&&progress>=40
  val won=own.all { it.progress>=40 }
  val players=state.players.toMutableList()
  if(captured)players[player]=players[player].copy(hearts=players[player].hearts+1)
  if(won)players[player]=players[player].copy(hearts=players[player].hearts+3)
  else if(enteredHome)players[player]=players[player].copy(hearts=players[player].hearts+2)
  var next=state.copy(
   players=players,
   ludoPawns=all,
   pendingLudoRoll=null,
   movablePawns=emptyList(),
   baseAttempts=0,
   extraRollPending=dice==6&&!won,
   activeCard=null,
   activeCardTarget=null,
   currentPlayer=player,
   finished=won,
   winnerPlayer=if(won)player else state.winnerPlayer,
   finalPrize=if(won)null else state.finalPrize,
   status=when {
    won -> state.players[player].name+" wygrywa Chińczyka!"
    captured -> "Zbicie pionka! "+state.players[player].name+" zdobywa 1 ❤️."
    enteredHome -> "Pionek w domku! "+state.players[player].name+" zdobywa 2 ❤️."
    else -> "Ruch wykonany. "+state.players[player].name+" kończy ruch."
   }
  )
  if(won)return next.copy(extraRollPending=false)
  if(state.selectedGame==GameType.LUDO_SPICY){
   if(captured){
    val penalty=if(random.nextBoolean())CardCategory.AFFECTION else CardCategory.CHALLENGE
    next=drawForCategory(next,penalty,"Kara za zbicie — wykonuje "+state.players[other].name,random,other)
    return if(next.activeCard==null)finishTurn(next) else next
   }
   if(enteredHome){
    next=drawForCategory(next,CardCategory.COUPON,"Nagroda za wejście do domku",random,player)
    return if(next.activeCard==null)finishTurn(next) else next
   }
   val category=specialLudo[track]
   if(category!=null){
    next=drawForCategory(next,category,"Pole specjalne",random,player)
    return if(next.activeCard==null)finishTurn(next) else next
   }
  }
  return finishTurn(next)
 }
 fun spinWheel(state:GameState,random:Random=Random.Default,selectedSlice:Int?=null):GameState {
  if(state.finished||state.selectedGame!=GameType.WHEEL||state.activeCard!=null)return state
  val index=selectedSlice?:random.nextInt(wheelSlices.size)
  require(index in wheelSlices.indices)
  val slice=wheelSlices[index]
  val spicyCategory=if(slice.spicyMix){if(random.nextBoolean())CardCategory.AFFECTION else CardCategory.CHALLENGE}else slice.category!!
  val forcedMood=if(slice.spicyMix)Mood.SPICY else null
  val heatBonus=if(slice.bonusHearts>1)15 else 10
  val next=drawForCategory(
   state,spicyCategory,"Koło Namiętności",random,targetPlayer=state.currentPlayer,
   forcedMood=forcedMood,bonusHearts=slice.bonusHearts,
   wheelHeatBonus=heatBonus,wheelEvent=true
  )
  return next.copy(lastWheelSlice=index,wheelSpinCount=(state.wheelSpinCount+1).coerceAtMost(1_000_000_000),status="Koło Namiętności: "+(if(slice.spicyMix)"GORĄCE!" else spicyCategory.label)+" • "+state.players[state.currentPlayer].name)
 }
 fun completeActiveCard(state:GameState,completed:Boolean):GameState {
  val card=state.activeCard?:return state
  val target=(state.activeCardTarget?:state.currentPlayer).coerceIn(0,1)
  val other=1-target
  val points=state.activeCardBonusHearts.coerceIn(0,5)
  val players=state.players.toMutableList()
  val coupons=state.coupons.toMutableList()
  val journey=state.journeyPositions.toMutableList()
  var extraRoll=state.extraRollPending
  if(completed){
   if(card.category==CardCategory.TOGETHER){
    for(index in players.indices)players[index]=players[index].copy(hearts=players[index].hearts+points)
   }else{
    players[target]=players[target].copy(hearts=players[target].hearts+points)
   }
   if(card.category==CardCategory.COUPON)coupons.add(card.text.take(160))
   if(state.selectedGame==GameType.JOURNEY){
    when(card.effect){
     CardEffect.NONE -> Unit
     CardEffect.MOVE_FORWARD -> journey[target]=(journey[target]+card.effectValue.coerceIn(1,29)).coerceAtMost(29)
     CardEffect.EXTRA_ROLL -> extraRoll=true
     CardEffect.BONUS_HEARTS -> players[target]=players[target].copy(hearts=players[target].hearts+card.effectValue.coerceIn(0,29))
     CardEffect.PULL_PARTNER -> journey[other]=journey[target]
     CardEffect.MOVE_BACK_WITH_HEARTS -> {
      players[target]=players[target].copy(hearts=players[target].hearts+2)
      journey[target]=(journey[target]-card.effectValue.coerceIn(0,29)).coerceAtLeast(0)
     }
     CardEffect.SWAP_POSITIONS -> {
      val position=journey[target]
      journey[target]=journey[other]
      journey[other]=position
     }
    }
   }
  }
  val journeyWinner=completed&&state.selectedGame==GameType.JOURNEY&&journey[target]>=29
  val wheel=state.activeCardIsWheel
  val heat=if(wheel&&completed)(state.wheelHeat+state.activeWheelHeatBonus).coerceAtMost(100)else state.wheelHeat
  val updated=state.copy(
   players=players,
   journeyPositions=journey,
   coupons=coupons,
   extraRollPending=extraRoll,
   wheelHeat=heat,
   wheelRounds=if(wheel)state.wheelRounds+1 else state.wheelRounds,
   activeCard=null,
   activeCardTarget=null,
   activeCardBonusHearts=1,
   activeWheelHeatBonus=0,
   activeCardIsWheel=false
  )
  if(journeyWinner)return updated.copy(finished=true,winnerPlayer=target,finalPrize=null,status=players[target].name+" dociera do finału po karcie-niespodziance!")
  if(wheel&&completed&&heat>=100){
   val winner=if(players[0].hearts>=players[1].hearts)0 else 1
   return updated.copy(finished=true,winnerPlayer=winner,finalPrize=null,status=players[winner].name+" wygrywa Koło Namiętności!")
  }
  val afterTurn=finishTurn(updated)
  return if(completed)afterTurn else afterTurn.copy(
   status=if(afterTurn.extraRollPending)"Karta pominięta bez nagrody. "+afterTurn.players[afterTurn.currentPlayer].name+" rzuca ponownie."
   else "Karta pominięta bez nagrody. Teraz gra "+afterTurn.players[afterTurn.currentPlayer].name+"."
  )
 }
 fun nextProtocolStep(state:GameState,awardCompletion:Boolean=true):GameState {
  if(state.selectedGame!=GameType.PROTOCOL||state.finished)return state
  if(state.protocolPhase==3&&state.protocolCardIndex>=protocolDeck[2].size){
   if(state.protocolBypassAvailable)return state
   val players=if(awardCompletion&&state.activeCard!=null)state.players.map{it.copy(hearts=it.hearts+1)} else state.players
   return state.copy(players=players,protocolBypassAvailable=true,activeCard=null,activeCardTarget=null,status="Faza 3 zakończona. Możecie uruchomić Bypass albo zakończyć sesję.")
  }
  if(state.protocolPhase==4&&state.protocolCardIndex>=protocolDeck[3].size)return reinitiateProtocolLoop(state)
  val deck=if(state.protocolPhase==2&&state.protocolCycle>1)protocolReinitDeck+protocolDeck[1] else protocolDeck[state.protocolPhase-1]
  val index=state.protocolCardIndex.coerceIn(deck.indices)
  val step=deck[index]
  val card=GameCard("protocol-"+state.protocolCycle+"-"+state.protocolPhase+"-"+index,step.title,step.text,CardCategory.CHALLENGE,Mood.MIXED,step.seconds)
  val players=if(awardCompletion&&state.activeCard!=null&&state.protocolPhase in 1..3)state.players.map{it.copy(hearts=it.hearts+1)} else state.players
  val nextIndex=index+1
  val nextPhase=if(nextIndex>=deck.size&&state.protocolPhase<3)state.protocolPhase+1 else state.protocolPhase
  return state.copy(players=players,protocolPhase=nextPhase,protocolCardIndex=if(nextPhase==state.protocolPhase)nextIndex else 0,activeCard=card,activeCardTarget=state.architectPlayer,activeCardBonusHearts=0,activeWheelHeatBonus=0,activeCardIsWheel=false,status="Faza "+step.phase+": "+step.title)
 }
 fun triggerProtocolBypass(state:GameState):GameState {
  if(state.selectedGame!=GameType.PROTOCOL||state.finished||state.protocolPhase!=3)return state
  val step=protocolDeck[3][0]
  val card=GameCard("protocol-"+state.protocolCycle+"-4-0",step.title,step.text,CardCategory.CHALLENGE,Mood.MIXED,step.seconds)
  return state.copy(protocolPhase=4,protocolCardIndex=1,protocolBypassAvailable=false,activeCard=card,activeCardTarget=state.architectPlayer,activeCardBonusHearts=0,activeWheelHeatBonus=0,activeCardIsWheel=false,status="Bypass rozpoczęty. Wykonujcie kolejne kroki we własnym, komfortowym tempie.")
 }
 fun reinitiateProtocolLoop(state:GameState):GameState {
  if(state.selectedGame!=GameType.PROTOCOL||state.finished||state.protocolPhase!=4)return state
  val nextCycle=state.protocolCycle+1
  val deckIndex=(nextCycle-2)%protocolReinitDeck.size
  val step=protocolReinitDeck[deckIndex]
  val card=GameCard("protocol-"+nextCycle+"-2-"+deckIndex,step.title,step.text,CardCategory.CHALLENGE,Mood.MIXED,step.seconds)
  val players=state.players.map{it.copy(hearts=it.hearts+3)}
  return state.copy(players=players,protocolPhase=2,protocolCardIndex=deckIndex+1,protocolCycle=nextCycle,protocolBypassAvailable=false,activeCard=card,activeCardTarget=state.architectPlayer,activeCardBonusHearts=0,activeWheelHeatBonus=0,activeCardIsWheel=false,status="Re-inicjacja pętli #"+nextCycle+". +3 ❤️ dla obojga.")
 }
 fun skipProtocolStep(state:GameState):GameState=nextProtocolStep(state,awardCompletion=false)
 fun finishProtocolSession(state:GameState):GameState {
  if(state.selectedGame!=GameType.PROTOCOL||state.finished)return state
  val winner=if(state.players[0].hearts>=state.players[1].hearts)0 else 1
  return state.copy(finished=true,winnerPlayer=winner,finalPrize=null,activeCard=null,activeCardTarget=null,protocolBypassAvailable=false,status="Sesja zakończona. Wygrywa "+state.players[winner].name+"!")
 }
 fun chooseFinalPrize(state:GameState,prize:String):GameState {
  val winner=state.winnerPlayer?:return state
  if(!state.finished||winner !in state.players.indices||prize !in finalPrizes)return state
  return state.copy(finalPrize=prize,status="🏆 "+state.players[winner].name+" wybiera nagrodę główną.")
 }
 fun setSoundEnabled(state:GameState,enabled:Boolean):GameState=state.copy(soundEnabled=enabled)
 fun toggleRadioSilence(state:GameState)=state.copy(radioSilence=!state.radioSilence)
 fun switchArchitect(state:GameState)=state.copy(architectPlayer=1-state.architectPlayer)
 fun addCustomCard(state:GameState,title:String,text:String,category:CardCategory):GameState {if(state.customCards.size>=1000)return state.copy(status="Osiągnięto limit 1000 własnych kart.");val t=title.trim().take(45);val body=text.trim().take(260);if(t.isBlank()||body.isBlank())return state.copy(status="Uzupełnij tytuł i treść karty.");val c=GameCard("custom-"+java.util.UUID.randomUUID().toString(),t,body,category,state.mood,isCustom=true);return state.copy(customCards=state.customCards+c,status="Dodano własną kartę.")}
 fun addCoupon(state:GameState,coupon:String)=state.copy(coupons=state.coupons+coupon.take(160))
 fun selectGame(state:GameState,game:GameType)=state.copy(selectedGame=game,status="Wybrano: "+game.title)
 fun selectMood(state:GameState,mood:Mood)=state.copy(mood=mood)
 private fun drawForCategory(state:GameState,category:CardCategory,prefix:String,random:Random,targetPlayer:Int=state.currentPlayer,forcedMood:Mood?=null,bonusHearts:Int=1,wheelHeatBonus:Int=0,wheelEvent:Boolean=false,explicitCategory:CardCategory=category):GameState {val all=CardCatalog.cards+state.customCards;val activeMood=forcedMood?:state.mood;val filtered=all.filter{it.category==explicitCategory&&(activeMood==Mood.MIXED||it.mood==Mood.MIXED||it.mood==activeMood)};val pool=if(filtered.isNotEmpty())filtered else all.filter{it.category==explicitCategory};if(pool.isEmpty())return state.copy(status=prefix+". Brak kart w tej kategorii.");val unused=pool.filterNot{state.usedCardIds.contains(it.id)};val candidates=if(unused.isEmpty())pool else unused;val chosen=candidates[random.nextInt(candidates.size)];val used=if(unused.isEmpty())(state.usedCardIds-pool.map{it.id}.toSet())+chosen.id else state.usedCardIds+chosen.id;return state.copy(activeCard=chosen,activeCardTarget=targetPlayer.coerceIn(0,1),activeCardBonusHearts=bonusHearts.coerceIn(0,5),activeWheelHeatBonus=wheelHeatBonus.coerceIn(0,15),activeCardIsWheel=wheelEvent,usedCardIds=used,status=prefix+". "+chosen.title)}
}