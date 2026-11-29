package net.azisaba.spicyAzisaBan.paper.listener

import net.azisaba.azipluginmessaging.spigot.event.MuteStateReceivedEvent
import net.azisaba.spicyAzisaBan.paper.SpicyAzisaBanPaper
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent

class MuteStateListener(private val plugin: SpicyAzisaBanPaper) : Listener {
    @EventHandler
    fun onMuteStateReceived(e: MuteStateReceivedEvent) {
        // ignore the state of a player who already left (the packet arrived after quitting)
        if (plugin.server.getPlayer(e.msg.player.uniqueId) == null) return
        plugin.muteStates.update(e.msg)
    }

    // The proxy sends the state again after every handshake, so forget the old state when the player (re)joins.
    @EventHandler(priority = EventPriority.LOWEST)
    fun onJoin(e: PlayerJoinEvent) {
        plugin.muteStates.remove(e.player.uniqueId)
    }

    @EventHandler(priority = EventPriority.MONITOR)
    fun onQuit(e: PlayerQuitEvent) {
        plugin.muteStates.remove(e.player.uniqueId)
    }
}
