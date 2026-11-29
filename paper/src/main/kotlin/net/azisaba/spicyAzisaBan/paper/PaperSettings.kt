package net.azisaba.spicyAzisaBan.paper

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import org.bukkit.configuration.ConfigurationSection

data class PaperSettings(
    val denyWhenUnknown: Boolean,
    val signEditMutedMessage: Component?,
    val signEditUnknownMessage: Component?,
) {
    companion object {
        fun load(config: ConfigurationSection): PaperSettings =
            PaperSettings(
                denyWhenUnknown = config.getBoolean("deny-when-unknown", true),
                signEditMutedMessage = config.getString("messages.sign-edit-muted").toComponentOrNull(),
                signEditUnknownMessage = config.getString("messages.sign-edit-unknown").toComponentOrNull(),
            )

        private fun String?.toComponentOrNull(): Component? =
            if (isNullOrEmpty()) null else MiniMessage.miniMessage().deserialize(this)
    }
}
