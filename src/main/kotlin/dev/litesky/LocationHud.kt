package dev.litesky

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements
import net.hypixel.data.type.GameType
import net.hypixel.modapi.HypixelModAPI
import net.hypixel.modapi.packet.impl.clientbound.event.ClientboundLocationPacket
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.network.chat.Component
import net.minecraft.util.CommonColors
import kotlin.jvm.optionals.getOrNull
import kotlin.math.roundToInt

object LocationHud {
    @Volatile
    var label: Component? = null
        private set

    fun register() {
        val modApi = HypixelModAPI.getInstance()
        modApi.createHandler(ClientboundLocationPacket::class.java) { packet ->
            val map = packet.map.getOrNull()
            val inSkyBlock = packet.serverType.getOrNull() == GameType.SKYBLOCK
            label = if (inSkyBlock && map != null) Component.translatable("litesky.hud.location", map) else null
        }
        modApi.subscribeToEventPacket(ClientboundLocationPacket::class.java)

        // Other servers never send a location packet, so clear the old island on disconnect
        ClientPlayConnectionEvents.DISCONNECT.register { _, _ -> label = null }

        // Before DEMO_TIMER: hidden with F1, and the F3 overlay draws on top of it
        HudElementRegistry.attachElementBefore(VanillaHudElements.DEMO_TIMER, LiteSky.id("location")) { graphics, _ ->
            draw(graphics)
        }
    }

    // A fraction of the free space, so the spot survives window resizes and GUI scale changes
    fun toPixel(fraction: Double, freeSpace: Int): Int =
        (fraction.coerceIn(0.0, 1.0) * freeSpace.coerceAtLeast(0)).roundToInt()

    private fun draw(graphics: GuiGraphicsExtractor) {
        val text = label ?: return
        val config = ConfigStore.config
        val client = Minecraft.getInstance()
        // The position editor draws its own preview
        if (!config.showLocation || client.gui.screen() is HudEditScreen) return

        val x = toPixel(config.hudX, graphics.guiWidth() - client.font.width(text))
        val y = toPixel(config.hudY, graphics.guiHeight() - client.font.lineHeight)
        graphics.text(client.font, text, x, y, CommonColors.WHITE)
    }
}