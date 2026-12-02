package day02

import Day

class Day02: Day<Int>() {
    val colors = "roygbv"
    var farthestOrder = colors[0] + colors.drop(1).reversed()

    fun solve(program: String): Int=
        program
            .map { colors.indexOf(it) }
            .zipWithNext { a, b -> if (a < b) b - a else colors.length + b - a }
            .sum()

    override fun solvePart1(input: List<String>): Int =
        solve(("r" + input.single()))

    override fun solvePart2(input: List<String>): Int =
        solve(
            ("r" + input.single())
                .toList()
                .sortedBy { farthestOrder.indexOf(it) }
                .joinToString("")
        )
}

fun main() = Day02().run {
    runPart(1, 16, 11, 30, 35, 16, 21, 37, 23)
    runPart(2, 25, 31, 31, 35, 32, 33, 55, 103)
}
