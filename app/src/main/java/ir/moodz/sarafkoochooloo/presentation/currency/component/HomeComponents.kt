package ir.moodz.sarafkoochooloo.presentation.currency.component

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.moodz.sarafkoochooloo.R
import ir.moodz.sarafkoochooloo.presentation.currency.CurrencyCategory
import ir.moodz.sarafkoochooloo.theme.NerkhbazTheme

@Composable
internal fun HomeSearch(
    query: String, category: CurrencyCategory, onQueryChange: (String) -> Unit,
    onCategorySelect: (CurrencyCategory) -> Unit, modifier: Modifier = Modifier
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = query, onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            label = { Text(stringResource(R.string.home_search)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = if (query.isNotEmpty()) ({
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Close, stringResource(R.string.home_clear_search))
                }
            }) else null,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            shape = RoundedCornerShape(18.dp)
        )
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(CurrencyCategory.ALL, CurrencyCategory.CURRENCIES,
                CurrencyCategory.GOLD, CurrencyCategory.COINS, CurrencyCategory.SILVER).forEach { item ->
                FilterChip(selected = category == item, onClick = { onCategorySelect(item) },
                    label = {
                    Text(stringResource(when (item) {
                        CurrencyCategory.ALL -> R.string.home_all
                        CurrencyCategory.CURRENCIES -> R.string.home_currencies
                        CurrencyCategory.GOLD -> R.string.home_gold
                        CurrencyCategory.COINS -> R.string.home_coins
                        CurrencyCategory.SILVER -> R.string.home_silver
                    }))
                })
            }
        }
    }
}

@Composable
internal fun RefreshError(
    hasRates: Boolean, error: String,
    onRefresh: () -> Unit, modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            stringResource(R.string.home_refresh_failed),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.semantics { heading() }
        )
        Text(error, style = MaterialTheme.typography.bodyMedium)
        if (hasRates) Text(stringResource(R.string.home_cached_hint), style = MaterialTheme.typography.bodySmall)
        TextButton(onClick = onRefresh) {
            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.home_retry))
        }
    }
}

@Composable
internal fun HomeNoResults(onReset: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(stringResource(R.string.home_no_results), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.home_no_results_hint), style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        TextButton(onClick = onReset) { Text(stringResource(R.string.home_reset_filters)) }
    }
}

@Preview(locale = "fa")
@Composable
private fun RefreshErrorPreview() {
    NerkhbazTheme { RefreshError(true, stringResource(R.string.error_no_internet), {}) }
}
