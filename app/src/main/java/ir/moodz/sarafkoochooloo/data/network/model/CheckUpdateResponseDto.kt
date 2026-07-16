package ir.moodz.sarafkoochooloo.data.network.model

import kotlinx.serialization.Serializable

@Serializable
data class CheckUpdateResponseDto(
    val isUpdateNeeded: Boolean,
    val updateUrl: String
)
