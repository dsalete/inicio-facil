package com.familia.inicio

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.ClipData
import android.content.ClipboardManager
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.os.Build
import android.provider.ContactsContract
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Collections
import java.util.Date
import java.util.Locale

private const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
private const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

/** Ajustes solo para ti (se entra con PIN desde la pantalla de inicio). */
class SettingsActivity : Activity() {

    private val reqPick = 42
    private val reqPerm = 43

    // Pantalla que se está viendo: menu, tiles, contacts, display o more.
    private var screen = "menu"
    private var lastScreen = ""

    private lateinit var scroll: ScrollView
    private lateinit var box: LinearLayout
    private lateinit var header: LinearLayout
    private var urlInput: EditText? = null

    private val ink = ContactUi.ink
    private val soft = ContactUi.soft

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()

    private fun launch(action: String) {
        try {
            startActivity(Intent(action))
        } catch (e: Exception) {
            toast("No se puede abrir")
        }
    }

    // ---------- Piezas visuales ----------

    private fun label(s: String, size: Float, bold: Boolean = false, color: Int = ink) =
        TextView(this).apply {
            text = s
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    /** Tarjeta grande de color con emoji, título y una línea de estado. */
    private fun bigCard(
        emoji: String, title: String, sub: String, color: Int, onClick: () -> Unit
    ): View {
        val card = LinearLayout(this)
        card.orientation = LinearLayout.VERTICAL
        card.gravity = Gravity.CENTER
        card.setPadding(dp(8), dp(12), dp(8), dp(12))
        card.background = ContactUi.rounded(color, dp(24))
        card.elevation = dp(4).toFloat()
        val e = TextView(this)
        e.text = emoji
        e.textSize = 40f
        e.setTextColor(Color.WHITE)
        e.gravity = Gravity.CENTER
        card.addView(e)
        val t = TextView(this)
        t.text = title
        t.textSize = 20f
        t.setTypeface(t.typeface, Typeface.BOLD)
        t.setTextColor(Color.WHITE)
        t.gravity = Gravity.CENTER
        card.addView(t)
        if (sub.isNotEmpty()) {
            val s = TextView(this)
            s.text = sub
            s.textSize = 14f
            s.setTextColor(Color.argb(225, 255, 255, 255))
            s.gravity = Gravity.CENTER
            card.addView(s)
        }
        card.setOnClickListener { onClick() }
        return card
    }

    private fun addPair(a: View, b: View) {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        for (v in listOf(a, b)) {
            row.addView(v, LinearLayout.LayoutParams(0, MATCH, 1f).apply {
                setMargins(dp(6), dp(6), dp(6), dp(6))
            })
        }
        box.addView(row, LinearLayout.LayoutParams(MATCH, dp(158)))
    }

    /** Botón grande y redondeado de un solo color. */
    private fun bigButton(text: String, color: Int, onClick: () -> Unit) = TextView(this).apply {
        this.text = text
        textSize = 20f
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(if (Color.luminance(color) > 0.179f) Color.BLACK else Color.WHITE)
        gravity = Gravity.CENTER
        background = ContactUi.rounded(color, dp(20))
        setPadding(dp(12), dp(14), dp(12), dp(14))
        setOnClickListener { onClick() }
    }

    private fun addBig(v: View) {
        box.addView(v, LinearLayout.LayoutParams(MATCH, WRAP).apply {
            setMargins(0, dp(10), 0, dp(4))
        })
    }

    /** Botón redondo pequeño (▲ ▼ ✕). */
    private fun roundButton(text: String, color: Int, onClick: () -> Unit) = TextView(this).apply {
        this.text = text
        textSize = 18f
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(Color.WHITE)
        gravity = Gravity.CENTER
        background = ContactUi.rounded(color, dp(20))
        setOnClickListener { onClick() }
    }

    private fun addRound(row: LinearLayout, b: View) {
        row.addView(b, LinearLayout.LayoutParams(dp(42), dp(42)).apply { leftMargin = dp(6) })
    }

    /** Caja blanca redondeada donde van las filas. */
    private fun panel(): LinearLayout {
        val p = LinearLayout(this)
        p.orientation = LinearLayout.VERTICAL
        p.setPadding(dp(12), dp(8), dp(12), dp(8))
        p.background = ContactUi.rounded(Color.WHITE, dp(20))
        box.addView(p, LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(10) })
        return p
    }

