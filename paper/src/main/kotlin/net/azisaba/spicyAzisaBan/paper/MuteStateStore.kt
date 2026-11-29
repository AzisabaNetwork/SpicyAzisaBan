package net.azisaba.spicyAzisaBan.paper

import net.azisaba.azipluginmessaging.api.protocol.message.ServerboundMuteStateMessage
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Holds the latest mute state of online players, as sent from the proxy.
 */
class MuteStateStore {
    private val states = ConcurrentHashMap<UUID, ServerboundMuteStateMessage>()

    fun update(state: ServerboundMuteStateMessage) {
        states[state.player.uniqueId] = state
    }

    fun remove(uuid: UUID) {
        states.remove(uuid)
    }

    /**
     * Returns the mute status of the player at the current time.
     */
    fun getStatus(uuid: UUID, now: Long = System.currentTimeMillis()): MuteStatus {
        val state = states[uuid] ?: return MuteStatus.UNKNOWN
        return if (state.isMutedAt(now)) MuteStatus.MUTED else MuteStatus.NOT_MUTED
    }
}

enum class MuteStatus {
    /** The mute state has not been received from the proxy yet. */
    UNKNOWN,
    MUTED,
    NOT_MUTED,
}
