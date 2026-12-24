package dev.litesky.config

import dev.litesky.LiteSky
import net.fabricmc.loader.api.FabricLoader
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText

/** The current settings, loaded once and saved on every change */
object ConfigStore {
    private val file = FabricLoader.getInstance().configDir.resolve("${LiteSky.MOD_ID}.json")

    var config = load()
        private set

    /** For example: ConfigStore.update { it.copy(showLocation = false) } */
    fun update(change: (Config) -> Config) {
        config = change(config)
        runCatching { save(config) }
            .onFailure { LiteSky.LOGGER.warn("Could not save {}", file, it) }
    }

    // Written to a temporary file first, so a crash while saving cannot leave half a config
    private fun save(config: Config) {
        val temp = file.resolveSibling("${file.fileName}.tmp")
        temp.writeText(config.toJson())
        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
    }

    private fun load(): Config {
        if (!file.exists()) return Config()
        return runCatching { Config.fromJson(file.readText()) }
            .onFailure {
                LiteSky.LOGGER.warn("Could not read {}, using defaults", file, it)
                backUp()
            }
            .getOrDefault(Config())
    }

    // The next save overwrites an unreadable file, so keep a copy of what was in it
    private fun backUp() {
        val backup = file.resolveSibling("${file.fileName}.bak")
        runCatching { Files.copy(file, backup, StandardCopyOption.REPLACE_EXISTING) }
            .onFailure { LiteSky.LOGGER.warn("Could not back up {}", file, it) }
    }
}