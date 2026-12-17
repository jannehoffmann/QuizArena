package de.thm.mni.quizarena.duelCreated

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.thm.mni.quizarena.data.duel.DuelRepository
import de.thm.mni.quizarena.data.duel.Player
import de.thm.mni.quizarena.data.supabase
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds


class DuelCreatedViewModel(savedStateHandle: SavedStateHandle): ViewModel() {
    private val duelId: String = checkNotNull(savedStateHandle["duelId"])
    val myId: String? = supabase.auth.currentUserOrNull()?.id

    val code = MutableStateFlow("")
    val players = MutableStateFlow<List<Player>>(emptyList())
    val countdown = MutableStateFlow<Int?>(null)
    val startGame = MutableStateFlow(false)
    private var countdownJob: Job? = null

    init {
        loadState()
        Log.d("DuelCreated", "loadState duelId=$duelId")
        viewModelScope.launch {
            while (true) {
                delay(2000.milliseconds)
                loadState()
            }
        }
    }

    fun loadState() {
        viewModelScope.launch {
            try {
                val duel = DuelRepository.getDuel(duelId)
                code.value = duel.code
                players.value = DuelRepository.getDuelPlayers(duelId)
                if (duel.status == "running") startCountdown()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("DuelCreated", "Laden fehlgeschlagen", e)
            }
        }
    }

    private fun startCountdown() {
        if (countdownJob != null) return
        countdownJob = viewModelScope.launch {
            for (s in 3 downTo 1) {
                countdown.value = s
                delay(1000.milliseconds)
            }
            countdown.value = null
            startGame.value = true
        }
    }

}