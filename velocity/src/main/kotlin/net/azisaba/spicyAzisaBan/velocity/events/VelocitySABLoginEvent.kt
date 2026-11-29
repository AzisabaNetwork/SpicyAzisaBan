package net.azisaba.spicyAzisaBan.velocity.events

import net.azisaba.spicyAzisaBan.events.SABLoginEvent
import net.azisaba.spicyAzisaBan.struct.LoginData

class VelocitySABLoginEvent(override val loginData: LoginData) : SABLoginEvent
