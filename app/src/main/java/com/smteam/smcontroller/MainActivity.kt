package com.smteam.smcontroller

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private enum class Screen { HOME, MAKE_APP, MAKE_BLUETOOTH, DEVICE_LIST, APK_BUILDER, REMOTE_SUPPORT }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SMControllerApp() }
    }
}

@Composable
private fun SMControllerApp() {
    var screen by remember { mutableStateOf(Screen.HOME) }
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Color(0xFF8B7CFF),
        secondary = Color(0xFF54D6C8),
        background = Color(0xFF0B1020),
        surface = Color(0xFF151D32)
    )) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            when (screen) {
                Screen.HOME -> HomeScreen({ screen = Screen.MAKE_APP }, { screen = Screen.MAKE_BLUETOOTH })
                Screen.MAKE_APP -> ModuleScreen("MAKE APP", "Create app projects and manage owner-approved support sessions.", { screen = Screen.HOME }) {
                    ActionCard("APK PROJECT BUILDER", "Set app name, icon, category, version and planned pages.", Icons.Default.Build) { screen = Screen.APK_BUILDER }
                    ActionCard("REGISTERED DEVICES", "View devices whose owners completed registration and consent.", Icons.Default.Devices) { screen = Screen.DEVICE_LIST }
                    ActionCard("REMOTE SUPPORT", "Start a visible, owner-approved support session.", Icons.Default.PhoneAndroid) { screen = Screen.REMOTE_SUPPORT }
                }
                Screen.MAKE_BLUETOOTH -> ModuleScreen("MAKE BLUETOOTH", "Independent Bluetooth discovery and device management.", { screen = Screen.HOME }) {
                    InfoCard("Bluetooth manager", "Scan for nearby devices, pair through Android's system prompt, and manage connections. Bluetooth pairing does not enable remote screen control.")
                    ActionCard("DEVICE DISCOVERY", "Bluetooth scanning and pairing flow will be added here.", Icons.Default.Bluetooth) {}
                    ActionCard("FILE TRANSFER", "Transfer files only with supported, paired devices and user approval.", Icons.Default.Devices) {}
                }
                Screen.APK_BUILDER -> DetailScreen("APK PROJECT BUILDER", { screen = Screen.MAKE_APP }) {
                    var name by remember { mutableStateOf("") }
                    var category by remember { mutableStateOf("") }
                    var version by remember { mutableStateOf("1.0.0") }
                    var description by remember { mutableStateOf("") }
                    OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("App name") }, singleLine = true)
                    OutlinedTextField(category, { category = it }, Modifier.fillMaxWidth(), label = { Text("Category / project type") }, singleLine = true)
                    OutlinedTextField(version, { version = it }, Modifier.fillMaxWidth(), label = { Text("Version") }, singleLine = true)
                    OutlinedTextField(description, { description = it }, Modifier.fillMaxWidth(), label = { Text("Description and planned pages/features") }, minLines = 3)
                    InfoCard("Project draft", if (name.isBlank()) "Enter project details to prepare an app specification." else name + " • " + category.ifBlank { "No category" } + " • v" + version)
                    Text("This screen currently collects a project specification; APK compilation and download are not wired up yet.", color = Color(0xFFFFD18A), style = MaterialTheme.typography.bodySmall)
                }
                Screen.DEVICE_LIST -> DetailScreen("REGISTERED DEVICES", { screen = Screen.MAKE_APP }) {
                    InfoCard("No devices registered", "A receiver device appears here only after its owner installs the receiver app, completes registration, and grants requested permissions.")
                }
                Screen.REMOTE_SUPPORT -> DetailScreen("REMOTE SUPPORT", { screen = Screen.MAKE_APP }) {
                    InfoCard("Owner consent required", "The receiver must show a clear session request and approve screen sharing. The owner must be able to stop the session immediately.")
                    InfoCard("Android limitations", "Secure screens, password fields, protected apps, and content that blocks screen capture cannot be viewed. Some actions require explicit Android permission or may not be supported.")
                    Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("CONNECT — NOT AVAILABLE YET") }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(onMakeApp: () -> Unit, onBluetooth: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Spacer(Modifier.height(24.dp))
        Text("SM CONTROLLER", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold)
        Text("One app. Two independent toolsets.", color = Color.LightGray)
        Spacer(Modifier.height(12.dp))
        ModuleTile("MAKE APP", "APK project builder • registered devices • consent-based remote support", Icons.Default.PhoneAndroid, onMakeApp)
        ModuleTile("MAKE BLUETOOTH", "Bluetooth discovery • pairing • device management • file transfer", Icons.Default.Bluetooth, onBluetooth)
        Spacer(Modifier.weight(1f))
        Text("Version 1.0.0 • Initial development build", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ModuleTile(title: String, description: String, icon: ImageVector, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(6.dp))
                Text(description, color = Color.LightGray, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun ModuleScreen(title: String, subtitle: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(topBar = { SimpleTopBar(title, onBack) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item { Text(subtitle, color = Color.LightGray) }
            item { Column(verticalArrangement = Arrangement.spacedBy(14.dp), content = content) }
        }
    }
}

@Composable
private fun DetailScreen(title: String, onBack: () -> Unit, content: @Composable Column.() -> Unit) {
    Scaffold(topBar = { SimpleTopBar(title, onBack) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp), content = content)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimpleTopBar(title: String, onBack: () -> Unit) {
    TopAppBar(title = { Text(title, fontWeight = FontWeight.Bold) }, navigationIcon = {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
    })
}

@Composable
private fun ActionCard(title: String, description: String, icon: ImageVector, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
            Column {
                Text(title, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(description, color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, description: String) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(description, color = Color.LightGray, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
