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
import io.github.jan.supabase.postgrest.query.filter.FilterOperator
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import java.time.OffsetDateTime
import kotlin.math.ceil
import kotlin.time.Duration.Companion.milliseconds

class DuelViewModel(savedStateHandle: SavedStateHandle): ViewModel() {
    val duelId: String = checkNotNull(savedStateHandle["duelId"])
    val myId: String? = supabase.auth.currentUserOrNull()?.id
    val category = MutableStateFlow("")
    val players = MutableStateFlow<List<Player>>(emptyList())
    val questions = MutableStateFlow<List<Question>>(emptyList())
    val currentQuestionIndex = MutableStateFlow(0)
    val selectedAnswer = MutableStateFlow<String>("")
    val answered = MutableStateFlow(false)
    val finished = MutableStateFlow(false)
    val secondsLeft = MutableStateFlow(30)
    private var channel: RealtimeChannel? = null
    private var questionStartedAt: Instant? = null
    private var timerJob: Job? = null

    private val QUESTION_SECONDS = 30


    init {
        loadStatic()
        loadState()
        subscribeRealtime()
    }

    fun loadState() {
        viewModelScope.launch {
            try {
                val duel = DuelRepository.getDuel(duelId)
                players.value = DuelRepository.getDuelPlayers(duelId)

                if (duel.currentQuestionIndex != currentQuestionIndex.value) {
                    selectedAnswer.value = ""
                    answered.value = false
                }
                currentQuestionIndex.value = duel.currentQuestionIndex
                finished.value = duel.status == "finished"

                if(finished.value){
                    timerJob?.cancel()
                    return@launch
                }

                //timer stsrten
                val started = duel.currentQuestionStartedAt?.let {
                    OffsetDateTime.parse(it).toInstant()
                }

                if(started != null && started != questionStartedAt){
                    questionStartedAt = started
                    startTimer(started, duel.currentQuestionIndex)
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("DuelViewModel", "Laden fehlgeschlagen", e)
            }
        }
    }

    //brauchern wir nur einmal
    fun loadStatic() {
        viewModelScope.launch {
            try {
                val duel = DuelRepository.getDuel(duelId)
                category.value = CategoryRepository.getCategory(duel.categoryId).name
                questions.value = DuelRepository.getDuelQuestions(duelId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("DuelViewModel", " Statische Datn Laden fehlgeschlagen", e)
            }
        }
    }

    private fun startTimer(startedAt: Instant, questionIndex: Int) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                val elapsedMs = Duration.between(startedAt, Instant.now()).toMillis()
                val left = ceil((QUESTION_SECONDS * 1000 - elapsedMs) / 1000.0)
                    .toInt()
                    .coerceIn(0, QUESTION_SECONDS)
                secondsLeft.value = left
                if (left <= 0) break
                delay(250.milliseconds)
            }


            while (true) {
                try {
                    DuelRepository.advanceIfTimeout(duelId, questionIndex)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e("DuelViewModel", "advanceIfTimeout fehlgeschlagen", e)
                }
                delay(2000.milliseconds)
            }
        }
    }


    fun submitAnswer() {
        val answerId = selectedAnswer.value
        if (answerId.isEmpty() || answered.value) return

        answered.value = true
        viewModelScope.launch {
            try {
                DuelRepository.submitAnswer(duelId, answerId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("DuelViewModel", "Antwort senden fehlgeschlagen", e)
                answered.value = false
            }
        }
    }

    private fun subscribeRealtime() {
        viewModelScope.launch {
            try {
                val ch = supabase.channel("duel:$duelId:game")
                channel = ch

                val playerUpdates = ch.postgresChangeFlow<PostgresAction.Update>(schema = "public") {
                    table = "duel_players"
                    filter("duel_id", FilterOperator.EQ, duelId)
                }
                val duelUpdates = ch.postgresChangeFlow<PostgresAction.Update>(schema = "public") {
                    table = "duels"
                    filter("id", FilterOperator.EQ, duelId)
                }

                playerUpdates.onEach { loadState() }.launchIn(viewModelScope)
                duelUpdates.onEach { loadState() }.launchIn(viewModelScope)

                ch.subscribe(blockUntilSubscribed = true)
                loadState()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("DuelViewModel", "Realtime fehlgeschlagen", e)
            }
        }
    }

    override fun onCleared() {
        val ch = channel ?: return
        CoroutineScope(Dispatchers.IO).launch {
            try {
                ch.unsubscribe()
                supabase.realtime.removeChannel(ch)
            } catch (_: Exception) { }
        }
    }
}
