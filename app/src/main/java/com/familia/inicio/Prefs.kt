package com.familia.inicio

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Un contacto elegido para la pantalla «Llamar». La foto se lee de la agenda al mostrarlo. */
class Contact(val id: Long, val name: String, val number: String, val alias: String = "") {
    val favoriteName: String get() = alias.ifBlank { name }.uppercase()
}

/** Una app instalada que se ha añadido a la pantalla de inicio desde Ajustes. */
class CustomApp(val pkg: String, val label: String)

/** Ajustes guardados en el propio móvil. */
object Prefs {
    const val DEFAULT_GAMES_URL = "https://juegos-faciles.netlify.app"

    private fun sp(c: Context) = c.getSharedPreferences("inicio", Context.MODE_PRIVATE)

    fun pin(c: Context): String = sp(c).getString("pin", "1234") ?: "1234"
    fun setPin(c: Context, v: String) = sp(c).edit().putString("pin", v).apply()

    fun visible(c: Context, id: String): Boolean = sp(c).getBoolean("show_$id", true)
    fun setVisible(c: Context, id: String, v: Boolean) =
        sp(c).edit().putBoolean("show_$id", v).apply()

    /** 0 = pequeño, 1 = normal, 2 = grande */
    fun textSize(c: Context): Int = sp(c).getInt("text_size", 1)
    fun setTextSize(c: Context, v: Int) = sp(c).edit().putInt("text_size", v).apply()

    /** Escala nueva compatible con los tres tamaños guardados por versiones anteriores. */
    fun textScalePercent(c: Context): Int {
        val prefs = sp(c)
        if (prefs.contains("text_size_percent")) return prefs.getInt("text_size_percent", 100).coerceIn(80, 150)
        return when (textSize(c)) { 0 -> 85; 2 -> 120; else -> 100 }
    }
    fun setTextScalePercent(c: Context, percent: Int) {
        val rounded = (80 + (((percent.coerceIn(80, 150) - 80) + 2) / 5) * 5).coerceIn(80, 150)
        sp(c).edit().putInt("text_size_percent", rounded).apply()
    }

    /** Milisegundos durante los que se ignoran toques repetidos. */
    fun debounceMs(c: Context): Long = sp(c).getLong("debounce_ms", 1000L)
    fun setDebounceMs(c: Context, v: Long) = sp(c).edit().putLong("debounce_ms", v).apply()

    fun gamesUrl(c: Context): String =
        sp(c).getString("games_url", DEFAULT_GAMES_URL) ?: DEFAULT_GAMES_URL
    fun setGamesUrl(c: Context, v: String) = sp(c).edit().putString("games_url", v).apply()

    /** Avisar en Inicio cuando haya una versión nueva. */
    fun updateAuto(c: Context): Boolean = sp(c).getBoolean("update_auto", true)
    fun setUpdateAuto(c: Context, v: Boolean) = sp(c).edit().putBoolean("update_auto", v).apply()

    fun lastUpdateCheck(c: Context): Long = sp(c).getLong("update_last_check", 0L)
    fun setLastUpdateCheck(c: Context, v: Long) =
        sp(c).edit().putLong("update_last_check", v).apply()

    fun lastUpdateStatus(c: Context): String = sp(c).getString("update_last_status", "Sin comprobar") ?: "Sin comprobar"
    fun setLastUpdateStatus(c: Context, v: String) =
        sp(c).edit().putString("update_last_status", v).apply()

    fun pendingUpdatePath(c: Context): String? = sp(c).getString("update_pending_apk", null)
    fun setPendingUpdatePath(c: Context, v: String?) = sp(c).edit().putString("update_pending_apk", v).apply()

    /** Orden de los botones de la pantalla de inicio (lista de ids). */
    fun tileOrder(c: Context): List<String> {
        val s = sp(c).getString("tile_order", "") ?: ""
        return if (s.isEmpty()) emptyList() else s.split(",")
    }

    fun setTileOrder(c: Context, ids: List<String>) =
        sp(c).edit().putString("tile_order", ids.joinToString(",")).apply()

