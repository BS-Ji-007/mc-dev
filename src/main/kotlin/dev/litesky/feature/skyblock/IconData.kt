package dev.litesky.skyblock

import com.google.gson.JsonElement
import com.google.gson.JsonParser
import dev.litesky.LiteSky

/** How to draw one SkyBlock item */
data class IconSpec(
    val item: String,
    val head: String? = null,
    val color: Int? = null,
    val glint: Boolean = false,
    val model: String? = null,
)

/**
 * Reads skyblock_icons.json, which tools/gen_icons.py makes from Hypixel's item list.
 * An entry is a vanilla item id, or an object with
 * i = item, h = head texture, c = leather color, g = glint, m = item model.
 */
object IconData {
    private const val RESOURCE = "/assets/litesky/skyblock_icons.json"

    private val icons by lazy {
        runCatching { read() }
            .onFailure { LiteSky.LOGGER.warn("Could not load the item icons", it) }
            .getOrDefault(emptyMap())
    }

    /** An id without an entry is the vanilla item of the same name */
    operator fun get(id: String): IconSpec = icons[id] ?: IconSpec(id.lowercase())

    /** Every entry; throws if the file is missing or broken */
    fun read(): Map<String, IconSpec> {
        val stream = IconData::class.java.getResourceAsStream(RESOURCE) ?: error("$RESOURCE is missing")
        val json = stream.reader().use { JsonParser.parseReader(it).asJsonObject }
        return json.entrySet().associate { (id, value) -> id to parse(id, value) }
    }

    private fun parse(id: String, value: JsonElement): IconSpec {
        if (value.isJsonPrimitive) return IconSpec(value.asString)
        val entry = value.asJsonObject
        return IconSpec(
            item = entry.get("i")?.asString ?: id.lowercase(),
            head = entry.get("h")?.asString,
            color = entry.get("c")?.asInt,
            glint = entry.has("g"),
            model = entry.get("m")?.asString,
        )
    }
}