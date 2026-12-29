package org.example.smartkitchen.web

import org.example.smartkitchen.dto.UnitOption
import org.example.smartkitchen.model.Unit
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/units")
class UnitController {

    @GetMapping
    fun list(): List<UnitOption> =
        Unit.entries.map { UnitOption(code = it.name, label = it.label, dimension = it.dimension.name) }
}
