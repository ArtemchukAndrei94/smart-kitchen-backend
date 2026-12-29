package org.example.smartkitchen.repository

import org.example.smartkitchen.model.Product
import org.example.smartkitchen.model.Unit
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.RowMapper
import org.springframework.stereotype.Repository

@Repository
class ProductRepository(private val jdbcTemplate: JdbcTemplate) {

    private val rowMapper = RowMapper { rs, _ ->
        Product(
            id = rs.getLong("id"),
            name = rs.getString("name"),
            quantity = rs.getDouble("quantity"),
            unit = Unit.valueOf(rs.getString("unit")),
        )
    }

    fun findAll(): List<Product> =
        jdbcTemplate.query("SELECT id, name, quantity, unit FROM products ORDER BY id", rowMapper)

    fun findById(id: Long): Product? =
        jdbcTemplate.query("SELECT id, name, quantity, unit FROM products WHERE id = ?", rowMapper, id)
            .firstOrNull()

    fun create(name: String, quantity: Double, unit: Unit): Product {
        val id = jdbcTemplate.insertReturningId(
            "INSERT INTO products (name, quantity, unit) VALUES (?, ?, ?)",
            name,
            quantity,
            unit.name,
        )
        return Product(id, name, quantity, unit)
    }

    fun update(id: Long, name: String, quantity: Double, unit: Unit): Product? {
        val rowsUpdated = jdbcTemplate.update(
            "UPDATE products SET name = ?, quantity = ?, unit = ? WHERE id = ?",
            name,
            quantity,
            unit.name,
            id,
        )
        return if (rowsUpdated > 0) Product(id, name, quantity, unit) else null
    }

    fun delete(id: Long): Boolean =
        jdbcTemplate.update("DELETE FROM products WHERE id = ?", id) > 0
}
