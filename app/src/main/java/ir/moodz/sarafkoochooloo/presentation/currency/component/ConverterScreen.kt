@file:OptIn(ExperimentalMaterial3Api::class)

package ir.moodz.sarafkoochooloo.presentation.currency.component

import android.content.res.Configuration
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.semantics.contentDescription
import ir.moodz.sarafkoochooloo.presentation.currency.ConverterCalculator
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.AnnotatedString
import ir.moodz.sarafkoochooloo.presentation.currency.filterConverterCurrencies
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import ir.moodz.sarafkoochooloo.R
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import ir.moodz.sarafkoochooloo.presentation.currency.CurrencyAction
import ir.moodz.sarafkoochooloo.presentation.currency.CurrencyState
import ir.moodz.sarafkoochooloo.presentation.currency.model.stringResId
import ir.moodz.sarafkoochooloo.theme.NerkhbazTheme

@Composable
fun ConverterScreen(
    state: CurrencyState,
    onAction: (CurrencyAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val startingCurrencyModalSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
    if (state.isStartingCurrencyModalVisible) {
        SelectCurrencyModal(
            currencies = state.currencyIds,
            initialCurrency = state.startingCurrencyId,
            query = state.currencyPickerQuery,
            onQueryChange = { onAction(CurrencyAction.OnCurrencyPickerQueryChange(it)) },
            sheetState = startingCurrencyModalSheetState,
            onCurrencySelect = {
                onAction(CurrencyAction.OnSelectStartingCurrency(it))
            },
            onDismiss = { onAction(CurrencyAction.OnToggleStartingCurrencyModal) }
        )
    }

    val destinationCurrencyModalSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
    if (state.isDestinationCurrencyModalVisible) {
        SelectCurrencyModal(
            currencies = state.currencyIds,
            initialCurrency = state.targetCurrencyId,
            query = state.currencyPickerQuery,
            onQueryChange = { onAction(CurrencyAction.OnCurrencyPickerQueryChange(it)) },
            sheetState = destinationCurrencyModalSheetState,
            onCurrencySelect = {
                onAction(CurrencyAction.OnSelectDestinationCurrency(it))
            },
            onDismiss = { onAction(CurrencyAction.OnToggleDestinationCurrencyModal) }
        )
    }

    val calculator = state.calculator
    Scaffold(
        topBar = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                TopAppBar(
                    modifier = Modifier.fillMaxWidth(),
                    title = {
                        Text(
                            text = stringResource(id = R.string.currency_convert),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = stringResource(R.string.back)
                            )
                        }
                    }

                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing,
        content = { innerPadding ->
            BoxWithConstraints(modifier.fillMaxSize().padding(innerPadding)) {
                val keySize = minOf((maxWidth - 24.dp) / 4, (maxHeight - 310.dp) / 4, 96.dp)
                    .coerceAtLeast(48.dp)
                val displayHeight = (maxHeight - (keySize + 4.dp) * 4 - 56.dp).coerceAtLeast(238.dp)
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                        .padding(horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CalculatorDisplay(
                        source = CurrencyInfo.fromId(state.startingCurrencyId),
                        target = CurrencyInfo.fromId(state.targetCurrencyId),
                        sourceAmount = state.startingCurrencyAmount,
                        targetAmount = state.destinationCurrencyAmount,
                        editingTarget = state.editingDestination,
                        calculator = calculator,
                        onAction = onAction,
                        modifier = Modifier.heightIn(min = displayHeight)
                    )
                    CalculatorRows(keySize) { onAction(CurrencyAction.OnCalculatorKey(it)) }
                }
            }
        }
    )
}

@Composable
private fun SelectCurrencyModal(
    currencies: List<Int>,
    initialCurrency: Int,
    query: String,
    onQueryChange: (String) -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(),
    onCurrencySelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val resources = LocalResources.current
    val results = filterConverterCurrencies(currencies, query) { resources.getString(it.stringResId) }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        CurrencyPickerContent(
            currencies = results, selectedId = initialCurrency,
            query = query, onQueryChange = onQueryChange,
            onSelect = onCurrencySelect, onDismiss = onDismiss,
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.85f).padding(16.dp)
        )
    }
}

