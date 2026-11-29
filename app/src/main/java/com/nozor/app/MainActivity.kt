package com.nozor.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = darkColorScheme()) { NozorApp() } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NozorApp() {
    val context = LocalContext.current
    val store = remember { CameraStore(context) }
    var devices by remember { mutableStateOf(store.loadDevices()) }
    var settings by remember { mutableStateOf(store.loadSettings()) }
    var showAdd by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<DvrDevice?>(null) }
    var fullscreen by remember { mutableStateOf<Pair<DvrDevice, CameraChannel>?>(null) }

    fun persist(newList: List<DvrDevice>) {
        devices = newList
        store.saveDevices(newList)
    }

    val full = fullscreen
    if (full != null) {
        BackHandler { fullscreen = null }
        Column(Modifier.fillMaxSize().background(Color.Black)) {
            TextButton(onClick = { fullscreen = null }) { Text("← Back") }
            CameraPlayer(
                url = full.first.rtspUrl(full.second.number, 0),
                modifier = Modifier.fillMaxSize()
            )
        }
        return
    }

    if (showSettings) {
        SettingsScreen(
            initial = settings,
            onBack = { showSettings = false },
            onSave = {
                settings = it
                store.saveSettings(it)
                showSettings = false
            }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nozor • Dahua XVR") },
                actions = {
                    TextButton(onClick = { showSettings = true }) { Text("Settings") }
                    TextButton(onClick = { showAdd = true; editing = null }) { Text("+ DVR") }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(8.dp)) {
            if (devices.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No DVR added. Tap + DVR to add your Dahua XVR.")
                }
            } else {
                devices.forEach { dvr ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${dvr.name}  •  ${dvr.host}", modifier = Modifier.weight(1f))
                        TextButton(onClick = { editing = dvr; showAdd = true }) { Text("Edit") }
                        TextButton(onClick = { persist(devices.filterNot { it.id == dvr.id }) }) {
                            Text("Remove", color = Color.Red)
                        }
                    }
                    val activeChannels = dvr.channels.filter { it.enabled }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxWidth().heightIn(max = 900.dp)
                    ) {
                        items(activeChannels, key = { "${dvr.id}-${it.number}" }) { channel ->
                            CameraTile(device = dvr, channel = channel,
                                onOpen = { fullscreen = dvr to channel })
                        }
                    }
                    Divider(Modifier.padding(vertical = 8.dp))
                }
            }
        }
    }

    if (showAdd) {
        DvrDialog(
            initial = editing,
            onDismiss = { showAdd = false; editing = null },
            onSave = { updated ->
                val list = if (devices.any { it.id == updated.id }) {
                    devices.map { if (it.id == updated.id) updated else it }
                } else devices + updated
                persist(list)
                showAdd = false
                editing = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DvrDialog(initial: DvrDevice?, onDismiss: () -> Unit, onSave: (DvrDevice) -> Unit) {
    var name by remember(initial) { mutableStateOf(initial?.name ?: "Dahua XVR") }
    var host by remember(initial) { mutableStateOf(initial?.host ?: "") }
    var rtspPort by remember(initial) { mutableStateOf((initial?.rtspPort ?: 554).toString()) }
    var httpPort by remember(initial) { mutableStateOf((initial?.httpPort ?: 80).toString()) }
    var username by remember(initial) { mutableStateOf(initial?.username ?: "admin") }
    var password by remember(initial) { mutableStateOf(initial?.password ?: "") }
    var channelNames by remember(initial) {
        mutableStateOf((1..4).map { n -> initial?.channels?.firstOrNull { it.number == n }?.name ?: "Channel $n" })
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Dahua DVR" else "Edit DVR") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("DVR name") }, singleLine = true)
                OutlinedTextField(host, { host = it }, label = { Text("IP address / DDNS") }, singleLine = true)
                OutlinedTextField(rtspPort, { rtspPort = it }, label = { Text("RTSP port (default 554)") }, singleLine = true)
                OutlinedTextField(httpPort, { httpPort = it }, label = { Text("HTTP port (default 80)") }, singleLine = true)
                OutlinedTextField(username, { username = it }, label = { Text("Username") }, singleLine = true)
                OutlinedTextField(password, { password = it }, label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(), singleLine = true)
                Text("Four DVR channels")
                (1..4).forEach { n ->
                    OutlinedTextField(
                        value = channelNames[n - 1],
                        onValueChange = { v -> channelNames = channelNames.toMutableList().also { it[n - 1] = v } },
                        label = { Text("Channel $n name") }, singleLine = true
                    )
                }
                Text("Use the DVR's actual RTSP port and account. Do not expose RTSP/HTTP ports publicly without a VPN or firewall.", style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val port = rtspPort.toIntOrNull()
                val http = httpPort.toIntOrNull()
                if (name.isNotBlank() && host.isNotBlank() && port != null && port in 1..65535 && http != null && http in 1..65535) {
                    val channels = (1..4).map { n ->
                        val old = initial?.channels?.firstOrNull { it.number == n }
                        CameraChannel(n, channelNames[n - 1].ifBlank { "Channel $n" }, old?.enabled ?: true)
                    }
                    onSave(DvrDevice(
                        id = initial?.id ?: UUID.randomUUID().toString(),
                        name = name.trim(), host = host.trim(), rtspPort = port, httpPort = http,
                        username = username.trim(), password = password, channelCount = 4, channels = channels
                    ))
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
