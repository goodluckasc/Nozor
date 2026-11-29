package com.nozor.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                NozorApp()
            }
        }
    }
}

@Composable
fun NozorApp() {
    val context = LocalContext.current
    val store = remember { CameraStore(context) }
    var cameras by remember { mutableStateOf(store.load()) }
    var fullscreen by remember { mutableStateOf<Camera?>(null) }
    var showAdd by remember { mutableStateOf(false) }

    val current = fullscreen
    if (current != null) {
        BackHandler { fullscreen = null }
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            CameraPlayer(
                url = current.rtspUrl(subtype = 0),
                modifier = Modifier.fillMaxSize()
            )
        }
    } else {
        Column(
            Modifier
                .fillMaxSize()
                .background(Color(0xFF101010))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Nozor",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = { showAdd = true }) { Text("+ ক্যামেরা") }
            }

            if (cameras.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "কোনো ক্যামেরা নেই। উপরের + বাটনে চেপে যোগ করো।",
                        color = Color.White
                    )
                }
            } else {
                LazyVerticalGrid(columns = GridCells.Adaptive(minSize = 320.dp)) {
                    items(cameras, key = { it.id }) { cam ->
                        CameraTile(camera = cam, onClick = { fullscreen = cam })
                    }
                }
            }
        }
    }

    if (showAdd) {
        AddCameraDialog(
            onDismiss = { showAdd = false },
            onSave = { cam ->
                cameras = cameras + cam
                store.save(cameras)
                showAdd = false
            }
        )
    }
}

@Composable
fun AddCameraDialog(onDismiss: () -> Unit, onSave: (Camera) -> Unit) {
    var name by remember { mutableStateOf("") }
    var host by remember { mutableStateOf("") }
    var port by remember { mutableStateOf("554") }
    var user by remember { mutableStateOf("admin") }
    var pass by remember { mutableStateOf("") }
    var channel by remember { mutableStateOf("1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("নতুন ক্যামেরা") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(name, { name = it }, label = { Text("নাম (যেমন: গেট)") }, singleLine = true)
                OutlinedTextField(host, { host = it }, label = { Text("DVR এর IP বা DDNS") }, singleLine = true)
                OutlinedTextField(port, { port = it }, label = { Text("পোর্ট") }, singleLine = true)
                OutlinedTextField(user, { user = it }, label = { Text("ইউজারনেম") }, singleLine = true)
                OutlinedTextField(
                    value = pass,
                    onValueChange = { pass = it },
                    label = { Text("পাসওয়ার্ড") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )
                OutlinedTextField(channel, { channel = it }, label = { Text("চ্যানেল নম্বর") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isNotBlank() && host.isNotBlank()) {
                    onSave(
                        Camera(
                            id = UUID.randomUUID().toString(),
                            name = name.trim(),
                            host = host.trim(),
                            port = port.toIntOrNull() ?: 554,
                            username = user.trim(),
                            password = pass,
                            channel = channel.toIntOrNull() ?: 1
                        )
                    )
                }
            }) { Text("সেভ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}
