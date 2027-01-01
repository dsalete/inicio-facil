package com.familia.inicio

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.RippleDrawable
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.text.InputType
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Calendar
import java.util.Locale

private const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
private const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

private val DAYS = arrayOf("Domingo", "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado")
private val MONTHS = arrayOf(
    "enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
)

class MainActivity : Activity() {

    private var lastTap = 0L
    private var homeScroll: ScrollView? = null
    private var savedScroll = 0
    private var hintAnimator: ObjectAnimator? = null
    private val handler = Handler(Looper.getMainLooper())
    private var timeView: TextView? = null
    private var dateView: TextView? = null
    private var resumed = false

    private val ticker = object : Runnable {
        override fun run() {
            updateClock()
            refreshWeather()
            handler.postDelayed(this, 1000)
        }
    }

    // Pide el tiempo si toca (cada 30 minutos); al llegar, redibuja la tarjeta.
    private fun refreshWeather() {
        Weather.refresh(this) { if (resumed && !isFinishing) buildScreen() }
    }

    override fun onResume() {
        super.onResume()
        resumed = true
        buildScreen()
        handler.removeCallbacks(ticker)
        ticker.run()
        Updater.checkIfDue(this)
        GameIcon.refresh(this) { if (resumed && !isFinishing) buildScreen() }
    }

    override fun onPause() {
        super.onPause()
        resumed = false
        hintAnimator?.cancel()
        hintAnimator = null
        handler.removeCallbacks(ticker)
    }

    // Al salir a otra app, Inicio vuelve arriba.
    override fun onStop() {
        super.onStop()
        savedScroll = 0
        homeScroll?.scrollTo(0, 0)
    }

