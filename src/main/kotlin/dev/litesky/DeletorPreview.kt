package dev.litesky

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback
import net.minecraft.ChatFormatting
import net.minecraft.core.component.DataComponents
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack

// Shows what a Deletor is set to, as item icons inside its own tooltip
object DeletorPreview {
    private val slotCounts = mapOf(
        "PERSONAL_DELETOR_4000" to 7,
        "PERSONAL_DELETOR_5000" to 14,
        "PERSONAL_DELETOR_6000" to 21,
        "PERSONAL_DELETOR_7000" to 28,
    )
    private const val SLOT = "personal_deletor_"

    fun register() {
        ItemTooltipCallback.EVENT.register { stack, _, _, lines ->
            if (ConfigStore.config.deletorPreview) addPreview(stack, lines)
        }
    }

    // The slots are saved on the item itself, so no menu has to be opened
    private fun addPreview(stack: ItemStack, lines: MutableList<Component>) {
        val data = stack.get(DataComponents.CUSTOM_DATA)?.copyTag() ?: return
        val size = slotCounts[data.getStringOr("id", "")] ?: return

        // Slot number (0 = top left) to the SkyBlock id set there
        val items = data.keySet()
            .filter { it.startsWith(SLOT) }
            .mapNotNull { key -> key.removePrefix(SLOT).toIntOrNull()?.to(data.getStringOr(key, "")) }
            .filter { (_, id) -> id.isNotEmpty() }
            .toMap()

        val preview = mutableListOf<Component>()
        if (data.contains("PERSONAL_DELETOR_ACTIVE")) {
            val on = data.getBooleanOr("PERSONAL_DELETOR_ACTIVE", false)
            val state = Component.translatable(if (on) "litesky.preview.yes" else "litesky.preview.no")
                .withStyle(if (on) ChatFormatting.GREEN else ChatFormatting.RED, ChatFormatting.BOLD)
            preview.add(Component.translatable("litesky.preview.active", state))
        }
        preview.add(ContentsLine(items, maxOf(size, (items.keys.maxOrNull() ?: -1) + 1)))

        // Goes right above "Right-click to configure!", in place of the blank line there
        var at = lines.indexOfFirst { "Right-click to configure" in it.string }
        if (at < 0) at = lines.size
        else if (lines.getOrNull(at - 1)?.string?.isBlank() == true) lines.removeAt(--at)
        lines.addAll(at, preview)
    }
}