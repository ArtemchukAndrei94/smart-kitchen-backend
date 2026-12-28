package org.example.fridge.repository

import org.example.fridge.model.Product
import org.example.fridge.model.Unit
import org.springframework.stereotype.Repository
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

/** Пока хранилище в памяти: данные живут до перезапуска приложения. */
@Repository
class ProductRepository {

    private val sequence = AtomicLong(0)
    private val products = ConcurrentHashMap<Long, Product>()

    fun findAll(): List<Product> = products.values.sortedBy { it.id }

    fun findById(id: Long): Product? = products[id]

    fun create(name: String, quantity: Double, unit: Unit): Product {
        val product = Product(sequence.incrementAndGet(), name, quantity, unit)
        products[product.id] = product
        return product
    }

    fun update(id: Long, name: String, quantity: Double, unit: Unit): Product? {
        val updated = Product(id, name, quantity, unit)
        return if (products.replace(id, updated) != null) updated else null
    }

    fun delete(id: Long): Boolean = products.remove(id) != null
}
