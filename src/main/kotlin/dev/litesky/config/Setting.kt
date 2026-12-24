package dev.litesky.config

import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.CycleButton
import net.minecraft.network.chat.Component

/**
 * One entry of the settings screen: a button and the line under it that explains it.
 * The label is "litesky.config.<key>" and the line "litesky.config.<key>.desc" in the lang file.
 */
class Setting private constructor(val key: String, val button: AbstractWidget) {
    val description: Component get() = Component.translatable("litesky.config.$key.desc")

    companion object {
        private const val WIDTH = 200
        private const val HEIGHT = 20

        /** An ON/OFF button */
        fun toggle(key: String, value: Boolean, onChange: (Boolean) -> Unit) = Setting(
            key,
            CycleButton.onOffBuilder(value)
                .create(0, 0, WIDTH, HEIGHT, label(key)) { _, newValue -> onChange(newValue) },
        )

        /** A button that does something, like opening another screen */
        fun action(key: String, onPress: () -> Unit) =
            Setting(key, Button.builder(label(key)) { onPress() }.size(WIDTH, HEIGHT).build())

        private fun label(key: String) = Component.translatable("litesky.config.$key")
    }
}