    private fun rowOf(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, dp(6), 0, dp(6))
    }

    private fun divider(p: LinearLayout) {
        p.addView(View(this).apply { setBackgroundColor(Color.parseColor("#ECEFF1")) },
            LinearLayout.LayoutParams(MATCH, dp(1)))
    }

    /** Fila de opciones tipo «pastillas»: la elegida se ve marcada. */
    private fun chips(options: List<String>, selected: Int, sizes: List<Float>? = null,
                      onPick: (Int) -> Unit): View {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        options.forEachIndexed { i, o ->
            val on = i == selected
            val chip = TextView(this)
            chip.text = o
            chip.textSize = sizes?.get(i) ?: 18f
            chip.setTypeface(chip.typeface, Typeface.BOLD)
            chip.gravity = Gravity.CENTER
            chip.setTextColor(if (on && Color.luminance(Prefs.accent(this)) <= 0.179f) Color.WHITE else ink)
            chip.background = ContactUi.rounded(
                if (on) Prefs.accent(this) else Color.parseColor("#ECEEF3"), dp(16)
            )
            chip.setOnClickListener {
                onPick(i)
                render()
            }
            row.addView(chip, LinearLayout.LayoutParams(0, dp(64), 1f).apply {
                setMargins(dp(3), dp(6), dp(3), dp(6))
            })
        }
        return row
    }

    /** Cabecera fija: título a la izquierda y regreso a la derecha. */
    private fun backBar(title: String) {
        header.removeAllViews()
        header.addView(label(title, 24f, true), LinearLayout.LayoutParams(0, WRAP, 1f))
        header.addView(bigButton("← Volver", Prefs.accent(this)) {
            if (screen == "menu") finish() else go("menu")
        }, LinearLayout.LayoutParams(WRAP, WRAP).apply { leftMargin = dp(12) })
    }

    // ---------- Estructura ----------

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ContactUi.applyBars(this, Prefs.DEFAULT_BACKGROUND)
        val pad = dp(14)
        box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        scroll = ScrollView(this).apply {
            setBackgroundColor(Prefs.DEFAULT_BACKGROUND)
            fitsSystemWindows = true
            addView(box)
        }
        header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(pad, pad, pad, dp(6))
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Prefs.DEFAULT_BACKGROUND)
            fitsSystemWindows = true
            addView(header, LinearLayout.LayoutParams(MATCH, WRAP))
            addView(scroll, LinearLayout.LayoutParams(MATCH, 0, 1f))
        }
        scroll.fitsSystemWindows = false
        setContentView(root)

        askPermissions()
        render()
    }

    override fun onResume() {
        super.onResume()
        if (::box.isInitialized) {
            Updater.resumePendingInstall(this)
            if (screen == "permissions" || screen == "updates") render()
        }
    }

    override fun onPause() {
        super.onPause()
        saveUrl()
    }

    // Dentro de una sección, Atrás vuelve al menú de Ajustes.
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (screen != "menu") {
            go("menu")
        } else {
            super.onBackPressed()
        }
    }

    private fun go(s: String) {
        screen = s
        render()
    }

    private fun saveUrl() {
        val url = urlInput?.text?.toString()?.trim() ?: return
        if (url.startsWith("http://") || url.startsWith("https://")) {
            Prefs.setGamesUrl(this, url)
        }
    }

    private fun missingPermissions(): List<String> = arrayOf(
        Manifest.permission.READ_CONTACTS, Manifest.permission.CALL_PHONE,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ).filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }

    // Permisos: leer contactos (para las fotos), llamar directamente y ubicación (para el tiempo).
    private fun askPermissions() {
        val need = missingPermissions()
        if (need.isNotEmpty()) requestPermissions(need.toTypedArray(), reqPerm)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        render()
    }

    /** Dibuja la pantalla actual (se repite al cambiar algo). */
    private fun render() {
        saveUrl()
        urlInput = null
        val y = scroll.scrollY
        box.removeAllViews()
        when (screen) {
            "tiles" -> renderTiles()
            "contacts" -> renderContacts()
            "display" -> renderDisplay()
            "pulse" -> renderPulse()
            "hint" -> renderHint()
            "more" -> renderMore()
            "permissions" -> renderPermissions()
            "weather" -> renderWeather()
            "android" -> renderAndroid()
            "appearance" -> renderAppearance()
            "updates" -> renderUpdates()
            else -> renderMenu()
        }
        val keep = if (screen == lastScreen) y else 0
        lastScreen = screen
        scroll.post { scroll.scrollTo(0, keep) }
    }

    // ---------- Menú principal ----------

    private fun renderMenu() {
        backBar("Ajustes")
        fun group(title: String, items: List<Triple<String, String, String>>) {
            box.addView(label(title, 13f, true, soft).apply {
                setPadding(dp(8), dp(18), 0, 0)
            })
            val p = panel()
            items.forEachIndexed { i, item ->
                if (i > 0) divider(p)
                val row = rowOf()
                row.minimumHeight = dp(52)
                row.addView(label(item.first, 21f).apply {
                    gravity = Gravity.CENTER
                    background = ContactUi.rounded(0xFFF0F1F4.toInt(), dp(9))
                }, LinearLayout.LayoutParams(dp(36), dp(36)))
                row.addView(label(item.second, 16f), LinearLayout.LayoutParams(0, WRAP, 1f).apply {
                    leftMargin = dp(12)
                })
                row.addView(label("›", 24f, false, soft))
                row.setOnClickListener { if (item.third == "pin") changePin() else go(item.third) }
                p.addView(row)
            }
        }
        group("PERSONALIZACIÓN", listOf(
            Triple("🏠", "Accesos directos", "tiles"),
            Triple("📞", "Contactos favoritos", "contacts"),
            Triple("🔤", "Tamaño del texto", "display"),
            Triple("🎨", "Apariencia", "appearance")
        ))
        group("ACCESIBILIDAD", listOf(
            Triple("👆", "Velocidad de pulsación", "pulse"),
            Triple("↕", "Indicador de desplazamiento", "hint")
        ))
        group("CONFIGURACIÓN", listOf(
            Triple("☀", "Información meteorológica", "weather"),
            Triple("🔒", "Cambiar PIN", "pin"),
            Triple("✓", "Permisos", "permissions")
        ))
        group("SISTEMA", listOf(
            Triple("⚙", "Ajustes de Android", "android"),
            Triple("🔄", "Información y actualizaciones", "updates")
        ))
    }

    private fun renderUpdates() {
        backBar("Información y actualizaciones")
        val info = packageManager.getPackageInfo(packageName, 0)
        val identity = panel()
        val top = rowOf()
        top.gravity = Gravity.CENTER_VERTICAL
        top.addView(ImageView(this).apply {
            setImageDrawable(packageManager.getApplicationIcon(packageName))
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "Icono de Inicio fácil"
        }, LinearLayout.LayoutParams(dp(64), dp(64)))
        val names = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        names.addView(label(getString(com.familia.inicio.R.string.app_name), 21f, true))
        names.addView(label("Versión ${info.versionName ?: "Desconocida"} · compilación ${Updater.installedVersion(this)}", 15f, false, soft))
        top.addView(names, LinearLayout.LayoutParams(0, WRAP, 1f).apply { leftMargin = dp(12) })
        identity.addView(top)

        val status = panel()
        status.addView(label("Estado de las actualizaciones", 17f, true))
        status.addView(label("Última comprobación: ${formatUpdateTime(Prefs.lastUpdateCheck(this))}", 15f).apply {
            setPadding(0, dp(8), 0, dp(4))
        })
        status.addView(label("${Prefs.lastUpdateStatus(this)}${if (Updater.hasInstallPermission(this)) "" else "\n\nAndroid necesita permiso para instalar una actualización."}", 15f, false, soft))

        val automatic = panel()
        automatic.addView(Switch(this).apply {
            text = "Actualizaciones automáticas"
            textSize = 17f
            isChecked = Prefs.updateAuto(this@SettingsActivity)
            setOnCheckedChangeListener { _, enabled -> Prefs.setUpdateAuto(this@SettingsActivity, enabled) }
        })
        automatic.addView(label("Se comprueba si hay una versión nueva cada 12 horas.", 14f, false, soft))

        addBig(bigButton("Buscar actualizaciones", Prefs.accent(this)) {
            Updater.check(this, true) { render() }
        })
        addBig(bigButton("Ver novedades e historial", Prefs.accent(this)) { showReleaseHistory() })
        addBig(bigButton("Información técnica", Prefs.accent(this)) { showTechnicalInfo() })
    }

    private fun formatUpdateTime(timestamp: Long): String = if (timestamp <= 0L) "Todavía no se ha comprobado" else
        SimpleDateFormat("d MMM yyyy, HH:mm", Locale("es", "ES")).format(Date(timestamp))

    private fun showReleaseHistory() {
        val loading = AlertDialog.Builder(this).setTitle("Novedades").setMessage("Cargando historial…")
            .setNegativeButton("Cerrar", null).show()
        Updater.releaseHistory { releases, failed ->
            if (isFinishing || isDestroyed) return@releaseHistory
            loading.dismiss()
            val text = when {
                failed -> "No se pudo cargar el historial. Comprueba la conexión e inténtalo otra vez."
                releases.isNullOrEmpty() -> "Todavía no hay novedades publicadas."
                else -> releases.joinToString("\n\n────────────────\n\n") { release ->
                    "${release.title} · ${release.date}\n\n${release.body.ifBlank { "Sin descripción adicional." }}"
                }
            }
            val content = TextView(this).apply {
                this.text = text
                textSize = 16f
                setTextColor(ink)
                setPadding(dp(20), dp(12), dp(20), dp(12))
                setTextIsSelectable(true)
            }
            val scrollNotes = ScrollView(this).apply { addView(content) }
            AlertDialog.Builder(this).setTitle("Novedades e historial").setView(scrollNotes)
                .setPositiveButton("Cerrar", null).show()
        }
    }

    private fun showTechnicalInfo() {
        val buildDate = try { BuildConfig.BUILD_DATE } catch (e: Exception) { "No disponible" }
        val model = listOf(Build.MANUFACTURER, Build.MODEL).filter { it.isNotBlank() }.distinct().joinToString(" ")
        val diagnostic = "Inicio fácil ${Updater.installedVersionName(this)} (compilación ${Updater.installedVersion(this)})\n" +
            "Compilada: $buildDate\n" +
            "Dispositivo: $model\nAndroid: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
        val text = TextView(this).apply {
            this.text = diagnostic
            textSize = 16f
            setTextColor(ink)
            setPadding(dp(20), dp(16), dp(20), dp(8))
        }
        AlertDialog.Builder(this).setTitle("Información técnica").setView(text)
            .setNeutralButton("Copiar diagnóstico") { _, _ ->
                val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("Diagnóstico Inicio fácil", diagnostic))
                toast("Diagnóstico copiado")
            }
            .setPositiveButton("Cerrar", null).show()
    }

    private fun renderAppearance() {
        backBar("Apariencia")
        fun palette(title: String, current: Int, colors: List<Int>, save: (Int) -> Unit) {
            box.addView(label(title, 20f, true))
            val p = panel()
            for (group in colors.chunked(4)) {
                val row = rowOf()
                for (color in group) {
                    val swatch = TextView(this).apply {
                        text = if (current == color) "✓" else ""
                        textSize = 24f
                        gravity = Gravity.CENTER
                        setTextColor(if (Color.luminance(color) > 0.179f) Color.BLACK else Color.WHITE)
                        background = ContactUi.rounded(color, dp(18)).apply {
                            setStroke(dp(1), Color.GRAY)
                        }
                        contentDescription = String.format("#%06X", color and 0xFFFFFF)
                        setOnClickListener { save(color); render() }
                    }
                    row.addView(swatch, LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                        setMargins(dp(4), dp(4), dp(4), dp(4))
                    })
                }
                p.addView(row)
            }
            p.addView(bigButton("Color personalizado", Prefs.accent(this)) {
                val input = EditText(this).apply {
                    setSingleLine(true)
                    setText(String.format("#%06X", current and 0xFFFFFF))
                }
                AlertDialog.Builder(this).setTitle(title).setView(input)
                    .setNegativeButton("Cancelar", null)
                    .setPositiveButton("Guardar") { _, _ ->
                        val value = input.text.toString().trim()
                        if (value.matches(Regex("#[0-9a-fA-F]{6}"))) {
                            save(Color.parseColor(value))
                            render()
                        } else toast("Introduce un color #RRGGBB válido")
                    }.show()
            })
        }
        palette("Color de fondo", Prefs.background(this),
            listOf("#FFF8E1", "#FFFFFF", "#F0F1F4", "#E3F2FD", "#E8F5E9", "#FCE4EC", "#202124").map { Color.parseColor(it) }) {
            Prefs.setBackground(this, it)
        }
        palette("Color de acento", Prefs.accent(this),
            listOf("#6D4C41", "#1565C0", "#008577", "#388E3C", "#7B1FA2", "#C62828", "#E65100").map { Color.parseColor(it) }) {
            Prefs.setAccent(this, it)
        }
        val preview = TextView(this).apply {
            text = "Vista previa\n16:30"
            textSize = 28f
            gravity = Gravity.CENTER
            setTextColor(if (Color.luminance(Prefs.background(this@SettingsActivity)) > 0.179f) Color.BLACK else Color.WHITE)
            background = ContactUi.rounded(Prefs.background(this@SettingsActivity), dp(16))
            setPadding(dp(12), dp(20), dp(12), dp(20))
        }
        addBig(preview)
        addBig(bigButton("Restablecer colores originales", Prefs.accent(this)) {
            Prefs.resetAppearance(this)
            render()
        })
    }

    // ---------- Botones de inicio ----------

    private fun tileIcon(t: Tile): View {
        val frame = FrameLayout(this)
        frame.background = ContactUi.rounded(t.color, dp(12))
        val icon: Drawable? = try {
            t.iconOf?.invoke(this)
        } catch (e: Exception) {
            null
        }
        if (icon != null) {
            val iv = ImageView(this)
            iv.setImageDrawable(icon)
            iv.scaleType = ImageView.ScaleType.FIT_CENTER
            iv.setPadding(dp(4), dp(4), dp(4), dp(4))
            frame.addView(iv, FrameLayout.LayoutParams(MATCH, MATCH))
        } else if (ContactUi.tileGlyph(this, t) != null) {
            val size = dp(44)
            frame.addView(ContactUi.tileGlyph(this, t)!!, FrameLayout.LayoutParams(size, size, Gravity.CENTER))
        } else {
            val tv = TextView(this)
            tv.text = if (t.emoji.isNotEmpty()) t.emoji else t.label.take(1)
            tv.textSize = 24f
            tv.setTextColor(Color.WHITE)
            tv.gravity = Gravity.CENTER
            frame.addView(tv, FrameLayout.LayoutParams(MATCH, MATCH))
        }
        return frame
    }

    private fun renderTiles() {
        backBar("Accesos directos")
        box.addView(label("Arrastra desde ☰ para ordenar. Pulsa ✎ para editar.", 15f, false, soft))
        val tiles = Tiles.ordered(this)
        val p = panel()
        (tiles + Tiles.settings).chunked(2).forEachIndexed { rowIndex, pair ->
            val row = rowOf()
            pair.forEachIndexed { col, t ->
                val i = rowIndex * 2 + col
                val fixed = t.id == Tiles.settings.id
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = ContactUi.rounded(0xFFF3F3F3.toInt(), dp(12))
                    setPadding(dp(6), dp(6), dp(6), dp(6))
                }
                val controls = rowOf()
                if (!fixed) {
                    val handle = label("☰", 24f, true)
                    controls.addView(handle, LinearLayout.LayoutParams(0, dp(40), 1f))
                    handle.setOnLongClickListener {
                        handle.startDragAndDrop(android.content.ClipData.newPlainText("tile", i.toString()),
                            View.DragShadowBuilder(card), i, 0)
                    }
                    controls.addView(roundButton("✎", Prefs.accent(this)) { editTile(t) })
                    card.setOnDragListener { _, event ->
                        when (event.action) {
                            android.view.DragEvent.ACTION_DRAG_STARTED -> event.localState is Int
                            android.view.DragEvent.ACTION_DROP -> {
                                val from = event.localState as? Int
                                if (from != null && from in tiles.indices && i in tiles.indices && from != i) {
                                    val ids = tiles.map { it.id }.toMutableList()
                                    ids.add(i, ids.removeAt(from))
                                    Prefs.setTileOrder(this, ids)
                                    render()
                                }
                                true
                            }
                            else -> true
                        }
                    }
                } else controls.addView(label("Fijo", 14f))
                card.addView(controls)
                card.addView(tileIcon(t), LinearLayout.LayoutParams(MATCH, dp(72)))
                card.addView(label(t.label, 17f, true).apply {
                    gravity = Gravity.CENTER
                    maxLines = 2
                    alpha = if (fixed || Prefs.visible(this@SettingsActivity, t.id)) 1f else 0.4f
                }, LinearLayout.LayoutParams(MATCH, dp(48)))
                row.addView(card, LinearLayout.LayoutParams(0, WRAP, 1f).apply {
                    setMargins(dp(4), dp(4), dp(4), dp(4))
                })
            }
            if (pair.size == 1) row.addView(View(this), LinearLayout.LayoutParams(0, WRAP, 1f))
            p.addView(row)
        }
        addBig(bigButton("Dirección de Juegos", Prefs.accent(this)) { go("more") })
        addBig(bigButton("＋ Añadir acceso", 0xFF1565C0.toInt()) {
            AlertDialog.Builder(this).setTitle("Tipo de acceso")
                .setItems(arrayOf("Aplicaciones instaladas", "Página web", "Funciones de Inicio Fácil")) { _, which ->
                    when (which) {
                        0 -> showAppPicker()
                        1 -> editWeb(null)
                        else -> {
                            val hidden = Tiles.all.filter { !Prefs.visible(this, it.id) }
                            if (hidden.isEmpty()) toast("Todas las funciones están visibles")
                            else AlertDialog.Builder(this).setTitle("Mostrar función")
                                .setItems(hidden.map { it.label }.toTypedArray()) { _, i ->
                                    Prefs.setVisible(this, hidden[i].id, true); render()
                                }.show()
                        }
                    }
                }.show()
        })
    }

    private fun editWeb(existing: Prefs.WebShortcut?) {
        val fields = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(8), dp(16), dp(8))
        }
        val name = EditText(this).apply { hint = "Nombre"; setText(existing?.name ?: ""); setSingleLine(true) }
        val url = EditText(this).apply {
            hint = "https://..."
            setText(existing?.url ?: "")
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            setSingleLine(true)
        }
        fields.addView(name)
        fields.addView(url)
        fun valid(): Boolean {
            val uri = android.net.Uri.parse(url.text.toString().trim())
            if (uri.scheme !in listOf("https", "http") || uri.host.isNullOrBlank()) {
                url.error = "Introduce una dirección web válida"; return false
            }
            return true
        }
        fields.addView(bigButton("Probar enlace", Prefs.accent(this)) {
            if (valid()) try {
                startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url.text.toString().trim())))
            } catch (e: Exception) { toast("No se puede abrir el enlace") }
        })
        val dialog = AlertDialog.Builder(this).setTitle("Página web").setView(fields)
            .setPositiveButton("Guardar", null).setNegativeButton("Cancelar", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                if (name.text.toString().isBlank()) name.error = "Introduce un nombre"
                else if (valid()) {
                    val id = existing?.id ?: "web:" + java.util.UUID.randomUUID().toString()
                    val items = Prefs.webShortcuts(this).toMutableList()
                    val item = Prefs.WebShortcut(id, name.text.toString().trim(), url.text.toString().trim())
                    val index = items.indexOfFirst { it.id == id }
                    if (index >= 0) items[index] = item else items.add(item)
                    Prefs.setWebShortcuts(this, items)
                    dialog.dismiss()
                    render()
                }
            }
        }
        dialog.show()
    }

    private fun editTile(t: Tile) {
        val fields = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(8), dp(16), dp(8))
        }
        val name = EditText(this).apply { hint = "Nombre"; setText(t.label); setSingleLine(true) }
        val emoji = EditText(this).apply { hint = "Icono (emoji)"; setText(t.emoji); setSingleLine(true) }
        val original = Switch(this).apply { text = "Icono original"; isChecked = Prefs.tileOriginal(this@SettingsActivity, t.id) }
        val visible = Switch(this).apply { text = "Mostrar en Inicio"; isChecked = Prefs.visible(this@SettingsActivity, t.id) }
        val preview = label(t.label, 22f, true).apply { gravity = Gravity.CENTER }
        var color = t.color
        fun refresh() {
            preview.text = emoji.text.toString() + "\n" + name.text.toString()
            preview.background = ContactUi.rounded(color, dp(14))
            preview.setTextColor(if (Color.luminance(color) > 0.179f) Color.BLACK else Color.WHITE)
        }
        fields.addView(name)
        fields.addView(emoji)
        fields.addView(original)
        fields.addView(visible)
        fields.addView(preview, LinearLayout.LayoutParams(MATCH, dp(92)))
        val palette = rowOf()
        listOf(0xFF1565C0.toInt(), 0xFF2E7D32.toInt(), 0xFFC62828.toInt(),
            0xFF6A1B9A.toInt(), 0xFFE65100.toInt(), 0xFF37474F.toInt()).forEach { v ->
            palette.addView(roundButton("●", v) { color = v; refresh() })
        }
        fields.addView(palette)
        val watcher = object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { refresh() }
            override fun afterTextChanged(s: android.text.Editable?) {}
        }
        name.addTextChangedListener(watcher)
        emoji.addTextChangedListener(watcher)
        refresh()
        val web = Prefs.webShortcuts(this).firstOrNull { it.id == t.id }
        if (web != null) fields.addView(bigButton("Editar dirección web", Prefs.accent(this)) { editWeb(web) })
        val dialog = AlertDialog.Builder(this).setTitle("Editar acceso").setView(fields)
            .setPositiveButton("Guardar") { _, _ ->
                Prefs.setTileStyle(this, t.id, name.text.toString().trim(), emoji.text.toString(), color, original.isChecked)
                Prefs.setVisible(this, t.id, visible.isChecked)
                render()
            }
            .setNeutralButton("Restablecer") { _, _ -> Prefs.resetTileStyle(this, t.id); render() }
            .setNegativeButton("Cancelar", null)
        if (t.pkg != null || web != null) fields.addView(bigButton("Quitar acceso", 0xFFC62828.toInt()) {
            AlertDialog.Builder(this).setTitle("¿Quitar acceso?")
                .setMessage("La aplicación seguirá instalada.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Quitar") { _, _ ->
                    val list = Prefs.customApps(this)
                    list.removeAll { it.pkg == t.pkg }
                    Prefs.setCustomApps(this, list)
                    if (web != null) Prefs.setWebShortcuts(this, Prefs.webShortcuts(this).filterNot { it.id == web.id })
                    render()
                }.show()
        })
        dialog.show()
    }

    // ---------- Contactos ----------

    private fun renderContacts() {
        backBar("Contactos")
        box.addView(label("Personaliza los nombres de los favoritos sin modificar la agenda.", 15f, false, soft).apply {
            setPadding(0, dp(10), 0, 0)
        })
        val contacts = Prefs.contacts(this)
        if (contacts.isEmpty()) {
            val p = panel()
            p.addView(label("Aún no hay contactos. Pulsa «Añadir contacto».", 18f).apply {
                setPadding(0, dp(12), 0, dp(12))
            })
        } else {
            val p = panel()
            contacts.chunked(2).forEachIndexed { rowIndex, pair ->
                val row = rowOf()
                pair.forEachIndexed { col, k ->
                    val i = rowIndex * 2 + col
                    val card = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        background = ContactUi.rounded(0xFFF3F3F3.toInt(), dp(12))
                        setPadding(dp(6), dp(6), dp(6), dp(6))
                    }
                    val controls = rowOf()
                    val handle = label("☰", 24f, true)
                    controls.addView(handle, LinearLayout.LayoutParams(0, dp(40), 1f))
                    handle.setOnLongClickListener {
                        handle.startDragAndDrop(android.content.ClipData.newPlainText("favorite", i.toString()),
                            View.DragShadowBuilder(card), i, 0)
                    }
                controls.addView(roundButton("✎", Prefs.accent(this)) {
                    val input = EditText(this).apply {
                        setSingleLine(true)
                        hint = k.name
                        setText(k.alias)
                    }
                    AlertDialog.Builder(this).setTitle("Alias de " + k.name)
                        .setView(input)
                        .setPositiveButton("Guardar") { _, _ ->
                            contacts[i] = Contact(k.id, k.name, k.number, input.text.toString().trim())
                            Prefs.setContacts(this, contacts)
                            render()
                        }
                        .setNeutralButton("Quitar favorito") { _, _ ->
                            AlertDialog.Builder(this).setTitle("¿Quitar de favoritos?")
                                .setMessage("El contacto seguirá en la agenda del teléfono.")
                                .setNegativeButton("Cancelar", null)
                                .setPositiveButton("Quitar") { _, _ ->
                                    contacts.removeAt(i)
                                    Prefs.setContacts(this, contacts)
                                    render()
                                }.show()
                        }
                        .setNegativeButton("Cancelar", null).show()
                })
                    card.addView(controls)
                    card.addView(ContactUi.fill(this, k), LinearLayout.LayoutParams(MATCH, dp(100)))
                    card.addView(label(k.favoriteName, 16f, true).apply {
                        gravity = Gravity.CENTER
                        maxLines = 2
                    }, LinearLayout.LayoutParams(MATCH, dp(48)))
                    card.setOnDragListener { _, event ->
                        when (event.action) {
                            android.view.DragEvent.ACTION_DRAG_STARTED -> event.localState is Int
                            android.view.DragEvent.ACTION_DROP -> {
                                val from = event.localState as? Int
                                if (from != null && from in contacts.indices && from != i) {
                                    contacts.add(i, contacts.removeAt(from))
                                    Prefs.setContacts(this, contacts)
                                    render()
                                }
                                true
                            }
                            else -> true
                        }
                    }
                    row.addView(card, LinearLayout.LayoutParams(0, WRAP, 1f).apply {
                        setMargins(dp(4), dp(4), dp(4), dp(4))
                    })
                }
                if (pair.size == 1) row.addView(View(this), LinearLayout.LayoutParams(0, WRAP, 1f))
                p.addView(row)
            }
        }
        addBig(bigButton("＋  Añadir contacto", 0xFF00796B.toInt()) { pickContact() })
    }

    // ---------- Texto y toques ----------

    private fun renderDisplay() {
        backBar("Tamaño del texto")

        val p1 = panel()
        p1.addView(label("Tamaño del texto", 20f, true))
        p1.addView(label("Ajusta los nombres de Inicio y Favoritos.", 14f, false, soft))

        val preview = rowOf()
        val homeCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = ContactUi.rounded(Prefs.accent(this@SettingsActivity), dp(12))
            setPadding(dp(6), dp(8), dp(6), dp(8))
        }
        homeCard.addView(label("Inicio", 13f, true, Color.WHITE).apply { gravity = Gravity.CENTER })
        homeCard.addView(label("📞", 30f).apply { gravity = Gravity.CENTER; setTextColor(Color.WHITE) })
        val homeName = label("LLAMAR", 22f, true, Color.WHITE).apply { gravity = Gravity.CENTER }
        homeCard.addView(homeName)
        preview.addView(homeCard, LinearLayout.LayoutParams(0, dp(136), 1f).apply {
            setMargins(dp(4), dp(4), dp(4), dp(4))
        })

        val favoriteCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = ContactUi.rounded(Color.WHITE, dp(12))
            setPadding(dp(6), dp(8), dp(6), dp(8))
        }
        favoriteCard.addView(label("Favorito", 13f, true, soft).apply { gravity = Gravity.CENTER })
        favoriteCard.addView(label("👤", 30f).apply { gravity = Gravity.CENTER })
        val favoriteName = label("ANA PÉREZ", 20f, true, Color.BLACK).apply { gravity = Gravity.CENTER }
        favoriteCard.addView(favoriteName)
        preview.addView(favoriteCard, LinearLayout.LayoutParams(0, dp(136), 1f).apply {
            setMargins(dp(4), dp(4), dp(4), dp(4))
        })

        val initialPercent = Prefs.textScalePercent(this)
        val slider = android.widget.SeekBar(this).apply {
            max = 14
            progress = ((initialPercent - 80) / 5).coerceIn(0, 14)
        }
        val sizeLabel = label("$initialPercent%", 16f, true)
        p1.addView(slider)
        p1.addView(sizeLabel)
        p1.addView(preview)
        slider.setOnSeekBarChangeListener(object : android.widget.SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: android.widget.SeekBar?, progress: Int, fromUser: Boolean) {
                val percent = 80 + progress * 5
                if (fromUser) Prefs.setTextScalePercent(this@SettingsActivity, percent)
                val scale = percent / 100f
                homeName.textSize = 22f * scale
                favoriteName.textSize = 20f * scale
                sizeLabel.text = "$percent%"
            }
            override fun onStartTrackingTouch(bar: android.widget.SeekBar?) {}
            override fun onStopTrackingTouch(bar: android.widget.SeekBar?) {}
        })
        val initialScale = (80 + slider.progress * 5) / 100f
        homeName.textSize = 22f * initialScale
        favoriteName.textSize = 20f * initialScale
        p1.addView(bigButton("Restablecer", Prefs.accent(this)) {
            Prefs.setTextScalePercent(this, 100)
            slider.progress = 4
        })
    }

    private fun renderHint() {
        backBar("Indicador")
        val p = panel()
        val row = rowOf()
        row.addView(label("Desliza hacia abajo", 16f), LinearLayout.LayoutParams(0, WRAP, 1f))
        row.addView(Switch(this).apply {
            isChecked = Prefs.scrollHint(this@SettingsActivity)
            setOnCheckedChangeListener { _, value -> Prefs.setScrollHint(this@SettingsActivity, value) }
        })
        p.addView(row)
    }

    private fun renderPulse() {
        backBar("Pulsaciones")
        val times = longArrayOf(0L, 500L, 1000L, 2000L)
        val p2 = panel()
        p2.addView(label("Ignorar toques repetidos", 20f, true))
        p2.addView(label("Evita abrir algo dos veces por un toque doble sin querer.", 14f, false, soft))
        val interval = label("", 16f, true)
        fun updateInterval(index: Int) {
            interval.text = "Intervalo: " + listOf("2 s", "1 s", "0,5 s", "Sin espera")[index]
        }
        val speed = android.widget.SeekBar(this).apply {
            max = 3
            progress = 3 - times.indexOf(Prefs.debounceMs(this@SettingsActivity)).coerceAtLeast(0)
        }
        p2.addView(label("🐢 Más lenta                         Más rápida 🐇", 14f))
        p2.addView(speed)
        p2.addView(interval)
        updateInterval(speed.progress)
        speed.setOnSeekBarChangeListener(object : android.widget.SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: android.widget.SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) Prefs.setDebounceMs(this@SettingsActivity, times[3 - progress])
                updateInterval(progress)
            }
            override fun onStartTrackingTouch(bar: android.widget.SeekBar?) {}
            override fun onStopTrackingTouch(bar: android.widget.SeekBar?) {}
        })
        var accepted = 0
        var ignored = 0
        var last = -1L
        val stats = label("Aceptadas: 0 · Ignoradas: 0", 16f)
        p2.addView(stats)
        p2.addView(bigButton("PULSA AQUÍ", 0xFF1565C0.toInt()) {
            val now = android.os.SystemClock.elapsedRealtime()
            if (last < 0 || now - last >= Prefs.debounceMs(this)) {
                accepted++
                last = now
            } else ignored++
            stats.text = "Aceptadas: $accepted · Ignoradas: $ignored"
        })
        p2.addView(bigButton("Reiniciar prueba", Prefs.accent(this)) {
            accepted = 0
            ignored = 0
            last = -1L
            stats.text = "Aceptadas: 0 · Ignoradas: 0"
        })
    }

    // ---------- Más opciones ----------

    private fun renderMore() {
        backBar("Juegos")
        val p = panel()
        val input = EditText(this).apply {
            setText(Prefs.gamesUrl(this@SettingsActivity))
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            setSingleLine(true)
        }
        urlInput = input
        p.addView(input)
    }

    private fun renderWeather() {
        backBar("Meteorología")
        val p = panel()
        p.addView(Switch(this).apply {
            text = "Mostrar información meteorológica"
            isChecked = Prefs.visible(this@SettingsActivity, "tiempo")
            setOnCheckedChangeListener { _, value ->
                Prefs.setVisible(this@SettingsActivity, "tiempo", value)
            }
        })
        val fixed = Prefs.fixedPlace(this)
        p.addView(label(if (fixed.isBlank()) "Ubicación automática · °C" else "$fixed · °C", 16f))
        p.addView(bigButton("Elegir localidad", Prefs.accent(this)) {
            val input = EditText(this).apply { hint = "Localidad, provincia"; setText(fixed); setSingleLine(true) }
            AlertDialog.Builder(this).setTitle("Localidad fija").setView(input)
                .setPositiveButton("Guardar") { _, _ ->
                    Prefs.setFixedPlace(this, input.text.toString().trim())
                    Weather.refresh(this, true) { if (!isFinishing) render() }
                    render()
                }.setNegativeButton("Cancelar", null).show()
        })
        if (fixed.isNotBlank()) p.addView(bigButton("Usar ubicación automática", Prefs.accent(this)) {
            Prefs.setFixedPlace(this, "")
            Weather.refresh(this, true) { if (!isFinishing) render() }
            render()
        })
        if (Manifest.permission.ACCESS_COARSE_LOCATION in missingPermissions()) {
            p.addView(bigButton("Permitir ubicación", Prefs.accent(this)) {
                requestPermissions(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION), reqPerm)
            })
        }
    }

    private fun renderPermissions() {
        backBar("Permisos")
        val p = panel()
        val missing = missingPermissions()
        val entries = listOf(
            Triple(Manifest.permission.READ_CONTACTS, "Contactos", "Mostrar nombres y fotos"),
            Triple(Manifest.permission.CALL_PHONE, "Teléfono", "Realizar llamadas"),
            Triple(Manifest.permission.ACCESS_COARSE_LOCATION, "Ubicación", "Información meteorológica")
        )
        entries.forEachIndexed { i, entry ->
            if (i > 0) divider(p)
            val granted = entry.first !in missing
            p.addView(label((if (granted) "✓ " else "✕ ") + entry.second, 17f, true,
                if (granted) 0xFF2E7D32.toInt() else 0xFFC62828.toInt()))
            p.addView(label(entry.third, 14f, false, soft))
        }
        if (missing.isNotEmpty()) addBig(bigButton("Conceder permisos", Prefs.accent(this)) { askPermissions() })
        addBig(bigButton("Permisos en Android", Prefs.accent(this)) {
            try {
                startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    android.net.Uri.parse("package:" + packageName)))
            } catch (e: Exception) { toast("No se puede abrir") }
        })
    }

    private fun renderAndroid() {
        backBar("Android")
        val links = listOf(
            "Wi-Fi" to Settings.ACTION_WIFI_SETTINGS,
            "Bluetooth" to Settings.ACTION_BLUETOOTH_SETTINGS,
            "Pantalla" to Settings.ACTION_DISPLAY_SETTINGS,
            "Sonido" to Settings.ACTION_SOUND_SETTINGS,
            "Batería" to Settings.ACTION_BATTERY_SAVER_SETTINGS,
            "Aplicaciones" to Settings.ACTION_APPLICATION_SETTINGS,
            "Accesibilidad" to Settings.ACTION_ACCESSIBILITY_SETTINGS,
            "Cambiar launcher" to Settings.ACTION_HOME_SETTINGS,
            "Todos los ajustes" to Settings.ACTION_SETTINGS
        )
        links.forEach { (name, action) ->
            addBig(bigButton(name, Prefs.accent(this)) { launch(action) })
        }
    }

    /** Lista de todas las apps instaladas para añadir una a la pantalla de inicio. */
    @Suppress("DEPRECATION")
    private fun showAppPicker() {
        val pm = packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val added = Prefs.customApps(this).map { it.pkg }.toSet()
        val apps: List<ResolveInfo> = pm.queryIntentActivities(launcherIntent, 0)
            .filter {
                val p = it.activityInfo.packageName
                p != packageName && !added.contains(p)
            }
            .distinctBy { it.activityInfo.packageName }
            .sortedBy { it.loadLabel(pm).toString().lowercase() }
        if (apps.isEmpty()) {
            toast("No hay más apps para añadir")
            return
        }

        val selected = mutableSetOf<String>()
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val search = EditText(this).apply { hint = "Buscar aplicación"; setSingleLine(true) }
        layout.addView(search)
        val list = android.widget.ListView(this).apply {
            choiceMode = android.widget.ListView.CHOICE_MODE_MULTIPLE
        }
        layout.addView(list, LinearLayout.LayoutParams(MATCH, dp(320)))
        var visible = apps
        fun draw(query: String) {
            visible = apps.filter { it.loadLabel(pm).toString().contains(query, true) }
            list.adapter = android.widget.ArrayAdapter(this, android.R.layout.simple_list_item_multiple_choice,
                visible.map { it.loadLabel(pm).toString() })
            list.clearChoices()
            visible.forEachIndexed { index, ri ->
                list.setItemChecked(index, ri.activityInfo.packageName in selected)
            }
        }
        list.setOnItemClickListener { _, _, position, _ ->
            val pkg = visible[position].activityInfo.packageName
            if (list.isItemChecked(position)) selected.add(pkg) else selected.remove(pkg)
        }
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { draw(s.toString()) }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
        draw("")
        AlertDialog.Builder(this).setTitle("Añadir aplicaciones").setView(layout)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Añadir") { _, _ ->
                val saved = Prefs.customApps(this)
                apps.filter { it.activityInfo.packageName in selected }.forEach { ri ->
                    saved.add(CustomApp(ri.activityInfo.packageName, ri.loadLabel(pm).toString()))
                }
                Prefs.setCustomApps(this, saved)
                render()
            }.show()
    }

    private fun moveTile(list: List<Tile>, i: Int, delta: Int) {
        val j = i + delta
        if (j < 0 || j >= list.size) return
        val ids = list.map { it.id }.toMutableList()
        Collections.swap(ids, i, j)
        Prefs.setTileOrder(this, ids)
        render()
    }

    private fun moveContact(list: MutableList<Contact>, i: Int, delta: Int) {
        val j = i + delta
        if (j < 0 || j >= list.size) return
        Collections.swap(list, i, j)
        Prefs.setContacts(this, list)
        render()
    }

    @Suppress("DEPRECATION")
    private fun pickContact() {
        val existing = Prefs.contacts(this)
        val candidates = mutableListOf<Contact>()
        try {
            val phone = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
            contentResolver.query(phone, arrayOf(
                ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            ), null, null, null)?.use { cursor ->
                while (cursor.moveToNext()) {
                    val number = cursor.getString(2) ?: continue
                    val k = Contact(cursor.getLong(0), cursor.getString(1) ?: "Sin nombre", number)
                    if (existing.none { it.id == k.id && it.number == k.number }) candidates.add(k)
                }
            }
        } catch (e: Exception) {
            toast("No se puede leer la agenda. Revisa los permisos.")
            return
        }
        val items = candidates.distinctBy { it.id to it.number }.sortedBy { it.name.lowercase() }
        val selected = mutableSetOf<Contact>()
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val search = EditText(this).apply { hint = "Buscar contacto"; setSingleLine(true) }
        layout.addView(search)
        val list = android.widget.ListView(this).apply { choiceMode = android.widget.ListView.CHOICE_MODE_MULTIPLE }
        layout.addView(list, LinearLayout.LayoutParams(MATCH, dp(320)))
        var visible = items
        fun draw(query: String) {
            visible = items.filter { it.name.contains(query, true) || it.number.contains(query) }
            list.adapter = android.widget.ArrayAdapter(this, android.R.layout.simple_list_item_multiple_choice,
                visible.map { it.name + "\n" + it.number })
            list.clearChoices()
            visible.forEachIndexed { index, k -> list.setItemChecked(index, k in selected) }
        }
        list.setOnItemClickListener { _, _, position, _ ->
            val k = visible[position]
            if (list.isItemChecked(position)) selected.add(k) else selected.remove(k)
        }
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { draw(s.toString()) }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
        draw("")
        AlertDialog.Builder(this).setTitle("Añadir favoritos").setView(layout)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Añadir") { _, _ ->
                existing.addAll(items.filter { it in selected })
                Prefs.setContacts(this, existing)
                render()
            }.show()
    }

    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != reqPick || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        try {
            contentResolver.query(
                uri,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                ),
                null, null, null
            )?.use { c ->
                if (c.moveToFirst()) {
                    val id = c.getLong(0)
                    val name = c.getString(1) ?: "Sin nombre"
                    val number = c.getString(2) ?: return
                    val list = Prefs.contacts(this)
                    if (list.none { it.id == id && it.number == number }) {
                        list.add(Contact(id, name, number))
                        Prefs.setContacts(this, list)
                    } else {
                        toast("Ese contacto ya está")
                    }
                }
            }
        } catch (e: Exception) {
            toast("No se pudo leer el contacto")
        }
        render()
    }

    private fun changePin() {
        val fields = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
        }
        fun field(title: String): EditText = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            hint = title
            setSingleLine(true)
            fields.addView(this)
        }
        val current = field("PIN actual")
        val next = field("Nuevo PIN (mínimo 4 cifras)")
        val repeat = field("Repite el nuevo PIN")
        val dialog = AlertDialog.Builder(this)
            .setTitle("Cambiar PIN")
            .setView(fields)
            .setPositiveButton("Guardar", null)
            .setNegativeButton("Cancelar", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val p = next.text.toString()
                when {
                    current.text.toString() != Prefs.pin(this) -> current.error = "PIN incorrecto"
                    p.length < 4 || !p.all { it in '0'..'9' } -> next.error = "Mínimo 4 cifras"
                    p != repeat.text.toString() -> repeat.error = "Los PIN no coinciden"
                    else -> {
                        Prefs.setPin(this, p)
                        toast("PIN cambiado")
                        dialog.dismiss()
                    }
                }
            }
        }
        dialog.show()
    }
}

