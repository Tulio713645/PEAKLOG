package com.peaklog.app.ui.screens.exercise

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.peaklog.app.data.local.entity.ExerciseLog
import com.peaklog.app.data.repository.WorkoutRepository
import com.peaklog.app.domain.detector.ProgressDetector
import com.peaklog.app.domain.model.ProgressResult
import com.peaklog.app.util.RewardSoundPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel para a tela de registro de exercícios de musculação.
 */
class ExerciseViewModel(
    private val repository: WorkoutRepository,
    private val soundPlayer: RewardSoundPlayer
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExerciseUiState())
    val uiState: StateFlow<ExerciseUiState> = _uiState.asStateFlow()

    /**
     * Carrega o último registro de um exercício para exibir como referência.
     */
    fun loadLastLog(exerciseName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, selectedExercise = exerciseName) }

            val lastLog = repository.getLastExerciseLog(exerciseName)

            _uiState.update {
                it.copy(
                    isLoading = false,
                    lastLog = lastLog,
                    // Pré-preenche com os valores anteriores para facilitar ajustes rápidos
                    currentWeight = lastLog?.weightKg ?: 0.0,
                    currentReps = lastLog?.reps ?: 0
                )
            }
        }
    }

    /**
     * Atualiza o peso atual na UI.
     */
    fun updateWeight(weight: Double) {
        _uiState.update { it.copy(currentWeight = weight) }
    }

    /**
     * Atualiza as repetições atuais na UI.
     */
    fun updateReps(reps: Int) {
        _uiState.update { it.copy(currentReps = reps) }
    }

    /**
     * Incrementa o peso em 2.5kg (padrão para progressão).
     */
    fun incrementWeight(amount: Double = 2.5) {
        _uiState.update { it.copy(currentWeight = it.currentWeight + amount) }
    }

    /**
     * Incrementa as repetições.
     */
    fun incrementReps(amount: Int = 1) {
        _uiState.update { it.copy(currentReps = (it.currentReps + amount).coerceAtLeast(0)) }
    }

    /**
     * Salva a série atual e detecta progresso/PR.
     */
    fun saveSet() {
        val state = _uiState.value
        val exerciseName = state.selectedExercise ?: return

        if (state.currentWeight <= 0.0 || state.currentReps <= 0) {
            _uiState.update { it.copy(errorMessage = "Peso e repetições devem ser maiores que zero") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }

            val newLog = ExerciseLog(
                exerciseName = exerciseName,
                weightKg = state.currentWeight,
                reps = state.currentReps
            )

            // Salva no banco
            repository.saveExerciseLog(newLog)

            // Busca histórico e detecta progresso
            val history = repository.getExerciseHistory(exerciseName)
            val progressResult = ProgressDetector.analyzeExerciseProgress(newLog, history)

            // Toca som de recompensa se houver progresso
            if (progressResult !is ProgressResult.None) {
                soundPlayer.playRewardSound(progressResult)
            }

            // Atualiza UI com feedback
            _uiState.update {
                it.copy(
                    isSaving = false,
                    progressResult = progressResult,
                    showProgressFeedback = progressResult !is ProgressResult.None,
                    lastLog = newLog // Atualiza a referência para a próxima série
                )
            }

            // Remove feedback após 3 segundos
            kotlinx.coroutines.delay(3000)
            dismissProgressFeedback()
        }
    }

    /**
     * Remove o feedback visual de progresso.
     */
    fun dismissProgressFeedback() {
        _uiState.update { it.copy(showProgressFeedback = false) }
    }

    /**
     * Limpa mensagens de erro.
     */
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        soundPlayer.release()
    }
}

/**
 * Estado da UI para a tela de exercícios.
 */
data class ExerciseUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val selectedExercise: String? = null,
    val lastLog: ExerciseLog? = null,
    val currentWeight: Double = 0.0,
    val currentReps: Int = 0,
    val progressResult: ProgressResult = ProgressResult.None,
    val showProgressFeedback: Boolean = false,
    val errorMessage: String? = null
)
