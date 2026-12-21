package de.thm.mni.quizarena.duel

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.thm.mni.quizarena.data.category.CategoryRepository
import de.thm.mni.quizarena.data.duel.DuelRepository
import de.thm.mni.quizarena.data.duel.Player
import de.thm.mni.quizarena.data.duel.Question
import de.thm.mni.quizarena.data.supabase
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class DuelViewModel(savedStateHandle: SavedStateHandle): ViewModel() {
    val duelId: String = checkNotNull(savedStateHandle["duelId"])
    val myId: String? = supabase.auth.currentUserOrNull()?.id
    val category = MutableStateFlow("")
    val players = MutableStateFlow<List<Player>>(emptyList())
    val questions = MutableStateFlow<List<Question>>(emptyList())
    val currentQuestionIndex = MutableStateFlow(0)
    val selectedAnswer = MutableStateFlow<String>("") // UUID der ausgewählten Antwort

    init {
        loadState()
    }

    fun loadState() {
        viewModelScope.launch {
            try {
                val duel = DuelRepository.getDuel(duelId)
                category.value = CategoryRepository.getCategory(duel.categoryId).name
                players.value = DuelRepository.getDuelPlayers(duelId)
                questions.value = DuelRepository.getDuelQuestions(duelId)
                currentQuestionIndex.value = duel.currentQuestionIndex
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("DuelViewModel", "Laden fehlgeschlagen", e)
            }
        }
    }

    fun submitAnswer(onDuelFinished: () -> Unit) {
        viewModelScope.launch {
            // Hier noch Antwort an Backend schicken

            if (currentQuestionIndex.value < questions.value.size - 1 && selectedAnswer.value != "") {
                currentQuestionIndex.value++ // Das muss im Backend passieren
                selectedAnswer.value = ""
            } else if (selectedAnswer.value != "") {
                onDuelFinished()
            }
        }
    }
}
