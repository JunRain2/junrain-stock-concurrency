package api.product

import junrain.api.dto.ApiResponse
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.service.annotation.GetExchange
import org.springframework.web.service.annotation.PostExchange

/**
 * Product 서비스 API 계약
 *
 * 소유자: Product 도메인
 * 사용자: Order 서버
 */
interface ProductApiContract {
    @PostExchange("/api/v1/products/reserve")
    fun reserveProducts(@RequestBody request: ReserveProductsRequest): ApiResponse<ReserveProductsResponse>

    @PostExchange("/api/v1/products/deduct")
    fun deductStocks(@RequestBody request: DeductStocksRequest): ApiResponse<DeductStocksResponse>

    @GetExchange("/api/v1/products/stock/availability")
    fun checkStockAvailability(
        @RequestParam("productId") productId: Long,
        @RequestParam("requiredQuantity") requiredQuantity: Long
    ): ApiResponse<StockAvailabilityResponse>
}
