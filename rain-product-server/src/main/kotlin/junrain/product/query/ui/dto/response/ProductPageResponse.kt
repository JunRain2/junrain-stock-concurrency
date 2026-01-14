package junrain.product.query.ui.dto.response

import junrain.product.query.application.dto.ProductPageResult
import java.math.BigDecimal
import java.time.LocalDateTime

data class ProductPageResponse(
    val productId: Long,
    val name: String,
    val price: BigDecimal,
    val createdAt: LocalDateTime,
) {

    companion object {
        fun from(result: ProductPageResult): ProductPageResponse {
            return ProductPageResponse(
                productId = result.productId,
                name = result.name,
                price = result.price.amount,
                createdAt = result.createdAt
            )
        }
    }
}
