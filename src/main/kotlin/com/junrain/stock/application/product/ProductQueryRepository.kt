package com.junrain.stock.application.product

import com.junrain.stock.application.product.query.ProductDetailResult
import com.junrain.stock.application.product.query.ProductPageResult
import com.junrain.stock.application.product.query.ProductSorter

interface ProductQueryRepository {
    fun findById(productId: Long): ProductDetailResult?

    fun findProductPage(
        ownerId: Long?,
        size: Int,
        productName: String,
        sortRequest: ProductSorter,
    ): List<ProductPageResult>
}
