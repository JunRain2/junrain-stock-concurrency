package junrain.cart.command.application

import junrain.cart.command.application.dto.CartItemQuantityUpdateCommand
import junrain.cart.command.application.dto.CartItemQuantityUpdateResult
import junrain.cart.command.domain.CartItemRepository
import junrain.cart.command.domain.StockAvailabilityService
import junrain.exception.CartItemNotFoundException
import org.springframework.stereotype.Service

@Service
class CartItemQuantityUpdateService(
    private val cartItemRepository: CartItemRepository,
    private val stockAvailabilityService: StockAvailabilityService
) {
    fun updateQuantity(command: CartItemQuantityUpdateCommand): CartItemQuantityUpdateResult {
        val cartItem = cartItemRepository.findById(command.cartItemId)
            .orElseThrow { CartItemNotFoundException() }
        cartItem.updateQuantity(command.quantity)

        stockAvailabilityService.validateProductStock(cartItem)

        cartItemRepository.save(cartItem)

        return CartItemQuantityUpdateResult(
            cartItemId = cartItem.id,
            quantity = cartItem.quantity
        )
    }
}