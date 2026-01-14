package junrain.exception

import junrain.contract.exception.BusinessException

class OrderInvalidException : BusinessException(OrderErrorCode.ORDER_INVALID) {
}