package net.azisaba.spicyAzisaBan.bungee.events

import net.azisaba.spicyAzisaBan.events.PunishmentRemovedEvent
import net.azisaba.spicyAzisaBan.punishment.Punishment
import net.md_5.bungee.api.plugin.Event

class BungeePunishmentRemovedEvent(override val punishment: Punishment) : Event(), PunishmentRemovedEvent
