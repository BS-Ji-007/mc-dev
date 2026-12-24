package dev.litesky.tooltip

import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.ComponentContents
import net.minecraft.network.chat.Style
import net.minecraft.network.chat.contents.PlainTextContents
import net.minecraft.util.FormattedCharSequence
import net.minecraft.util.FormattedCharSink

/**
 * A tooltip line that is drawn as a graphic instead of text. Item tooltip events only take text,
 * so ClientTooltipComponentMixin swaps this line for [create]'s result just before it is drawn.
 */
class GraphicLine(private val graphic: () -> ClientTooltipComponent) : Component, FormattedCharSequence {
    fun create(): ClientTooltipComponent = graphic()

    override fun getStyle(): Style = Style.EMPTY
    override fun getContents(): ComponentContents = PlainTextContents.EMPTY
    override fun getSiblings(): List<Component> = emptyList()
    override fun getVisualOrderText(): FormattedCharSequence = this
    override fun accept(sink: FormattedCharSink): Boolean = true
}