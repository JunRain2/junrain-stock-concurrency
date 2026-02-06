package junrain.member.command.application

import io.kotest.assertions.throwables.shouldThrowExactly
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.booleans.shouldNotBeTrue
import jakarta.transaction.Transactional
import junrain.exception.MemberNotFoundException
import junrain.member.command.application.dto.MemberRoleVerificationDto
import junrain.member.command.domain.Member
import junrain.member.command.domain.MemberRepository
import junrain.member.command.domain.MemberType
import org.springframework.boot.test.context.SpringBootTest


@SpringBootTest
@Transactional
class MemberRoleVerificationServiceIntegrationTest(
    private val memberRoleVerificationService: MemberRoleVerificationService,
    private val memberRepository: MemberRepository
) : BehaviorSpec({
    given("SELLER 회원이 등록되어 있을 때") {
        val seller = memberRepository.save(
            Member(
                memberType = MemberType.SELLER, name = "Test Seller"
            )
        )
        val command = MemberRoleVerificationDto.Command.IsMemberSeller(seller.id)
        `when`("해당 회원의 SELLER 권한을 검증하면") {
            val result = memberRoleVerificationService.isMemberSeller(command)

            then("SELLER로 확인된다") {
                result.isMemberSeller.shouldBeTrue()
            }
        }
    }

    given("BUYER 회원이 등록되어 있을 때") {
        val buyer = memberRepository.save(
            Member(
                memberType = MemberType.BUYER, name = "Test Buyer"
            )
        )

        val command = MemberRoleVerificationDto.Command.IsMemberSeller(buyer.id)

        `when`("해당 회원의 SELLER 권한을 검증하면") {
            val result = memberRoleVerificationService.isMemberSeller(command)

            then("검증을 실패한다.") {
                result.isMemberSeller.shouldNotBeTrue()
            }
        }
    }

    given("존재하지 않는 회원으로 요청이 왔을 때") {
        val nonExistentMemberId = 99999L
        val command = MemberRoleVerificationDto.Command.IsMemberSeller(nonExistentMemberId)

        `when`("해당 회원의 SELLER 권한을 검증하면") {
            then("예외를 반환한다.") {
                val exception = shouldThrowExactly<MemberNotFoundException> {
                    memberRoleVerificationService.isMemberSeller(command)
                }
            }
        }
    }
})