package com.junrain.stock.infra.product

import com.junrain.stock.application.member.MemberRoleVerificationService
import com.junrain.stock.domain.product.OwnerValidationService
import com.junrain.stock.domain.product.exception.ProductAccessDeniedException
import org.springframework.stereotype.Service

@Service
class OwnerValidationServiceImpl(
    private val memberRoleVerificationService: MemberRoleVerificationService,
) : OwnerValidationService {
    override fun validateMemberIsSeller(memberId: Long) {
        if (!memberRoleVerificationService.isMemberSeller(memberId)) {
            throw ProductAccessDeniedException()
        }
    }
}
