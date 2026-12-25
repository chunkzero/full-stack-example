package com.chunkzero.example.golf

import com.chunkzero.example.world.BlockMark
import com.chunkzero.example.world.BlockPos
import com.chunkzero.example.world.BlockRegion
import com.chunkzero.example.world.Marks
import com.chunkzero.example.world.PointMark
import com.chunkzero.example.world.RegionMark
import net.minestom.server.coordinate.Pos

/** One hole: the ball starts at [tee] and drops into the air block at [cup]; leaving [region] is out of bounds. */
data class Hole(
    val number: Int,
    val name: String,
    val par: Int,
    val tee: Pos,
    val cup: BlockPos,
    val region: BlockRegion,
)

data class Leaderboard(
    val position: Pos,
    val board: String,
)

data class Npc(
    val position: Pos,
    val id: String,
)

/** The typed view of a world's marks: its [holes] sorted by number, where 0 is the lobby practice green. */
class Course(
    val holes: List<Hole>,
    val spawn: Pos,
    val portals: List<BlockRegion>,
    val leaderboards: List<Leaderboard>,
    val npcs: List<Npc>,
) {
    fun hole(number: Int): Hole = holes.first { it.number == number }

    /** Holes played in a round, i.e. all but the practice green. */
    val roundHoles: List<Hole> get() = holes.filter { it.number > 0 }

    companion object {
        fun from(marks: Marks): Course {
            val tees = marks.ofKind<PointMark>("tee").associateBy { it.int("hole") }
            val cups = marks.ofKind<BlockMark>("cup").associateBy { it.int("hole") }
            val holes =
                marks.ofKind<RegionMark>("hole").map {
                    val number = it.int("hole")
                    Hole(
                        number = number,
                        name = it.string("name"),
                        par = it.int("par"),
                        tee = requireNotNull(tees[number]) { "Hole $number has no tee" }.pos,
                        cup = requireNotNull(cups[number]) { "Hole $number has no cup" }.position,
                        region = it.region,
                    )
                }
            return Course(
                holes = holes.sortedBy { it.number },
                spawn = marks.ofKind<PointMark>("spawn").first().pos,
                portals = marks.ofKind<RegionMark>("portal").map { it.region },
                leaderboards = marks.ofKind<PointMark>("leaderboard").map { Leaderboard(it.pos, it.string("board")) },
                npcs = marks.ofKind<PointMark>("npc").map { Npc(it.pos, it.string("id")) },
            )
        }
    }
}
