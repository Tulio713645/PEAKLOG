package com.peaklog.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.peaklog.app.data.local.database.AppDatabase
import com.peaklog.app.data.repository.WorkoutRepository
import com.peaklog.app.ui.screens.exercise.ExerciseLogScreen
import com.peaklog.app.ui.screens.exercise.ExerciseViewModel
import com.peaklog.app.ui.theme.PeakLogTheme
import com.peaklog.app.util.RewardSoundPlayer

/**
 * Activity principal do PeakLog.
 * Para o MVP, abre direto na tela de registro de exercício.
 * Futuro: adicionar navegação entre telas (home, histórico, configurações).
 */
class MainActivity : ComponentActivity() {

    private lateinit var soundPlayer: RewardSoundPlayer
    private lateinit var repository: WorkoutRepository
    private lateinit var viewModel: ExerciseViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Inicialização simples (DI manual para MVP)
        // Em produção, use Hilt ou Koin
        val database = AppDatabase.getInstance(applicationContext)
        repository = WorkoutRepository(
            exerciseLogDao = database.exerciseLogDao(),
            runLogDao = database.runLogDao()
        )
        soundPlayer = RewardSoundPlayer(applicationContext)
        viewModel = ExerciseViewModel(repository, soundPlayer)

        setContent {
            PeakLogTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // MVP: Tela de exercício hardcoded com "Supino Reto"
                    // Próximo passo: adicionar navegação e seleção de exercícios
                    ExerciseLogScreen(
                        exerciseName = "Supino Reto",
                        viewModel = viewModel
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPlayer.release()
    }
}

/**
 * Tela de boas-vindas/seleção (para implementar no futuro).
 */
@Composable
fun HomeScreen(
    onSelectExercise: () -> Unit,
    onSelectRun: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "PeakLog",
            style = MaterialTheme.typography.displayLarge
        )
        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = onSelectExercise,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            Text("🏋️ Musculação", style = MaterialTheme.typography.titleLarge)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onSelectRun,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            Text("🏃 Corrida", style = MaterialTheme.typography.titleLarge)
        }
    }
}
