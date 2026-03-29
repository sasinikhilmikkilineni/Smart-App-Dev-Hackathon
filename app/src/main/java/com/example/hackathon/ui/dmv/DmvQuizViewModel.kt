package com.example.hackathon.ui.dmv

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hackathon.data.repository.DmvRepository
import com.example.hackathon.domain.model.QuizQuestion
import com.example.hackathon.domain.model.QuizResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DmvQuizViewModel @Inject constructor(
    private val repository: DmvRepository
) : ViewModel() {

    private val _questions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val questions: StateFlow<List<QuizQuestion>> = _questions.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()

    private val _isQuizFinished = MutableStateFlow(false)
    val isQuizFinished: StateFlow<Boolean> = _isQuizFinished.asStateFlow()

    private val _quizResult = MutableStateFlow<QuizResult?>(null)
    val quizResult: StateFlow<QuizResult?> = _quizResult.asStateFlow()

    private val _hasPassed = MutableStateFlow(false)
    val hasPassed: StateFlow<Boolean> = _hasPassed.asStateFlow()

    private val allQuestions = listOf(
        QuizQuestion(
            id = 1,
            question = "California's 'Basic Speed Law' says you must:",
            options = listOf(
                "Keep your speed close to that of other traffic",
                "Never drive faster than is safe for current conditions",
                "Always drive at the posted speed limit"
            ),
            correctAnswerIndex = 1,
            explanation = "The Basic Speed Law states that you may never drive faster than is safe for current conditions, regardless of the posted speed limit."
        ),
        QuizQuestion(
            id = 2,
            question = "You are approaching a railroad crossing with no warning devices and can't see 400 feet down the tracks in one direction. The speed limit is:",
            options = listOf("15 mph", "20 mph", "25 mph"),
            correctAnswerIndex = 0,
            explanation = "The speed limit is 15 mph within 100 feet of a railroad crossing where you cannot see the tracks for 400 feet in both directions."
        ),
        QuizQuestion(
            id = 3,
            question = "When parking your vehicle parallel to the curb on a level street:",
            options = listOf(
                "Your front wheels must be turned toward the street",
                "Your wheels must be within 18 inches of the curb",
                "One of your rear wheels must touch the curb"
            ),
            correctAnswerIndex = 1,
            explanation = "For parallel parking, your wheels must be parallel to and within 18 inches of the curb."
        ),
        QuizQuestion(
            id = 4,
            question = "When you are merging onto the freeway, you should be driving:",
            options = listOf(
                "At or near the same speed as the traffic on the freeway",
                "5 to 10 mph slower than the traffic on the freeway",
                "The posted speed limit for traffic on the freeway"
            ),
            correctAnswerIndex = 0,
            explanation = "Enter the freeway at or near the speed of traffic. Do not stop before merging unless absolutely necessary."
        ),
        QuizQuestion(
            id = 5,
            question = "When driving in fog, you should use your:",
            options = listOf("Fog lights only", "High beams", "Low beams"),
            correctAnswerIndex = 2,
            explanation = "Use your low-beam headlights in fog because high beams will reflect back and cause glare."
        ),
        QuizQuestion(
            id = 6,
            question = "A white painted curb means:",
            options = listOf(
                "Loading zone for freight or passengers",
                "Loading zone for passengers or mail only",
                "Loading zone for freight only"
            ),
            correctAnswerIndex = 1,
            explanation = "White curbs are for stopping only long enough to pick up or drop off passengers or mail."
        ),
        QuizQuestion(
            id = 7,
            question = "A school bus is stopped on the other side of a multilane highway with a physical barrier. You must:",
            options = listOf(
                "Stop, then proceed when you think it's safe",
                "Stop until the red lights stop flashing",
                "You do not need to stop"
            ),
            correctAnswerIndex = 2,
            explanation = "If the school bus is on the other side of a divided or multilane highway (two or more lanes in each direction) with a barrier, you do not need to stop."
        ),
        QuizQuestion(
            id = 8,
            question = "You just sold your vehicle. You must notify the DMV within ___ days.",
            options = listOf("5", "10", "15"),
            correctAnswerIndex = 0,
            explanation = "You must notify the DMV within 5 days of selling or transferring a vehicle."
        ),
        QuizQuestion(
            id = 9,
            question = "To avoid tailgating, one should follow the ___ rule.",
            options = listOf("Two-second", "Three-second", "Four-second"),
            correctAnswerIndex = 1,
            explanation = "Use the 'three-second rule' to avoid tailgating and ensure a safe following distance."
        ),
        QuizQuestion(
            id = 10,
            question = "You are driving on a freeway posted for 65 MPH. Most of the other vehicles are driving 70 MPH or faster. You may legally drive:",
            options = listOf(
                "70 mph or faster to keep up with the speed of traffic",
                "Between 65 mph and 70 mph",
                "No faster than 65 mph"
            ),
            correctAnswerIndex = 2,
            explanation = "You may never legally drive faster than the posted speed limit, even if other vehicles are going faster."
        )
    )

    init {
        loadQuestions()
    }

    private fun loadQuestions() {
        _questions.value = allQuestions.shuffled().take(5)
        _currentQuestionIndex.value = 0
        _score.value = 0
        _isQuizFinished.value = false
        _quizResult.value = null
        _hasPassed.value = false
    }

    fun submitAnswer(answerIndex: Int) {
        val currentQuestions = _questions.value
        if (_currentQuestionIndex.value < currentQuestions.size) {
            if (answerIndex == currentQuestions[_currentQuestionIndex.value].correctAnswerIndex) {
                _score.value += 1
            }

            if (_currentQuestionIndex.value + 1 < currentQuestions.size) {
                _currentQuestionIndex.value += 1
            } else {
                finishQuiz()
            }
        }
    }

    private fun finishQuiz() {
        val total = _questions.value.size
        val finalScore = _score.value
        val percentage = (finalScore.toFloat() / total) * 100
        
        _quizResult.value = QuizResult(
            score = finalScore,
            totalQuestions = total,
            percentage = percentage
        )
        _hasPassed.value = percentage >= 80
        _isQuizFinished.value = true
    }

    fun restartQuiz() {
        loadQuestions()
    }
}
