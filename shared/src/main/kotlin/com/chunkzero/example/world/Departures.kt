package com.chunkzero.example.world

import com.chunkzero.chunk.backend.api.Destination
import com.chunkzero.chunk.multistom.SessionScope
import com.chunkzero.chunk.multistom.coroutines
import com.chunkzero.chunk.runtime.MoveResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.future.await
import kotlinx.coroutines.launch
import net.kyori.adventure.sound.Sound
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.minestom.server.entity.Player
import net.minestom.server.sound.SoundEvent
import org.slf4j.LoggerFactory

/** Sends players to [destination], called [place] in messages, and explains when they can't go. */
class Departures(
    private val scope: SessionScope,
    private val destination: Destination,
    private val place: String,
) {
    private val leaving = HashSet<Player>()

    /** Starts moving [player], unless they're already on their way. */
    fun depart(player: Player) {
        if (!leaving.add(player)) return
        player.closeInventory()
        player.sendActionBar(Component.text("Heading to $place...", NamedTextColor.GOLD))
        player.playSound(Sound.sound(SoundEvent.BLOCK_PORTAL_TRIGGER, Sound.Source.MASTER, 0.3f, 1.6f))
        scope.coroutines.launch {
            val result =
                try {
                    scope.move(player, destination).await()
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    logger.warn("Moving {} to {} failed", player.username, place, error)
                    null
                } finally {
                    leaving.remove(player)
                }
            if (player.isOnline) refusal(result)?.let { refuse(player, it) }
        }
    }

    private fun refusal(result: MoveResult?): String? =
        when (result) {
            MoveResult.ACCEPTED, MoveResult.OFFLINE -> null
            MoveResult.FULL -> "There's no room at $place right now. Try again in a moment."
            MoveResult.STALE -> "You're already on your way. Hold on!"
            MoveResult.UNKNOWN_DESTINATION -> "There's no way to $place in this release."
            null -> "Couldn't reach $place. Try again in a moment."
        }

    private fun refuse(
        player: Player,
        message: String,
    ) {
        player.sendMessage(Component.text(message, NamedTextColor.RED))
        player.playSound(Sound.sound(SoundEvent.ENTITY_VILLAGER_NO, Sound.Source.MASTER, 1f, 1f))
    }

    private companion object {
        val logger = LoggerFactory.getLogger(Departures::class.java)!!
    }
}
