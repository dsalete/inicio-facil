package com.familia.inicio

import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Outline
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.provider.ContactsContract
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView

/** Utilidades compartidas para dibujar contactos y botones redondeados. */
object ContactUi {

    private val colors = intArrayOf(0xFF829DBD.toInt())

    fun rounded(color: Int, radiusPx: Int): GradientDrawable = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radiusPx.toFloat()
    }

    val ink = 0xFF182336.toInt()
    val soft = 0xFF596575.toInt()

    /** Fondo y barras de sistema coherentes con la superficie de la aplicación. */
    @Suppress("DEPRECATION")
    fun applyBars(activity: android.app.Activity, background: Int) {
        activity.window.statusBarColor = background
        activity.window.navigationBarColor = background
        val darkIcons = Color.luminance(background) > 0.179f
        val flags = activity.window.decorView.systemUiVisibility
        val mask = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        activity.window.decorView.systemUiVisibility = if (darkIcons) flags or mask else flags and mask.inv()
    }

    /** Iconos lineales del diseño predeterminado. Las personalizaciones explícitas se respetan. */
    fun tileGlyph(ctx: Context, t: Tile): View? {
        val standard = Tiles.all.firstOrNull { it.id == t.id } ?: Tiles.settings.takeIf { it.id == t.id }
        val id = t.id
        if (standard != null && t.emoji != standard.emoji) return null
        if (id !in listOf("llamar", "whatsapp", "camara", "fotos", "internet", "juegos", "youtube", "tiktok", "alarmas", "ajustes") && t.emoji != "🌐") return null
        return object : View(ctx) {
            private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE; style = Paint.Style.STROKE; strokeWidth = 2.4f
                strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
            }
            override fun onDraw(canvas: Canvas) {
                val side = minOf(width, height).toFloat()
                canvas.save()
                canvas.translate((width - side) / 2f, (height - side) / 2f)
                canvas.scale(side / 32f, side / 32f)
                fun line(x: Float, y: Float, a: Float, b: Float) = canvas.drawLine(x, y, a, b, paint)
                fun ring(x: Float, y: Float, r: Float) = canvas.drawCircle(x,y,r,paint)
                fun rect(l: Float,t: Float,r: Float,b: Float,rad: Float) = canvas.drawRoundRect(l,t,r,b,rad,rad,paint)
                fun path(block: Path.() -> Unit) { canvas.drawPath(Path().apply(block),paint) }
                when (id) {
                    "llamar" -> path {
                        moveTo(7f,3.8f); lineTo(11f,3.8f); lineTo(14f,10f); lineTo(10f,13f)
                        quadTo(13f,21f,19f,22f); lineTo(22f,18f); lineTo(28f,21f); lineTo(28f,26f)
                        quadTo(28f,29f,23f,28f); cubicTo(12f,27f,4f,17f,4f,8f); quadTo(4f,4f,7f,3.8f); close()
                    }
                    "whatsapp" -> path {
                        moveTo(5f,22f); cubicTo(1f,12f,7f,4f,16f,4f); cubicTo(25f,4f,29f,10f,28f,18f)
                        cubicTo(27f,25f,20f,29f,13f,27f); lineTo(4f,29f); close()
                    }
                    "camara" -> {
                        path { moveTo(5f,8f); lineTo(10f,8f); lineTo(12f,5f); lineTo(20f,5f); lineTo(22f,8f); lineTo(27f,8f); quadTo(29f,8f,29f,11f); lineTo(29f,26f); quadTo(29f,28f,26f,28f); lineTo(6f,28f); quadTo(3f,28f,3f,25f); lineTo(3f,11f); quadTo(3f,8f,5f,8f); close() }; ring(16f,17f,5f)
                    }
                    "fotos" -> {
                        canvas.save(); canvas.rotate(12f,21f,12f); rect(13f,3f,29f,23f,4f); canvas.restore()
                        canvas.save(); canvas.rotate(-12f,13f,19f); rect(3f,9f,22f,29f,4f); ring(15f,15f,1.9f)
                        path { moveTo(4f,24f); lineTo(10f,18f); lineTo(20f,26f) }; canvas.restore()
                    }
                    "juegos" -> {
                        path { moveTo(10f,8f); lineTo(22f,8f); quadTo(27f,8f,28f,13f); lineTo(30f,23f); quadTo(29f,28f,25f,26f); lineTo(20f,22f); lineTo(12f,22f); lineTo(7f,26f); quadTo(3f,28f,2f,23f); lineTo(4f,13f); quadTo(5f,8f,10f,8f); close() }
                        line(8f,15f,14f,15f); line(11f,12f,11f,18f); ring(22f,14f,0.8f); ring(25f,18f,0.8f)
                    }
                    "youtube" -> { rect(3f,7f,29f,25f,5f); path { moveTo(13f,11f); lineTo(21f,16f); lineTo(13f,21f); close() } }
                    "alarmas" -> { ring(16f,17f,11f); line(16f,17f,16f,10f); line(16f,17f,22f,20f); line(5f,4f,10f,2f); line(22f,2f,27f,4f) }
                    "tiktok" -> { path { moveTo(18f,4f); lineTo(18f,22f); cubicTo(18f,30f,5f,30f,5f,22f); quadTo(5f,16f,14f,17f); moveTo(18f,4f); quadTo(21f,12f,28f,12f) } }
                    "ajustes" -> { ring(16f,16f,10f); ring(16f,16f,3.5f); for(i in 0..7) { val a=i*Math.PI/4; line((16+10*kotlin.math.cos(a)).toFloat(),(16+10*kotlin.math.sin(a)).toFloat(),(16+14*kotlin.math.cos(a)).toFloat(),(16+14*kotlin.math.sin(a)).toFloat()) } }
                    else -> { ring(16f,16f,13f); canvas.drawOval(10f,3f,22f,29f,paint); line(3f,16f,29f,16f); line(16f,3f,16f,29f) }
                }
                canvas.restore()
            }
        }
    }

    /** Color de fondo fijo de un contacto (cuando no tiene foto). */
    fun colorFor(c: Contact): Int = colors[(c.id % colors.size).toInt()]

    /** Foto del contacto en la agenda, o null si no tiene (o no hay permiso). */
    fun photo(ctx: Context, contactId: Long): Bitmap? {
        return try {
            val uri = ContentUris.withAppendedId(ContactsContract.Contacts.CONTENT_URI, contactId)
            val stream = ContactsContract.Contacts.openContactPhotoInputStream(
                ctx.contentResolver, uri, true
            )
            stream?.use { BitmapFactory.decodeStream(it) }
        } catch (e: Exception) {
            null
        }
    }

    /** Nombre más legible: si viene todo en mayúsculas («ANA PÉREZ»), pasa a «Ana Pérez». */
    fun pretty(name: String): String {
        val n = name.trim()
        if (n != n.uppercase()) return n
        return n.lowercase().split(" ").filter { it.isNotEmpty() }
            .joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }
    }

    /** Foto del contacto a pantalla completa (recortada), o un fondo de color con su inicial. */
    fun fill(ctx: Context, c: Contact): View {
        val bmp = photo(ctx, c.id)
        if (bmp != null) {
            val iv = ImageView(ctx)
            iv.setImageBitmap(bmp)
            iv.scaleType = ImageView.ScaleType.CENTER_CROP
            return iv
        }
        val frame = FrameLayout(ctx)
        frame.setBackgroundColor(colors[(c.id % colors.size).toInt()])
        val tv = TextView(ctx)
        tv.text = c.name.trim().firstOrNull()?.uppercase() ?: "?"
        tv.setTypeface(tv.typeface, Typeface.BOLD)
        tv.setTextColor(Color.WHITE)
        tv.gravity = Gravity.CENTER
        tv.setAutoSizeTextTypeUniformWithConfiguration(24, 110, 2, TypedValue.COMPLEX_UNIT_SP)
        frame.addView(
            tv,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        return frame
    }

    /** Círculo con la foto del contacto o, si no tiene, su inicial sobre un color. */
    fun avatar(ctx: Context, c: Contact, sizePx: Int): View {
        val frame = FrameLayout(ctx)
        frame.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setOval(0, 0, view.width, view.height)
            }
        }
        frame.clipToOutline = true

        val bmp = photo(ctx, c.id)
        if (bmp != null) {
            val iv = ImageView(ctx)
            iv.setImageBitmap(bmp)
            iv.scaleType = ImageView.ScaleType.CENTER_CROP
            frame.addView(iv, FrameLayout.LayoutParams(sizePx, sizePx))
        } else {
            val tv = TextView(ctx)
            tv.text = c.name.trim().firstOrNull()?.uppercase() ?: "?"
            tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, sizePx * 0.45f)
            tv.setTypeface(tv.typeface, Typeface.BOLD)
            tv.setTextColor(Color.WHITE)
            tv.gravity = Gravity.CENTER
            tv.setBackgroundColor(colors[(c.id % colors.size).toInt()])
            frame.addView(tv, FrameLayout.LayoutParams(sizePx, sizePx))
        }
        return frame
    }
}
