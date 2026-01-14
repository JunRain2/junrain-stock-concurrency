package junrain.order.command.application

import junrain.order.command.application.dto.OrderPlacementDto
import junrain.order.command.domain.*
import junrain.order.command.domain.vo.OrderCode
import junrain.exception.OrderInvalidException
import junrain.exception.OrderNotFoudException
import jakarta.transaction.Transactional
import junrain.contract.lock.LockRepository
import junrain.contract.vo.Money
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service

@Service
class OrderPlacementService(
    private val orderRepository: OrderRepository,
    private val orderItemRepository: OrderItemRepository,
    private val productCatalogService: ProductCatalogService,
    private val applicationEventPublisher: ApplicationEventPublisher,
    private val lockRepository: LockRepository
) {
    @Transactional 
    fun placeAnOrder(command: OrderPlacementDto.Command.PlaceAnOrder): OrderPlacementDto.Result.PlaceAnOrder {
        val orderProducts = productCatalogService.reserveProductsForOrder(command.products)

        val order = Order(
            orderer = command.orderer,
            code = OrderCode(),
            totalAmount = Money.of(orderProducts.sumOf { (it.price * it.quantity).amount })
        ).let { orderRepository.save(it) }

        val orderItems = orderProducts.map {
            OrderItem(
                productId = it.productId,
                quantity = it.quantity,
                price = it.price,
                order = order,
                sellerId = it.sellerId
            )
        }.let { orderItemRepository.saveAll(it) }

        return OrderPlacementDto.Result.PlaceAnOrder(
            orderCode = order.code,
            totalAmount = order.totalAmount
        )
    }

    fun payOrder(command: OrderPlacementDto.Command.PayOrder): OrderPlacementDto.Result.CompletePayment {
        val savedOrder = lockRepository.executeWithLock(formatOrderLockKey(command.orderCode)) {
            val order =
                orderRepository.findByCode(command.orderCode) ?: throw OrderNotFoudException()
            if (!order.isPurchasable()) throw OrderInvalidException()

            val orderItems = orderItemRepository.findAllByOrder(order)

            productCatalogService.deductStocks(orderItems)

            order.markAsPaid()
            orderRepository.save(order)
        }

        applicationEventPublisher.publishEvent(OrderPaidEvent(savedOrder.code))

        return OrderPlacementDto.Result.CompletePayment(
            orderCode = savedOrder.code,
            orderStatus = savedOrder.status
        )
    }

    fun formatOrderLockKey(orderCode: OrderCode) = "order_code:${orderCode.code}"
}