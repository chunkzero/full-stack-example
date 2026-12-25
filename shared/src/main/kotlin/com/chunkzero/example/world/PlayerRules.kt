package com.chunkzero.example.world

import com.chunkzero.chunk.multistom.SessionScope
import net.minestom.server.coordinate.Pos
import net.minestom.server.entity.Player
import net.minestom.server.event.inventory.InventoryPreClickEvent
import net.minestom.server.event.item.ItemDropEvent
import net.minestom.server.event.player.PlayerMoveEvent
import net.minestom.server.event.player.PlayerSwapItemEvent

/** Below this height a player has fallen off the world. */
private const val VOID_Y = 32.0

/** Puts players who fall off this session's world back at their [respawn] position. */
fun SessionScope.keepAboveVoid(respawn: (Player) -> Pos) {
    events.addListener(PlayerMoveEvent::class.java) { event ->
        if (event.newPosition.y() < VOID_Y) event.newPosition = respawn(event.player)
    }
}

/** Stops players dropping, moving or swapping the items this session gives them. */
fun SessionScope.lockInventories() {
    events
        .addListener(ItemDropEvent::class.java) { it.isCancelled = true }
        .addListener(PlayerSwapItemEvent::class.java) { it.isCancelled = true }
        .addListener(InventoryPreClickEvent::class.java) { it.isCancelled = true }
}
