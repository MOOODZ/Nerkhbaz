package ir.moodz.sarafkoochooloo.data.mapper

import ir.moodz.sarafkoochooloo.data.local.entity.CurrencyEntity
import ir.moodz.sarafkoochooloo.data.network.model.PriceDto
import ir.moodz.sarafkoochooloo.domain.mapper.DateMapper
import ir.moodz.sarafkoochooloo.domain.model.currency.Currency
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo

fun PriceDto.toCurrencyOrNull(): Currency? {
    val info = CurrencyInfo.fromTitle(symbol) ?: return null
    val parsedPrice = price.dropLast(1).toLongOrNull() ?: return null
    return Currency(
        info = info,
        price = parsedPrice,
        date = runCatching { DateMapper.mapInstantToJalaliDate(createAt) }.getOrDefault("")
    )
}

fun Currency.toCurrencyEntity(): CurrencyEntity = CurrencyEntity(
    id = info.id,
    title = info.name,
    currentPrice = price,
    updatedTime = runCatching { DateMapper.mapJalaliDateToInstantString(date) }.getOrDefault(""),
    type = info.type
)

fun CurrencyEntity.toCurrencyOrNull(): Currency? {
    val info = CurrencyInfo.fromTitle(title) ?: return null
    return Currency(
        info = info,
        price = currentPrice,
        date = runCatching { DateMapper.mapInstantToJalaliDate(updatedTime) }.getOrDefault("")
    )
}