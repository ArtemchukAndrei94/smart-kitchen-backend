package org.example.smartkitchen.service

import org.example.smartkitchen.dto.ProductRequest
import org.example.smartkitchen.dto.PurchaseRequest
import org.example.smartkitchen.model.Unit
import org.example.smartkitchen.repository.ProductRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.core.io.ClassPathResource
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.datasource.DriverManagerDataSource
import org.springframework.jdbc.datasource.init.ScriptUtils
import java.util.UUID

class ProductServiceTest {

    private lateinit var service: ProductService

    @BeforeEach
    fun setUp() {
        // У каждого теста своя H2-база в памяти: она живёт только пока открыто соединение.
        val dataSource = DriverManagerDataSource(
            "jdbc:h2:mem:products-${UUID.randomUUID()};DB_CLOSE_DELAY=-1",
            "sa",
            "",
        )
        dataSource.connection.use { connection ->
            ScriptUtils.executeSqlScript(connection, ClassPathResource("schema.sql"))
        }
        service = ProductService(ProductRepository(JdbcTemplate(dataSource)))
    }

    private fun request(name: String, quantity: Double, unit: Unit?) = ProductRequest().apply {
        this.name = name
        this.quantity = quantity
        this.unit = unit
    }

    private fun purchaseRequest(name: String, quantity: Double, unit: Unit?) = PurchaseRequest().apply {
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

    @Test
    fun `purchase creates a new product when kitchen has none`() {
        val bought = service.purchase(purchaseRequest("  Мука ", 200.0, Unit.GRAM))

        assertEquals("Мука", bought.name)
        assertEquals(200.0, bought.quantity)
        assertEquals(Unit.GRAM, bought.unit)

        val products = service.findAll()
        assertEquals(1, products.size)
        assertEquals(bought.id, products[0].id)
    }

    @Test
    fun `purchase merges into existing product with unit conversion and normalized name`() {
        val milk = service.create(request("Молоко", 500.0, Unit.MILLILITER))
        val beet = service.create(request("Свёкла", 1.0, Unit.KILOGRAM))

        val boughtMilk = service.purchase(purchaseRequest("  молоко ", 1.0, Unit.LITER))
        val boughtBeet = service.purchase(purchaseRequest("свекла", 300.0, Unit.GRAM))

        assertEquals(milk.id, boughtMilk.id)
        assertEquals("Молоко", boughtMilk.name)
        assertEquals(Unit.MILLILITER, boughtMilk.unit)
        assertEquals(1500.0, boughtMilk.quantity)

        assertEquals(beet.id, boughtBeet.id)
        assertEquals("Свёкла", boughtBeet.name)
        assertEquals(Unit.KILOGRAM, boughtBeet.unit)
        assertEquals(1.3, boughtBeet.quantity)

        assertEquals(2, service.findAll().size)
    }

    @Test
    fun `purchase with incompatible unit creates a separate product`() {
        val pieces = service.create(request("Сыр", 2.0, Unit.PIECE))

        val bought = service.purchase(purchaseRequest("сыр", 150.0, Unit.GRAM))

        assertEquals("сыр", bought.name)
        assertEquals(150.0, bought.quantity)
        assertEquals(Unit.GRAM, bought.unit)

        val products = service.findAll()
        assertEquals(2, products.size)
        val unchanged = products.first { it.id == pieces.id }
        assertEquals(2.0, unchanged.quantity)
        assertEquals(Unit.PIECE, unchanged.unit)
    }

    @Test
    fun `purchase rejects bad input`() {
        assertThrows<ValidationException> { service.purchase(purchaseRequest("  ", 100.0, Unit.GRAM)) }
        assertThrows<ValidationException> { service.purchase(purchaseRequest("Мука", 0.0, Unit.GRAM)) }
        assertThrows<ValidationException> { service.purchase(purchaseRequest("Мука", -5.0, Unit.GRAM)) }
        assertThrows<ValidationException> { service.purchase(purchaseRequest("Мука", 100.0, null)) }
        assertTrue(service.findAll().isEmpty())
    }
}
