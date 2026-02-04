package junrain.exception

import junrain.common.exception.BusinessException

class OrderInvalidException : BusinessException(OrderErrorCode.ORDER_INVALID) {
}