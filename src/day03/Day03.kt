package day03

import Day
import utils.Coords2D
import utils.Field

class Day03: Day<Int>() {
    fun parseCorners(input: List<String>): Set<Coords2D> {
        val field = Field.fromLines(input) { it == '#' }

        return field.size.iterate().filter { field[it] }.toSet()
    }

    override fun solvePart1(input: List<String>): Int {
        val corners = parseCorners(input)

        return corners.withIndex().sumOf { (i, cornerA) ->
            corners.drop(i + 1).count { cornerB ->
                val delta = cornerB - cornerA

                delta.y == 0
                && cornerA + Coords2D(0, delta.x) in corners
                && cornerA + Coords2D(delta.x, delta.x) in corners
            }
        }
    }

    override fun solvePart2(input: List<String>): Int {
        val corners = parseCorners(input)

        return corners.withIndex().sumOf { (i, cornerA) ->
            corners.drop(i + 1).count { cornerB ->
                val delta = cornerB - cornerA
                val rotatedDelta = Coords2D(delta.y, -delta.x)

                delta.x > 0
                && cornerA + rotatedDelta in corners
                && cornerB + rotatedDelta in corners
            }
        }
    }
}

fun main() = Day03().run {
    runPart(1, 1, 2, 5, 30, 0, 0, 1, 91)
    runPart(2, 5, 2, 6, 50, 1, 6, 5, 196)
}
