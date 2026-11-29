package com.nozor.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(
    initial: NozorSettings,
    onBack: () -> Unit,
    onSave: (NozorSettings) -> Unit
) {
    var motion by remember { mutableStateOf(initial.motionAlerts) }
    var human by remember { mutableStateOf(initial.humanAlerts) }
    var offline by remember { mutableStateOf(initial.offlineAlerts) }
    var sound by remember { mutableStateOf(initial.notificationSound) }
    var sensitivity by remember { mutableFloatStateOf(initial.motionSensitivity.toFloat()) }
    var irAuto by remember { mutableStateOf(initial.irAutoPreference) }
    var lightAuto by remember { mutableStateOf(initial.lightAutoPreference) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row {
            Text("Advanced Settings", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            TextButton(onClick = onBack) { Text("Back") }
        }
        Text("Alerts (app preferences)", style = MaterialTheme.typography.titleMedium)
        SettingSwitch("Motion detection alert", motion) { motion = it }
        SettingSwitch("Human detection alert", human) { human = it }
        SettingSwitch("DVR / camera offline alert", offline) { offline = it }
        SettingSwitch("Notification sound", sound) { sound = it }

        Divider()
        Text("Motion sensitivity preference: ${sensitivity.toInt()}%", style = MaterialTheme.typography.titleMedium)
        Slider(value = sensitivity, onValueChange = { sensitivity = it }, valueRange = 1f..100f)

        Divider()
        Text("Night mode preferences", style = MaterialTheme.typography.titleMedium)
        SettingSwitch("IR mode preference: Auto", irAuto) { irAuto = it }
        SettingSwitch("White light preference: Auto", lightAuto) { lightAuto = it }

        Card {
            Column(Modifier.padding(12.dp)) {
                Text("Dahua device-control note", style = MaterialTheme.typography.titleSmall)
                Text(
                    "এই স্ক্রিনের alert, sensitivity ও Auto পছন্দগুলো Nozor-এ সংরক্ষিত হয়। এগুলো এখনো DVR-এর Motion/Human Detection, IR বা Light-এ সরাসরি প্রয়োগ করে না। প্রকৃত নিয়ন্ত্রণের জন্য XVR-এর নির্দিষ্ট firmware/API, অনুমতি এবং event protocol যাচাই করে আলাদা integration দরকার।",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        Button(onClick = {
            onSave(NozorSettings(
                motionAlerts = motion, humanAlerts = human, offlineAlerts = offline,
                notificationSound = sound, motionSensitivity = sensitivity.toInt(),
                irAutoPreference = irAuto, lightAutoPreference = lightAuto
            ))
        }, modifier = Modifier.fillMaxWidth()) { Text("Save settings") }
    }
}

@Composable
private fun SettingSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
