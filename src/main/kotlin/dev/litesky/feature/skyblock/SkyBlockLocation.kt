package dev.litesky.skyblock

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.hypixel.data.type.GameType
import net.hypixel.modapi.HypixelModAPI
import net.hypixel.modapi.packet.impl.clientbound.event.ClientboundLocationPacket
import kotlin.jvm.optionals.getOrNull

/** Where you are on SkyBlock, as Hypixel's official Mod API reports it */
object SkyBlockLocation {
    /** Island name such as "Hub"; null outside SkyBlock */
    @Volatile
    var island: String? = null
        private set

    fun register() {
        val modApi = HypixelModAPI.getInstance()
        modApi.createHandler(ClientboundLocationPacket::class.java) { packet ->
            val inSkyBlock = packet.serverType.getOrNull() == GameType.SKYBLOCK
            island = if (inSkyBlock) packet.map.getOrNull() else null
        }
        modApi.subscribeToEventPacket(ClientboundLocationPacket::class.java)

        // Other servers never send a location packet, so clear the old island on disconnect
        ClientPlayConnectionEvents.DISCONNECT.register { _, _ -> island = null }
    }
}