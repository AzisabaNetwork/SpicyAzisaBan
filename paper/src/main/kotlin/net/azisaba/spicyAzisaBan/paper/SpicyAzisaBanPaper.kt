package net.azisaba.spicyAzisaBan.paper

import net.azisaba.spicyAzisaBan.paper.listener.AnvilListener
import net.azisaba.spicyAzisaBan.paper.listener.BookListener
import net.azisaba.spicyAzisaBan.paper.listener.MuteStateListener
import net.azisaba.spicyAzisaBan.paper.listener.SignListener
import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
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
        server.pluginManager.registerEvents(AnvilListener(this), this)
        server.pluginManager.registerEvents(BookListener(this), this)
    }

    /**
     * Returns true if the player should be denied an action because they are muted (or their mute state is not known
     * yet and `deny-when-unknown` is enabled), sending the matching message to the player.
     */
    fun denyIfMuted(player: Player, mutedMessage: Component?, unknownMessage: Component?): Boolean {
        val message = when (muteStates.getStatus(player.uniqueId)) {
            MuteStatus.NOT_MUTED -> return false
            MuteStatus.MUTED -> mutedMessage
            MuteStatus.UNKNOWN -> if (settings.denyWhenUnknown) unknownMessage else return false
        }
        message?.let { player.sendMessage(it) }
        return true
    }
}
