package junrain.exception

import junrain.contract.exception.ErrorCode
import org.springframework.http.HttpStatus


/**
 * Order 서버 에러 코드 (Cart + Order)
 */
enum class OrderErrorCode(
    override val code: String,
    override val message: String,
    private val status: HttpStatus,
) : ErrorCode {
    // Cart
    CART_ITEM_NOT_FOUND("CAR001", "장바구니에서 해당 제품을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),

    // Order
    ORDER_NOT_FOUND("ORD001", "주문을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    ORDER_INVALID("ORD002", "유효하지 않은 주문입니다.", HttpStatus.NOT_FOUND);

    override val httpStatus: Int get() = status.value()
}
