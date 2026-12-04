package io.github.sillymarvellouschad.sketchbeasts.engine

/** A squishy object made of particles held together by springs. */
class SoftBody(
    val particles: List<Particle>,
    val springs: List<Spring>,
) {
    companion object {
        /**
         * A rectangle of [columns] × [rows] particles, filling the area from ([left], [top])
         * that is [width] wide and [height] tall.
         *
         * Neighbours are joined by springs along each row and column, and every square
         * also gets two diagonal springs. Without the diagonals the box could fold flat
         * like a cardboard box with its flaps open.
         */
        fun grid(
            left: Double,
            top: Double,
            width: Double,
            height: Double,
            columns: Int,
            rows: Int,
            stiffness: Double,
        ): SoftBody {
            require(columns >= 2 && rows >= 2) { "A grid needs at least 2 columns and 2 rows" }

            val particles =
                List(rows * columns) { index ->
                    val column = index % columns
                    val row = index / columns
                    Particle(
                        x = left + width * column / (columns - 1),
                        y = top + height * row / (rows - 1),
                    )
                }

            fun at(
                column: Int,
                row: Int,
            ) = particles[row * columns + column]

            val springs =
                buildList {
                    for (row in 0 until rows) {
                        for (column in 0 until columns) {
                            val hasRight = column + 1 < columns
                            val hasBelow = row + 1 < rows
                            if (hasRight) add(Spring.between(at(column, row), at(column + 1, row), stiffness))
                            if (hasBelow) add(Spring.between(at(column, row), at(column, row + 1), stiffness))
                            if (hasRight && hasBelow) {
                                add(Spring.between(at(column, row), at(column + 1, row + 1), stiffness))
                                add(Spring.between(at(column + 1, row), at(column, row + 1), stiffness))
                            }
                        }
                    }
                }
            return SoftBody(particles, springs)
        }
    }
}
