package com.chunkzero.example.lobby

import com.chunkzero.chunk.multistom.SessionScope
import com.chunkzero.example.world.BlockRegion
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import net.minestom.server.coordinate.Point
import net.minestom.server.coordinate.Pos
import net.minestom.server.entity.Entity
import net.minestom.server.entity.EntityType
import net.minestom.server.entity.Player
import net.minestom.server.entity.metadata.display.AbstractDisplayMeta
import net.minestom.server.entity.metadata.display.TextDisplayMeta
import net.minestom.server.instance.Instance

/** Whether a player standing at [position] has their feet or head inside the region. */
fun BlockRegion.containsPlayer(position: Point) = contains(position) || contains(position.add(0.0, 1.0, 0.0))

/** Calls [onEnter] once each time a player is found inside one of the [regions] after being outside, with a label above each. */
class Portal(
    scope: SessionScope,
    instance: Instance,
    private val regions: List<BlockRegion>,
    private val onEnter: (Player) -> Unit,
) {
    private val members = HashSet<Player>()

    init {
        regions.forEach { label(scope, instance, it) }
    }

    /** Reconciles membership with where [players] actually are, so teleports count like walking. */
    fun update(players: Collection<Player>) {
        members.retainAll(players.toSet())
        for (player in players) {
            val inside = regions.any { it.containsPlayer(player.position) }
            if (!inside) {
                members.remove(player)
            } else if (members.add(player)) {
                onEnter(player)
            }
        }
    }

    private fun label(
        scope: SessionScope,
        instance: Instance,
        region: BlockRegion,
    ) {
        val label = Entity(scope.process, EntityType.TEXT_DISPLAY)
        label.setNoGravity(true)
        label.editEntityMeta(TextDisplayMeta::class.java) {
            it.billboardRenderConstraints = AbstractDisplayMeta.BillboardConstraints.CENTER
            it.text =
                Component
                    .text()
                    .append(Component.text("Oakmere Links", NamedTextColor.GOLD, TextDecoration.BOLD))
                    .appendNewline()
                    .append(Component.text("Walk through to tee off", NamedTextColor.GRAY))
                    .build()
        }
        val top =
            Pos(
                (region.min.x + region.max.x + 1) / 2.0,
                region.max.y + 1.3,
                (region.min.z + region.max.z + 1) / 2.0,
            )
        label.setInstance(instance, top)
    }
}
