package dev.litesky

import com.google.common.collect.ImmutableMultimap
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.mojang.authlib.GameProfile
import com.mojang.authlib.properties.Property
import com.mojang.authlib.properties.PropertyMap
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

// Turns a SkyBlock item id into an item to draw, using data made from Hypixel's item list.
// An entry is a vanilla item id, or an object with
// i = item, h = head texture, c = leather color, g = glint, m = item model
object ItemIcons {
    private val data: JsonObject by lazy {
        ItemIcons::class.java.getResourceAsStream("/assets/litesky/skyblock_icons.json")
            ?.reader()?.use { JsonParser.parseReader(it).asJsonObject } ?: JsonObject()
    }

    fun stack(id: String): ItemStack {
        val entry = data.get(id)
        val extras = entry as? JsonObject
        // An id without an entry is the vanilla item of the same name
        val name = extras?.get("i")?.asString ?: entry?.asString ?: id.lowercase()
        val item = Identifier.tryParse(name)?.let { BuiltInRegistries.ITEM.getOptional(it).orElse(null) }
        val stack = ItemStack(item ?: Items.BARRIER)
        if (extras == null) return stack

        extras.get("h")?.let { stack.set(DataComponents.PROFILE, head(it.asString)) }
        extras.get("c")?.let { stack.set(DataComponents.DYED_COLOR, DyedItemColor(it.asInt)) }
        if (extras.has("g")) stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
        // Custom models come from Hypixel's resource pack; without it the plain item stays
        val model = extras.get("m")?.asString?.let(Identifier::tryParse)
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