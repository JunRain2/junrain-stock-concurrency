package api.product

data class DeductStocksRequest(
    val products: List<ProductDeductItem>
) {
    data class ProductDeductItem(
        val productId: Long,
        val quantity: Long
    )
}
