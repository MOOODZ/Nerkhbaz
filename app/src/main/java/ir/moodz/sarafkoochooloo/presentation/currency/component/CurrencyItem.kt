package ir.moodz.sarafkoochooloo.presentation.currency.component

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.moodz.sarafkoochooloo.R
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import ir.moodz.sarafkoochooloo.presentation.currency.model.*
import ir.moodz.sarafkoochooloo.presentation.util.toThousandSeparator
import ir.moodz.sarafkoochooloo.theme.NerkhbazTheme

@Composable
fun CurrencyItem(
    currency: CurrencyUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val title = stringResource(currency.info.stringResId)
    val chartLabel = stringResource(R.string.home_open_chart, title)
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {
            onClick(label = chartLabel, action = null)
        },
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                    CurrencyIcon(info = currency.info, modifier = Modifier.size(28.dp).testTag("currency_icon"))
                }
            }
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = 16.sp),
                overflow = TextOverflow.Ellipsis
            )
            Price(currency.price, Modifier.widthIn(max = 172.dp))
        }
    }
}

@Composable
private fun Price(price: Long, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = price.toThousandSeparator(),
            modifier = Modifier.weight(1f, fill = false),
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = 20.sp),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, textDirection = TextDirection.Ltr),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(stringResource(R.string.home_unit), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Preview(locale = "fa")
@Preview(locale = "fa", name = "Large text", fontScale = 1.6f)
@Composable
private fun CurrencyItemPreview() {
    NerkhbazTheme { CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CurrencyItem(currency = CurrencyUi(CurrencyInfo.USD, 5_123_456_789L, ""), onClick = {})
            CurrencyItem(currency = CurrencyUi(CurrencyInfo.GOLD_18K, 7_123_456L, ""), onClick = {})
        }
    } }
}
