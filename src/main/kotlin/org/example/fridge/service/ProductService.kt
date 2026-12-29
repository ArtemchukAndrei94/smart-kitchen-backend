package org.example.fridge.service

import org.example.fridge.dto.ProductRequest
import org.example.fridge.dto.PurchaseRequest
import org.example.fridge.model.Product
import org.example.fridge.model.Unit
import org.example.fridge.model.normalizeName
import org.example.fridge.model.round2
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

    /**
     * Добавляет купленный продукт на кухню.
     * Если уже есть продукт с тем же названием (без учёта регистра и «ё/е») и той же размерностью
     * (штуки / масса / объём), количество прибавляется к нему с переводом единиц.
     * Иначе создаётся новый продукт.
     */
    fun purchase(request: PurchaseRequest): Product {
        val name = validateName(request.name)
        val quantity = validateQuantity(request.quantity)
        val unit = validateUnit(request.unit)

        val normalizedName = normalizeName(name)
        val existing = repository.findAll().firstOrNull {
            normalizeName(it.name) == normalizedName && it.unit.dimension == unit.dimension
        }

        if (existing == null) {
            return repository.create(name, round2(quantity), unit)
        }

        val addedInExistingUnit = quantity * unit.factor / existing.unit.factor
        val updatedQuantity = round2(existing.quantity + addedInExistingUnit)
        return repository.update(existing.id, existing.name, updatedQuantity, existing.unit)
            ?: throw NotFoundException("Продукт с id=${existing.id} не найден")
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
