package junrain.cart.command.infrastructure

import junrain.cart.command.domain.CartItem
import junrain.cart.command.domain.StockAvailabilityService
import api.product.ProductApiContract
import org.springframework.stereotype.Service

@Service
class StockAvailabilityServiceImpl(
    private val productApiClient: ProductApiContract
) : StockAvailabilityService {
    override fun validateProductStock(cartItem: CartItem) {
        val response = productApiClient.checkStockAvailability(
            productId = cartItem.productId,
            requiredQuantity = cartItem.quantity
        )

        if (response.data?.hasEnoughStock != true) {
            throw IllegalStateException("상품 재고가 부족합니다. productId=${cartItem.productId}")
        }
    }
}