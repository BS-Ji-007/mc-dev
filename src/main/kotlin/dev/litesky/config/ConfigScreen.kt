package dev.litesky.config

import dev.litesky.LiteSky
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.ScrollableLayout
import net.minecraft.client.gui.components.StringWidget
import net.minecraft.client.gui.layouts.FrameLayout
import net.minecraft.client.gui.layouts.LinearLayout
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.minecraft.util.CommonColors

/**
 * The /litesky screen: the settings of every feature in one column, which scrolls
 * when it gets too tall. Features only list their settings; nothing is placed by hand.
 */
class ConfigScreen(private val parent: Screen?) : Screen(Component.translatable("litesky.config.title")) {
    private var column: LinearLayout? = null

    override fun init() {
        val settings = vertical(FEATURE_GAP)
        for (feature in LiteSky.features) {
            val group = settings.addChild(vertical(SETTING_GAP))
            for (setting in feature.settings(this)) {
                val entry = group.addChild(vertical(LINE_GAP))
                entry.addChild(setting.button)
                entry.addChild(text(setting.description, CommonColors.LIGHT_GRAY))
            }
        }
        settings.arrangeElements()

        val header = vertical(TITLE_GAP)
        header.addChild(text(title, CommonColors.WHITE))
        header.addChild(text(Component.translatable("litesky.config.subtitle"), CommonColors.LIGHT_GRAY))
        header.arrangeElements()

        val done = Button.builder(CommonComponents.GUI_DONE) { onClose() }.width(200).build()

        // The settings get whatever height the title, the Done button and the margins leave
        val list = ScrollableLayout(minecraft, settings, height)
        list.setMaxHeight(height - header.height - SETTING_GAP - FEATURE_GAP - done.height - 2 * PADDING)

        val column = vertical(0)
        column.addChild(header)
        column.addChild(list) { it.paddingTop(SETTING_GAP) }
        column.addChild(done) { it.paddingTop(FEATURE_GAP) }
        column.arrangeElements()
        FrameLayout.centerInRectangle(column, 0, 0, width, height)
        column.visitWidgets { addRenderableWidget(it) }
        this.column = column
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        // Dark panel so the text stays readable over a bright sky
        column?.let {
            graphics.fill(width / 2 - 150, it.y - PADDING, width / 2 + 150, it.y + it.height + PADDING, PANEL_COLOR)
        }
        super.extractRenderState(graphics, mouseX, mouseY, partialTick)
    }

    override fun onClose() {
        minecraft.gui.setScreen(parent)
    }

    private fun vertical(spacing: Int): LinearLayout {
        val layout = LinearLayout.vertical().spacing(spacing)
        layout.defaultCellSetting().alignHorizontallyCenter()
        return layout
    }

    private fun text(text: Component, color: Int) =
        StringWidget(text.copy().withColor(color and 0xFFFFFF), font)

    private companion object {
        const val TITLE_GAP = 3
        const val LINE_GAP = 4
        const val SETTING_GAP = 9
        const val FEATURE_GAP = 15
        const val PADDING = 8
        const val PANEL_COLOR = 0x90000000.toInt()
    }
}