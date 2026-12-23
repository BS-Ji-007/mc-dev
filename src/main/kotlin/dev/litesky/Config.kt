package dev.litesky

import com.google.gson.GsonBuilder
import net.fabricmc.loader.api.FabricLoader
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText

data class Config(
    val showLocation: Boolean = true,
    // HUD position as a fraction (0 to 1) of the free screen space
    val hudX: Double = 0.01,
    val hudY: Double = 0.02,
    val deletorPreview: Boolean = true,
)

object ConfigStore {
    private val file = FabricLoader.getInstance().configDir.resolve("litesky.json")
    private val gson = GsonBuilder().setPrettyPrinting().create()

    var config = load()
        private set

    fun update(newConfig: Config) {
        config = newConfig
        runCatching { file.writeText(gson.toJson(newConfig)) }
            .onFailure { LiteSky.LOGGER.warn("Could not save {}", file, it) }
    }

    private fun load(): Config {
        if (!file.exists()) return Config()
        return runCatching { gson.fromJson(file.readText(), Config::class.java) ?: Config() }
            .getOrElse {
                LiteSky.LOGGER.warn("Could not read {}, using defaults", file, it)
                Config()
            }
    }
}