package com.meuport.mxvsatv.paths

import android.content.Context
import java.io.File

object PathManager {
    private const val PREFS_NAME = "mxvsatv_launcher_prefs"
    private const val KEY_GAME_DIR = "game_dir_path"
    private const val KEY_ACTIVE_DRIVER = "active_driver_name"

    const val DEFAULT_GAME_DIR = "/storage/emulated/0/MXvsATV/game"

    data class ValidationResult(val ok: Boolean, val message: String)

    fun getGameDir(context: Context): File {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_GAME_DIR, DEFAULT_GAME_DIR).orEmpty().trim()
        return File(if (saved.isEmpty()) DEFAULT_GAME_DIR else saved)
    }

    fun setGameDir(context: Context, path: String) {
        val normalized = path.trim().ifEmpty { DEFAULT_GAME_DIR }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_GAME_DIR, normalized)
            .apply()
    }

    fun getDriversWorkDir(context: Context): File =
        File(context.filesDir, "drivers").apply { mkdirs() }

    fun getTaevyConfigDir(context: Context): File =
        File(context.filesDir, "taevy").apply { mkdirs() }

    fun getActiveDriver(context: Context): String? =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ACTIVE_DRIVER, null)

    fun setActiveDriver(context: Context, driverName: String?) {
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        if (driverName.isNullOrBlank()) {
            editor.remove(KEY_ACTIVE_DRIVER)
        } else {
            editor.putString(KEY_ACTIVE_DRIVER, driverName.trim())
        }
        editor.apply()
    }

    fun listInstalledDrivers(context: Context): List<String> =
        getDriversWorkDir(context)
            .listFiles()
            ?.filter { it.isDirectory }
            ?.map { it.name }
            ?.sorted()
            .orEmpty()

    fun validateGameDir(dir: File): ValidationResult {
        if (!dir.exists()) return ValidationResult(false, "Pasta não existe")
        if (!dir.isDirectory) return ValidationResult(false, "Caminho não é uma pasta")
        if (!dir.canRead()) return ValidationResult(false, "Sem permissão de leitura")
        val items = dir.listFiles().orEmpty()
        if (items.isEmpty()) return ValidationResult(false, "Pasta vazia")
        return ValidationResult(true, "OK (${items.size} itens)")
    }
}