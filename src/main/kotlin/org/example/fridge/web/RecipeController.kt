package org.example.fridge.web

import org.example.fridge.dto.RecipeView
import org.example.fridge.service.RecipeService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/recipes")
class RecipeController(private val recipeService: RecipeService) {

    @GetMapping
    fun list(): List<RecipeView> = recipeService.listRecipes()

    @GetMapping("/{id}")
    fun get(@PathVariable("id") id: Long): RecipeView = recipeService.getRecipe(id)
}
