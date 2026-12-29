package org.example.fridge.model

import kotlin.math.ceil
import kotlin.math.round

enum class Dimension {
    COUNT, MASS, VOLUME
}

enum class Unit(val label: String, val dimension: Dimension, val factor: Double) {
    PIECE("шт", Dimension.COUNT, 1.0),
    GRAM("г", Dimension.MASS, 1.0),
    KILOGRAM("кг", Dimension.MASS, 1000.0),
    MILLILITER("мл", Dimension.VOLUME, 1.0),
    LITER("л", Dimension.VOLUME, 1000.0),
    TEASPOON("ч.л.", Dimension.VOLUME, 5.0),
    TABLESPOON("ст.л.", Dimension.VOLUME, 15.0),
}

data class Quantity(val value: Double, val unit: Unit)

fun round2(value: Double): Double = round(value * 100.0) / 100.0

/**
 * Округляет вверх до сотых: дефицит показывается так, чтобы купленного по списку
 * гарантированно хватило (после покупки не остаётся «хвоста» в 0,004 г).
 */
private fun roundUp2(value: Double): Double = ceil(value * 100.0 - 1e-9) / 100.0

/** Переводит количество из базовых единиц измерения в удобную для отображения единицу. */
fun canonicalQuantity(baseValue: Double, dimension: Dimension): Quantity = when (dimension) {
    Dimension.COUNT -> Quantity(roundUp2(baseValue), Unit.PIECE)
    Dimension.MASS ->
        if (baseValue >= 1000.0) Quantity(roundUp2(baseValue / 1000.0), Unit.KILOGRAM)
        else Quantity(roundUp2(baseValue), Unit.GRAM)
    Dimension.VOLUME ->
        if (baseValue >= 1000.0) Quantity(roundUp2(baseValue / 1000.0), Unit.LITER)
        else Quantity(roundUp2(baseValue), Unit.MILLILITER)
}
