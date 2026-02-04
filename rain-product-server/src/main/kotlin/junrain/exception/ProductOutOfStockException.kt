package junrain.exception

import junrain.common.exception.BusinessException

class ProductOutOfStockException : BusinessException(ProductErrorCode.PRODUCT_OUT_OF_STOCK) {}