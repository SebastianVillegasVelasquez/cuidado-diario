package com.sebastian.cuidado_diario

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.sebastian.cuidado_diario.alarm.AlarmScheduler
import com.sebastian.cuidado_diario.alarm.AlarmTestLog
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

/** Temporary screen for the alarm proof. The real screens replace it. */
@Composable
fun AlarmTestScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val resources = LocalResources.current
    var resumes by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf<String?>(null) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { resumes++ }

    fun schedule(delay: Duration) {
        val at = System.currentTimeMillis() + delay.inWholeMilliseconds
        message = if (AlarmScheduler(context).scheduleTest(Instant.ofEpochMilli(at))) {
            resources.getString(R.string.test_scheduled, formatTime(at))
        } else {
            resources.getString(R.string.test_not_scheduled)
        }
    }

    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Text(stringResource(R.string.test_title), fontSize = 34.sp, lineHeight = 40.sp)
            // Permissions and timings can change while the app is not visible.
            key(resumes) { MissingPermissions() }
            BigButton(stringResource(R.string.test_in_one_minute)) { schedule(1.minutes) }
            BigButton(stringResource(R.string.test_overnight)) { schedule(8.hours) }
            message?.let { BodyText(it) }
            key(resumes) { LastResult() }
        }
    }
}

@Composable
private fun MissingPermissions() {
    val context = LocalContext.current
    val requestNotifications =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            // Once denied twice, Android no longer shows the dialog.
            if (!granted) context.openSettings(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        }
    val notifications = context.getSystemService(NotificationManager::class.java)

    if (!notifications.areNotificationsEnabled()) {
        PermissionButton(stringResource(R.string.permission_notifications)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                context.openSettings(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            }
        }
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !AlarmScheduler(context).canSchedule()) {
        PermissionButton(stringResource(R.string.permission_exact_alarm)) {
            context.openSettings(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
        }
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && !notifications.canUseFullScreenIntent()) {
        PermissionButton(stringResource(R.string.permission_full_screen)) {
            context.openSettings(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT)
        }
    }
}

@Composable
private fun LastResult() {
    val log = AlarmTestLog(LocalContext.current)
    val scheduledAt = log.scheduledAt ?: return
    Column {
        BodyText(stringResource(R.string.test_last_result))
        BodyText(stringResource(R.string.test_result_scheduled, formatTime(scheduledAt)))
        BodyText(stringResource(R.string.test_result_sound, delayText(log.soundAt, scheduledAt)))
        BodyText(stringResource(R.string.test_result_screen, delayText(log.screenAt, scheduledAt)))
        BodyText(stringResource(R.string.test_result_voice, delayText(log.voiceAt, scheduledAt)))
    }
}

@Composable
private fun delayText(at: Long?, scheduledAt: Long): String = if (at == null) {
    stringResource(R.string.test_result_missing)
} else {
    stringResource(R.string.test_result_delay, (at - scheduledAt) / 1000f)
}

@Composable
private fun BodyText(text: String) {
    Text(text, fontSize = 22.sp, lineHeight = 28.sp)
}

@Composable
private fun BigButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 96.dp),
    ) {
        Text(text, fontSize = 26.sp, lineHeight = 32.sp)
    }
}

@Composable
private fun PermissionButton(text: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Text(text, fontSize = 22.sp, lineHeight = 28.sp)
    }
}

private fun Context.openSettings(action: String) {
    val intent = Intent(action)
    if (action == Settings.ACTION_APP_NOTIFICATION_SETTINGS) {
        intent.putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
    } else {
        intent.data = "package:$packageName".toUri()
    }
    startActivity(intent)
}

private fun formatTime(millis: Long): String = DateTimeFormatter
    .ofPattern("h:mm:ss a", Locale.forLanguageTag("es-CO"))
    .format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))
