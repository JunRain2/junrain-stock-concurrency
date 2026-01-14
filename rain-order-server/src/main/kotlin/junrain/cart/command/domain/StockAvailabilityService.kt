package junrain.cart.command.domain

interface StockAvailabilityService {
    fun validateProductStock(cartItem: CartItem)
}