    /** Apps añadidas a la pantalla de inicio desde Ajustes. */
    fun customApps(c: Context): MutableList<CustomApp> {
        val out = mutableListOf<CustomApp>()
        try {
            val arr = JSONArray(sp(c).getString("custom_apps", "[]") ?: "[]")
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                out.add(CustomApp(o.getString("pkg"), o.getString("label")))
            }
        } catch (e: Exception) {
            // Si algo falla al leer, se empieza con la lista vacía.
        }
        return out
    }

    fun setCustomApps(c: Context, list: List<CustomApp>) {
        if (!canReadList(c, "custom_apps")) return
        val arr = JSONArray()
        for (a in list) {
            arr.put(JSONObject().put("pkg", a.pkg).put("label", a.label))
        }
        sp(c).edit().putString("custom_apps", arr.toString()).apply()
    }

    /** Contactos de la pantalla «Llamar», en el orden en que se muestran. */
    fun contacts(c: Context): MutableList<Contact> {
        val out = mutableListOf<Contact>()
        try {
            val arr = JSONArray(sp(c).getString("contacts", "[]") ?: "[]")
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                out.add(Contact(o.getLong("id"), o.getString("name"), o.getString("number"), o.optString("alias", "")))
            }
        } catch (e: Exception) {
            // Si algo falla al leer, se empieza con la lista vacía.
        }
        return out
    }

    fun setContacts(c: Context, list: List<Contact>) {
        if (!canReadList(c, "contacts")) return
        val arr = JSONArray()
        for (k in list) {
            arr.put(JSONObject().put("id", k.id).put("name", k.name).put("number", k.number).put("alias", k.alias))
        }
        sp(c).edit().putString("contacts", arr.toString()).apply()
    }

    /** Evita sobrescribir listas antiguas si su contenido no se puede interpretar. */
    private fun canReadList(c: Context, key: String): Boolean = try {
        val arr = JSONArray(sp(c).getString(key, "[]") ?: "[]")
        for (i in 0 until arr.length()) {
            val item = arr.getJSONObject(i)
            if (key == "contacts") {
                item.getLong("id")
                item.getString("name")
                item.getString("number")
            } else {
                item.getString("pkg")
                item.getString("label")
            }
        }
        true
    } catch (e: Exception) {
        false
    }

    val DEFAULT_BACKGROUND = 0xFFF2F3F7.toInt()
    val DEFAULT_ACCENT = 0xFF327BC9.toInt()

    fun background(c: Context): Int = sp(c).getInt("appearance_background", DEFAULT_BACKGROUND)
    fun accent(c: Context): Int = sp(c).getInt("appearance_accent", DEFAULT_ACCENT)
    fun setBackground(c: Context, color: Int) =
        sp(c).edit().putInt("appearance_background", color or 0xFF000000.toInt()).apply()
    fun setAccent(c: Context, color: Int) =
        sp(c).edit().putInt("appearance_accent", color or 0xFF000000.toInt()).apply()
    fun resetAppearance(c: Context) =
        sp(c).edit().remove("appearance_background").remove("appearance_accent").apply()

    data class WebShortcut(val id: String, val name: String, val url: String)
    fun webShortcuts(c: Context): List<WebShortcut> = try {
        val arr = JSONArray(sp(c).getString("web_shortcuts", "[]") ?: "[]")
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            WebShortcut(o.getString("id"), o.getString("name"), o.getString("url"))
        }
    } catch (e: Exception) { emptyList() }
    fun setWebShortcuts(c: Context, items: List<WebShortcut>) {
        val arr = JSONArray()
        items.forEach { arr.put(JSONObject().put("id", it.id).put("name", it.name).put("url", it.url)) }
        sp(c).edit().putString("web_shortcuts", arr.toString()).apply()
    }

    fun tileName(c: Context, id: String, fallback: String): String =
        sp(c).getString("tile_name_$id", fallback)?.ifBlank { fallback } ?: fallback
    fun tileEmoji(c: Context, id: String, fallback: String): String =
        sp(c).getString("tile_emoji_$id", fallback) ?: fallback
    fun tileColor(c: Context, id: String, fallback: Int): Int =
        sp(c).getInt("tile_color_$id", fallback)
    fun tileOriginal(c: Context, id: String): Boolean = sp(c).getBoolean("tile_original_$id", id.startsWith("app:"))
    fun setTileStyle(c: Context, id: String, name: String, emoji: String, color: Int, original: Boolean) =
        sp(c).edit().putString("tile_name_$id", name).putString("tile_emoji_$id", emoji)
            .putInt("tile_color_$id", color).putBoolean("tile_original_$id", original).apply()
    fun resetTileStyle(c: Context, id: String) = sp(c).edit().remove("tile_name_$id")
        .remove("tile_emoji_$id").remove("tile_color_$id").remove("tile_original_$id").apply()

    /** Indicador nuevo: no modifica preferencias de versiones anteriores. */
    fun scrollHint(c: Context): Boolean = sp(c).getBoolean("scroll_hint", true)
    fun setScrollHint(c: Context, v: Boolean) =
        sp(c).edit().putBoolean("scroll_hint", v).apply()

    /** Último tiempo descargado (JSON) y última posición conocida. */
    fun weather(c: Context): String? = sp(c).getString("weather", null)
    fun setWeather(c: Context, v: String) = sp(c).edit().putString("weather", v).apply()

    fun fixedPlace(c: Context): String = sp(c).getString("weather_fixed_place", "") ?: ""
    fun setFixedPlace(c: Context, name: String) = sp(c).edit()
        .putString("weather_fixed_place", name).remove("weather").apply()

    fun lat(c: Context): Double? =
        if (sp(c).contains("lat")) java.lang.Double.longBitsToDouble(sp(c).getLong("lat", 0L)) else null
    fun lon(c: Context): Double? =
        if (sp(c).contains("lon")) java.lang.Double.longBitsToDouble(sp(c).getLong("lon", 0L)) else null
    fun setLatLon(c: Context, lat: Double, lon: Double) = sp(c).edit()
        .putLong("lat", java.lang.Double.doubleToRawLongBits(lat))
        .putLong("lon", java.lang.Double.doubleToRawLongBits(lon)).apply()

    /** Última descarga del icono de Juegos: «dirección|hora». */
    fun gameIconStamp(c: Context): String = sp(c).getString("game_icon_stamp", "") ?: ""
    fun setGameIconStamp(c: Context, v: String) = sp(c).edit().putString("game_icon_stamp", v).apply()
}

