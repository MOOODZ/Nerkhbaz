package ir.moodz.sarafkoochooloo.presentation.currency

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import ir.moodz.sarafkoochooloo.presentation.currency.model.CurrencyUi

@Composable
internal fun rememberCurrencyDrag(
    list: LazyListState,
    currencies: List<CurrencyUi>,
    save: (List<Int>) -> Unit
): CurrencyDrag {
    val latestSave by rememberUpdatedState(save)
    val drag = remember(list, currencies) { CurrencyDrag(list, currencies) { latestSave(it) } }
    LaunchedEffect(drag, drag.activeId) {
        if (drag.activeId != null) {
            while (true) {
                withFrameNanos { }
                val distance = drag.edgeScroll()
                if (distance != 0f && list.scrollBy(distance) != 0f) drag.move(0f)
            }
        }
    }
    return drag
}

internal class CurrencyDrag(
    private val list: LazyListState,
    private val original: List<CurrencyUi>,
    private val save: (List<Int>) -> Unit
) {
    var rows by mutableStateOf(original)
        private set
    var activeId by mutableStateOf<Int?>(null)
        private set
    private var top by mutableFloatStateOf(0f)
    private var height = 0
    private var step = 0f
    private fun item(id: Int) = list.layoutInfo.visibleItemsInfo.firstOrNull { it.key == id }

    fun modifier(id: Int) = Modifier
        .zIndex(if (activeId == id) 1f else 0f)
        .graphicsLayer {
            if (activeId == id) {
                translationY = top - (item(id)?.offset ?: top.toInt())
                shadowElevation = 6.dp.toPx()
                alpha = 0.9f
            }
        }
        .pointerInput(this, id) {
            detectDragGesturesAfterLongPress(
                onDragStart = {
                    item(id)?.let { row ->
                        top = row.offset.toFloat()
                        height = row.size
                        step = 12.dp.toPx()
                        activeId = id
                    }
                },
                onDragCancel = { finish(false) },
                onDragEnd = { finish(true) },
                onDrag = { change, delta ->
                    change.consume()
                    move(delta.y)
                }
            )
        }

    fun edgeScroll(): Float {
        val layout = list.layoutInfo
        return when {
            top < layout.viewportStartOffset + step -> -step
            top + height > layout.viewportEndOffset - step -> step
            else -> 0f
        }
    }

    fun move(delta: Float) {
        val id = activeId ?: return
        top += delta
        val layout = list.layoutInfo
        val center = (top + height / 2f).coerceIn(layout.viewportStartOffset.toFloat(), layout.viewportEndOffset.toFloat())
        val target = layout.visibleItemsInfo.filter { it.key is Int }
            .minByOrNull { kotlin.math.abs(center - it.offset - it.size / 2f) } ?: return
        if (target.key == id) return
        val from = rows.indexOfFirst { it.info.id == id }
        val to = rows.indexOfFirst { it.info.id == target.key }
        // Ignore pointer events targeting the old layout until the move has been measured.
        val current = item(id) ?: return
        if (target.index - current.index != to - from) return
        if (to < 0 || from < 0) return
        // Keep the viewport fixed when the first visible key moves.
        list.requestScrollToItem(list.firstVisibleItemIndex, list.firstVisibleItemScrollOffset)
        rows = rows.toMutableList().apply { add(to, removeAt(from)) }
    }

    private fun finish(commit: Boolean) {
        activeId = null
        if (commit && rows != original) save(rows.map { it.info.id })
        rows = original
    }
}
