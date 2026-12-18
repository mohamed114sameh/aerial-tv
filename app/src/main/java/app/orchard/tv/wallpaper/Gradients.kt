package app.orchard.tv.wallpaper

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import androidx.core.graphics.createBitmap
import kotlin.math.sin

class GradientPreset(
    val key: String,
    val nameZh: String,
    val nameEn: String,
    internal val draw: Canvas.(w: Float, h: Float) -> Unit,
)

object Gradients {
    // Forty original, low-cost abstract mocha/bronze/champagne wallpapers.
    private val mochaPalettes = listOf(
        listOf(0xFF17110DL, 0xFF6B4934L, 0xFFC18A55L, 0xFFE6C79BL, 0xFF3A261BL),
        listOf(0xFF211710L, 0xFF8B5E3CL, 0xFFD1A16BL, 0xFFF0D8B0L, 0xFF4B3020L),
        listOf(0xFF100D0BL, 0xFF493326L, 0xFF9B6B43L, 0xFFD9B17AL, 0xFF241914L),
        listOf(0xFF2A1C14L, 0xFF70452DL, 0xFFB67A48L, 0xFFE7C18BL, 0xFF52311FL),
        listOf(0xFF1A1714L, 0xFF5B4A3BL, 0xFFB08B62L, 0xFFE3D0AEL, 0xFF30251CL),
        listOf(0xFF241A15L, 0xFF9B633FL, 0xFFD39A5EL, 0xFFF0D3A1L, 0xFF4C2D1CL),
        listOf(0xFF0F0D0BL, 0xFF3D3027L, 0xFF806047L, 0xFFC5A078L, 0xFF211812L),
        listOf(0xFF2C2119L, 0xFF765137L, 0xFFC08A56L, 0xFFEAD0A4L, 0xFF49301FL),
        listOf(0xFF181310L, 0xFF65452FL, 0xFFAD7449L, 0xFFD8B27CL, 0xFF322116L),
        listOf(0xFF211A16L, 0xFF80654EL, 0xFFC6A477L, 0xFFE8D9BDL, 0xFF403024L),
        listOf(0xFF16110EL, 0xFF573A2AL, 0xFFAA7048L, 0xFFD5A06BL, 0xFF2D1E16L),
        listOf(0xFF2A2019L, 0xFF98704DL, 0xFFD0A879L, 0xFFF1DDB8L, 0xFF503522L),
        listOf(0xFF0E0C0AL, 0xFF4A3529L, 0xFF8C6346L, 0xFFCBA47AL, 0xFF241912L),
        listOf(0xFF251B15L, 0xFF68452FL, 0xFFB17B50L, 0xFFE0B982L, 0xFF3B281DL),
        listOf(0xFF17120FL, 0xFF74513BL, 0xFFC08B5DL, 0xFFEAD0A9L, 0xFF332319L),
        listOf(0xFF2B211AL, 0xFF8B6749L, 0xFFC8A27AL, 0xFFECE0C8L, 0xFF493324L),
        listOf(0xFF14100DL, 0xFF4E3B2DL, 0xFF99714FL, 0xFFD8B78AL, 0xFF281D15L),
        listOf(0xFF211811L, 0xFF70452AL, 0xFFB97B45L, 0xFFE8B879L, 0xFF3E2819L),
        listOf(0xFF191511L, 0xFF665341L, 0xFFB49A75L, 0xFFE8D9B8L, 0xFF30271DL),
        listOf(0xFF2B211BL, 0xFF916C52L, 0xFFC9A27EL, 0xFFF0DCC0L, 0xFF4B3527L),
        listOf(0xFF130F0CL, 0xFF4B3324L, 0xFF98613BL, 0xFFD49A5FL, 0xFF261910L),
        listOf(0xFF261C16L, 0xFF7C5033L, 0xFFC28A52L, 0xFFE5BD82L, 0xFF432A1AL),
        listOf(0xFF18120EL, 0xFF5A3C2BL, 0xFF9D6843L, 0xFFD1A06DL, 0xFF302015L),
        listOf(0xFF2D2118L, 0xFF94613DL, 0xFFD09A61L, 0xFFF1D2A0L, 0xFF50321FL),
        listOf(0xFF100E0CL, 0xFF51473DL, 0xFFA38B72L, 0xFFD8C6A9L, 0xFF28211AL),
        listOf(0xFF241D17L, 0xFF78614AL, 0xFFB9A080L, 0xFFE8DCC5L, 0xFF403225L),
        listOf(0xFF17110DL, 0xFF68442CL, 0xFFB87B45L, 0xFFE0B47AL, 0xFF392317L),
        listOf(0xFF2A1D14L, 0xFF87583AL, 0xFFC18B59L, 0xFFEBD0A1L, 0xFF4B2D1BL),
        listOf(0xFF181512L, 0xFF625447L, 0xFFA9957AL, 0xFFE3D7C4L, 0xFF30271FL),
        listOf(0xFF251B12L, 0xFF8A5A34L, 0xFFC98B4EL, 0xFFF0C98CL, 0xFF4A2C18L),
        listOf(0xFF110E0BL, 0xFF443126L, 0xFF8B5F42L, 0xFFC4A080L, 0xFF241912L),
        listOf(0xFF2A211AL, 0xFF82654BL, 0xFFBDA07CL, 0xFFE9D9BCL, 0xFF473426L),
        listOf(0xFF17120EL, 0xFF65412AL, 0xFFA96E40L, 0xFFD9A66CL, 0xFF342116L),
        listOf(0xFF211A14L, 0xFF75543AL, 0xFFB88A5EL, 0xFFE6CBA0L, 0xFF3E2C1FL),
        listOf(0xFF15110EL, 0xFF57483BL, 0xFF9E8266L, 0xFFD4BE9FL, 0xFF2B2119L),
        listOf(0xFF2A1C12L, 0xFF925C35L, 0xFFC9874DL, 0xFFE8B878L, 0xFF4B2C18L),
        listOf(0xFF17130FL, 0xFF6C5542L, 0xFFB49A78L, 0xFFE5D6B9L, 0xFF36291FL),
        listOf(0xFF241A13L, 0xFF805234L, 0xFFB87949L, 0xFFDEB17AL, 0xFF40271AL),
        listOf(0xFF12100DL, 0xFF514033L, 0xFF967456L, 0xFFD1B18AL, 0xFF292017L),
        listOf(0xFF2A211BL, 0xFF8A7058L, 0xFFC6AA87L, 0xFFF0E2C8L, 0xFF49372AL)
    )

