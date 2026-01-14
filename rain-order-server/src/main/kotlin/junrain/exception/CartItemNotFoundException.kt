package junrain.exception

import junrain.contract.exception.BusinessException

class CartItemNotFoundException : BusinessException(OrderErrorCode.CART_ITEM_NOT_FOUND) {}