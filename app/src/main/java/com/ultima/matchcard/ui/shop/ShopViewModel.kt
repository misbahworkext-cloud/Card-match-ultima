package com.ultima.matchcard.ui.shop

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ultima.matchcard.UltimaApplication
import com.ultima.matchcard.core.model.PowerUp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ShopUiState(
    val coins: Int = 0,
    val quantities: Map<String, Int> = emptyMap()
)

/** Shop logic: show prices/stock and buy power-ups with validation. */
class ShopViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as UltimaApplication

    val uiState: StateFlow<ShopUiState> =
        combine(app.profileRepository.profile, app.powerupRepository.inventory) { profile, inventory ->
            ShopUiState(coins = profile.coins, quantities = inventory)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ShopUiState())

    /** Result message for the snackbar: success or the exact reason it failed. */
    val message = MutableStateFlow<String?>(null)

    fun buy(powerUp: PowerUp) {
        viewModelScope.launch {
            val ok = app.powerupRepository.purchase(powerUp)
            message.value = if (ok) {
                // A purchase can complete an achievement (First Purchase,
                // Big Spender); check the badges now.
                val unlockedNow = app.achievementRepository.checkAll()
                if (unlockedNow > 0) {
                    "${powerUp.displayName} bought! New achievement unlocked! 🎉"
                } else {
                    "${powerUp.displayName} bought!"
                }
            } else {
                "Not enough coins for ${powerUp.displayName} (${powerUp.price} needed)."
            }
        }
    }

    fun consumeMessage() {
        message.value = null
    }
}
