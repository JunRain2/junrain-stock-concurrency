package junrain.order.command.infrastructure

import junrain.common.vo.Money
import junrain.order.command.application.dto.OrderPlacementDto
import junrain.order.command.domain.OrderItem
import junrain.order.command.domain.OrderProduct
import junrain.order.command.domain.ProductCatalogService
import api.product.ProductApiContract
import api.product.DeductStocksRequest
import api.product.ReserveProductsRequest
import org.springframework.stereotype.Service

@Service
class ProductCatalogServiceImpl(
    private val productApiClient: ProductApiContract
) : ProductCatalogService {
    override fun reserveProductsForOrder(orderProducts: List<OrderPlacementDto.Command.PlaceAnOrder.PlaceAnOrderProduct>): List<OrderProduct> {
        val request = ReserveProductsRequest(
            products = orderProducts.map {
                ReserveProductsRequest.ProductReserveItem(
                    productId = it.productId,
                    quantity = it.quantity
                )
            }
        )

        val response = productApiClient.reserveProducts(request)

        return response.data?.products?.map {
            OrderProduct(
                productId = it.productId,
                sellerId = it.sellerId,
                quantity = it.reservedQuantity,
                price = Money.of(it.price)
            )
        } ?: throw IllegalStateException("Product reserve failed")
    }

    override fun deductStocks(orderItems: List<OrderItem>) {
        val request = DeductStocksRequest(
            products = orderItems.map {
                DeductStocksRequest.ProductDeductItem(
                    productId = it.productId,
                    quantity = it.quantity
                )
            }
        )

        productApiClient.deductStocks(request)
    }
}