package com.smteam.smreceiver

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class ReceiverSetupActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val needsNotifications = Build.VERSION.SDK_INT >= 33
            var notificationsOkay by remember { mutableStateOf(!needsNotifications || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED) }
            var accessibilityOkay by remember { mutableStateOf(isAccessibilityEnabled()) }
            var step by remember { mutableIntStateOf(0) }
            val steps = if (needsNotifications) listOf("NOTIFICATIONS", "ACCESSIBILITY", "SCREEN SHARING") else listOf("ACCESSIBILITY", "SCREEN SHARING")
            val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { notificationsOkay = it }
            val current = steps.getOrNull(step)
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("SM REMOTE SUPPORT", style = MaterialTheme.typography.headlineSmall)
                        Text("Owner-controlled setup. Android will show its own permission screen at each step. You can stop or disable access at any time.")
                        Text("STEP " + (step + 1) + " OF " + steps.size, style = MaterialTheme.typography.labelLarge)
                        when (current) {
                            "NOTIFICATIONS" -> {
                                Text("NOTIFICATIONS", style = MaterialTheme.typography.titleLarge)
                                Text("Allow notifications so Android can show a visible status when a support service is active.")
                                Text(if (notificationsOkay) "STATUS: ALLOWED" else "STATUS: NOT ALLOWED")
                                Button(onClick = { notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }, modifier = Modifier.fillMaxWidth()) { Text("CONTINUE") }
                                OutlinedButton(onClick = { if (notificationsOkay) step++ }, modifier = Modifier.fillMaxWidth()) { Text("VERIFY & NEXT") }
                            }
                            "ACCESSIBILITY" -> {
                                Text("ACCESSIBILITY PERMISSION", style = MaterialTheme.typography.titleLarge)
                                Text("Allows an explicitly approved session to interact with eligible controls and type into ordinary editable fields. Password and secure fields are excluded. Enable SM Remote Support in Android Settings.")
                                Text(if (accessibilityOkay) "STATUS: ENABLED" else "STATUS: NOT ENABLED")
                                Button(onClick = { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }, modifier = Modifier.fillMaxWidth()) { Text("CONTINUE") }
                                OutlinedButton(onClick = { accessibilityOkay = isAccessibilityEnabled(); if (accessibilityOkay) step++ }, modifier = Modifier.fillMaxWidth()) { Text("VERIFY & NEXT") }
                            }
                            "SCREEN SHARING" -> {
                                Text("SCREEN SHARING", style = MaterialTheme.typography.titleLarge)
                                Text("Android requires a separate system confirmation every time screen sharing starts. This cannot be permanently granted during setup.")
                                Button(onClick = { step++ }, modifier = Modifier.fillMaxWidth()) { Text("CONTINUE") }
                            }
                            else -> {
                                Text("SETUP CHECKLIST COMPLETE", style = MaterialTheme.typography.titleLarge)
                                Text("No remote session is running. Each session must still be approved on this phone.")
                            }
                        }
                    }
                }
            }
        }
    }

    private fun isAccessibilityEnabled(): Boolean {
        val expected = packageName + "/" + RemoteAccessibilityService::class.java.name
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        return TextUtils.SimpleStringSplitter(':').run { setString(enabled); any { it.equals(expected, ignoreCase = true) } }
    }
}
