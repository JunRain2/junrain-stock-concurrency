package junrain.exception

import junrain.common.exception.BusinessException

class OrderNotFoudException() : BusinessException(OrderErrorCode.ORDER_NOT_FOUND) {
}