package net.azisaba.spicyAzisaBan.events

import net.azisaba.spicyAzisaBan.punishment.Punishment

/**
 * Called when a punishment is applied.
 */
interface PunishmentEvent {
    val punishment: Punishment
}
