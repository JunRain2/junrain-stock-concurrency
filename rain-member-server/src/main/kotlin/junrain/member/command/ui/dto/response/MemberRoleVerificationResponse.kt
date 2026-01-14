package junrain.member.command.ui.dto.response

import junrain.member.command.application.dto.MemberRoleVerificationDto

data class MemberRoleVerificationResponse(
    val isSeller: Boolean
) {
    companion object {
        fun from(result: MemberRoleVerificationDto.Result.IsMemberSeller): MemberRoleVerificationResponse {
            return MemberRoleVerificationResponse(
                isSeller = result.isMemberSeller
            )
        }
    }
}
