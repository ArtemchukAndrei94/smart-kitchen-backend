package org.example.fridge.service

import org.example.fridge.dto.ProductRequest
import org.example.fridge.model.Product
import org.example.fridge.model.Unit
import org.example.fridge.repository.ProductRepository
import org.springframework.stereotype.Service

@Service
class ProductService(private val repository: ProductRepository) {

    fun findAll(): List<Product> = repository.findAll()

    fun create(request: ProductRequest): Product {
        val name = validateName(request.name)
        val quantity = validateQuantity(request.quantity)
        val unit = validateUnit(request.unit)
        return repository.create(name, quantity, unit)
    }

    fun update(id: Long, request: ProductRequest): Product {
        val name = validateName(request.name)
        val quantity = validateQuantity(request.quantity)
        val unit = validateUnit(request.unit)
        return repository.update(id, name, quantity, unit)
            ?: throw NotFoundException("Продукт с id=$id не найден")
    }

    fun delete(id: Long) {
        if (!repository.delete(id)) {
            throw NotFoundException("Продукт с id=$id не найден")
        }
    }

    private fun validateName(raw: String): String {
        val name = raw.trim()
        if (name.isEmpty()) throw ValidationException("Название продукта не должно быть пустым")
        return name
    }

    private fun validateQuantity(quantity: Double): Double {
        if (quantity.isNaN() || quantity.isInfinite() || quantity <= 0.0) {
            throw ValidationException("Количество должно быть положительным числом")
        }
        return quantity
    }

    private fun validateUnit(unit: Unit?): Unit =
        unit ?: throw ValidationException("Укажите единицу измерения")
}
