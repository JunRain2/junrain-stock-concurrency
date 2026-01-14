package junrain.product.command.domain

interface OwnerValidationService {
    fun validateMemberIsSeller(memberId: Long)
}