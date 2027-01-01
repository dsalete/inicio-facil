package com.familia.inicio

import android.Manifest
import android.app.Activity
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import android.provider.ContactsContract
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

private const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
private const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

/** Tipo de dato que WhatsApp añade a cada contacto para iniciar una videollamada. */
private const val WHATSAPP_VIDEO = "vnd.android.cursor.item/vnd.com.whatsapp.video.call"

/** Pantalla «Llamar»: fotos de los contactos elegidos, 6 por página. */
class ContactsActivity : Activity() {

    private val perPage = 6
    private var page = 0
    private var lastTap = 0L
    private var activeScroll: android.widget.ScrollView? = null
    private var hintAnimator: ObjectAnimator? = null

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    override fun onPause() {
        hintAnimator?.cancel()
        hintAnimator = null
        super.onPause()
    }

    private fun addScrollHint(root: LinearLayout, scroll: android.widget.ScrollView, textColor: Int) {
        hintAnimator?.cancel()
        hintAnimator = null
        activeScroll = scroll
        if (!Prefs.scrollHint(this)) return

        val hint = TextView(this).apply {
            text = "⌄⌄  Desliza hacia abajo"
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(textColor)
            visibility = View.INVISIBLE
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        root.addView(hint, LinearLayout.LayoutParams(MATCH, dp(36)))

        fun update() {
            if (activeScroll !== scroll || isFinishing || isDestroyed) return
            if (scroll.canScrollVertically(1)) {
                hint.visibility = View.VISIBLE
                if (hintAnimator == null) {
                    hintAnimator = ObjectAnimator.ofFloat(hint, "translationY", 0f, dp(4).toFloat()).apply {
                        duration = 700
                        repeatCount = ValueAnimator.INFINITE
                        repeatMode = ValueAnimator.REVERSE
                        start()
                    }
                }
            } else {
                hint.visibility = View.INVISIBLE
                hintAnimator?.cancel()
                hintAnimator = null
                hint.translationY = 0f
            }
        }

        scroll.setOnScrollChangeListener { _, _, _, _, _ -> update() }
        scroll.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> update() }
        scroll.post { update() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        page = savedInstanceState?.getInt("page") ?: 0
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("page", page)
    }

    override fun onResume() {
        super.onResume()
        build()
    }

    private fun button(label: String, color: Int, onClick: () -> Unit) = TextView(this).apply {
        text = label
        textSize = 22f
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(if (Color.luminance(color) > 0.179f) Color.BLACK else Color.WHITE)
        gravity = Gravity.CENTER
        maxLines = 1
        background = ContactUi.rounded(color, dp(16))
        setOnClickListener { onClick() }
    }

    private fun secondaryHeader(title: String, onBack: () -> Unit): View = LinearLayout(this).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(TextView(this@ContactsActivity).apply {
            text = title
            textSize = 26f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(ContactUi.ink)
        }, LinearLayout.LayoutParams(0, WRAP, 1f))
        addView(button("← Volver", Prefs.accent(this@ContactsActivity), onBack),
            LinearLayout.LayoutParams(dp(130), dp(52)))
    }

