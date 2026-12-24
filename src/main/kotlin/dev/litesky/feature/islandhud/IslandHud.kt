package dev.litesky.feature.islandhud

import dev.litesky.LiteSky
import dev.litesky.config.ConfigStore
import dev.litesky.config.Setting
import dev.litesky.feature.Feature
import dev.litesky.skyblock.SkyBlockLocation
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import net.minecraft.util.CommonColors
import kotlin.math.roundToInt

/** Shows the SkyBlock island you are on, wherever you dragged it */
object IslandHud : Feature {
    /** The text to show; null outside SkyBlock */
    val label: Component?
        get() = SkyBlockLocation.island?.let { Component.translatable("litesky.hud.location", it) }

    override fun register() {
        // Before DEMO_TIMER: hidden with F1, and the F3 overlay draws on top of it
        HudElementRegistry.attachElementBefore(VanillaHudElements.DEMO_TIMER, LiteSky.id("location")) { graphics, _ ->
            draw(graphics)
        }
    }

    override fun settings(screen: Screen) = listOf(
        Setting.toggle("showLocation", ConfigStore.config.showLocation) { value ->
            ConfigStore.update { it.copy(showLocation = value) }
        },
        Setting.action("moveHud") { Minecraft.getInstance().gui.setScreen(HudEditScreen(screen)) },
    )

    // A fraction of the free space, so the spot survives window resizes and GUI scale changes
    fun toPixel(fraction: Double, freeSpace: Int): Int =
        (fraction.coerceIn(0.0, 1.0) * freeSpace.coerceAtLeast(0)).roundToInt()

    fun toFraction(pixel: Double, freeSpace: Int): Double =
        if (freeSpace > 0) (pixel / freeSpace).coerceIn(0.0, 1.0) else 0.0

    private fun draw(graphics: GuiGraphicsExtractor) {
        val config = ConfigStore.config
        val client = Minecraft.getInstance()
        // The position editor draws its own preview
        if (!config.showLocation || client.gui.screen() is HudEditScreen) return
        val text = label ?: return

        val x = toPixel(config.hudX, graphics.guiWidth() - client.font.width(text))
        val y = toPixel(config.hudY, graphics.guiHeight() - client.font.lineHeight)
        graphics.text(client.font, text, x, y, CommonColors.WHITE)
    }
}