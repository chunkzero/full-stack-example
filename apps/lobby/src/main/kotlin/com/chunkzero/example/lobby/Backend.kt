package com.chunkzero.example.lobby

import com.chunkzero.chunk.backend.client.QueryResult
import com.chunkzero.chunk.backend.client.WatchState
import com.chunkzero.example.generated.BackendTypes.Shared.Players.ProfileResult
import com.chunkzero.example.generated.BackendTypes.Shared.Shop.CatalogResultItem
import com.chunkzero.example.generated.CoroutineBackendClient
import com.chunkzero.example.golf.ballMaterial
import com.chunkzero.example.ui.BallSkin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapNotNull

/** The course the clubhouse sends players to. */
const val OAKMERE = "oakmere"

/** A watch's results, wrapped because a query may return null. The backend client reconnects by itself meanwhile. */
fun <T> Flow<WatchState<T>>.values(): Flow<QueryResult.Value<T>> =
    mapNotNull { state -> state.snapshot().orElse(null)?.result() as? QueryResult.Value<T> }

/** The shop's ball catalog, fetched once per session. */
class Catalog(
    private val backend: CoroutineBackendClient,
) {
    var cached: List<CatalogResultItem> = emptyList()
        private set

    suspend fun items(): List<CatalogResultItem> =
        cached.ifEmpty {
            backend.shared.shop
                .catalog()
                .also { cached = it }
        }

    fun find(ball: String?): CatalogResultItem? = cached.firstOrNull { it.id() == ball }
}

/** The catalog as shop entries for a player; free balls and the equipped one always count as owned. */
fun ballSkins(
    catalog: List<CatalogResultItem>,
    profile: ProfileResult,
): List<BallSkin> =
    catalog.map {
        BallSkin(
            id = it.id(),
            name = it.name(),
            description = it.description(),
            price = it.price().toInt(),
            item = ballMaterial(it.item()),
            owned = it.price() == 0L || it.id() in profile.owned() || it.id() == profile.ball(),
            equipped = it.id() == profile.ball(),
        )
    }
