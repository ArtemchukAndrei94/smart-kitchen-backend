package org.example.fridge.model

data class Product(
    val id: Long,
    val name: String,
    val quantity: Double,
    val unit: Unit,
)
