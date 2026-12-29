package org.example.smartkitchen.model

import java.util.Locale

private val WHITESPACE = Regex("\\s+")

/** Приводит название продукта к виду для сравнения: «  Свёкла » и «свекла» — это один продукт. */
fun normalizeName(name: String): String =
    name.trim().lowercase(Locale.ROOT).replace('ё', 'е').replace(WHITESPACE, " ")
