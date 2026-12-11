package de.thm.mni.quizarena.account

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.thm.mni.quizarena.data.AuthRepository
import de.thm.mni.quizarena.data.ProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class AccountViewModel : ViewModel() {
    val email = MutableStateFlow(ProfileRepository.currentEmail() ?: "")
    val isLoggedOut = MutableStateFlow(false)


    fun logout() {
        viewModelScope.launch {
            try {
                AuthRepository.logout()
                isLoggedOut.value = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Account", "Logout fehlgeschlagen", e)
            }
        }
    }
}