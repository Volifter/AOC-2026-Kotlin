package day05

import Day
import utils.generateProduct

abstract class Instruction {
    abstract fun apply(n: Int): Int
}

class ConcatInstruction(val value: Int) : Instruction() {
    override fun apply(n: Int): Int = n * 10 + value
}

class MultiplyInstruction(val value: Int) : Instruction() {
    override fun apply(n: Int): Int = n * value
}

class DivideInstruction(val value: Int) : Instruction() {
    init {
        require(value != 0) { "value cannot be 0" }
    }

    override fun apply(n: Int): Int = n / value
}

class ReplaceInstruction(a: Int, b: Int) : Instruction() {
    val aChar = a.toString().single()
    val bChar = b.toString().single()

    override fun apply(n: Int): Int = n.toString().replace(aChar, bChar).toInt()
}

class OctalInstruction : Instruction() {
    override fun apply(n: Int): Int = n.toString(8).toInt()
}

class Day05: Day<Int>() {
    fun parseInput(input: List<String>): List<Instruction> =
        input.single().split(" ").map { button ->
            val value = button.drop(1).dropLast(1)

            return@map when {
                value.length == 1 -> ConcatInstruction(value.toInt())
                value.startsWith("*") ->
                    MultiplyInstruction(value.drop(1).single().digitToInt())
                value.startsWith("/") ->
                    DivideInstruction(value.drop(1).single().digitToInt())
                value.drop(1).dropLast(1) == "->" -> ReplaceInstruction(
                    value.first().digitToInt(),
                    value.last().digitToInt()
                )
                value == "oct" -> OctalInstruction()
                value == "bksp" -> DivideInstruction(10)
                else -> throw RuntimeException("Invalid instruction: $value")
            }
        }

    override fun solvePart1(input: List<String>): Int {
        val combinations = generateProduct(parseInput(input), 3).toList()

        return buildSet {
            combinations.forEach { instructions ->
                add(instructions.fold(0) { value, instruction ->
                    instruction.apply(value)
                })
            }
        }.sum()
    }

    override fun solvePart2(input: List<String>): Int {
        val maxOutput = 9999
        val instructions = parseInput(input)
        val visited = mutableSetOf(0)
        val stack = ArrayDeque<Int>()

        stack.add(0)

        while (stack.isNotEmpty()) {
            val n = stack.removeFirst()

            instructions.forEach { instruction ->
                val result = instruction.apply(n)

                if (result <= maxOutput && result !in visited) {
                    visited.add(result)
                    stack.add(result)
                }
            }
        }

        return visited.sum()
    }
}

fun main() = Day05().run {
    runPart(1, 4268)
    runPart(2, 35332647)
}
