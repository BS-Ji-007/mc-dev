package dev.litesky

import com.terraformersmc.modmenu.api.ConfigScreenFactory
import com.terraformersmc.modmenu.api.ModMenuApi
import net.minecraft.client.Minecraft
import net.minecraft.client.OptionInstance
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.options.OptionsSubScreen
import net.minecraft.network.chat.Component

class ConfigScreen(parent: Screen) :
    OptionsSubScreen(parent, Minecraft.getInstance().options, Component.translatable("litesky.config.title")) {

    override fun addOptions() {
        val showLocation = OptionInstance.createBoolean("litesky.config.showLocation", ConfigStore.config.showLocation) {
            ConfigStore.update(ConfigStore.config.copy(showLocation = it))
        }
        list?.addBig(showLocation)
    }
}

object ModMenuIntegration : ModMenuApi {
    override fun getModConfigScreenFactory() = ConfigScreenFactory(::ConfigScreen)
}