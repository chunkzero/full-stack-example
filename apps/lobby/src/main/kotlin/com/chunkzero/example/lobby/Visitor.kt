package com.chunkzero.example.lobby

import com.chunkzero.example.generated.BackendTypes.Shared.Players.ProfileResult
import com.chunkzero.example.generated.CoroutineBackendClient
import com.chunkzero.window.WindowSession
import net.minestom.server.entity.Player

/** One player in the clubhouse: their own backend client, latest profile and open menu. */
class Visitor(
    val player: Player,
    val backend: CoroutineBackendClient,
) : AutoCloseable {
    var profile: ProfileResult? = null
    var window: WindowSession? = null

    /** Set while a menu is loading or a shop mutation is in flight, so repeated clicks are ignored. */
    var busy = false

    /** Shop clicks so far, which name their operations. */
    var clicks = 0

    override fun close() {
        window?.close()
        window = null
    }
}
