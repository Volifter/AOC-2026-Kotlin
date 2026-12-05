package utils

fun Boolean.toInt() = if (this) 1 else 0

fun List<Int>.prod() = fold(1L) { acc, n -> acc * n }

/**
 * Computes the GCD of a list's elements
 */
fun List<Long>.gcd() = this.toSet().reduce { left, right ->
    var a = left
    var b = right

    while (a != b) {
        when {
            (a == 0L) -> return@reduce b
            (b == 0L) -> return@reduce a
            (a > b) -> a -= b * (a / b)
            else -> b -= a * (b / a)
        }
    }

    return@reduce a
}

/**
 * Computes the LCM of a list's elements
 */
fun List<Long>.lcm() = this.toSet().reduce { a, b ->
    maxOf(a, b) / listOf(a, b).gcd() * minOf(a, b)
}

/**
 * Makes a sequence progressing, i.e. forces its iterator to advance after each
 * read
 */
fun <T> Sequence<T>.asProgressing(): Sequence<T> =
    iterator().let { Sequence { it } }

/**
 * Returns a new list without the element at the given index
 */
fun <T> List<T>.withoutIndex(index: Int): List<T> =
    filterIndexed { i, _ -> i != index }

/**
 * Returns an intersection of two `IntRange`s
 */
fun IntRange.intersectWith(other: IntRange): IntRange {
    val (min, max) = listOf(this, other).sortedBy { it.first }

    return maxOf(min.first, max.first)..minOf(min.last, max.last)
}

/**
 * Groups lines separated by an empty line
 */
fun groupLines(lines: List<String>): List<List<String>> =
    lines.fold(listOf(listOf())) { acc, line ->
        if (line.isEmpty())
            acc + listOf(listOf())
        else
            acc.dropLast(1) + listOf(acc.last() + line)
    }

/**
 * Rotates lines clockwise.
 * Assumes all lines have equal length.
 */
fun rotateLinesCW(lines: List<String>): List<String> =
    lines.first().indices.map { j ->
        lines.indices.reversed().joinToString("") { i ->
            lines[i][j].toString()
        }
    }

/**
 * Rotates lines counterclockwise.
 * Assumes all lines have equal length.
 */
fun rotateLinesCCW(lines: List<String>): List<String> =
    lines.first().indices.reversed().map { j ->
        lines.indices.joinToString("") { i ->
            lines[i][j].toString()
        }
    }

/**
 * Generate an odometer: a sequence of lists of a given size where
 * each value starts at `0` and increments up to `maxValue`, right to left
 */
fun generateOdometer(size: Int, maxValue: Int): Sequence<List<Int>> {
    require(size >= 0) { "size cannot be negative" }
    require(maxValue >= 0) { "maxValue cannot be negative" }

    return sequence {
        val values = MutableList(size) { 0 }
        var i = 0

        while (i >= 0) {
            yield(values.toList())

            i = size - 1
            while (i >= 0 && values[i]++ == maxValue)
                values[i--] = 0
        }
    }
}

/**
 * Generate the Cartesian product of a given size from a list of options, i.e.
 * all possible lists of a given size where every option is used `0` to `size`
 * times
 */
fun <T> generateProduct(options: List<T>, size: Int): Sequence<List<T>> {
    require(size >= 0) { "size cannot be negative" }

    if (size == 0)
        return sequenceOf(listOf())

    if (options.isEmpty())
        return sequenceOf()

    return generateOdometer(size, options.size - 1).map { indices ->
        indices.map { options[it] }
    }
}
