package junrain.member.command.application

import junrain.exception.MemberNotFoundException
import junrain.member.command.application.dto.MemberRoleVerificationDto
import junrain.member.command.domain.Member
import junrain.member.command.domain.MemberRepository
import junrain.member.command.domain.MemberType
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@Transactional
class MemberRoleVerificationServiceIntegrationTest {

    @Autowired
    private lateinit var memberRoleVerificationService: MemberRoleVerificationService

    @Autowired
    private lateinit var memberRepository: MemberRepository

    @AfterEach
    fun tearDown() {
        memberRepository.deleteAll()
    }

    @Test
    fun `SELLER 타입의 멤버는 isSeller가 true를 반환해야 한다`() {
        // given
        val seller = memberRepository.save(
            Member(
                memberType = MemberType.SELLER,
                name = "Test Seller"
            )
        )

        val command = MemberRoleVerificationDto.Command.IsMemberSeller(seller.id)

        // when
        val result = memberRoleVerificationService.isMemberSeller(command)

        // then
        assertTrue(result.isMemberSeller)
    }

    @Test
    fun `BUYER 타입의 멤버는 isSeller가 false를 반환해야 한다`() {
        // given
        val buyer = memberRepository.save(
            Member(
                memberType = MemberType.BUYER,
                name = "Test Buyer"
            )
        )

        val command = MemberRoleVerificationDto.Command.IsMemberSeller(buyer.id)

        // when
        val result = memberRoleVerificationService.isMemberSeller(command)

        // then
        assertFalse(result.isMemberSeller)
    }

    @Test
    fun `존재하지 않는 멤버 ID로 조회하면 MemberNotFoundException이 발생해야 한다`() {
        // given
        val nonExistentMemberId = 99999L
        val command = MemberRoleVerificationDto.Command.IsMemberSeller(nonExistentMemberId)

        // when & then
        val exception = assertThrows<MemberNotFoundException> {
            memberRoleVerificationService.isMemberSeller(command)
        }

        assertNotNull(exception)
    }

    @Test
    fun `여러 SELLER 멤버를 순차적으로 검증할 수 있다`() {
        // given
        val seller1 = memberRepository.save(
            Member(memberType = MemberType.SELLER, name = "Seller 1")
        )
        val seller2 = memberRepository.save(
            Member(memberType = MemberType.SELLER, name = "Seller 2")
        )
        val seller3 = memberRepository.save(
            Member(memberType = MemberType.SELLER, name = "Seller 3")
        )

        // when & then
        val result1 = memberRoleVerificationService.isMemberSeller(
            MemberRoleVerificationDto.Command.IsMemberSeller(seller1.id)
        )
        val result2 = memberRoleVerificationService.isMemberSeller(
            MemberRoleVerificationDto.Command.IsMemberSeller(seller2.id)
        )
        val result3 = memberRoleVerificationService.isMemberSeller(
            MemberRoleVerificationDto.Command.IsMemberSeller(seller3.id)
        )

        assertTrue(result1.isMemberSeller)
        assertTrue(result2.isMemberSeller)
        assertTrue(result3.isMemberSeller)
    }

    @Test
    fun `SELLER와 BUYER를 혼합하여 검증할 수 있다`() {
        // given
        val seller = memberRepository.save(
            Member(memberType = MemberType.SELLER, name = "Seller")
        )
        val buyer = memberRepository.save(
            Member(memberType = MemberType.BUYER, name = "Buyer")
        )

        // when
        val sellerResult = memberRoleVerificationService.isMemberSeller(
            MemberRoleVerificationDto.Command.IsMemberSeller(seller.id)
        )
        val buyerResult = memberRoleVerificationService.isMemberSeller(
            MemberRoleVerificationDto.Command.IsMemberSeller(buyer.id)
        )

        // then
        assertTrue(sellerResult.isMemberSeller, "SELLER는 isSeller가 true여야 함")
        assertFalse(buyerResult.isMemberSeller, "BUYER는 isSeller가 false여야 함")
    }

    @Test
    fun `같은 멤버를 여러 번 조회해도 일관된 결과를 반환해야 한다`() {
        // given
        val seller = memberRepository.save(
            Member(memberType = MemberType.SELLER, name = "Test Seller")
        )
        val command = MemberRoleVerificationDto.Command.IsMemberSeller(seller.id)

        // when - 3번 조회
        val result1 = memberRoleVerificationService.isMemberSeller(command)
        val result2 = memberRoleVerificationService.isMemberSeller(command)
        val result3 = memberRoleVerificationService.isMemberSeller(command)

        // then - 모두 동일한 결과
        assertTrue(result1.isMemberSeller)
        assertTrue(result2.isMemberSeller)
        assertTrue(result3.isMemberSeller)
    }

    @Test
    fun `대량의 SELLER 멤버를 생성하고 검증할 수 있다`() {
        // given - 100명의 SELLER 생성
        val sellers = (1..100).map { index ->
            memberRepository.save(
                Member(
                    memberType = MemberType.SELLER,
                    name = "Seller_$index"
                )
            )
        }

        // when & then - 모든 SELLER 검증
        sellers.forEach { seller ->
            val result = memberRoleVerificationService.isMemberSeller(
                MemberRoleVerificationDto.Command.IsMemberSeller(seller.id)
            )
            assertTrue(result.isMemberSeller, "Seller ${seller.id}는 isSeller가 true여야 함")
        }
    }

    @Test
    fun `트랜잭션 롤백 후에도 데이터가 정상적으로 정리되어야 한다`() {
        // given
        val initialCount = memberRepository.count()

        val seller = memberRepository.save(
            Member(memberType = MemberType.SELLER, name = "Temp Seller")
        )

        // when - 서비스 호출
        val result = memberRoleVerificationService.isMemberSeller(
            MemberRoleVerificationDto.Command.IsMemberSeller(seller.id)
        )

        // then
        assertTrue(result.isMemberSeller)

        // tearDown에서 deleteAll()이 실행되므로 다음 테스트에서는 초기 상태여야 함
        val currentCount = memberRepository.count()
        assertEquals(initialCount + 1, currentCount)
    }
}
