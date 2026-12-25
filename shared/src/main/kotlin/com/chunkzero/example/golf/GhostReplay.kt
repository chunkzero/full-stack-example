package com.chunkzero.example.golf

import com.chunkzero.chunk.multistom.SessionScope
import com.chunkzero.example.golf.physics.BallEvent
import com.chunkzero.example.golf.physics.Shot
import com.chunkzero.example.golf.physics.Terrain
import net.minestom.server.entity.Player
import net.minestom.server.instance.Instance
import net.minestom.server.timer.Task
import net.minestom.server.timer.TaskSchedule

/**
 * Replays recorded [shots] for [hole] from its tee as a ghost ball only [viewer] sees, pausing between shots. The ghost
 * disappears after it sinks or runs out of shots.
 */
class GhostReplay(
    private val scope: SessionScope,
    instance: Instance,
    terrain: Terrain,
    hole: Hole,
    private val shots: List<Shot>,
    viewer: Player,
) : AutoCloseable {
    private val ball = GolfBall(scope, instance, terrain, hole, BallLook.GHOST, viewer, ::onEvent)
    private var next = 0
    private var pending: Task = later(::shootNext)

    private fun onEvent(event: BallEvent) {
        if (event is BallEvent.OutOfBounds) ball.place(event.resetPosition)
        pending = later(if (event is BallEvent.Sunk) ::close else ::shootNext)
    }

    private fun shootNext() {
        if (next < shots.size) ball.shoot(shots[next++]) else close()
    }

    private fun later(action: () -> Unit): Task =
        scope.scheduler
            .buildTask(action)
            .delay(TaskSchedule.tick(PAUSE_TICKS))
            .schedule()

    override fun close() {
        pending.cancel()
        ball.close()
    }

    private companion object {
        const val PAUSE_TICKS = 15
    }
}
