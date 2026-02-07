package junrain.member.command.ui

import junrain.api.dto.ApiResponse
import junrain.member.command.application.MemberRoleVerificationService
import junrain.member.command.application.dto.MemberRoleVerificationDto
import junrain.member.command.ui.dto.response.MemberRoleVerificationResponse
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/members")
class MemberController(
    private val memberRoleVerificationService: MemberRoleVerificationService
) {
    @GetMapping("/me/seller")
    suspend fun isMemberSeller(@RequestParam("memberId") memberId: Long): ApiResponse<MemberRoleVerificationResponse> {
        val command = MemberRoleVerificationDto.Command.IsMemberSeller(memberId)
        val result = memberRoleVerificationService.isMemberSeller(command)

        return ApiResponse.ok(MemberRoleVerificationResponse.from(result))
    }
}