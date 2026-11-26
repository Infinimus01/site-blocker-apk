package com.siteblocker

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class AccessibilityWatcher : AccessibilityService() {

    companion object {
        const val TARGET_DOMAIN = "alure.world"
        const val DEBOUNCE_MS = 3000L

        // Every major browser on Samsung / Android
        val BROWSER_PACKAGES = setOf(
            "com.sec.android.app.sbrowser",   // Samsung Internet ★ primary
            "com.sec.android.app.sbrowser.beta", // Samsung Internet Beta
            "com.android.chrome",              // Google Chrome
            "com.chrome.beta",                 // Chrome Beta
            "com.chrome.dev",                  // Chrome Dev
            "org.mozilla.firefox",             // Firefox
            "org.mozilla.firefox_beta",        // Firefox Beta
            "org.mozilla.fenix",               // Firefox Nightly
            "com.brave.browser",               // Brave
            "com.brave.browser_beta",          // Brave Beta
            "com.microsoft.emmx",              // Microsoft Edge
            "com.opera.browser",               // Opera
            "com.opera.browser.beta",          // Opera Beta
            "com.opera.mini.native",           // Opera Mini
            "com.duckduckgo.mobile.android",   // DuckDuckGo
            "com.kiwibrowser.browser",         // Kiwi Browser
            "com.vivaldi.browser",             // Vivaldi
            "com.UCMobile.intl",               // UC Browser
            "com.uc.browser.en",               // UC Browser (alt)
        )

        // All known address-bar resource IDs across browsers
        val ADDRESS_BAR_IDS = listOf(
            "com.sec.android.app.sbrowser:id/location_bar_edit_text",
            "com.sec.android.app.sbrowser:id/url_bar",
            "com.android.chrome:id/url_bar",
            "com.android.chrome:id/search_box_text",
            "org.mozilla.firefox:id/url_bar_title",
            "org.mozilla.firefox:id/mozac_browser_toolbar_url_view",
            "org.mozilla.fenix:id/url_bar_title",
            "org.mozilla.fenix:id/mozac_browser_toolbar_url_view",
            "com.brave.browser:id/url_bar",
            "com.microsoft.emmx:id/url_bar",
            "com.opera.browser:id/url_field",
            "com.duckduckgo.mobile.android:id/omnibarTextInput",
            "com.kiwibrowser.browser:id/url_bar",
            "com.vivaldi.browser:id/url_bar",
        )
    }

    private var lastBlockedUrl = ""
    private var lastBlockTime = 0L

    override fun onServiceConnected() {
        serviceInfo = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                         AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
            packageNames = BROWSER_PACKAGES.toTypedArray()
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                    AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            notificationTimeout = 100
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        val pkg = event.packageName?.toString() ?: return
        if (pkg !in BROWSER_PACKAGES) return

        val url = extractUrl(rootInActiveWindow) ?: return

        if (TARGET_DOMAIN in url.lowercase()) {
            val now = System.currentTimeMillis()
            if (url == lastBlockedUrl && (now - lastBlockTime) < DEBOUNCE_MS) return
            lastBlockedUrl = url
            lastBlockTime = now
            launchLockScreen()
        }
    }

    private fun extractUrl(root: AccessibilityNodeInfo?): String? {
        root ?: return null

        // Try known address-bar IDs first (fast path)
        for (id in ADDRESS_BAR_IDS) {
            val nodes = root.findAccessibilityNodeInfosByViewId(id)
            if (nodes.isNotEmpty()) {
                val text = nodes[0].text?.toString()
                if (!text.isNullOrBlank()) return text
            }
        }

        // Fallback: walk the entire accessibility tree
        return findUrlInTree(root)
    }

    private fun findUrlInTree(node: AccessibilityNodeInfo?): String? {
        node ?: return null
        val text = node.text?.toString()
        if (!text.isNullOrBlank() && looksLikeUrl(text)) return text
        for (i in 0 until node.childCount) {
            val result = findUrlInTree(node.getChild(i))
            if (result != null) return result
        }
        return null
    }

    private fun looksLikeUrl(text: String): Boolean =
        (text.startsWith("http") || text.startsWith("www.") ||
         (text.contains(".") && !text.contains(" "))) && text.length < 300

    private fun launchLockScreen() {
        val intent = Intent(this, LockActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(intent)
    }

    override fun onInterrupt() {}
}
