package de.thm.mni.quizarena.duelCreated

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.thm.mni.quizarena.data.duel.DuelRepository
import de.thm.mni.quizarena.data.duel.Player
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
import kotlin.time.Duration.Companion.milliseconds


class DuelCreatedViewModel(savedStateHandle: SavedStateHandle): ViewModel() {
    private val duelId: String = checkNotNull(savedStateHandle["duelId"])
    val myId: String? = supabase.auth.currentUserOrNull()?.id

    val code = MutableStateFlow("")
    val players = MutableStateFlow<List<Player>>(emptyList())
    val countdown = MutableStateFlow<Int?>(null)
    val startGame = MutableStateFlow(false)
    private var countdownJob: Job? = null
    private var channel: RealtimeChannel? = null

    init {
        loadState()
        subscribeRealtime()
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

    private fun subscribeRealtime() {
        viewModelScope.launch {
            try {
                val ch = supabase.channel("duel:$duelId")
                channel = ch

                val playerInserts = ch.postgresChangeFlow<PostgresAction.Insert>(schema = "public") {
                    table = "duel_players"
                    filter("duel_id", FilterOperator.EQ, duelId)
                }
                val duelUpdates = ch.postgresChangeFlow<PostgresAction.Update>(schema = "public") {
                    table = "duels"
                    filter("id", FilterOperator.EQ, duelId)
                }

                playerInserts.onEach { loadState() }.launchIn(viewModelScope)
                duelUpdates.onEach { loadState() }.launchIn(viewModelScope)

                ch.subscribe(blockUntilSubscribed = true)
                loadState() // verpasste Änderungen zwischen Laden und Abo nachholen
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("DuelCreated", "Realtime fehlgeschlagen", e)
            }
        }
    }

    override fun onCleared() {
        val ch = channel ?: return
        // viewModelScope ist hier schon beendet, deshalb eigener Scope
        CoroutineScope(Dispatchers.IO).launch {
            try {
                ch.unsubscribe()
                supabase.realtime.removeChannel(ch)
            } catch (_: Exception) { }
        }
    }

}