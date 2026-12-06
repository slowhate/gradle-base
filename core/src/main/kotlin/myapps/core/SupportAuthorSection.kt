package myapps.core

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun SupportAuthorSection(
    donateUrl: String,
    privacyUrl: String,
    modifier: Modifier = Modifier,
    donateLabel: String = "☕ Поддержать",
) {
    val context = LocalContext.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Поддержать автора",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "Если приложение помогает вам — можно сказать спасибо небольшим переводом. Откроется страница доната в браузере.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        TextButton(
            onClick = { openUrl(context, donateUrl) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(donateLabel)
        }
        TextButton(
            onClick = { openUrl(context, privacyUrl) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Политика конфиденциальности",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
