package com.example.loveandpositivity.data

import android.content.Context

/** Réglages locaux (SharedPreferences). Aucune donnée ne quitte l'appareil. */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("lp_prefs", Context.MODE_PRIVATE)

    /** Intervalle de rotation du widget en minutes ; 0 = changement manuel uniquement. */
    var widgetIntervalMin: Int
        get() = sp.getInt("interval", 30)
        set(v) = sp.edit().putInt("interval", v).apply()

    /** Catégories exclues du widget (noms de MsgCategory). */
    var widgetExcluded: Set<String>
        get() = sp.getStringSet("excluded", emptySet()) ?: emptySet()
        set(v) = sp.edit().putStringSet("excluded", v).apply()

    /** Identifiant du dernier message affiché par le widget. */
    var widgetLastId: Long
        get() = sp.getLong("widget_last_id", 0L)
        set(v) = sp.edit().putLong("widget_last_id", v).apply()

    fun clear() = sp.edit().clear().apply()
}
