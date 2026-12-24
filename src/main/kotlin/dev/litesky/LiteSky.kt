package dev.litesky

import dev.litesky.config.ConfigScreen
import dev.litesky.feature.Feature
import dev.litesky.feature.deletor.DeletorPreview
import dev.litesky.feature.islandhud.IslandHud
import dev.litesky.skyblock.SkyBlockLocation
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.minecraft.resources.Identifier
import org.slf4j.Logger
import org.slf4j.LoggerFactory

object LiteSky : ClientModInitializer {
    const val MOD_ID: String = "litesky"

    val LOGGER: Logger = LoggerFactory.getLogger(MOD_ID)

    /** Every feature, in the order the settings screen lists them */
    val features: List<Feature> = listOf(IslandHud, DeletorPreview)

    override fun onInitializeClient() {
        SkyBlockLocation.register()
        features.forEach(Feature::register)
        registerCommand()
    }

    fun id(path: String): Identifier = Identifier.fromNamespaceAndPath(MOD_ID, path)

    // A Fabric client command: it runs on your PC and is never sent to Hypixel
    private fun registerCommand() {
        ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            dispatcher.register(
                ClientCommands.literal(MOD_ID).executes { context ->
                    val client = context.source.client
                    // Next tick: the chat screen closes itself after a command and would close ours too
                    client.schedule { client.gui.setScreen(ConfigScreen(null)) }
                    1
                },
            )
        }
    }
}
