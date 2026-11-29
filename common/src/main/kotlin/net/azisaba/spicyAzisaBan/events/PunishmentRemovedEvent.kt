package net.azisaba.spicyAzisaBan.events

import net.azisaba.spicyAzisaBan.punishment.Punishment

/**
 * Called when a punishment is removed (unban, unmute, unpunish), on every proxy instance.
 */
interface PunishmentRemovedEvent {
    val punishment: Punishment
}
