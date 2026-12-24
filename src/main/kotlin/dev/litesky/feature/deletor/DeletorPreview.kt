package dev.litesky.feature.deletor

import dev.litesky.config.ConfigStore
import dev.litesky.config.Setting
import dev.litesky.feature.Feature
import dev.litesky.skyblock.ItemIcons
import dev.litesky.skyblock.skyBlockData
import dev.litesky.tooltip.GraphicLine
import dev.litesky.tooltip.ItemGridTooltip
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback
import net.minecraft.ChatFormatting
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component

/** Shows what a Deletor is set to, as item icons inside its own tooltip */
object DeletorPreview : Feature {
    private const val MENU_COLUMNS = 7 // same as the in-game Deletor menu
    private const val MENU_HINT = "Right-click to configure"

    override fun register() {
        ItemTooltipCallback.EVENT.register { stack, _, _, lines ->
            if (!ConfigStore.config.deletorPreview) return@register
            val deletor = stack.skyBlockData?.let { Deletor.from(it) } ?: return@register
            insert(lines, previewLines(deletor))
        }
    }

    override fun settings(screen: Screen) = listOf(
        Setting.toggle("deletorPreview", ConfigStore.config.deletorPreview) { value ->
            ConfigStore.update { it.copy(deletorPreview = value) }
        },
    )

    private fun previewLines(deletor: Deletor): List<Component> = buildList {
        deletor.active?.let { on ->
            val state = Component.translatable(if (on) "litesky.preview.yes" else "litesky.preview.no")
                .withStyle(if (on) ChatFormatting.GREEN else ChatFormatting.RED, ChatFormatting.BOLD)
            add(Component.translatable("litesky.preview.active", state))
        }
        add(
            GraphicLine {
                ItemGridTooltip(
                    title = Component.translatable("litesky.preview.contents"),
                    items = deletor.items.mapValues { ItemIcons.stack(it.value) },
                    slots = deletor.slots,
                    columns = MENU_COLUMNS,
                )
            },
        )
    }

    /** Right above "Right-click to configure!", in place of the blank line there; at the end without it */
    internal fun insert(lines: MutableList<Component>, preview: List<Component>) {
        var at = lines.indexOfFirst { MENU_HINT in it.string }
        if (at < 0) at = lines.size
        else if (lines.getOrNull(at - 1)?.string?.isBlank() == true) lines.removeAt(--at)
        lines.addAll(at, preview)
    }
}