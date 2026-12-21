package pl.mojealterego.gradlapar.ui
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import pl.mojealterego.gradlapar.data.GameRepository
import pl.mojealterego.gradlapar.domain.*
import kotlin.random.Random
class GameViewModel(private val repository:GameRepository):ViewModel(){
 private val names=repository.loadPlayerNames()
 private val _state=MutableStateFlow(GameState(players=listOf(Player(names.first.ifBlank{"Ona"},"❤️"),Player(names.second.ifBlank{"On"},"🌙")),customCards=repository.loadCustomCards()))
 val state:StateFlow<GameState> = _state.asStateFlow()
 fun chooseGame(game:GameType)=_state.update{GameEngine.selectGame(it,game)}
 fun chooseMood(mood:Mood)=_state.update{GameEngine.selectMood(it,mood)}
 fun start()=_state.update{GameEngine.start(it)}
 fun roll(){_state.update{current->when(current.selectedGame){GameType.JOURNEY->GameEngine.rollJourney(current,Random.nextInt(1,7));GameType.LUDO_SPICY,GameType.LUDO_CLASSIC->GameEngine.rollLudo(current,Random.nextInt(1,7));GameType.WHEEL->GameEngine.spinWheel(current);GameType.PROTOCOL->GameEngine.nextProtocolStep(current)}}}
 fun movePawn(index:Int)=_state.update{GameEngine.moveLudoPawn(it,index)}
 fun finishTurn()=_state.update{GameEngine.finishTurn(it)}
 fun dismissCard()=_state.update{GameEngine.dismissCard(it)}
 fun toggleSilence()=_state.update{GameEngine.toggleRadioSilence(it)}
 fun swapArchitect()=_state.update{GameEngine.switchArchitect(it)}
 fun addCard(title:String,text:String,category:CardCategory){_state.update{GameEngine.addCustomCard(it,title,text,category)};repository.saveCustomCards(_state.value.customCards)}
 fun saveNames(first:String,second:String){val a=first.trim().take(16).ifBlank{"Gracz 1"};val b=second.trim().take(16).ifBlank{"Gracz 2"};repository.savePlayerNames(a,b);_state.update{it.copy(players=it.players.mapIndexed{i,p->p.copy(name=if(i==0)a else b)})}}
}