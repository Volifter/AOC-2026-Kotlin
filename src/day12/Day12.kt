package day12

import Day
import utils.Coords2D
import utils.Field
import utils.groupLines
import java.util.PriorityQueue
import kotlin.collections.contains
import kotlin.collections.set

data class Room(
    val recursiveField: Field<Char>,
    val mundaneField: Field<Char>
) {
    init {
        assert(recursiveField.size == mundaneField.size)
            { "fields are of different sizes" }
    }

    val size get() = recursiveField.size

    val doors = mapOf(
        Coords2D(0, -1) to Coords2D(size.x / 2, 0),
        Coords2D(1, 0) to Coords2D(size.x - 1, size.y / 2),
        Coords2D(0, 1) to Coords2D(size.x / 2, size.y - 1),
        Coords2D(-1, 0) to Coords2D(0, size.y / 2)
    )

    fun solve(
        costs: Map<Pair<Char, Set<Coords2D>>, Long>,
        startDir: Coords2D,
        field: Field<Char>
    ): Map<Set<Coords2D>, Long> {
        data class Path(
            val length: Long,
            val position: Coords2D,
            val originDir: Coords2D,
            val p: List<Pair<Char, Long>>
        )
        val startPos = doors[startDir]!!
        val stack = PriorityQueue<Path>(compareBy { -it.length })
        val firstPath = Path(0L, startPos, startDir, listOf())
        val visited = mutableMapOf(startPos to firstPath)

        stack.add(firstPath)

        while (stack.isNotEmpty()) {
            val path = stack.remove()
            val roomName = field[path.position]

            Coords2D.directionsStraight
                .asSequence()
                .filter {
                    it != path.originDir
                    && path.position + it in field.size
                    && path.position + it !in visited
                }
                .forEach { newDir ->
                    val cost = costs[roomName to setOf(path.originDir, newDir)]
                        ?: return@forEach

                    val newPosition = path.position + newDir
                    val newCost = path.length + cost
                    val newPath = Path(
                        newCost,
                        newPosition,
                        -newDir,
                        path.p + (roomName to cost)
                    )

                    visited[newPath.position] = newPath
                    stack.add(newPath)
                }
        }

        return Coords2D.directionsStraight
            .filter { it != startDir }
            .mapNotNull { dir ->
                val position = doors[dir]!!
                val path = visited[position]
                    ?: return@mapNotNull null
                val roomName = field[position]
                val cost = costs[roomName to setOf(path.originDir, dir)]
                    ?: return@mapNotNull null

                setOf(startDir, dir) to path.length + cost
            }
            .toMap()
    }
}

class Day12: Day<Long>() {
    fun parseInput(input: List<String>): Map<Char, Room> =
        groupLines(input).chunked(4).associate { (name, recursive, mundane) ->
            name.single()[6] to Room(
                Field.fromLines(recursive) { it },
                Field.fromLines(mundane) { it }
            )
        }

    override fun solvePart1(input: List<String>): Long {
        val rooms = parseInput(input)

        require(rooms.values.map { it.size }.toSet().size == 1) {
            "all rooms must have equal sizes"
        }

        val mundaneCosts = buildMap {
            Coords2D.directionsStraight.forEachIndexed { i, dirA ->
                Coords2D.directionsStraight.drop(i + 1).forEach { dirB ->
                    set('.' to setOf(dirA, dirB), 1L)
                }
            }
        }
        val costs = generateSequence(0 to mundaneCosts) { (i, costs) ->
            i + 1 to buildMap {
                rooms.entries.forEach { (roomName, room) ->
                    Coords2D.directionsStraight.forEach { originDir ->
                        room.solve(
                            costs,
                            originDir,
                            if (i == 0)
                                room.mundaneField
                            else
                                room.recursiveField
                        ).forEach { (key, length) ->
                            set(roomName to key, length)
                        }
                    }
                }
            }
        }.take(11).last().second

        return costs['T' to setOf(Coords2D(-1, 0), Coords2D(1, 0))]!! - 1
    }
}

fun main() = Day12().run {
    runPart(1, 19472200)
}
