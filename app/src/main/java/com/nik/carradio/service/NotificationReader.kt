package com.nik.carradio.service

import android.app.Notification
import android.app.PendingIntent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.nik.carradio.core.AppLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** One entry of Car Radio's own notification list. */
data class NotifItem(
    val key: String,
    val pkg: String,
    val app: String,
    val title: String,
    val text: String,
    val time: Long,
    val clearable: Boolean,
    val autoCancel: Boolean,
    val contentIntent: PendingIntent?,
)

/**
 * Reads the notifications on the unit so Car Radio can list them when the system shade is
 * blocked by the firmware. Only active once the user allows notification access. Nothing is
 * stored or sent anywhere.
 */
class NotificationReader : NotificationListenerService() {
    override fun onListenerConnected() { instance = this; connectedFlow.value = true; refresh() }
    override fun onListenerDisconnected() { if (instance === this) instance = null; connectedFlow.value = false }
    override fun onDestroy() { if (instance === this) { instance = null; connectedFlow.value = false }; super.onDestroy() }
    override fun onNotificationPosted(sbn: StatusBarNotification?) = refresh()
    override fun onNotificationRemoved(sbn: StatusBarNotification?) = refresh()

    private fun refresh() {
        val list = runCatching { activeNotifications?.toList().orEmpty() }.getOrElse { AppLog.w("Notification list failed", it); emptyList() }
        itemsFlow.value = list
            .filter { it.notification.flags and Notification.FLAG_GROUP_SUMMARY == 0 }
            .map { toItem(it) }
            .filter { it.title.isNotBlank() || it.text.isNotBlank() }
            .sortedByDescending { it.time }
    }

    private fun toItem(sbn: StatusBarNotification): NotifItem {
        val n = sbn.notification
        val ex = n.extras
        val app = runCatching { packageManager.getApplicationLabel(packageManager.getApplicationInfo(sbn.packageName, 0)).toString() }.getOrDefault(sbn.packageName)
        val title = ex?.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = (ex?.getCharSequence(Notification.EXTRA_BIG_TEXT) ?: ex?.getCharSequence(Notification.EXTRA_TEXT) ?: n.tickerText)?.toString().orEmpty()
        return NotifItem(sbn.key, sbn.packageName, app, title, text, sbn.postTime, sbn.isClearable,
            n.flags and Notification.FLAG_AUTO_CANCEL != 0, n.contentIntent)
    }

    companion object {
        private var instance: NotificationReader? = null
        private val itemsFlow = MutableStateFlow<List<NotifItem>>(emptyList())
        private val connectedFlow = MutableStateFlow(false)
        val items: StateFlow<List<NotifItem>> = itemsFlow
        val connected: StateFlow<Boolean> = connectedFlow

        /** Opens what the notification points at, like a tap in the shade. */
        fun open(item: NotifItem) {
            try { item.contentIntent?.send() } catch (e: Exception) { AppLog.w("Notification open failed", e) }
            if (item.autoCancel && item.clearable) dismiss(item)
        }

        fun dismiss(item: NotifItem) { runCatching { instance?.cancelNotification(item.key) } }
        fun dismissAll() { runCatching { instance?.cancelAllNotifications() } }
    }
}
