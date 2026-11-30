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

/*
 * Makes a sequence progressing, i.e. forces its iterator to advance after each
 * read
 */
fun <T> Sequence<T>.asProgressing(): Sequence<T> =
    iterator().let { Sequence { it } }

/*
 * Returns a new list without the element at the given index
 */
fun <T> List<T>.withoutIndex(index: Int): List<T> =
    filterIndexed { i, _ -> i != index }

/*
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
