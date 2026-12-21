package pl.mojealterego.gradlapar.domain
import kotlin.random.Random
object GameEngine {
 private val journeyCategories=listOf(CardCategory.QUESTION,CardCategory.AFFECTION,CardCategory.CHALLENGE,CardCategory.TOGETHER,CardCategory.SURPRISE,CardCategory.QUESTION,CardCategory.COUPON,CardCategory.AFFECTION,CardCategory.CHALLENGE,CardCategory.TOGETHER,CardCategory.QUESTION,CardCategory.AFFECTION,CardCategory.SURPRISE,CardCategory.CHALLENGE,CardCategory.COUPON,CardCategory.QUESTION,CardCategory.TOGETHER,CardCategory.AFFECTION,CardCategory.CHALLENGE,CardCategory.QUESTION,CardCategory.SURPRISE,CardCategory.AFFECTION,CardCategory.TOGETHER,CardCategory.CHALLENGE,CardCategory.QUESTION,CardCategory.COUPON,CardCategory.AFFECTION,CardCategory.SURPRISE)
 private val specialLudo=mapOf(3 to CardCategory.AFFECTION,6 to CardCategory.QUESTION,9 to CardCategory.CHALLENGE,12 to CardCategory.TOGETHER,15 to CardCategory.AFFECTION,18 to CardCategory.COUPON,23 to CardCategory.AFFECTION,26 to CardCategory.QUESTION,29 to CardCategory.CHALLENGE,32 to CardCategory.TOGETHER,35 to CardCategory.AFFECTION,38 to CardCategory.COUPON)
 private val protocolDeck=listOf(
  listOf(ProtocolStep("Heart Hug & synchronizacja","Usiądźcie naprzeciwko siebie, złapcie się za dłonie i przez trzy minuty spokojnie oddychajcie we własnym, wygodnym rytmie.",180,1),ProtocolStep("Wymiana czułych słów","Każda osoba mówi, co sprawia, że czuje się bezpiecznie i doceniana. Możecie pominąć dowolne pytanie.",60,1),ProtocolStep("Kontakt wzrokowy","Przez chwilę patrzcie sobie w oczy. Jeśli to niekomfortowe, wybierzcie inny rodzaj bliskości.",120,1)),
  listOf(ProtocolStep("Mapa przyjemności","Zapytajcie partnera, jaki rodzaj delikatnego dotyku jest dziś mile widziany. Ustalcie granice przed rozpoczęciem.",180,2),ProtocolStep("Kontrast i uważność","Wypróbujcie dwa uzgodnione sposoby masażu dłoni lub ramion. Zatrzymajcie się, jeśli któreś z was tego chce.",120,2),ProtocolStep("Informacja zwrotna","Każda osoba opisuje, co było przyjemne, a co wolałaby zmienić. Bez oceniania.",90,2)),
  listOf(ProtocolStep("Fala bliskości","Wybierzcie wspólnie gest czułości. Tempo i intensywność ustalacie razem.",180,3),ProtocolStep("Pauza i oddech","Zróbcie krótką przerwę, napijcie się wody i sprawdźcie, czy oboje nadal macie ochotę kontynuować.",60,3),ProtocolStep("Wspólny wybór","Zdecydujcie, czy chcecie kontynuować, zmienić aktywność, czy zakończyć tę rundę.",90,3)),
  listOf(ProtocolStep("Pauza regeneracyjna","Zatrzymajcie aktywność. Usiądźcie wygodnie, rozluźnijcie ciało i zapytajcie siebie nawzajem, czego teraz potrzebujecie.",60,4),ProtocolStep("Powrót do komfortu","Wybierzcie spokojny gest, np. przytulenie, trzymanie za ręce albo chwilę osobnej przestrzeni.",90,4),ProtocolStep("Nowy początek","Ustalcie, czy chcecie rozpocząć nowy cykl, wybrać inną grę, czy zakończyć wieczór.",60,4))
 )
 fun start(state:GameState,game:GameType=state.selectedGame):GameState { val n=state.pawnCount.coerceIn(2,4); return state.copy(selectedGame=game,currentPlayer=0,journeyPositions=listOf(0,0),ludoPawns=listOf(List(n){Pawn()},List(n){Pawn()}),pendingLudoRoll=null,movablePawns=emptyList(),baseAttempts=0,extraRollPending=false,wheelHeat=0,wheelRounds=0,protocolPhase=1,protocolCardIndex=0,protocolCycle=1,coupons=emptyList(),usedCardIds=emptySet(),activeCard=null,activeCardTarget=null,finished=false,status="Zaczyna "+state.players[0].name+". Powodzenia!") }
 fun rollJourney(state:GameState,dice:Int,random:Random=Random.Default):GameState { require(dice in 1..6); if(state.finished||state.selectedGame!=GameType.JOURNEY)return state; val p=state.currentPlayer; val next=(state.journeyPositions[p]+dice).coerceAtMost(29); val pos=state.journeyPositions.toMutableList().also{it[p]=next}; if(next==29)return state.copy(journeyPositions=pos,finished=true,status=state.players[p].name+" dociera do finału!"); return drawForCategory(state.copy(journeyPositions=pos),journeyCategories[(next-1).coerceAtLeast(0)%journeyCategories.size],"Pole "+(next+1),random) }
 fun finishTurn(state:GameState):GameState {
  if(state.finished)return state.copy(activeCard=null,activeCardTarget=null)
  if(state.extraRollPending){
   return state.copy(extraRollPending=false,activeCard=null,activeCardTarget=null,status="Bonusowy rzut! "+state.players[state.currentPlayer].name+" rzuca ponownie.")
  }
  val next=1-state.currentPlayer
  return state.copy(currentPlayer=next,extraRollPending=false,activeCard=null,activeCardTarget=null,status="Teraz gra "+state.players[next].name+".")
 }
 fun dismissCard(state:GameState)=state.copy(activeCard=null,activeCardTarget=null)
 fun configurePawnCount(state:GameState,count:Int):GameState {
  val safe=count.coerceIn(2,4)
  return state.copy(pawnCount=safe,ludoPawns=listOf(List(safe){Pawn()},List(safe){Pawn()}),pendingLudoRoll=null,movablePawns=emptyList(),baseAttempts=0,extraRollPending=false,activeCard=null,activeCardTarget=null,status="Ustawiono "+safe+" pionki na gracza. Rozpocznij nową rozgrywkę.")
 }
 fun rollLudo(state:GameState,dice:Int):GameState {
  require(dice in 1..6)
  if(state.finished||(state.selectedGame!=GameType.LUDO_SPICY&&state.selectedGame!=GameType.LUDO_CLASSIC))return state
  val pawns=state.ludoPawns[state.currentPlayer]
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
   if(!hasPawnOnTrack&&hasPawnInBase&&state.baseAttempts<2){
    val attempts=state.baseAttempts+1
    val left=3-attempts
    return state.copy(baseAttempts=attempts,pendingLudoRoll=null,movablePawns=emptyList(),status="Wypadło "+dice+" — potrzebujesz 6! Zostały "+left+" próby w tej turze.")
   }
   val next=1-state.currentPlayer
   return state.copy(baseAttempts=0,pendingLudoRoll=null,movablePawns=emptyList(),extraRollPending=false,currentPlayer=next,status="Brak możliwego ruchu. Teraz gra "+state.players[next].name+".")
  }
  return state.copy(baseAttempts=0,pendingLudoRoll=dice,movablePawns=movable,status="Wybierz pionek do ruchu: "+movable.size+" możliwe.")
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
 fun spinWheel(state:GameState,random:Random=Random.Default):GameState {if(state.finished||state.selectedGame!=GameType.WHEEL)return state;val cats=listOf(CardCategory.QUESTION,CardCategory.AFFECTION,CardCategory.CHALLENGE,CardCategory.COUPON,CardCategory.TOGETHER,CardCategory.SURPRISE);val heat=(state.wheelHeat+20).coerceAtMost(100);return drawForCategory(state.copy(wheelHeat=heat,wheelRounds=state.wheelRounds+1,currentPlayer=1-state.currentPlayer,finished=heat==100),cats[random.nextInt(cats.size)],"Koło Namiętności",random)}
 fun nextProtocolStep(state:GameState):GameState {if(state.selectedGame!=GameType.PROTOCOL||state.finished)return state;val deck=protocolDeck[state.protocolPhase-1];val step=deck[state.protocolCardIndex.coerceIn(deck.indices)];val card=GameCard("protocol-"+state.protocolCycle+"-"+state.protocolPhase+"-"+state.protocolCardIndex,step.title,step.text,CardCategory.CHALLENGE,Mood.MIXED,step.seconds);val index=state.protocolCardIndex+1;val phase=if(index>=deck.size)state.protocolPhase+1 else state.protocolPhase;return if(phase>4)state.copy(protocolPhase=1,protocolCardIndex=0,protocolCycle=state.protocolCycle+1,activeCard=card,status="Zakończono cykl. Możecie rozpocząć kolejny.") else state.copy(protocolPhase=phase,protocolCardIndex=if(phase==state.protocolPhase)index else 0,activeCard=card,status="Faza "+step.phase+": "+step.title)}
 fun toggleRadioSilence(state:GameState)=state.copy(radioSilence=!state.radioSilence)
 fun switchArchitect(state:GameState)=state.copy(architectPlayer=1-state.architectPlayer)
 fun addCustomCard(state:GameState,title:String,text:String,category:CardCategory):GameState {val t=title.trim().take(45);val body=text.trim().take(260);if(t.isBlank()||body.isBlank())return state.copy(status="Uzupełnij tytuł i treść karty.");val c=GameCard("custom-"+java.util.UUID.randomUUID().toString(),t,body,category,state.mood,isCustom=true);return state.copy(customCards=state.customCards+c,status="Dodano własną kartę.")}
 fun addCoupon(state:GameState,coupon:String)=state.copy(coupons=state.coupons+coupon.take(160))
 fun selectGame(state:GameState,game:GameType)=state.copy(selectedGame=game,status="Wybrano: "+game.title)
 fun selectMood(state:GameState,mood:Mood)=state.copy(mood=mood)
 private fun drawForCategory(state:GameState,category:CardCategory,prefix:String,random:Random,targetPlayer:Int=state.currentPlayer):GameState {val all=CardCatalog.cards+state.customCards;val filtered=all.filter{it.category==category&&(state.mood==Mood.MIXED||it.mood==Mood.MIXED||it.mood==state.mood)};val pool=if(filtered.isNotEmpty())filtered else all.filter{it.category==category};if(pool.isEmpty())return state.copy(status=prefix+". Brak kart w tej kategorii.");val unused=pool.filterNot{state.usedCardIds.contains(it.id)};val candidates=if(unused.isEmpty())pool else unused;val chosen=candidates[random.nextInt(candidates.size)];val coupons=if(chosen.category==CardCategory.COUPON)state.coupons+chosen.text else state.coupons;val used=if(unused.isEmpty())setOf(chosen.id)else state.usedCardIds+chosen.id;return state.copy(activeCard=chosen,activeCardTarget=targetPlayer.coerceIn(0,1),usedCardIds=used,coupons=coupons,status=prefix+". "+chosen.title)}
}