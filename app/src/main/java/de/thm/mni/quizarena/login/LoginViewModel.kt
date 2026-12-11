package de.thm.mni.quizarena.login

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.thm.mni.quizarena.R
import de.thm.mni.quizarena.data.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class LoginViewModel: ViewModel() {
    val email = MutableStateFlow("")
    val password = MutableStateFlow("")
    val isLoading = MutableStateFlow(false)
    val isSuccess = MutableStateFlow(false)
    val errorRes = MutableStateFlow<Int?>(null)

    fun loginAccount(){
        if (isLoading.value) return
        isLoading.value = true
        errorRes.value = null
        viewModelScope.launch {
            try {
                AuthRepository.login(email.value.trim(), password.value)
                isSuccess.value = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Login", "Login fehlgeschlagen", e)
                errorRes.value = R.string.login_account_error
            } finally {
                isLoading.value = false
            }
        }
    }

}