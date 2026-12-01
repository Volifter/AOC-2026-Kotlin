package day01

import Day
import utils.prod

class Day01: Day<Long>() {
    fun getIdsByFrequencies(input: List<String>): List<Int> {
        val frequencies = buildMap {
            input
                .asSequence()
                .map { it.toInt() }
                .forEach { id -> set(id, getOrDefault(id, 0) + 1) }
        }

        return frequencies.entries
            .sortedBy { -it.value }
            .map { it.key }
    }

    override fun solvePart1(input: List<String>): Long =
        getIdsByFrequencies(input).take(3).prod()

    override fun solvePart2(input: List<String>): Long =
        getIdsByFrequencies(input).takeLast(3).prod()
}

fun main() = Day01().run {
    runPart(1, 186276)
    runPart(2, 193050)
}
