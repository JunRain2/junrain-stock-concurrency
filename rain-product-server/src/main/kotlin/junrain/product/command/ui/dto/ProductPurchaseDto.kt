package junrain.product.command.ui.dto

import junrain.product.command.application.dto.ProductOrderDto
import junrain.product.command.application.dto.ProductPurchaseDto as AppProductPurchaseDto
import jakarta.validation.Valid
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotEmpty

class ProductPurchaseDto {
    class Request {
        data class BulkPurchase(
            @field:NotEmpty(message = "구매할 상품 목록은 비어있을 수 없습니다.")
            @field:Valid
            val items: List<PurchaseItem>
        ) {
            data class PurchaseItem(
                @field:Min(1, message = "상품 ID는 1 이상이어야 합니다.")
                val productId: Long,

                @field:Min(1, message = "구매 수량은 1개 이상이어야 합니다.")
                val quantity: Long
            )
        }
    }

    class Response {
        data class BulkPurchase(
            val purchasedProducts: List<PurchasedProduct>,
            val totalCount: Int
        ) {
            data class PurchasedProduct(
                val productId: Long,
                val sellerId: Long,
                val reservedQuantity: Long,
                val price: java.math.BigDecimal
            )

            companion object {
                fun from(results: List<ProductOrderDto.Result.ReserveProducts>): BulkPurchase {
                    return BulkPurchase(
                        purchasedProducts = results.map {
                            PurchasedProduct(
                                productId = it.productId,
                                sellerId = it.sellerId,
                                reservedQuantity = it.reservedQuantity,
                                price = it.price.amount
                            )
                        },
                        totalCount = results.size
                    )
                }

                fun fromDeduct(results: List<AppProductPurchaseDto.Result.Purchase>): BulkDeduct {
                    return BulkDeduct(
                        deductedProducts = results.map { BulkDeduct.DeductedProduct(it.productId) },
                        totalCount = results.size
                    )
                }
            }
        }

        data class BulkDeduct(
            val deductedProducts: List<DeductedProduct>,
            val totalCount: Int
        ) {
            data class DeductedProduct(
                val productId: Long
            )
        }
    }
}
