package io.github.sillymarvellouschad.sketchbeasts.race

enum class ObstacleKind { Log, Rock, Wall, Puddle }

data class Obstacle(
    val kind: ObstacleKind,
    val x: Double,
    val width: Double,
    val height: Double,
)

enum class Prop { Tree, Pine, Cactus, Grass, Flower, Cloud, Snowflake, Sun, Flag }

data class Scenery(
    val prop: Prop,
    val x: Double,
)
