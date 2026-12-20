@file:OptIn(ExperimentalMaterial3Api::class)

package ir.moodz.sarafkoochooloo.presentation.currency.component

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastForEachIndexed
import ir.moodz.sarafkoochooloo.R
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import ir.moodz.sarafkoochooloo.presentation.currency.mock.Currencies
import ir.moodz.sarafkoochooloo.presentation.currency.model.CurrencyUi
import ir.moodz.sarafkoochooloo.presentation.currency.model.iconResId
import ir.moodz.sarafkoochooloo.presentation.currency.model.stringResId
import ir.moodz.sarafkoochooloo.presentation.util.toThousandSeparator
import ir.moodz.sarafkoochooloo.theme.ChartGreenDark
import ir.moodz.sarafkoochooloo.theme.ChartGreenLight
import ir.moodz.sarafkoochooloo.theme.NerkhbazTheme

@Composable
fun ChartModal(
    modifier: Modifier = Modifier,
    sheetState: SheetState,
    onDismiss: () -> Unit = {},
    currencies: List<CurrencyUi> = emptyList(),
    chartCurrencies: List<CurrencyUi> = emptyList(),
    selectedCurrency: CurrencyUi?,
    isLoading: Boolean = false,
) {
    ModalBottomSheet(
        sheetState = sheetState,
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = {}
    ) {
        Content(
            modifier = modifier,
            currencies = currencies,
            chartCurrencies = chartCurrencies,
            selectedCurrency = selectedCurrency,
            isLoading = isLoading,
            onDismiss = onDismiss
        )
    }
}

