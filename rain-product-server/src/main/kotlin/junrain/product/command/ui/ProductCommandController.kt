package junrain.product.command.ui

import junrain.contract.dto.ApiResponse
import jakarta.validation.Valid
import junrain.product.command.application.ProductOrderService
import junrain.product.command.application.ProductRegisterService
import junrain.product.command.application.ProductStockAvailabilityService
import org.springframework.web.bind.annotation.*
import junrain.product.command.application.dto.ProductOrderDto as AppProductOrderDto
import junrain.product.command.application.dto.ProductPurchaseDto as AppProductPurchaseDto
import junrain.product.command.application.dto.ProductRegisterDto as AppProductRegisterDto
import junrain.product.command.ui.dto.ProductPurchaseDto as UiProductPurchaseDto
import junrain.product.command.ui.dto.ProductRegisterDto as UiProductRegisterDto

@RestController
@RequestMapping("/api/v1/products")
class ProductCommandController(
    private val productRegisterService: ProductRegisterService,
    private val productOrderService: ProductOrderService,
    private val productStockAvailabilityService: ProductStockAvailabilityService,
) {
    @PostMapping("/bulk")
    fun registerProducts(
        @Valid @RequestBody request: UiProductRegisterDto.Request.BulkRegister,
        @RequestParam ownerId: Long
    ): ApiResponse<UiProductRegisterDto.Response.BulkRegister> {
        val command = AppProductRegisterDto.Command.BulkRegister(
            ownerId = ownerId,
            products = request.products.map {
                AppProductRegisterDto.Command.BulkRegister.RegisterProduct(
                    name = it.name,
                    price = it.price,
                    stock = it.stock,
                    code = it.code
                )
            }
        )
        val result = productRegisterService.registerProducts(command)
        val response = UiProductRegisterDto.Response.BulkRegister.from(result)

        return ApiResponse.ok(response)
    }

    @PostMapping("/reserve")
    fun reserveProducts(
        @Valid @RequestBody request: UiProductPurchaseDto.Request.BulkPurchase
    ): ApiResponse<UiProductPurchaseDto.Response.BulkPurchase> {
        val commands = request.items.map {
            AppProductOrderDto.Command.ReserveProducts(
                productId = it.productId,
                quantity = it.quantity
            )
        }
        val results = productOrderService.reserveProducts(commands)
        val response = UiProductPurchaseDto.Response.BulkPurchase.from(results)

        return ApiResponse.ok(response)
    }

    @PostMapping("/deduct")
    fun deductStocks(
        @Valid @RequestBody request: UiProductPurchaseDto.Request.BulkPurchase
    ): ApiResponse<UiProductPurchaseDto.Response.BulkPurchase> {
        val commands = request.items.map {
            AppProductPurchaseDto.Command.Purchase(
                productId = it.productId,
                quantity = it.quantity
            )
        }
        val results = productOrderService.deductStocks(commands)
        val response = UiProductPurchaseDto.Response.BulkPurchase(
            purchasedProducts = results.map {
                UiProductPurchaseDto.Response.BulkPurchase.PurchasedProduct(
                    it.productId
                )
            },
            totalCount = results.size
        )

        return ApiResponse.ok(response)
    }

    @GetMapping("/stock/availability")
    fun hasEnoughStock(
        @RequestParam("productId") productId: Long,
        @RequestParam("requiredQuantity") requiredQuantity: Long
    ): ApiResponse<Boolean> {
        val hasEnoughStock =
            productStockAvailabilityService.hasEnoughStock(productId, requiredQuantity)

        return ApiResponse.ok(hasEnoughStock)
    }
}