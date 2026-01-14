package junrain.product.command.infrastructure

import junrain.exception.ProductAccessDeniedException
import junrain.product.command.domain.OwnerValidationService
import junrain.product.command.infrastructure.http.MemberApiClient
import org.springframework.stereotype.Service


@Service
class OwnerValidationServiceImpl(
    private val memberApiClient: MemberApiClient
) : OwnerValidationService {
    override fun validateMemberIsSeller(memberId: Long) {
        val response = memberApiClient.isMemberSeller(memberId)

        if (!response.success || response.data?.isSeller != true) {
            throw ProductAccessDeniedException()
        }
    }
}
