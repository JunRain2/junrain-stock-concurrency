package junrain.product.command.infrastructure

import junrain.exception.ProductAccessDeniedException
import api.member.MemberApiContract
import junrain.product.command.domain.OwnerValidationService
import org.springframework.stereotype.Service


@Service
class OwnerValidationServiceImpl(
    private val memberApiClient: MemberApiContract
) : OwnerValidationService {
    override fun validateMemberIsSeller(memberId: Long) {
        val response = memberApiClient.isMemberSeller(memberId)

        if (!response.success || response.data?.isSeller != true) {
            throw ProductAccessDeniedException()
        }
    }
}
