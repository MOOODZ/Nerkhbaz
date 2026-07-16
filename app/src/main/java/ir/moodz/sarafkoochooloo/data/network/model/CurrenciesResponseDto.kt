package ir.moodz.sarafkoochooloo.data.network.model

import kotlinx.serialization.Serializable

@Serializable
data class PriceDto(
    val symbol: String,
    val price: String,
    val createAt: String
)