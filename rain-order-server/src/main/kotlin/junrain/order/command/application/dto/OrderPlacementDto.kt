package junrain.order.command.application.dto

import junrain.common.contract.vo.Money
import junrain.order.command.domain.OrderStatus
import junrain.order.command.domain.vo.OrderCode
import junrain.order.command.domain.vo.Orderer

class OrderPlacementDto {
    class Command {
        data class PlaceAnOrder(
            val orderer: Orderer, val products: List<PlaceAnOrderProduct>
        ) {
            data class PlaceAnOrderProduct(
                val productId: Long, val quantity: Long
            ) {
                init {
                    require(quantity > 0) { "재고는 양수여야 합니다." }
                }
            }
        }

        data class PayOrder(
            val orderCode: OrderCode
        )
    }

    class Result {
        data class PlaceAnOrder(
            val orderCode: OrderCode,
            val totalAmount: Money,
        )

        data class CompletePayment(
            val orderCode: OrderCode, val orderStatus: OrderStatus
        )
    }
}