package junrain.exception

import junrain.common.exception.BusinessException

class CartItemNotFoundException : BusinessException(OrderErrorCode.CART_ITEM_NOT_FOUND) {}