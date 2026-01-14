package junrain.order.command.infrastructure.http

import junrain.contract.dto.ApiResponse
import junrain.common.contract.vo.Money
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.service.annotation.GetExchange
import org.springframework.web.service.annotation.PostExchange

interface ProductApiClient {
    @PostExchange("/api/v1/products/reserve")
    fun reserveProducts(@RequestBody request: ProductReserveRequest): ApiResponse<List<ProductReserveResponse>>

    @PostExchange("/api/v1/products/deduct")
    fun deductStocks(@RequestBody request: ProductDeductRequest): ApiResponse<List<ProductDeductResponse>>

    @GetExchange("/api/v1/products/stock/availability")
    fun hasEnoughStock(
        @RequestParam("productId") productId: Long,
        @RequestParam("requiredQuantity") requiredQuantity: Long
    ): ApiResponse<ProductStockAvailabilityResponse>
}

data class ProductReserveRequest(
    val products: List<ProductReserveItem>
) {
    data class ProductReserveItem(
        val productId: Long,
        val quantity: Long
    )
}

data class ProductReserveResponse(
    val productId: Long,
    val sellerId: Long,
    val reservedQuantity: Long,
    val price: Money
)

data class ProductDeductRequest(
    val products: List<ProductDeductItem>
) {
    data class ProductDeductItem(
        val productId: Long,
        val quantity: Long
    )
}

data class ProductDeductResponse(
    val productId: Long
)

data class ProductStockAvailabilityResponse(
    val hasEnoughStock: Boolean
)
