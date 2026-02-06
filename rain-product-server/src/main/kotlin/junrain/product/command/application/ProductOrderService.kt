package junrain.product.command.application

import junrain.product.command.application.dto.ProductOrderDto
import junrain.product.command.application.dto.ProductPurchaseDto
import junrain.product.command.domain.ProductRepository
import junrain.product.command.domain.ProductStockService
import junrain.product.command.domain.StockChange
import junrain.exception.ProductNotFoundException
import junrain.exception.ProductOutOfStockException
import org.springframework.stereotype.Service

@Service
class ProductOrderService(
    private val productRepository: ProductRepository,
    private val productStockService: ProductStockService
) {
    fun reserveProducts(commands: List<ProductOrderDto.Command.ReserveProducts>): List<ProductOrderDto.Result.ReserveProducts> {
        val products = productRepository.findAllByIds(commands.map { it.productId }).also {
            if (it.size != commands.size) throw ProductNotFoundException()
        }.associateBy { it.id }

        val stockItems = commands.map {
            StockChange(productId = it.productId, quantity = it.quantity)
        }

        try {
            productStockService.reserve(*stockItems.toTypedArray())
        } catch (e: ProductOutOfStockException) {
            productStockService.cancelReservation(*stockItems.toTypedArray())
            throw e
        }

        return commands.map {
            val product = products.getValue(it.productId)

            ProductOrderDto.Result.ReserveProducts(
                productId = it.productId,
                sellerId = product.ownerId,
                reservedQuantity = it.quantity,
                price = product.price
            )
        }
    }

    fun cancelReservationProducts(commands: List<ProductPurchaseDto.Command.Purchase>): List<ProductPurchaseDto.Result.Purchase> {
        val stockItems = commands.map {
            StockChange(productId = it.productId, quantity = it.quantity)
        }

        productStockService.cancelReservation(*stockItems.toTypedArray())

        return commands.map { ProductPurchaseDto.Result.Purchase(it.productId) }
    }

    fun deductStocks(commands: List<ProductPurchaseDto.Command.Purchase>): List<ProductPurchaseDto.Result.Purchase> {
        val stockItems = commands.map {
            StockChange(productId = it.productId, quantity = it.quantity)
        }

        productStockService.decrease(*stockItems.toTypedArray())

        return commands.map { ProductPurchaseDto.Result.Purchase(it.productId) }
    }

    fun cancelOrderProducts(commands: List<ProductPurchaseDto.Command.Purchase>): List<ProductPurchaseDto.Result.Purchase> {
        val stockItems = commands.map {
            StockChange(productId = it.productId, quantity = it.quantity)
        }

        productStockService.increase(*stockItems.toTypedArray())

        return commands.map { ProductPurchaseDto.Result.Purchase(it.productId) }
    }
}