@Composable
private fun CurrencyPickerContent(
    currencies: List<CurrencyInfo>, selectedId: Int, query: String,
    onQueryChange: (String) -> Unit, onSelect: (Int) -> Unit,
    onDismiss: () -> Unit, modifier: Modifier = Modifier
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.converter_choose_currency),
                style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, stringResource(R.string.cd_close))
            }
        }
        OutlinedTextField(
            value = query, onValueChange = onQueryChange, singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.converter_search)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = if (query.isNotEmpty()) ({
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Close, stringResource(R.string.home_clear_search))
                }
            }) else null
        )
        if (currencies.isEmpty()) {
            Text(stringResource(R.string.converter_no_results),
                modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(currencies, key = { it.id }) { info ->
                val isSelected = info.id == selectedId
                Surface(
                    onClick = { onSelect(info.id) },
                    modifier = Modifier.fillMaxWidth().semantics { selected = isSelected },
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CurrencyIcon(info, Modifier.size(32.dp))
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(info.stringResId), style = MaterialTheme.typography.bodyLarge)
                            Text(info.name, style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (isSelected) Icon(Icons.Default.Check, contentDescription = null)
                    }
                }
            }
        }
    }
}

@Composable
private fun CurrencyDropdown(
    currency: CurrencyInfo,
    title: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = if (active) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceContainerHighest
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CurrencyIcon(currency, Modifier.size(28.dp))
            Text(
                stringResource(currency.stringResId),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Icon(Icons.Default.KeyboardArrowDown, stringResource(R.string.cd_change_currency, title))
        }
    }
}

@Composable
private fun CalculatorDisplay(
    source: CurrencyInfo,
    target: CurrencyInfo,
    sourceAmount: String,
    targetAmount: String,
    editingTarget: Boolean,
    calculator: ConverterCalculator,
    onAction: (CurrencyAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val sourceTitle = stringResource(R.string.starting_currency)
    val targetTitle = stringResource(R.string.destination_currency)
    val active = if (editingTarget) targetAmount else sourceAmount
    val converted = if (editingTarget) sourceAmount else targetAmount
    val clipboard = LocalClipboardManager.current
    fun copyAmount(value: String): (() -> Unit)? {
        if (!calculator.canCopy || value.isBlank()) return null
        return { clipboard.setText(AnnotatedString(value.removeSuffix("."))) }
    }
    val copyLabel = stringResource(R.string.calculator_copy_amount)
    val colors = MaterialTheme.colorScheme
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Surface(modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = colors.surfaceContainerLow) {
            Column(
                Modifier.padding(10.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CurrencyDropdown(
                        target, targetTitle, editingTarget,
                        onClick = { onAction(CurrencyAction.OnToggleDestinationCurrencyModal) },
                        modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 56.dp)
                    )
                    IconButton(onClick = { onAction(CurrencyAction.OnSwapConvertingCurrenciesClick) }) {
                        Icon(
                            Icons.Default.SwapHoriz,
                            contentDescription = stringResource(R.string.converter_swap),
                            tint = colors.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    CurrencyDropdown(
                        source, sourceTitle, !editingTarget,
                        onClick = { onAction(CurrencyAction.OnToggleStartingCurrencyModal) },
                        modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 56.dp)
                    )
                }
                Column(
                    Modifier.fillMaxWidth()
                        .combinedClickable(
                            onClick = { onAction(CurrencyAction.OnSelectAmount(editingTarget)) },
                            onLongClickLabel = copyLabel,
                            onLongClick = copyAmount(active)
                        )
                        .semantics {
                            selected = true
                            contentDescription = if (editingTarget) targetTitle else sourceTitle
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    val expression = if (calculator.canCopy) active.ifBlank { "0" } else calculator.expression
                    Row(
                        Modifier.scrollToEnd(expression),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            numberToken.replace(expression) { groupedAmount(it.value) },
                            fontSize = 44.sp,
                            lineHeight = 54.sp,
                            maxLines = 1
                        )
                        CalculatorCursor()
                    }
                    when (calculator.error) {
                        ConverterCalculator.Error.DivisionByZero ->
                            Text(stringResource(R.string.calculator_zero), color = colors.error)
                        ConverterCalculator.Error.TooLarge ->
                            Text(stringResource(R.string.calculator_large), color = colors.error)
                        null -> Text(
                            if (calculator.canCopy) "" else groupedAmount(calculator.display),
                            modifier = Modifier.scrollToEnd(calculator.display),
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.primary
                        )
                    }
                }
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .combinedClickable(
                            onClick = { onAction(CurrencyAction.OnSelectAmount(!editingTarget)) },
                            onLongClickLabel = copyLabel,
                            onLongClick = copyAmount(converted)
                        )
                        .semantics { contentDescription = if (editingTarget) sourceTitle else targetTitle }
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
                ) {
                    Text(
                        stringResource((if (editingTarget) source else target).stringResId),
                        modifier = Modifier.weight(1f, fill = false),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        groupedAmount(converted).ifEmpty { "—" },
                        modifier = Modifier.weight(2f, fill = false).scrollToEnd(converted),
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
            }
        }
    }
}

private val numberToken = Regex("[0-9]+(?:[.][0-9]*)?")

@Composable
private fun Modifier.scrollToEnd(value: String): Modifier {
    val scroll = rememberScrollState()
    LaunchedEffect(value, scroll.maxValue) { scroll.scrollTo(scroll.maxValue) }
    return horizontalScroll(scroll)
}

@Composable
private fun CalculatorCursor() {
    val transition = rememberInfiniteTransition(label = "Cursor")
    val opacity by transition.animateFloat(
        initialValue = 1f, targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(500, easing = { if (it < 0.5f) 0f else 1f }), RepeatMode.Reverse),
        label = "Blink"
    )
    Spacer(Modifier.graphicsLayer { alpha = opacity }.size(2.dp, 44.dp).background(MaterialTheme.colorScheme.primary))
}


