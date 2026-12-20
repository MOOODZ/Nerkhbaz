package ir.moodz.sarafkoochooloo.presentation.currency.model

import androidx.compose.runtime.Stable
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo

@Stable
data class CurrencyUi(
    val info: CurrencyInfo,
    val price: Long,
    val date: String
)