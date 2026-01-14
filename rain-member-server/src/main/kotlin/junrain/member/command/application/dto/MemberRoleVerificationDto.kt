package junrain.member.command.application.dto

class MemberRoleVerificationDto {
    class Command {
        data class IsMemberSeller(val memberId: Long)
    }

    class Result {
        data class IsMemberSeller(val isMemberSeller: Boolean)
    }
}