@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ConverterScreenPreview() {
    NerkhbazTheme {
        ConverterScreen(
            state = CurrencyState(startingCurrencyAmount = "1", destinationCurrencyAmount = "45000"),
            onAction = {},
            onBack = {}
        )
    }
}

@Preview(name = "Picker selected", locale = "fa")
@Preview(name = "Picker dark", locale = "fa", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Picker compact large text", locale = "fa", widthDp = 320, fontScale = 2f)
@Preview(name = "Picker wide", locale = "fa", widthDp = 840)
@Composable
private fun CurrencyPickerPreview() {
    NerkhbazTheme {
        CurrencyPickerContent(
            currencies = listOf(CurrencyInfo.USD, CurrencyInfo.AZN, CurrencyInfo.IQD),
            selectedId = CurrencyInfo.AZN.id, query = "", onQueryChange = {},
            onSelect = {}, onDismiss = {}, modifier = Modifier.height(500.dp).padding(16.dp)
        )
    }
}

@Preview(name = "Picker filtered", locale = "fa")
@Composable
private fun CurrencyPickerFilteredPreview() {
    NerkhbazTheme {
        CurrencyPickerContent(
            currencies = listOf(CurrencyInfo.IQD), selectedId = CurrencyInfo.USD.id,
            query = "IQD", onQueryChange = {}, onSelect = {}, onDismiss = {},
            modifier = Modifier.height(500.dp).padding(16.dp)
        )
    }
}

@Preview(name = "Picker no results", locale = "fa")
@Composable
private fun CurrencyPickerEmptyPreview() {
    NerkhbazTheme {
        CurrencyPickerContent(
            currencies = emptyList(), selectedId = CurrencyInfo.USD.id,
            query = "XYZ", onQueryChange = {}, onSelect = {}, onDismiss = {},
            modifier = Modifier.height(500.dp).padding(16.dp)
        )
    }
}


private fun groupedAmount(amount: String): String {
    val integer = amount.substringBefore('.')
    val sign = if (integer.startsWith('-')) "-" else ""
    val digits = integer.removePrefix("-").reversed().chunked(3).joinToString(",").reversed()
    return sign + digits + amount.substring(integer.length)
}

@Composable
private fun CalculatorRows(diameter: Dp, onKey: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val gap = 4.dp
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            Modifier.fillMaxWidth().height(56.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (key in listOf("AC", "%", "⌫")) {
                val label = when (key) {
                    "AC" -> stringResource(R.string.calculator_clear)
                    "⌫" -> stringResource(R.string.calculator_delete)
                    else -> key
                }
                Surface(
                    onClick = { onKey(key) },
                    modifier = Modifier.weight(1f).height(48.dp).semantics { contentDescription = label },
                    color = Color.Transparent, contentColor = colors.primary, shape = CircleShape
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (key == "⌫") Icon(Icons.Outlined.Backspace, null)
                        else Text(key, style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }
        for (row in listOf("789÷", "456×", "123−", "0.=+")) {
            Row(Modifier.padding(vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(gap)) {
                for (key in row) {
                    Surface(
                        onClick = { onKey(key.toString()) },
                        modifier = Modifier.size(diameter).semantics { contentDescription = key.toString() },
                        shape = CircleShape,
                        color = when (key) {
                            '=' -> colors.primary
                            in '0'..'9', '.' -> colors.surfaceContainerHigh
                            else -> colors.secondaryContainer
                        }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(key.toString(), fontSize = (diameter.value * 0.43f).sp, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Preview(locale = "fa", widthDp = 320)
@Preview(locale = "fa", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CalculatorPreview() {
    NerkhbazTheme { Column { CalculatorRows(72.dp) {} } }
}
