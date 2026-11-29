package net.azisaba.spicyAzisaBan.velocity.apm

import com.velocitypowered.api.event.Subscribe
import com.velocitypowered.api.event.connection.DisconnectEvent
import com.velocitypowered.api.proxy.ProxyServer
import net.azisaba.azipluginmessaging.api.AziPluginMessagingProvider
import net.azisaba.azipluginmessaging.api.entity.SimplePlayer
import net.azisaba.azipluginmessaging.api.protocol.Protocol
import net.azisaba.azipluginmessaging.api.protocol.message.ServerboundMuteStateMessage
import net.azisaba.spicyAzisaBan.SpicyAzisaBan
import net.azisaba.spicyAzisaBan.punishment.Punishment
import net.azisaba.spicyAzisaBan.util.Util.getIPAddress
import net.azisaba.spicyAzisaBan.util.Util.reconstructIPAddress
import net.azisaba.spicyAzisaBan.velocity.VelocityPlayerActor
import net.azisaba.spicyAzisaBan.velocity.events.VelocityPunishmentEvent
import net.azisaba.spicyAzisaBan.velocity.events.VelocityPunishmentRemovedEvent
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import net.azisaba.azipluginmessaging.api.punishment.PunishmentType as APMPunishmentType
import net.azisaba.azipluginmessaging.api.server.ServerConnection as APMServerConnection

/**
 * Sends the mute state of players to the backend server they are connected to, via AziPluginMessaging.
 * - when the encryption handshake with the server is completed (= right after joining/switching the server)
 * - when a mute that targets the player is added or removed
 *
 * This class must only be loaded when AziPluginMessaging is installed.
 */
class MuteStateSync(private val server: ProxyServer) {
    /** Connections which completed the encryption handshake, keyed by player uuid. */
    private val connections = ConcurrentHashMap<UUID, APMServerConnection>()

    /** Single thread to keep the order of the packets (the latest state must be sent last). */
    private val executor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "SpicyAzisaBan-MuteStateSync").apply { isDaemon = true }
    }

    fun register(plugin: Any) {
        AziPluginMessagingProvider.get().proxy.addEncryptionEstablishedListener { connection ->
            val uuid = connection.player.uniqueId
            connections[uuid] = connection
            sendAsync(uuid, noCache = false)
        }
        server.eventManager.register(plugin, this)
    }

    @Subscribe
    fun onPunishment(e: VelocityPunishmentEvent) {
        sendToTargets(e.punishment)
    }

    @Subscribe
    fun onPunishmentRemoved(e: VelocityPunishmentRemovedEvent) {
        sendToTargets(e.punishment)
    }

    @Subscribe
    fun onDisconnect(e: DisconnectEvent) {
        connections.remove(e.player.uniqueId)
    }

    private fun sendToTargets(punishment: Punishment) {
        if (!punishment.type.isMute()) return
        server.allPlayers
            .filter { player ->
                if (punishment.type.isIPBased()) {
                    VelocityPlayerActor(player).getIPAddressOrNull() == punishment.target
                } else {
                    player.uniqueId.toString() == punishment.target
                }
            }
            .forEach { sendAsync(it.uniqueId, noCache = true) }
    }

    private fun sendAsync(uuid: UUID, noCache: Boolean) {
        executor.execute {
            try {
                send(uuid, noCache)
            } catch (e: Exception) {
                SpicyAzisaBan.LOGGER.warning("Failed to send mute state of $uuid")
                e.printStackTrace()
            }
        }
    }

    private fun send(uuid: UUID, noCache: Boolean) {
        val connection = connections[uuid] ?: return // the state will be sent after the handshake
        val player = server.getPlayer(uuid).orElse(null) ?: return
        val serverName = connection.serverInfo.name
        if (player.currentServer.orElse(null)?.serverInfo?.name != serverName) return
        val actor = VelocityPlayerActor(player)
        val punishment = Punishment.canSpeak(uuid, actor.getIPAddressOrNull(), serverName, noCache).complete()
        val apmPlayer = SimplePlayer(uuid, player.username)
        val msg = if (punishment == null || punishment.type.hasExemptPermission(actor, serverName).complete()) {
            ServerboundMuteStateMessage.notMuted(apmPlayer)
        } else {
            ServerboundMuteStateMessage.muted(
                apmPlayer,
                punishment.id,
                APMPunishmentType.valueOf(punishment.type.name),
                punishment.end.serializeAsLong(),
            )
        }
        // skip if the player has completed another handshake (switched the server) while querying the database
        if (connections[uuid] !== connection) return
        Protocol.S_MUTE_STATE.sendPacket(connection, msg)
    }

    private fun VelocityPlayerActor.getIPAddressOrNull(): String? =
        try {
            getRemoteAddress().getIPAddress()?.reconstructIPAddress()
        } catch (e: IllegalStateException) {
            null
        }
}
