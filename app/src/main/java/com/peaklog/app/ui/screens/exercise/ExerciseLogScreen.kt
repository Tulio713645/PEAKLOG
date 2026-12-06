package com.peaklog.app.ui.screens.exercise

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.peaklog.app.domain.model.ProgressResult

/**
 * Tela de registro rápido de série de musculação.
 * Foco em velocidade: último registro visível, incrementos rápidos, feedback imediato.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseLogScreen(
    exerciseName: String,
    viewModel: ExerciseViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    // Carrega último registro ao entrar na tela
    LaunchedEffect(exerciseName) {
        viewModel.loadLastLog(exerciseName)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(exerciseName) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ========== Feedback de Progresso/PR ==========
            AnimatedVisibility(
                visible = uiState.showProgressFeedback,
                enter = fadeIn(animationSpec = tween(300)) + expandVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                ),
                exit = fadeOut(animationSpec = tween(300)) + shrinkVertically()
            ) {
                ProgressFeedbackCard(progressResult = uiState.progressResult)
            }

            // ========== Referência: Último Registro ==========
            if (uiState.lastLog != null) {
                LastLogReferenceCard(
                    lastLog = uiState.lastLog!!,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ========== Input: Peso ==========
            WeightInputSection(
                weight = uiState.currentWeight,
                onWeightChange = { viewModel.updateWeight(it) },
                onIncrement = { viewModel.incrementWeight(2.5) },
                modifier = Modifier.fillMaxWidth()
            )

            // ========== Input: Repetições ==========
            RepsInputSection(
                reps = uiState.currentReps,
                onRepsChange = { viewModel.updateReps(it) },
                onIncrement = { viewModel.incrementReps(1) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.weight(1f))

            // ========== Botão Salvar ==========
            Button(
                onClick = { viewModel.saveSet() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = !uiState.isSaving && uiState.currentWeight > 0 && uiState.currentReps > 0
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Salvar Série", style = MaterialTheme.typography.titleMedium)
                }
            }

            // ========== Mensagem de Erro ==========
            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// ========== Componentes Reutilizáveis ==========

@Composable
private fun ProgressFeedbackCard(
    progressResult: ProgressResult,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, message) = when (progressResult) {
        is ProgressResult.NewPR -> MaterialTheme.colorScheme.primaryContainer to progressResult.message
        is ProgressResult.Progress -> MaterialTheme.colorScheme.secondaryContainer to progressResult.message
        is ProgressResult.None -> return
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(16.dp),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun LastLogReferenceCard(
    lastLog: com.peaklog.app.data.local.entity.ExerciseLog,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Último Registro",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "${formatWeight(lastLog.weightKg)} kg",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "×",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "${lastLog.reps} reps",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "Volume: ${formatWeight(lastLog.volume)} kg",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WeightInputSection(
    weight: Double,
    onWeightChange: (Double) -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Peso (kg)",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = if (weight == 0.0) "" else formatWeight(weight),
                onValueChange = {
                    it.toDoubleOrNull()?.let { value -> onWeightChange(value) }
                },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                textStyle = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            )
            FilledTonalButton(
                onClick = onIncrement,
                modifier = Modifier.size(56.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Add, contentDescription = "Incrementar", modifier = Modifier.size(20.dp))
                    Text("2.5", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RepsInputSection(
    reps: Int,
    onRepsChange: (Int) -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Repetições",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = if (reps == 0) "" else reps.toString(),
                onValueChange = {
                    it.toIntOrNull()?.let { value -> onRepsChange(value) }
                },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                textStyle = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            )
            FilledTonalButton(
                onClick = onIncrement,
                modifier = Modifier.size(56.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Add, contentDescription = "Incrementar", modifier = Modifier.size(20.dp))
                    Text("+1", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

// ========== Helpers ==========

private fun formatWeight(kg: Double): String {
    return if (kg % 1.0 == 0.0) kg.toInt().toString() else String.format("%.1f", kg)
}
