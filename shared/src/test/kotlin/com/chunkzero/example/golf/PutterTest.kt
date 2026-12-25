package com.chunkzero.example.golf

import net.minestom.server.coordinate.Pos
import net.minestom.server.coordinate.Vec
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class PutterTest {
    @Test
    fun `players stand on the ground behind the ball, facing the target`() {
        val ball = Vec(10.0, 65.15, 10.0)
        assertEquals(Pos(10.0, 65.0, 8.5, 0f, 30f), behindBall(ball, Vec(10.0, 60.0, 30.0)))
        assertEquals(Pos(8.5, 65.0, 10.0, -90f, 30f), behindBall(ball, Vec(30.0, 70.0, 10.0)))
    }
}
