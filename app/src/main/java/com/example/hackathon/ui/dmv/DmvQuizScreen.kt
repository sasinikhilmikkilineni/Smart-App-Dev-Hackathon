package com.example.hackathon.ui.dmv

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.hackathon.domain.model.QuizQuestion
import com.example.hackathon.domain.model.QuizResult
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DmvQuizScreen(
    viewModel: DmvQuizViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val questions by viewModel.questions.collectAsState()
    val currentIndex by viewModel.currentQuestionIndex.collectAsState()
    val isFinished by viewModel.isQuizFinished.collectAsState()
    val result by viewModel.quizResult.collectAsState()
    val hasPassed by viewModel.hasPassed.collectAsState()

    var selectedAnswerIndex by remember { mutableStateOf<Int?>(null) }
    var showFeedback by remember { mutableStateOf(false) }

    // Reset local state when question changes
    LaunchedEffect(currentIndex) {
        selectedAnswerIndex = null
        showFeedback = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("California DMV Practice Test") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            if (questions.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (isFinished && result != null) {
                QuizResultContent(
                    result = result!!,
                    hasPassed = hasPassed,
                    onRestart = { viewModel.restartQuiz() },
                    onHome = onNavigateBack
                )
            } else {
                val currentQuestion = questions[currentIndex]
                
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Progress tracking
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Question ${currentIndex + 1} of ${questions.size}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${((currentIndex).toFloat() / questions.size * 100).toInt()}%",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    val progress by animateFloatAsState(
                        targetValue = (currentIndex + 1).toFloat() / questions.size,
                        label = "progress"
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    Text(
                        text = currentQuestion.question,
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium
                    )
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        currentQuestion.options.forEachIndexed { index, option ->
                            val isCorrect = index == currentQuestion.correctAnswerIndex
                            val isSelected = selectedAnswerIndex == index
                            
                            val containerColor = when {
                                showFeedback && isCorrect -> Color(0xFFE8F5E9)
                                showFeedback && isSelected && !isCorrect -> Color(0xFFFFEBEE)
                                isSelected -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surface
                            }
                            
                            val borderColor = when {
                                showFeedback && isCorrect -> Color(0xFF4CAF50)
                                showFeedback && isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                                isSelected -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.outline
                            }

                            OutlinedButton(
                                onClick = { 
                                    if (!showFeedback) {
                                        selectedAnswerIndex = index
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
                                shape = MaterialTheme.shapes.large,
                                border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(brush = androidx.compose.ui.graphics.SolidColor(borderColor)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = containerColor,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                )
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (showFeedback) {
                                        if (isCorrect) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50))
                                        } else if (isSelected) {
                                            Icon(Icons.Default.Error, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    AnimatedVisibility(visible = showFeedback, enter = fadeIn(), exit = fadeOut()) {
                        currentQuestion.explanation?.let {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Explanation", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(it, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Button(
                        onClick = {
                            if (!showFeedback) {
                                showFeedback = true
                            } else {
                                selectedAnswerIndex?.let { viewModel.submitAnswer(it) }
                            }
                        },
                        enabled = selectedAnswerIndex != null,
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    ) {
                        Text(if (!showFeedback) "CHECK ANSWER" else "NEXT QUESTION", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun QuizResultContent(
    result: QuizResult,
    hasPassed: Boolean,
    onRestart: () -> Unit,
    onHome: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState())
    ) {
        Text(
            text = if (hasPassed) "CONGRATULATIONS!" else "TRY AGAIN",
            style = MaterialTheme.typography.headlineLarge,
            color = if (hasPassed) Color(0xFF4CAF50) else MaterialTheme.colorScheme.error,
            fontWeight = FontWeight.Bold
        )
        
        Text(
            text = if (hasPassed) "You passed the practice test." else "You did not meet the 80% passing requirement.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Your Score",
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    text = "${result.score} / ${result.totalQuestions}",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "${String.format(Locale.getDefault(), "%.1f", result.percentage)}%",
                    style = MaterialTheme.typography.headlineSmall,
                    color = if (hasPassed) Color(0xFF4CAF50) else MaterialTheme.colorScheme.error
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
        
        Button(
            onClick = onRestart,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("RETAKE TEST", fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        TextButton(onClick = onHome) {
            Text("RETURN TO HOME")
        }
    }
}
