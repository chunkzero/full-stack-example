package com.chunkzero.example.golf

import com.chunkzero.chunk.multistom.SessionScope
import com.chunkzero.example.golf.physics.BallEvent
import com.chunkzero.example.golf.physics.BallPhysics
import com.chunkzero.example.golf.physics.BallSimulation
import com.chunkzero.example.golf.physics.Shot
import com.chunkzero.example.golf.physics.Terrain
import net.minestom.server.coordinate.Vec
import net.minestom.server.entity.Entity
import net.minestom.server.entity.EntityType
import net.minestom.server.entity.Player
import net.minestom.server.entity.metadata.display.AbstractDisplayMeta
import net.minestom.server.entity.metadata.display.ItemDisplayMeta
import net.minestom.server.instance.Instance
import net.minestom.server.item.ItemStack
import net.minestom.server.item.Material
import net.minestom.server.network.packet.server.play.ParticlePacket
import net.minestom.server.particle.Particle
import net.minestom.server.timer.TaskSchedule

/** How a ball looks: a vanilla [item] shown at [scale]. */
data class BallLook(
    val item: Material,
    val scale: Double = 0.6,
) {
    companion object {
        /** Stained glass renders translucent, which suits ghosts. */
        val GHOST = BallLook(Material.WHITE_STAINED_GLASS, 0.3)
    }
}

/** The item for a ball in the shop's catalog, or a snowball when it isn't known. */
fun ballMaterial(item: String?): Material = item?.let(Material::fromKey) ?: Material.SNOWBALL

/** Where a hole's ball starts: resting on the ground at the tee. */
val Hole.ballStart: Vec get() = tee.asVec().add(0.0, BallPhysics.RADIUS, 0.0)

/**
 * A simulated ball for one hole, drawn as an item display that follows the simulation every tick. A [viewer] makes it
 * a ghost: glowing and visible to that player only. [onEvent] receives each shot's outcome on the tick thread; the
 * caller decides what happens next, e.g. [place] it back at [BallEvent.OutOfBounds.resetPosition].
 */
class GolfBall(
    scope: SessionScope,
    instance: Instance,
    terrain: Terrain,
    hole: Hole,
    look: BallLook,
    private val viewer: Player? = null,
    private val onEvent: (BallEvent) -> Unit,
) : AutoCloseable {
    private val simulation = BallSimulation(terrain, hole.cup, hole.region, hole.ballStart)
    private val display = Entity(scope.process, EntityType.ITEM_DISPLAY)
    private val task =
        scope.scheduler
            .buildTask(::tick)
            .repeat(TaskSchedule.tick(1))
            .schedule()

    val position: Vec get() = simulation.position
    val moving: Boolean get() = simulation.moving

    /** Where the ball last lay still. */
    val restPosition: Vec get() = simulation.restPosition

    init {
        display.setNoGravity(true)
        display.editEntityMeta(ItemDisplayMeta::class.java) {
            it.itemStack = ItemStack.of(look.item)
            it.scale = Vec(look.scale)
            it.posRotInterpolationDuration = 1
            it.billboardRenderConstraints = AbstractDisplayMeta.BillboardConstraints.CENTER
        }
        if (viewer != null) {
            display.isAutoViewable = false
            display.isGlowing = true
        }
        display.setInstance(instance, position.asPos()).thenRun { viewer?.let(display::addViewer) }
    }

    fun shoot(shot: Shot) = simulation.shoot(shot)

    /** Puts the ball at rest at [center]; it becomes the reset position for out-of-bounds shots. */
    fun place(center: Vec) {
        simulation.place(center)
        display.teleport(center.asPos())
    }

    private fun tick() {
        if (!moving) return
        val event = simulation.tick()
        display.teleport(position.asPos())
        if (moving) display.sendPacketToViewers(ParticlePacket(Particle.WHITE_SMOKE, position, Vec.ZERO, 0f, 1))
        event?.let(onEvent)
    }

    override fun close() {
        task.cancel()
        display.remove()
    }
}
