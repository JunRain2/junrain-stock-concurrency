package api.member

import junrain.api.dto.ApiResponse
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.service.annotation.GetExchange

/**
 * Member 서비스 API 계약
 *
 * 소유자: Member 도메인
 * 사용자: Product 서버
 */
interface MemberApiContract {
    @GetExchange("/api/v1/members/me/seller")
    fun isMemberSeller(@RequestParam("memberId") memberId: Long): ApiResponse<MemberRoleVerificationResponse>
}
