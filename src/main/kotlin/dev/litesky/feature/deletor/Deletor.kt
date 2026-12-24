package dev.litesky.feature.deletor

import net.minecraft.nbt.CompoundTag

/** What a Personal Deletor is set to, as saved in the item's own data */
data class Deletor(
    val slots: Int,
    /** Menu slot (0 = top left) to the SkyBlock id set there */
    val items: Map<Int, String>,
    /** The on/off switch; null when the item does not say */
    val active: Boolean?,
) {
    companion object {
        /** Slots per tier: https://hypixelskyblock.minecraft.wiki/w/Personal_Deletor_4000 */
        private val SLOTS = mapOf(
            "PERSONAL_DELETOR_4000" to 7,
            "PERSONAL_DELETOR_5000" to 14,
            "PERSONAL_DELETOR_6000" to 21,
            "PERSONAL_DELETOR_7000" to 28,
        )
        private const val SLOT_KEY = "personal_deletor_"
        private const val ACTIVE_KEY = "PERSONAL_DELETOR_ACTIVE"
        private const val MAX_SLOTS = 42 // 6 rows of 7, the most the panel can draw

        /** Null if the item is not a Deletor */
        fun from(data: CompoundTag): Deletor? {
            val size = SLOTS[data.getStringOr("id", "")] ?: return null
            val items = data.keySet()
                .filter { it.startsWith(SLOT_KEY) }
                .mapNotNull { key -> key.removePrefix(SLOT_KEY).toIntOrNull()?.to(data.getStringOr(key, "")) }
                .filter { (slot, id) -> slot in 0 until MAX_SLOTS && id.isNotEmpty() }
                .toMap()
            val active = if (data.contains(ACTIVE_KEY)) data.getBooleanOr(ACTIVE_KEY, false) else null
            // The grid grows if a slot is past the usual size, so no item is hidden
            return Deletor(maxOf(size, (items.keys.maxOrNull() ?: -1) + 1), items, active)
        }
    }
}