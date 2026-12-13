package ir.moodz.sarafkoochooloo.presentation.currency.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import ir.moodz.sarafkoochooloo.R
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo.*

val CurrencyInfo.stringResId: Int
    @StringRes get() = when (this) {
        TOMAN -> R.string.toman_currency
        USD -> R.string.usd
        EUR -> R.string.eur
        GBP -> R.string.gbp
        AZN -> R.string.azn
        RUB -> R.string.rub
        THB -> R.string.thb
        MYR -> R.string.myr
        HKD -> R.string.hkd
        SGD -> R.string.sgd
        PKR -> R.string.pkr
        INR -> R.string.inr
        SYP -> R.string.syp
        BHD -> R.string.bhd
        IQD -> R.string.iqd
        OMR -> R.string.omr
        QAR -> R.string.qar
        SAR -> R.string.sar
        KWD -> R.string.kwd
        NOK -> R.string.nok
        DKK -> R.string.dkk
        SEK -> R.string.sek
        AFN -> R.string.afn
        NZD -> R.string.nzd
        AUD -> R.string.aud
        ONE_GRAM_COIN -> R.string.gerami
        CAD -> R.string.cad
        QUARTER_COIN -> R.string.rob
        JPY -> R.string.jpy
        HALF_COIN -> R.string.nim
        CNY -> R.string.cny
        EMAMI_COIN -> R.string.sekee_emami
        CHF -> R.string.frank_swiss
        BAHAR_AZADI_COIN -> R.string.seke_bahar
        TRY -> R.string.try_turkey
        GOLD_OUNCE -> R.string.ons
        AED -> R.string.aed
        GOLD_18K -> R.string.gerami_18
        TMT -> R.string.turk_manat
        GOLD_MESGHAL -> R.string.mesghal
        GOLD_24K -> R.string.gerami_24
        AMD -> R.string.amd
        SECOND_HAND_GOLD -> R.string.second_hand_gold
        SILVER_999 -> R.string.silver_999
    }

val CurrencyInfo.iconResId: Int?
    @DrawableRes get() = when (this) {
        USD -> R.drawable.ic_usa
        EUR -> R.drawable.ic_eu
        GBP -> R.drawable.ic_england
        ONE_GRAM_COIN, QUARTER_COIN, HALF_COIN, EMAMI_COIN, BAHAR_AZADI_COIN -> R.drawable.ic_coin
        GOLD_OUNCE, GOLD_18K, GOLD_MESGHAL, GOLD_24K, SECOND_HAND_GOLD, SILVER_999 -> R.drawable.ic_gold
        else -> null
    }