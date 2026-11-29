package net.azisaba.spicyAzisaBan.paper.listener

import io.papermc.paper.event.player.PlayerOpenSignEvent
import net.azisaba.spicyAzisaBan.paper.MuteStatus
import net.azisaba.spicyAzisaBan.paper.SpicyAzisaBanPaper
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.SignChangeEvent

/**
 * Prevents muted players from editing signs.
 */
class SignListener(private val plugin: SpicyAzisaBanPaper) : Listener {
    // Don't open the editor in the first place, except for signs opened by other plugins (e.g. text input GUIs)
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    fun onOpenSign(e: PlayerOpenSignEvent) {
        if (e.cause == PlayerOpenSignEvent.Cause.PLUGIN) return
        if (shouldDeny(e.player)) {
            e.isCancelled = true
        }
    }

    // Final guard: this is where the text is actually changed
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    fun onSignChange(e: SignChangeEvent) {
        if (shouldDeny(e.player)) {
            e.isCancelled = true
        }
    }

    private fun shouldDeny(player: Player): Boolean {
        val settings = plugin.settings
        val message = when (plugin.muteStates.getStatus(player.uniqueId)) {
            MuteStatus.NOT_MUTED -> return false
            MuteStatus.MUTED -> settings.signEditMutedMessage
            MuteStatus.UNKNOWN -> if (settings.denyWhenUnknown) settings.signEditUnknownMessage else return false
        }
        message?.let { player.sendMessage(it) }
        return true
    }
}
