package org.example.fridge.web

import org.example.fridge.dto.ShoppingListRequest
import org.example.fridge.dto.ShoppingListResponse
import org.example.fridge.service.RecipeService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/shopping-list")
class ShoppingListController(private val recipeService: RecipeService) {

    @PostMapping
    fun build(@RequestBody request: ShoppingListRequest): ShoppingListResponse =
        recipeService.getShoppingList(request.recipeIds)
}
