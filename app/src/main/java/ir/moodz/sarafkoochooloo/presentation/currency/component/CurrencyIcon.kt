package ir.moodz.sarafkoochooloo.presentation.currency.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import ir.moodz.sarafkoochooloo.presentation.currency.model.iconResId

@Composable
fun CurrencyIcon(info: CurrencyInfo, modifier: Modifier = Modifier) {
    val iconRes = info.iconResId
    Icon(
        painter = if (iconRes != null) painterResource(iconRes)
                  else rememberVectorPainter(Icons.Default.Paid),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onTertiaryContainer,
        modifier = modifier
    )
}