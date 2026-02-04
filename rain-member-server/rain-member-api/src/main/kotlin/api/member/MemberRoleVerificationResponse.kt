package api.member

data class MemberRoleVerificationResponse(
    val memberId: Long,
    val isSeller: Boolean
)
