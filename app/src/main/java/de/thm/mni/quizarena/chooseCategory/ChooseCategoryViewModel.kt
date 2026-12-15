package de.thm.mni.quizarena.chooseCategory

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.thm.mni.quizarena.data.category.Category
import de.thm.mni.quizarena.data.category.CategoryRepository
import de.thm.mni.quizarena.data.duel.DuelRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface CategoriesUiState {
    data object Loading : CategoriesUiState
    data class Loaded(val categories: List<Category>) : CategoriesUiState
    data object Error : CategoriesUiState
}

sealed interface CreateDuelUiState {
    data object Idle : CreateDuelUiState
    data object Creating : CreateDuelUiState
    data class Created(val roomCode: String) : CreateDuelUiState
    data object Error : CreateDuelUiState
}

class ChooseCategoryViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<CategoriesUiState>(CategoriesUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private val _createDuelState = MutableStateFlow<CreateDuelUiState>(CreateDuelUiState.Idle)
    val createDuelState = _createDuelState.asStateFlow()

    init {
        loadCategories()
    }

    fun retry() {
        if (_uiState.value == CategoriesUiState.Error) {
            loadCategories()
        }
    }

    fun createDuel(categoryId: String) {
        val state = _createDuelState.value
        if (state == CreateDuelUiState.Creating || state is CreateDuelUiState.Created) return

        _createDuelState.value = CreateDuelUiState.Creating
        viewModelScope.launch {
            try {
                val duel = DuelRepository.createDuel(categoryId)
                _createDuelState.value = CreateDuelUiState.Created(duel.code)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ChooseCategory", "Duell konnte nicht erstellt werden", e)
                _createDuelState.value = CreateDuelUiState.Error
            }
        }
    }

    fun onDuelCreatedHandled() {
        _createDuelState.value = CreateDuelUiState.Idle
    }

    private fun loadCategories() {
        _uiState.value = CategoriesUiState.Loading
        viewModelScope.launch {
            try {
                _uiState.value = CategoriesUiState.Loaded(CategoryRepository.getCategories())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ChooseCategory", "Kategorien konnten nicht geladen werden", e)
                _uiState.value = CategoriesUiState.Error
            }
        }
    }
}
