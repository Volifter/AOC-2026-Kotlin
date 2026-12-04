package day04

import Day

class Day04: Day<Int>() {
    fun getShortestPrintingInstructions(barcode: String): String =
        (1..barcode.length).firstNotNullOf { length ->
            MutableList(length) { '?' }.apply {
                barcode.chunked(length).forEach { group ->
                    group.forEachIndexed { i, c ->
                        if (c != '?' && c != this[i]) {
                            if (this[i] == '?')
                                this[i] = c
                            else
                                return@firstNotNullOf null
                        }
                    }
                }
            }.joinToString("")
        }

    override fun solvePart1(input: List<String>): Int =
        input.sumOf { getShortestPrintingInstructions(it).length }

    override fun solvePart2(input: List<String>): Int =
        getShortestPrintingInstructions(input.joinToString("")).length
}

fun main() = Day04().run {
    runPart(1, 16, 31)
    runPart(2, 29, 16)
}
