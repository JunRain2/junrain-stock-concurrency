package junrain.order.command.domain

import junrain.order.command.domain.vo.OrderCode

data class OrderPaidEvent(
    val orderCode: OrderCode,
)