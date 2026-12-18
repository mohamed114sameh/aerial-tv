package app.orchard.tv

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.media.tv.TvContract
import android.media.tv.TvInputInfo
import android.media.tv.TvInputManager
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/** Lightweight Arabic hub with real APK selection and Android TV passthrough input discovery. */
class DansatHubActivity : Activity() {
    private val bg = Color.rgb(24, 20, 18)
    private val gold = Color.rgb(205, 157, 92)
    private val cream = Color.rgb(245, 233, 215)
    private val requestApk = 7314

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
            text = "التطبيقات والخدمات وإدارة الشاشة"
            textSize = 17f
            setTextColor(cream)
            setPadding(0, 4, 0, 18)
        })

        section(root, "تطبيقات Google")
        action(root, "Google Play", { launchPackage("com.android.vending", "https://play.google.com/store") })
        action(root, "YouTube", { launchPackage("com.google.android.youtube.tv", "https://www.youtube.com/tv") })
        action(root, "Chrome", { launchPackage("com.android.chrome", "https://www.google.com/chrome/") })

        section(root, "تثبيت التطبيقات من USB")
        action(root, "اختيار ملف APK وتثبيته", { chooseApk() })
        action(root, "إدارة التطبيقات المثبتة", { openSettings(Intent(android.provider.Settings.ACTION_APPLICATION_SETTINGS)) })

        section(root, "مداخل التلفزيون")
        addTvInputs(root)

        section(root, "مشاهدة مجانية قانونية")
        action(root, "YouTube", { openUrl("https://www.youtube.com/") })
        action(root, "شاهد – المحتوى المجاني المتاح", { openUrl("https://shahid.mbc.net/") })
        action(root, "FIFA+ – مباريات ومحتوى مجاني حسب الحقوق", { openUrl("https://www.fifa.com/fifaplus/") })

        section(root, "إعدادات الجهاز")
        action(root, "Wi-Fi", { openSettings(Intent(android.provider.Settings.ACTION_WIFI_SETTINGS)) })
        action(root, "Bluetooth", { openSettings(Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)) })
        action(root, "إعدادات Android", { openSettings(Intent(android.provider.Settings.ACTION_SETTINGS)) })

        root.addView(TextView(this).apply {
            text = "تنبيه: تثبيت APK يتطلب موافقة Android وقد يتطلب السماح بالتثبيت من هذا المصدر. ظهور مدخل HDMI والتحويل إليه يعتمدان على تعريفات الشركة المصنّعة في Firmware الشاشة."
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(0, 16, 0, 0)
        })
        setContentView(ScrollView(this).apply { isFillViewport = true; addView(root) })
    }

    private fun addTvInputs(root: LinearLayout) {
        val manager = getSystemService(android.content.Context.TV_INPUT_SERVICE) as? TvInputManager
        val inputs = runCatching { manager?.tvInputList.orEmpty() }
            .getOrDefault(emptyList())
            .filter { it.type == TvInputInfo.TYPE_HDMI }
        if (inputs.isEmpty()) {
            action(root, "فتح إعدادات مصادر التلفزيون", {
                openSettings(Intent(android.provider.Settings.ACTION_SETTINGS))
            })
            root.addView(TextView(this).apply {
                text = "النظام لم يُعلن عن مداخل HDMI لتطبيقات Android. قد تكون المداخل متاحة فقط من قائمة Source الأصلية في الريموت."
                textSize = 14f
                setTextColor(Color.LTGRAY)
                setPadding(0, 4, 0, 8)
            })
            return
        }
        inputs.forEachIndexed { index, input ->
            val label = runCatching { input.loadLabel(packageManager).toString() }
                .getOrNull()?.takeIf { it.isNotBlank() } ?: "HDMI ${index + 1}"
            action(root, label, {
                val uri = TvContract.buildChannelUriForPassthroughInput(input.id)
                val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                try { startActivity(intent) } catch (_: ActivityNotFoundException) {
                    val setup = runCatching { input.createSetupIntent() }.getOrNull()
                    if (setup != null) openSettings(setup) else openSettings(Intent(android.provider.Settings.ACTION_SETTINGS))
                }
            })
        }
    }

    private fun chooseApk() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/vnd.android.package-archive"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try { startActivityForResult(intent, requestApk) }
        catch (_: ActivityNotFoundException) {
            val fallback = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "application/vnd.android.package-archive"
                addCategory(Intent.CATEGORY_OPENABLE)
            }
            try { startActivityForResult(fallback, requestApk) } catch (_: ActivityNotFoundException) {
                openSettings(Intent(android.provider.Settings.ACTION_APPLICATION_SETTINGS))
            }
        }
    }

    @Deprecated("Uses the Android document picker for Android 9 compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != requestApk || resultCode != RESULT_OK) return
        val uri: Uri = data?.data ?: return
        val install = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try { startActivity(install) } catch (_: ActivityNotFoundException) {
            openSettings(Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).setData(Uri.parse("package:$packageName")))
        } catch (_: SecurityException) {
            openSettings(Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).setData(Uri.parse("package:$packageName")))
        }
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
            try { startActivity(Intent(android.provider.Settings.ACTION_SETTINGS)) } catch (_: Exception) { }
        }
    }
}
