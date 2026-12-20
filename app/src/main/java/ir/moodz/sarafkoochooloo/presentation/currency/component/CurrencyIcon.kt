package ir.moodz.sarafkoochooloo.presentation.currency.component

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import ir.moodz.sarafkoochooloo.presentation.currency.model.iconResId

@Composable
fun CurrencyIcon(info: CurrencyInfo, modifier: Modifier = Modifier) {
    Icon(
        painter = painterResource(info.iconResId),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onTertiaryContainer,
        modifier = modifier
    )
}
