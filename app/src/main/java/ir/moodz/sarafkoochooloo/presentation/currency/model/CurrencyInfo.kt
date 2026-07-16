package ir.moodz.sarafkoochooloo.presentation.currency.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import ir.moodz.sarafkoochooloo.R
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyType

@Immutable
enum class CurrencyInfo(
    @StringRes val stringResId: Int,
    @DrawableRes val iconResId: Int? = null,
    val type: CurrencyType,
    val id: Int
) {

    TOMAN(
        stringResId = R.string.toman_currency,
        type = CurrencyType.CURRENCY,
        id = 0
    ),

    USD(
        stringResId = R.string.usd,
        iconResId = R.drawable.ic_usa,
        type = CurrencyType.CURRENCY,
        id = 1
    ),

    EUR(
        stringResId = R.string.eur,
        iconResId = R.drawable.ic_eu,
        type = CurrencyType.CURRENCY,
        id = 2
    ),

    GBP(
        stringResId = R.string.gbp,
        iconResId = R.drawable.ic_england,
        type = CurrencyType.CURRENCY,
        id = 3
    ),

    AZN(
        stringResId = R.string.azn,
        type = CurrencyType.CURRENCY,
        id = 4
    ),

    RUB(
        stringResId = R.string.rub,
        type = CurrencyType.CURRENCY,
        id = 5
    ),

    THB(
        stringResId = R.string.thb,
        type = CurrencyType.CURRENCY,
        id = 6
    ),

    MYR(
        stringResId = R.string.myr,
        type = CurrencyType.CURRENCY,
        id = 7
    ),

    HKD(
        stringResId = R.string.hkd,
        type = CurrencyType.CURRENCY,
        id = 8
    ),

    SGD(
        stringResId = R.string.sgd,
        type = CurrencyType.CURRENCY,
        id = 9
    ),

    PKR(
        stringResId = R.string.pkr,
        type = CurrencyType.CURRENCY,
        id = 10
    ),

    INR(
        stringResId = R.string.inr,
        type = CurrencyType.CURRENCY,
        id = 11
    ),

    SYP(
        stringResId = R.string.syp,
        type = CurrencyType.CURRENCY,
        id = 12
    ),

    BHD(
        stringResId = R.string.bhd,
        type = CurrencyType.CURRENCY,
        id = 13
    ),

    IQD(
        stringResId = R.string.iqd,
        type = CurrencyType.CURRENCY,
        id = 14
    ),

    OMR(
        stringResId = R.string.omr,
        type = CurrencyType.CURRENCY,
        id = 15
    ),

    QAR(
        stringResId = R.string.qar,
        type = CurrencyType.CURRENCY,
        id = 16
    ),

    SAR(
        stringResId = R.string.sar,
        type = CurrencyType.CURRENCY,
        id = 17
    ),

    KWD(
        stringResId = R.string.kwd,
        type = CurrencyType.CURRENCY,
        id = 18
    ),

    NOK(
        stringResId = R.string.nok,
        type = CurrencyType.CURRENCY,
        id = 19
    ),

    DKK(
        stringResId = R.string.dkk,
        type = CurrencyType.CURRENCY,
        id = 20
    ),

    SEK(
        stringResId = R.string.sek,
        type = CurrencyType.CURRENCY,
        id = 21
    ),

    AFN(
        stringResId = R.string.afn,
        type = CurrencyType.CURRENCY,
        id = 22
    ),

    NZD(
        stringResId = R.string.nzd,
        type = CurrencyType.CURRENCY,
        id = 23
    ),

    AUD(
        stringResId = R.string.aud,
        type = CurrencyType.CURRENCY,
        id = 24
    ),

    ONE_GRAM_COIN(
        stringResId = R.string.gerami,
        iconResId = R.drawable.ic_coin,
        type = CurrencyType.COMMODITY,
        id = 25
    ),

    CAD(
        stringResId = R.string.cad,
        type = CurrencyType.CURRENCY,
        id = 26
    ),

    QUARTER_COIN(
        stringResId = R.string.rob,
        iconResId = R.drawable.ic_coin,
        type = CurrencyType.COMMODITY,
        id = 27
    ),

    JPY(
        stringResId = R.string.jpy,
        type = CurrencyType.CURRENCY,
        id = 28
    ),

    HALF_COIN(
        stringResId = R.string.nim,
        iconResId = R.drawable.ic_coin,
        type = CurrencyType.COMMODITY,
        id = 29
    ),

    CNY(
        stringResId = R.string.cny,
        type = CurrencyType.CURRENCY,
        id = 30
    ),

    EMAMI_COIN(
        stringResId = R.string.sekee_emami,
        iconResId = R.drawable.ic_coin,
        type = CurrencyType.COMMODITY,
        id = 31
    ),

    CHF(
        stringResId = R.string.frank_swiss,
        type = CurrencyType.CURRENCY,
        id = 32
    ),

    BAHAR_AZADI_COIN(
        stringResId = R.string.seke_bahar,
        iconResId = R.drawable.ic_coin,
        type = CurrencyType.COMMODITY,
        id = 33
    ),

    TRY(
        stringResId = R.string.try_turkey,
        type = CurrencyType.CURRENCY,
        id = 34
    ),

    GOLD_OUNCE(
        stringResId = R.string.ons,
        iconResId = R.drawable.ic_gold,
        type = CurrencyType.COMMODITY,
        id = 35
    ),

    AED(
        stringResId = R.string.aed,
        type = CurrencyType.CURRENCY,
        id = 36
    ),

    GOLD_18K(
        stringResId = R.string.gerami_18,
        iconResId = R.drawable.ic_gold,
        type = CurrencyType.COMMODITY,
        id = 37
    ),

    TMT(
        stringResId = R.string.turk_manat,
        type = CurrencyType.CURRENCY,
        id = 38
    ),

    GOLD_MESGHAL(
        stringResId = R.string.mesghal,
        iconResId = R.drawable.ic_gold,
        type = CurrencyType.COMMODITY,
        id = 39
    ),

    GOLD_24K(
        stringResId = R.string.gerami_24,
        iconResId = R.drawable.ic_gold,
        type = CurrencyType.COMMODITY,
        id = 40
    ),

    AMD(
        stringResId = R.string.amd,
        type = CurrencyType.CURRENCY,
        id = 41
    ),

    SECOND_HAND_GOLD(
        stringResId = R.string.second_hand_gold,
        iconResId = R.drawable.ic_gold,
        type = CurrencyType.COMMODITY,
        id = 42
    ),

    SILVER_999(
        stringResId = R.string.silver_999,
        iconResId = R.drawable.ic_gold,
        type = CurrencyType.COMMODITY,
        id = 43
    );


    companion object {

        private val byId = entries.associateBy { it.id }

        private val byTitle = entries.associateBy { it.name }

        fun fromId(id: Int): CurrencyInfo =
            byId[id] ?: USD

        fun fromTitle(title: String): CurrencyInfo =
            byTitle[title.uppercase()] ?: USD
    }
}