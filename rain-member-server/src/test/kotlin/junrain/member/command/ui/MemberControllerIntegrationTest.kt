package junrain.member.command.ui

import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import junrain.api.dto.ApiResponse
import junrain.member.command.domain.Member
import junrain.member.command.domain.MemberRepository
import junrain.member.command.domain.MemberType
import junrain.member.command.ui.dto.response.MemberRoleVerificationResponse
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.test.web.reactive.server.expectBody

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MemberControllerIntegrationTest(
    @Autowired private val webTestClient: WebTestClient,
    private val memberRepository: MemberRepository
) : BehaviorSpec({

    given("SELLER 회원이 등록되어 있을 때") {
        val seller = memberRepository.save(
            Member(
                memberType = MemberType.SELLER,
                name = "김판매자"
            )
        )

        `when`("해당 회원의 SELLER 권한을 확인하면") {
            val response = webTestClient
                .get()
                .uri("/api/v1/members/me/seller?memberId={id}", seller.id)
                .exchange()
                .expectStatus().isOk
                .expectBody<ApiResponse<MemberRoleVerificationResponse>>()
                .returnResult()
                .responseBody

            then("SELLER로 확인된다") {
                response.shouldNotBeNull()
                response.success.shouldBeTrue()
                response.data.shouldNotBeNull()
                response.data!!.isSeller.shouldBeTrue()
                response.meta.shouldBeNull()
            }
        }
    }

    given("BUYER 회원이 등록되어 있을 때") {
        val buyer = memberRepository.save(
            Member(
                memberType = MemberType.BUYER,
                name = "이구매자"
            )
        )

        `when`("해당 회원의 SELLER 권한을 확인하면") {
            val response = webTestClient
                .get()
                .uri("/api/v1/members/me/seller?memberId={id}", buyer.id)
                .exchange()
                .expectStatus().isOk
                .expectBody<ApiResponse<MemberRoleVerificationResponse>>()
                .returnResult()
                .responseBody

            then("SELLER가 아닌 것으로 확인된다") {
                response.shouldNotBeNull()
                response.success.shouldBeTrue()
                response.data.shouldNotBeNull()
                response.data!!.isSeller.shouldBeFalse()
                response.meta.shouldBeNull()
            }
        }
    }

    given("존재하지 않는 회원 ID로 요청할 때") {
        val nonExistentMemberId = 99999L

        `when`("해당 회원의 SELLER 권한을 확인하면") {
            then("500 에러가 발생한다") {
                // Global Exception Handler가 없으므로 uncaught exception이 500으로 처리됨
                webTestClient
                    .get()
                    .uri("/api/v1/members/me/seller?memberId={id}", nonExistentMemberId)
                    .exchange()
                    .expectStatus().is5xxServerError
            }
        }
    }

    given("잘못된 형식의 memberId로 요청할 때") {
        `when`("SELLER 권한을 확인하면") {
            then("400 Bad Request를 반환한다") {
                webTestClient
                    .get()
                    .uri("/api/v1/members/me/seller?memberId=invalid")
                    .exchange()
                    .expectStatus().isBadRequest
            }
        }
    }
})
