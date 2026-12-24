package dev.litesky.config

import com.google.gson.GsonBuilder

/**
 * Saved in config/litesky.json. Give every new field a default value:
 * then older config files, which lack the field, get that default.
 */
data class Config(
    val showLocation: Boolean = true,
    // HUD position as a fraction (0 to 1) of the free screen space
    val hudX: Double = 0.01,
    val hudY: Double = 0.02,
    val deletorPreview: Boolean = true,
) {
    fun toJson(): String = gson.toJson(this)

    companion object {
        private val gson = GsonBuilder().setPrettyPrinting().create()

        fun fromJson(json: String): Config = gson.fromJson(json, Config::class.java) ?: Config()
    }
}