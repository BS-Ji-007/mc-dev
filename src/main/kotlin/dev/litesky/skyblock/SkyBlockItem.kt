package dev.litesky.skyblock

import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.item.ItemStack

/** SkyBlock keeps its own item data (id, settings, ...) in the custom data component */
val ItemStack.skyBlockData: CompoundTag?
    get() = get(DataComponents.CUSTOM_DATA)?.copyTag()