package com.szeweot.gsmcontrol

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.telephony.TelephonyManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GsmScreen(this) }
    }
}

private data class NetworkInfo(
    val internet: String,
    val transport: String,
    val radio: String,
    val checkedAt: String
)

private fun readNetwork(context: Context): NetworkInfo {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = cm.activeNetwork
    val caps = network?.let { cm.getNetworkCapabilities(it) }
    val internet = if (caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true &&
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) "Интернет доступен"
        else "Интернет не подтверждён"

    val transport = when {
        caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> "Мобильная сеть"
        caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> "Wi-Fi"
        caps == null -> "Нет активной сети"
        else -> "Другая сеть"
    }

    val radio = if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE)
        == PackageManager.PERMISSION_GRANTED) {
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) tm.dataNetworkType else TelephonyManager.NETWORK_TYPE_UNKNOWN
        when (type) {
            TelephonyManager.NETWORK_TYPE_LTE -> "LTE / 4G"
            TelephonyManager.NETWORK_TYPE_NR -> "5G NR"
            TelephonyManager.NETWORK_TYPE_HSPAP,
            TelephonyManager.NETWORK_TYPE_HSPA,
            TelephonyManager.NETWORK_TYPE_HSDPA,
            TelephonyManager.NETWORK_TYPE_HSUPA -> "3G / HSPA"
            TelephonyManager.NETWORK_TYPE_EDGE,
            TelephonyManager.NETWORK_TYPE_GPRS -> "2G"
            TelephonyManager.NETWORK_TYPE_UNKNOWN -> "Тип сети не определён"
            else -> "Тип сети: $type"
        }
    } else "Нет разрешения на чтение типа сети"

    return NetworkInfo(internet, transport, radio, java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date()))
}

@androidx.compose.runtime.Composable
private fun GsmScreen(context: Context) {
    var info by remember { mutableStateOf(readNetwork(context)) }
    var message by remember { mutableStateOf("Мониторинг активен, пока приложение открыто.") }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        info = readNetwork(context)
        message = if (it) "Разрешение получено." else "Без разрешения тип сети может быть недоступен."
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000)
            info = readNetwork(context)
        }
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("GSM Force Control", style = MaterialTheme.typography.headlineMedium)
                Text("Мониторинг связи • Samsung Galaxy A15 5G", style = MaterialTheme.typography.bodyMedium)
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Состояние соединения", style = MaterialTheme.typography.titleLarge)
                        Text(info.internet, style = MaterialTheme.typography.bodyLarge)
                        Text("Подключение: ${info.transport}")
                        Text("Радиосеть: ${info.radio}")
                        Text("Последняя проверка: ${info.checkedAt}")
                    }
                }
                Button(onClick = { info = readNetwork(context); message = "Проверка выполнена." }, modifier = Modifier.fillMaxWidth()) {
                    Text("Проверить сейчас")
                }
                Button(onClick = {
                    permission.launch(Manifest.permission.READ_PHONE_STATE)
                }, modifier = Modifier.fillMaxWidth()) {
                    Text("Разрешить чтение типа сети")
                }
                Text("Управление мобильной связью", style = MaterialTheme.typography.titleLarge)
                Text("Android не разрешает обычным приложениям напрямую включать или выключать радиомодем. Кнопки открывают системные настройки.")
                Button(onClick = {
                    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
                        Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
                    else Intent(Settings.ACTION_WIRELESS_SETTINGS)
                    context.startActivity(intent)
                    message = "Открыта панель системного управления подключением."
                }, modifier = Modifier.fillMaxWidth()) { Text("Открыть настройки интернета") }
                Button(onClick = {
                    context.startActivity(Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    message = "Открыты настройки операторов сети (если поддерживаются устройством)."
                }, modifier = Modifier.fillMaxWidth()) { Text("Выбор оператора сети") }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = {
                        context.startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS))
                        message = "Открыты настройки беспроводной связи."
                    }) { Text("Настройки связи") }
                    TextButton(onClick = { info = readNetwork(context); message = "Состояние обновлено." }) { Text("Обновить") }
                }
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Восстановление", style = MaterialTheme.typography.titleMedium)
                        Text("Если сеть пропала: проверь режим полёта и мобильные данные в системной панели, затем выбери оператора вручную или перезагрузи телефон обычным способом.")
                    }
                }
                Text(message, style = MaterialTheme.typography.bodySmall)
                Text("Автопроверка выполняется каждые 15 секунд только на открытом экране. Фоновое наблюдение ограничено Android.", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
