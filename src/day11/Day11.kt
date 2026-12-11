package day11

import Day

val lineRegex = """
    ^acc = (acc|-?\d+) ([+\-]) (acc|-?\d+)(?: if acc ([<>]) (-?\d+))?$
""".trimIndent().toRegex()

fun trimRange(
    range: LongRange,
    min: Long? = null,
    max: Long? = null
): LongRange? {
    var first = range.first
    var last = range.last

    min?.let { first = maxOf(first, it) }
    max?.let { last = minOf(last, it) }

    return (first..last).takeIf { !it.isEmpty() }
}

data class Condition(val gt: Long? = null, val lt: Long? = null) {
    fun apply(value: Long): Long? {
        if (gt?.let { value <= it } == true)
            return value

        if (lt?.let { value >= it } == true)
            return value

        return null
    }
}

abstract class Instruction(open val condition: Condition?) {
    abstract fun apply(value: Long): Long

    abstract fun invert(value: LongRange): LongRange

    fun run(value: Long): Long = condition?.apply(value) ?: apply(value)

    fun runReversed(range: LongRange) = sequence {
        val invertedRange = invert(range)

        condition?.lt?.let { limit ->
            trimRange(invertedRange, max=limit - 1)?.let { yield(it) }
            trimRange(range, min=limit)?.let { yield(it) }
            return@sequence
        }

        condition?.gt?.let { limit ->
            trimRange(range, max=limit)?.let { yield(it) }
            trimRange(invertedRange, min=limit + 1)?.let { yield(it) }
            return@sequence
        }

        yield(invertedRange)
    }
}

data class AddInstruction(
    val argument: Long,
    override val condition: Condition?
) : Instruction(condition) {
    override fun apply(value: Long): Long = value + argument

    override fun invert(value: LongRange): LongRange =
        value.first - argument..value.last - argument
}

data class SubInstruction(
    val argument: Long,
    override val condition: Condition?
) : Instruction(condition) {
    override fun apply(value: Long): Long = argument - value

    override fun invert(value: LongRange): LongRange =
        argument - value.last..argument - value.first
}

class Day11: Day<Long>() {
    fun parseInput(input: List<String>): List<Instruction> = input.map { line ->
        val groups = lineRegex.matchEntire(line)?.groupValues
            ?: throw RuntimeException("invalid line format: $line")
        val (valueA, operator, valueB, comparator, threshold) = groups.drop(1)
        val condition = when (comparator) {
            "<" -> Condition(lt=threshold.toLong())
            ">" -> Condition(gt=threshold.toLong())
            else -> null
        }

        when {
            valueB == "acc" && operator == "-" ->
                SubInstruction(valueA.toLong(), condition)
            valueA == "acc" && operator == "+" ->
                AddInstruction(valueB.toLong(), condition)
            else -> throw RuntimeException("invalid instruction: $line")
        }
    }

    override fun solvePart1(input: List<String>): Long =
        parseInput(input).fold(2026) { value, instruction ->
            instruction.run(value)
        }

    fun joinRanges(ranges: List<LongRange>): List<LongRange> = buildList {
        ranges.sortedBy { it.first }.forEach { range ->
            var range = range

            while (isNotEmpty() && last().last + 1 >= range.first) {
                val last = removeLast()

                range = (
                    minOf(last.first, range.first)
                    ..maxOf(last.last, range.last)
                )
            }

            add(range)
        }
    }

    override fun solvePart2(input: List<String>): Long {
        val instructions = parseInput(input)
        var ranges = listOf(2026L..2026L)

        instructions.reversed().forEach { instruction ->
            ranges = joinRanges(buildList {
                ranges.forEach { addAll(instruction.runReversed(it)) }
            })
        }

        return ranges.sumOf { it.last - it.first + 1 }
    }
}

fun main() = Day11().run {
    runPart(1, 3545)
    runPart(2, 40)
}
