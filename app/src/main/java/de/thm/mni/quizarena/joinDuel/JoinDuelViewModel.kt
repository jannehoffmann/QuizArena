package de.thm.mni.quizarena.joinDuel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.thm.mni.quizarena.R
import de.thm.mni.quizarena.data.duel.DuelRepository
import io.github.jan.supabase.postgrest.exception.PostgrestRestException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class JoinDuelViewModel: ViewModel() {
    val duelCode = MutableStateFlow("")
    val isLoading = MutableStateFlow(false)
    val joinedDuelId = MutableStateFlow<String?>(null)
    val errorRes = MutableStateFlow<Int?>(null)

    fun onCodeChange(code: String){
        //hier am end noch längenüberprüfung
        duelCode.value = code.uppercase()
            .filter { it in 'A'..'Z' || it in '0'..'9' }
            .take(4)
        errorRes.value = null
    }

    fun joinDuel(){
        if(isLoading.value) return
        if(duelCode.value.length != 4){
            errorRes.value = R.string.join_error_invalid_code
            return
        }
        isLoading.value = true
        errorRes.value = null
        viewModelScope.launch {
            try {
                val duel = DuelRepository.joinDuel(duelCode.value)
                joinedDuelId.value = duel.id
            } catch (e: CancellationException) {
                throw e
            } catch (e: PostgrestRestException) {
                Log.e("JoinDuel", "Beitritt fehlgeschlagen", e)
                errorRes.value = when {
                    e.message?.contains("duel_not_found") == true -> R.string.join_error_not_found
                    e.message?.contains("duel_started") == true -> R.string.join_error_started
                    e.message?.contains("duel_full") == true -> R.string.join_error_full
                    else -> R.string.join_error_generic
                }
            } catch (e: Exception) {
                Log.e("JoinDuel", "Beitritt fehlgeschlagen", e)
                errorRes.value = R.string.join_error_generic
            } finally {
                isLoading.value = false
            }
        }
    }
}