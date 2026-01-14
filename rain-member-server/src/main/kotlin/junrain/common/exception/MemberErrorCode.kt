package junrain.common.exception

import junrain.contract.exception.ErrorCode
import org.springframework.http.HttpStatus


enum class MemberErrorCode(
    override val code: String, override val message: String, private val status: HttpStatus
) : ErrorCode {
    // Member
    MEMBER_NOT_FOUND("MEM001", "사용자를 찾을 수 없습니다.", HttpStatus.NOT_FOUND);

    override val httpStatus: Int get() = status.value()
}
