package ir.moodz.sarafkoochooloo.presentation.currency.model

import ir.moodz.sarafkoochooloo.domain.model.currency.Currency

fun Currency.asUi(): CurrencyUi{
    return CurrencyUi(
        info = info,
        price = price,
        date = date
    )
}
