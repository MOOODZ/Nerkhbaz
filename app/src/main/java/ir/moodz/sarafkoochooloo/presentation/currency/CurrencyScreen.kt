@file:OptIn(ExperimentalMaterial3Api::class)

package ir.moodz.sarafkoochooloo.presentation.currency

import android.content.Intent
import android.content.res.Configuration
import androidx.activity.compose.ReportDrawnWhen
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.moodz.sarafkoochooloo.R
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import ir.moodz.sarafkoochooloo.presentation.currency.component.ChartModal
import ir.moodz.sarafkoochooloo.presentation.currency.component.ConvertModal
import ir.moodz.sarafkoochooloo.presentation.currency.component.CurrencyItem
import ir.moodz.sarafkoochooloo.presentation.currency.component.SourceModal
import ir.moodz.sarafkoochooloo.presentation.currency.component.UpdateModal
import ir.moodz.sarafkoochooloo.presentation.currency.model.CurrencyUi
import ir.moodz.sarafkoochooloo.presentation.util.ObserveAsEvents
import ir.moodz.sarafkoochooloo.theme.NerkhbazTheme
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

private const val CURRENCY_SOURCE_URL = "https://www.tgju.org"
@Composable
fun CurrencyRoot() {
    val viewModel: CurrencyViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is CurrencyEvent.Error -> {
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = event.message.asString(context),
                        duration = SnackbarDuration.Short
                    )
                }
            }
        }
    }

    val openAppUpdateIntent = remember(state.updateUrl) {
        Intent(Intent.ACTION_VIEW, state.updateUrl.toUri())
    }
    val openCurrencySourceIntent  = remember {
        Intent(Intent.ACTION_VIEW, CURRENCY_SOURCE_URL.toUri())
    }
    CurrencyScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onForceUpdateClick = { context.startActivity(openAppUpdateIntent) },
        onCurrencySourceLinkClick = { context.startActivity(openCurrencySourceIntent) },
        onAction = viewModel::onAction
    )
}

@Composable
fun CurrencyScreen(
    state: CurrencyState,
    snackbarHostState: SnackbarHostState,
    onForceUpdateClick: () -> Unit,
    onCurrencySourceLinkClick: () -> Unit,
    onAction: (CurrencyAction) -> Unit,
) {
    ReportDrawnWhen { state.currencies.isNotEmpty() }
    if (state.isConvertCurrencyModalVisible) {
        val convertCurrencySheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true
        )
        ConvertModal(
            onDismiss = { onAction(CurrencyAction.OnToggleConvertCurrencyModal) },
            sheetState = convertCurrencySheetState,
            state = state,
            onAction = onAction
        )
    }

    if (state.isChartModalVisible) {
        val currencyChartSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ChartModal(
            sheetState = currencyChartSheetState,
            onDismiss = { onAction(CurrencyAction.OnToggleChartModalDismiss) },
            currencies = state.selectedCurrencyDays,
            chartCurrencies = state.selectedChartCurrencies,
            selectedCurrency = state.selectedDetailCurrency,
            isLoading = state.isChartLoading
        )
    }

    if (state.isAppNeedToUpdate) {
        UpdateModal(
            onDismiss = { /*Force Update can not be dismissed */ },
            onUpdateClick = onForceUpdateClick
        )
    }

    if (state.isSourceModalVisible){
        SourceModal(
            onDismiss = { onAction(CurrencyAction.OnToggleCurrencySourceInfoModal) },
            onSiteViewClick = onCurrencySourceLinkClick
        )
    }

    var isScrollingDown by remember { mutableStateOf(false) }
    val lazyListState = rememberLazyListState()
    LaunchedEffect(lazyListState) {
        var previousIndex = 0
        var previousOffset = 0

        snapshotFlow {
            lazyListState.firstVisibleItemIndex to
                    lazyListState.firstVisibleItemScrollOffset
        }.collect { (index, offset) ->

            val scrollingDown = when {
                index > previousIndex -> true
                index < previousIndex -> false
                else -> offset > previousOffset
            }

            isScrollingDown = scrollingDown
            previousIndex = index
            previousOffset = offset
        }
    }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState
            ) { snackBarData ->
                NerkhbazSnackbarError(
                    message = snackBarData.visuals.message
                )
            }
        },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    scrolledContainerColor = Color.Transparent
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Text(
                            text = stringResource(R.string.currencies_coin_gold),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onAction(CurrencyAction.OnToggleCurrencySourceInfoModal) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = stringResource(R.string.cd_currency_source_info)
                        )
                    }
                },
                scrollBehavior = scrollBehavior
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing,
        content = { innerPadding ->
            PullToRefreshBox(
                isRefreshing = state.isLoading,
                onRefresh = { onAction(CurrencyAction.OnPullDownRefresh) }
            ) {
                LazyColumn(
                    state = lazyListState,
                    contentPadding = innerPadding,
                    modifier = Modifier
                        .testTag(if (state.currencies.isNotEmpty()) "currency_list_populated" else "currency_list_empty")
                        .fillMaxSize()
                        .nestedScroll(scrollBehavior.nestedScrollConnection)
                        .padding(horizontal = 16.dp),
                ) {
                    itemsIndexed (
                        items = state.currencies,
                        key = { _ , currency -> currency.info.name }
                    ) { index , currency ->
                        CurrencyItem(
                            currency = currency,
                            onClick = {
                                onAction(CurrencyAction.OnCurrencyChartClick(currency))
                            }
                        )
                        if (index < state.currencies.lastIndex) {
                            HorizontalDivider()
                        }
                    }
                }
            }
        },
        floatingActionButtonPosition = FabPosition.EndOverlay,
        floatingActionButton = {
            AnimatedVisibility(
                visible = !isScrollingDown && state.currencies.isNotEmpty(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                IconButton(
                    onClick = { onAction(CurrencyAction.OnToggleConvertCurrencyModal) },
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = Color.Black,
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("currency_converter_open").size(64.dp),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_exchange),
                        contentDescription = stringResource(id = R.string.currency_convert),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    )
}

@Composable
private fun NerkhbazSnackbarError (
    modifier: Modifier = Modifier,
    message: String
) {
    Snackbar(
        modifier = Modifier.padding(16.dp),
        shape = RoundedCornerShape(10.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Error,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun Preview() {
    NerkhbazTheme {
        CurrencyScreen(
            state = CurrencyState(
                currencies = listOf(
                    CurrencyUi(
                        info = CurrencyInfo.USD,
                        price = 2000000,
                        date = "",
                    )
                )
            ),
            onForceUpdateClick = {},
            onCurrencySourceLinkClick = {},
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {}
        )
    }
}
