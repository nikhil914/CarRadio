package com.nik.carradio.core

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Opens Android's notification shade from a button. Some head units (FYT and other AliExpress
 * units) block the swipe-down gesture or hide the status bar, but still answer the
 * StatusBarManager call that the swipe would make. Where even that is blocked, Car Radio shows
 * its own notification list, read through a NotificationListenerService.
 */
object NotificationShade {
    private const val PREFS = "notification_shade"
    private const val KEY_WORKS = "system_shade_works"   // absent = not tested yet

    /** true while Car Radio's own notification list is open. */
    val panelOpen = MutableStateFlow(false)

    /** Calls StatusBarManager.expandNotificationsPanel / expandSettingsPanel (needs EXPAND_STATUS_BAR). */
    @android.annotation.SuppressLint("WrongConstant")
    fun expandSystem(ctx: Context, quickSettings: Boolean = false): Boolean = try {
        val sbm = ctx.getSystemService("statusbar") ?: error("no statusbar service")
        val name = if (quickSettings) "expandSettingsPanel" else "expandNotificationsPanel"
        Class.forName("android.app.StatusBarManager").getMethod(name).invoke(sbm)
        AppLog.i("Notification shade: $name called")
        true
    } catch (e: Throwable) {
        AppLog.w("Notification shade: system call failed", e)
        false
    }

    /** Result of the last test: true = the system shade opened, false = it stayed closed, null = never tried. */
    fun systemWorks(ctx: Context): Boolean? {
        val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return if (p.contains(KEY_WORKS)) p.getBoolean(KEY_WORKS, false) else null
    }

    fun setSystemWorks(ctx: Context, works: Boolean?) {
        val e = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        if (works == null) e.remove(KEY_WORKS) else e.putBoolean(KEY_WORKS, works)
        e.apply()
        AppLog.i("Notification shade: system shade works = $works")
    }

    fun listenerComponent(ctx: Context) = ComponentName(ctx, com.nik.carradio.service.NotificationReader::class.java)

    /** Notification access granted to Car Radio (Settings › Apps › Special access › Notification access). */
    fun listenerAllowed(ctx: Context): Boolean {
        val flat = Settings.Secure.getString(ctx.contentResolver, "enabled_notification_listeners") ?: return false
        val me = listenerComponent(ctx)
        return flat.split(':').any { ComponentName.unflattenFromString(it) == me }
    }

    /** Opens the notification-access screen; false when the unit's firmware removed it. */
    fun openAccessSettings(ctx: Context): Boolean {
        val intents = listOf(
            Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"),
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${ctx.packageName}")),
        )
        for (i in intents) {
            try { ctx.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); return true } catch (_: Exception) {}
        }
        return false
    }

    /** For units without that screen: grant access over adb. */
    fun adbGrantCommand(ctx: Context) =
        "adb shell settings put secure enabled_notification_listeners ${listenerComponent(ctx).flattenToString()}"
}
