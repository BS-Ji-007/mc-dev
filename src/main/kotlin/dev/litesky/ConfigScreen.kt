package dev.litesky

import com.mojang.blaze3d.platform.InputConstants
import com.terraformersmc.modmenu.api.ConfigScreenFactory
import com.terraformersmc.modmenu.api.ModMenuApi
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.CycleButton
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.minecraft.util.CommonColors

class ConfigScreen(private val parent: Screen?) : Screen(Component.translatable("litesky.config.title")) {
    private val top get() = height / 2 - 95

    override fun init() {
        val left = width / 2 - 100

        addRenderableWidget(
            CycleButton.onOffBuilder(ConfigStore.config.showLocation)
                .create(left, top + 30, 200, 20, Component.translatable("litesky.config.showLocation")) { _, value ->
                    ConfigStore.update(ConfigStore.config.copy(showLocation = value))
                },
        )
        addRenderableWidget(
            Button.builder(Component.translatable("litesky.config.moveHud")) { minecraft.gui.setScreen(HudEditScreen(this)) }
                .bounds(left, top + 72, 200, 20)
                .build(),
        )
        addRenderableWidget(
            CycleButton.onOffBuilder(ConfigStore.config.deletorPreview)
                .create(left, top + 120, 200, 20, Component.translatable("litesky.config.deletorPreview")) { _, value ->
                    ConfigStore.update(ConfigStore.config.copy(deletorPreview = value))
                },
        )
        addRenderableWidget(
            Button.builder(CommonComponents.GUI_DONE) { onClose() }
                .bounds(left, top + 168, 200, 20)
                .build(),
        )
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        // Dark panel so the text stays readable over a bright sky
        graphics.fill(width / 2 - 150, top - 8, width / 2 + 150, top + 196, 0x90000000.toInt())
        super.extractRenderState(graphics, mouseX, mouseY, partialTick)

        graphics.centeredText(font, title, width / 2, top, CommonColors.WHITE)
        description(graphics, "litesky.config.subtitle", top + 12)
        description(graphics, "litesky.config.showLocation.desc", top + 54)
        description(graphics, "litesky.config.moveHud.desc", top + 96)
        description(graphics, "litesky.config.deletorPreview.desc", top + 144)
    }

    private fun description(graphics: GuiGraphicsExtractor, key: String, y: Int) {
        graphics.centeredText(font, Component.translatable(key), width / 2, y, CommonColors.LIGHT_GRAY)
    }

    override fun onClose() {
        minecraft.gui.setScreen(parent)
    }
}

class HudEditScreen(private val parent: Screen) : Screen(Component.translatable("litesky.edit.title")) {
    private var hudX = ConfigStore.config.hudX
    private var hudY = ConfigStore.config.hudY

    // Where the mouse grabbed the text, relative to its top-left corner; null when not dragging
    private var grab: Pair<Double, Double>? = null

    private val preview get() = LocationHud.label ?: Component.translatable("litesky.hud.location", "Hub")
    private val previewX get() = LocationHud.toPixel(hudX, width - font.width(preview))
    private val previewY get() = LocationHud.toPixel(hudY, height - font.lineHeight)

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
        hudX = toFraction(event.x() - dx, width - font.width(preview))
        hudY = toFraction(event.y() - dy, height - font.lineHeight)
        return true
    }

    override fun mouseReleased(event: MouseButtonEvent): Boolean {
        grab = null
        return super.mouseReleased(event)
    }

    private fun toFraction(pixel: Double, freeSpace: Int): Double =
        if (freeSpace > 0) (pixel / freeSpace).coerceIn(0.0, 1.0) else 0.0

    // Saves once when the screen goes away, whether through Done or Esc
    override fun removed() {
        ConfigStore.update(ConfigStore.config.copy(hudX = hudX, hudY = hudY))
    }

    override fun onClose() {
        minecraft.gui.setScreen(parent)
    }
}

object ModMenuIntegration : ModMenuApi {
    override fun getModConfigScreenFactory() = ConfigScreenFactory(::ConfigScreen)
}