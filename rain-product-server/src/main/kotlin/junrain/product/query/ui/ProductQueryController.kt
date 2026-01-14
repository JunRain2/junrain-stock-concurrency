package junrain.product.query.ui

import junrain.contract.dto.ApiResponse
import jakarta.validation.Valid
import junrain.contract.dto.CursorPageResponse
import junrain.product.query.application.ProductQueryService
import junrain.product.query.application.dto.ProductPageQuery
import junrain.product.query.ui.dto.request.ProductPageRequest
import junrain.product.query.ui.dto.response.ProductDetailResponse
import junrain.product.query.ui.dto.response.ProductPageResponse
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/products")
class ProductQueryController(
    private val productQueryService: ProductQueryService
) {
    @GetMapping("/{productId}")
    fun getProduct(
        @PathVariable productId: Long
    ): ApiResponse<ProductDetailResponse> {
        val result = productQueryService.getProductDetail(productId)
        val response = ProductDetailResponse.from(result)

        return ApiResponse.ok(response)
    }

    @GetMapping
    fun getProductPage(
        @Valid @ModelAttribute request: ProductPageRequest
    ): ApiResponse<CursorPageResponse<ProductPageResponse>> {
        val query = ProductPageQuery(
            ownerId = request.ownerId,
            productName = request.productName,
            productSorter = request.sorter.generateProductSorterRequest(request),
            size = request.size
        )
        val pageResult = productQueryService.getProductPage(query)

        val response = CursorPageResponse(
            data = pageResult.data.map { ProductPageResponse.from(it) },
            size = pageResult.size,
            hasNext = pageResult.hasNext,
            nextCursor = pageResult.nextCursor
        )

        return ApiResponse.ok(response)
    }
}