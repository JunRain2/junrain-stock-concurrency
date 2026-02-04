package api.product

import java.math.BigDecimal

data class ReserveProductsResponse(
    val products: List<ReservedProduct>
) {
    data class ReservedProduct(
        val productId: Long,
        val sellerId: Long,
        val reservedQuantity: Long,
        val price: BigDecimal
    )
}
