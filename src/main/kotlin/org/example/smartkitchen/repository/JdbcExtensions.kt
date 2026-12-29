package org.example.smartkitchen.repository

import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.support.GeneratedKeyHolder
import java.sql.Statement

/** Выполняет INSERT и возвращает сгенерированный базой идентификатор. */
fun JdbcTemplate.insertReturningId(sql: String, vararg params: Any?): Long {
    val keyHolder = GeneratedKeyHolder()
    update({ connection ->
        val statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        params.forEachIndexed { index, value -> statement.setObject(index + 1, value) }
        statement
    }, keyHolder)
    return keyHolder.key?.toLong() ?: error("База данных не вернула сгенерированный ключ")
}
