package com.smteam.smcontroller

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import org.json.JSONObject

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
        primary = Color(0xFF8B7CFF), secondary = Color(0xFF54D6C8),
        background = Color(0xFF0B1020), surface = Color(0xFF151D32)
    )) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            when (screen) {
                Screen.HOME -> HomeScreen({ screen = Screen.MAKE_APP }, { screen = Screen.MAKE_BLUETOOTH })
                Screen.MAKE_APP -> ModuleScreen("MAKE APP", "Create disclosed app project specifications and manage owner-approved support.", { screen = Screen.HOME }) {
                    ActionCard("APK PROJECT BUILDER", "Prepare and export a complete project specification.", Icons.Default.Build) { screen = Screen.APK_BUILDER }
                    ActionCard("REGISTERED DEVICES", "Receiver registration will be connected to the secure backend in the next stage.", Icons.Default.Devices) { screen = Screen.DEVICE_LIST }
                    ActionCard("REMOTE SUPPORT", "Visible, owner-approved support sessions only.", Icons.Default.PhoneAndroid) { screen = Screen.REMOTE_SUPPORT }
                }
                Screen.MAKE_BLUETOOTH -> BluetoothScreen { screen = Screen.HOME }
                Screen.APK_BUILDER -> ApkBuilderScreen { screen = Screen.MAKE_APP }
                Screen.DEVICE_LIST -> DetailScreen("REGISTERED DEVICES", { screen = Screen.MAKE_APP }) {
                    InfoCard("Backend registration not connected", "This list will populate after the receiver app and authenticated registration service are implemented. No device is registered by this prototype.")
                }
                Screen.REMOTE_SUPPORT -> DetailScreen("REMOTE SUPPORT", { screen = Screen.MAKE_APP }) {
                    InfoCard("Owner consent required", "The receiver must show a clear session request, obtain Android screen-capture permission, and provide an immediate Stop button.")
                    InfoCard("Android limitations", "Secure screens, password fields, protected apps, and content that blocks screen capture cannot be viewed. Touch control requires additional receiver-side accessibility/managed-device implementation and explicit user consent.")
                    Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("REMOTE SESSION — NOT IMPLEMENTED") }
                }
            }
        }
    }
}

@Composable
private fun ApkBuilderScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Business") }
    var version by remember { mutableStateOf("1.0.0") }
    var description by remember { mutableStateOf("") }
    var pages by remember { mutableStateOf("Home\nAbout\nContact") }
    var features by remember { mutableStateOf("Dashboard\nProfile\nSettings") }
    var theme by remember { mutableStateOf("Dark") }
    var logoUri by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Build a detailed app blueprint. APK compilation is a separate build stage.") }
    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                logoUri = uri.toString()
                status = "Logo selected. Its URI will be included in the project blueprint."
            } catch (_: Exception) {
                logoUri = uri.toString()
                status = "Logo selected for this session."
            }
        }
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) {
            try {
                val pageArray = org.json.JSONArray()
                pages.lines().map { it.trim() }.filter { it.isNotEmpty() }.forEach { pageArray.put(JSONObject().put("name", it).put("enabled", true)) }
                val featureArray = org.json.JSONArray()
                features.lines().map { it.trim() }.filter { it.isNotEmpty() }.forEach { featureArray.put(it) }
                val json = JSONObject()
                    .put("schemaVersion", 1)
                    .put("appName", name.trim())
                    .put("category", category.trim())
                    .put("version", version.trim())
                    .put("description", description.trim())
                    .put("theme", theme)
                    .put("logoUri", logoUri)
                    .put("pages", pageArray)
                    .put("features", featureArray)
                    .put("packagePurpose", "User-requested app project; visible features only")
                    .put("createdBy", "SM CONTROLLER")
                    .toString(2)
                context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                status = "App blueprint exported. This JSON is a build specification, not an installable APK."
            } catch (e: Exception) { status = "Export failed: ${e.message ?: "unknown error"}" }
        }
    }
    DetailScreen("MAKE APP • PROJECT BUILDER", onBack) {
        InfoCard("Create your app plan", "Define the app identity, pages and features first. The exported blueprint can be used by a later APK build pipeline.")
        OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("App name") }, singleLine = true)
        Text("App category", color = Color.LightGray)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            listOf("Business", "Income", "Education", "Tools").forEach { item ->
                FilterChip(selected = category == item, onClick = { category = item }, label = { Text(item) })
            }
        }
        OutlinedTextField(version, { version = it }, Modifier.fillMaxWidth(), label = { Text("Version") }, singleLine = true)
        OutlinedTextField(theme, { theme = it }, Modifier.fillMaxWidth(), label = { Text("Theme (e.g. Dark, Light, Pink)") }, singleLine = true)
        OutlinedTextField(description, { description = it }, Modifier.fillMaxWidth(), label = { Text("App description and purpose") }, minLines = 3)
        OutlinedTextField(pages, { pages = it }, Modifier.fillMaxWidth(), label = { Text("Pages (one page per line)") }, minLines = 4)
        OutlinedTextField(features, { features = it }, Modifier.fillMaxWidth(), label = { Text("Features (one feature per line)") }, minLines = 4)
        OutlinedButton(onClick = { logoPicker.launch(arrayOf("image/*")) }, modifier = Modifier.fillMaxWidth()) {
            Text(if (logoUri.isBlank()) "SELECT APP LOGO" else "CHANGE APP LOGO")
        }
        if (logoUri.isNotBlank()) Text("Logo selected", color = Color(0xFF54D6C8))
        Button(onClick = {
            val safeName = name.trim().replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "SM-App" }
            exportLauncher.launch("$safeName-project.json")
        }, enabled = name.isNotBlank() && version.isNotBlank() && pages.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
            Text("EXPORT APP BLUEPRINT")
        }
        InfoCard("Status", status)
        Text("Honest build status: this version creates a structured project blueprint with pages, features, theme and logo reference. It does not compile an APK yet. A real APK requires an Android template/build server and a successful build before download.", color = Color(0xFFFFD18A), style = MaterialTheme.typography.bodySmall)
    }
}

