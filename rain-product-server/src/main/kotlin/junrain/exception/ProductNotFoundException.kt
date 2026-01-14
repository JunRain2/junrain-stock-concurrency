package junrain.exception

import junrain.contract.exception.BusinessException


class ProductNotFoundException : BusinessException(ProductErrorCode.PRODUCT_NOT_FOUND) {}