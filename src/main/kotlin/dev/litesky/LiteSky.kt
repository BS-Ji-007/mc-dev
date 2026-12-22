package dev.litesky

import net.fabricmc.api.ClientModInitializer
import net.minecraft.resources.Identifier
import org.slf4j.LoggerFactory

object LiteSky : ClientModInitializer {
    const val MOD_ID: String = "litesky"

    val LOGGER = LoggerFactory.getLogger(MOD_ID)

    override fun onInitializeClient() {
        LocationHud.register()
    }

    fun id(path: String): Identifier
		= Identifier.fromNamespaceAndPath(MOD_ID, path)
}
