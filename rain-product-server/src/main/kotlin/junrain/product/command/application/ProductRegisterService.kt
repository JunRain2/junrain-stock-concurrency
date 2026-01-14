package junrain.product.command.application

import io.github.oshai.kotlinlogging.KotlinLogging
import junrain.contract.vo.Money
import junrain.exception.ProductCreationException
import junrain.exception.ProductDuplicateCodeException
import junrain.product.command.application.dto.ProductRegisterDto
import junrain.product.command.domain.OwnerValidationService
import junrain.product.command.domain.Product
import junrain.product.command.domain.ProductCodeUniquenessService
import junrain.product.command.domain.ProductRepository
import junrain.product.command.domain.ProductCode
import org.springframework.stereotype.Service

private val logger = KotlinLogging.logger { }

@Service
class ProductRegisterService(
    private val productRepository: ProductRepository,
    private val productCodeUniquenessService: ProductCodeUniquenessService,
    private val ownerValidationService: OwnerValidationService
) {
    fun registerProducts(command: ProductRegisterDto.Command.BulkRegister): ProductRegisterDto.Result.BulkRegister {
        ownerValidationService.validateMemberIsSeller(command.ownerId)

        return command.products
            .map { runCatching { createProduct(command.ownerId, it) } }
            .let { productCodeUniquenessService.ensureProductCodeUniqueness(it) }
            .let { validatedProducts ->
                val validProducts = validatedProducts.mapNotNull { it.getOrNull() }

                productRepository.saveAll(validProducts).let { saveResults ->
                    val successResultsByCode = saveResults.mapNotNull { it.getOrNull() }
                        .associateBy({ it.code }, { Result.success(it) })

                    val failureResultsByCode = saveResults
                        .filter { it.isFailure }
                        .mapNotNull { result ->
                            when (val exception = result.exceptionOrNull()) {
                                is ProductCreationException ->
                                    exception.code to result

                                is ProductDuplicateCodeException ->
                                    exception.code to result

                                else -> null
                            }
                        }
                        .toMap()

                    val resultsByCode = failureResultsByCode + successResultsByCode

                    validatedProducts.withIndex().associate { (index, validationResult) ->
                        index to when {
                            validationResult.isFailure -> validationResult
                            else -> {
                                val product = validationResult.getOrThrow()
                                resultsByCode[product.code]
                                    ?: Result.failure(IllegalStateException("DB에서 예외가 발생했습니다: ${product.code}"))
                            }
                        }
                    }
                }
            }
            .let { buildResponse(it) }
    }

    private fun createProduct(
        ownerId: Long,
        dto: ProductRegisterDto.Command.BulkRegister.RegisterProduct
    ) =
        Product(
            ownerId = ownerId,
            code = ProductCode(dto.code),
            stock = dto.stock,
            price = Money.of(dto.price),
            name = dto.name
        )

    private fun buildResponse(results: Map<Int, Result<Product>>) =
        ProductRegisterDto.Result.BulkRegister(
            successCount = results.count { it.value.isSuccess },
            failureCount = results.count { it.value.isFailure },
            failedProducts = results
                .filter { it.value.isFailure }
                .map { (index, result) ->
                    ProductRegisterDto.Result.BulkRegister.FailedRegisterProduct(
                        index = index,
                        cause = result.exceptionOrNull()?.message ?: "Unknown error"
                    )
                }
                .sortedBy { it.index }
                .toList()
        )
}
