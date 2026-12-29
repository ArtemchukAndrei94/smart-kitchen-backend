package org.example.fridge.web

import org.example.fridge.dto.PurchaseRequest
import org.example.fridge.dto.ShoppingListRequest
import org.example.fridge.dto.ShoppingListResponse
import org.example.fridge.model.Product
import org.example.fridge.service.ProductService
import org.example.fridge.service.RecipeService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/shopping-list")
class ShoppingListController(
    private val recipeService: RecipeService,
    private val productService: ProductService,
) {

    @PostMapping
    fun build(@RequestBody request: ShoppingListRequest): ShoppingListResponse =
        recipeService.getShoppingList(request.recipeIds)

    /** Отметить позицию купленной: добавить её на кухню (к существующему продукту или новым). */
    @PostMapping("/purchase")
    fun purchase(@RequestBody request: PurchaseRequest): Product =
        productService.purchase(request)
}