@Composable
private fun Content(
    modifier: Modifier = Modifier,
    currencies: List<CurrencyUi> = emptyList(),
    chartCurrencies: List<CurrencyUi> = emptyList(),
    selectedCurrency: CurrencyUi?,
    isLoading: Boolean = false,
    onDismiss: () -> Unit
) {
    Scaffold(
        topBar = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                TopAppBar(
                    title = {
                        if (selectedCurrency != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = stringResource(selectedCurrency.info.stringResId),
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    if (selectedCurrency.info.iconResId != null) {
                                        Icon(
                                            painter = painterResource(id = selectedCurrency.info.iconResId!!),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                            modifier = Modifier.size(25.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Paid,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                            modifier = Modifier.size(25.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = stringResource(
                                        R.string.last_price,
                                        selectedCurrency.price.toThousandSeparator()
                                    ),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = { onDismiss() },
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.cd_close)
                            )
                        }
                    }
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing.exclude(WindowInsets.statusBars),
        content = { paddingValues ->
            if (isLoading || currencies.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    CircularProgressIndicator()
                }
            } else {
                Column(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ChartCanvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(2f)
                            .padding(start = 32.dp),
                        chartCurrencies = chartCurrencies
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(3f)
                    ) {
                        item {
                            Text(
                                text = stringResource(R.string.price_in_last_thirty_days),
                                modifier = Modifier
                                    .padding(8.dp)
                                    .fillMaxWidth(),
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center
                            )
                        }
                        item {
                            HorizontalDivider(
                                thickness = 3.dp,
                            )
                        }
                        itemsIndexed(
                            items = currencies,
                        ) { index, currency ->


                            ListItem(
                                modifier = modifier
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                colors = ListItemDefaults.colors(
                                    containerColor = MaterialTheme.colorScheme.background
                                ),
                                shadowElevation = 12.dp,
                                headlineContent = {
                                    Text(
                                        text = stringResource(
                                            R.string.toman,
                                            currency.price.toThousandSeparator()
                                        ),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                },
                                trailingContent = {
                                    Text(
                                        text = currency.date,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            )
                            if (index < currencies.lastIndex) {
                                HorizontalDivider()
                            }
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun ChartCanvas(
    modifier: Modifier = Modifier,
    chartCurrencies: List<CurrencyUi>
) {
    val graphColor = if (isSystemInDarkTheme()) ChartGreenDark else ChartGreenLight

    val transparentGraphColor = graphColor.copy(alpha = 0.5f)
    val upperValue = remember(chartCurrencies) {
        chartCurrencies.maxOfOrNull { it.price }?.toFloat() ?: 0F
    }
    val lowerValue = remember(chartCurrencies) {
        chartCurrencies.minOfOrNull { it.price }?.toFloat() ?: 0F
    }

    val progress = remember { Animatable(0f) }

    LaunchedEffect(chartCurrencies) {
        progress.snapTo(0f)
        progress.animateTo(
            1f,
            animationSpec = tween(
                durationMillis = 1500,
                easing = FastOutSlowInEasing
            )
        )
    }

    val textMeasurer = rememberTextMeasurer()
    val textStyle= MaterialTheme.typography.bodySmall.copy(
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground
    )

    val xLabels = remember(chartCurrencies, textStyle) {
        chartCurrencies
            .map {
                textMeasurer.measure(
                    text = AnnotatedString(it.date),
                    style = textStyle
                )
            }
    }

    val yLabels = remember(lowerValue, upperValue, textStyle) {
        val range = (upperValue - lowerValue).takeIf { it != 0f } ?: 1f

        (0..4).map { i ->
            textMeasurer.measure(
                text = AnnotatedString((lowerValue + range / 4f * i).toThousandSeparator()),
                style = textStyle
            )
        }
    }

    Box(
        modifier = modifier.drawWithCache {
            if (chartCurrencies.size < 2 || xLabels.isEmpty()) {
                return@drawWithCache onDrawBehind { }
            }

            val height = (size.height - xLabels[0].size.height) - 20f
            val spacing = height * 0.30f
            val spacePerDay = (size.width - spacing) / (chartCurrencies.size - 1)
            val range = (upperValue - lowerValue).takeIf { it != 0f } ?: 1f

            val xOffsets = xLabels.mapIndexed { i, layout ->
                Offset(
                    x = spacing + i * spacePerDay - layout.size.width / 2f,
                    y = size.height - layout.size.height.toFloat()
                )
            }
            val yOffsets = yLabels.mapIndexed { i, layout ->
                val y = size.height - spacing - (i * (size.height - spacing) / 4f)
                Offset(0f, y - layout.size.height / 2f)
            }

            val strokePath = Path().apply {
                chartCurrencies.fastForEachIndexed { index, currency ->
                    val next = chartCurrencies.getOrNull(index + 1) ?: currency
                    val x1 = spacing + index * spacePerDay
                    val x2 = spacing + (index + 1) * spacePerDay
                    val y1 = height - ((currency.price - lowerValue) / range) * height
                    val y2 = height - ((next.price - lowerValue) / range) * height
                    if (index == 0) moveTo(x1, y1)
                    quadraticTo(x1, y1, (x1 + x2) / 2f, (y1 + y2) / 2f)
                }
            }
            val measure = PathMeasure().apply { setPath(strokePath, false) }
            val length = measure.length
            val segment = Path()
            val fillPath = Path()
            val fillBrush = Brush.verticalGradient(
                colors = listOf(transparentGraphColor, Color.Transparent),
                endY = height
            )
            val strokeStyle = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)

            onDrawBehind {
                xLabels.forEachIndexed { i, l -> drawText(l, topLeft = xOffsets[i]) }
                yLabels.forEachIndexed { i, l -> drawText(l, topLeft = yOffsets[i]) }

                val stop = length * progress.value
                if (stop > 0f) {
                    segment.rewind()
                    measure.getSegment(0f, stop, segment, true)
                    val end = measure.getPosition(stop)

                    fillPath.rewind()
                    fillPath.addPath(segment)
                    fillPath.lineTo(end.x, height)
                    fillPath.lineTo(spacing, height)
                    fillPath.close()

                    drawPath(fillPath, fillBrush)
                    drawPath(segment, graphColor, style = strokeStyle)
                }
            }
        }
    )
}

@Preview(
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    showSystemUi = true,
    showBackground = true
)
@Preview(
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showSystemUi = true,
    showBackground = true
)
@Composable
private fun ChartPreview() {
    NerkhbazTheme {
        Content(
            selectedCurrency = CurrencyUi(
                info = CurrencyInfo.USD,
                price = 10000000,
                date = "04/17"
            ),
            currencies = Currencies.chart,
            chartCurrencies = Currencies.chart.takeLast(5),
            onDismiss = {}
        )
    }
}