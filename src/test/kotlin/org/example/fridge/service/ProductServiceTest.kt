package org.example.fridge.service

import org.example.fridge.dto.ProductRequest
import org.example.fridge.model.Unit
import org.example.fridge.repository.ProductRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ProductServiceTest {

    private val repository = ProductRepository()
    private val service = ProductService(repository)

    private fun request(name: String, quantity: Double, unit: Unit?) = ProductRequest().apply {
        this.name = name
        this.quantity = quantity
        this.unit = unit
    }

    @Test
    fun `product can be created updated and deleted`() {
        val created = service.create(request("  Молоко ", 500.0, Unit.MILLILITER))
        assertEquals("Молоко", created.name)
        assertEquals(1, service.findAll().size)

        val updated = service.update(created.id, request("Молоко", 1.0, Unit.LITER))
        assertEquals(1.0, updated.quantity)
        assertEquals(Unit.LITER, updated.unit)

        service.delete(created.id)
        assertTrue(service.findAll().isEmpty())
    }

    @Test
    fun `blank name is rejected`() {
        assertThrows<ValidationException> { service.create(request("   ", 1.0, Unit.PIECE)) }
    }

    @Test
    fun `non positive quantity is rejected`() {
        assertThrows<ValidationException> { service.create(request("Яйца", 0.0, Unit.PIECE)) }
        assertThrows<ValidationException> { service.create(request("Яйца", -2.0, Unit.PIECE)) }
    }

    @Test
    fun `null unit is rejected`() {
        assertThrows<ValidationException> { service.create(request("Яйца", 2.0, null)) }
    }

    @Test
    fun `updating or deleting unknown product throws not found`() {
        assertThrows<NotFoundException> { service.update(999, request("Яйца", 2.0, Unit.PIECE)) }
        assertThrows<NotFoundException> { service.delete(999) }
    }
}
