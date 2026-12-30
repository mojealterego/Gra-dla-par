package pl.mojealterego.gradlapar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import pl.mojealterego.gradlapar.data.LocalGameRepository
import pl.mojealterego.gradlapar.ui.GameScreen
import pl.mojealterego.gradlapar.ui.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Motyw Prestige (PrestigeColorScheme/Typography/Shapes) stosuje GameScreen;
            // tu nie ma już osobnej, przestarzałej palety MaterialTheme.
            val gameViewModel: GameViewModel = viewModel(factory = GameFactory(LocalGameRepository(applicationContext)))
            GameScreen(gameViewModel)
        }
    }
}

private class GameFactory(private val repository: LocalGameRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GameViewModel::class.java)) return GameViewModel(repository) as T
        throw IllegalArgumentException("Nieobsługiwany ViewModel: " + modelClass.name)
    }
}
