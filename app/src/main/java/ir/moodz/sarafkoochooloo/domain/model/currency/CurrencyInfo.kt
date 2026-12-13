package ir.moodz.sarafkoochooloo.domain.model.currency

import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyType.COMMODITY
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyType.CURRENCY

enum class CurrencyInfo(val id: Int, val type: CurrencyType) {
    TOMAN(0, CURRENCY), USD(1, CURRENCY), EUR(2, CURRENCY), GBP(3, CURRENCY),
    AZN(4, CURRENCY), RUB(5, CURRENCY), THB(6, CURRENCY), MYR(7, CURRENCY),
    HKD(8, CURRENCY), SGD(9, CURRENCY), PKR(10, CURRENCY), INR(11, CURRENCY),
    SYP(12, CURRENCY), BHD(13, CURRENCY), IQD(14, CURRENCY), OMR(15, CURRENCY),
    QAR(16, CURRENCY), SAR(17, CURRENCY), KWD(18, CURRENCY), NOK(19, CURRENCY),
    DKK(20, CURRENCY), SEK(21, CURRENCY), AFN(22, CURRENCY), NZD(23, CURRENCY),
    AUD(24, CURRENCY), ONE_GRAM_COIN(25, COMMODITY), CAD(26, CURRENCY),
    QUARTER_COIN(27, COMMODITY), JPY(28, CURRENCY), HALF_COIN(29, COMMODITY),
    CNY(30, CURRENCY), EMAMI_COIN(31, COMMODITY), CHF(32, CURRENCY),
    BAHAR_AZADI_COIN(33, COMMODITY), TRY(34, CURRENCY), GOLD_OUNCE(35, COMMODITY),
    AED(36, CURRENCY), GOLD_18K(37, COMMODITY), TMT(38, CURRENCY),
    GOLD_MESGHAL(39, COMMODITY), GOLD_24K(40, COMMODITY), AMD(41, CURRENCY),
    SECOND_HAND_GOLD(42, COMMODITY), SILVER_999(43, COMMODITY);

    companion object {
        private val byId = entries.associateBy { it.id }
        private val byTitle = entries.associateBy { it.name }

        fun fromId(id: Int): CurrencyInfo = byId[id] ?: USD
        fun fromTitle(title: String): CurrencyInfo? = byTitle[title.uppercase()]
    }
}