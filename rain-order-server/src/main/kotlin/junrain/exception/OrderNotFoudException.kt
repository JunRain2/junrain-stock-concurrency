package junrain.exception

import junrain.contract.exception.BusinessException

class OrderNotFoudException() : BusinessException(OrderErrorCode.ORDER_NOT_FOUND) {
}