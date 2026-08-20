package com.junrain.stock.application.product

import com.junrain.stock.application.common.CursorPageResponse
import com.junrain.stock.application.product.query.ProductDetailResult
import com.junrain.stock.application.product.query.ProductPageQuery
import com.junrain.stock.application.product.query.ProductPageResult
import com.junrain.stock.domain.product.exception.ProductNotFoundException
import org.springframework.stereotype.Service

@Service
class ProductQueryService(
    private val productQueryRepository: ProductQueryRepository,
) {
    fun getProductDetail(productId: Long): ProductDetailResult =
        productQueryRepository.findById(productId) ?: throw ProductNotFoundException()

    /**
     * cursor 방식으로 구현 -> 쿠팡의 검색을 벤치마킹
     * - sort: 최신순[default], 높은 가격 순, 낮은 가격 순
     * - 이름 검색 가능 -> 전위 검색
     * - ownerId를 통한 조회
     */
    fun getProductPage(query: ProductPageQuery): CursorPageResponse<ProductPageResult> {
        val products =
            productQueryRepository.findProductPage(
                ownerId = query.ownerId,
                size = query.size,
                productName = query.productName,
                sortRequest = query.productSorter,
            )

        val hasNext = products.size > query.size
        val data = products.take(query.size)
        val nextCursor =
            data.lastOrNull()?.let { query.productSorter.getNextCursor(it) }.orEmpty()

        return CursorPageResponse(
            data = data,
            size = data.size,
            hasNext = hasNext,
            nextCursor = nextCursor,
        )
    }
}
