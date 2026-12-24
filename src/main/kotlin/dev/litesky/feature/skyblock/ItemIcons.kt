package dev.litesky.skyblock

import com.google.common.collect.ImmutableMultimap
import com.mojang.authlib.GameProfile
import com.mojang.authlib.properties.Property
import com.mojang.authlib.properties.PropertyMap
import dev.litesky.LiteSky
import net.minecraft.client.Minecraft
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.Identifier
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.component.DyedItemColor
import net.minecraft.world.item.component.ResolvableProfile
import java.util.Base64
import java.util.UUID

/** Turns a SkyBlock item id into an item stack to draw */
object ItemIcons {
    fun stack(id: String): ItemStack {
        val spec = IconData[id]
        val item = Identifier.tryParse(spec.item)?.let { BuiltInRegistries.ITEM.getOptional(it).orElse(null) }
        val stack = ItemStack(item ?: Items.BARRIER)
        spec.head?.let { stack.set(DataComponents.PROFILE, head(it)) }
        spec.color?.let { stack.set(DataComponents.DYED_COLOR, DyedItemColor(it)) }
        if (spec.glint) stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
        // Custom models come from Hypixel's resource pack; without it the plain item stays
        val model = spec.model?.let(Identifier::tryParse)
        if (model != null && hasModel(model)) stack.set(DataComponents.ITEM_MODEL, model)
        return stack
    }

    private fun head(texture: String): ResolvableProfile {
        val json = """{"textures":{"SKIN":{"url":"http://textures.minecraft.net/texture/$texture"}}}"""
        val value = Base64.getEncoder().encodeToString(json.toByteArray())
        val properties = PropertyMap(ImmutableMultimap.of("textures", Property("textures", value)))
        // A fixed UUID per texture, so the game reuses the skin it already loaded
        val id = UUID.nameUUIDFromBytes(texture.toByteArray())
        return ResolvableProfile.createResolved(GameProfile(id, "", properties))
    }

    private fun hasModel(id: Identifier): Boolean {
        val models = Minecraft.getInstance().modelManager
        // Every unknown id gives the same "missing" model
        return models.getItemModel(id) !== models.getItemModel(LiteSky.id("no_such_model"))
    }
}