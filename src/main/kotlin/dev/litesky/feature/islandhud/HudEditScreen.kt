package dev.litesky.feature.islandhud

import com.mojang.blaze3d.platform.InputConstants
import dev.litesky.config.Config
import dev.litesky.config.ConfigStore
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.minecraft.util.CommonColors

/** Drag the island text to move it */
class HudEditScreen(private val parent: Screen) : Screen(Component.translatable("litesky.edit.title")) {
    private var hudX = ConfigStore.config.hudX
    private var hudY = ConfigStore.config.hudY

    // Where the mouse grabbed the text, relative to its top-left corner; null when not dragging
    private var grab: Pair<Double, Double>? = null

    private val preview get() = IslandHud.label ?: Component.translatable("litesky.hud.location", "Hub")
    private val previewX get() = IslandHud.toPixel(hudX, width - font.width(preview))
    private val previewY get() = IslandHud.toPixel(hudY, height - font.lineHeight)

    override fun init() {
        addRenderableWidget(
            Button.builder(Component.translatable("litesky.edit.reset")) {
                hudX = Config().hudX
                hudY = Config().hudY
            }.bounds(width / 2 - 104, height / 2, 100, 20).build(),
        )
        addRenderableWidget(
            Button.builder(CommonComponents.GUI_DONE) { onClose() }
                .bounds(width / 2 + 4, height / 2, 100, 20)
                .build(),
        )
    }

    // Dim the world without blurring it, so you can see what the text would cover
    override fun extractBackground(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        if (minecraft.level == null) super.extractBackground(graphics, mouseX, mouseY, partialTick)
        else graphics.fill(0, 0, width, height, 0x60000000)
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick)

        val hint = Component.translatable("litesky.edit.hint")
        graphics.centeredText(font, hint, width / 2, height / 2 - 16, CommonColors.WHITE)
        graphics.outline(previewX - 3, previewY - 3, font.width(preview) + 5, font.lineHeight + 4, CommonColors.YELLOW)
        graphics.text(font, preview, previewX, previewY, CommonColors.WHITE)
    }

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        if (super.mouseClicked(event, doubleClick)) return true
        val dx = event.x() - previewX
        val dy = event.y() - previewY
        val onText = dx >= -3 && dx <= font.width(preview) + 2 && dy >= -3 && dy <= font.lineHeight + 1
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT || !onText) return false
        grab = dx to dy
        return true
    }

    override fun mouseDragged(event: MouseButtonEvent, dragX: Double, dragY: Double): Boolean {
        val (dx, dy) = grab ?: return super.mouseDragged(event, dragX, dragY)
        hudX = IslandHud.toFraction(event.x() - dx, width - font.width(preview))
        hudY = IslandHud.toFraction(event.y() - dy, height - font.lineHeight)
        return true
    }

    override fun mouseReleased(event: MouseButtonEvent): Boolean {
        grab = null
        return super.mouseReleased(event)
    }

    // Saves once when the screen goes away, whether through Done or Esc
    override fun removed() {
        ConfigStore.update { it.copy(hudX = hudX, hudY = hudY) }
    }

    override fun onClose() {
        minecraft.gui.setScreen(parent)
    }
}