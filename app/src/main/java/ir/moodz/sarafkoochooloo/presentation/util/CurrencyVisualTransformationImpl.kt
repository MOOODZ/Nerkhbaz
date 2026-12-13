package ir.moodz.sarafkoochooloo.presentation.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

private object CurrencyVisualTransformationImpl : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val originalText = text.text.trim()
        if (originalText.isEmpty() || !originalText.all { it in '0'..'9' }) {
            return TransformedText(text, OffsetMapping.Identity)
        }
        // Locale-independent grouping: ICU DecimalFormat emits localized digits (e.g. Persian),
        // which broke the digit-index mapping and crashed on an empty list.
        val formattedText = originalText.reversed().chunked(3).joinToString(",").reversed()
        return TransformedText(
            AnnotatedString(formattedText),
            CurrencyOffsetMapping(originalText.length, formattedText)
        )
    }
}

val CurrencyVisualTransformation : VisualTransformation = CurrencyVisualTransformationImpl

private class CurrencyOffsetMapping(
    private val originalLength: Int,
    private val formattedText: String
) : OffsetMapping {

    override fun originalToTransformed(offset: Int): Int {
        val o = offset.coerceIn(0, originalLength)
        if (o == originalLength) return formattedText.length
        // Separators placed before the digit at index o
        val separators = (originalLength - 1) / 3 - (originalLength - 1 - o) / 3
        return o + separators
    }

    override fun transformedToOriginal(offset: Int): Int {
        val t = offset.coerceIn(0, formattedText.length)
        return formattedText.take(t).count { it != ',' }.coerceIn(0, originalLength)
    }
}