private data class BtItem(val address: String, val name: String, val bonded: Boolean)

@Suppress("MissingPermission")
@Composable
private fun BluetoothScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val adapter = remember { (context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager).adapter }
    val devices = remember { mutableStateListOf<BtItem>() }
    var status by remember { mutableStateOf("Ready. Turn on Bluetooth to begin.") }
    var scanning by remember { mutableStateOf(false) }
    fun addDevice(device: BluetoothDevice, bonded: Boolean = false) {
        val item = BtItem(device.address ?: "unknown", device.name ?: "Unknown device", bonded)
        val index = devices.indexOfFirst { it.address == item.address }
        if (index >= 0) devices[index] = item else devices.add(item)
    }
    fun hasBtPermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= 31) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
        } else ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }
    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            try {
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = context.contentResolver.getType(uri) ?: "*/*"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(share, "Send file using Bluetooth or another app"))
                status = "Choose Bluetooth in the Android share sheet, then select the paired device."
            } catch (e: Exception) { status = "Could not open file sharing: ${e.message ?: "unknown error"}" }
        }
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        if (grants.values.all { it }) status = "Permission granted. Tap SCAN DEVICES again."
        else status = "Bluetooth permission denied. Allow it in Android Settings to scan."
    }
    val receiver = remember {
        object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                when (intent?.action) {
                    BluetoothDevice.ACTION_FOUND -> {
                        val d = if (Build.VERSION.SDK_INT >= 33) intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                            else @Suppress("DEPRECATION") intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                        if (d != null) addDevice(d)
                    }
                    BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> { scanning = false; status = "Scan finished. Nearby results are listed below." }
                    BluetoothDevice.ACTION_BOND_STATE_CHANGED -> {
                        val d = if (Build.VERSION.SDK_INT >= 33) intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                            else @Suppress("DEPRECATION") intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                        if (d != null) addDevice(d, d.bondState == BluetoothDevice.BOND_BONDED)
                    }
                }
            }
        }
    }
    DisposableEffect(adapter) {
        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
            addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED)
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
        onDispose {
            try { if (adapter?.isDiscovering == true && hasBtPermissions()) adapter.cancelDiscovery() } catch (_: Exception) {}
            try { context.unregisterReceiver(receiver) } catch (_: Exception) {}
        }
    }
    LaunchedEffect(adapter) {
        if (adapter != null && hasBtPermissions()) {
            try { adapter.bondedDevices?.forEach { addDevice(it, true) } } catch (_: SecurityException) {}
        }
    }
    DetailScreen("MAKE BLUETOOTH", onBack) {
        InfoCard("Bluetooth device manager", "Scan nearby Bluetooth devices and pair using Android's system pairing flow. Pairing does not enable remote screen control.")
        Text(status, color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Button(modifier = Modifier.weight(1f), onClick = {
                if (adapter == null) status = "This phone does not support Bluetooth."
                else if (!hasBtPermissions()) {
                    val permissions = if (Build.VERSION.SDK_INT >= 31) arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
                        else arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
                    permissionLauncher.launch(permissions)
                } else try {
                    if (!adapter.isEnabled) status = "Turn on Bluetooth from Android Quick Settings, then scan."
                    else {
                        devices.clear()
                        adapter.bondedDevices?.forEach { addDevice(it, true) }
                        scanning = adapter.startDiscovery()
                        status = if (scanning) "Scanning nearby devices…" else "Could not start scan. Try again."
                    }
                } catch (e: SecurityException) { status = "Bluetooth permission is required." }
            }) { Text(if (scanning) "SCANNING…" else "SCAN DEVICES") }
            OutlinedButton(onClick = {
                if (adapter != null && hasBtPermissions()) try { adapter.bondedDevices?.forEach { addDevice(it, true) }; status = "Paired device list refreshed." }
                catch (_: SecurityException) { status = "Bluetooth permission is required." }
                else status = "Grant Bluetooth permission first."
            }) { Text("REFRESH") }
        }
        OutlinedButton(onClick = { filePicker.launch(arrayOf("*/*")) }, modifier = Modifier.fillMaxWidth()) {
            Text("SELECT FILE TO SHARE")
        }
        Text("After selecting a file, choose Bluetooth from Android's share sheet and pick a paired device. Transfer progress and in-app receive support are not included yet.", color = Color(0xFFFFD18A), style = MaterialTheme.typography.bodySmall)
        if (devices.isEmpty()) InfoCard("No devices listed", "Tap SCAN DEVICES and allow Android's permission prompt.")
        devices.forEach { item ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(item.name, fontWeight = FontWeight.Bold)
                    Text(item.address, color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                    Text(if (item.bonded) "PAIRED" else "NOT PAIRED", color = if (item.bonded) Color(0xFF54D6C8) else Color(0xFFFFD18A))
                    if (!item.bonded) OutlinedButton(onClick = {
                        if (!hasBtPermissions()) status = "Grant Bluetooth permission first."
                        else try {
                            val d = adapter?.getRemoteDevice(item.address)
                            if (d?.createBond() == true) status = "Pairing request sent. Confirm on the other device."
                            else status = "Could not start pairing."
                        } catch (_: Exception) { status = "Pairing failed. Keep both devices nearby and try again." }
                    }) { Text("PAIR DEVICE") }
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
        ModuleTile("MAKE APP", "Project builder • device registration • consent-based remote support", Icons.Default.PhoneAndroid, onMakeApp)
        ModuleTile("MAKE BLUETOOTH", "Nearby scan • pairing • paired-device list", Icons.Default.Bluetooth, onBluetooth)
        Spacer(Modifier.weight(1f))
        Text("Version 1.0.0 • Development build", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
    }
}
@Composable
private fun ModuleTile(title: String, description: String, icon: ImageVector, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge); Spacer(Modifier.height(6.dp)); Text(description, color = Color.LightGray, style = MaterialTheme.typography.bodyMedium) }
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
private fun DetailScreen(title: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(topBar = { SimpleTopBar(title, onBack) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp), content = content)
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimpleTopBar(title: String, onBack: () -> Unit) {
    TopAppBar(title = { Text(title, fontWeight = FontWeight.Bold) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } })
}
@Composable
private fun ActionCard(title: String, description: String, icon: ImageVector, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
            Column { Text(title, fontWeight = FontWeight.Bold); Spacer(Modifier.height(4.dp)); Text(description, color = Color.LightGray, style = MaterialTheme.typography.bodySmall) }
        }
    }
}
@Composable
private fun InfoCard(title: String, description: String) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp)) { Text(title, fontWeight = FontWeight.Bold); Spacer(Modifier.height(6.dp)); Text(description, color = Color.LightGray, style = MaterialTheme.typography.bodyMedium) }
    }
}
