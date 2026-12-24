package dev.litesky.tooltip

import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.world.item.ItemStack

/**
 * Items in a chest-style panel (at most 9 columns and 6 rows), drawn with the chest texture
 * so it matches your resource pack. [items] maps a slot number (0 = top left) to its item.
 */
class ItemGridTooltip(
    private val title: Component,
    private val items: Map<Int, ItemStack>,
    slots: Int,
    private val columns: Int,
) : ClientTooltipComponent {
    private val rows = (slots + columns - 1) / columns
    private val panelWidth = BORDER + columns * SLOT + BORDER

    override fun getWidth(font: Font): Int = panelWidth

    // 3 extra pixels keep the next line clear of the panel
    override fun getHeight(font: Font): Int = TOP + rows * SLOT + BORDER + 3

    override fun extractImage(font: Font, x: Int, y: Int, width: Int, height: Int, graphics: GuiGraphicsExtractor) {
        val body = TOP + rows * SLOT
        // The left part with the title and slots, then the right edge; each with its bottom border
        blit(graphics, x, y, 0, 0, panelWidth - BORDER, body)
        blit(graphics, x + panelWidth - BORDER, y, RIGHT_EDGE, 0, BORDER, body)
        blit(graphics, x, y + body, 0, BOTTOM_EDGE, panelWidth - BORDER, BORDER)
        blit(graphics, x + panelWidth - BORDER, y + body, RIGHT_EDGE, BOTTOM_EDGE, BORDER, BORDER)

        graphics.text(font, title, x + 8, y + 6, TITLE_COLOR, false)
        for ((slot, stack) in items) {
            graphics.item(stack, x + 8 + slot % columns * SLOT, y + 18 + slot / columns * SLOT)
        }
    }

    private fun blit(graphics: GuiGraphicsExtractor, x: Int, y: Int, u: Int, v: Int, width: Int, height: Int) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, CHEST, x, y, u.toFloat(), v.toFloat(), width, height, 256, 256)
    }

    private companion object {
        const val SLOT = 18
        const val TOP = 17
        const val BORDER = 7
        const val TITLE_COLOR = 0xFF404040.toInt()

        // Where the chest texture has its right and bottom edges
        const val RIGHT_EDGE = 169
        const val BOTTOM_EDGE = 215
        val CHEST: Identifier = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png")
    }
}