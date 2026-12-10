package myapps.sync

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalContext

@Composable
fun SyncPanel(
    onBack: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    importStatus: String?,
    syncPin: String,
    onSyncPinChange: (String) -> Unit,
    syncStatus: String?,
    syncServerActive: Boolean,
    onStartServer: () -> Unit,
    onStopServer: () -> Unit,
    clientIp: String,
    onClientIpChange: (String) -> Unit,
    onReceiveSync: () -> Unit
) {
    // Локальный черновик PIN: экран — источник истины, БД — хранилище.
    // Без этого асинхронный StateFlow возвращал значение с задержкой и курсор прыгал.
    var pinDraft by remember { mutableStateOf(syncPin) }

    val context = LocalContext.current

    // Действие, которое отложили до выдачи разрешения
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val action = pendingAction
        pendingAction = null
        if (granted) action?.invoke()
        // при отказе можно показать syncStatus с подсказкой — обработайте здесь
    }

    fun withLocalNetworkPermission(action: () -> Unit) {
        val grantedNow = Build.VERSION.SDK_INT < 36 || ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_LOCAL_NETWORK
        ) == PackageManager.PERMISSION_GRANTED
        if (grantedNow) {
            action()
        } else {
            pendingAction = action
            permissionLauncher.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
            }
            Text(
                text = "Синхронизация",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // ----- Данные: экспорт и импорт -----
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Данные", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onExport, modifier = Modifier.weight(1f)) { Text("Экспорт") }
                Button(onClick = onImport, modifier = Modifier.weight(1f)) { Text("Импорт") }
            }
            if (importStatus != null) {
                Text(
                    text = importStatus,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ----- Синхронизация по Wi-Fi -----
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Синхронизация по Wi-Fi",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Оба устройства в одной Wi-Fi сети. Источник задаёт PIN и ждёт, приёмник вводит его IP и тот же PIN — данные источника полностью заменят данные приёмника.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = pinDraft,
                onValueChange = { raw ->
                    val filtered = raw.filter { it.isDigit() }.take(6)
                    if (filtered != pinDraft) {
                        pinDraft = filtered
                        onSyncPinChange(filtered)
                    }
                },
                label = { Text("PIN (4–6 цифр)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (!syncServerActive) {
                Button(
                    onClick = { withLocalNetworkPermission(onStartServer) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Отдать данные (ждать подключение)") }
            } else {
                OutlinedButton(
                    onClick = { onStopServer() },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Остановить ожидание") }
            }
            OutlinedTextField(
                value = clientIp,
                onValueChange = onClientIpChange,
                label = { Text("IP источника, например 192.168.1.42") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { withLocalNetworkPermission(onReceiveSync) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Принять данные") }
            if (syncStatus != null) {
                Text(
                    text = syncStatus,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
