package com.sync.xxx

import android.webkit.JavascriptInterface
import com.google.firebase.messaging.FirebaseMessaging

/**
 * Jembatan dari index.html ke native: window.AppNotif
 */
class AppNotifBridge(private val act: MainActivity) {

    @JavascriptInterface
    fun getToken(): String = NotifHelper.savedToken(act) ?: ""

    @JavascriptInterface
    fun requestToken() {
        try {
            FirebaseMessaging.getInstance().token.addOnSuccessListener { t ->
                NotifHelper.saveToken(act, t)
                MainActivity.pushTokenToWeb(t)
            }
        } catch (_: Exception) {
            // google-services.json belum ada: FCM dilewati
        }
    }

    @JavascriptInterface
    fun canNotify(): Boolean = NotifHelper.canPost(act)

    @JavascriptInterface
    fun requestPermission() {
        act.runOnUiThread { act.requestNotifPermission() }
    }

    // Dipanggil web saat chat dibuka/ditutup
    @JavascriptInterface
    fun setActiveChat(key: String) {
        NotifHelper.activeChat = key
    }

    @JavascriptInterface
    fun askNotifOnce() {
        act.runOnUiThread { act.askAllOnce() }
    }
}
