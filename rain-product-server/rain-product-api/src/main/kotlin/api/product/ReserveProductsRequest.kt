package api.product

data class ReserveProductsRequest(
    val products: List<ProductReserveItem>
) {
    data class ProductReserveItem(
        val productId: Long,
        val quantity: Long
    )
}
