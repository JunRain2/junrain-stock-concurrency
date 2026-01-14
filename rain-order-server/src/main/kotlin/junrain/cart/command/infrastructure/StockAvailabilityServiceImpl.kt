package junrain.cart.command.infrastructure

import junrain.cart.command.domain.CartItem
import junrain.cart.command.domain.StockAvailabilityService
import junrain.exception.ProductOutOfStockException
import junrain.order.command.infrastructure.http.ProductApiClient
import org.springframework.stereotype.Service

@Service
class StockAvailabilityServiceImpl(
    private val productApiClient: ProductApiClient
) : StockAvailabilityService {
    override fun validateProductStock(cartItem: CartItem) {
        val response = productApiClient.hasEnoughStock(
            productId = cartItem.productId,
            requiredQuantity = cartItem.quantity
        )

        if (response.data?.hasEnoughStock != true) {
            throw ProductOutOfStockException()
        }
    }
}