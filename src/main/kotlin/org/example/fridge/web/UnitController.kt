package org.example.fridge.web

import org.example.fridge.dto.UnitOption
import org.example.fridge.model.Unit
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