    val presets = mochaPalettes.mapIndexed { index, colors ->
        val number = (index + 1).toString().padStart(2, '0')
        GradientPreset("mocha_$number", "摩卡 $number", "Mocha $number") { w, h ->
            val shift = (index % 4) * 0.035f
            glows(w, h, colors[0], listOf(
                Blob(0.18f + shift, 0.28f, 0.46f, colors[1]),
                Blob(0.78f, 0.24f + shift, 0.42f, colors[2]),
                Blob(0.54f - shift, 0.84f, 0.48f, colors[3]),
                Blob(0.94f, 0.76f, 0.34f, colors[4]),
            ))
        }
    }

    private val renamed = mapOf(
        "sunset" to "mocha_06", "ocean" to "mocha_18", "violet" to "mocha_29",
        "forest" to "mocha_19", "dune" to "mocha_24", "rose" to "mocha_10",
        "graphite" to "mocha_03", "hills_dawn" to "mocha_10", "hills_dusk" to "mocha_06",
        "hills_mist" to "mocha_19", "hills_night" to "mocha_03", "dunes_gold" to "mocha_24",
        "dunes_moon" to "mocha_25", "sea_sunset" to "mocha_18", "sea_clear" to "mocha_32",
        "waves_blue" to "mocha_18", "waves_coral" to "mocha_06", "waves_violet" to "mocha_29",
        "glow_pink" to "mocha_10", "aurora" to "mocha_03", "glow_lime" to "mocha_19",
    )

    fun byKey(key: String) = presets.firstOrNull { it.key == (renamed[key] ?: key) }
    fun currentKey(key: String) = renamed[key] ?: key
    val autoThumb get() = byKey("mocha_03")!!

    fun render(preset: GradientPreset, width: Int, height: Int): Bitmap {
        val out = createBitmap(width, height)
        Canvas(out).apply { preset.draw(this, width.toFloat(), height.toFloat()) }
        Images.dither(out)
        return out
    }

    internal class Blob(val x: Float, val y: Float, val r: Float, val color: Long)

    private fun sky(vararg c: Long) = c.map { it.toInt() }.toIntArray()
    private fun paint(shader: Shader) = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.shader = shader }
    private fun vertical(y0: Float, y1: Float, colors: IntArray) =
        LinearGradient(0f, y0, 0f, y1, colors, null, Shader.TileMode.CLAMP)
    private fun pair(p: Pair<Long, Long>) = intArrayOf(p.first.toInt(), p.second.toInt())

    private fun Canvas.glowAt(w: Float, h: Float, x: Float, y: Float, r: Float, color: Long, alpha: Float) {
        val c = color.toInt()
        val a = (alpha * 255).toInt() shl 24
        drawRect(0f, 0f, w, h, paint(RadialGradient(x, y, r, (c and 0xFFFFFF) or a, c and 0xFFFFFF, Shader.TileMode.CLAMP)))
    }

    private fun ridge(w: Float, h: Float, base: Float, amp: Float, seed: Int, crestOnly: Boolean = false): Path {
        var s = seed.toLong()
        fun r(): Float { s = (s * 16807) % 2147483647; return s / 2147483647f }
        val ph = floatArrayOf(r() * 6, r() * 6, r() * 6)
        val f = floatArrayOf(1.3f + r(), 3 + r() * 2, 7 + r() * 3)
        return Path().apply {
            val steps = 240
            for (i in 0..steps) {
                val t = i / steps.toFloat()
                val y = base + amp * (sin(t * f[0] + ph[0]) * 0.6f + sin(t * f[1] + ph[1]) * 0.28f + sin(t * f[2] + ph[2]) * 0.12f)
                if (i == 0) {
                    if (crestOnly) moveTo(0f, y) else { moveTo(0f, h); lineTo(0f, y) }
                } else lineTo(t * w, y)
            }
            if (!crestOnly) { lineTo(w, h); close() }
        }
    }

    private fun Canvas.glows(w: Float, h: Float, base: Long, blobs: List<Blob>) {
        val sw = 160
        val sh = 90
        val small = createBitmap(sw, sh)
        Canvas(small).apply {
            drawColor(base.toInt())
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            for (b in blobs) {
                p.color = b.color.toInt()
                val rx = sw * b.r
                drawOval(RectF(sw * b.x - rx, sh * b.y - rx * 0.7f, sw * b.x + rx, sh * b.y + rx * 0.7f), p)
            }
        }
        val px = IntArray(sw * sh)
        small.getPixels(px, 0, sw, 0, 0, sw, sh)
        repeat(4) { Images.boxBlur(px, sw, sh, 12) }
        small.setPixels(px, 0, sw, 0, 0, sw, sh)
        drawBitmap(small, null, RectF(0f, 0f, w, h), Paint(Paint.FILTER_BITMAP_FLAG))
        small.recycle()
    }
}
