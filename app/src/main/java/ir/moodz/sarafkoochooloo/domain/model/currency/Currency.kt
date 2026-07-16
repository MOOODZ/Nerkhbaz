package ir.moodz.sarafkoochooloo.domain.model.currency

import ir.moodz.sarafkoochooloo.presentation.currency.model.CurrencyInfo


data class Currency(
    val info: CurrencyInfo,
    val price: Long,
    val date: String
)