package dev.litesky.feature

import dev.litesky.config.Setting
import net.minecraft.client.gui.screens.Screen

/** One part of the mod. To add one, implement this and list it in [dev.litesky.LiteSky.features]. */
interface Feature {
    /** Hook up events; called once at startup */
    fun register()

    /** This feature's entries on the settings screen; [screen] is that screen, to come back to */
    fun settings(screen: Screen): List<Setting>
}