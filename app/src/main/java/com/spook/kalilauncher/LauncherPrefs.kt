package com.spook.kalilauncher

import android.content.Context

/** Preferências do launcher: apps ocultos, dock customizado e exibição dos ocultos. */
object LauncherPrefs {
    private const val FILE = "launcher_prefs"
    private const val KEY_HIDDEN = "hidden_apps"
    private const val KEY_DOCK = "dock_apps"
    private const val KEY_SHOW_HIDDEN = "show_hidden"
    private const val KEY_FAVS = "favorite_apps"
    private const val KEY_COLUMNS = "grid_columns"
    private const val KEY_SORT = "sort_mode"
    private const val KEY_USAGE = "usage_counts"
    private const val KEY_CLOCK24 = "clock_24h"

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun hidden(ctx: Context): Set<String> =
        prefs(ctx).getStringSet(KEY_HIDDEN, emptySet()) ?: emptySet()

    fun setHidden(ctx: Context, pkgs: Set<String>) {
        prefs(ctx).edit().putStringSet(KEY_HIDDEN, pkgs).apply()
    }

    fun clearHidden(ctx: Context) {
        prefs(ctx).edit().remove(KEY_HIDDEN).apply()
    }

    /** null = dock padrão do sistema (telefone, SMS, câmera, navegador). */
    fun dock(ctx: Context): List<String>? {
        val raw = prefs(ctx).getString(KEY_DOCK, null) ?: return null
        return raw.split(",").filter { it.isNotBlank() }
    }

    fun setDock(ctx: Context, pkgs: List<String>) {
        prefs(ctx).edit().putString(KEY_DOCK, pkgs.joinToString(",")).apply()
    }

    fun clearDock(ctx: Context) {
        prefs(ctx).edit().remove(KEY_DOCK).apply()
    }

    fun showHidden(ctx: Context): Boolean =
        prefs(ctx).getBoolean(KEY_SHOW_HIDDEN, false)

    fun setShowHidden(ctx: Context, v: Boolean) {
        prefs(ctx).edit().putBoolean(KEY_SHOW_HIDDEN, v).apply()
    }

    // ── Favoritos ("fixados no topo") ─────────────────────────────────────
    fun favorites(ctx: Context): Set<String> =
        prefs(ctx).getStringSet(KEY_FAVS, emptySet()) ?: emptySet()

    fun setFavorites(ctx: Context, pkgs: Set<String>) {
        prefs(ctx).edit().putStringSet(KEY_FAVS, pkgs).apply()
    }

    // ── Grade: colunas (4/5) e ordenação (az/uso) ─────────────────────────
    fun columns(ctx: Context): Int = prefs(ctx).getInt(KEY_COLUMNS, 4)

    fun setColumns(ctx: Context, n: Int) {
        prefs(ctx).edit().putInt(KEY_COLUMNS, n).apply()
    }

    fun sortMode(ctx: Context): String = prefs(ctx).getString(KEY_SORT, "az") ?: "az"

    fun setSortMode(ctx: Context, mode: String) {
        prefs(ctx).edit().putString(KEY_SORT, mode).apply()
    }

    // ── Contagem de uso (para ordenar por "mais usados") ─────────────────
    fun usage(ctx: Context): Map<String, Int> =
        (prefs(ctx).getString(KEY_USAGE, "") ?: "")
            .split(";")
            .mapNotNull {
                val p = it.split("=")
                if (p.size == 2) p[1].toIntOrNull()?.let { n -> p[0] to n } else null
            }
            .toMap()

    fun registerUse(ctx: Context, pkg: String) {
        val atual = usage(ctx).toMutableMap()
        atual[pkg] = (atual[pkg] ?: 0) + 1
        prefs(ctx).edit()
            .putString(KEY_USAGE, atual.entries.joinToString(";") { "${it.key}=${it.value}" })
            .apply()
    }

    // ── Relógio 12h/24h ────────────────────────────────────────────────────
    fun clock24(ctx: Context): Boolean = prefs(ctx).getBoolean(KEY_CLOCK24, true)

    fun setClock24(ctx: Context, v: Boolean) {
        prefs(ctx).edit().putBoolean(KEY_CLOCK24, v).apply()
    }
}
