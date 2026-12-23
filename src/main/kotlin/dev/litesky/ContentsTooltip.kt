package dev.litesky

import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.ComponentContents
import net.minecraft.network.chat.Style
import net.minecraft.network.chat.contents.PlainTextContents
import net.minecraft.resources.Identifier
import net.minecraft.util.FormattedCharSequence
import net.minecraft.util.FormattedCharSink

// A placeholder tooltip line that ClientTooltipComponentMixin swaps for the drawn panel
class ContentsLine(val items: Map<Int, String>, val slots: Int) : Component, FormattedCharSequence {
    override fun getStyle(): Style = Style.EMPTY
    override fun getContents(): ComponentContents = PlainTextContents.EMPTY
    override fun getSiblings(): List<Component> = emptyList()
    override fun getVisualOrderText(): FormattedCharSequence = this
    override fun accept(sink: FormattedCharSink): Boolean = true
}

// Item icons in a chest-style panel, drawn with the chest texture so it matches your resource pack
class ContentsTooltip(line: ContentsLine) : ClientTooltipComponent {
    private val rows = (line.slots + COLUMNS - 1) / COLUMNS
    private val icons = line.items.mapValues { ItemIcons.stack(it.value) }

    override fun getWidth(font: Font): Int = WIDTH

    // 3 extra pixels keep the next line clear of the panel
    override fun getHeight(font: Font): Int = TOP + rows * SLOT + BORDER + 3

    override fun extractImage(font: Font, x: Int, y: Int, width: Int, height: Int, graphics: GuiGraphicsExtractor) {
        val body = TOP + rows * SLOT
        // The left part with the title and slots, then the right edge; each with its bottom border
        blit(graphics, x, y, 0, 0, WIDTH - BORDER, body)
        blit(graphics, x + WIDTH - BORDER, y, RIGHT_EDGE, 0, BORDER, body)
        blit(graphics, x, y + body, 0, BOTTOM_EDGE, WIDTH - BORDER, BORDER)
        blit(graphics, x + WIDTH - BORDER, y + body, RIGHT_EDGE, BOTTOM_EDGE, BORDER, BORDER)

        val title = Component.translatable("litesky.preview.contents")
        graphics.text(font, title, x + 8, y + 6, 0xFF404040.toInt(), false)
        for ((slot, stack) in icons) {
            graphics.item(stack, x + 8 + slot % COLUMNS * SLOT, y + 18 + slot / COLUMNS * SLOT)
        }
    }

    private fun blit(graphics: GuiGraphicsExtractor, x: Int, y: Int, u: Int, v: Int, width: Int, height: Int) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, CHEST, x, y, u.toFloat(), v.toFloat(), width, height, 256, 256)
    }

    private companion object {
        const val COLUMNS = 7 // same as the in-game Deletor menu
        const val SLOT = 18
        const val TOP = 17
        const val BORDER = 7
        const val WIDTH = BORDER + COLUMNS * SLOT + BORDER

        // Where the chest texture has its right and bottom edges
        const val RIGHT_EDGE = 169
        const val BOTTOM_EDGE = 215
        val CHEST: Identifier = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png")
    }
}