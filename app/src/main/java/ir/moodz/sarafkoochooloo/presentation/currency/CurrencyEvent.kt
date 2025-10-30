package ir.moodz.sarafkoochooloo.presentation.currency

import ir.moodz.sarafkoochooloo.domain.util.UiText

sealed interface CurrencyEvent {
    data class Error(val message: UiText) : CurrencyEvent
}