    // Es la pantalla de inicio: el botón Atrás no hace nada.
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun updateClock() {
        val cal = Calendar.getInstance()
        timeView?.text = String.format(
            Locale.US, "%02d:%02d",
            cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE)
        )
        dateView?.text = "${DAYS[cal.get(Calendar.DAY_OF_WEEK) - 1]}, " +
            "${cal.get(Calendar.DAY_OF_MONTH)} de ${MONTHS[cal.get(Calendar.MONTH)]}"
    }

    private fun buildScreen() {
        val scale = Prefs.textScalePercent(this) / 100f
        val landscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val surface = Prefs.background(this)
        val ink = if (Color.luminance(surface) > 0.179f) ContactUi.ink else Color.WHITE
        ContactUi.applyBars(this, surface)

        hintAnimator?.cancel()
        hintAnimator = null
        val previousScroll = homeScroll?.scrollY ?: savedScroll
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            fitsSystemWindows = true
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(surface)
            setPadding(dp(10), 0, dp(10), dp(6))
        }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, dp(12), 0, dp(6))
        }

        // Fecha encima de la hora dentro de la tarjeta clara.
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        val time = TextView(this).apply {
            textSize = if (landscape) 56f else 92f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(ink)
            gravity = Gravity.CENTER
            includeFontPadding = false
        }
        val date = TextView(this).apply {
            textSize = 22f * scale
            setTextColor(ink)
            gravity = Gravity.CENTER
        }
        header.addView(date)
        header.addView(time)
        timeView = time
        dateView = date
        updateClock()
        card.addView(header, LinearLayout.LayoutParams(MATCH, WRAP).apply {
            setMargins(0, dp(0), 0, dp(2))
        })

        val weather = Weather.cached(this)
        val weatherInfo = weather?.let { Weather.info(it.code, it.isDay) }
        val weatherLine = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, dp(18))
        }
        val weatherIcon = TextView(this).apply {
            text = weatherInfo?.first ?: "☀️"
            textSize = 24f
            gravity = Gravity.CENTER
        }
        val weatherTemp = TextView(this).apply {
            text = weather?.let { "${it.temp}°" } ?: "--°"
            textSize = 28f * scale
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(ink)
            setPadding(dp(8), 0, dp(8), 0)
        }
        val weatherDescription = TextView(this).apply {
            text = weatherInfo?.second ?: if (Weather.hasPermission(this@MainActivity)) "Sin datos" else "Activar tiempo"
            textSize = 18f * scale
            setTextColor(if (Color.luminance(surface) > 0.179f) ContactUi.soft else Color.LTGRAY)
        }
        weatherLine.addView(weatherIcon)
        weatherLine.addView(weatherTemp)
        weatherLine.addView(weatherDescription)
        weatherLine.setOnClickListener { startActivity(Intent(this, WeatherActivity::class.java)) }
        if (Prefs.visible(this, "tiempo")) card.addView(weatherLine, LinearLayout.LayoutParams(MATCH, WRAP))

        // Todas las tarjetas en una cuadrícula desplazable; Ajustes siempre al final.
        val cols = if (landscape) 4 else 2
        val items = Tiles.ordered(this).filter { it.id != "tiempo" && Prefs.visible(this, it.id) } + Tiles.settings
        val rowsUsed = maxOf(1, (items.size + cols - 1) / cols)

        val grid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        for (r in 0 until rowsUsed) {
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            for (col in 0 until cols) {
                val idx = r * cols + col
                if (idx < items.size) {
                    row.addView(
                        tileView(items[idx], scale),
                        LinearLayout.LayoutParams(0, MATCH, 1f).apply {
                            setMargins(dp(6), dp(6), dp(6), dp(6))
                        }
                    )
                } else {
                    row.addView(View(this), LinearLayout.LayoutParams(0, MATCH, 1f))
                }
            }
            grid.addView(row, LinearLayout.LayoutParams(MATCH, dp(if (landscape) 146 else (resources.configuration.screenWidthDp * 0.40f).toInt().coerceIn(132, 170))))
        }
        card.addView(grid, LinearLayout.LayoutParams(MATCH, WRAP))
        root.addView(card, LinearLayout.LayoutParams(MATCH, WRAP).apply {
            setMargins(0, 0, 0, 0)
        })

        scroll.addView(root, android.widget.FrameLayout.LayoutParams(MATCH, WRAP))
        homeScroll = scroll
        val screen = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(surface)
            fitsSystemWindows = true
        }
        scroll.fitsSystemWindows = false
        screen.addView(scroll, LinearLayout.LayoutParams(MATCH, 0, 1f))
        val hint = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            visibility = View.INVISIBLE
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        hint.addView(TextView(this).apply {
            text = "Desliza hacia abajo"
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(if (Color.luminance(surface) > 0.179f) ContactUi.soft else Color.WHITE)
        })
        val arrows = object : View(this) {
            private val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                color = Prefs.accent(this@MainActivity)
                strokeWidth = dp(3).toFloat()
                strokeCap = android.graphics.Paint.Cap.ROUND
            }
            override fun onDraw(canvas: android.graphics.Canvas) {
                val x = width / 2f
                for (y in listOf(dp(3).toFloat(), dp(12).toFloat())) {
                    canvas.drawLine(x-dp(10),y,x,y+dp(8),paint)
                    canvas.drawLine(x,y+dp(8),x+dp(10),y,paint)
                }
            }
        }
        hint.addView(arrows, LinearLayout.LayoutParams(MATCH, dp(26)))
        if (Prefs.scrollHint(this)) {
            screen.addView(hint, LinearLayout.LayoutParams(MATCH, dp(54)))
            fun updateHint() {
                if (homeScroll !== scroll || !resumed) return
                val show = scroll.canScrollVertically(1)
                hint.visibility = if (show) View.VISIBLE else View.INVISIBLE
                if (show && hintAnimator == null) {
                    hintAnimator = ObjectAnimator.ofFloat(arrows, "translationY", 0f, dp(3).toFloat()).apply {
                        duration = 700
                        repeatCount = ValueAnimator.INFINITE
                        repeatMode = ValueAnimator.REVERSE
                        start()
                    }
                } else if (!show) {
                    hintAnimator?.cancel()
                    hintAnimator = null
                    arrows.translationY = 0f
                }
            }
            scroll.setOnScrollChangeListener { _, _, _, _, _ -> updateHint() }
            scroll.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> updateHint() }
            scroll.post { updateHint() }
        }
        setContentView(screen)
        scroll.post { if (homeScroll === scroll) scroll.scrollTo(0, previousScroll) }
    }

    /** ¿El icono ya trae fondo propio (adaptativo, o imagen que llena el cuadro)? */
    private fun hasOwnBackground(d: Drawable): Boolean {
        if (d is AdaptiveIconDrawable) return true
        if (d is BitmapDrawable) {
            try {
                return bitmapFillsSquare(d)
            } catch (e: Exception) {
                return false
            }
        }
        return false
    }

    private fun bitmapFillsSquare(d: BitmapDrawable): Boolean {
        val b = d.bitmap ?: return false
        val w = b.width
        val h = b.height
        if (w < 8 || h < 8) return false
        val pts = arrayOf(
            intArrayOf(w / 2, 3), intArrayOf(w / 2, h - 4),
            intArrayOf(3, h / 2), intArrayOf(w - 4, h / 2)
        )
        var opaque = 0
        for (p in pts) {
            if (Color.alpha(b.getPixel(p[0], p[1])) > 200) opaque++
        }
        return opaque >= 3
    }

    /** Un botón: icono grande (el original de la app) arriba y el nombre debajo, siempre visibles. */
    private fun tileView(t: Tile, scale: Float): View {
        if (t.id == "tiempo") return weatherTile(t, scale)
        val tileColor = Color.rgb(255, 255, 255)
        val bg = ContactUi.rounded(tileColor, dp(24))
        val ripple = RippleDrawable(
            ColorStateList.valueOf(Color.argb(24, 0, 0, 0)), bg, null
        )
        val icon: Drawable? = try {
            t.iconOf?.invoke(this)
        } catch (e: Exception) {
            null
        }

        val tile = LinearLayout(this)
        tile.orientation = LinearLayout.VERTICAL
        tile.gravity = Gravity.CENTER_HORIZONTAL
        tile.background = ripple
        tile.elevation = 0f
        tile.setPadding(dp(8), dp(10), dp(8), dp(8))

        // Icono centrado en un cuadrado de color, como en el boceto aprobado.
        val box = FrameLayout(this)
        val iconSurface = FrameLayout(this).apply {
            background = ContactUi.rounded(t.color, dp(18))
        }
        val iconSide = dp(72)
        if (icon != null) {
            val iv = ImageView(this).apply {
                setImageDrawable(icon)
                scaleType = ImageView.ScaleType.FIT_CENTER
                if (!hasOwnBackground(icon)) {
                    setPadding(dp(5), dp(5), dp(5), dp(5))
                }
            }
            val iconSize = (iconSide * 0.68f).toInt()
            iconSurface.addView(iv, FrameLayout.LayoutParams(iconSize, iconSize, Gravity.CENTER))
        } else if (ContactUi.tileGlyph(this, t) != null) {
            val glyphSide = (iconSide * 0.60f).toInt()
            iconSurface.addView(ContactUi.tileGlyph(this, t)!!, FrameLayout.LayoutParams(glyphSide, glyphSide, Gravity.CENTER))
        } else {
            val tv = TextView(this).apply {
                text = t.emoji
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                setAutoSizeTextTypeUniformWithConfiguration(20, 80, 2, TypedValue.COMPLEX_UNIT_SP)
            }
            iconSurface.addView(tv, FrameLayout.LayoutParams(MATCH, MATCH, Gravity.CENTER))
        }
        box.addView(iconSurface, FrameLayout.LayoutParams(iconSide, iconSide, Gravity.CENTER))
        tile.addView(box, LinearLayout.LayoutParams(MATCH, 0, 1f))

        val label = TextView(this)
        label.text = t.label
        label.textSize = 20f * scale
        label.setTypeface(label.typeface, Typeface.NORMAL)
        label.setTextColor(Color.rgb(29, 34, 43))
        label.gravity = Gravity.CENTER
        label.maxLines = 1
        label.ellipsize = TextUtils.TruncateAt.END
        label.setPadding(0, dp(6), 0, 0)
        tile.addView(label, LinearLayout.LayoutParams(MATCH, WRAP))

        tile.setOnClickListener { open(t) }
        return tile
    }

    /** Tarjeta del tiempo: emoji del estado, temperatura grande y el nombre del estado. */
    private fun weatherTile(t: Tile, scale: Float): View {
        val w = Weather.cached(this)
        val emoji: String
        val name: String
        if (w != null) {
            val info = Weather.info(w.code, w.isDay)
            emoji = info.first
            name = info.second
        } else {
            emoji = t.emoji
            name = if (Weather.hasPermission(this)) "Tiempo" else "Activar"
        }
        val bg = ContactUi.rounded(Color.rgb(255, 255, 255), dp(24))
        val ripple = RippleDrawable(
            ColorStateList.valueOf(Color.argb(90, 255, 255, 255)), bg, null
        )
        val tile = LinearLayout(this)
        tile.orientation = LinearLayout.VERTICAL
        tile.gravity = Gravity.CENTER_HORIZONTAL
        tile.background = ripple
        tile.elevation = dp(4).toFloat()
        tile.setPadding(dp(8), dp(10), dp(8), dp(8))

        val emo = TextView(this)
        emo.text = emoji
        emo.setTextColor(Color.WHITE)
        emo.gravity = Gravity.CENTER
        emo.setAutoSizeTextTypeUniformWithConfiguration(20, 80, 2, TypedValue.COMPLEX_UNIT_SP)
        tile.addView(emo, LinearLayout.LayoutParams(MATCH, 0, 1f))

        val temp = TextView(this)
        temp.text = if (w != null) "${w.temp}°" else "--"
        temp.textSize = 40f * scale
        temp.setTypeface(temp.typeface, Typeface.BOLD)
        temp.setTextColor(Color.rgb(29, 34, 43))
        temp.gravity = Gravity.CENTER
        temp.maxLines = 1
        temp.includeFontPadding = false
        tile.addView(temp, LinearLayout.LayoutParams(MATCH, WRAP))

        val label = TextView(this)
        label.text = name
        label.textSize = 22f * scale
        label.setTypeface(label.typeface, Typeface.BOLD)
        label.setTextColor(Color.rgb(29, 34, 43))
        label.gravity = Gravity.CENTER
        label.maxLines = 1
        label.ellipsize = TextUtils.TruncateAt.END
        label.setPadding(0, dp(4), 0, 0)
        tile.addView(label, LinearLayout.LayoutParams(MATCH, WRAP))

        tile.setOnClickListener { open(t) }
        return tile
    }

    private fun open(t: Tile) {
        // Ignora toques repetidos (por temblor o doble toque sin querer).
        val now = SystemClock.elapsedRealtime()
        if (now - lastTap < Prefs.debounceMs(this)) return
        lastTap = now

        // Ajustes pide el PIN para evitar entrar por error.
        if (t.id == Tiles.settings.id) {
            askPin()
            return
        }

        val intent = try {
            t.intent(this)
        } catch (e: Exception) {
            null
        }
        if (intent == null) {
            Toast.makeText(this, "${t.label} no está instalada en este móvil", Toast.LENGTH_LONG).show()
            return
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "No se puede abrir ${t.label}", Toast.LENGTH_LONG).show()
        }
    }

    private fun askPin() {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            hint = "PIN"
        }
        AlertDialog.Builder(this)
            .setTitle("Ajustes")
            .setMessage("Introduce el PIN")
            .setView(input)
            .setPositiveButton("Entrar") { _, _ ->
                if (input.text.toString() == Prefs.pin(this)) {
                    startActivity(Intent(this, SettingsActivity::class.java))
                } else {
                    Toast.makeText(this, "PIN incorrecto", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
