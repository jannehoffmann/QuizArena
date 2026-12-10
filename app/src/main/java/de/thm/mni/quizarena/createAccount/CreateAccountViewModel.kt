package de.thm.mni.quizarena.createAccount

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.thm.mni.quizarena.R
import de.thm.mni.quizarena.data.AuthRepository
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class CreateAccountViewModel : ViewModel() {
    val email = MutableStateFlow("")
    val userName = MutableStateFlow("")
    val password = MutableStateFlow("")
    val isLoading = MutableStateFlow(false)
    val isSuccess = MutableStateFlow(false)
    val errorRes = MutableStateFlow<Int?>(null)

    fun createAccount() {
        if (isLoading.value) return
        isLoading.value = true
        errorRes.value = null
        viewModelScope.launch {
            try {
                AuthRepository.register(email.value.trim(), userName.value.trim(), password.value)
                isSuccess.value = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("CreateAccount", "Registrierung fehlgeschlagen", e)
                errorRes.value = R.string.create_account_error
            } finally {
                isLoading.value = false
            }
        }
    }
}