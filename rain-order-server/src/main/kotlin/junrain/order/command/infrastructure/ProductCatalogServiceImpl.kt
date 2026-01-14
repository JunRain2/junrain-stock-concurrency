package junrain.order.command.infrastructure

import junrain.order.command.application.dto.OrderPlacementDto
import junrain.order.command.domain.OrderItem
import junrain.order.command.domain.OrderProduct
import junrain.order.command.domain.ProductCatalogService
import junrain.order.command.infrastructure.http.ProductApiClient
import junrain.order.command.infrastructure.http.ProductDeductRequest
import junrain.order.command.infrastructure.http.ProductReserveRequest
import org.springframework.stereotype.Service

@Service
class ProductCatalogServiceImpl(
    private val productApiClient: ProductApiClient
) : ProductCatalogService {
    override fun reserveProductsForOrder(orderProducts: List<OrderPlacementDto.Command.PlaceAnOrder.PlaceAnOrderProduct>): List<OrderProduct> {
        val request = ProductReserveRequest(
            products = orderProducts.map {
                ProductReserveRequest.ProductReserveItem(
                    productId = it.productId,
                    quantity = it.quantity
                )
            }
        )

        val response = productApiClient.reserveProducts(request)

        return response.data?.map {
            OrderProduct(
                productId = it.productId,
                sellerId = it.sellerId,
                quantity = it.reservedQuantity,
                price = it.price
            )
        } ?: throw IllegalStateException("Product reserve failed")
    }

    override fun deductStocks(orderItems: List<OrderItem>) {
        val request = ProductDeductRequest(
            products = orderItems.map {
                ProductDeductRequest.ProductDeductItem(
                    productId = it.productId,
                    quantity = it.quantity
                )
            }
        )

        productApiClient.deductStocks(request)
    }
}