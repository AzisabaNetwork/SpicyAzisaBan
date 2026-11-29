package net.azisaba.spicyAzisaBan.velocity.events

import net.azisaba.spicyAzisaBan.events.PunishmentRemovedEvent
import net.azisaba.spicyAzisaBan.punishment.Punishment

class VelocityPunishmentRemovedEvent(override val punishment: Punishment) : PunishmentRemovedEvent