    private fun build() {
        ContactUi.applyBars(this, Prefs.background(this))
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Prefs.background(this@ContactsActivity))
            fitsSystemWindows = true
            setPadding(dp(10), dp(8), dp(10), dp(8))
        }
        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        top.addView(TextView(this).apply {
            text = "Llamar"
            textSize = 26f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(if (Color.luminance(Prefs.background(this@ContactsActivity)) > 0.179f) Color.BLACK else Color.WHITE)
        }, LinearLayout.LayoutParams(0, WRAP, 1f))
        top.addView(button("← Volver", Prefs.accent(this)) { finish() },
            LinearLayout.LayoutParams(dp(130), dp(52)))
        root.addView(top)
        val grid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val scroll = android.widget.ScrollView(this).apply { addView(grid) }
        root.addView(scroll, LinearLayout.LayoutParams(MATCH, 0, 1f))
        val background = Prefs.background(this)
        addScrollHint(root, scroll, if (Color.luminance(background) > 0.179f) Color.BLACK else Color.WHITE)
        grid.addView(button("Todos los contactos", 0xFF1565C0.toInt()) { showAgenda() },
            LinearLayout.LayoutParams(MATCH, dp(58)))
        val contacts = Prefs.contacts(this)
        val cols = if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) 3 else 2
        contacts.chunked(cols).forEach { items ->
            val row = LinearLayout(this)
            items.forEach { k ->
                row.addView(cell(k), LinearLayout.LayoutParams(0, dp(166), 1f).apply {
                    setMargins(dp(5), dp(5), dp(5), dp(5))
                })
            }
            repeat(cols - items.size) { row.addView(View(this), LinearLayout.LayoutParams(0, dp(166), 1f)) }
            grid.addView(row)
        }
        if (contacts.isEmpty()) grid.addView(TextView(this).apply {
            text = "Añade contactos favoritos en Ajustes."
            textSize = 20f
            setTextColor(if (Color.luminance(Prefs.background(this@ContactsActivity)) > 0.179f) Color.BLACK else Color.WHITE)
        })
        grid.addView(button("Marcar número", 0xFF1565C0.toInt()) { showDialer() },
            LinearLayout.LayoutParams(MATCH, dp(60)))
        setContentView(root)
    }

    private fun showAgenda() {
        ContactUi.applyBars(this, Prefs.DEFAULT_BACKGROUND)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Prefs.DEFAULT_BACKGROUND)
            fitsSystemWindows = true
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }
        root.addView(secondaryHeader("Contactos") { build() }, LinearLayout.LayoutParams(MATCH, WRAP))
        val search = android.widget.EditText(this).apply {
            hint = "Buscar contacto"
            setSingleLine(true)
        }
        root.addView(search)
        val rows = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val scroll = android.widget.ScrollView(this).apply { addView(rows) }
        root.addView(scroll, LinearLayout.LayoutParams(MATCH, 0, 1f))
        addScrollHint(root, scroll, Color.BLACK)
        val contacts = mutableListOf<Contact>()
        try {
            val p = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
            contentResolver.query(p, arrayOf(
                ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            ), null, null, null)?.use { cursor ->
                while (cursor.moveToNext()) {
                    val number = cursor.getString(2) ?: continue
                    contacts.add(Contact(cursor.getLong(0), cursor.getString(1) ?: "Sin nombre", number))
                }
            }
        } catch (e: Exception) {
            Toast.makeText(this, "No se puede leer la agenda. Revisa los permisos.", Toast.LENGTH_LONG).show()
        }
        fun draw(query: String) {
            rows.removeAllViews()
            var letter = ""
            contacts.distinctBy { it.id to it.number }.sortedBy { it.name.lowercase() }
                .filter { it.name.contains(query, true) || it.number.contains(query) }.forEach { k ->
                    val initial = k.name.firstOrNull()?.uppercase() ?: "#"
                    if (initial != letter) {
                        letter = initial
                        rows.addView(TextView(this).apply { text = letter; textSize = 18f })
                    }
                    val row = LinearLayout(this).apply {
                        gravity = Gravity.CENTER_VERTICAL
                        background = ContactUi.rounded(Color.WHITE, dp(14))
                        setPadding(dp(8), dp(8), dp(8), dp(8))
                    }
                    row.addView(ContactUi.avatar(this, k, dp(48)), LinearLayout.LayoutParams(dp(48), dp(48)))
                    row.addView(TextView(this).apply {
                        text = k.name + "\n" + k.number
                        textSize = 18f
                        setTextColor(Color.BLACK)
                        setPadding(dp(10), 0, 0, 0)
                    }, LinearLayout.LayoutParams(0, WRAP, 1f))
                    row.addView(TextView(this).apply { text = "☎"; textSize = 26f; setTextColor(0xFF1565C0.toInt()) })
                    row.setOnClickListener { confirm(k) }
                    rows.addView(row, LinearLayout.LayoutParams(MATCH, WRAP).apply { bottomMargin = dp(6) })
                }
        }
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { draw(s.toString()) }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
        draw("")
        setContentView(root)
    }

    private fun showDialer() {
        ContactUi.applyBars(this, Prefs.DEFAULT_BACKGROUND)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            fitsSystemWindows = true
            setBackgroundColor(Prefs.DEFAULT_BACKGROUND)
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }
        root.addView(secondaryHeader("Marcar") { build() }, LinearLayout.LayoutParams(MATCH, WRAP))
        var number = ""
        val field = TextView(this).apply {
            setSingleLine(true)
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER_VERTICAL
            setAutoSizeTextTypeUniformWithConfiguration(12, 36, 1, TypedValue.COMPLEX_UNIT_SP)
        }
        val display = LinearLayout(this)
        display.addView(field, LinearLayout.LayoutParams(0, dp(64), 1f))
        val dial = button("Llamar", 0xFF1565C0.toInt()) { if (number.isNotEmpty()) call(Contact(0, number, number)) }
        fun refresh() { field.text = number; dial.isEnabled = number.isNotEmpty(); dial.alpha = if (dial.isEnabled) 1f else 0.4f }
        display.addView(button("⌫ Borrar", Prefs.accent(this)) {
            number = number.dropLast(1); refresh()
        }.apply { setOnLongClickListener { number = ""; refresh(); true } }, LinearLayout.LayoutParams(dp(115), dp(64)))
        root.addView(display)
        var lastKey = -1L
        "123456789*0#".chunked(3).forEach { digits ->
            val row = LinearLayout(this)
            digits.forEach { digit ->
                row.addView(button(digit.toString(), Prefs.accent(this)) {
                    val now = SystemClock.elapsedRealtime()
                    if (lastKey < 0 || now - lastKey >= Prefs.debounceMs(this)) {
                        number += digit; lastKey = now; refresh()
                    }
                }, LinearLayout.LayoutParams(0, MATCH, 1f).apply { setMargins(dp(4), dp(4), dp(4), dp(4)) })
            }
            root.addView(row, LinearLayout.LayoutParams(MATCH, 0, 1f))
        }
        root.addView(dial, LinearLayout.LayoutParams(MATCH, dp(64)))
        refresh()
        setContentView(root)
    }

    private fun cell(k: Contact): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = ContactUi.rounded(Color.WHITE, dp(20))
            clipToOutline = true
            elevation = dp(3).toFloat()
        }
        card.addView(ContactUi.fill(this, k), LinearLayout.LayoutParams(MATCH, 0, 1f))
        card.addView(TextView(this).apply {
            text = k.favoriteName
            textSize = 20f * (Prefs.textScalePercent(this@ContactsActivity) / 100f)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        }, LinearLayout.LayoutParams(MATCH, dp(58)))
        card.setOnClickListener { confirm(k) }
        return card
    }

    private fun confirm(k: Contact) {
        // Ignora toques repetidos para no abrir dos ventanas.
        val now = SystemClock.elapsedRealtime()
        if (now - lastTap < Prefs.debounceMs(this)) return
        lastTap = now

        val size = dp(110)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = ContactUi.rounded(0xFFDCE7F4.toInt(), dp(20))
            setPadding(dp(16), dp(20), dp(16), dp(8))
            addView(
                ContactUi.avatar(context, k, size),
                LinearLayout.LayoutParams(size, size)
            )
            addView(TextView(context).apply {
                text = "¿Quieres llamar a ${k.alias.ifBlank { k.name }}?"
                textSize = 26f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(ContactUi.ink)
                gravity = Gravity.CENTER
                setPadding(0, dp(14), 0, 0)
            })
        }
        val dialog = AlertDialog.Builder(this)
            .setView(content)
            .setNegativeButton("Cancelar", null)
            .create()

        // Dos botones grandes: llamada normal por teléfono o videollamada por WhatsApp.
        content.addView(
            dialogButton("Llamar", 0xFF1565C0.toInt()) {
                dialog.dismiss()
                call(k)
            },
            LinearLayout.LayoutParams(MATCH, dp(72)).apply { topMargin = dp(18) }
        )
        content.addView(
            dialogButton("Videollamada", 0xFF2E7D32.toInt()) {
                dialog.dismiss()
                videoCall(k)
            },
            LinearLayout.LayoutParams(MATCH, dp(72)).apply { topMargin = dp(12) }
        )
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).textSize = 20f
    }

    private fun dialogButton(label: String, color: Int, onClick: () -> Unit) = TextView(this).apply {
        text = label
        textSize = 26f
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(Color.WHITE)
        gravity = Gravity.CENTER
        background = ContactUi.rounded(color, dp(20))
        setOnClickListener { onClick() }
    }

    /** Abre WhatsApp directamente en la videollamada con ese contacto. */
    private fun videoCall(k: Contact) {
        var dataId = -1L
        try {
            contentResolver.query(
                ContactsContract.Data.CONTENT_URI,
                arrayOf(ContactsContract.Data._ID),
                "${ContactsContract.Data.CONTACT_ID}=? AND ${ContactsContract.Data.MIMETYPE}=?",
                arrayOf(k.id.toString(), WHATSAPP_VIDEO),
                null
            )?.use { c ->
                if (c.moveToFirst()) dataId = c.getLong(0)
            }
        } catch (e: Exception) {
            // Sin permiso de contactos o sin WhatsApp: se avisa abajo.
        }
        if (dataId < 0) {
            Toast.makeText(this, "No se encuentra a ${k.name} en WhatsApp", Toast.LENGTH_LONG).show()
            return
        }
        val intent = Intent(Intent.ACTION_VIEW)
        intent.setDataAndType(Uri.parse("content://com.android.contacts/data/$dataId"), WHATSAPP_VIDEO)
        intent.setPackage("com.whatsapp")
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "No se puede abrir WhatsApp", Toast.LENGTH_LONG).show()
        }
    }

    private fun call(k: Contact) {
        val clean = k.number.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
        val uri = Uri.parse("tel:$clean")
        val granted = checkSelfPermission(Manifest.permission.CALL_PHONE) ==
            PackageManager.PERMISSION_GRANTED
        // Con permiso llama directamente; sin él, abre el marcador con el número puesto.
        val action = if (granted) Intent.ACTION_CALL else Intent.ACTION_DIAL
        try {
            startActivity(Intent(action, uri))
        } catch (e: Exception) {
            Toast.makeText(this, "No se puede llamar a ${k.name}", Toast.LENGTH_LONG).show()
        }
    }
}
