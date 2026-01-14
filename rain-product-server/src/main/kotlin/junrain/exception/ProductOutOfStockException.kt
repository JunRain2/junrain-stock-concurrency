package junrain.exception

import junrain.contract.exception.BusinessException

class ProductOutOfStockException : BusinessException(ProductErrorCode.PRODUCT_OUT_OF_STOCK) {}