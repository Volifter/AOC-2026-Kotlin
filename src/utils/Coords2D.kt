package utils

import kotlin.math.absoluteValue
import kotlin.math.sqrt

data class Coords2D(var x: Int, var y: Int): Comparable<Coords2D> {
    val delta: Float get() = sqrt(1f * x * x + y * y)

    val manhattanDelta: Int get() = x.absoluteValue + y.absoluteValue

    val area: Long get() = 1L * x.absoluteValue * y.absoluteValue

    val neighbors get() =
        directions.asSequence().map { direction -> this + direction }

    val octantSymmetries get() = listOf(
        Coords2D(x, y),
        Coords2D(-x, y),
        Coords2D(x, -y),
        Coords2D(-x, -y),
        Coords2D(y, x),
        Coords2D(-y, x),
        Coords2D(y, -x),
        Coords2D(-y, -x)
    )

    fun wrapIn(size: Coords2D): Coords2D =
        Coords2D(
            Math.floorMod(x, size.x),
            Math.floorMod(y, size.y)
        )

    fun coerceIn(range: IntRange): Coords2D =
        Coords2D(x.coerceIn(range), y.coerceIn(range))

    fun iterate(): Sequence<Coords2D> =
        (0..<y).asSequence().flatMap { otherY ->
            (0..<x).asSequence().map { otherX ->
                Coords2D(otherX, otherY)
            }
        }

    operator fun contains(other: Coords2D): Boolean =
        other.x in 0..<x && other.y in 0..<y

    operator fun plus(other: Coords2D): Coords2D =
        Coords2D(x + other.x, y + other.y)

    operator fun minus(other: Coords2D): Coords2D =
        Coords2D(x - other.x, y - other.y)

    operator fun unaryMinus(): Coords2D = this * -1

    operator fun times(ratio: Int): Coords2D =
        Coords2D(x * ratio, y * ratio)

    operator fun div(ratio: Int): Coords2D =
        Coords2D(x / ratio, y / ratio)

    companion object {
        val directions = listOf(
            Coords2D(0, 1),
            Coords2D(-1, 1),
            Coords2D(-1, 0),
            Coords2D(-1, -1),
            Coords2D(0, -1),
            Coords2D(1, -1),
            Coords2D(1, 0),
            Coords2D(1, 1)
        )

        val directionsStraight = directions
            .filter { (x, y) -> x == 0 || y == 0 }

        val directionsDiagonal = directions
            .filter { (x, y) -> x != 0 && y != 0 }

        fun getLowerBound(coords: Iterable<Coords2D>): Coords2D =
            coords.reduce { (ax, ay), (bx, by) ->
                Coords2D(minOf(ax, bx), minOf(ay, by))
            }

        fun getUpperBound(coords: Iterable<Coords2D>): Coords2D =
            coords.reduce { (ax, ay), (bx, by) ->
                Coords2D(maxOf(ax, bx), maxOf(ay, by))
            }
    }

    override fun compareTo(other: Coords2D): Int =
        (y - other.y).takeIf { it != 0 } ?: (x - other.x)

    operator fun get(i: Int) = when (i) {
        0 -> x
        1 -> y
        else -> throw Error("invalid axis index")
    }
}
