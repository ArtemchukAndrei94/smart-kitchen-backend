package org.example.smartkitchen.web

import org.example.smartkitchen.dto.PurchaseRequest
import org.example.smartkitchen.dto.ShoppingListRequest
import org.example.smartkitchen.dto.ShoppingListResponse
import org.example.smartkitchen.model.Product
import org.example.smartkitchen.service.ProductService
import org.example.smartkitchen.service.RecipeService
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
