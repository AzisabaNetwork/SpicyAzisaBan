package net.azisaba.spicyAzisaBan.paper.listener

import net.azisaba.spicyAzisaBan.paper.SpicyAzisaBanPaper
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerEditBookEvent

/**
 * Prevents muted players from writing in (and signing) books.
 */
class BookListener(private val plugin: SpicyAzisaBanPaper) : Listener {
    // Called when the player saves or signs a book and quill. Cancelling it discards the edit.
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    fun onEditBook(e: PlayerEditBookEvent) {
        if (plugin.denyIfMuted(e.player, plugin.settings.bookEditMutedMessage, plugin.settings.bookEditUnknownMessage)) {
            e.isCancelled = true
        }
    }
}
