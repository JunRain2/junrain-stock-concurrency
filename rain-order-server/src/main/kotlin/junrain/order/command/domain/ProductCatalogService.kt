package junrain.order.command.domain

import junrain.contract.vo.Money
import junrain.order.command.application.dto.OrderPlacementDto

interface ProductCatalogService {
    fun reserveProductsForOrder(orderProducts: List<OrderPlacementDto.Command.PlaceAnOrder.PlaceAnOrderProduct>): List<OrderProduct>

    fun deductStocks(orderItems: List<OrderItem>)
}


data class OrderProduct(
    val productId: Long,
    val sellerId: Long,
    val quantity: Long,
    val price: Money,
)