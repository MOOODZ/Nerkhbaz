@file:OptIn(ExperimentalMaterial3Api::class)

package ir.moodz.sarafkoochooloo.presentation.currency

import android.content.Intent
import android.content.res.Configuration
import androidx.activity.compose.ReportDrawnWhen
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import ir.moodz.sarafkoochooloo.navigation.Destination
import ir.moodz.sarafkoochooloo.R
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import ir.moodz.sarafkoochooloo.presentation.currency.component.*
import ir.moodz.sarafkoochooloo.presentation.currency.model.CurrencyUi
import ir.moodz.sarafkoochooloo.presentation.currency.model.stringResId
import ir.moodz.sarafkoochooloo.presentation.util.ObserveAsEvents
import ir.moodz.sarafkoochooloo.theme.NerkhbazTheme
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

private const val CURRENCY_SOURCE_URL = "https://www.tgju.org"
@Composable
fun CurrencyRoot(navController: NavHostController) {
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
    CurrencyNavHost(
        navController = navController,
        state = state,
        snackbarHostState = snackbarHostState,
        onForceUpdateClick = { context.startActivity(openAppUpdateIntent) },
        onCurrencySourceLinkClick = { context.startActivity(openCurrencySourceIntent) },
        onAction = viewModel::onAction
    )
}

@Composable
internal fun CurrencyNavHost(
    navController: NavHostController,
    state: CurrencyState,
    snackbarHostState: SnackbarHostState,
    onForceUpdateClick: () -> Unit,
    onCurrencySourceLinkClick: () -> Unit,
    onAction: (CurrencyAction) -> Unit
) {
    if (state.isAppNeedToUpdate) {
        UpdateModal(onDismiss = {}, onUpdateClick = onForceUpdateClick)
    }
    NavHost(navController, startDestination = Destination.Currencies) {
        composable<Destination.Currencies> {
            CurrencyScreen(state, snackbarHostState, onCurrencySourceLinkClick) { action ->
                onAction(action)
                if (action is CurrencyAction.OnConvertCurrency || action == CurrencyAction.OnOpenConverter) {
                    navController.navigate(Destination.Convert) { launchSingleTop = true }
                }
            }
        }
        composable<Destination.Convert> {
            ConverterScreen(state, onAction, onBack = { navController.popBackStack() })
        }
    }
}

@Composable
fun CurrencyScreen(
    state: CurrencyState,
    snackbarHostState: SnackbarHostState,
    onCurrencySourceLinkClick: () -> Unit,
    onAction: (CurrencyAction) -> Unit,
) {
    ReportDrawnWhen { !state.isLoading || state.currencies.isNotEmpty() }
    if (state.isChartModalVisible) {
        val currencyChartSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ChartModal(
            sheetState = currencyChartSheetState,
            onDismiss = { onAction(CurrencyAction.OnToggleChartModalDismiss) },
            currencies = state.selectedCurrencyDays,
            chartCurrencies = state.selectedChartCurrencies,
            selectedCurrency = state.selectedDetailCurrency,
            isLoading = state.isChartLoading,
            onConvertClick = { onAction(CurrencyAction.OnConvertCurrency(it.id)) }
        )
    }

    if (state.isSourceModalVisible){
        SourceModal(
            onDismiss = { onAction(CurrencyAction.OnToggleCurrencySourceInfoModal) },
            onSiteViewClick = onCurrencySourceLinkClick
        )
    }

    val resources = LocalResources.current
    val visibleCurrencies = remember(state.currencies, state.searchQuery, state.selectedCategory, state.currencyOrder, LocalConfiguration.current) {
        val ranks = state.currencyOrder.withIndex().associate { it.value to it.index }
        val ordered = state.currencies.sortedBy { ranks[it.info.id] ?: Int.MAX_VALUE }
        filterCurrencies(ordered, state.searchQuery, state.selectedCategory) { resources.getString(it.stringResId) }
    }
    val lazyListState = rememberLazyListState()
    val drag = rememberCurrencyDrag(lazyListState, visibleCurrencies) {
        onAction(CurrencyAction.OnReorder(it))
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier.semantics { testTagsAsResourceId = true },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
                            Text(stringResource(R.string.currencies_coin_gold), style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    actions = {
                        if (state.currencies.isNotEmpty()) {
                            IconButton(
                                onClick = { onAction(CurrencyAction.OnOpenConverter) },
                                modifier = Modifier.testTag("currency_converter_open")
                            ) {
                                Icon(painterResource(R.drawable.ic_exchange), stringResource(R.string.currency_convert), Modifier.size(24.dp))
                            }
                        }
                        IconButton(onClick = { onAction(CurrencyAction.OnToggleCurrencySourceInfoModal) }) {
                            Icon(Icons.Default.Info, stringResource(R.string.cd_currency_source_info))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                )
            },
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            PullToRefreshBox(
                isRefreshing = state.isLoading,
                onRefresh = { onAction(CurrencyAction.OnPullDownRefresh) },
                modifier = Modifier.padding(innerPadding)
            ) {
                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier.fillMaxSize()
                        .testTag(if (state.currencies.isNotEmpty()) "currency_list_populated" else "currency_list_empty"),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!state.isLoading && state.refreshError != null) {
                        item(key = "status", contentType = "status") {
                            RefreshError(
                                hasRates = state.currencies.isNotEmpty(),
                                error = state.refreshError.asString(),
                                onRefresh = { onAction(CurrencyAction.OnPullDownRefresh) }
                            )
                        }
                    }
                    item(key = "search", contentType = "controls") {
                        HomeSearch(
                            query = state.searchQuery, category = state.selectedCategory,
                            onQueryChange = { onAction(CurrencyAction.OnSearchQueryChange(it)) },
                            onCategorySelect = { onAction(CurrencyAction.OnCategorySelect(it)) }
                        )
                    }
                    if (visibleCurrencies.isNotEmpty()) {
                        state.lastRefresh?.let { instant ->
                            item(key = "last_refresh", contentType = "last_refresh") {
                                val label = remember(instant) { refreshLabel(instant) }
                                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    Text(
                                        stringResource(R.string.home_last_refresh, label),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        items(drag.rows, key = { it.info.id }, contentType = { "rate" }) { currency ->
                            CurrencyItem(
                                currency = currency,
                                modifier = drag.modifier(currency.info.id),
                                onClick = { onAction(CurrencyAction.OnCurrencyChartClick(currency)) },
                            )
                        }
                    } else if (state.currencies.isNotEmpty()) {
                        item(key = "no_results", contentType = "empty") {
                            HomeNoResults(onReset = {
                                onAction(CurrencyAction.OnSearchQueryChange(""))
                                onAction(CurrencyAction.OnCategorySelect(CurrencyCategory.ALL))
                            })
                        }
                    }
                }
            }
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
            onCurrencySourceLinkClick = {},
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {}
        )
    }
}
