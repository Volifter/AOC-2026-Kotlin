package day09

import Day
import utils.Coords2D
import utils.Field

class Trace(
    val position: Coords2D,
    val connections: MutableSet<Trace> = mutableSetOf()
) {
    val isSolved get() = connections.size < 3

    val solvedConnections get() = connections.filter { it.isSolved }.toSet()

    val connectedDirections get() =
        connections.map { other -> other.position - position }.toSet()

    fun followSolved(other: Trace): Trace {
        if (!other.isSolved)
            return other

        val next = (other.connections - this).single()

        return other.followSolved(next)
    }

    fun connectTo(other: Trace): Boolean =
        (other !in connections).also {
            connections.add(other)
            other.connections.add(this)
        }

    fun connectTo(others: Iterable<Trace>): Int =
        others.count { connectTo(it) }

    fun disconnectFrom(other: Trace): Boolean =
        (other in connections).also {
            connections.remove(other)
            other.connections.remove(this)
        }

    fun disconnectFrom(others: Iterable<Trace>): Int =
        others.count { disconnectFrom(it) }
}

data class TraceConfig(
    val cell: Char,
    val neighborDirections: Set<Coords2D>,
    val printTime: Int
)

val traceConfigs = listOf(
    TraceConfig('#', setOf(), 0),
    TraceConfig('.', Coords2D.directionsStraight.toSet(), 0),
    TraceConfig('|', setOf(Coords2D(0, -1), Coords2D(0, 1)), 2),
    TraceConfig('-', setOf(Coords2D(-1, 0), Coords2D(1, 0)), 3),
    TraceConfig('F', setOf(Coords2D(0, 1), Coords2D(1, 0)), 5),
    TraceConfig('7', setOf(Coords2D(-1, 0), Coords2D(0, 1)), 7),
    TraceConfig('L', setOf(Coords2D(0, -1), Coords2D(1, 0)), 11),
    TraceConfig('J', setOf(Coords2D(-1, 0), Coords2D(0, -1)), 13),
)

val cellDirections = traceConfigs.associate { it.cell to it.neighborDirections }

val directionPrintTimes =
    traceConfigs.associate { it.neighborDirections to it.printTime }

class Day09: Day<Long>() {
    fun parseInput(input: List<String>): Field<Trace> {
        val size = Coords2D(input.first().length, input.size)
        val field = Field.fromLines(input) { _, position -> Trace(position) }

        field.size.iterate().forEach { position ->
            field[position].connectTo(
                Coords2D.directionsStraight
                    .map { position + it }
                    .filter { it in size }
                    .map { otherPosition -> field[otherPosition] }
            )
        }

        field.size.iterate().forEach { position ->
            val trace = field[position]
            val c = input[position.y][position.x]

            trace.disconnectFrom(
                (Coords2D.directionsStraight - cellDirections[c]!!)
                    .map { position + it }
                    .filter { it in size }
                    .map { otherPosition -> field[otherPosition] }
            )
        }

        return field
    }

    fun completeBoard(
        board: Field<Trace>,
        advanced: Boolean = false
    ): Field<Trace> {
        val unsolved = board.size.iterate()
            .map { board[it] }
            .filter { !it.isSolved }
            .toSet()

        generateSequence(unsolved) { unsolved ->
            unsolved
                .onEach { trace ->
                    (
                        !trace.isSolved
                        && trace.solvedConnections.size == 2
                        && trace.disconnectFrom(
                            trace.connections - trace.solvedConnections
                        ) > 0
                    ) || (
                        advanced
                        && !trace.isSolved
                        && trace.solvedConnections.any { other ->
                            trace.disconnectFrom(trace.followSolved(other))
                        }
                    )
                }
                .filter { !it.isSolved }
                .toSet()
        }.zipWithNext().takeWhile { (a, b) -> a.size != b.size }.count()

        return board
    }

    fun rateBoard(board: Field<Trace>): Long =
        board.size.iterate().sumOf { coords ->
            val trace = board[coords]

            1L * (
                directionPrintTimes.getOrDefault(trace.connectedDirections, 0)
                * (1 + coords.x * 1000 + coords.y)
            )
        }

    override fun solvePart1(input: List<String>): Long =
        rateBoard(completeBoard(parseInput(input)))

    override fun solvePart2(input: List<String>): Long =
        rateBoard(completeBoard(parseInput(input), true))
}

fun main() = Day09().run {
    runPart(1, 290521, 1853455)
    runPart(2, 662985, 2663193)
}
