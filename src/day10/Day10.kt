package day10

import Day
import utils.Coords2D
import utils.Field
import utils.groupLines
import utils.prod
import java.util.PriorityQueue

class Maze(
    val field: Field<Boolean>,
    val startPositions: List<Coords2D>,
    val endPositions: List<Coords2D>
) {
    val distances = endPositions.associateWith { 0 }.toMutableMap()

    fun computeAllPaths() {
        endPositions.forEach { endPosition ->
            val stack = PriorityQueue<Pair<Int, Coords2D>>(
                compareBy { -it.first }
            )

            stack.add(0 to endPosition)

            while (stack.isNotEmpty()) {
                val (pathLength, position) = stack.remove()

                Coords2D.directionsStraight
                    .asSequence()
                    .map { position + it }
                    .filter {
                        it in field.size
                            && !field[it]
                            && it !in distances
                    }
                    .forEach {
                        distances[it] = pathLength + 1
                        stack.add(pathLength + 1 to it)
                    }
            }
        }
    }

    fun computeShortestCommonPath(): Int {
        val minLength = startPositions.maxOf { distances[it]!! }

        return generateSequence(minLength) { it + 1 }
            .first { computeShortestCommonPath(it) }
    }

    fun computeShortestCommonPath(maxLength: Int): Boolean {
        val queue = PriorityQueue<Pair<Int, List<Coords2D>>>(
            compareBy { -it.first }
        )
        val visited = mutableSetOf(startPositions)

        queue.add(maxLength to startPositions)

        while (queue.isNotEmpty()) {
            val (remainingLength, positions) = queue.remove()

            if (positions == endPositions)
                return true

            if (positions.any { distances[it]!! > remainingLength })
                continue

            Coords2D.directionsStraight.forEach { offset ->
                val newPositions = positions.map { position ->
                    val newPosition = position + offset

                    if (newPosition !in distances)
                        position
                    else
                        newPosition
                }

                if (visited.add(newPositions))
                    queue.add(remainingLength - 1 to newPositions)
            }
        }

        return false
    }
}

class Day10: Day<Long>() {
    fun parseInput(input: List<String>): List<Maze> =
        groupLines(input).map { lines ->
            val startPositions = mutableListOf<Coords2D>()
            val endPositions = mutableListOf<Coords2D>()
            val field = Field.fromLines(lines) { c, position ->
                when (c) {
                    '@' -> startPositions.add(position)
                    'S' -> endPositions.add(position)
                }

                c == '#'
            }

            Maze(field, startPositions, endPositions)
        }

    override fun solvePart1(input: List<String>): Long =
        parseInput(input).map { maze ->
            maze.computeAllPaths()
            maze.startPositions.sumOf { maze.distances[it]!! }
        }.prod()

    override fun solvePart2(input: List<String>): Long =
        parseInput(input).map { maze ->
            maze.computeAllPaths()
            maze.computeShortestCommonPath()
        }.prod()
}

fun main() = Day10().run {
    runPart(1, 48384)
    runPart(2, 11424)
}
