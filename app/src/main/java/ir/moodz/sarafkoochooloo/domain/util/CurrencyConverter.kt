package ir.moodz.sarafkoochooloo.domain.util

import java.math.BigDecimal
import java.math.RoundingMode

object CurrencyConverter {
    fun calculate(amount: Long, startingRate: Long, targetRate: Long): Long? {
        if (targetRate <= 0L) return null

        val result = BigDecimal.valueOf(startingRate)
            .multiply(BigDecimal.valueOf(amount))
            .divide(BigDecimal.valueOf(targetRate), 0, RoundingMode.HALF_UP)

        return runCatching { result.longValueExact() }
            .getOrNull()
            ?.takeIf { it > 0 }
    }
}