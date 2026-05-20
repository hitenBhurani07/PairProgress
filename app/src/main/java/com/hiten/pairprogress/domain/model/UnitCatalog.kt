package com.hiten.pairprogress.domain.model

object UnitCatalog {
    fun unitsFor(type: UnitType): List<String> = when (type) {
        UnitType.TIME -> listOf("hr", "min")
        UnitType.DISTANCE -> listOf("km", "mi")
        UnitType.COUNT -> listOf("reps", "sets", "pages", "sessions", "words", "steps")
        UnitType.VOLUME -> listOf("glasses", "liters")
        UnitType.CALORIES -> listOf("kcal")
        UnitType.MONEY -> listOf("$", "₹")
        UnitType.CUSTOM -> emptyList()
    }
}
