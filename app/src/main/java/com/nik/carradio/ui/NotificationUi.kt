package com.nik.carradio.ui

import android.content.Context
import android.text.format.DateUtils
import android.view.View
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nik.carradio.core.NotificationShade
import com.nik.carradio.service.NotifItem
import com.nik.carradio.service.NotificationReader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Click and long-press handlers for a "notifications" button: shade, and quick settings on long press. */
class NotificationActions(val open: () -> Unit, val quickSettings: () -> Unit)

@Composable
fun rememberNotificationActions(): NotificationActions {
    val ctx = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    return remember(ctx, view, scope) {
        NotificationActions({ openNotifications(ctx, view, scope, false) }, { openNotifications(ctx, view, scope, true) })
    }
}

/**
 * Tries the system shade first. When it opens, Car Radio's window loses focus; if the window
 * still has focus shortly after, the firmware blocked it and Car Radio's own list opens instead.
 * The result is remembered, so later taps open the right thing at once.
 */
fun openNotifications(ctx: Context, view: View, scope: CoroutineScope, quickSettings: Boolean) {
    if (!quickSettings && NotificationShade.systemWorks(ctx) == false) { NotificationShade.panelOpen.value = true; return }
    if (!NotificationShade.expandSystem(ctx, quickSettings)) {
        if (!quickSettings) { NotificationShade.setSystemWorks(ctx, false); NotificationShade.panelOpen.value = true }
        return
    }
    scope.launch {
        delay(900)
        val opened = !view.hasWindowFocus()
        if (quickSettings) { if (!opened) Toast.makeText(ctx, "Quick settings are blocked on this unit", Toast.LENGTH_SHORT).show(); return@launch }
        NotificationShade.setSystemWorks(ctx, opened)
        if (!opened) NotificationShade.panelOpen.value = true
    }
}

/** Car Radio's own notification list, shown where the unit's system shade is blocked. */
@Composable
fun NotificationPanelHost() {
    val open by NotificationShade.panelOpen.collectAsState()
    if (open) NotificationPanel { NotificationShade.panelOpen.value = false }
}

@Composable
private fun NotificationPanel(onClose: () -> Unit) {
    val ctx = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val items by NotificationReader.items.collectAsState()
    val connected by NotificationReader.connected.collectAsState()
    var noSettings by remember { mutableStateOf(false) }
    val allowed = connected || NotificationShade.listenerAllowed(ctx)
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Notifications") },
        confirmButton = { TextButton(onClick = onClose) { Text("Close", fontSize = 18.sp) } },
        dismissButton = {
            Row {
                TextButton(onClick = {
                    // Test the system shade again (e.g. after changing a firmware setting).
                    NotificationShade.setSystemWorks(ctx, null); onClose(); openNotifications(ctx, view, scope, false)
                }) { Text("Try system shade", fontSize = 16.sp) }
                if (allowed && items.any { it.clearable }) TextButton(onClick = { NotificationReader.dismissAll() }) { Text("Clear all", fontSize = 16.sp) }
            }
        },
        text = {
            when {
                !allowed -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("This unit's firmware blocks Android's notification shade, so Car Radio can show the notifications itself.", fontSize = 17.sp)
                    Text("Allow \"Notification access\" for Car Radio once. Nothing is stored or sent anywhere.", fontSize = 17.sp, color = Grey)
                    PillButton("Allow notification access", selected = true) {
                        if (!NotificationShade.openAccessSettings(ctx)) noSettings = true
                    }
                    if (noSettings) {
                        Text("The settings screen is missing on this unit. Grant it from a computer with adb:", fontSize = 15.sp, color = Amber)
                        Text(NotificationShade.adbGrantCommand(ctx), fontSize = 13.sp)
                        PillButton("Copy command") { copyText(ctx, NotificationShade.adbGrantCommand(ctx)) }
                    }
                }
                !connected -> Text("Connecting to notifications… If this stays empty, turn Car Radio's notification access off and on again.", fontSize = 17.sp, color = Grey)
                items.isEmpty() -> Text("No notifications", fontSize = 18.sp, color = Grey)
                else -> LazyColumn(Modifier.heightIn(max = 420.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items, key = { it.key }) { n -> NotificationRow(n) { NotificationReader.open(n); onClose() } }
                }
            }
        },
    )
}

@Composable
private fun NotificationRow(n: NotifItem, onOpen: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().heightIn(min = 72.dp).background(c.surfaceVariant, RoundedCornerShape(14.dp))
        .combinedClickableCompat(onClick = onOpen).padding(start = 14.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(n.app, fontSize = 13.sp, color = Grey, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                Spacer(Modifier.width(8.dp))
                Text(DateUtils.getRelativeTimeSpanString(n.time, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS).toString(), fontSize = 13.sp, color = Grey, maxLines = 1)
            }
            if (n.title.isNotBlank()) Text(n.title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (n.text.isNotBlank()) Text(n.text, fontSize = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        if (n.clearable) Box(Modifier.size(56.dp).combinedClickableCompat(onClick = { NotificationReader.dismiss(n) }), contentAlignment = Alignment.Center) {
            Text("✕", fontSize = 20.sp, color = Grey)
        } else Spacer(Modifier.width(14.dp))
    }
}
