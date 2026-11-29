package net.azisaba.spicyAzisaBan.paper

import net.azisaba.spicyAzisaBan.paper.listener.MuteStateListener
import net.azisaba.spicyAzisaBan.paper.listener.SignListener
import org.bukkit.plugin.java.JavaPlugin

class SpicyAzisaBanPaper : JavaPlugin() {
    val muteStates = MuteStateStore()

    lateinit var settings: PaperSettings
        private set

    override fun onEnable() {
        saveDefaultConfig()
        settings = PaperSettings.load(config)
        server.pluginManager.registerEvents(MuteStateListener(this), this)
        server.pluginManager.registerEvents(SignListener(this), this)
    }
}
