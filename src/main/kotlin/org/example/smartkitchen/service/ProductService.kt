package org.example.smartkitchen.service

import org.example.smartkitchen.dto.ProductRequest
import org.example.smartkitchen.dto.PurchaseRequest
import org.example.smartkitchen.model.Dimension
import org.example.smartkitchen.model.Product
import org.example.smartkitchen.model.Unit
import org.example.smartkitchen.model.normalizeName
import org.example.smartkitchen.model.round2
import org.example.smartkitchen.repository.ProductRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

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

    /**
     * Списывает с кухни [baseQuantity] базовых единиц (граммы / миллилитры / штуки) продукта [name]
     * размерности [dimension] — например, когда приготовили блюдо.
     * Продукт может лежать несколькими позициями (скажем, «Молоко» 1 л и «Молоко» 500 мл):
     * списываем по порядку, пока не хватит; опустевшие позиции удаляем.
     * Если запаса не хватает, бросает [ValidationException] — вызывающий код должен проверять это заранее.
     */
    @Transactional
    fun consume(name: String, baseQuantity: Double, dimension: Dimension) {
        val normalizedName = normalizeName(name)
        var remaining = baseQuantity
        val matching = repository.findAll().filter {
            normalizeName(it.name) == normalizedName && it.unit.dimension == dimension
        }

        for (product in matching) {
            if (remaining <= EPSILON) break
            val productBase = product.quantity * product.unit.factor
            val takenBase = minOf(productBase, remaining)
            remaining -= takenBase

            val leftQuantity = round2((productBase - takenBase) / product.unit.factor)
            if (leftQuantity <= 0.0) {
                repository.delete(product.id)
            } else {
                repository.update(product.id, product.name, leftQuantity, product.unit)
            }
        }

        if (remaining > EPSILON) {
            throw ValidationException("На кухне недостаточно продукта «$name»")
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

    companion object {
        private const val EPSILON = 1e-6
    }
}
