package net.azisaba.spicyAzisaBan.paper.listener

import net.azisaba.spicyAzisaBan.paper.SpicyAzisaBanPaper
import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.inventory.AnvilInventory
import org.bukkit.inventory.ItemStack

/**
 * Prevents muted players from renaming items with an anvil.
 *
 * Repairing and enchanting with an anvil is still allowed, as long as the name is not changed.
 */
class AnvilListener(private val plugin: SpicyAzisaBanPaper) : Listener {
    // The rename is applied when the player takes the item out of the result slot (every way of taking it out,
    // including shift-click and hotbar keys, goes through InventoryClickEvent).
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    fun onClick(e: InventoryClickEvent) {
        val inventory = e.clickedInventory as? AnvilInventory ?: return
        if (e.slot != RESULT_SLOT) return
        val player = e.whoClicked as? Player ?: return
        if (!isRename(inventory.firstItem, e.currentItem)) return
        if (plugin.denyIfMuted(player, plugin.settings.anvilRenameMutedMessage, plugin.settings.anvilRenameUnknownMessage)) {
            e.isCancelled = true
        }
    }

    /**
     * Returns true if the result gets a custom name that the input item does not have.
     * Removing the custom name is not a rename (no text is written).
     */
    private fun isRename(input: ItemStack?, result: ItemStack?): Boolean {
        val resultName = result?.customName() ?: return false
        return resultName != input?.customName()
    }

    private fun ItemStack.customName(): Component? =
        if (hasItemMeta()) itemMeta.takeIf { it.hasDisplayName() }?.displayName() else null

    private companion object {
        const val RESULT_SLOT = 2
    }
}
