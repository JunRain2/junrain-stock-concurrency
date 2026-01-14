package junrain.member.command.application

import junrain.exception.MemberNotFoundException
import junrain.member.command.application.dto.MemberRoleVerificationDto
import junrain.member.command.domain.MemberRepository
import org.springframework.stereotype.Service

@Service
class MemberRoleVerificationService(
    private val memberRepository: MemberRepository
) {
    fun isMemberSeller(command: MemberRoleVerificationDto.Command.IsMemberSeller): MemberRoleVerificationDto.Result.IsMemberSeller {
        val member = memberRepository.findById(command.memberId).orElseThrow {
            MemberNotFoundException()
        }

        return MemberRoleVerificationDto.Result.IsMemberSeller(member.isSeller())
    }
}