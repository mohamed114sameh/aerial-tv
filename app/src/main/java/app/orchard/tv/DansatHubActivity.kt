package app.orchard.tv

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/** A lightweight Arabic launch hub. It opens installed apps and legal free services; it does not bundle Google binaries. */
class DansatHubActivity : Activity() {
    private val bg = Color.rgb(24, 20, 18)
    private val gold = Color.rgb(205, 157, 92)
    private val cream = Color.rgb(245, 233, 215)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.setBackgroundColor(bg)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(42, 28, 42, 28)
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        root.addView(TextView(this).apply {
            text = "مركز دانسات"
            textSize = 30f
            setTextColor(gold)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        })
        root.addView(TextView(this).apply {
            text = "التطبيقات والخدمات"
            textSize = 17f
            setTextColor(cream)
            setPadding(0, 4, 0, 18)
        })
        section(root, "تطبيقات Google")
        action(root, "Google Play", { launchPackage("com.android.vending", "market://") })
        action(root, "YouTube", { launchPackage("com.google.android.youtube.tv", "https://www.youtube.com") })
        action(root, "Chrome", { launchPackage("com.android.chrome", "https://www.google.com/chrome/") })
        section(root, "مشاهدة مجانية قانونية")
        action(root, "YouTube – محتوى مجاني", { openUrl("https://www.youtube.com/") })
        action(root, "Plex – مشاهدة مجانية حسب البلد", { openUrl("https://watch.plex.tv/") })
        action(root, "Pluto TV – حسب التوفر الجغرافي", { openUrl("https://pluto.tv/") })
        section(root, "إعدادات الجهاز")
        action(root, "Wi-Fi", { openSettings(Intent(Settings.ACTION_WIFI_SETTINGS)) })
        action(root, "Bluetooth", { openSettings(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) })
        action(root, "إعدادات Android", { openSettings(Intent(Settings.ACTION_SETTINGS)) })
        action(root, "إدارة التطبيقات", { openSettings(Intent(Settings.ACTION_APPLICATION_SETTINGS)) })
        root.addView(TextView(this).apply {
            text = "ملاحظة: التطبيقات غير المثبتة تُفتح صفحتها أو متجرها إن كان متاحًا. توفر الخدمات ومحتواها يختلف حسب البلد والجهاز."
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(0, 16, 0, 0)
        })
        val scroll = ScrollView(this).apply { isFillViewport = true; addView(root) }
        setContentView(scroll)
    }

    private fun section(root: LinearLayout, title: String) {
        root.addView(TextView(this).apply {
            text = title
            textSize = 20f
            setTextColor(gold)
            setPadding(0, 18, 0, 8)
            typeface = Typeface.DEFAULT_BOLD
        })
    }

    private fun action(root: LinearLayout, label: String, run: () -> Unit) {
        root.addView(Button(this).apply {
            text = label
            textSize = 17f
            isAllCaps = false
            setTextColor(cream)
            setBackgroundColor(Color.rgb(75, 54, 42))
            minHeight = 58
            gravity = Gravity.CENTER
            isFocusable = true
            isFocusableInTouchMode = true
            setOnClickListener { run() }
        }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 64).apply {
            bottomMargin = 8
        })
    }

    private fun launchPackage(pkg: String, fallback: String) {
        val intent = packageManager.getLaunchIntentForPackage(pkg)
        try {
            if (intent != null) startActivity(intent) else openUrl(fallback)
        } catch (_: ActivityNotFoundException) { openUrl(fallback) }
    }

    private fun openUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        try { startActivity(intent) } catch (_: ActivityNotFoundException) { }
    }

    private fun openSettings(intent: Intent) {
        try { startActivity(intent) } catch (_: ActivityNotFoundException) {
            try { startActivity(Intent(Settings.ACTION_SETTINGS)) } catch (_: Exception) { }
        }
    }

    private object Settings {
        const val ACTION_WIFI_SETTINGS = android.provider.Settings.ACTION_WIFI_SETTINGS
        const val ACTION_BLUETOOTH_SETTINGS = android.provider.Settings.ACTION_BLUETOOTH_SETTINGS
        const val ACTION_SETTINGS = android.provider.Settings.ACTION_SETTINGS
        const val ACTION_APPLICATION_SETTINGS = android.provider.Settings.ACTION_APPLICATION_SETTINGS
    }
}
