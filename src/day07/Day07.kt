package day07

import Day
import kotlin.math.abs

data class RowCoords(val x: Double, val y: Double) {
    operator fun plus(other: RowCoords): RowCoords =
        RowCoords(x + other.x, y + other.y)

    operator fun minus(other: RowCoords): RowCoords =
        RowCoords(x - other.x, y - other.y)

    operator fun times(ratio: Double): RowCoords =
        RowCoords(x * ratio, y * ratio)

    operator fun div(ratio: Double): RowCoords =
        RowCoords(x / ratio, y / ratio)

    override fun toString(): String = "${x.toLong()},${y.toLong()}"
}

data class Row(
    val coefficients: MutableMap<String, Double>,
    var rhs: RowCoords
) {
    operator fun divAssign(n: Double) {
        coefficients.forEach { (varName, value) ->
            coefficients[varName] = value / n
        }
        rhs /= n
    }
}

abstract class InstructionBuilder {
    abstract val regex: Regex

    fun match(line: String) = regex.matchEntire(line)?.let {
        buildRow(it.groupValues.drop(1))
    }

    abstract fun buildRow(values: List<String>): Row
}

object AbsoluteInstructionBuilder : InstructionBuilder() {
    override val regex = """^(\w+) is at (\+?-?\d+),(\+?-?\d+)$""".toRegex()

    override fun buildRow(values: List<String>): Row {
        val (name, x, y) = values

        return Row(
            mutableMapOf(name to 1.0),
            RowCoords(x.toDouble(), y.toDouble())
        )
    }
}

object OffsetInstructionBuilder : InstructionBuilder() {
    override val regex =
        """^(\w+) is (\+?-?\d+),(\+?-?\d+) from (\w+)$""".toRegex()

    override fun buildRow(values: List<String>): Row {
        val (name, x, y, otherName) = values

        return Row(
            mutableMapOf(name to 1.0, otherName to -1.0),
            RowCoords(x.toDouble(), y.toDouble())
        )
    }
}

object MiddleInstructionBuilder : InstructionBuilder() {
    override val regex = """^(\w+) is between (\w+) and (\w+)$""".toRegex()

    override fun buildRow(values: List<String>): Row {
        val (name, nameA, nameB) = values

        return Row(
            mutableMapOf(name to 2.0, nameA to -1.0, nameB to -1.0),
            RowCoords(0.0, 0.0)
        )
    }
}

val instructionBuilders = listOf(
    AbsoluteInstructionBuilder,
    OffsetInstructionBuilder,
    MiddleInstructionBuilder
)

class Day07: Day<String>() {
    fun parseInput(input: List<String>): List<Row> =
        input.map { line ->
            instructionBuilders.firstNotNullOfOrNull { builder ->
                builder.match(line)
            } ?: throw RuntimeException("invalid instruction: $line")
        }

    fun solve(rows: List<Row>, targetName: String): String {
        val varRows = buildMap {
            rows.forEach { row ->
                row.coefficients.keys.forEach { name ->
                    getOrPut(name) { mutableSetOf() }.add(row)
                }
            }
        }.toMutableMap()

        rows.forEach { row ->
            val pivotVar = row.coefficients.keys.minWith(compareBy(
                { varRows[it]!!.size },
                { -abs(row.coefficients[it]!!) }
            ))
            val pivotValue = row.coefficients[pivotVar]!!

            row /= pivotValue

            varRows[pivotVar]!!
                .asSequence()
                .filter { it != row && pivotVar in it.coefficients }
                .forEach { pivotRow ->
                    val pivotCoefficient = pivotRow.coefficients
                        .remove(pivotVar)!!

                    varRows[pivotVar]!!.remove(pivotRow)

                    pivotRow.rhs -= row.rhs * pivotCoefficient

                    (row.coefficients - pivotVar).forEach { (varName, value) ->
                        val coefficient = (
                            pivotRow.coefficients.getOrDefault(varName, 0.0)
                            - value * pivotCoefficient
                        )

                        if (coefficient == 0.0) {
                            pivotRow.coefficients.remove(varName)
                            varRows[varName]?.remove(pivotRow)
                        } else {
                            pivotRow.coefficients[varName] = coefficient
                            varRows
                                .getOrPut(varName) { mutableSetOf() }
                                .add(pivotRow)
                        }
                    }
                }
        }

        return "" + rows
            .first { it.coefficients == mapOf(targetName to 1.0) }
            .rhs
    }

    override fun solvePart1(input: List<String>): String =
        solve(parseInput(input), "SHOVEL")

    override fun solvePart2(input: List<String>): String =
        solve(parseInput(input), "X")
}

fun main() = Day07().run {
    runPart(1, "10185,13797")
    runPart(2, "0,0")
}
