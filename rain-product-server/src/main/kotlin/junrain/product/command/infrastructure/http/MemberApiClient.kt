package junrain.product.command.infrastructure.http

import junrain.contract.dto.ApiResponse
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.service.annotation.GetExchange

interface MemberApiClient {
    @GetExchange("/api/v1/members/me/seller")
    fun isMemberSeller(@RequestParam("memberId") memberId: Long): ApiResponse<MemberRoleVerificationResponse>
}

data class MemberRoleVerificationResponse(
    val memberId: Long,
    val isSeller: Boolean
)