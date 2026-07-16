package ir.moodz.sarafkoochooloo.domain.mapper

import ir.moodz.sarafkoochooloo.data.local.entity.CurrencyEntity
import ir.moodz.sarafkoochooloo.data.network.model.PriceDto
import ir.moodz.sarafkoochooloo.domain.model.currency.Currency
import ir.moodz.sarafkoochooloo.presentation.currency.model.CurrencyInfo

fun PriceDto.toCurrency() : Currency {
    return Currency(
        info = CurrencyInfo.fromTitle(symbol),
        price = price.dropLast(1).toLong(),
        date = runCatching{ DateMapper.mapInstantToJalaliDate(createAt) }
            .getOrDefault("")
    )
}

fun Currency.toCurrencyEntity() : CurrencyEntity {
    return CurrencyEntity(
        id = info.id,
        title = info.name,
        currentPrice = price,
        updatedTime = runCatching{ DateMapper.mapJalaliDateToInstantString(date) }
            .getOrDefault(""),
        type = info.type
    )
}

fun CurrencyEntity.toCurrency() : Currency {
    return Currency(
        info = CurrencyInfo.fromTitle(title),
        price = currentPrice,
        date = runCatching{ DateMapper.mapInstantToJalaliDate(updatedTime) }
            .getOrDefault("")
    )
}

