package ir.moodz.sarafkoochooloo.domain.model.currency


data class Currency(
    val info: CurrencyInfo,
    val price: Long,
    val date: String
)