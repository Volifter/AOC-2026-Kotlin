package day08

import Day
import kotlin.math.sqrt

data class Password(val seed: String, val start: Long, val length: Long) {
    val value: String get() =
        (start..<start + length).joinToString("") { "" + this[it] }

    /*
    seedLength + step * (step - 1) / 2 = target
    seedLength + (step * step - step) / 2 = target
    step * step - step = 2 * (target - seedLength)
    step * step - step + 2 * (seedLength - target) = 0
    a = 1; b = -1, c = 2 * (seedLength - target)
    D = (-1) ** 2 - 4 * 1 * 2 * (seedLength - target)
    D = 1 + 8 * (target - seedLength)
    x = (1 +- sqrt(D)) / (2 * 1)
     */
    operator fun get(i: Long): Char {
        val d = 1 + 8 * (i - seed.length)
        val step = (1 + sqrt(d * 1.0).toLong()) / 2
        val stepLength = seed.length + step * (step + 1) / 2
        val offset = stepLength - 1 - i
        val reducedIndex = step - 1 + offset

        if (reducedIndex < seed.length)
            return seed[reducedIndex.toInt()]

        return this[reducedIndex]
    }
}

class Day08: Day<String>() {
    fun parseInput(input: List<String>): Password =
        input
            .associate { line ->
                line.split(":").let { (k, v) -> k.trim() to v.trim() }
            }.run {
                Password(
                    this["Seed"]!!,
                    this["Password start"]!!.toLong() - 1,
                    this["Password length"]!!.toLong()
                )
            }

    override fun solvePart1(input: List<String>): String =
        parseInput(input).value

    override fun solvePart2(input: List<String>): String =
        parseInput(input)
            .run {
                Password(seed, start + 100_000_000_000_000, length)
            }
            .value
}

fun main() = Day08().run {
    runPart(1, "dceacbed")
    runPart(2, "edebcaac")
}
