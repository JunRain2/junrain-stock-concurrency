package com.junrain.stock.application.member

import com.junrain.stock.domain.member.MemberRepository
import com.junrain.stock.domain.member.exception.MemberNotFoundException
import org.springframework.stereotype.Service

@Service
class MemberRoleVerificationService(
    private val memberRepository: MemberRepository,
) {
    fun isMemberSeller(memberId: Long): Boolean {
        val member =
            memberRepository.findById(memberId).orElseThrow {
                MemberNotFoundException()
            }

        return member.isSeller()
    }
}
