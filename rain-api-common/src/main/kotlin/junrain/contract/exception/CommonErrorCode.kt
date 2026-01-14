package junrain.contract.exception

enum class CommonErrorCode(
    override val code: String,
    override val message: String,
    override val httpStatus: Int,
) : ErrorCode {
    COMMON_INVALID_INPUT("COM001", "잘못된 입력값입니다", 400),
    COMMON_INTERNAL_ERROR("COM002", "내부 서버 오류가 발생했습니다", 500), ;
}