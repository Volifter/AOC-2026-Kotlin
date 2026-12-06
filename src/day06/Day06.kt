package day06

import Day
import utils.Coords2D
import utils.Field
import utils.asProgressing
import kotlin.math.sqrt

class Light(val id: Int) {
    val neighbors: MutableSet<Light> = mutableSetOf()

    fun connectWith(others: List<Light>) {
        others.forEach { other ->
            neighbors.add(other)
            other.neighbors.add(this)
        }
    }

    override fun toString(): String = "$id"
}

class Day06: Day<String>() {
    fun parseInput(input: List<String>): List<Light> = buildMap {
        input.forEach { line ->
            val (idPart, neighborsPart) = line.split("-")
            val id = idPart.toInt()
            val neighborIds = neighborsPart.split(",").map { it.toInt() }

            getOrPut(id) { Light(id) }.connectWith(
                neighborIds.map { id -> getOrPut(id) { Light(id) } }
            )
        }
    }.values.toList()

    fun positionLights(lights: List<Light>): Field<Light> = Field.fromMap(
        buildMap {
            val size = sqrt(lights.size * 1.0).toInt()

            assert(size * size == lights.size) { "input is not a square grid" }

            val origin = lights.find { it.neighbors.size == 2 }!!
            var diagonal = origin.neighbors.toList()
            val visited = (diagonal + origin).toMutableSet()
            val originCoords = (
                (2..<size).map { Coords2D(0, it) }
                + (1..<size).map { Coords2D(it, size - 1) }
            ).asSequence().asProgressing()

            set(Coords2D(0, 0), origin)
            set(Coords2D(0, 1), diagonal[0])
            set(Coords2D(1, 0), diagonal[1])

            (2..size * 2 - 2).forEach { i ->
                val lowerBound = diagonal.first().neighbors.single {
                    it.neighbors.size < 4
                    && it !in visited
                }
                val upperBound = diagonal.last().neighbors.single {
                    it.neighbors.size < 4
                    && it !in visited
                }
                val newDiagonal = diagonal.zipWithNext { a, b ->
                    a.neighbors.single { other ->
                        other !in visited && b in other.neighbors
                    }
                }

                diagonal = buildList {
                    if (i < size)
                        add(lowerBound)

                    addAll(newDiagonal)

                    if (i < size)
                        add(upperBound)
                }

                visited.addAll(diagonal)

                val coordsSequence = generateSequence(originCoords.first()) {
                    it + Coords2D(1, -1)
                }

                diagonal
                    .asSequence()
                    .zip(coordsSequence)
                    .forEach { (light, coords) -> set(coords, light) }
            }
        }
    )

    override fun solvePart1(input: List<String>): String {
        val lights = parseInput(input)
        val field = positionLights(lights)

        assert(field.size.x and 1 == 1) { "field is not of even size" }

        return "" + field[field.size / 2].id
    }

    fun findCoordinates(
        field: Field<Light>,
        anchors: Map<Int, Coords2D>,
        targetId: Int
    ): Coords2D {
        val anchorOrigin = anchors.values.first()
        val fieldAnchors = anchors.keys.associateWith { id ->
            field.find { coords -> field[coords].id == id }
                ?: throw RuntimeException("anchor light $id is not in field")
        }
        val fieldOrigin = fieldAnchors.values.first()
        val targetCoords = field.find { field[it].id == targetId }
            ?: throw RuntimeException("target light $targetId is not in field")
        val deltas = anchors.entries.drop(1).associate {
            (id, coords) -> id to anchorOrigin - coords
        }
        val fieldDeltas = fieldAnchors.entries.drop(1).associate {
            (id, coords) -> id to fieldOrigin - coords
        }
        val symmetryIndex = Coords2D(0, 0).octantSymmetries.indices.find { i ->
            fieldDeltas.all { (id, coords) ->
                deltas[id] == coords.octantSymmetries[i]
            }
        } ?: throw RuntimeException("anchor coordinates do not map to field")
        val fieldDelta = targetCoords - fieldOrigin

        return anchorOrigin + fieldDelta.octantSymmetries[symmetryIndex]
    }

    override fun solvePart2(input: List<String>): String {
        val lights = parseInput(input)
        val field = positionLights(lights)

        return when (field.size.x) {
            3 -> findCoordinates(
                field,
                mapOf(
                    1 to Coords2D(11, 20),
                    2 to Coords2D(10, 22),
                    3 to Coords2D(12, 20)
                ),
                7
            )
            else -> findCoordinates(
                field,
                mapOf(
                    1 to Coords2D(47, 30),
                    2 to Coords2D(29, 59),
                    3 to Coords2D(56, 35)
                ),
                2026
            )
        }.run { "$x,$y" }
    }
}

fun main() = Day06().run {
    runPart(1, "6")
    runPart(2, "12,22")
}
