package org.example.fridge.web

import org.example.fridge.dto.RecipeRequest
import org.example.fridge.dto.RecipeView
import org.example.fridge.service.RecipeService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/recipes")
class RecipeController(private val recipeService: RecipeService) {

    @GetMapping
    fun list(): List<RecipeView> = recipeService.listRecipes()

    @GetMapping("/{id}")
    fun get(@PathVariable("id") id: Long): RecipeView = recipeService.getRecipe(id)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@RequestBody request: RecipeRequest): RecipeView =
        recipeService.createRecipe(request)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable("id") id: Long) {
        recipeService.deleteRecipe(id)
    }
}
