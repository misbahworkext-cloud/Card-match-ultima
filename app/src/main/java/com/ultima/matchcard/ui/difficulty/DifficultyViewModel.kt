package com.ultima.matchcard.ui.difficulty

import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ultima.matchcard.UltimaApplication
import com.ultima.matchcard.core.model.Difficulty
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Holds the difficulty selection UI state and persists the choice.
 * The screen observes this ViewModel; it never touches storage itself.
 */
class DifficultyViewModel(application: android.app.Application) : AndroidViewModel(application) {

    private val app = application as UltimaApplication

    private val _selected = MutableStateFlow<Difficulty?>(null)
    val selected: StateFlow<Difficulty?> = _selected

    fun select(difficulty: Difficulty) {
        _selected.value = difficulty
    }

    /** Saves the choice, then tells the screen to move on. */
    fun confirm(onConfirmed: () -> Unit) {
        val chosen = _selected.value ?: return
        viewModelScope.launch {
            app.profileRepository.setDifficulty(chosen)
            app.settingsRepository.setOnboardingComplete(true)
            onConfirmed()
        }
    }
}
