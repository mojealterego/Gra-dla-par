package pl.mojealterego.gradlapar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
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
            MaterialTheme(colorScheme = darkColorScheme(
                primary = androidx.compose.ui.graphics.Color(0xFFE89BA8),
                secondary = androidx.compose.ui.graphics.Color(0xFFD47488),
                background = androidx.compose.ui.graphics.Color(0xFF120816),
                surface = androidx.compose.ui.graphics.Color(0xFF24152B)
            )) {
                val gameViewModel: GameViewModel = viewModel(factory = GameFactory(LocalGameRepository(applicationContext)))
                GameScreen(gameViewModel)
            }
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
