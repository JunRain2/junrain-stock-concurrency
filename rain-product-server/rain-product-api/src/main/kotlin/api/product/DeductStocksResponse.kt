package api.product

data class DeductStocksResponse(
    val products: List<DeductedProduct>
) {
    data class DeductedProduct(
        val productId: Long
    )
}
